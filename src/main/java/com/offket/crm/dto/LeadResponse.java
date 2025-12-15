package com.offket.crm.dto;

import java.time.LocalDateTime;

public class LeadResponse {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String source;
    private String status;
    private UserSummary assignedTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    // getters + setters
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getEmail(){return email;} public void setEmail(String email){this.email=email;}
    public String getPhone(){return phone;} public void setPhone(String phone){this.phone=phone;}
    public String getSource(){return source;} public void setSource(String source){this.source=source;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
    public UserSummary getAssignedTo(){return assignedTo;} public void setAssignedTo(UserSummary assignedTo){this.assignedTo=assignedTo;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime createdAt){this.createdAt=createdAt;}
    public LocalDateTime getUpdatedAt(){return updatedAt;} public void setUpdatedAt(LocalDateTime updatedAt){this.updatedAt=updatedAt;}
}
