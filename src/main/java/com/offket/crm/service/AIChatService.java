package com.offket.crm.service;

import com.offket.crm.dto.ai.ChatRequest;
import com.offket.crm.dto.ai.ChatResponse;

public interface AIChatService {
    ChatResponse chat(ChatRequest request);
}

