
package com.twinrivers.member_service.controller;

import com.twinrivers.member_service.dto.ClaimIngestionResult;
import com.twinrivers.member_service.dto.ClaimRequest;
import com.twinrivers.member_service.service.ClaimService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/claims")
@RequiredArgsConstructor
public class ClaimController {

    private final ClaimService claimService;

    @PostMapping
    public ClaimIngestionResult ingestClaim(
            @RequestHeader("X-Tenant-Id") String tenantId,
            @Valid @RequestBody ClaimRequest request) {

        return claimService.ingestClaim(tenantId, request);
    }
}
