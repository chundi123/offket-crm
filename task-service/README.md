# Task Service

A comprehensive microservice for managing tasks with assignment, due dates, auto reminders, and smart calendar sync (Google Calendar, Outlook).

## Features

### 1. Task Assignment
- Assign tasks to users
- Reassign tasks
- Track task ownership
- Assignment notifications
- Team and organization-based assignment

### 2. Due Dates
- Set due dates for tasks
- Track overdue tasks
- Tasks due today
- Tasks due in date range
- Automatic overdue detection

### 3. Auto Reminders
- Automatic reminder creation (1 hour before due date)
- Custom reminder scheduling
- Multiple reminder types (EMAIL, SMS, PUSH, IN_APP)
- Scheduled reminder processing (every 5 minutes)
- Reminder status tracking (PENDING, SENT, FAILED)

### 4. Smart Calendar Sync
- **Google Calendar**: Full sync support with OAuth2
- **Outlook Calendar**: Microsoft Graph API integration
- Automatic event creation/update/deletion
- Bidirectional sync support
- Calendar event ID tracking
- Sync status monitoring

## API Endpoints

### Task Management

#### Create Task
```
POST /api/tasks
Content-Type: application/json

{
  "title": "Follow up with client",
  "description": "Call client to discuss proposal",
  "priority": "HIGH",
  "assignedToUserId": 1,
  "dueDate": "2025-01-20T14:00:00Z",
  "startDate": "2025-01-20T13:00:00Z",
  "estimatedDurationMinutes": 60,
  "syncToCalendar": true,
  "organizationId": 1,
  "teamId": 2
}
```

#### Update Task
```
PUT /api/tasks/{id}
Content-Type: application/json

{
  "title": "Updated title",
  "status": "IN_PROGRESS",
  "priority": "URGENT",
  "dueDate": "2025-01-21T14:00:00Z"
}
```

#### Get Task
```
GET /api/tasks/{id}
```

#### List Tasks
```
GET /api/tasks?status=PENDING&priority=HIGH&assignedToUserId=1&page=0&size=20
```

#### Complete Task
```
PUT /api/tasks/{id}/complete
```

#### Cancel Task
```
PUT /api/tasks/{id}/cancel
```

#### Delete Task
```
DELETE /api/tasks/{id}
```

### Task Assignment

#### Assign Task
```
POST /api/tasks/assign
Content-Type: application/json

{
  "taskId": 1,
  "userId": 5,
  "note": "Please prioritize this task"
}
```

#### Reassign Task
```
PUT /api/tasks/{id}/reassign/{userId}
```

### Due Dates

#### Get Overdue Tasks
```
GET /api/tasks/overdue
```

#### Get Tasks Due Today
```
GET /api/tasks/due-today
```

#### Get Tasks Due Between Dates
```
GET /api/tasks/due-between?startDate=2025-01-20T00:00:00Z&endDate=2025-01-25T23:59:59Z
```

### Reminders

#### Create Reminder
```
POST /api/tasks/reminders
Content-Type: application/json

{
  "taskId": 1,
  "reminderTime": "2025-01-20T13:00:00Z",
  "reminderType": "EMAIL"
}
```

### Calendar Sync

#### Sync Task to Calendar
```
PUT /api/tasks/{id}/sync-calendar?provider=GOOGLE&userId=1
```

#### Unsync Task from Calendar
```
DELETE /api/tasks/{id}/unsync-calendar?provider=GOOGLE
```

#### Get Calendar Authorization URL
```
GET /api/calendar/auth-url/GOOGLE?userId=1
```

#### Handle OAuth Callback
```
GET /api/calendar/callback/GOOGLE?code=AUTH_CODE&userId=1
```

#### Sync All User Tasks
```
POST /api/calendar/sync-all/GOOGLE?userId=1
```

### Entity Mapping

#### Create Task for Entity (Lead, Deal, Contact, Ticket)
```
POST /api/tasks/for-entity/LEAD/{leadId}
Content-Type: application/json

{
  "title": "Follow up lead",
  "assignedToUserId": 1,
  "dueDate": "2025-01-20T14:00:00Z"
}
```

#### Get Tasks for Entity
```
GET /api/tasks/for-entity/LEAD/{leadId}
```

### Statistics

#### Get Task Count
```
GET /api/tasks/stats/count?status=PENDING
```

#### Get Active Task Count by User
```
GET /api/tasks/stats/active/{userId}
```

## Configuration

### Database
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/task_service
    username: root
    password: your_password
```

### Port
Default port: `8087`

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

### Google Calendar Configuration
```yaml
calendar:
  google:
    enabled: true
    client-id: ${GOOGLE_CLIENT_ID}
    client-secret: ${GOOGLE_CLIENT_SECRET}
    redirect-uri: ${GOOGLE_REDIRECT_URI}
```

### Outlook Calendar Configuration
```yaml
calendar:
  outlook:
    enabled: true
    client-id: ${OUTLOOK_CLIENT_ID}
    client-secret: ${OUTLOOK_CLIENT_SECRET}
    tenant-id: ${OUTLOOK_TENANT_ID}
    redirect-uri: ${OUTLOOK_REDIRECT_URI}
```

### Reminder Configuration
```yaml
reminders:
  enabled: true
  check-interval-ms: 300000  # Check every 5 minutes
  default-reminder-minutes: 60  # Default reminder 1 hour before due
  overdue-check-interval-ms: 3600000  # Check overdue every hour
```

### Kafka Configuration
```yaml
spring:
  kafka:
    bootstrap-servers: localhost:9092
    consumer:
      group-id: task-service-group
```

## Auto Reminders

### Default Behavior
- When a task is created with a due date, a reminder is automatically created 1 hour before the due date
- Reminders are processed every 5 minutes (configurable)
- Reminders send email notifications to assigned users
- Reminder status is tracked (PENDING, SENT, FAILED)

### Custom Reminders
- Create custom reminders with specific times
- Support for multiple reminder types
- Retry logic for failed reminders

## Calendar Sync

### Google Calendar
1. **Setup**: Configure OAuth2 credentials in `application.yml`
2. **Authorization**: Get authorization URL via `/api/calendar/auth-url/GOOGLE?userId={userId}`
3. **Callback**: Handle OAuth callback to store credentials
4. **Sync**: Tasks are automatically synced when `syncToCalendar: true` is set

### Outlook Calendar
1. **Setup**: Configure Microsoft Graph API credentials
2. **Authorization**: Get authorization URL via `/api/calendar/auth-url/OUTLOOK?userId={userId}`
3. **Callback**: Handle OAuth callback
4. **Sync**: Tasks sync to Outlook Calendar

### Sync Features
- Automatic event creation when task is created
- Event updates when task is modified
- Event deletion when task is cancelled/deleted
- Bidirectional sync support (coming soon)
- Sync status tracking

## Scheduled Tasks

1. **Reminder Processing**: Runs every 5 minutes (configurable)
   - Processes pending reminders
   - Sends email notifications
   - Updates reminder status

2. **Overdue Check**: Runs every hour (configurable)
   - Identifies overdue tasks
   - Sends overdue notifications

## Usage Examples

### Creating a Task with Calendar Sync
```bash
curl -X POST http://localhost:8087/api/tasks \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Client Meeting",
    "description": "Quarterly review meeting",
    "priority": "HIGH",
    "assignedToUserId": 1,
    "dueDate": "2025-01-20T14:00:00Z",
    "startDate": "2025-01-20T13:00:00Z",
    "syncToCalendar": true
  }'
```

### Creating a Custom Reminder
```bash
curl -X POST http://localhost:8087/api/tasks/reminders \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "taskId": 1,
    "reminderTime": "2025-01-20T12:00:00Z",
    "reminderType": "EMAIL"
  }'
```

### Syncing to Google Calendar
```bash
# Step 1: Get authorization URL
curl -X GET "http://localhost:8087/api/calendar/auth-url/GOOGLE?userId=1" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Step 2: User authorizes and gets code
# Step 3: Handle callback
curl -X GET "http://localhost:8087/api/calendar/callback/GOOGLE?code=AUTH_CODE&userId=1" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Step 4: Sync task
curl -X PUT "http://localhost:8087/api/tasks/1/sync-calendar?provider=GOOGLE&userId=1" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Integration

This service integrates with:
- **Contact Service**: For contact-related tasks
- **Lead Service**: For lead-related tasks
- **Deal Service**: For deal-related tasks
- **Ticket Service**: For ticket-related tasks
- **Google Calendar API**: For calendar sync
- **Microsoft Graph API**: For Outlook sync
- **Email Service**: For reminders
- **Kafka**: For event streaming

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

## Google Calendar Setup

1. Create a project in Google Cloud Console
2. Enable Google Calendar API
3. Create OAuth2 credentials
4. Download credentials.json to `src/main/resources/`
5. Configure client ID and secret in `application.yml`

## Outlook Calendar Setup

1. Register application in Azure Portal
2. Configure Microsoft Graph API permissions
3. Get client ID, secret, and tenant ID
4. Configure in `application.yml`

## License

Copyright © 2025 Offket CRM

