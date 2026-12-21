
package com.twinrivers.member_service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(
        name = "source_records",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_source_feed_record",
                        columnNames = {
                                "tenant_id",
                                "feed_id",
                                "source_record_id"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_source_member",
                        columnList = "tenant_id,feed_id,source_member_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class SourceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "feed_id", nullable = false)
    private String feedId;

    @Column(name = "source_record_id", nullable = false)
    private String sourceRecordId;

    @Column(name = "source_member_id")
    private String sourceMemberId;

    @Column(name = "event_at", nullable = false)
    private Instant eventAt;

    @Column(name = "payload", nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(name = "ingested_at", nullable = false)
    private Instant ingestedAt = Instant.now();

    @Column(name = "golden_record_id")
    private Long goldenRecordId;

    @Column(name = "match_status", nullable = false)
    private String matchStatus = "PENDING";
}
