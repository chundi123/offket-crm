package com.offket.leadservice.service;

import com.offket.leadservice.model.Lead;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;

@Service
public class AiLeadScoringService {

    /**
     * Deterministic scoring model:
     *  - Base score from completeness of contact fields
     *  - Boost for known company and value
     *  - Penalty for missing email/phone
     *  - Probability factored to adjust score
     */
    public Lead score(Lead lead) {
        BigDecimal score = BigDecimal.valueOf(30);
        StringBuilder reason = new StringBuilder("Base:30");

        if (lead.getEmail() != null && !lead.getEmail().isBlank()) {
            score = score.add(BigDecimal.valueOf(15));
            reason.append(" +email");
        } else {
            score = score.subtract(BigDecimal.valueOf(10));
            reason.append(" -no_email");
        }

        if (lead.getPhone() != null && !lead.getPhone().isBlank()) {
            score = score.add(BigDecimal.valueOf(10));
            reason.append(" +phone");
        }

        if (lead.getCompany() != null && !lead.getCompany().isBlank()) {
            score = score.add(BigDecimal.valueOf(10));
            reason.append(" +company");
        }

        if (lead.getValueAmount() != null && lead.getValueAmount().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal capped = lead.getValueAmount().min(BigDecimal.valueOf(100000));
            BigDecimal valueBoost = capped.divide(BigDecimal.valueOf(100000), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(20));
            score = score.add(valueBoost);
            reason.append(" +value");
        }

        if (lead.getProbability() != null) {
            BigDecimal probBoost = lead.getProbability()
                    .min(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(15));
            score = score.add(probBoost);
            reason.append(" +prob");
        }

        score = score.max(BigDecimal.ZERO).min(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP);
        lead.setScore(score);
        lead.setScoreReason(reason.toString());
        return lead;
    }
}

