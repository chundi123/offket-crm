package com.offket.leadservice.service;

import com.offket.leadservice.dto.LeadRequest;
import com.offket.leadservice.dto.LeadResponse;
import com.offket.leadservice.dto.SocialLeadRequest;
import com.offket.leadservice.exception.BadRequestException;
import com.offket.leadservice.model.LeadSource;
import com.offket.leadservice.model.LeadStatus;
import com.offket.leadservice.repository.LeadStatusRepository;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SocialLeadSyncService {

    private static final Set<String> SUPPORTED_PLATFORMS = Set.of("FACEBOOK", "INSTAGRAM", "LINKEDIN", "X", "TIKTOK");

    private final LeadSourceService leadSourceService;
    private final LeadStatusRepository leadStatusRepository;
    private final LeadService leadService;

    @Value("${social.sync.token}")
    private String socialToken;

    public LeadResponse ingest(String token, SocialLeadRequest request) {
        if (socialToken == null || socialToken.isBlank()) {
            throw new BadRequestException("Social sync token not configured");
        }
        if (!socialToken.equals(token)) {
            throw new BadRequestException("Invalid social sync token");
        }

        String platform = request.getPlatform().toUpperCase(Locale.ROOT);
        if (!SUPPORTED_PLATFORMS.contains(platform)) {
            throw new BadRequestException("Unsupported platform: " + platform);
        }

        LeadSource source = leadSourceService.getOrCreate(platform + "_ADS");
        LeadStatus status = leadStatusRepository.findByDefaultStatusTrue()
                .orElseThrow(() -> new BadRequestException("Default status not configured"));

        LeadRequest leadRequest = new LeadRequest();
        leadRequest.setTitle(request.getTitle());
        leadRequest.setFirstName(request.getFirstName());
        leadRequest.setLastName(request.getLastName());
        leadRequest.setEmail(request.getEmail());
        leadRequest.setPhone(request.getPhone());
        leadRequest.setCompany(request.getCompany());
        leadRequest.setValueAmount(request.getValueAmount() != null ? request.getValueAmount() : BigDecimal.ZERO);
        leadRequest.setProbability(status.isDefaultStatus() ? BigDecimal.valueOf(10) : BigDecimal.ZERO);
        leadRequest.setSourceId(source.getId());
        leadRequest.setStatusId(status.getId());
        leadRequest.setOwnerUserId(null);
        leadRequest.setSocialPlatform(platform);
        leadRequest.setSocialHandle(request.getHandle());

        LeadResponse response = leadService.create(leadRequest);
        return LeadResponse.builder()
                .id(response.getId())
                .title(response.getTitle())
                .firstName(response.getFirstName())
                .lastName(response.getLastName())
                .email(response.getEmail())
                .phone(response.getPhone())
                .company(response.getCompany())
                .valueAmount(response.getValueAmount())
                .probability(response.getProbability())
                .sourceId(source.getId())
                .sourceName(source.getName())
                .statusId(status.getId())
                .statusName(status.getName())
                .ownerUserId(response.getOwnerUserId())
                .score(response.getScore())
                .scoreReason(response.getScoreReason())
                .country(response.getCountry())
                .city(response.getCity())
                .timezone(response.getTimezone())
                .socialPlatform(platform)
                .socialHandle(request.getHandle())
                .createdAt(response.getCreatedAt())
                .updatedAt(response.getUpdatedAt())
                .build();
    }
}

