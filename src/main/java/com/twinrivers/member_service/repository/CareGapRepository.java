
package com.twinrivers.member_service.repository;

import com.twinrivers.member_service.entity.CareGap;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CareGapRepository extends JpaRepository<CareGap, Long> {

    List<CareGap> findByTenantIdAndGoldenRecordId(
            String tenantId,
            Long goldenRecordId
    );

    List<CareGap> findByTenantIdAndStatus(
            String tenantId,
            String status
    );

    Optional<CareGap> findByTenantIdAndGoldenRecordIdAndGapCode(
            String tenantId,
            Long goldenRecordId,
            String gapCode
    );

    List<CareGap> findByTenantIdAndStatusOrderByDueDateAsc(
            String tenantId,
            String status
    );

    @Query(
            value = """
            SELECT c
            FROM CareGap c
            JOIN c.goldenRecord g
            WHERE c.tenantId = :tenantId
              AND c.status = 'OPEN'
              AND g.doNotContact = false
              AND g.deceasedDate IS NULL
            ORDER BY
              CASE
                WHEN c.priority = 'HIGH' THEN 1
                WHEN c.priority = 'MEDIUM' THEN 2
                WHEN c.priority = 'LOW' THEN 3
                ELSE 4
              END ASC,
              CASE WHEN c.dueDate IS NULL THEN 1 ELSE 0 END ASC,
              c.dueDate ASC,
              c.id ASC
            """,
            countQuery = """
            SELECT COUNT(c)
            FROM CareGap c
            JOIN c.goldenRecord g
            WHERE c.tenantId = :tenantId
              AND c.status = 'OPEN'
              AND g.doNotContact = false
              AND g.deceasedDate IS NULL
            """
    )
    Page<CareGap> findRankedWorklist(
            @Param("tenantId") String tenantId,
            Pageable pageable
    );
}
