package com.offket.ticketservice.service;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class TicketNumberGenerator {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private final AtomicLong counter = new AtomicLong(1);

    public String generateTicketNumber() {
        String datePrefix = LocalDateTime.now().format(DATE_FORMATTER);
        long sequence = counter.getAndIncrement();
        return String.format("TKT-%s-%06d", datePrefix, sequence);
    }
}

