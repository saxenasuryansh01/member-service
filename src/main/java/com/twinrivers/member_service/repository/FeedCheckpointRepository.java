package com.twinrivers.member_service.repository;

import com.twinrivers.member_service.entity.FeedCheckpoint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FeedCheckpointRepository
        extends JpaRepository<FeedCheckpoint, Long> {

    Optional<FeedCheckpoint> findByTenantIdAndFeedId(
            String tenantId,
            String feedId
    );
}