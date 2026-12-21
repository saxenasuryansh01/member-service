
package com.twinrivers.member_service.service;

import com.twinrivers.member_service.dto.IngestionResult;
import com.twinrivers.member_service.dto.MemberExportRequest;
import com.twinrivers.member_service.entity.FeedCheckpoint;
import com.twinrivers.member_service.entity.GoldenRecord;
import com.twinrivers.member_service.entity.SourceRecord;
import com.twinrivers.member_service.repository.FeedCheckpointRepository;
import com.twinrivers.member_service.repository.SourceRecordRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FeedIngestionService {

    private final SourceRecordRepository sourceRecordRepository;
    private final FeedCheckpointRepository checkpointRepository;
    private final GoldenRecordMergeService goldenRecordMergeService;
    private final ObjectMapper objectMapper;

    @Transactional
    public IngestionResult ingestMembers(
            String tenantId,
            String feedId,
            Long pageNumber,
            List<MemberExportRequest> records) {

        if (pageNumber == null || pageNumber < 1) {
            throw new IllegalArgumentException("Invalid page number");
        }

        int inserted = 0;
        int duplicates = 0;

        for (MemberExportRequest request : records) {

            boolean alreadyExists =
                    sourceRecordRepository
                            .existsByTenantIdAndFeedIdAndSourceRecordId(
                                    tenantId,
                                    feedId,
                                    request.sourceRecordId()
                            );

            if (alreadyExists) {
                duplicates++;
                continue;
            }

            SourceRecord sourceRecord = new SourceRecord();

            sourceRecord.setTenantId(tenantId);
            sourceRecord.setFeedId(feedId);
            sourceRecord.setSourceRecordId(request.sourceRecordId());
            sourceRecord.setSourceMemberId(request.sourceMemberId());
            sourceRecord.setEventAt(request.eventAt());
            sourceRecord.setPayload(objectMapper.writeValueAsString(request));
            sourceRecord.setIngestedAt(Instant.now());

            try {
                GoldenRecord goldenRecord =
                        goldenRecordMergeService.merge(tenantId, request);

                sourceRecord.setGoldenRecordId(goldenRecord.getId());
                sourceRecord.setMatchStatus("MATCHED");

            } catch (IllegalStateException exception) {

                // Keep ambiguous records for manual review.
                sourceRecord.setMatchStatus("MANUAL_REVIEW");
            }

            sourceRecordRepository.save(sourceRecord);
            inserted++;
        }

        FeedCheckpoint checkpoint =
                checkpointRepository.findByTenantIdAndFeedId(tenantId, feedId)
                        .orElseGet(FeedCheckpoint::new);

        checkpoint.setTenantId(tenantId);
        checkpoint.setFeedId(feedId);
        checkpoint.setLastSuccessfulPage(
                Math.max(checkpoint.getLastSuccessfulPage(), pageNumber)
        );
        checkpoint.setStatus("SUCCESS");
        checkpoint.setLastError(null);
        checkpoint.setUpdatedAt(Instant.now());

        checkpointRepository.save(checkpoint);

        return new IngestionResult(records.size(), inserted, duplicates);
    }

    @Transactional
    public void markFeedFailed(
            String tenantId,
            String feedId,
            String errorMessage) {

        FeedCheckpoint checkpoint =
                checkpointRepository.findByTenantIdAndFeedId(tenantId, feedId)
                        .orElseGet(FeedCheckpoint::new);

        checkpoint.setTenantId(tenantId);
        checkpoint.setFeedId(feedId);
        checkpoint.setStatus("FAILED");

        checkpoint.setLastError(
                errorMessage == null
                        ? "Feed processing failed"
                        : errorMessage.substring(
                        0,
                        Math.min(500, errorMessage.length())
                )
        );

        checkpoint.setUpdatedAt(Instant.now());

        checkpointRepository.save(checkpoint);
    }
}
