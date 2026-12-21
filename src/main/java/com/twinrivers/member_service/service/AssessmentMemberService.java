package com.twinrivers.member_service.service;

import com.twinrivers.member_service.dto.IngestionSummary;
import com.twinrivers.member_service.dto.MemberExportPageRequest;
import com.twinrivers.member_service.entity.AssessmentMember;
import com.twinrivers.member_service.repository.AssessmentMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class AssessmentMemberService {

    private final AssessmentMemberRepository repository;

    private static final Pattern VALID_PHONE =
            Pattern.compile("^[0-9]{10,15}$");

    @Transactional
    public IngestionSummary ingest(
            String tenantId,
            MemberExportPageRequest request) {

        if (request.getSnapshotDate() == null) {
            throw new IllegalArgumentException(
                    "snapshotDate is required");
        }

        if (request.getMembers() == null) {
            throw new IllegalArgumentException(
                    "members list is required");
        }

        int inserted = 0;
        int updated = 0;
        int unchanged = 0;
        int rejected = 0;

        for (MemberExportPageRequest.MemberRecordInput input
                : request.getMembers()) {
            try {
                if (input.getMember_id() == null
                        || input.getMember_id().isBlank()) {
                    rejected++;
                    continue;
                }

                Optional<AssessmentMember> existing =
                        repository.findByTenantIdAndMemberId(
                                tenantId, input.getMember_id());

                if (existing.isEmpty()) {
                    AssessmentMember member = new AssessmentMember();
                    member.setTenantId(tenantId);
                    member.setMemberId(input.getMember_id());
                    member.setCreatedAt(Instant.now());
                    applyInput(member, input, request.getSnapshotDate(),
                            false);
                    repository.save(member);
                    inserted++;
                } else {
                    AssessmentMember member = existing.get();

                    // Same or older snapshot is a replay/stale delivery.
                    if (!request.getSnapshotDate()
                            .isAfter(member.getSnapshotDate())) {
                        unchanged++;
                        continue;
                    }

                    applyInput(member, input, request.getSnapshotDate(),
                            true);
                    updated++;
                }
            } catch (RuntimeException ex) {
                // Reject this record without logging member data.
                rejected++;
            }
        }

        return new IngestionSummary(
                request.getMembers().size(),
                inserted,
                updated,
                unchanged,
                rejected,
                "Page processed"
        );
    }

    private void applyInput(
            AssessmentMember member,
            MemberExportPageRequest.MemberRecordInput input,
            LocalDate snapshotDate,
            boolean existingRecord) {

        setIfPresent(input.getFirst_name(), member::setFirstName);
        setIfPresent(input.getLast_name(), member::setLastName);
        setIfPresent(input.getSex(), member::setSex);
        if (input.getBirth_year() != null) {
            member.setBirthYear(input.getBirth_year());
        }
        setIfPresent(input.getPreferred_language(),
                member::setPreferredLanguage);
        setIfPresent(input.getPhone(), member::setPhone);
        setIfPresent(input.getCare_manager(), member::setCareManager);

        if (input.getRisk_score() != null) {
            member.setRiskScore(
                    BigDecimal.valueOf(input.getRisk_score()));
        }

        if (input.getOpen_gaps() != null) {
            member.setOpenGaps(
                    String.join(",", input.getOpen_gaps()));
        }

        if (input.getLast_contact_at() != null
                && !input.getLast_contact_at().isBlank()) {
            member.setLastContactAt(
                    Instant.parse(input.getLast_contact_at()));
        }

        setIfPresent(input.getLast_contact_outcome(),
                member::setLastContactOutcome);

        if (input.getContact_prefs() != null) {
            MemberExportPageRequest.ContactPrefs prefs =
                    input.getContact_prefs();

            if (prefs.getPhone() != null) {
                member.setPhoneAllowed(prefs.getPhone());
            }
            if (prefs.getSms() != null) {
                member.setSmsAllowed(prefs.getSms());
            }

            // Consent is a hard restriction: once true, never clear it
            // from a later partial or conflicting source export.
            if (Boolean.TRUE.equals(prefs.getDo_not_contact())) {
                member.setDoNotContact(true);
            } else if (!existingRecord
                    && prefs.getDo_not_contact() != null) {
                member.setDoNotContact(false);
            }
        }

        if (input.getDeceased_date() != null
                && !input.getDeceased_date().isBlank()) {
            LocalDate incomingDate =
                    LocalDate.parse(input.getDeceased_date());

            if (member.getDeceasedDate() == null
                    || incomingDate.isBefore(member.getDeceasedDate())) {
                member.setDeceasedDate(incomingDate);
            }
        }

        member.setSnapshotDate(snapshotDate);
        member.setUpdatedAt(Instant.now());
    }

    private void setIfPresent(
            String value,
            java.util.function.Consumer<String> setter) {
        if (value != null && !value.isBlank()) {
            setter.accept(value);
        }
    }

    @Transactional(readOnly = true)
    public AssessmentMember getMember(
            String tenantId, String memberId) {
        return repository.findByTenantIdAndMemberId(tenantId, memberId)
                .orElseThrow(() ->
                        new NoSuchElementException("Member not found"));
    }

    @Transactional(readOnly = true)
    public List<AssessmentMember> searchByCareManager(
            String tenantId, String careManager) {
        return repository.findByTenantIdAndCareManagerIgnoreCase(
                tenantId, careManager);
    }

    @Transactional(readOnly = true)
    public List<AssessmentMember> getOutreachList(
            String tenantId, String careManager) {

        return repository.findByTenantIdAndCareManagerIgnoreCase(
                        tenantId, careManager)
                .stream()
                .filter(this::isContactable)
                .sorted(
                    Comparator.comparingDouble(this::priorityScore)
                            .reversed()
                            .thenComparing(AssessmentMember::getMemberId)
                )
                .toList();
    }

    private boolean isContactable(AssessmentMember member) {
        if (member.isDoNotContact()
                || member.getDeceasedDate() != null) {
            return false;
        }

        String digits = member.getPhone() == null
                ? ""
                : member.getPhone().replaceAll("\\D", "");

        boolean hasValidPhone = VALID_PHONE.matcher(digits).matches();

        boolean phoneAvailable =
                member.isPhoneAllowed() && hasValidPhone;
        boolean smsAvailable =
                member.isSmsAllowed() && hasValidPhone;

        return phoneAvailable || smsAvailable;
    }

    private double priorityScore(AssessmentMember member) {
        double risk = member.getRiskScore() == null
                ? 0.0
                : member.getRiskScore().doubleValue();

        int gapCount = member.getOpenGaps() == null
                || member.getOpenGaps().isBlank()
                ? 0
                : member.getOpenGaps().split(",").length;

        long daysSinceContact = member.getLastContactAt() == null
                ? 30
                : Math.max(0, ChronoUnit.DAYS.between(
                        member.getLastContactAt(), Instant.now()));

        double recencyScore =
                Math.min(daysSinceContact, 30) / 3.0;

        // Transparent assumption: risk is the main factor,
        // followed by open gaps and time since last contact.
        return (risk * 0.70)
                + (Math.min(gapCount, 5) * 5.0)
                + recencyScore;
    }

    @Transactional(readOnly = true)
    public long countMembers(String tenantId) {
        return repository.countByTenantId(tenantId);
    }
}