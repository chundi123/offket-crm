# Audit Log Service

A comprehensive microservice for tracking and logging all system activities including login events, data changes, admin actions, and payment actions.

## Features

### 1. Login Tracking
- **Login Events**: Track successful and failed login attempts
- **Session Management**: Track login duration and logout events
- **Security Monitoring**: Detect suspicious login patterns
- **Device Information**: Track device, IP address, and location
- **Failed Login Tracking**: Monitor failed login attempts for security

### 2. Data Change Logs
- **Entity Tracking**: Track changes to any entity (Lead, Deal, Contact, Ticket, etc.)
- **Change History**: Complete audit trail of all changes
- **Before/After Values**: Capture old and new values
- **Changed Fields**: Track which specific fields changed
- **Sensitive Data Protection**: Flag sensitive data changes

### 3. Admin Action Logs
- **Admin Activities**: Track all admin actions
- **Critical Actions**: Flag critical admin operations
- **Approval Workflow**: Require approval for sensitive actions
- **Target Tracking**: Track what entity/admin was affected
- **Action Types**: USER_CREATE, USER_UPDATE, ROLE_CHANGE, PERMISSION_GRANT, etc.

### 4. Payment Action Logs
- **Payment Tracking**: Track all payment-related actions
- **Transaction History**: Complete payment transaction audit trail
- **Fraud Detection**: Flag fraudulent payments
- **Gateway Integration**: Track payment gateway interactions
- **Amount Tracking**: Track payment amounts and totals

### 5. General Audit Logs
- **Unified Logging**: General-purpose audit logging
- **Log Levels**: INFO, WARNING, ERROR, CRITICAL
- **Search & Filter**: Advanced search and filtering capabilities
- **Retention Management**: Automatic cleanup of old logs

## Project Structure

```
audit-service/
├── src/main/java/com/offket/auditservice/
│   ├── model/
│   │   ├── AuditLog.java
│   │   ├── LoginEvent.java
│   │   ├── DataChangeLog.java
│   │   ├── AdminActionLog.java
│   │   ├── PaymentActionLog.java
│   │   └── Enums (AuditLogType, AuditLogLevel, LoginStatus)
│   ├── dto/
│   │   ├── AuditLogRequest.java / AuditLogResponse.java
│   │   ├── LoginEventRequest.java / LoginEventResponse.java
│   │   ├── DataChangeLogRequest.java / DataChangeLogResponse.java
│   │   ├── AdminActionLogRequest.java / AdminActionLogResponse.java
│   │   ├── PaymentActionLogRequest.java / PaymentActionLogResponse.java
│   │   └── AuditLogSearchRequest.java
│   ├── repository/
│   │   ├── AuditLogRepository.java
│   │   ├── LoginEventRepository.java
│   │   ├── DataChangeLogRepository.java
│   │   ├── AdminActionLogRepository.java
│   │   └── PaymentActionLogRepository.java
│   ├── service/
│   │   ├── AuditLogService.java
│   │   ├── LoginEventService.java
│   │   ├── DataChangeLogService.java
│   │   ├── AdminActionLogService.java
│   │   └── PaymentActionLogService.java
│   ├── consumer/
│   │   ├── AuditLogConsumer.java
│   │   ├── LoginEventConsumer.java
│   │   ├── DataChangeConsumer.java
│   │   ├── AdminActionConsumer.java
│   │   └── PaymentActionConsumer.java
│   ├── controller/
│   │   ├── AuditLogController.java
│   │   ├── LoginEventController.java
│   │   ├── DataChangeLogController.java
│   │   ├── AdminActionLogController.java
│   │   └── PaymentActionLogController.java
│   ├── security/
│   │   ├── JwtService.java
│   │   └── JwtAuthenticationFilter.java
│   └── config/
│       ├── SecurityConfig.java
│       └── KafkaConfig.java
└── src/main/resources/
    └── application.yml
```

## API Endpoints

### General Audit Logs
- `POST /api/audit-logs` - Create audit log
- `GET /api/audit-logs/{id}` - Get audit log by ID
- `POST /api/audit-logs/search` - Search audit logs
- `DELETE /api/audit-logs/cleanup` - Delete old logs

### Login Events
- `POST /api/audit/login-events` - Log login event
- `GET /api/audit/login-events/{id}` - Get login event by ID
- `GET /api/audit/login-events` - Get login events (with filters)
- `GET /api/audit/login-events/failed/{userId}` - Get recent failed logins
- `GET /api/audit/login-events/suspicious` - Get suspicious logins
- `PUT /api/audit/login-events/logout/{sessionId}` - Update logout time

### Data Change Logs
- `POST /api/audit/data-changes` - Log data change
- `GET /api/audit/data-changes/{id}` - Get data change log by ID
- `GET /api/audit/data-changes` - Get data change logs (with filters)
- `GET /api/audit/data-changes/history/{entityType}/{entityId}` - Get entity change history

### Admin Action Logs
- `POST /api/audit/admin-actions` - Log admin action
- `GET /api/audit/admin-actions/{id}` - Get admin action log by ID
- `GET /api/audit/admin-actions` - Get admin actions (with filters)
- `GET /api/audit/admin-actions/critical` - Get critical actions
- `GET /api/audit/admin-actions/pending-approvals` - Get pending approvals
- `POST /api/audit/admin-actions/{id}/approve` - Approve admin action

### Payment Action Logs
- `POST /api/audit/payment-actions` - Log payment action
- `GET /api/audit/payment-actions/{id}` - Get payment action log by ID
- `GET /api/audit/payment-actions/transaction/{transactionId}` - Get payment by transaction ID
- `GET /api/audit/payment-actions` - Get payment actions (with filters)
- `GET /api/audit/payment-actions/fraudulent` - Get fraudulent payments
- `GET /api/audit/payment-actions/total-amount` - Get total amount by date range

## Kafka Integration

The service consumes events from Kafka topics:
- `audit-log-events` - General audit log events
- `login-events` - Login event notifications
- `data-change-events` - Data change notifications
- `admin-action-events` - Admin action notifications
- `payment-action-events` - Payment action notifications

## Configuration

### application.yml

```yaml
spring:
  application:
    name: audit-service
  datasource:
    url: jdbc:mysql://localhost:3306/audit_service
    username: root
    password: your_password
  kafka:
    bootstrap-servers: localhost:9092

server:
  port: 8091

audit:
  retention:
    days: 365
  login:
    track-failed-attempts: true
    track-successful-logins: true
  data-change:
    track-all-changes: true
    sensitive-fields: password,ssn,creditCard,apiKey
```

## Dependencies

- Spring Boot 3.5.7
- Spring Data JPA
- Spring Security with JWT
- Spring Kafka
- MySQL Connector
- OpenAPI/Swagger

## Setup and Running

1. **Database Setup**
   ```sql
   CREATE DATABASE audit_service;
   ```

2. **Kafka Setup**
   - Ensure Kafka is running on localhost:9092
   - Create topics: audit-log-events, login-events, data-change-events, admin-action-events, payment-action-events

3. **Update Configuration**
   - Update `application.yml` with your database credentials
   - Configure Kafka bootstrap servers

4. **Build and Run**
   ```bash
   cd audit-service
   mvn clean install
   mvn spring-boot:run
   ```

5. **Access Swagger UI**
   - http://localhost:8091/swagger-ui.html

## Integration with Other Services

Other services can send audit events via:
1. **REST API**: Direct API calls to audit endpoints
2. **Kafka**: Publish events to Kafka topics (recommended for async logging)

## Scheduled Tasks

- **Log Cleanup**: Automatically deletes logs older than retention period (default: 365 days)
- Runs daily at 2 AM

## Security Features

- **Sensitive Data Protection**: Flags sensitive data changes
- **Suspicious Login Detection**: Identifies suspicious login patterns
- **Fraud Detection**: Flags fraudulent payment activities
- **Approval Workflow**: Requires approval for critical admin actions

## Next Steps

1. Implement log archiving to cold storage
2. Add log export functionality (CSV, JSON)
3. Implement real-time alerting for critical events
4. Add dashboard for audit log visualization
5. Implement log compression for storage efficiency
6. Add log retention policies per log type
7. Implement log search indexing for faster queries
8. Add compliance reporting (GDPR, SOX, etc.)

