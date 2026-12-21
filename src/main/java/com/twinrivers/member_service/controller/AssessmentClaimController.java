package com.twinrivers.member_service.controller;

import com.twinrivers.member_service.dto.ClaimImportRequest;
import com.twinrivers.member_service.entity.AssessmentClaim;
import com.twinrivers.member_service.service.AssessmentClaimService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/claims")
@RequiredArgsConstructor
public class AssessmentClaimController {

    private final AssessmentClaimService service;

    @PostMapping("/ingest")
    public ResponseEntity<Map<String, Integer>> ingest(
            @RequestHeader(value = "X-Tenant-Id",
                    defaultValue = "twin-rivers") String tenantId,
            @RequestBody ClaimImportRequest request) {

        int inserted = service.importClaims(tenantId, request);
        return ResponseEntity.ok(Map.of("inserted", inserted));
    }

    @GetMapping("/{memberId}")
    public ResponseEntity<List<AssessmentClaim>> getClaims(
            @RequestHeader(value = "X-Tenant-Id",
                    defaultValue = "twin-rivers") String tenantId,
            @PathVariable String memberId) {

        return ResponseEntity.ok(
                service.getClaims(tenantId, memberId));
    }
}