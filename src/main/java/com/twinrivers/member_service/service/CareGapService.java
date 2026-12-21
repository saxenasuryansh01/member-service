
package com.twinrivers.member_service.service;

import com.twinrivers.member_service.dto.CareGapRequest;
import com.twinrivers.member_service.entity.CareGap;
import com.twinrivers.member_service.entity.GoldenRecord;
import com.twinrivers.member_service.repository.CareGapRepository;
import com.twinrivers.member_service.repository.GoldenRecordRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CareGapService {

    private final CareGapRepository careGapRepository;
    private final GoldenRecordRepository goldenRecordRepository;

    @Transactional
    public CareGap createOrUpdate(
            String tenantId,
            Long goldenRecordId,
            CareGapRequest request) {

        GoldenRecord member =
                goldenRecordRepository
                        .findByIdAndTenantId(goldenRecordId, tenantId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Member not found"
                                )
                        );

        CareGap careGap =
                careGapRepository
                        .findByTenantIdAndGoldenRecordIdAndGapCode(
                                tenantId,
                                goldenRecordId,
                                request.gapCode()
                        )
                        .orElseGet(CareGap::new);

        if (careGap.getId() == null) {
            careGap.setTenantId(tenantId);
            careGap.setGoldenRecord(member);
            careGap.setGapCode(request.gapCode());
            careGap.setStatus("OPEN");
        }

        careGap.setGapName(request.gapName());

        if (request.priority() != null) {
            careGap.setPriority(request.priority());
        }

        if (request.dueDate() != null) {
            careGap.setDueDate(request.dueDate());
        }

        careGap.setUpdatedAt(Instant.now());

        return careGapRepository.save(careGap);
    }

    @Transactional(readOnly = true)
    public List<CareGap> getMemberCareGaps(
            String tenantId,
            Long goldenRecordId) {

        return careGapRepository.findByTenantIdAndGoldenRecordId(
                tenantId,
                goldenRecordId
        );
    }

    @Transactional(readOnly = true)
    public List<CareGap> getOpenCareGaps(String tenantId) {

        return careGapRepository.findByTenantIdAndStatus(
                tenantId,
                "OPEN"
        );
    }

    @Transactional(readOnly = true)
    public Page<CareGap> getRankedWorklist(
            String tenantId,
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Invalid pagination parameters"
            );
        }

        Pageable pageable = PageRequest.of(page, size);

        return careGapRepository.findRankedWorklist(
                tenantId,
                pageable
        );
    }
}
