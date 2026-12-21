package com.twinrivers.member_service.service;

import com.twinrivers.member_service.dto.MemberExportPageRequest;
import com.twinrivers.member_service.entity.AssessmentMember;
import com.twinrivers.member_service.repository.AssessmentMemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssessmentMemberServiceTest {

    @Mock
    private AssessmentMemberRepository repository;

    @InjectMocks
    private AssessmentMemberService service;

    @Test
    void firstImportInsertsMember() {
        MemberExportPageRequest request = request(
                "SYN-TEST-001", LocalDate.of(2026, 12, 11));

        when(repository.findByTenantIdAndMemberId(
                "twin-rivers", "SYN-TEST-001"))
                .thenReturn(Optional.empty());

        var result = service.ingest("twin-rivers", request);

        assertEquals(1, result.getInserted());
        assertEquals(0, result.getRejected());
        verify(repository, times(1)).save(any(AssessmentMember.class));
    }

    @Test
    void replayOfSameSnapshotDoesNotInsertOrUpdate() {
        MemberExportPageRequest request = request(
                "SYN-TEST-001", LocalDate.of(2026, 12, 11));

        AssessmentMember existing = eligibleMember(
                "SYN-TEST-001", 70, "CBP");

        existing.setSnapshotDate(LocalDate.of(2026, 12, 11));

        when(repository.findByTenantIdAndMemberId(
                "twin-rivers", "SYN-TEST-001"))
                .thenReturn(Optional.of(existing));

        var result = service.ingest("twin-rivers", request);

        assertEquals(0, result.getInserted());
        assertEquals(0, result.getUpdated());
        assertEquals(1, result.getUnchanged());
        verify(repository, never()).save(any());
    }

    @Test
    void outreachExcludesDncDeceasedAndUncontactableMembers() {
        AssessmentMember eligible =
                eligibleMember("MEMBER-1", 90, "CBP,GSD");

        AssessmentMember dnc =
                eligibleMember("MEMBER-2", 99, "CBP");
        dnc.setDoNotContact(true);

        AssessmentMember deceased =
                eligibleMember("MEMBER-3", 99, "CBP");
        deceased.setDeceasedDate(LocalDate.of(2026, 11, 3));

        AssessmentMember noValidPhone =
                eligibleMember("MEMBER-4", 99, "CBP");
        noValidPhone.setPhone("N/A");

        when(repository.findByTenantIdAndCareManagerIgnoreCase(
                "twin-rivers", "Ito M."))
                .thenReturn(List.of(
                        eligible, dnc, deceased, noValidPhone));

        List<AssessmentMember> result =
                service.getOutreachList("twin-rivers", "Ito M.");

        assertEquals(1, result.size());
        assertEquals("MEMBER-1", result.get(0).getMemberId());
    }

    @Test
    void higherRiskMemberRanksAheadWhenOtherFactorsAreSimilar() {
        AssessmentMember highRisk =
                eligibleMember("MEMBER-HIGH", 95, "CBP");

        AssessmentMember lowRisk =
                eligibleMember("MEMBER-LOW", 40, "CBP");

        when(repository.findByTenantIdAndCareManagerIgnoreCase(
                "twin-rivers", "Ito M."))
                .thenReturn(List.of(lowRisk, highRisk));

        List<AssessmentMember> result =
                service.getOutreachList("twin-rivers", "Ito M.");

        assertEquals("MEMBER-HIGH", result.get(0).getMemberId());
        assertEquals("MEMBER-LOW", result.get(1).getMemberId());
    }

    private MemberExportPageRequest request(
            String memberId, LocalDate snapshotDate) {

        MemberExportPageRequest.MemberRecordInput input =
                new MemberExportPageRequest.MemberRecordInput();

        input.setMember_id(memberId);
        input.setFirst_name("Test");
        input.setLast_name("Member");
        input.setPhone("9876543210");
        input.setCare_manager("Ito M.");
        input.setRisk_score(70.0);
        input.setOpen_gaps(List.of("CBP"));
        input.setContact_prefs(new MemberExportPageRequest.ContactPrefs());
        input.getContact_prefs().setPhone(true);
        input.getContact_prefs().setSms(false);
        input.getContact_prefs().setDo_not_contact(false);

        MemberExportPageRequest request =
                new MemberExportPageRequest();

        request.setSnapshotDate(snapshotDate);
        request.setPageNumber(1);
        request.setMembers(List.of(input));

        return request;
    }

    private AssessmentMember eligibleMember(
            String memberId, double risk, String gaps) {

        AssessmentMember member = new AssessmentMember();
        member.setTenantId("twin-rivers");
        member.setMemberId(memberId);
        member.setCareManager("Ito M.");
        member.setPhone("9876543210");
        member.setPhoneAllowed(true);
        member.setSmsAllowed(false);
        member.setDoNotContact(false);
        member.setRiskScore(BigDecimal.valueOf(risk));
        member.setOpenGaps(gaps);
        member.setLastContactAt(
                Instant.parse("2026-10-01T10:00:00Z"));
        member.setSnapshotDate(LocalDate.of(2026, 12, 11));

        return member;
    }
}