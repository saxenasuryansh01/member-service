package com.twinrivers.member_service.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
public class MemberResponse {

    private Long id;
    private String fullName;
    private LocalDate dateOfBirth;
    private String email;
    private Boolean doNotContact;
    private LocalDate deceasedDate;
    private Long version;
}