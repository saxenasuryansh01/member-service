package com.twinrivers.member_service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(
    name = "assessment_claims",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_claim_replay",
        columnNames = {
            "tenant_id", "member_id", "claim_code",
            "service_date", "received_date"
        }
    ),
    indexes = @Index(
        name = "idx_claim_tenant_member",
        columnList = "tenant_id,member_id"
    )
)
@Getter
@Setter
@NoArgsConstructor
public class AssessmentClaim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String tenantId;

    @Column(nullable = false)
    private String memberId;

    @Column(name = "claim_code", nullable = false)
    private String code;

    @Column(nullable = false)
    private LocalDate serviceDate;

    private LocalDate receivedDate;

    @Column(columnDefinition = "text")
    private String note;
}