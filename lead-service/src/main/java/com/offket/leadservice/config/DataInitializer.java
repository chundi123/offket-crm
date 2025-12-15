package com.offket.leadservice.config;

import com.offket.leadservice.model.LeadSource;
import com.offket.leadservice.model.LeadStatus;
import com.offket.leadservice.repository.LeadSourceRepository;
import com.offket.leadservice.repository.LeadStatusRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final LeadSourceRepository leadSourceRepository;
    private final LeadStatusRepository leadStatusRepository;

    @Override
    public void run(String... args) {
        seedSources();
        seedStatuses();
    }

    private void seedSources() {
        List<String> defaults = List.of("WEB_FORM", "MANUAL", "REFERRAL", "PARTNER");
        defaults.forEach(name -> leadSourceRepository.findByName(name)
                .orElseGet(() -> leadSourceRepository.save(LeadSource.builder()
                        .name(name)
                        .description("Seeded source")
                        .active(true)
                        .build())));
    }

    private void seedStatuses() {
        leadStatusRepository.findByDefaultStatusTrue().orElseGet(() -> {
            LeadStatus status = LeadStatus.builder()
                    .name("NEW")
                    .defaultStatus(true)
                    .active(true)
                    .sortOrder(0)
                    .build();
            return leadStatusRepository.save(status);
        });
        leadStatusRepository.findByName("QUALIFIED")
                .orElseGet(() -> leadStatusRepository.save(LeadStatus.builder()
                        .name("QUALIFIED")
                        .active(true)
                        .sortOrder(1)
                        .build()));
    }
}

