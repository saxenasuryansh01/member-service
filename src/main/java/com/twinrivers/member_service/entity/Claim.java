
package com.twinrivers.member_service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(
        name = "claims",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_tenant_claim",
                        columnNames = {"tenant_id", "claim_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_claim_member",
                        columnList = "tenant_id,source_member_id"
                ),
                @Index(
                        name = "idx_claim_service_date",
                        columnList = "tenant_id,service_date"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "claim_id", nullable = false, length = 150)
    private String claimId;

    @Column(name = "source_member_id", nullable = false, length = 150)
    private String sourceMemberId;

    @Column(name = "procedure_code", nullable = false, length = 100)
    private String procedureCode;

    @Column(name = "service_date", nullable = false)
    private Instant serviceDate;

    @Column(name = "qualifying_gap_code", nullable = false, length = 100)
    private String qualifyingGapCode;

    @Column(name = "golden_record_id")
    private Long goldenRecordId;

    @Column(name = "processing_status", nullable = false, length = 30)
    private String processingStatus = "RECEIVED";

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
}
