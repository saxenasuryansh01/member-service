package com.twinrivers.member_service.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class MemberExportPageRequest {

    private String feedId = "twin-rivers-members";
    private Integer pageNumber;
    private LocalDate snapshotDate;
    private List<MemberRecordInput> members;

    @Getter
    @Setter
    public static class MemberRecordInput {
        private String member_id;
        private String first_name;
        private String last_name;
        private String sex;
        private Integer birth_year;
        private String preferred_language;
        private String phone;
        private String care_manager;
        private Double risk_score;
        private List<String> open_gaps;
        private String last_contact_at;
        private String last_contact_outcome;
        private ContactPrefs contact_prefs;
        private String deceased_date;
    }

    @Getter
    @Setter
    public static class ContactPrefs {
        private Boolean phone;
        private Boolean sms;
        private Boolean do_not_contact;
    }
}