
package com.twinrivers.member_service.service;

import com.twinrivers.member_service.dto.IdentityResolutionResult;
import com.twinrivers.member_service.dto.MemberExportRequest;
import com.twinrivers.member_service.entity.GoldenRecord;
import com.twinrivers.member_service.repository.GoldenRecordRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class GoldenRecordMergeService {

    private final GoldenRecordRepository goldenRecordRepository;
    private final IdentityResolutionService identityResolutionService;

    @Transactional
    public GoldenRecord merge(
            String tenantId,
            MemberExportRequest incoming) {

        IdentityResolutionResult result =
                identityResolutionService.resolve(tenantId, incoming);

        GoldenRecord goldenRecord;

        if (result.status() ==
                IdentityResolutionResult.MatchStatus.AUTO_MATCH) {

            goldenRecord = result.goldenRecord();

        } else if (result.status() ==
                IdentityResolutionResult.MatchStatus.NEW_RECORD) {

            goldenRecord = new GoldenRecord();
            goldenRecord.setTenantId(tenantId);

        } else {
            throw new IllegalStateException(
                    "Identity requires manual review before merging"
            );
        }

        boolean isNewRecord = goldenRecord.getId() == null;

        if (isNewRecord) {
            goldenRecord.setFullName(incoming.fullName());
            goldenRecord.setDateOfBirth(incoming.dateOfBirth());
            goldenRecord.setLastEventAt(incoming.eventAt());
        } else if (goldenRecord.getLastEventAt() == null ||
                incoming.eventAt().isAfter(goldenRecord.getLastEventAt())) {

            if (incoming.fullName() != null) {
                goldenRecord.setFullName(incoming.fullName());
            }

            if (incoming.dateOfBirth() != null) {
                goldenRecord.setDateOfBirth(incoming.dateOfBirth());
            }

            goldenRecord.setLastEventAt(incoming.eventAt());
        }

        // Update ordinary fields only when incoming event is newer.
        if (isNewRecord || goldenRecord.getLastEventAt() == null ||
                !incoming.eventAt().isBefore(goldenRecord.getLastEventAt())) {

            if (incoming.phone() != null) {
                goldenRecord.setPhone(incoming.phone());
            }

            if (incoming.email() != null) {
                goldenRecord.setEmail(incoming.email());
            }

            if (incoming.address() != null) {
                goldenRecord.setAddress(incoming.address());
            }
        }

        // Safety fields are monotonic: once true/non-null, retain them.
        if (Boolean.TRUE.equals(incoming.doNotContact())) {
            goldenRecord.setDoNotContact(true);
        }

        if (incoming.deceasedDate() != null) {
            if (goldenRecord.getDeceasedDate() == null ||
                    incoming.deceasedDate().isBefore(
                            goldenRecord.getDeceasedDate())) {
                goldenRecord.setDeceasedDate(incoming.deceasedDate());
            }
        }

        if (goldenRecord.getNormalizedName() == null ||
                incoming.fullName() != null) {
            goldenRecord.setNormalizedName(
                    incoming.fullName() == null
                            ? goldenRecord.getNormalizedName()
                            : incoming.fullName().trim().toLowerCase()
            );
        }

        goldenRecord.setUpdatedAt(Instant.now());

        return goldenRecordRepository.save(goldenRecord);
    }
}
