# Contact Service

A comprehensive microservice for managing customer contacts with full directory functionality, lead & deal mapping, and complete interaction history tracking.

## Features

### 1. Customer Directory
- Full CRUD operations for contacts
- Advanced search and filtering
- Contact status management (ACTIVE, INACTIVE, ARCHIVED)
- Organization and team-based filtering
- Owner assignment
- Comprehensive contact information (name, email, phone, address, company, job title, etc.)

### 2. Lead & Deal Mapping
- Map contacts to leads
- Map contacts to deals
- Update lead/deal mappings
- Query contacts by lead ID
- Query contacts by deal ID
- Statistics for contacts with leads/deals

### 3. Full Interaction History
- Track all interactions with contacts
- Multiple interaction types:
  - EMAIL
  - PHONE_CALL
  - MEETING
  - NOTE
  - TASK
  - DEAL_CREATED
  - DEAL_UPDATED
  - LEAD_CONVERTED
  - DOCUMENT_SHARED
  - FOLLOW_UP
  - OTHER
- Filter interactions by type, date range
- Link interactions to related entities (leads, deals, tasks)
- Mark important interactions
- Track interaction duration
- Store metadata as JSON

## API Endpoints

### Contact Management

#### Create Contact
```
POST /api/contacts
Content-Type: application/json

{
  "name": "John Doe",
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phone": "+1234567890",
  "company": "Acme Corp",
  "jobTitle": "CEO",
  "status": "ACTIVE",
  "ownerUserId": 1,
  "leadId": 5,
  "dealId": 10
}
```

#### Update Contact
```
PUT /api/contacts/{id}
Content-Type: application/json

{
  "name": "John Doe Updated",
  "email": "john.doe.new@example.com"
}
```

#### Get Contact
```
GET /api/contacts/{id}
```

#### List Contacts
```
GET /api/contacts?status=ACTIVE&ownerUserId=1&page=0&size=20&sortBy=createdAt&sortDir=DESC
```

#### Get Contact Directory (with statistics)
```
GET /api/contacts/directory?status=ACTIVE&page=0&size=20
```

#### Delete Contact
```
DELETE /api/contacts/{id}
```

#### Assign Contact to User
```
PUT /api/contacts/{id}/assign?userId=2
```

### Lead & Deal Mapping

#### Map Contact to Lead
```
PUT /api/contacts/{id}/lead/{leadId}
```

#### Map Contact to Deal
```
PUT /api/contacts/{id}/deal/{dealId}
```

#### Update Lead/Deal Mapping
```
PUT /api/contacts/{id}/mapping
Content-Type: application/json

{
  "contactId": 1,
  "leadId": 5,
  "dealId": 10
}
```

#### Get Contacts by Lead
```
GET /api/contacts/by-lead/{leadId}
```

#### Get Contacts by Deal
```
GET /api/contacts/by-deal/{dealId}
```

### Interaction History

#### Create Interaction
```
POST /api/contacts/{contactId}/interactions
Content-Type: application/json

{
  "contactId": 1,
  "interactionType": "PHONE_CALL",
  "subject": "Follow-up call",
  "description": "Discussed product features",
  "interactionDate": "2025-01-15T10:30:00Z",
  "durationMinutes": 30,
  "isImportant": true,
  "relatedEntityType": "DEAL",
  "relatedEntityId": 10
}
```

#### Get Interactions for Contact
```
GET /api/contacts/{contactId}/interactions
GET /api/contacts/{contactId}/interactions?type=PHONE_CALL
GET /api/contacts/{contactId}/interactions?startDate=2025-01-01T00:00:00Z&endDate=2025-01-31T23:59:59Z
GET /api/contacts/{contactId}/interactions?limit=10
```

#### Get Recent Interactions
```
GET /api/contacts/{contactId}/interactions/recent?limit=5
```

#### Get Interaction by ID
```
GET /api/contacts/{contactId}/interactions/{id}
```

#### Delete Interaction
```
DELETE /api/contacts/{contactId}/interactions/{id}
```

#### Get Interactions by Related Entity
```
GET /api/interactions/by-entity/DEAL/10
```

### Statistics

#### Get Contact Count
```
GET /api/contacts/stats/count?status=ACTIVE
```

#### Get Contacts with Lead Count
```
GET /api/contacts/stats/with-lead
```

#### Get Contacts with Deal Count
```
GET /api/contacts/stats/with-deal
```

#### Get Interaction Count for Contact
```
GET /api/contacts/{contactId}/interactions/stats/count
```

#### Get Last Interaction Date
```
GET /api/contacts/{contactId}/interactions/stats/last-interaction
```

## Configuration

### Database
The service uses MySQL database. Configure in `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/contact_service
    username: root
    password: your_password
```

### Port
Default port: `8085`

### JWT Security
Configure JWT secret in `application.yml`:

```yaml
security:
  jwt:
    secret: "your-secret-key-at-least-32-characters"
    access-token-validity-ms: 3600000
```

## Database Schema

### Contacts Table
- Comprehensive contact information
- Links to leads and deals
- Organization and team support
- Status tracking

### Contact Interactions Table
- Full interaction history
- Multiple interaction types
- Related entity tracking
- Metadata support

## Usage Examples

### Creating a Contact with Lead Mapping
```bash
curl -X POST http://localhost:8085/api/contacts \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Jane Smith",
    "email": "jane@example.com",
    "phone": "+1234567890",
    "company": "Tech Corp",
    "leadId": 5,
    "status": "ACTIVE"
  }'
```

### Adding an Interaction
```bash
curl -X POST http://localhost:8085/api/contacts/1/interactions \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "contactId": 1,
    "interactionType": "MEETING",
    "subject": "Product Demo",
    "description": "Demonstrated new features",
    "interactionDate": "2025-01-15T14:00:00Z",
    "durationMinutes": 60,
    "isImportant": true
  }'
```

### Getting Contact Directory with Statistics
```bash
curl -X GET "http://localhost:8085/api/contacts/directory?status=ACTIVE&page=0&size=20" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Integration

This service integrates with:
- **Lead Service**: For lead-to-contact mapping
- **Deal Service**: For deal-to-contact mapping
- **Auth Service**: For JWT authentication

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

