
package com.twinrivers.member_service.repository;

import com.twinrivers.member_service.entity.GoldenRecord;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface GoldenRecordRepository
        extends JpaRepository<GoldenRecord, Long> {

    @Query("""
        SELECT g
        FROM GoldenRecord g
        WHERE g.tenantId = :tenantId
          AND g.dateOfBirth = :dateOfBirth
    """)
    List<GoldenRecord> findCandidates(
            @Param("tenantId") String tenantId,
            @Param("dateOfBirth") LocalDate dateOfBirth
    );

    Optional<GoldenRecord> findByIdAndTenantId(
            Long id,
            String tenantId
    );

    List<GoldenRecord> findByTenantId(String tenantId);
}
