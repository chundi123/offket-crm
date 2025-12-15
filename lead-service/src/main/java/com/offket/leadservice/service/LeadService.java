package com.offket.leadservice.service;

import com.offket.leadservice.dto.LeadRequest;
import com.offket.leadservice.dto.LeadResponse;
import com.offket.leadservice.dto.LeadUpdateRequest;
import java.util.List;

public interface LeadService {
    LeadResponse create(LeadRequest request);
    LeadResponse update(Long id, LeadUpdateRequest request);
    LeadResponse get(Long id);
    List<LeadResponse> list();
    void delete(Long id);
}

