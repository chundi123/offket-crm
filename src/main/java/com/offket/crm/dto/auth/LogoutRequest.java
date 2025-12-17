package com.offket.crm.dto.auth;

import lombok.Data;

@Data
public class LogoutRequest {
    // Token is optional - can be extracted from Authorization header if not provided
    private String token;
}