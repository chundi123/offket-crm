# CRM API Postman Collection Documentation

## Overview

This Postman collection contains all API endpoints for the CRM system, organized by functional areas:
- **Auth** - Authentication and authorization
- **Users** - User management
- **Leads** - Lead management and conversion
- **Deals** - Deal management and pipeline
- **Tickets** - Support ticket management
- **Tasks** - Task management
- **Reports** - Reporting and analytics
- **Payments** - Revenue tracking and payments

## Setup Instructions

### 1. Import Collection and Environment

1. Open Postman
2. Click **Import** button
3. Import the following files:
   - `CRM_API_Collection.postman_collection.json`
   - `CRM_API_Environment.postman_environment.json`
4. Select the **CRM API Environment** from the environment dropdown

### 2. Configure Base URL

The default base URL is set to `http://localhost:8081`. To change it:

1. Click on the environment dropdown
2. Select **CRM API Environment**
3. Click the eye icon to view/edit variables
4. Update `baseUrl` if your server is running on a different host/port

### 3. Authentication Flow

#### Step 1: Login
1. Navigate to **Auth > Login**
2. Update the request body with valid credentials:
   ```json
   {
     "email": "admin@example.com",
     "password": "admin123"
   }
   ```
3. Send the request
4. The access token and refresh token will be automatically saved to environment variables

#### Step 2: Use Authenticated Endpoints
- All authenticated endpoints automatically use the `{{accessToken}}` variable
- The token is included in the `Authorization` header as `Bearer {{accessToken}}`

#### Step 3: Refresh Token (if needed)
- Navigate to **Auth > Refresh Token**
- The refresh token is automatically used from environment variables
- A new access token will be saved automatically

## API Endpoints

### Auth Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/auth/register` | Register a new user | No |
| POST | `/api/auth/login` | Login and get JWT token | No |
| POST | `/api/auth/refresh` | Refresh access token | No |
| POST | `/api/auth/logout` | Logout and invalidate token | Yes |

### User Management Endpoints

| Method | Endpoint | Description | Auth Required | Role Required |
|--------|----------|-------------|---------------|---------------|
| POST | `/api/users` | Create a new user | Yes | ADMIN |
| GET | `/api/users` | Get all users (paginated) | Yes | ADMIN |
| GET | `/api/users/{id}` | Get user by ID | Yes | ADMIN |
| GET | `/api/users/email/{email}` | Get user by email | Yes | ADMIN |
| GET | `/api/users/search` | Search users | Yes | ADMIN |
| PUT | `/api/users/{id}` | Update user | Yes | ADMIN |
| PUT | `/api/users/{id}/password` | Update user password | Yes | ADMIN or Self |
| PUT | `/api/users/{id}/activate` | Activate user | Yes | ADMIN |
| PUT | `/api/users/{id}/deactivate` | Deactivate user | Yes | ADMIN |
| DELETE | `/api/users/{id}` | Delete user | Yes | ADMIN |

### Lead Management Endpoints

| Method | Endpoint | Description | Auth Required | Role Required |
|--------|----------|-------------|---------------|---------------|
| POST | `/api/leads` | Create a new lead | Yes | ADMIN, SALES |
| GET | `/api/leads` | Get all leads (paginated) | Yes | ADMIN, SALES |
| GET | `/api/leads/{id}` | Get lead by ID | Yes | ADMIN, SALES |
| PUT | `/api/leads/{id}` | Update lead | Yes | ADMIN, SALES |
| PUT | `/api/leads/{id}/assign/{userId}` | Assign lead to user | Yes | ADMIN |
| PUT | `/api/leads/{id}/status/{status}` | Update lead status | Yes | ADMIN, SALES |
| POST | `/api/leads/{id}/convert` | Convert lead to deal | Yes | ADMIN, SALES |
| GET | `/api/leads/{id}/score` | Get AI lead score | Yes | ADMIN, SALES |
| POST | `/api/leads/recalculate-scores` | Recalculate all lead scores | Yes | ADMIN |
| DELETE | `/api/leads/{id}` | Delete lead | Yes | ADMIN, SALES |

**Lead Status Values:**
- `NEW`
- `CONTACTED`
- `QUALIFIED`
- `UNQUALIFIED`
- `CONVERTED`

### Deal Management Endpoints

| Method | Endpoint | Description | Auth Required | Role Required |
|--------|----------|-------------|---------------|---------------|
| POST | `/api/deals` | Create a new deal | Yes | ADMIN, SALES |
| GET | `/api/deals` | Get all deals (paginated) | Yes | ADMIN, SALES |
| GET | `/api/deals/{id}` | Get deal by ID | Yes | ADMIN, SALES |
| PUT | `/api/deals/{id}` | Update deal | Yes | ADMIN, SALES |
| PUT | `/api/deals/{id}/assign/{userId}` | Assign deal to user | Yes | ADMIN |
| PUT | `/api/deals/{id}/stage/{stage}` | Update deal stage | Yes | ADMIN, SALES |
| PUT | `/api/deals/{id}/pipeline-stage` | Update deal pipeline stage | Yes | ADMIN, SALES |
| GET | `/api/deals/{id}/probability` | Get AI deal probability | Yes | ADMIN, SALES |
| POST | `/api/deals/recalculate-all-probabilities` | Recalculate all deal probabilities | Yes | ADMIN |
| DELETE | `/api/deals/{id}` | Delete deal | Yes | ADMIN |

**Deal Stage Values:**
- `PROSPECTING`
- `QUALIFICATION`
- `PROPOSAL`
- `NEGOTIATION`
- `CLOSED_WON`
- `CLOSED_LOST`

### Ticket Management Endpoints

| Method | Endpoint | Description | Auth Required | Role Required |
|--------|----------|-------------|---------------|---------------|
| POST | `/api/tickets` | Create a new ticket | Yes | ADMIN, SUPPORT |
| GET | `/api/tickets` | Get all tickets (paginated) | Yes | ADMIN, SUPPORT |
| GET | `/api/tickets/{id}` | Get ticket by ID | Yes | ADMIN, SUPPORT |
| PUT | `/api/tickets/{id}` | Update ticket | Yes | ADMIN, SUPPORT |
| PUT | `/api/tickets/{id}/assign/{userId}` | Assign ticket to user | Yes | ADMIN |
| PUT | `/api/tickets/{id}/status/{status}` | Update ticket status | Yes | ADMIN, SUPPORT |
| PUT | `/api/tickets/{id}/priority/{priority}` | Update ticket priority | Yes | ADMIN, SUPPORT |
| DELETE | `/api/tickets/{id}` | Delete ticket | Yes | ADMIN, SUPPORT |

**Ticket Status Values:**
- `OPEN`
- `IN_PROGRESS`
- `RESOLVED`
- `CLOSED`
- `PENDING`

**Ticket Priority Values:**
- `LOW`
- `MEDIUM`
- `HIGH`
- `URGENT`

### Task Management Endpoints

| Method | Endpoint | Description | Auth Required | Role Required |
|--------|----------|-------------|---------------|---------------|
| POST | `/api/tasks` | Create a new task | Yes | ADMIN, SALES, SUPPORT |
| GET | `/api/tasks` | Get all tasks (paginated) | Yes | ADMIN, SALES, SUPPORT |
| GET | `/api/tasks/{id}` | Get task by ID | Yes | ADMIN, SALES, SUPPORT |
| PUT | `/api/tasks/{id}` | Update task | Yes | ADMIN, SALES, SUPPORT |
| PUT | `/api/tasks/{id}/assign/{userId}` | Assign task to user | Yes | ADMIN |
| PUT | `/api/tasks/{id}/status/{status}` | Update task status | Yes | ADMIN, SALES, SUPPORT |
| DELETE | `/api/tasks/{id}` | Delete task | Yes | ADMIN |

**Task Status Values:**
- `TODO`
- `IN_PROGRESS`
- `DONE`
- `CANCELLED`

### Report Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/reports/sales` | Get sales report | Yes |
| GET | `/api/reports/sales/export/pdf` | Export sales report as PDF | Yes |
| GET | `/api/reports/sales/export/excel` | Export sales report as Excel | Yes |
| GET | `/api/reports/sales/range` | Get sales report by date range | Yes |
| GET | `/api/reports/leads` | Get lead report | Yes |
| GET | `/api/reports/leads/export/pdf` | Export lead report as PDF | Yes |
| GET | `/api/reports/leads/export/excel` | Export lead report as Excel | Yes |
| GET | `/api/reports/deals` | Get deal report | Yes |
| GET | `/api/reports/deals/export/pdf` | Export deal report as PDF | Yes |
| GET | `/api/reports/deals/export/excel` | Export deal report as Excel | Yes |
| GET | `/api/reports/tickets` | Get ticket report | Yes |
| GET | `/api/reports/tickets/export/pdf` | Export ticket report as PDF | Yes |
| GET | `/api/reports/tickets/export/excel` | Export ticket report as Excel | Yes |
| GET | `/api/reports/dashboard` | Get dashboard report | Yes |
| GET | `/api/reports/dashboard/export/pdf` | Export dashboard report as PDF | Yes |
| GET | `/api/reports/dashboard/export/excel` | Export dashboard report as Excel | Yes |

### Payment/Revenue Endpoints

| Method | Endpoint | Description | Auth Required | Role Required |
|--------|----------|-------------|---------------|---------------|
| GET | `/api/revenue/total` | Get total revenue | Yes | ADMIN, SALES |
| GET | `/api/revenue/period` | Get revenue by date range | Yes | ADMIN, SALES |
| GET | `/api/revenue/by-stage` | Get revenue by deal stage | Yes | ADMIN, SALES |
| GET | `/api/revenue/by-owner` | Get revenue by deal owner | Yes | ADMIN, SALES |
| GET | `/api/revenue/forecast` | Get revenue forecast | Yes | ADMIN, SALES |

## Pagination

Most list endpoints support pagination using query parameters:

- `page` - Page number (0-indexed, default: 0)
- `size` - Page size (default: 20)
- `sort` - Sort criteria (format: `field,direction`, e.g., `createdAt,desc`)

**Example:**
```
GET /api/leads?page=0&size=20&sort=createdAt,desc
```

## Request/Response Examples

### Create Lead Request
```json
{
  "title": "New Enterprise Client - Acme Corp",
  "source": "WEBSITE",
  "amountEstimate": 50000.00,
  "status": "NEW",
  "contactId": 1,
  "assignedToId": 2
}
```

### Create Deal Request
```json
{
  "title": "Enterprise Deal - Acme Corp",
  "amountEstimate": 100000.00,
  "stage": "PROSPECTING",
  "contactId": 1,
  "assignedToId": 2,
  "expectedCloseDate": "2025-12-31T00:00:00"
}
```

### Create Ticket Request
```json
{
  "subject": "Unable to login to system",
  "description": "User reports being unable to login with valid credentials",
  "priority": "HIGH",
  "status": "OPEN",
  "contactId": 1,
  "assignedToId": 2
}
```

### Create Task Request
```json
{
  "title": "Follow up with client",
  "description": "Call client to discuss proposal details",
  "status": "TODO",
  "priority": "HIGH",
  "dueDate": "2025-12-31T17:00:00",
  "assignedToId": 2,
  "relatedEntityType": "DEAL",
  "relatedEntityId": 1
}
```

## Error Responses

All endpoints return standard HTTP status codes:

- `200 OK` - Success
- `201 Created` - Resource created successfully
- `204 No Content` - Success with no response body
- `400 Bad Request` - Invalid request data
- `401 Unauthorized` - Missing or invalid authentication token
- `403 Forbidden` - Insufficient permissions
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server error

Error response format:
```json
{
  "timestamp": "2025-01-15T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/leads"
}
```

## Testing Tips

1. **Start with Authentication**: Always login first to get an access token
2. **Use Environment Variables**: Update IDs in the environment for easier testing
3. **Check Response Headers**: Some endpoints return useful headers
4. **Test Error Cases**: Try invalid data to see error responses
5. **Use Pre-request Scripts**: Some requests have scripts to auto-set variables
6. **Export Responses**: Save successful responses as examples

## Troubleshooting

### Token Expired
- Use the **Refresh Token** endpoint to get a new access token
- Or login again to get fresh tokens

### 401 Unauthorized
- Check if the access token is set in environment variables
- Verify the token hasn't expired
- Ensure the Authorization header format is correct: `Bearer {{accessToken}}`

### 403 Forbidden
- Check if your user has the required role
- Verify the endpoint requires specific permissions

### Connection Refused
- Ensure the backend server is running on the configured port (default: 8081)
- Check if the base URL is correct in environment variables

## Notes

- All timestamps are in ISO 8601 format
- All monetary values are in BigDecimal format (e.g., `100000.00`)
- Date ranges use `LocalDate` format: `YYYY-MM-DD`
- DateTime fields use ISO format: `YYYY-MM-DDTHH:mm:ss`

## Support

For issues or questions:
1. Check the API documentation in the codebase
2. Review the controller classes for endpoint details
3. Check server logs for detailed error messages

