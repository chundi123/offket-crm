package com.offket.dealservice.service;

import com.offket.dealservice.dto.DealRequest;
import com.offket.dealservice.dto.DealResponse;
import com.offket.dealservice.dto.DealUpdateRequest;
import java.util.List;

public interface DealService {
    DealResponse create(DealRequest request);
    DealResponse update(Long id, DealUpdateRequest request);
    DealResponse get(Long id);
    List<DealResponse> list();
    void delete(Long id);
}

