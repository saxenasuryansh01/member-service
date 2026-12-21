
package com.twinrivers.member_service.service;

import com.twinrivers.member_service.dto.IdentityResolutionResult;
import com.twinrivers.member_service.dto.MemberExportRequest;
import com.twinrivers.member_service.entity.GoldenRecord;
import com.twinrivers.member_service.repository.GoldenRecordRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class IdentityResolutionService {

    private final GoldenRecordRepository goldenRecordRepository;

    @Value("${app.identity.auto-match-threshold:0.95}")
    private double autoMatchThreshold;

    @Value("${app.identity.manual-review-threshold:0.80}")
    private double manualReviewThreshold;

    public IdentityResolutionResult resolve(
            String tenantId,
            MemberExportRequest incoming) {

        List<GoldenRecord> candidates =
                goldenRecordRepository.findCandidates(
                        tenantId,
                        incoming.dateOfBirth()
                );

        GoldenRecord bestCandidate = null;
        double bestScore = 0.0;

        for (GoldenRecord candidate : candidates) {

            double score = calculateScore(candidate, incoming);

            if (score > bestScore) {
                bestScore = score;
                bestCandidate = candidate;
            }
        }

        if (bestCandidate != null &&
                bestScore >= autoMatchThreshold) {

            return new IdentityResolutionResult(
                    bestCandidate,
                    bestScore,
                    IdentityResolutionResult.MatchStatus.AUTO_MATCH
            );
        }

        if (bestCandidate != null &&
                bestScore >= manualReviewThreshold) {

            return new IdentityResolutionResult(
                    bestCandidate,
                    bestScore,
                    IdentityResolutionResult.MatchStatus.MANUAL_REVIEW
            );
        }

        return new IdentityResolutionResult(
                null,
                bestScore,
                IdentityResolutionResult.MatchStatus.NEW_RECORD
        );
    }

    private double calculateScore(
            GoldenRecord existing,
            MemberExportRequest incoming) {

        double totalWeight = 0.0;
        double matchedWeight = 0.0;

        if (existing.getFullName() != null &&
                incoming.fullName() != null) {

            totalWeight += 0.45;

            if (normalize(existing.getFullName())
                    .equals(normalize(incoming.fullName()))) {
                matchedWeight += 0.45;
            }
        }

        if (existing.getEmail() != null &&
                incoming.email() != null) {

            totalWeight += 0.25;

            if (existing.getEmail().equalsIgnoreCase(incoming.email())) {
                matchedWeight += 0.25;
            }
        }

        if (existing.getPhone() != null &&
                incoming.phone() != null) {

            totalWeight += 0.20;

            if (normalizePhone(existing.getPhone())
                    .equals(normalizePhone(incoming.phone()))) {
                matchedWeight += 0.20;
            }
        }

        if (existing.getAddress() != null &&
                incoming.address() != null) {

            totalWeight += 0.10;

            if (normalize(existing.getAddress())
                    .equals(normalize(incoming.address()))) {
                matchedWeight += 0.10;
            }
        }

        return totalWeight == 0
                ? 0
                : matchedWeight / totalWeight;
    }

    private String normalize(String value) {

        return Normalizer.normalize(
                        value.trim(),
                        Normalizer.Form.NFD
                )
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");
    }

    private String normalizePhone(String phone) {
        return phone.replaceAll("\\D", "");
    }
}
