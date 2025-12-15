package com.offket.crm.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {
    private String message;
    private LocalDateTime timestamp;
    private String model; // e.g., "gpt-4"
    private Integer tokensUsed; // Optional: token count
}

