package com.twinrivers.member_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;

public record MemberExportRequest(

        @NotBlank @Size(max = 150) String sourceRecordId,

        @Size(max = 150) String sourceMemberId,

        @NotNull Instant eventAt,

        @NotBlank @Size(max = 150) String fullName,

        @NotNull LocalDate dateOfBirth,

        @Size(max = 30) String phone,

        @Email @Size(max = 150) String email,

        @Size(max = 500) String address,

        Boolean doNotContact,

        LocalDate deceasedDate

) {
}
