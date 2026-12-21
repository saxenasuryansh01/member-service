
package com.twinrivers.member_service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(
    name = "claim_audits",
    indexes = {
        @Index(
            name = "idx_claim_audit_tenant_claim",
            columnList = "tenant_id,claim_id"
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
public class ClaimAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "claim_id", nullable = false, length = 150)
    private String claimId;

    @Column(name = "action", nullable = false, length = 50)
    private String action;

    @Column(name = "processing_status", nullable = false, length = 30)
    private String processingStatus;

    @Column(name = "details", length = 500)
    private String details;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
}
