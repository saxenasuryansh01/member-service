package com.twinrivers.member_service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(
    name = "assessment_members",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_assessment_tenant_member",
        columnNames = {"tenant_id", "member_id"}
    ),
    indexes = {
        @Index(name = "idx_assessment_tenant_manager",
               columnList = "tenant_id,care_manager"),
        @Index(name = "idx_assessment_tenant_risk",
               columnList = "tenant_id,risk_score")
    }
)
@Getter
@Setter
@NoArgsConstructor
public class AssessmentMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "member_id", nullable = false)
    private String memberId;

    private String firstName;
    private String lastName;
    private String sex;
    private Integer birthYear;
    private String preferredLanguage;
    private String phone;
    private String careManager;

    @Column(precision = 8, scale = 2)
    private BigDecimal riskScore;

    // Stored as comma-separated gap codes.
    @Column(columnDefinition = "text")
    private String openGaps;

    private Instant lastContactAt;
    private String lastContactOutcome;

    private boolean phoneAllowed;
    private boolean smsAllowed;

    @Column(nullable = false)
    private boolean doNotContact;

    private LocalDate deceasedDate;

    @Column(nullable = false)
    private LocalDate snapshotDate;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();
}