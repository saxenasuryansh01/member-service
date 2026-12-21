package com.twinrivers.member_service.controller;

import com.twinrivers.member_service.dto.IngestionSummary;
import com.twinrivers.member_service.dto.MemberExportPageRequest;
import com.twinrivers.member_service.entity.AssessmentMember;
import com.twinrivers.member_service.service.AssessmentMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AssessmentIngestionController {

    private final AssessmentMemberService service;

    @PostMapping("/admin/ingest")
    public ResponseEntity<IngestionSummary> ingestMembers(
            @RequestHeader(value = "X-Tenant-Id",
                    defaultValue = "twin-rivers") String tenantId,
            @RequestBody MemberExportPageRequest request) {

        return ResponseEntity.ok(service.ingest(tenantId, request));
    }

    @GetMapping("/outreach/{careManager}")
    public ResponseEntity<List<AssessmentMember>> outreach(
            @RequestHeader(value = "X-Tenant-Id",
                    defaultValue = "twin-rivers") String tenantId,
            @PathVariable String careManager) {

        return ResponseEntity.ok(
                service.getOutreachList(tenantId, careManager));
    }
}