package com.offket.auditservice.model;

public enum AuditLogType {
    LOGIN,
    LOGOUT,
    DATA_CREATE,
    DATA_UPDATE,
    DATA_DELETE,
    ADMIN_ACTION,
    PAYMENT_ACTION,
    SECURITY_EVENT,
    SYSTEM_EVENT,
    CUSTOM
}

