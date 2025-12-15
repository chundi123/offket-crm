package com.offket.crm.dto.user;

import lombok.Data;

@Data
public class UserSearchRequest {
    private String search;
    private Boolean active;
}