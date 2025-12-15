package com.offket.dealservice.config;

import com.offket.dealservice.model.DealStage;
import com.offket.dealservice.repository.DealStageRepository;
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

    private final DealStageRepository stageRepository;

    @Override
    public void run(String... args) {
        seedStages();
    }

    private void seedStages() {
        List<DealStage> defaults = List.of(
                DealStage.builder().name("QUALIFY").sortOrder(1).defaultProbability(10).build(),
                DealStage.builder().name("DISCOVERY").sortOrder(2).defaultProbability(20).build(),
                DealStage.builder().name("PROPOSAL").sortOrder(3).defaultProbability(40).build(),
                DealStage.builder().name("NEGOTIATION").sortOrder(4).defaultProbability(60).build(),
                DealStage.builder().name("CLOSED_WON").sortOrder(5).defaultProbability(100).won(true).build(),
                DealStage.builder().name("CLOSED_LOST").sortOrder(6).defaultProbability(0).lost(true).build()
        );

        defaults.forEach(stage -> stageRepository.findByName(stage.getName())
                .orElseGet(() -> stageRepository.save(stage)));

        log.info("Deal stages seeded");
    }
}

