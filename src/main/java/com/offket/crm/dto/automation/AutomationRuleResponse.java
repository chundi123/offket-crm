package com.offket.crm.dto.automation;

import com.offket.crm.model.EntityType;
import com.offket.crm.model.AutomationRule;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutomationRuleResponse {
    
    private Long id;
    private String name;
    private String description;
    private EntityType entityType;
    private AutomationRule.AutomationTriggerType triggerType;
    private Map<String, Object> triggerConditions;
    private Map<String, Object> actions;
    private Boolean isActive;
    private Integer priority;
    private Long createdBy;
    private String createdByName;
    private Long executionCount;
    private LocalDateTime lastExecutedAt;
    private LocalDateTime nextExecutionAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

