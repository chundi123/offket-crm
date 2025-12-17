package com.offket.crm.dto.user;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSummaryDto {
    private Long id;
    private String username;
    private String email;
    private Boolean active;
    private String role; // Single role for display (first role if multiple)
    private java.util.Set<String> roles; // All roles
}