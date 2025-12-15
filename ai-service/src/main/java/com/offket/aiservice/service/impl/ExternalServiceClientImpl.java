package com.offket.aiservice.service.impl;

import com.offket.aiservice.service.ExternalServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExternalServiceClientImpl implements ExternalServiceClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${services.lead-service}")
    private String leadServiceUrl;

    @Value("${services.deal-service}")
    private String dealServiceUrl;

    @Value("${services.ticket-service}")
    private String ticketServiceUrl;

    @Value("${services.contact-service}")
    private String contactServiceUrl;

    @Override
    public Mono<Map<String, Object>> fetchLead(Long leadId) {
        return fetch(leadServiceUrl + "/api/leads/{id}", leadId, "lead");
    }

    @Override
    public Mono<Map<String, Object>> fetchDeal(Long dealId) {
        return fetch(dealServiceUrl + "/api/deals/{id}", dealId, "deal");
    }

    @Override
    public Mono<Map<String, Object>> fetchTicket(Long ticketId) {
        return fetch(ticketServiceUrl + "/api/tickets/{id}", ticketId, "ticket");
    }

    @Override
    public Mono<Map<String, Object>> fetchContact(Long contactId) {
        return fetch(contactServiceUrl + "/api/contacts/{id}", contactId, "contact");
    }

    private Mono<Map<String, Object>> fetch(String uriTemplate, Long id, String label) {
        return webClientBuilder.build()
                .get()
                .uri(uriTemplate, id)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                .onErrorResume(e -> {
                    log.error("Error fetching {} {} from {}", label, id, uriTemplate, e);
                    return Mono.just(new HashMap<>());
                });
    }
}

