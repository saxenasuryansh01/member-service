
package com.twinrivers.member_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CareGapRequest(

        @NotBlank
        @Size(max = 100)
        String gapCode,

        @NotBlank
        @Size(max = 200)
        String gapName,

        @Size(max = 20)
        String priority,

        LocalDate dueDate
) {
}
