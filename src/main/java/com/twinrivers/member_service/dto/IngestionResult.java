package com.twinrivers.member_service.dto;

public record IngestionResult(int received, int inserted, int duplicates) {
}
