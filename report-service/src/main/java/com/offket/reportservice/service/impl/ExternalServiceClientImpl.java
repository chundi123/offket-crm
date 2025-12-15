package com.offket.reportservice.service.impl;

import com.offket.reportservice.service.ExternalServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExternalServiceClientImpl implements ExternalServiceClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${services.deal-service}")
    private String dealServiceUrl;

    @Value("${services.lead-service}")
    private String leadServiceUrl;

    @Value("${services.ticket-service}")
    private String ticketServiceUrl;

    @Value("${services.task-service}")
    private String taskServiceUrl;

    @Value("${services.contact-service}")
    private String contactServiceUrl;

    @Override
    public Mono<List<Map<String, Object>>> fetchDeals(String url, Map<String, String> params) {
        return fetch(url, params, "deals");
    }

    @Override
    public Mono<List<Map<String, Object>>> fetchLeads(String url, Map<String, String> params) {
        return fetch(url, params, "leads");
    }

    @Override
    public Mono<List<Map<String, Object>>> fetchTickets(String url, Map<String, String> params) {
        return fetch(url, params, "tickets");
    }

    @Override
    public Mono<List<Map<String, Object>>> fetchTasks(String url, Map<String, String> params) {
        return fetch(url, params, "tasks");
    }

    @Override
    public Mono<List<Map<String, Object>>> fetchContacts(String url, Map<String, String> params) {
        return fetch(url, params, "contacts");
    }

    private Mono<List<Map<String, Object>>> fetch(String url, Map<String, String> params, String label) {
        return webClientBuilder.build()
                .get()
                .uri(uriBuilder -> {
                    uriBuilder.path(url);
                    params.forEach(uriBuilder::queryParam);
                    return uriBuilder.build();
                })
                .retrieve()
                .bodyToFlux(new ParameterizedTypeReference<Map<String, Object>>() {})
                .collectList()
                .onErrorResume(e -> {
                    log.error("Error fetching {} from {}", label, url, e);
                    return Mono.just(List.of());
                });
    }
}

