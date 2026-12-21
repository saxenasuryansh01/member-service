
package com.twinrivers.member_service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(
        name = "feed_checkpoints",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_tenant_feed",
                        columnNames = {"tenant_id", "feed_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class FeedCheckpoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "feed_id", nullable = false)
    private String feedId;

    @Column(name = "last_successful_page", nullable = false)
    private Long lastSuccessfulPage = 0L;

    @Column(nullable = false)
    private String status = "IDLE";

    @Column(name = "last_error")
    private String lastError;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @Version
    private Long version;
}
