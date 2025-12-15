package com.offket.crm.config;

import com.offket.crm.model.DealPipelineStage;
import com.offket.crm.repository.DealPipelineStageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Component
public class DealPipelineStageInitializer implements CommandLineRunner {

    @Autowired
    private DealPipelineStageRepository dealPipelineStageRepository;

    @Override
    @SuppressWarnings("null")
    public void run(String... args) throws Exception {
        // Check if pipeline stages already exist
        if (dealPipelineStageRepository.count() == 0) {
            // Create default pipeline stages
            List<DealPipelineStage> stages = Arrays.asList(
                createStage("Prospecting", "Initial contact with potential customer", 1, BigDecimal.valueOf(10.00), true),
                createStage("Qualification", "Assess customer's needs and budget", 2, BigDecimal.valueOf(25.00), true),
                createStage("Needs Analysis", "Deep dive into customer requirements", 3, BigDecimal.valueOf(40.00), true),
                createStage("Value Proposition", "Present solution and value", 4, BigDecimal.valueOf(60.00), true),
                createStage("Proposal", "Submit formal proposal", 5, BigDecimal.valueOf(75.00), true),
                createStage("Negotiation", "Finalize terms and pricing", 6, BigDecimal.valueOf(90.00), true),
                createStage("Closed Won", "Deal successfully closed", 7, BigDecimal.valueOf(100.00), true),
                createStage("Closed Lost", "Deal was not successful", 8, BigDecimal.valueOf(0.00), true)
            );

            // Save all stages - stages list is guaranteed to be non-null from Arrays.asList
            dealPipelineStageRepository.saveAll(stages);
        }
    }

    private DealPipelineStage createStage(String name, String description, int orderIndex, BigDecimal winProbability, boolean isActive) {
        DealPipelineStage stage = new DealPipelineStage();
        stage.setName(name);
        stage.setDescription(description);
        stage.setOrderIndex(orderIndex);
        stage.setWinProbability(winProbability);
        stage.setIsActive(isActive);
        return stage;
    }
}