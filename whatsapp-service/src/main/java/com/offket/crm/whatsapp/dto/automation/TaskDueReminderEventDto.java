package com.offket.crm.whatsapp.dto.automation;

import lombok.Data;

@Data
public class TaskDueReminderEventDto {
    private Long taskId;
    private String taskTitle;
    private String assignedTo;
    private String assignedToPhoneNumber;
    private String dueDate;
    private String priority;
}