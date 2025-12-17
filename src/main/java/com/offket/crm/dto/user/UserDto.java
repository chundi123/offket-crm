package com.offket.crm.dto.user;

import com.offket.crm.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.Set;

@Data
public class UserDto {
    private Long id;
    
    @NotBlank
    private String username;
    
    @Email
    @NotBlank
    private String email;
    
    private String password;
    
    private Set<String> roles;
    private Boolean active;
    private Boolean paused;
    private Long organizationId;
    private Long teamId;
    
    // Helper methods for compatibility
    public boolean isActive() {
        return active != null ? active : false;
    }
    
    public boolean isPaused() {
        return paused != null ? paused : false;
    }
    
    public static UserDto from(com.offket.crm.model.User user) {
        UserDto dto = new UserDto();
        dto.id = user.getId();
        dto.username = user.getUsername();
        dto.email = user.getEmail();
        dto.active = user.isActive();
        dto.paused = user.getPaused() != null ? user.getPaused() : false;
        dto.organizationId = user.getOrganizationId();
        dto.teamId = user.getTeamId();
        if (user.getRoles() != null) {
            dto.roles = user.getRoles().stream().map(Role::getName).collect(java.util.stream.Collectors.toSet());
        }
        return dto;
    }
}