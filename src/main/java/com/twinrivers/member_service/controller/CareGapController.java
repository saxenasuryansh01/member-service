
package com.twinrivers.member_service.controller;

import com.twinrivers.member_service.dto.CareGapRequest;
import com.twinrivers.member_service.entity.CareGap;
import com.twinrivers.member_service.service.CareGapService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/care-gaps")
@RequiredArgsConstructor
public class CareGapController {

    private final CareGapService careGapService;

    @PostMapping("/members/{goldenRecordId}")
    public CareGap createOrUpdate(
            @RequestHeader("X-Tenant-Id") String tenantId,
            @PathVariable Long goldenRecordId,
            @Valid @RequestBody CareGapRequest request) {

        return careGapService.createOrUpdate(
                tenantId,
                goldenRecordId,
                request
        );
    }

    @GetMapping("/members/{goldenRecordId}")
    public List<CareGap> getMemberCareGaps(
            @RequestHeader("X-Tenant-Id") String tenantId,
            @PathVariable Long goldenRecordId) {

        return careGapService.getMemberCareGaps(
                tenantId,
                goldenRecordId
        );
    }

    @GetMapping("/open")
    public List<CareGap> getOpenCareGaps(
            @RequestHeader("X-Tenant-Id") String tenantId) {

        return careGapService.getOpenCareGaps(tenantId);
    }

    @GetMapping("/worklist")
    public Page<CareGap> getRankedWorklist(
            @RequestHeader("X-Tenant-Id") String tenantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return careGapService.getRankedWorklist(
                tenantId,
                page,
                size
        );
    }
}
