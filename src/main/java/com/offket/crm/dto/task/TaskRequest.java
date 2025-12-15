package com.offket.crm.dto.task;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.offket.crm.model.EntityType;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TaskRequest {
    @NotBlank
    private String title;
    
    private String description;
    
    private LocalDateTime dueDate;
    
    // Status is optional - defaults to TODO in service
    private String status;
    
    // assignedToId is optional - if null, assigned to current user
    private Long assignedToId;
    
    private Long relatedEntityId;
    
    private EntityType relatedEntityType;
}