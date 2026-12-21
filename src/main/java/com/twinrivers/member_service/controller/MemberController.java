
package com.twinrivers.member_service.controller;

import com.twinrivers.member_service.dto.MemberSearchRequest;
import com.twinrivers.member_service.entity.Member;
import com.twinrivers.member_service.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.twinrivers.member_service.dto.MemberMapper;
import com.twinrivers.member_service.dto.MemberResponse;
import jakarta.validation.Valid;
import com.twinrivers.member_service.service.IdempotencyService;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@RestController
@RequestMapping("/api/v1/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;
    private final IdempotencyService idempotencyService;
    private final ObjectMapper objectMapper;

    @PostMapping
    public ResponseEntity<MemberResponse> saveMember(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody Member member) throws Exception {

        String requestBody = objectMapper.writeValueAsString(member);

        JavaType responseType = objectMapper.getTypeFactory()
                .constructType(MemberResponse.class);

        MemberResponse response = idempotencyService.execute(
                idempotencyKey,
                requestBody,
                responseType,
                () -> {
                    Member savedMember = memberService.saveMember(member);
                    return MemberMapper.toResponse(savedMember);
                }
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<MemberResponse>> saveAllMembers(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody List<@Valid Member> members) throws Exception {

        String requestBody = objectMapper.writeValueAsString(members);

        JavaType responseType = objectMapper.getTypeFactory()
                .constructCollectionType(List.class, MemberResponse.class);

        List<MemberResponse> response = idempotencyService.execute(
                idempotencyKey,
                requestBody,
                responseType,
                () -> memberService.saveAllMembers(members)
                        .stream()
                        .map(MemberMapper::toResponse)
                        .toList()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MemberResponse> getMemberById(
            @PathVariable Long id) {

        return memberService.getMemberById(id)
                .map(MemberMapper::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<Page<MemberResponse>> getAllMembers(Pageable pageable) {

        Page<MemberResponse> response = memberService
                .getAllMembers(pageable)
                .map(MemberMapper::toResponse);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MemberResponse> updateMember(
            @PathVariable Long id,
            @Valid @RequestBody Member member) {

        Member updatedMember = memberService.updateMember(id, member);

        return ResponseEntity.ok(MemberMapper.toResponse(updatedMember));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMember(@PathVariable Long id) {

        if (memberService.deleteMember(id)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }

    @GetMapping("/sorted")
    public ResponseEntity<List<MemberResponse>> getMembersSorted(
            @RequestParam(defaultValue = "fullName") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        List<MemberResponse> response = memberService
                .getMembersSorted(sortBy, direction)
                .stream()
                .map(MemberMapper::toResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/cursor")
    public ResponseEntity<List<MemberResponse>> getMembersByCursor(
            @RequestParam(defaultValue = "0") Long lastId,
            @RequestParam(defaultValue = "20") int size) {

        if (lastId < 0 || size < 1 || size > 100) {
            return ResponseEntity.badRequest().build();
        }

        List<MemberResponse> response = memberService
                .getMembersByCursor(lastId, size)
                .stream()
                .map(MemberMapper::toResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/search")
    public ResponseEntity<Page<MemberResponse>> searchMembers(
            @Valid @RequestBody MemberSearchRequest request,
            Pageable pageable) {

        Page<MemberResponse> response = memberService
                .searchMembers(request.getKeyword(), pageable)
                .map(MemberMapper::toResponse);

        return ResponseEntity.ok(response);
    }
}
