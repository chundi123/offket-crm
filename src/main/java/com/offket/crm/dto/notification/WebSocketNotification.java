package com.offket.crm.dto.notification;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WebSocketNotification {
    private Long id;
    private String title;
    private String message;
    private String type;
    private LocalDateTime createdAt;
    private Boolean read;
}