package com.twinrivers.member_service.controller;

import com.twinrivers.member_service.dto.MemberExportPageRequest;
import com.twinrivers.member_service.entity.AssessmentMember;
import com.twinrivers.member_service.service.AssessmentMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/members")
@RequiredArgsConstructor
public class MemberController {

    private final AssessmentMemberService service;

    @GetMapping("/{memberId}")
    public ResponseEntity<AssessmentMember> getMember(
            @RequestHeader(value = "X-Tenant-Id",
                    defaultValue = "twin-rivers") String tenantId,
            @PathVariable String memberId) {

        return ResponseEntity.ok(
                service.getMember(tenantId, memberId));
    }

    @GetMapping
    public ResponseEntity<List<AssessmentMember>> searchMembers(
            @RequestHeader(value = "X-Tenant-Id",
                    defaultValue = "twin-rivers") String tenantId,
            @RequestParam String careManager) {

        return ResponseEntity.ok(
                service.searchByCareManager(tenantId, careManager));
    }
}