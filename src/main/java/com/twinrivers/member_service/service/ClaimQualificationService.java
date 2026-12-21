
package com.twinrivers.member_service.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;

@Service
public class ClaimQualificationService {

    private static final Map<String, Set<String>> QUALIFICATION_RULES =
            Map.of(
                    "DIABETES-SCREEN",
                    Set.of("DIABETES_SCREENING"),

                    "PREVENTIVE-SCREEN",
                    Set.of("PREVENTIVE_SCREENING")
            );

    public boolean qualifies(
            String procedureCode,
            String careGapCode) {

        if (procedureCode == null || careGapCode == null) {
            return false;
        }

        Set<String> qualifyingGaps =
                QUALIFICATION_RULES.get(
                        procedureCode.trim().toUpperCase()
                );

        return qualifyingGaps != null
                && qualifyingGaps.contains(
                        careGapCode.trim().toUpperCase()
                );
    }
}
