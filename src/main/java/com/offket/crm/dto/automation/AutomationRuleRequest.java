package com.offket.crm.dto.automation;

import com.offket.crm.model.EntityType;
import com.offket.crm.model.AutomationRule;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

@Data
public class AutomationRuleRequest {
    
    @NotBlank(message = "Rule name is required")
    private String name;
    
    private String description;
    
    @NotNull(message = "Entity type is required")
    private EntityType entityType;
    
    @NotNull(message = "Trigger type is required")
    private AutomationRule.AutomationTriggerType triggerType;
    
    @NotNull(message = "Trigger conditions are required")
    private Map<String, Object> triggerConditions;
    
    @NotNull(message = "Actions are required")
    private Map<String, Object> actions;
    
    private Boolean isActive = true;
    
    private Integer priority = 0;
}

