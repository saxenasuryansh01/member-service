
package com.twinrivers.member_service.controller;

import com.twinrivers.member_service.dto.GoldenRecordResponse;
import com.twinrivers.member_service.service.GoldenRecordLookupService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/golden-records")
@RequiredArgsConstructor
public class GoldenRecordLookupController {

    private final GoldenRecordLookupService lookupService;

    @GetMapping("/{goldenRecordId}")
    public GoldenRecordResponse getMember(
            @RequestHeader("X-Tenant-Id") String tenantId,
            @PathVariable Long goldenRecordId) {

        return lookupService.getMember(
                tenantId,
                goldenRecordId
        );
    }
}
