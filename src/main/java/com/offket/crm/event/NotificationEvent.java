package com.offket.crm.event;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotificationEvent {
    private Long userId;
    private String title;
    private String message;
    private String type; // INFO, WARNING, ERROR, SUCCESS
    private Long referenceId;
    private String referenceType; // LEAD, DEAL, TASK, TICKET
}