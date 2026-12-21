
package com.twinrivers.member_service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(
        name = "golden_records",
        indexes = {
                @Index(
                        name = "idx_golden_tenant_dob",
                        columnList = "tenant_id,date_of_birth"
                ),
                @Index(
                        name = "idx_golden_tenant_email",
                        columnList = "tenant_id,email"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class GoldenRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "normalized_name")
    private String normalizedName;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    private String phone;

    private String email;

    private String address;

    @Column(name = "do_not_contact", nullable = false)
    private boolean doNotContact = false;

    @Column(name = "deceased_date")
    private LocalDate deceasedDate;

    @Column(name = "last_event_at")
    private Instant lastEventAt;

    @Version
    private Long version;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();
}
