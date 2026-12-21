package com.twinrivers.member_service.repository;

import com.twinrivers.member_service.entity.AssessmentMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface AssessmentMemberRepository
        extends JpaRepository<AssessmentMember, Long> {

    Optional<AssessmentMember> findByTenantIdAndMemberId(
            String tenantId, String memberId);

    List<AssessmentMember> findByTenantIdAndCareManagerIgnoreCase(
            String tenantId, String careManager);

    List<AssessmentMember> findByTenantId(String tenantId);

    long countByTenantId(String tenantId);

    @Query("select max(m.updatedAt) from AssessmentMember m " +
            "where m.tenantId = :tenantId")
    Instant findLastIngestedAt(@Param("tenantId") String tenantId);
}