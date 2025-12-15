package com.offket.dealservice.service;

import com.offket.dealservice.model.Deal;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;

@Service
public class AiDealProbabilityService {

    /**
     * Deterministic probability model based on stage, amount, expected close horizon, and owner presence.
     */
    public Deal score(Deal deal) {
        double base = 20.0;
        StringBuilder reason = new StringBuilder("base:20");

        if (deal.getStage() != null) {
            if (deal.getStage().isWon()) {
                base = 100.0;
                reason.append(" stage:won");
            } else if (deal.getStage().isLost()) {
                base = 5.0;
                reason.append(" stage:lost");
            } else {
                base += Math.min(30, deal.getStage().getSortOrder() * 5);
                reason.append(" stage:").append(deal.getStage().getName());
                base += Math.min(25.0, deal.getStage().getDefaultProbability());
            }
        }

        if (deal.getAmount() != null && deal.getAmount().doubleValue() > 0) {
            double amtBoost = Math.min(20.0, Math.log10(deal.getAmount().doubleValue() + 1) * 6);
            base += amtBoost;
            reason.append(" +amount");
        }

        if (deal.getOwnerUserId() != null) {
            base += 5.0;
            reason.append(" +owner");
        } else {
            base -= 5.0;
            reason.append(" -no_owner");
        }

        if (deal.getExpectedCloseDate() != null) {
            long days = java.time.temporal.ChronoUnit.DAYS.between(java.time.LocalDate.now(), deal.getExpectedCloseDate());
            if (days < 0) {
                base -= 10.0;
                reason.append(" -past_due");
            } else if (days <= 30) {
                base += 10.0;
                reason.append(" +near_close");
            } else if (days > 120) {
                base -= 5.0;
                reason.append(" -far_out");
            }
        }

        double bounded = Math.max(1.0, Math.min(99.0, base));
        BigDecimal probability = BigDecimal.valueOf(bounded).setScale(2, RoundingMode.HALF_UP);
        deal.setAiCloseProbability(probability);
        deal.setAiReason(reason.toString());
        return deal;
    }
}

