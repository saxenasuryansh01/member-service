
package com.twinrivers.member_service.dto;

public record ClaimIngestionResult(
        String claimId,
        boolean inserted,
        String processingStatus,
        String message
) {
}
