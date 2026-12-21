
package com.twinrivers.member_service.repository;

import com.twinrivers.member_service.entity.Claim;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClaimRepository extends JpaRepository<Claim, Long> {

    boolean existsByTenantIdAndClaimId(
            String tenantId,
            String claimId
    );

    Optional<Claim> findByTenantIdAndClaimId(
            String tenantId,
            String claimId
    );
}
