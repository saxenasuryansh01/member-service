
package com.twinrivers.member_service.service;

import com.twinrivers.member_service.dto.ClaimIngestionResult;
import com.twinrivers.member_service.dto.ClaimRequest;
import com.twinrivers.member_service.entity.CareGap;
import com.twinrivers.member_service.entity.Claim;
import com.twinrivers.member_service.entity.ClaimAudit;
import com.twinrivers.member_service.entity.SourceRecord;
import com.twinrivers.member_service.repository.CareGapRepository;
import com.twinrivers.member_service.repository.ClaimAuditRepository;
import com.twinrivers.member_service.repository.ClaimRepository;
import com.twinrivers.member_service.repository.SourceRecordRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final SourceRecordRepository sourceRecordRepository;
    private final CareGapRepository careGapRepository;
    private final ClaimQualificationService qualificationService;
    private final ClaimAuditRepository claimAuditRepository;

    @Transactional
    public ClaimIngestionResult ingestClaim(
            String tenantId,
            ClaimRequest request) {

        boolean duplicate = claimRepository.existsByTenantIdAndClaimId(
                tenantId,
                request.claimId()
        );

        if (duplicate) {
            return new ClaimIngestionResult(
                    request.claimId(),
                    false,
                    "DUPLICATE",
                    "Claim was already received"
            );
        }

        Claim claim = new Claim();

        claim.setTenantId(tenantId);
        claim.setClaimId(request.claimId());
        claim.setSourceMemberId(request.sourceMemberId());
        claim.setProcedureCode(request.procedureCode());
        claim.setServiceDate(request.serviceDate());
        claim.setQualifyingGapCode(request.qualifyingGapCode());

        List<SourceRecord> sourceRecords =
                sourceRecordRepository.findByTenantIdAndSourceMemberId(
                        tenantId,
                        request.sourceMemberId()
                );

        Set<Long> goldenRecordIds = sourceRecords.stream()
                .filter(record -> record.getGoldenRecordId() != null)
                .map(SourceRecord::getGoldenRecordId)
                .collect(Collectors.toSet());

        if (goldenRecordIds.isEmpty()) {
            return saveResult(
                    claim,
                    "MEMBER_NOT_FOUND",
                    "No resolved member mapping was found"
            );
        }

        if (goldenRecordIds.size() > 1) {
            return saveResult(
                    claim,
                    "MANUAL_REVIEW",
                    "Source member ID maps to multiple golden records"
            );
        }

        Long goldenRecordId = goldenRecordIds.iterator().next();
        claim.setGoldenRecordId(goldenRecordId);

        boolean qualifies = qualificationService.qualifies(
                request.procedureCode(),
                request.qualifyingGapCode()
        );

        if (!qualifies) {
            return saveResult(
                    claim,
                    "NOT_QUALIFIED",
                    "Procedure code does not qualify for this care gap"
            );
        }

        List<CareGap> careGaps =
                careGapRepository.findByTenantIdAndGoldenRecordId(
                        tenantId,
                        goldenRecordId
                );

        CareGap matchingGap = careGaps.stream()
                .filter(gap ->
                        gap.getGapCode().equals(request.qualifyingGapCode())
                )
                .filter(gap -> "OPEN".equals(gap.getStatus()))
                .findFirst()
                .orElse(null);

        if (matchingGap == null) {
            return saveResult(
                    claim,
                    "NO_MATCHING_OPEN_GAP",
                    "No matching open care gap was found"
            );
        }

        matchingGap.setStatus("CLOSED");
        matchingGap.setClosedAt(Instant.now());
        matchingGap.setUpdatedAt(Instant.now());

        careGapRepository.save(matchingGap);

        return saveResult(
                claim,
                "PROCESSED",
                "Claim processed and care gap closed"
        );
    }

    private ClaimIngestionResult saveResult(
            Claim claim,
            String status,
            String message) {

        claim.setProcessingStatus(status);
        claimRepository.save(claim);

        ClaimAudit audit = new ClaimAudit();
        audit.setTenantId(claim.getTenantId());
        audit.setClaimId(claim.getClaimId());
        audit.setAction("CLAIM_PROCESSING");
        audit.setProcessingStatus(status);
        audit.setDetails(message);
        audit.setCreatedAt(Instant.now());

        claimAuditRepository.save(audit);

        return new ClaimIngestionResult(
                claim.getClaimId(),
                true,
                status,
                message
        );
    }
}
