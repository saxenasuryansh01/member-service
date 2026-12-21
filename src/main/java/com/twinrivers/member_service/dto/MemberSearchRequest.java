package com.twinrivers.member_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemberSearchRequest {

    @NotBlank(message = "Search keyword is required")
    @Size(max = 100, message = "Search keyword cannot exceed 100 characters")
    private String keyword;
}