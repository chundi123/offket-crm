package com.offket.dealservice.service;

import com.offket.dealservice.dto.RevenueRequest;
import com.offket.dealservice.dto.RevenueResponse;
import java.util.List;

public interface RevenueService {
    RevenueResponse add(Long dealId, RevenueRequest request);
    List<RevenueResponse> listByDeal(Long dealId);
    void delete(Long revenueId);
}

