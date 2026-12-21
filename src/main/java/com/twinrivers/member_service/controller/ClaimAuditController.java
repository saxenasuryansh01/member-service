
package com.twinrivers.member_service.controller;

import com.twinrivers.member_service.entity.ClaimAudit;
import com.twinrivers.member_service.repository.ClaimAuditRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/claims")
@RequiredArgsConstructor
public class ClaimAuditController {

    private final ClaimAuditRepository claimAuditRepository;

    @GetMapping("/{claimId}/audit")
    public List<ClaimAudit> getClaimAuditHistory(
            @RequestHeader("X-Tenant-Id") String tenantId,
            @PathVariable String claimId) {

        return claimAuditRepository
                .findByTenantIdAndClaimIdOrderByCreatedAtAsc(
                        tenantId,
                        claimId
                );
    }
}
