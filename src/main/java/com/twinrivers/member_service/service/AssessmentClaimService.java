package com.twinrivers.member_service.service;

import com.twinrivers.member_service.dto.ClaimImportRequest;
import com.twinrivers.member_service.entity.AssessmentClaim;
import com.twinrivers.member_service.repository.AssessmentClaimRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssessmentClaimService {

    private final AssessmentClaimRepository repository;

    @Transactional
    public int importClaims(String tenantId, ClaimImportRequest request) {
        if (request.getClaims() == null) {
            throw new IllegalArgumentException("claims list is required");
        }

        int inserted = 0;

        for (ClaimImportRequest.ClaimInput input : request.getClaims()) {
            if (input.getMember_id() == null
                    || input.getCode() == null
                    || input.getService_date() == null) {
                continue;
            }

            LocalDate serviceDate =
                    LocalDate.parse(input.getService_date());

            LocalDate receivedDate =
                    input.getReceived_date() == null
                            || input.getReceived_date().isBlank()
                            ? null
                            : LocalDate.parse(input.getReceived_date());

            boolean exists =
                    repository
                    .existsByTenantIdAndMemberIdAndCodeAndServiceDateAndReceivedDate(
                            tenantId,
                            input.getMember_id(),
                            input.getCode(),
                            serviceDate,
                            receivedDate
                    );

            if (exists) {
                continue;
            }

            AssessmentClaim claim = new AssessmentClaim();
            claim.setTenantId(tenantId);
            claim.setMemberId(input.getMember_id());
            claim.setCode(input.getCode());
            claim.setServiceDate(serviceDate);
            claim.setReceivedDate(receivedDate);
            claim.setNote(input.getNote());

            repository.save(claim);
            inserted++;
        }

        return inserted;
    }

    @Transactional(readOnly = true)
    public List<AssessmentClaim> getClaims(
            String tenantId, String memberId) {
        return repository.findByTenantIdAndMemberId(tenantId, memberId);
    }

    @Transactional(readOnly = true)
    public long countClaims(String tenantId) {
        return repository.countByTenantId(tenantId);
    }
}