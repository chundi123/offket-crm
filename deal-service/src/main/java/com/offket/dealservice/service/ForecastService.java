package com.offket.dealservice.service;

import com.offket.dealservice.dto.ForecastResponse;
import java.time.YearMonth;
import java.util.List;

public interface ForecastService {
    List<ForecastResponse> forecast(YearMonth start, YearMonth end);
}

