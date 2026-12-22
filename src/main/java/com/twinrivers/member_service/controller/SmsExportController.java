
package com.twinrivers.member_service.controller;

import com.twinrivers.member_service.service.SmsExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/exports")
@RequiredArgsConstructor
public class SmsExportController {

    private final SmsExportService smsExportService;

    @GetMapping(value = "/sms", produces = "text/csv")
    public ResponseEntity<String> exportSms(
            @RequestHeader(value = "X-Tenant-Id",
                    defaultValue = "twin-rivers") String tenantId) {

        var recipients = smsExportService.getSmsRecipients(tenantId);

        StringBuilder csv = new StringBuilder();
        csv.append("member_reference,phone_number\n");

        for (var recipient : recipients) {
            csv.append(csvEscape(recipient.memberReference()))
                    .append(",")
                    .append(csvEscape(recipient.phoneNumber()))
                    .append("\n");
        }

        return csvResponse(csv.toString(), "sms-export.csv");
    }

    @GetMapping(value = "/sms/mail-follow-up", produces = "text/csv")
    public ResponseEntity<String> exportMailFollowUp(
            @RequestHeader(value = "X-Tenant-Id",
                    defaultValue = "twin-rivers") String tenantId) {

        var followUps = smsExportService.getMailFollowUps(tenantId);

        StringBuilder csv = new StringBuilder();
        csv.append("member_reference,exclusion_reason\n");

        for (var followUp : followUps) {
            csv.append(csvEscape(followUp.memberReference()))
                    .append(",")
                    .append(csvEscape(followUp.exclusionReason()))
                    .append("\n");
        }

        return csvResponse(csv.toString(), "mail-follow-up.csv");
    }

    private ResponseEntity<String> csvResponse(
            String csv, String filename) {

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + filename + "\"")
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(csv);
    }

    private String csvEscape(String value) {

        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
