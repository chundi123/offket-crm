package com.offket.crm.dto;

import java.time.LocalDate;
import java.util.Map;

public class SalesReportResponse {

    private LocalDate date;
    private long totalDeals;
    private double totalOpenValue;
    private double totalWonValue;
    private double totalLostValue;
    private Map<String, Long> dealsByStage;

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public long getTotalDeals() {
        return totalDeals;
    }

    public void setTotalDeals(long totalDeals) {
        this.totalDeals = totalDeals;
    }

    public double getTotalOpenValue() {
        return totalOpenValue;
    }

    public void setTotalOpenValue(double totalOpenValue) {
        this.totalOpenValue = totalOpenValue;
    }

    public double getTotalWonValue() {
        return totalWonValue;
    }

    public void setTotalWonValue(double totalWonValue) {
        this.totalWonValue = totalWonValue;
    }

    public double getTotalLostValue() {
        return totalLostValue;
    }

    public void setTotalLostValue(double totalLostValue) {
        this.totalLostValue = totalLostValue;
    }

    public Map<String, Long> getDealsByStage() {
        return dealsByStage;
    }

    public void setDealsByStage(Map<String, Long> dealsByStage) {
        this.dealsByStage = dealsByStage;
    }
}
