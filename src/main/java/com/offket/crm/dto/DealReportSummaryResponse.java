package com.offket.crm.dto;

import java.util.Map;

public class DealReportSummaryResponse {

    private long totalDeals;
    private Map<String, Long> byStage;
    private double totalValue;
    private double wonValue;
    private double lostValue;
    private Map<String, Double> valueByOwner; // key = "userId:name"

    public long getTotalDeals() { return totalDeals; }
    public void setTotalDeals(long totalDeals) { this.totalDeals = totalDeals; }

    public Map<String, Long> getByStage() { return byStage; }
    public void setByStage(Map<String, Long> byStage) { this.byStage = byStage; }

    public double getTotalValue() { return totalValue; }
    public void setTotalValue(double totalValue) { this.totalValue = totalValue; }

    public double getWonValue() { return wonValue; }
    public void setWonValue(double wonValue) { this.wonValue = wonValue; }

    public double getLostValue() { return lostValue; }
    public void setLostValue(double lostValue) { this.lostValue = lostValue; }

    public Map<String, Double> getValueByOwner() { return valueByOwner; }
    public void setValueByOwner(Map<String, Double> valueByOwner) { this.valueByOwner = valueByOwner; }
}
