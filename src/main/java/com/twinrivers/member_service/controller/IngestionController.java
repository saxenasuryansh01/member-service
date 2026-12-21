
package com.twinrivers.member_service.controller;

import com.twinrivers.member_service.dto.IngestionResult;
import com.twinrivers.member_service.dto.MemberExportRequest;
import com.twinrivers.member_service.service.FeedIngestionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import lombok.RequiredArgsConstructor;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ingestion")
@RequiredArgsConstructor
@Validated
public class IngestionController {

    private final FeedIngestionService feedIngestionService;


    @PostMapping("/members/{feedId}/pages/{pageNumber}")
    public IngestionResult ingestMembers(
            @RequestHeader("X-Tenant-Id") @NotBlank String tenantId,
            @PathVariable String feedId,
            @PathVariable Long pageNumber,
            @RequestBody @Valid List<@Valid MemberExportRequest> records) {

        return feedIngestionService.ingestMembers(
                tenantId,
                feedId,
                pageNumber,
                records
        );
    }

}
