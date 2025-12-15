# Notification Service

A comprehensive microservice for managing multi-channel notifications including in-app, email, SMS, WhatsApp, and Kafka-based messaging.

## Features

### 1. In-App Notifications
- Real-time WebSocket notifications
- User-specific notification delivery
- Broadcast notifications to all users
- Notification read/unread status tracking
- Unread count tracking
- Kafka integration for event streaming

### 2. Email Notifications
- SMTP email sending
- HTML email support
- Delivery tracking
- Retry mechanism for failed emails
- Template-based emails

### 3. SMS Notifications
- Twilio SMS integration
- Delivery status tracking
- Retry mechanism
- International phone number support

### 4. WhatsApp Notifications
- WhatsApp Business API integration
- Text message support
- Delivery tracking
- Retry mechanism

### 5. Kafka-Based Messaging
- Kafka producer for sending notification events
- Kafka consumer for receiving notification requests
- Event streaming for real-time updates
- Integration with other microservices

## API Endpoints

### Send Notification

#### Single Notification
```
POST /api/notifications
Content-Type: application/json

{
  "userId": 1,
  "channel": "EMAIL",
  "type": "TASK_ASSIGNED",
  "title": "New Task Assigned",
  "message": "You have been assigned a new task",
  "recipient": "user@example.com",
  "referenceType": "TASK",
  "referenceId": 5
}
```

#### Bulk Notification
```
POST /api/notifications/bulk
Content-Type: application/json

{
  "userIds": [1, 2, 3],
  "channel": "IN_APP",
  "type": "INFO",
  "title": "System Update",
  "message": "System will be down for maintenance"
}
```

### Get Notifications

#### Get by User ID
```
GET /api/notifications/user/{userId}?page=0&size=20
```

#### Get by User and Channel
```
GET /api/notifications/user/{userId}/channel/{channel}?page=0&size=20
```

#### Get Unread Notifications
```
GET /api/notifications/user/{userId}/unread?page=0&size=20
```

#### Get Notification by ID
```
GET /api/notifications/{id}
```

### Mark as Read

#### Mark Single Notification as Read
```
PUT /api/notifications/{id}/read
```

#### Mark All as Read
```
PUT /api/notifications/user/{userId}/read-all
```

### Statistics

#### Get Unread Count
```
GET /api/notifications/user/{userId}/unread-count
```

#### Get Unread Count by Channel
```
GET /api/notifications/user/{userId}/unread-count/{channel}
```

### Notification Templates

#### Create Template
```
POST /api/notification-templates
Content-Type: application/json

{
  "code": "TASK_ASSIGNED_EMAIL",
  "type": "TASK_ASSIGNED",
  "channel": "EMAIL",
  "subject": "New Task: {{taskTitle}}",
  "body": "Hi {{userName}}, you have been assigned a new task: {{taskTitle}}",
  "organizationId": 1
}
```

#### List Templates
```
GET /api/notification-templates
```

#### Get Template by Code
```
GET /api/notification-templates/{code}
```

#### Toggle Template
```
PUT /api/notification-templates/{id}/toggle
```

## Configuration

### Database
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/notification_service
    username: root
    password: your_password
```

### Port
Default port: `8088`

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

### SMS Configuration (Twilio)
```yaml
sms:
  twilio:
    enabled: true
    account-sid: ${TWILIO_ACCOUNT_SID}
    auth-token: ${TWILIO_AUTH_TOKEN}
    from-number: ${TWILIO_FROM_NUMBER}
```

### WhatsApp Configuration
```yaml
whatsapp:
  api:
    base-url: https://graph.facebook.com/v18.0
    phone-number-id: ${WHATSAPP_PHONE_NUMBER_ID}
    access-token: ${WHATSAPP_ACCESS_TOKEN}
```

### Kafka Configuration
```yaml
spring:
  kafka:
    bootstrap-servers: localhost:9092
    consumer:
      group-id: notification-service-group
```

### WebSocket Configuration
```yaml
websocket:
  endpoint: /ws
  allowed-origins: "*"
```

## Notification Channels

### EMAIL
- Uses SMTP for sending
- Supports HTML content
- Delivery tracking
- Retry on failure

### SMS
- Twilio integration
- International support
- Delivery status tracking
- Retry mechanism

### WHATSAPP
- WhatsApp Business API
- Text messages
- Delivery tracking
- Retry mechanism

### IN_APP
- WebSocket real-time delivery
- User-specific channels
- Broadcast support
- Read/unread tracking

### PUSH
- Push notification support (extensible)
- Mobile app integration ready

## Template System

### Template Variables
Templates support variable replacement using `{{variableName}}` syntax:
- `{{userName}}` - User name
- `{{taskTitle}}` - Task title
- `{{ticketNumber}}` - Ticket number
- Custom variables via `templateVariables` map

### Example Template
```
Subject: Task Reminder: {{taskTitle}}
Body: Hi {{userName}}, your task "{{taskTitle}}" is due in {{hoursRemaining}} hours.
```

## Kafka Integration

### Topics

#### crm.notification.requests
Consumes notification requests from other services:
```json
{
  "userId": 1,
  "channel": "EMAIL",
  "type": "TASK_ASSIGNED",
  "title": "New Task",
  "message": "You have a new task",
  "recipient": "user@example.com"
}
```

#### crm.notification.events
Publishes notification events:
```json
{
  "eventType": "notification.sent",
  "notificationId": 123,
  "userId": 1,
  "channel": "EMAIL",
  "type": "TASK_ASSIGNED",
  "timestamp": "2025-01-15T10:30:00Z"
}
```

#### crm.notifications
Alternative topic for notification requests

## WebSocket Integration

### Connect to WebSocket
```javascript
const socket = new SockJS('http://localhost:8088/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function(frame) {
    // Subscribe to user-specific notifications
    stompClient.subscribe('/user/' + userId + '/notifications', function(notification) {
        const data = JSON.parse(notification.body);
        console.log('Received notification:', data);
    });
    
    // Subscribe to broadcast notifications
    stompClient.subscribe('/topic/notifications', function(notification) {
        const data = JSON.parse(notification.body);
        console.log('Broadcast notification:', data);
    });
});
```

## Scheduled Tasks

1. **Retry Failed Notifications**: Runs every minute
   - Retries failed notifications up to max retries
   - Updates retry count

2. **Process Pending Notifications**: Runs every 30 seconds
   - Processes notifications that are pending for more than 30 seconds
   - Ensures timely delivery

## Usage Examples

### Send Email Notification
```bash
curl -X POST http://localhost:8088/api/notifications \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "channel": "EMAIL",
    "type": "TASK_ASSIGNED",
    "title": "New Task Assigned",
    "message": "You have been assigned a new task",
    "recipient": "user@example.com"
  }'
```

### Send SMS Notification
```bash
curl -X POST http://localhost:8088/api/notifications \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "channel": "SMS",
    "type": "TASK_REMINDER",
    "title": "Task Reminder",
    "message": "Your task is due in 1 hour",
    "recipient": "+1234567890"
  }'
```

### Send WhatsApp Notification
```bash
curl -X POST http://localhost:8088/api/notifications \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "channel": "WHATSAPP",
    "type": "TICKET_CREATED",
    "title": "Ticket Created",
    "message": "Your ticket #12345 has been created",
    "recipient": "+1234567890"
  }'
```

### Send In-App Notification
```bash
curl -X POST http://localhost:8088/api/notifications \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "channel": "IN_APP",
    "type": "INFO",
    "title": "System Update",
    "message": "System will be updated tonight"
  }'
```

### Send Bulk Notification
```bash
curl -X POST http://localhost:8088/api/notifications/bulk \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "userIds": [1, 2, 3, 4, 5],
    "channel": "IN_APP",
    "type": "INFO",
    "title": "Team Announcement",
    "message": "Team meeting at 3 PM today"
  }'
```

### Use Template
```bash
curl -X POST http://localhost:8088/api/notifications \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "channel": "EMAIL",
    "type": "TASK_ASSIGNED",
    "templateCode": "TASK_ASSIGNED_EMAIL",
    "templateVariables": {
      "userName": "John Doe",
      "taskTitle": "Follow up with client",
      "hoursRemaining": "24"
    },
    "recipient": "user@example.com"
  }'
```

## Integration

This service integrates with:
- **Task Service**: For task-related notifications
- **Ticket Service**: For ticket-related notifications
- **Lead Service**: For lead-related notifications
- **Deal Service**: For deal-related notifications
- **Contact Service**: For contact-related notifications
- **Kafka**: For event streaming
- **Twilio**: For SMS
- **WhatsApp Business API**: For WhatsApp messages
- **SMTP**: For email

## Kafka Event Publishing

The service publishes events to `crm.notification.events` topic when:
- Notification is sent
- Notification delivery status changes
- Notification is read

Other services can subscribe to these events for real-time updates.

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

