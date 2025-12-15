package com.offket.crm.serviceimpl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.offket.crm.dto.ai.ChatMessage;
import com.offket.crm.dto.ai.ChatRequest;
import com.offket.crm.dto.ai.ChatResponse;
import com.offket.crm.service.AIChatService;
import com.offket.crm.service.CRMAnalyticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AIChatServiceImpl implements AIChatService {

    private static final Logger log = LoggerFactory.getLogger(AIChatServiceImpl.class);
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Autowired
    private CRMAnalyticsService crmAnalyticsService;

    @Value("${ai.openai.api-key:}")
    private String apiKey;

    @Value("${ai.openai.model:gpt-3.5-turbo}")
    private String model;

    @Value("${ai.openai.api-url:https://api.openai.com/v1/chat/completions}")
    private String apiUrl;

    @Value("${ai.openai.temperature:0.7}")
    private Double temperature;

    @Value("${ai.openai.max-tokens:2000}")
    private Integer maxTokens;

    public AIChatServiceImpl(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public ChatResponse chat(ChatRequest request) {
        try {
            // Log API key status for debugging (only first few characters for security)
            String apiKeyPreview = apiKey != null && apiKey.length() > 10 
                ? apiKey.substring(0, 10) + "..." 
                : (apiKey != null ? apiKey : "null");
            log.info("API Key status: length={}, preview={}", 
                apiKey != null ? apiKey.length() : 0, apiKeyPreview);
            
            // If no API key is configured, return a helpful message
            if (apiKey == null || apiKey.isEmpty() || 
                apiKey.equals("your-openai-api-key") || 
                apiKey.trim().isEmpty() ||
                (!apiKey.startsWith("sk-") && !apiKey.startsWith("sk-proj-"))) {
                log.warn("OpenAI API key not configured or invalid. Key preview: {}, length: {}", 
                    apiKeyPreview, apiKey != null ? apiKey.length() : 0);
                return getFallbackResponse(request.getMessage());
            }
            
            log.info("API key validated successfully. Proceeding with OpenAI API call.");

            // Build messages array for OpenAI API
            List<Map<String, String>> messages = new ArrayList<>();
            
            // Get real CRM data to include in context
            Map<String, Object> crmData = crmAnalyticsService.getCRMStatistics();
            String crmDataJson;
            try {
                crmDataJson = objectMapper.writeValueAsString(crmData);
            } catch (JsonProcessingException e) {
                log.warn("Failed to serialize CRM data: {}", e.getMessage());
                crmDataJson = "{}";
            }
            
            // Add system message for CRM context with detailed instructions and real data
            Map<String, String> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", "You are an expert AI assistant for a comprehensive CRM (Customer Relationship Management) system. " +
                    "You help users with all aspects of CRM operations including:\n\n" +
                    "**Sales Management:**\n" +
                    "- Lead tracking, qualification, and conversion\n" +
                    "- Deal pipeline management and forecasting\n" +
                    "- Sales performance analysis and reporting\n" +
                    "- Revenue tracking and projections\n\n" +
                    "**Customer Support:**\n" +
                    "- Ticket management and resolution\n" +
                    "- Customer issue tracking\n" +
                    "- SLA compliance and escalation\n" +
                    "- Support metrics and analytics\n\n" +
                    "**General CRM Operations:**\n" +
                    "- Contact and account management\n" +
                    "- Task and activity tracking\n" +
                    "- Communication history\n" +
                    "- Reporting and analytics\n\n" +
                    "**IMPORTANT: Current CRM Data**\n" +
                    "Here is the actual data from the user's CRM system:\n" + crmDataJson + "\n\n" +
                    "When users ask about sales, leads, deals, tickets, or any CRM data:\n" +
                    "1. Use the actual data provided above to give accurate, specific answers\n" +
                    "2. Reference the exact numbers from their CRM (e.g., 'You have X leads, Y deals, Z tickets')\n" +
                    "3. Provide detailed, helpful explanations based on their actual data\n" +
                    "4. Explain best practices and strategies relevant to their current situation\n" +
                    "5. Offer actionable insights and recommendations based on their data\n" +
                    "6. Be conversational and professional\n\n" +
                    "Always provide comprehensive, well-structured responses that reference their actual CRM data when relevant.");
            messages.add(systemMessage);

            // Add conversation history if available
            if (request.getConversationHistory() != null && !request.getConversationHistory().isEmpty()) {
                for (ChatMessage msg : request.getConversationHistory()) {
                    Map<String, String> msgMap = new HashMap<>();
                    msgMap.put("role", msg.getRole());
                    msgMap.put("content", msg.getContent());
                    messages.add(msgMap);
                }
            }

            // Add current user message
            Map<String, String> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", request.getMessage());
            messages.add(userMessage);

            // Build request body
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            requestBody.put("messages", messages);
            requestBody.put("temperature", temperature);
            requestBody.put("max_tokens", maxTokens);

            // Set headers
            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            headers.set("Authorization", "Bearer " + apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            log.info("Sending chat request to OpenAI API with model: {}", model);
            @SuppressWarnings("null")
            ResponseEntity<String> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            log.debug("OpenAI API response status: {}", response.getStatusCode());
            
            // Parse response
            JsonNode jsonResponse = objectMapper.readTree(response.getBody());
            
            // Check for errors in response
            if (jsonResponse.has("error")) {
                String errorMessage = jsonResponse.path("error").path("message").asText();
                log.error("OpenAI API error: {}", errorMessage);
                throw new RuntimeException("OpenAI API error: " + errorMessage);
            }
            
            String aiMessage = jsonResponse
                    .path("choices")
                    .get(0)
                    .path("message")
                    .path("content")
                    .asText();

            Integer tokensUsed = jsonResponse.path("usage").path("total_tokens").asInt();
            
            log.info("Successfully received AI response. Tokens used: {}", tokensUsed);

            return ChatResponse.builder()
                    .message(aiMessage)
                    .timestamp(LocalDateTime.now())
                    .model(model)
                    .tokensUsed(tokensUsed)
                    .build();

        } catch (org.springframework.web.client.HttpClientErrorException e) {
            log.error("HTTP error calling OpenAI API: Status={}, Body={}", e.getStatusCode(), e.getResponseBodyAsString());
            if (e.getStatusCode().value() == 401) {
                return ChatResponse.builder()
                        .message("Authentication failed with OpenAI API. Please check that your API key is correct and has not expired.")
                        .timestamp(LocalDateTime.now())
                        .model("error")
                        .build();
            } else if (e.getStatusCode().value() == 429) {
                // Rate limit exceeded - use local data to answer
                log.info("OpenAI rate limit exceeded, using local CRM data to answer");
                return getLocalDataResponse(request.getMessage());
            }
            return getLocalDataResponse(request.getMessage());
        } catch (Exception e) {
            log.error("Error calling OpenAI API: {}", e.getMessage(), e);
            log.error("Exception details: ", e);
            return getFallbackResponse(request.getMessage());
        }
    }

    private ChatResponse getFallbackResponse(String userMessage) {
        // Fallback response when API is not configured
        String fallbackMessage = "I'm your AI Assistant, but the OpenAI API key is not configured yet. " +
                "To enable real AI assistance:\n\n" +
                "1. Get an API key from https://platform.openai.com/api-keys\n" +
                "2. Add it to your application.yml:\n" +
                "   ai:\n" +
                "     openai:\n" +
                "       api-key: YOUR_API_KEY_HERE\n\n" +
                "3. Restart the application\n\n" +
                "For now, I can help you with general CRM questions. What would you like to know?";

        return ChatResponse.builder()
                .message(fallbackMessage)
                .timestamp(LocalDateTime.now())
                .model("fallback")
                .build();
    }
    
    private ChatResponse getLocalDataResponse(String userMessage) {
        // When OpenAI API is unavailable (rate limit, etc.), use local CRM data
        try {
            Map<String, Object> crmData = crmAnalyticsService.getCRMStatistics();
            Map<String, Object> salesData = crmAnalyticsService.getSalesStatistics();
            
            String message = userMessage.toLowerCase();
            StringBuilder response = new StringBuilder();
            
            if (message.contains("sales") || message.contains("how many sales")) {
                response.append("**Sales Overview:**\n\n");
                response.append("📊 **Total Sales Data:**\n");
                response.append("• Total Leads: ").append(crmData.get("totalLeads")).append("\n");
                response.append("• Total Deals: ").append(crmData.get("totalDeals")).append("\n");
                response.append("• Won Deals: ").append(salesData.get("wonDeals")).append("\n");
                response.append("• Active Deals: ").append(salesData.get("activeDeals")).append("\n");
                
                if (salesData.containsKey("dealWinRate")) {
                    response.append("• Win Rate: ").append(String.format("%.1f", salesData.get("dealWinRate"))).append("%\n");
                }
                
                @SuppressWarnings("unchecked")
                Map<String, Long> dealsByStage = (Map<String, Long>) crmData.get("dealsByStage");
                if (dealsByStage != null) {
                    response.append("\n**Deals by Stage:**\n");
                    dealsByStage.forEach((stage, count) -> 
                        response.append("• ").append(stage).append(": ").append(count).append("\n")
                    );
                }
            } else if (message.contains("lead")) {
                response.append("**Leads Overview:**\n\n");
                response.append("📋 **Total Leads: ").append(crmData.get("totalLeads")).append("**\n\n");
                
                @SuppressWarnings("unchecked")
                Map<String, Long> leadsByStatus = (Map<String, Long>) crmData.get("leadsByStatus");
                if (leadsByStatus != null) {
                    response.append("**Leads by Status:**\n");
                    leadsByStatus.forEach((status, count) -> 
                        response.append("• ").append(status).append(": ").append(count).append("\n")
                    );
                }
            } else if (message.contains("deal")) {
                response.append("**Deals Overview:**\n\n");
                response.append("💼 **Total Deals: ").append(crmData.get("totalDeals")).append("**\n\n");
                
                @SuppressWarnings("unchecked")
                Map<String, Long> dealsByStage = (Map<String, Long>) crmData.get("dealsByStage");
                if (dealsByStage != null) {
                    response.append("**Deals by Stage:**\n");
                    dealsByStage.forEach((stage, count) -> 
                        response.append("• ").append(stage).append(": ").append(count).append("\n")
                    );
                }
            } else if (message.contains("ticket")) {
                response.append("**Tickets Overview:**\n\n");
                response.append("🎫 **Total Tickets: ").append(crmData.get("totalTickets")).append("**\n\n");
                
                @SuppressWarnings("unchecked")
                Map<String, Long> ticketsByStatus = (Map<String, Long>) crmData.get("ticketsByStatus");
                if (ticketsByStatus != null) {
                    response.append("**Tickets by Status:**\n");
                    ticketsByStatus.forEach((status, count) -> 
                        response.append("• ").append(status).append(": ").append(count).append("\n")
                    );
                }
            } else {
                // General CRM overview
                response.append("**CRM Overview:**\n\n");
                response.append("📊 **Summary:**\n");
                response.append("• Total Leads: ").append(crmData.get("totalLeads")).append("\n");
                response.append("• Total Deals: ").append(crmData.get("totalDeals")).append("\n");
                response.append("• Total Tickets: ").append(crmData.get("totalTickets")).append("\n");
                response.append("• Total Contacts: ").append(crmData.get("totalContacts")).append("\n\n");
                response.append("💡 **Tip:** Ask me about specific areas like 'sales', 'leads', 'deals', or 'tickets' for detailed information!");
            }
            
            response.append("\n\n*Note: OpenAI API rate limit was exceeded, so I'm showing you data directly from your CRM.*");
            
            return ChatResponse.builder()
                    .message(response.toString())
                    .timestamp(LocalDateTime.now())
                    .model("local-data")
                    .build();
                    
        } catch (Exception e) {
            log.error("Error generating local data response: {}", e.getMessage(), e);
            return ChatResponse.builder()
                    .message("I encountered an error accessing your CRM data. Please try again in a moment.")
                    .timestamp(LocalDateTime.now())
                    .model("error")
                    .build();
        }
    }
}

