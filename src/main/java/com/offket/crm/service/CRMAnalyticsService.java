package com.offket.crm.service;

import java.util.Map;

public interface CRMAnalyticsService {
    Map<String, Object> getCRMStatistics();
    Map<String, Object> getSalesStatistics();
    Map<String, Object> getLeadsStatistics();
    Map<String, Object> getDealsStatistics();
    Map<String, Object> getTicketsStatistics();
}

