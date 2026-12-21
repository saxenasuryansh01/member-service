
package com.twinrivers.member_service.service;

import com.twinrivers.member_service.dto.GoldenRecordResponse;
import com.twinrivers.member_service.entity.GoldenRecord;
import com.twinrivers.member_service.repository.GoldenRecordRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GoldenRecordLookupService {

    private final GoldenRecordRepository goldenRecordRepository;

    @Transactional(readOnly = true)
    public GoldenRecordResponse getMember(
            String tenantId,
            Long goldenRecordId) {

        GoldenRecord member =
                goldenRecordRepository
                        .findByIdAndTenantId(goldenRecordId, tenantId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Member not found"
                                )
                        );

        boolean outreachRestricted =
                member.isDoNotContact()
                        || member.getDeceasedDate() != null;

        return new GoldenRecordResponse(
                member.getId(),
                member.getFullName(),
                member.getDateOfBirth(),
                outreachRestricted ? null : member.getPhone(),
                outreachRestricted ? null : member.getEmail(),
                member.getAddress(),
                member.isDoNotContact(),
                member.getDeceasedDate(),
                member.getLastEventAt()
        );
    }
}
