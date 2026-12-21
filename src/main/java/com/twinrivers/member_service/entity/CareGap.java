
package com.twinrivers.member_service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(
        name = "care_gaps",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_member_care_gap",
                        columnNames = {"tenant_id", "golden_record_id", "gap_code"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_care_gap_worklist",
                        columnList = "tenant_id,status,priority"
                ),
                @Index(
                        name = "idx_care_gap_member",
                        columnList = "tenant_id,golden_record_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class CareGap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "golden_record_id", nullable = false)
    private GoldenRecord goldenRecord;

    @Column(name = "gap_code", nullable = false, length = 100)
    private String gapCode;

    @Column(name = "gap_name", nullable = false, length = 200)
    private String gapName;

    @Column(nullable = false, length = 20)
    private String status = "OPEN";

    @Column(length = 20)
    private String priority = "MEDIUM";

    private LocalDate dueDate;

    private Instant closedAt;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    @Version
    private Long version;
}
