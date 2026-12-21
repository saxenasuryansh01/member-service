
package com.twinrivers.member_service.dto;

import java.time.Instant;
import java.time.LocalDate;

public record GoldenRecordResponse(

        Long id,

        String fullName,

        LocalDate dateOfBirth,

        String phone,

        String email,

        String address,

        boolean doNotContact,

        LocalDate deceasedDate,

        Instant lastEventAt
) {
}
