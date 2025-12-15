package com.offket.aiservice.service;

import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

public interface ExternalServiceClient {
    Mono<Map<String, Object>> fetchLead(Long leadId);
    Mono<Map<String, Object>> fetchDeal(Long dealId);
    Mono<Map<String, Object>> fetchTicket(Long ticketId);
    Mono<Map<String, Object>> fetchContact(Long contactId);
}

