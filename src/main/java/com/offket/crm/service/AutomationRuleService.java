package com.offket.crm.service;

import com.offket.crm.dto.automation.AutomationRuleRequest;
import com.offket.crm.dto.automation.AutomationRuleResponse;
import com.offket.crm.model.AutomationRule;
import com.offket.crm.model.EntityType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface AutomationRuleService {
    
    AutomationRuleResponse createRule(AutomationRuleRequest request, Long userId);
    
    AutomationRuleResponse updateRule(Long id, AutomationRuleRequest request);
    
    void deleteRule(Long id);
    
    AutomationRuleResponse getRuleById(Long id);
    
    Page<AutomationRuleResponse> getAllRules(Pageable pageable);
    
    List<AutomationRuleResponse> getActiveRulesByEntityType(EntityType entityType);
    
    List<AutomationRuleResponse> getActiveRulesByTriggerType(AutomationRule.AutomationTriggerType triggerType);
    
    void toggleRuleStatus(Long id, Boolean isActive);
    
    void executeRule(Long ruleId, Map<String, Object> context);
    
    void processTriggeredRules(EntityType entityType, AutomationRule.AutomationTriggerType triggerType, Map<String, Object> context);
    
    void processScheduledRules();
    
    AutomationRuleResponse testRule(Long id, Map<String, Object> testContext);
}

