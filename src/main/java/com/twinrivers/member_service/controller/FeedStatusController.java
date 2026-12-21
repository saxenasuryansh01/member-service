
package com.twinrivers.member_service.controller;

import com.twinrivers.member_service.entity.FeedCheckpoint;
import com.twinrivers.member_service.repository.FeedCheckpointRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/ingestion")
@RequiredArgsConstructor
public class FeedStatusController {

    private final FeedCheckpointRepository feedCheckpointRepository;

    @GetMapping("/{feedId}/status")
    public FeedCheckpoint getFeedStatus(
            @RequestHeader("X-Tenant-Id") String tenantId,
            @PathVariable String feedId) {

        return feedCheckpointRepository
                .findByTenantIdAndFeedId(tenantId, feedId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Feed checkpoint not found"
                ));
    }
}
