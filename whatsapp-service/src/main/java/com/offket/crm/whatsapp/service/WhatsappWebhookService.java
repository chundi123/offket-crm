package com.offket.crm.whatsapp.service;

import com.fasterxml.jackson.databind.JsonNode;

public interface WhatsappWebhookService {
    void processIncomingMessage(JsonNode messageNode, String phoneNumberId);
    void processStatusUpdate(JsonNode statusNode);
}