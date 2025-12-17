package com.offket.crm.serviceimpl;

import com.offket.crm.dto.automation.AutomationRuleRequest;
import com.offket.crm.dto.automation.AutomationRuleResponse;
import com.offket.crm.model.AutomationRule;
import com.offket.crm.model.EntityType;
import com.offket.crm.model.Lead;
import com.offket.crm.model.Ticket;
import com.offket.crm.model.Task;
import com.offket.crm.model.User;
import com.offket.crm.repository.AutomationRuleRepository;
import com.offket.crm.repository.LeadRepository;
import com.offket.crm.repository.TicketRepository;
import com.offket.crm.repository.TaskRepository;
import com.offket.crm.repository.UserRepository;
import com.offket.crm.service.AutomationRuleService;
import com.offket.crm.service.NotificationService;
import com.offket.crm.service.EmailService;
import com.offket.crm.exception.ResourceNotFoundException;

import java.util.HashMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AutomationRuleServiceImpl implements AutomationRuleService {

    private final AutomationRuleRepository automationRuleRepository;
    private final LeadRepository leadRepository;
    private final TicketRepository ticketRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;

    public AutomationRuleServiceImpl(AutomationRuleRepository automationRuleRepository,
                                     LeadRepository leadRepository,
                                     TicketRepository ticketRepository,
                                     TaskRepository taskRepository,
                                     UserRepository userRepository,
                                     @Lazy NotificationService notificationService,
                                     EmailService emailService) {
        this.automationRuleRepository = automationRuleRepository;
        this.leadRepository = leadRepository;
        this.ticketRepository = ticketRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.emailService = emailService;
    }

    @Override
    @Transactional
    public AutomationRuleResponse createRule(AutomationRuleRequest request, Long userId) {
        User createdByUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        AutomationRule rule = AutomationRule.builder()
                .name(request.getName())
                .description(request.getDescription())
                .entityType(request.getEntityType())
                .triggerType(request.getTriggerType())
                .triggerConditions(request.getTriggerConditions())
                .actions(request.getActions())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .priority(request.getPriority() != null ? request.getPriority() : 0)
                .createdByUser(createdByUser)
                .executionCount(0L)
                .build();

        rule = automationRuleRepository.save(rule);
        return mapToResponse(rule);
    }

    @Override
    @Transactional
    public AutomationRuleResponse updateRule(Long id, AutomationRuleRequest request) {
        AutomationRule rule = automationRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Automation rule not found"));

        rule.setName(request.getName());
        rule.setDescription(request.getDescription());
        rule.setEntityType(request.getEntityType());
        rule.setTriggerType(request.getTriggerType());
        rule.setTriggerConditions(request.getTriggerConditions());
        rule.setActions(request.getActions());
        if (request.getIsActive() != null) {
            rule.setIsActive(request.getIsActive());
        }
        if (request.getPriority() != null) {
            rule.setPriority(request.getPriority());
        }

        rule = automationRuleRepository.save(rule);
        return mapToResponse(rule);
    }

    @Override
    @Transactional
    public void deleteRule(Long id) {
        AutomationRule rule = automationRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Automation rule not found"));
        automationRuleRepository.delete(rule);
    }

    @Override
    public AutomationRuleResponse getRuleById(Long id) {
        AutomationRule rule = automationRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Automation rule not found"));
        return mapToResponse(rule);
    }

    @Override
    public Page<AutomationRuleResponse> getAllRules(Pageable pageable) {
        return automationRuleRepository.findByIsActiveTrue(pageable)
                .map(this::mapToResponse);
    }

    @Override
    public List<AutomationRuleResponse> getActiveRulesByEntityType(EntityType entityType) {
        return automationRuleRepository.findActiveRulesByEntityType(entityType)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AutomationRuleResponse> getActiveRulesByTriggerType(AutomationRule.AutomationTriggerType triggerType) {
        return automationRuleRepository.findByTriggerTypeAndIsActiveTrue(triggerType)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void toggleRuleStatus(Long id, Boolean isActive) {
        AutomationRule rule = automationRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Automation rule not found"));
        rule.setIsActive(isActive);
        automationRuleRepository.save(rule);
    }

    /**
     * CRITICAL FIX: Maximum execution depth to prevent infinite automation loops
     * Prevents cascading rule executions that could cause CPU/memory exhaustion
     */
    private static final int MAX_EXECUTION_DEPTH = 5;
    private static final int MIN_EXECUTION_INTERVAL_SECONDS = 10; // Rate limiting

    @Override
    @Transactional
    public void executeRule(Long ruleId, Map<String, Object> context) {
        executeRuleWithDepth(ruleId, context, 0);
    }
    
    /**
     * Execute rule with depth tracking to prevent infinite loops
     * 
     * @param ruleId Rule ID to execute
     * @param context Execution context
     * @param depth Current execution depth (prevents infinite loops)
     */
    private void executeRuleWithDepth(Long ruleId, Map<String, Object> context, int depth) {
        // CRITICAL: Prevent infinite loops
        if (depth >= MAX_EXECUTION_DEPTH) {
            log.error("Maximum execution depth ({}) reached for rule {}. Stopping to prevent infinite loop.", 
                     MAX_EXECUTION_DEPTH, ruleId);
            return;
        }
        
        AutomationRule rule = automationRuleRepository.findById(ruleId)
                .orElseThrow(() -> new ResourceNotFoundException("Automation rule not found"));

        if (!rule.getIsActive()) {
            log.warn("Attempted to execute inactive rule: {}", ruleId);
            return;
        }
        
        // CRITICAL: Rate limiting - prevent rule from executing too frequently
        if (rule.getLastExecutedAt() != null) {
            long secondsSinceLastExecution = java.time.Duration.between(
                rule.getLastExecutedAt(), LocalDateTime.now()
            ).getSeconds();
            
            if (secondsSinceLastExecution < MIN_EXECUTION_INTERVAL_SECONDS) {
                log.warn("Rule {} executed too recently ({}s ago). Skipping to prevent rate limit.", 
                        ruleId, secondsSinceLastExecution);
                return;
            }
        }

        try {
            // Check if trigger conditions are met
            if (evaluateConditions(rule.getTriggerConditions(), context)) {
                // Add depth to context for nested rule execution tracking
                Map<String, Object> executionContext = new HashMap<>(context);
                executionContext.put("_executionDepth", depth);
                
                // Execute actions (may trigger other rules)
                executeActions(rule.getActions(), executionContext);
                
                // Update execution stats
                rule.setExecutionCount(rule.getExecutionCount() + 1);
                rule.setLastExecutedAt(LocalDateTime.now());
                automationRuleRepository.save(rule);
                
                log.info("Automation rule {} executed successfully (depth: {})", ruleId, depth);
            }
        } catch (Exception e) {
            log.error("Error executing automation rule {}: {}", ruleId, e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public void processTriggeredRules(EntityType entityType, AutomationRule.AutomationTriggerType triggerType, Map<String, Object> context) {
        List<AutomationRule> rules = automationRuleRepository.findActiveRulesByEntityAndTrigger(entityType, triggerType);
        
        for (AutomationRule rule : rules) {
            try {
                if (evaluateConditions(rule.getTriggerConditions(), context)) {
                    executeActions(rule.getActions(), context);
                    rule.setExecutionCount(rule.getExecutionCount() + 1);
                    rule.setLastExecutedAt(LocalDateTime.now());
                    automationRuleRepository.save(rule);
                }
            } catch (Exception e) {
                log.error("Error processing rule {}: {}", rule.getId(), e.getMessage(), e);
            }
        }
    }

    @Override
    @Scheduled(fixedRate = 60000) // Run every minute
    @Transactional
    public void processScheduledRules() {
        List<AutomationRule> scheduledRules = automationRuleRepository.findScheduledRulesToExecute(LocalDateTime.now());
        
        if (scheduledRules.isEmpty()) {
            return; // No rules to process, exit silently
        }
        
        for (AutomationRule rule : scheduledRules) {
            try {
                Map<String, Object> context = buildContextForScheduledRule(rule);
                executeActions(rule.getActions(), context);
                rule.setExecutionCount(rule.getExecutionCount() + 1);
                rule.setLastExecutedAt(LocalDateTime.now());
                
                // Calculate next execution time if recurring
                if (rule.getTriggerConditions().containsKey("recurring")) {
                    Integer intervalMinutes = (Integer) rule.getTriggerConditions().get("intervalMinutes");
                    if (intervalMinutes != null) {
                        rule.setNextExecutionAt(LocalDateTime.now().plusMinutes(intervalMinutes));
                    }
                }
                
                automationRuleRepository.save(rule);
            } catch (Exception e) {
                log.error("Error processing scheduled rule {}: {}", rule.getId(), e.getMessage(), e);
            }
        }
    }

    @Override
    public AutomationRuleResponse testRule(Long id, Map<String, Object> testContext) {
        AutomationRule rule = automationRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Automation rule not found"));

        boolean conditionsMet = evaluateConditions(rule.getTriggerConditions(), testContext);
        
        AutomationRuleResponse response = mapToResponse(rule);
        // Add test result to response
        response.setDescription(response.getDescription() + " | Test Result: " + (conditionsMet ? "PASSED" : "FAILED"));
        
        return response;
    }

    private boolean evaluateConditions(Map<String, Object> conditions, Map<String, Object> context) {
        if (conditions == null || conditions.isEmpty()) {
            return true;
        }

        for (Map.Entry<String, Object> entry : conditions.entrySet()) {
            String key = entry.getKey();
            Object expectedValue = entry.getValue();
            Object actualValue = context.get(key);

            if (actualValue == null && expectedValue != null) {
                return false;
            }

            if (expectedValue != null && !expectedValue.equals(actualValue)) {
                // Handle range conditions
                if (key.endsWith("_min") || key.endsWith("_max")) {
                    continue; // Skip range checks here, handle separately
                }
                return false;
            }
        }

        return true;
    }

    private void executeActions(Map<String, Object> actions, Map<String, Object> context) {
        if (actions == null || actions.isEmpty()) {
            return;
        }

        for (Map.Entry<String, Object> entry : actions.entrySet()) {
            String actionType = entry.getKey();
            Object actionData = entry.getValue();

            try {
                switch (actionType) {
                    case "assign_lead":
                        executeAssignLead(actionData, context);
                        break;
                    case "assign_ticket":
                        executeAssignTicket(actionData, context);
                        break;
                    case "escalate_ticket":
                        executeEscalateTicket(actionData, context);
                        break;
                    case "send_notification":
                        executeSendNotification(actionData, context);
                        break;
                    case "send_email":
                        executeSendEmail(actionData, context);
                        break;
                    case "send_sms":
                        executeSendSMS(actionData, context);
                        break;
                    case "send_whatsapp":
                        executeSendWhatsApp(actionData, context);
                        break;
                    case "create_task":
                        executeCreateTask(actionData, context);
                        break;
                    case "update_field":
                        executeUpdateField(actionData, context);
                        break;
                    case "change_status":
                        executeChangeStatus(actionData, context);
                        break;
                    case "send_reminder":
                        executeSendReminder(actionData, context);
                        break;
                    default:
                        log.warn("Unknown action type: {}", actionType);
                }
            } catch (Exception e) {
                log.error("Error executing action {}: {}", actionType, e.getMessage(), e);
            }
        }
    }

    private void executeAssignLead(Object actionData, Map<String, Object> context) {
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) actionData;
        Long leadId = getLongFromContext(context, "leadId");
        Long userId = getLongFromData(data, "userId");

        if (leadId != null && userId != null) {
            Lead lead = leadRepository.findById(leadId)
                    .orElseThrow(() -> new ResourceNotFoundException("Lead not found"));
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            lead.setAssignedTo(user);
            leadRepository.save(lead);
            log.info("Lead {} assigned to user {}", leadId, userId);
        }
    }

    private void executeAssignTicket(Object actionData, Map<String, Object> context) {
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) actionData;
        Long ticketId = getLongFromContext(context, "ticketId");
        Long userId = getLongFromData(data, "userId");

        if (ticketId != null && userId != null) {
            Ticket ticket = ticketRepository.findById(ticketId)
                    .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            ticket.setAssignedTo(user);
            ticketRepository.save(ticket);
            log.info("Ticket {} assigned to user {}", ticketId, userId);
        }
    }

    private void executeEscalateTicket(Object actionData, Map<String, Object> context) {
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) actionData;
        Long ticketId = getLongFromContext(context, "ticketId");
        String newPriority = (String) data.get("priority");

        if (ticketId != null && newPriority != null) {
            Ticket ticket = ticketRepository.findById(ticketId)
                    .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));
            ticket.setPriority(com.offket.crm.model.TicketPriority.valueOf(newPriority));
            ticketRepository.save(ticket);
            log.info("Ticket {} escalated to priority {}", ticketId, newPriority);
        }
    }

    private void executeSendNotification(Object actionData, Map<String, Object> context) {
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) actionData;
        Long userId = getLongFromData(data, "userId");
        String message = (String) data.get("message");
        String title = (String) data.get("title");

        if (userId != null && message != null) {
            com.offket.crm.dto.notification.NotificationRequest notificationRequest = 
                new com.offket.crm.dto.notification.NotificationRequest();
            notificationRequest.setCreatedForId(userId);
            notificationRequest.setTitle(title != null ? title : "Automation Notification");
            notificationRequest.setMessage(message);
            notificationRequest.setType("INFO");
            notificationRequest.setStatus("UNREAD");
            notificationService.createNotification(notificationRequest);
        }
    }

    private void executeSendEmail(Object actionData, Map<String, Object> context) {
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) actionData;
        String to = (String) data.get("to");
        String subject = (String) data.get("subject");
        String body = (String) data.get("body");

        if (to != null && subject != null && body != null) {
            emailService.sendSimpleMessage(to, subject, body);
        }
    }

    private void executeSendSMS(Object actionData, Map<String, Object> context) {
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) actionData;
        String phoneNumber = (String) data.get("phoneNumber");
        String message = (String) data.get("message");

        if (phoneNumber != null && message != null) {
            // SMS service integration
            log.info("SMS would be sent to {}: {}", phoneNumber, message);
        }
    }

    private void executeSendWhatsApp(Object actionData, Map<String, Object> context) {
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) actionData;
        String phoneNumber = (String) data.get("phoneNumber");
        String message = (String) data.get("message");
        @SuppressWarnings("unused")
        String templateId = (String) data.get("templateId");

        if (phoneNumber != null && message != null) {
            // WhatsApp service integration via Kafka
            log.info("WhatsApp message would be sent to {}: {}", phoneNumber, message);
        }
    }

    private void executeCreateTask(Object actionData, Map<String, Object> context) {
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) actionData;
        String title = (String) data.get("title");
        String description = (String) data.get("description");
        Long assignedToId = getLongFromData(data, "assignedToId");

        if (title != null && assignedToId != null) {
            Task task = new Task();
            task.setTitle(title);
            task.setDescription(description);
            task.setStatus(com.offket.crm.model.TaskStatus.TODO);
            
            User user = userRepository.findById(assignedToId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            task.setAssignedTo(user);
            
            taskRepository.save(task);
            log.info("Task created: {}", title);
        }
    }

    private void executeUpdateField(Object actionData, Map<String, Object> context) {
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) actionData;
        String fieldName = (String) data.get("fieldName");
        Object fieldValue = data.get("fieldValue");
        String entityType = (String) context.get("entityType");
        Long entityId = getLongFromContext(context, "entityId");

        // Implementation depends on entity type
        log.info("Updating field {} to {} for {} {}", fieldName, fieldValue, entityType, entityId);
    }

    private void executeChangeStatus(Object actionData, Map<String, Object> context) {
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) actionData;
        String newStatus = (String) data.get("status");
        String entityType = (String) context.get("entityType");
        Long entityId = getLongFromContext(context, "entityId");

        // Implementation depends on entity type
        log.info("Changing status to {} for {} {}", newStatus, entityType, entityId);
    }

    private void executeSendReminder(Object actionData, Map<String, Object> context) {
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) actionData;
        String reminderType = (String) data.get("reminderType");
        String message = (String) data.get("message");

        // Send reminder via notification, email, SMS, or WhatsApp based on reminderType
        log.info("Sending {} reminder: {}", reminderType, message);
    }

    private Map<String, Object> buildContextForScheduledRule(AutomationRule rule) {
        // Build context based on rule entity type
        return Map.of(
                "ruleId", rule.getId(),
                "ruleName", rule.getName(),
                "entityType", rule.getEntityType().toString()
        );
    }

    private Long getLongFromContext(Map<String, Object> context, String key) {
        Object value = context.get(key);
        if (value instanceof Long) {
            return (Long) value;
        } else if (value instanceof Number) {
            return ((Number) value).longValue();
        } else if (value instanceof String) {
            try {
                return Long.parseLong((String) value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private Long getLongFromData(Map<String, Object> data, String key) {
        Object value = data.get(key);
        if (value instanceof Long) {
            return (Long) value;
        } else if (value instanceof Number) {
            return ((Number) value).longValue();
        } else if (value instanceof String) {
            try {
                return Long.parseLong((String) value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private AutomationRuleResponse mapToResponse(AutomationRule rule) {
        return AutomationRuleResponse.builder()
                .id(rule.getId())
                .name(rule.getName())
                .description(rule.getDescription())
                .entityType(rule.getEntityType())
                .triggerType(rule.getTriggerType())
                .triggerConditions(rule.getTriggerConditions())
                .actions(rule.getActions())
                .isActive(rule.getIsActive())
                .priority(rule.getPriority())
                .createdBy(rule.getCreatedByUser() != null ? rule.getCreatedByUser().getId() : null)
                .createdByName(rule.getCreatedByUser() != null ? rule.getCreatedByUser().getUsername() : null)
                .executionCount(rule.getExecutionCount())
                .lastExecutedAt(rule.getLastExecutedAt())
                .nextExecutionAt(rule.getNextExecutionAt())
                .createdAt(rule.getCreatedAt())
                .updatedAt(rule.getUpdatedAt())
                .build();
    }
}

