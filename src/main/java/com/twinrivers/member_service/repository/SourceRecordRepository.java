
package com.twinrivers.member_service.repository;

import com.twinrivers.member_service.entity.SourceRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SourceRecordRepository
        extends JpaRepository<SourceRecord, Long> {

    // Check whether a source record has already been ingested
    boolean existsByTenantIdAndFeedIdAndSourceRecordId(
            String tenantId,
            String feedId,
            String sourceRecordId
    );

    // Find records belonging to a particular source member
    List<SourceRecord> findByTenantIdAndFeedIdAndSourceMemberId(
            String tenantId,
            String feedId,
            String sourceMemberId
    );

    // Find a specific source record
    Optional<SourceRecord> findByTenantIdAndFeedIdAndSourceRecordId(
            String tenantId,
            String feedId,
            String sourceRecordId
    );

    List<SourceRecord> findByTenantIdAndSourceMemberId(
            String tenantId,
            String sourceMemberId
    );
}
