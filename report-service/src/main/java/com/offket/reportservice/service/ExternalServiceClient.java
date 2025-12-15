package com.offket.reportservice.service;

import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

public interface ExternalServiceClient {
    Mono<List<Map<String, Object>>> fetchDeals(String url, Map<String, String> params);
    Mono<List<Map<String, Object>>> fetchLeads(String url, Map<String, String> params);
    Mono<List<Map<String, Object>>> fetchTickets(String url, Map<String, String> params);
    Mono<List<Map<String, Object>>> fetchTasks(String url, Map<String, String> params);
    Mono<List<Map<String, Object>>> fetchContacts(String url, Map<String, String> params);
}

