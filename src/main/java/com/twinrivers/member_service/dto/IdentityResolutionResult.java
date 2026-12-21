
package com.twinrivers.member_service.dto;

import com.twinrivers.member_service.entity.GoldenRecord;

public record IdentityResolutionResult(
        GoldenRecord goldenRecord,
        double confidenceScore,
        MatchStatus status
) {

    public enum MatchStatus {
        AUTO_MATCH,
        MANUAL_REVIEW,
        NEW_RECORD
    }
}
