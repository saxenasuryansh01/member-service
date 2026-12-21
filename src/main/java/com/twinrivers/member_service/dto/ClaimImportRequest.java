package com.twinrivers.member_service.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ClaimImportRequest {

    private List<ClaimInput> claims;

    @Getter
    @Setter
    public static class ClaimInput {
        private String member_id;
        private String code;
        private String service_date;
        private String received_date;
        private String note;
    }
}