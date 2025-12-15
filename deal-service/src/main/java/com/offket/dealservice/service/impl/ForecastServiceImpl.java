package com.offket.dealservice.service.impl;

import com.offket.dealservice.dto.ForecastResponse;
import com.offket.dealservice.model.Deal;
import com.offket.dealservice.repository.DealRepository;
import com.offket.dealservice.service.ForecastService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ForecastServiceImpl implements ForecastService {

    private final DealRepository dealRepository;

    private enum Category {PIPELINE, BEST_CASE, COMMIT, CLOSED}

    @Override
    public List<ForecastResponse> forecast(YearMonth start, YearMonth end) {
        LocalDate startDate = start.atDay(1);
        LocalDate endDate = end.atEndOfMonth();

        List<Deal> deals = dealRepository.findByExpectedCloseDateBetween(startDate, endDate);

        Map<YearMonth, List<Deal>> byMonth = deals.stream()
                .collect(Collectors.groupingBy(d -> YearMonth.from(d.getExpectedCloseDate() != null ? d.getExpectedCloseDate() : startDate)));

        List<ForecastResponse> result = new ArrayList<>();
        YearMonth cursor = start;
        while (!cursor.isAfter(end)) {
            List<Deal> monthDeals = byMonth.getOrDefault(cursor, List.of());
            result.add(buildResponse(cursor, monthDeals));
            cursor = cursor.plusMonths(1);
        }
        return result;
    }

    private ForecastResponse buildResponse(YearMonth period, List<Deal> deals) {
        Map<Category, BigDecimal> totals = new EnumMap<>(Category.class);
        for (Category c : Category.values()) {
            totals.put(c, BigDecimal.ZERO);
        }

        BigDecimal weighted = BigDecimal.ZERO;
        BigDecimal pipeline = BigDecimal.ZERO;

        for (Deal d : deals) {
            BigDecimal amount = d.getAmount() != null ? d.getAmount() : BigDecimal.ZERO;
            String fc = d.getForecastCategory() != null ? d.getForecastCategory().toUpperCase() : "PIPELINE";
            Category cat = switch (fc) {
                case "BEST_CASE" -> Category.BEST_CASE;
                case "COMMIT" -> Category.COMMIT;
                case "CLOSED" -> Category.CLOSED;
                default -> Category.PIPELINE;
            };
            totals.put(cat, totals.get(cat).add(amount));

            BigDecimal prob = d.getAiCloseProbability() != null ? d.getAiCloseProbability() : BigDecimal.valueOf(10);
            BigDecimal weight = prob.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            weighted = weighted.add(amount.multiply(weight));
            pipeline = pipeline.add(amount);
        }

        return ForecastResponse.builder()
                .period(period)
                .pipelineAmount(pipeline)
                .weightedAmount(weighted.setScale(2, RoundingMode.HALF_UP))
                .commitAmount(totals.get(Category.COMMIT))
                .bestCaseAmount(totals.get(Category.BEST_CASE))
                .closedAmount(totals.get(Category.CLOSED))
                .build();
    }
}

