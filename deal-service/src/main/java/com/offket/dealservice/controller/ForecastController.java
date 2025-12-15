package com.offket.dealservice.controller;

import com.offket.dealservice.dto.ForecastResponse;
import com.offket.dealservice.service.ForecastService;
import java.time.YearMonth;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/forecast")
@RequiredArgsConstructor
public class ForecastController {

    private final ForecastService forecastService;

    @GetMapping
    public ResponseEntity<List<ForecastResponse>> forecast(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth start,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth end) {
        return ResponseEntity.ok(forecastService.forecast(start, end));
    }
}

