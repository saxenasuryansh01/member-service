package com.twinrivers.member_service.dto;

import com.twinrivers.member_service.entity.Member;

public class MemberMapper {

    public static MemberResponse toResponse(Member member) {

        MemberResponse response = new MemberResponse();

        response.setId(member.getId());
        response.setFullName(member.getFullName());
        response.setDateOfBirth(member.getDateOfBirth());
        response.setEmail(member.getEmail());
        response.setDoNotContact(member.getDoNotContact());
        response.setDeceasedDate(member.getDeceasedDate());

        return response;
    }
}