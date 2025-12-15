package com.offket.crm.dto.task;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.offket.crm.dto.user.UserSummaryDto;
import org.hibernate.LazyInitializationException;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime dueDate;
    private String status;
    private UserSummaryDto assignedTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public static TaskResponse from(com.offket.crm.model.Task task) {
        TaskResponse response = new TaskResponse();
        response.setId(task.getId());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setDueDate(task.getDueDate());
        response.setStatus(task.getStatus() != null ? task.getStatus().name() : null);
        response.setCreatedAt(task.getCreatedAt());
        response.setUpdatedAt(task.getUpdatedAt());
        
        try {
            if (task.getAssignedTo() != null) {
                UserSummaryDto assignedTo = new UserSummaryDto();
                assignedTo.setId(task.getAssignedTo().getId());
                assignedTo.setUsername(task.getAssignedTo().getUsername());
                assignedTo.setEmail(task.getAssignedTo().getEmail());
                response.setAssignedTo(assignedTo);
            }
        } catch (LazyInitializationException e) {
            LoggerFactory.getLogger(TaskResponse.class)
                .warn("Could not initialize assigned user for task ID {}: {}", task.getId(), e.getMessage());
        }
        
        return response;
    }
}