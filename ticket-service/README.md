# Ticket Service

A comprehensive microservice for managing support tickets with SLA timers, auto-escalation, and multi-channel notifications (Email, WhatsApp, Chatbot).

## Features

### 1. Support Ticket CRUD
- Full CRUD operations for tickets
- Automatic ticket number generation (TKT-YYYYMMDD-XXXXXX)
- Ticket status management (OPEN, IN_PROGRESS, RESOLVED, CLOSED, REOPENED)
- Priority levels (LOW, MEDIUM, HIGH, URGENT)
- Advanced search and filtering
- Ticket comments and updates tracking
- First response time tracking

### 2. SLA Timers
- Automatic SLA deadline calculation
- Real-time SLA state monitoring (ACTIVE, WARNING, BREACHED, RESOLVED)
- Scheduled SLA updates (configurable interval)
- SLA warning threshold configuration
- Remaining SLA time calculation
- SLA breach detection and notifications

### 3. Auto Escalation
- Configurable escalation rules per priority level
- Time-based escalation (escalate after X minutes)
- Priority increase on escalation
- Escalate to specific user or queue
- Automatic escalation for overdue tickets
- Escalation count tracking
- Scheduled escalation checks

### 4. Multi-Channel Notifications
- **Email**: Ticket creation, updates, SLA warnings/breaches, escalations
- **WhatsApp**: Customer notifications, SLA alerts
- **Chatbot**: Kafka events for chatbot integration
- **In-App**: Real-time notifications via Kafka

## API Endpoints

### Ticket Management

#### Create Ticket
```
POST /api/tickets
Content-Type: application/json

{
  "subject": "Unable to login",
  "description": "I cannot access my account",
  "priority": "HIGH",
  "assignedToUserId": 1,
  "contactId": 5,
  "customerId": 10,
  "slaHours": 24,
  "organizationId": 1,
  "teamId": 2
}
```

#### Update Ticket
```
PUT /api/tickets/{id}
Content-Type: application/json

{
  "subject": "Updated subject",
  "status": "IN_PROGRESS",
  "priority": "URGENT",
  "slaHours": 12
}
```

#### Get Ticket
```
GET /api/tickets/{id}
GET /api/tickets/number/{ticketNumber}
```

#### List Tickets
```
GET /api/tickets?status=OPEN&priority=HIGH&assignedToUserId=1&page=0&size=20
```

#### Resolve Ticket
```
PUT /api/tickets/{id}/resolve
```

#### Close Ticket
```
PUT /api/tickets/{id}/close
```

#### Reopen Ticket
```
PUT /api/tickets/{id}/reopen
```

#### Delete Ticket
```
DELETE /api/tickets/{id}
```

### Ticket Comments

#### Add Comment
```
POST /api/tickets/comments
Content-Type: application/json

{
  "ticketId": 1,
  "comment": "Working on this issue",
  "isInternal": false
}
```

#### Get Comments
```
GET /api/tickets/{id}/comments
```

### Escalation Rules

#### Create Escalation Rule
```
POST /api/escalation-rules
Content-Type: application/json

{
  "priority": "HIGH",
  "escalationAfterMinutes": 120,
  "escalateToUserId": 5,
  "increasePriority": true,
  "organizationId": 1
}
```

#### List Escalation Rules
```
GET /api/escalation-rules
```

#### Toggle Escalation Rule
```
PUT /api/escalation-rules/{id}/toggle
```

### Statistics

#### Get Ticket Count
```
GET /api/tickets/stats/count?status=OPEN
```

#### Get SLA Statistics
```
GET /api/tickets/stats/sla?slaState=BREACHED
```

## Configuration

### Database
The service uses MySQL database. Configure in `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ticket_service
    username: root
    password: your_password
```

### Port
Default port: `8086`

### JWT Security
```yaml
security:
  jwt:
    secret: "your-secret-key-at-least-32-characters"
    access-token-validity-ms: 3600000
```

### Email Configuration
```yaml
spring:
  mail:
    host: smtp.gmail.com
    port: 587
    username: ${MAIL_USERNAME}
    password: ${MAIL_PASSWORD}
```

### WhatsApp Configuration
```yaml
whatsapp:
  api:
    base-url: https://graph.facebook.com/v18.0
    phone-number-id: ${WHATSAPP_PHONE_NUMBER_ID}
    access-token: ${WHATSAPP_ACCESS_TOKEN}
```

### SLA Configuration
```yaml
sla:
  update-interval-ms: 60000  # Update every minute
  warning-threshold-percent: 25  # Warn when 25% time remaining
  escalation:
    enabled: true
    check-interval-ms: 300000  # Check every 5 minutes
```

### Kafka Configuration
```yaml
spring:
  kafka:
    bootstrap-servers: localhost:9092
    consumer:
      group-id: ticket-service-group
```

## SLA Timer Behavior

- **ACTIVE**: Ticket is within SLA, no action needed
- **WARNING**: Ticket is approaching SLA deadline (configurable threshold)
- **BREACHED**: Ticket has exceeded SLA deadline
- **RESOLVED**: Ticket is closed/resolved, SLA no longer applies

SLA timers are updated automatically via scheduled tasks every minute (configurable).

## Auto Escalation

Escalation rules define:
- **Priority Level**: Which ticket priority this rule applies to
- **Escalation After Minutes**: How long to wait before escalating
- **Escalate To User/Queue**: Where to escalate the ticket
- **Increase Priority**: Whether to increase priority on escalation

Escalation checks run every 5 minutes (configurable) and automatically escalate tickets that:
- Have exceeded their escalation time threshold
- Are overdue (past due date)
- Are approaching SLA breach

## Notifications

### Email Notifications
- Sent when tickets are created, updated, escalated, resolved, or closed
- SLA warnings and breaches
- Sent to assigned users and customers

### WhatsApp Notifications
- Customer-facing notifications
- SLA warnings
- Ticket status updates

### Chatbot Integration
- Kafka events published to `crm.tickets.events` topic
- Event types: `ticket.created`, `ticket.updated`, `ticket.escalated`, 
  `ticket.sla.warning`, `ticket.sla.breached`, `ticket.resolved`, `ticket.closed`
- Chatbot can subscribe to these events for real-time updates

## Database Schema

### Tickets Table
- Comprehensive ticket information
- SLA tracking (deadline, state)
- Escalation tracking
- Links to contacts, deals, organizations, teams

### Ticket Updates Table
- Tracks all changes to tickets
- Field-level change tracking
- Audit trail

### Ticket Comments Table
- Internal and external comments
- Comment timestamps
- Links to tickets

### Escalation Rules Table
- Priority-based escalation rules
- Time thresholds
- Escalation targets

### Ticket Notifications Table
- Multi-channel notification tracking
- Delivery status
- Retry logic

## Usage Examples

### Creating a Ticket with SLA
```bash
curl -X POST http://localhost:8086/api/tickets \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "subject": "Server Down",
    "description": "Production server is not responding",
    "priority": "URGENT",
    "assignedToUserId": 1,
    "contactId": 5,
    "slaHours": 2
  }'
```

### Adding a Comment
```bash
curl -X POST http://localhost:8086/api/tickets/comments \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "ticketId": 1,
    "comment": "Investigating the issue",
    "isInternal": false
  }'
```

### Creating an Escalation Rule
```bash
curl -X POST http://localhost:8086/api/escalation-rules \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "priority": "URGENT",
    "escalationAfterMinutes": 30,
    "escalateToUserId": 5,
    "increasePriority": true
  }'
```

## Integration

This service integrates with:
- **Contact Service**: For customer/contact information
- **WhatsApp Service**: For WhatsApp messaging
- **Email Service**: For email notifications
- **Kafka**: For event streaming and chatbot integration
- **Auth Service**: For JWT authentication

## Scheduled Tasks

1. **SLA Updates**: Runs every minute (configurable)
   - Updates SLA state for all open tickets
   - Sends warnings and breach notifications

2. **Escalation Checks**: Runs every 5 minutes (configurable)
   - Checks tickets for escalation conditions
   - Automatically escalates tickets based on rules

## Development

### Build
```bash
mvn clean install
```

### Run
```bash
mvn spring-boot:run
```

### Test
```bash
mvn test
```

## License

Copyright © 2025 Offket CRM

