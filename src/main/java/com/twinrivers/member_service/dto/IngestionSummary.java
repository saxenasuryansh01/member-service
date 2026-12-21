package com.twinrivers.member_service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class IngestionSummary {
    private int received;
    private int inserted;
    private int updated;
    private int unchanged;
    private int rejected;
    private String message;
}