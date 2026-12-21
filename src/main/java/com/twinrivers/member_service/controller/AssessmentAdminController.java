package com.twinrivers.member_service.controller;

import com.twinrivers.member_service.repository.AssessmentClaimRepository;
import com.twinrivers.member_service.repository.AssessmentMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AssessmentAdminController {

    private final AssessmentMemberRepository memberRepository;
    private final AssessmentClaimRepository claimRepository;

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status(
            @RequestHeader(value = "X-Tenant-Id",
                    defaultValue = "twin-rivers") String tenantId) {

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("tenant", tenantId);
        result.put("memberCount",
                memberRepository.countByTenantId(tenantId));
        result.put("claimCount",
                claimRepository.countByTenantId(tenantId));
        result.put("lastIngestedAt",
                memberRepository.findLastIngestedAt(tenantId));
        result.put("status", "UP");

        return ResponseEntity.ok(result);
    }
}