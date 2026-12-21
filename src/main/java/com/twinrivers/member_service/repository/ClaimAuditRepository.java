
package com.twinrivers.member_service.repository;

import com.twinrivers.member_service.entity.ClaimAudit;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClaimAuditRepository
        extends JpaRepository<ClaimAudit, Long> {

    List<ClaimAudit> findByTenantIdAndClaimIdOrderByCreatedAtAsc(
            String tenantId,
            String claimId
    );
}
