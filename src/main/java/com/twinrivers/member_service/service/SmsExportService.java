
package com.twinrivers.member_service.service;

import com.twinrivers.member_service.entity.AssessmentMember;
import com.twinrivers.member_service.repository.AssessmentMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class SmsExportService {

    private final AssessmentMemberRepository repository;

    private static final Pattern VALID_PHONE =
            Pattern.compile("^[0-9]{10,15}$");

    public record SmsRecipient(
            String memberReference,
            String phoneNumber
    ) {}

    public record MailFollowUp(
            String memberReference,
            String exclusionReason
    ) {}

    @Transactional(readOnly = true)
    public List<SmsRecipient> getSmsRecipients(String tenantId) {
        return repository.findByTenantId(tenantId)
                .stream()
                .filter(this::isEligibleForSms)
                .map(member -> new SmsRecipient(
                        member.getMemberId(),
                        normalizePhone(member.getPhone())
                ))
                .sorted((a, b) ->
                        a.memberReference().compareTo(b.memberReference()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MailFollowUp> getMailFollowUps(String tenantId) {
        return repository.findByTenantId(tenantId)
                .stream()
                .filter(member ->
                        !member.isDoNotContact()
                                && member.getDeceasedDate() == null
                                && (isWrongNumber(member)
                                || !isValidPhone(member.getPhone())))
                .map(member -> new MailFollowUp(
                        member.getMemberId(),
                        getPhoneExclusionReason(member)
                ))
                .sorted((a, b) ->
                        a.memberReference().compareTo(b.memberReference()))
                .toList();
    }

    private boolean isEligibleForSms(AssessmentMember member) {
        return member.isSmsAllowed()
                && !member.isDoNotContact()
                && member.getDeceasedDate() == null
                && !isWrongNumber(member)
                && isValidPhone(member.getPhone());
    }

    private boolean isWrongNumber(AssessmentMember member) {
        return member.getLastContactOutcome() != null
                && member.getLastContactOutcome()
                .trim()
                .equalsIgnoreCase("wrong_number");
    }

    private String getPhoneExclusionReason(AssessmentMember member) {
        return isWrongNumber(member)
                ? "WRONG_NUMBER"
                : "INVALID_OR_MISSING_PHONE";
    }

    private boolean isValidPhone(String phone) {
        return VALID_PHONE.matcher(normalizePhone(phone)).matches();
    }

    private String normalizePhone(String phone) {
        return phone == null ? "" : phone.replaceAll("\\D", "");
    }
}
