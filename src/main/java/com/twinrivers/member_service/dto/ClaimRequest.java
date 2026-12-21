
package com.twinrivers.member_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record ClaimRequest(

        @NotBlank
        @Size(max = 150)
        String claimId,

        @NotBlank
        @Size(max = 150)
        String sourceMemberId,

        @NotBlank
        @Size(max = 100)
        String procedureCode,

        @NotNull
        Instant serviceDate,

        @NotBlank
        @Size(max = 100)
        String qualifyingGapCode
) {
}
