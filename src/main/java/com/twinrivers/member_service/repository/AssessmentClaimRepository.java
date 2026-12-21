package com.twinrivers.member_service.repository;

import com.twinrivers.member_service.entity.AssessmentClaim;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssessmentClaimRepository
        extends JpaRepository<AssessmentClaim, Long> {

    boolean existsByTenantIdAndMemberIdAndCodeAndServiceDateAndReceivedDate(
            String tenantId,
            String memberId,
            String code,
            java.time.LocalDate serviceDate,
            java.time.LocalDate receivedDate);

    List<AssessmentClaim> findByTenantIdAndMemberId(
            String tenantId, String memberId);

    long countByTenantId(String tenantId);
}