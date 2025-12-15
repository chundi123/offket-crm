# CRM Complete Implementation Specification

## 1. ADMIN DASHBOARD (Super-Admin / Org-Admin)

### Summary
Centralized command center for system administrators to monitor KPIs, system health, pending approvals, and manage users/roles.

### UI Layout Elements
- **KPI Cards (6 cards in 3x2 grid):**
  - Total Users (with active users today count)
  - Total Leads (with converted count)
  - Open Tickets (with in-progress count)
  - Monthly Recurring Revenue (MRR) with total revenue
  - Daily WhatsApp Messages
  - Total Deals (with won/lost breakdown)

- **System Health Widget:**
  - Database status (operational/degraded/down)
  - Kafka status
  - Redis status
  - Eureka status
  - Last checked timestamp

- **Pending Approvals Widget:**
  - WhatsApp template approvals count
  - User approvals count
  - Clickable cards linking to approval pages

- **Recent Activity Feed:**
  - Audit log entries (last 10)
  - User actions, system changes
  - Timestamps and user info

- **WhatsApp Queue Status:**
  - Messages in queue
  - Failed messages count
  - Processing rate

- **Billing Summary:**
  - Current month usage
  - Cost breakdown
  - Subscription status

### User Actions
- **Buttons:**
  - "Create User" → Opens user creation modal
  - "Manage Roles" → Navigate to roles page
  - "Approve Templates" → Navigate to template approvals
  - "View Reports" → Navigate to reports
  - "Export Data" → Download CSV/Excel
  - "System Settings" → Global configuration

- **Bulk Actions:**
  - Bulk user activation/deactivation
  - Bulk role assignment
  - Bulk data export

- **Filters:**
  - Date range picker for metrics
  - User role filter
  - Status filter (active/inactive)

### API Endpoints

#### GET /api/dashboard/admin
**Auth:** ADMIN role required
**Response:**
```json
{
  "totalUsers": 156,
  "activeUsers": 142,
  "activeUsersToday": 89,
  "totalLeads": 1248,
  "convertedLeads": 342,
  "totalDeals": 456,
  "wonDeals": 234,
  "lostDeals": 45,
  "totalRevenue": 1250000.00,
  "monthlyRecurringRevenue": 125000.00,
  "totalTickets": 89,
  "openTickets": 23,
  "inProgressTickets": 12,
  "resolvedTickets": 45,
  "closedTickets": 9,
  "dailyWhatsAppMessages": 1245,
  "systemHealth": {
    "database": "operational",
    "kafka": "operational",
    "redis": "operational",
    "eureka": "operational"
  },
  "pendingTemplateApprovals": 5,
  "pendingUserApprovals": 2
}
```

#### POST /api/users
**Auth:** ADMIN role required
**Request:**
```json
{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "SecurePass123!",
  "roles": ["SALES"],
  "active": true
}
```
**Response:**
```json
{
  "id": 123,
  "username": "johndoe",
  "email": "john@example.com",
  "roles": ["SALES"],
  "active": true,
  "createdAt": "2025-01-15T10:30:00Z"
}
```

#### GET /api/system/health
**Auth:** ADMIN role required
**Response:**
```json
{
  "database": "operational",
  "kafka": "operational",
  "redis": "operational",
  "eureka": "operational",
  "lastChecked": "2025-01-15T10:30:00Z"
}
```

### Permission Matrix
| Action | Admin | Manager | Sales | Support | Read-only |
|--------|-------|---------|-------|---------|-----------|
| View Dashboard | ✅ | ✅ | ❌ | ❌ | ✅ |
| Create User | ✅ | ❌ | ❌ | ❌ | ❌ |
| Update User | ✅ | ✅* | ❌ | ❌ | ❌ |
| Delete User | ✅ | ❌ | ❌ | ❌ | ❌ |
| Approve Templates | ✅ | ❌ | ❌ | ❌ | ❌ |
| View System Health | ✅ | ❌ | ❌ | ❌ | ❌ |
| Export Data | ✅ | ✅ | ❌ | ❌ | ❌ |

*Manager can only update users in their team

### Notifications
- **System Alerts:** Database connection issues, Kafka failures
- **Template Approvals:** New template submitted for approval
- **Rate Limit Warnings:** WhatsApp API rate limit approaching
- **Failed Message Batches:** Batch of messages failed to send

### WhatsApp Interactions
- View template status (pending/approved/rejected)
- Approve/reject template with comments
- View failed messages with error details
- Re-queue failed messages
- View message delivery statistics

### Example Flow: Approve Template → Send Test → Monitor Delivery
1. Admin receives notification: "New WhatsApp template pending approval"
2. Admin navigates to template approvals page
3. Admin reviews template content and approves
4. Admin sends test message to own number
5. Admin monitors delivery status in real-time
6. Template becomes available for use

### cURL Example: Create User
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "email": "john@example.com",
    "password": "SecurePass123!",
    "roles": ["SALES"],
    "active": true
  }'
```

---

## 2. SALES DASHBOARD (Sales User, Manager)

### Summary
Pipeline management dashboard for sales teams to track leads, deals, revenue forecasts, and conversion metrics.

### UI Layout Elements
- **Sales Funnel Widget:**
  - Visual funnel showing leads by stage
  - Count and percentage at each stage
  - Color-coded by conversion probability

- **My Leads Widget:**
  - List of assigned leads
  - Status badges
  - Quick actions (call, email, WhatsApp)

- **Hot Leads Widget:**
  - Leads with AI score > 75
  - Sorted by score descending
  - Priority indicators

- **Deal Revenue Forecast:**
  - Chart showing forecasted revenue by month
  - Won deals vs pipeline
  - Target vs actual

- **Recent Activities:**
  - Lead status changes
  - Deal updates
  - Task completions
  - WhatsApp message sent/received

- **Tasks Due:**
  - Upcoming tasks
  - Overdue tasks highlighted
  - Quick complete action

### User Actions
- **Buttons:**
  - "Create Lead" → Lead creation form
  - "Qualify Lead" → Update lead status
  - "Convert to Deal" → Conversion wizard
  - "Assign Lead" → User assignment modal
  - "Send WhatsApp" → Template selection
  - "Export Leads" → CSV download
  - "Schedule Task" → Task creation

- **Bulk Actions:**
  - Bulk assign leads
  - Bulk status update
  - Bulk export

- **Filters:**
  - Lead source
  - Status
  - Assigned to
  - Date range
  - AI score range

### API Endpoints

#### GET /api/dashboard/sales
**Auth:** SALES or ADMIN role required
**Response:**
```json
{
  "totalLeads": 156,
  "convertedLeads": 42,
  "totalDeals": 89,
  "wonDeals": 34,
  "lostDeals": 12,
  "totalRevenue": 450000.00,
  "funnelData": [
    {"stage": "New", "count": 45},
    {"stage": "Contacted", "count": 32},
    {"stage": "Qualified", "count": 28},
    {"stage": "Proposal", "count": 15},
    {"stage": "Negotiation", "count": 8},
    {"stage": "Closed Won", "count": 34}
  ],
  "hotLeads": [
    {
      "id": 123,
      "name": "Acme Corp",
      "aiScore": 87,
      "status": "Qualified",
      "estimatedValue": 50000
    }
  ],
  "revenueForecast": [
    {"month": "Jan", "forecasted": 120000, "actual": 115000},
    {"month": "Feb", "forecasted": 135000, "actual": 142000}
  ]
}
```

#### POST /api/leads
**Auth:** SALES or ADMIN role required
**Request:**
```json
{
  "name": "Acme Corporation",
  "company": "Acme Corp",
  "email": "contact@acme.com",
  "phone": "+1234567890",
  "title": "CEO",
  "source": "Website",
  "status": "New",
  "amountEstimate": 50000
}
```

#### POST /api/leads/{id}/convert
**Auth:** SALES or ADMIN role required
**Request:**
```json
{
  "dealTitle": "Acme Corp - Enterprise Package",
  "amount": 50000,
  "stage": "PROSPECTING",
  "expectedCloseDate": "2025-02-15"
}
```

### Permission Matrix
| Action | Admin | Manager | Sales | Support | Read-only |
|--------|-------|---------|-------|---------|-----------|
| View Dashboard | ✅ | ✅ | ✅ | ❌ | ✅ |
| Create Lead | ✅ | ✅ | ✅ | ❌ | ❌ |
| Update Own Leads | ✅ | ✅ | ✅ | ❌ | ❌ |
| Update Team Leads | ✅ | ✅ | ❌ | ❌ | ❌ |
| Convert to Deal | ✅ | ✅ | ✅ | ❌ | ❌ |
| Assign Lead | ✅ | ✅ | ❌ | ❌ | ❌ |
| Send WhatsApp | ✅ | ✅ | ✅ | ❌ | ❌ |

### WhatsApp Usage
- **Welcome Template:** Sent automatically on lead creation
- **Follow-up Templates:** Manual send from lead detail page
- **Conversion Notification:** WhatsApp sent when lead converts to deal
- **Template Selection:** Dropdown with approved templates

### Example Flow: Create Lead → AI Score → Assign → WhatsApp → Convert
1. Sales rep creates new lead with company details
2. System calculates AI lead score (87/100)
3. Manager assigns lead to best-fit rep
4. Rep sends welcome WhatsApp template
5. Lead responds, gets qualified
6. Rep sends proposal via WhatsApp
7. Lead accepts, rep converts to deal
8. System creates deal and sends confirmation WhatsApp

### cURL Example: Convert Lead to Deal
```bash
curl -X POST http://localhost:8080/api/leads/123/convert \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -H "X-Performed-By: sales-rep-1" \
  -d '{
    "dealTitle": "Acme Corp - Enterprise Package",
    "amount": 50000,
    "stage": "PROSPECTING",
    "expectedCloseDate": "2025-02-15"
  }'
```

---

## 3. SUPPORT DASHBOARD (Support Agent, Support Manager)

### Summary
Ticket management dashboard with SLA tracking, escalation management, and integrated WhatsApp chat support.

### UI Layout Elements
- **Open Tickets Count:**
  - Total open tickets
  - By priority (Critical, High, Medium, Low)
  - Color-coded badges

- **SLA Breach Warnings:**
  - Tickets approaching SLA threshold
  - Overdue tickets highlighted
  - Auto-escalation indicators

- **Assigned Tickets:**
  - My tickets list
  - Team tickets (for managers)
  - Status filters

- **Ticket Queue:**
  - Unassigned tickets
  - Sorted by priority and age
  - Quick assign action

- **Response Time Averages:**
  - Chart showing response times
  - By priority level
  - Trend over time

- **Chat Inbox (WhatsApp):**
  - Incoming WhatsApp messages
  - Conversation threads
  - Quick reply actions

### User Actions
- **Buttons:**
  - "Create Ticket" → Ticket creation form
  - "Take Ticket" → Assign to self
  - "Close Ticket" → Close with resolution
  - "Escalate" → Escalate to manager
  - "Reply via WhatsApp" → WhatsApp reply modal
  - "Reply via Email" → Email composer
  - "Add Internal Note" → Private note
  - "Attach File" → File upload
  - "Reopen Ticket" → Reopen closed ticket
  - "Set Priority" → Priority selector

- **Bulk Actions:**
  - Bulk assign tickets
  - Bulk status update
  - Bulk archive

- **Filters:**
  - Status
  - Priority
  - Assigned to
  - Date range
  - Channel (WhatsApp, Email, In-app)

### API Endpoints

#### GET /api/dashboard/support
**Auth:** SUPPORT or ADMIN role required
**Response:**
```json
{
  "assignedTickets": 24,
  "openTickets": 12,
  "inProgressTickets": 8,
  "resolvedTickets": 45,
  "closedTickets": 89,
  "totalTickets": 156,
  "slaMetrics": {
    "averageResponseTime": 2.5,
    "slaCompliance": 98.5,
    "breachedTickets": 2
  },
  "ticketQueue": [
    {
      "id": 456,
      "subject": "Login issue",
      "priority": "HIGH",
      "age": "2 hours",
      "channel": "whatsapp"
    }
  ]
}
```

#### POST /api/tickets
**Auth:** SUPPORT or ADMIN role required
**Request:**
```json
{
  "subject": "Payment issue",
  "description": "Customer unable to process payment",
  "priority": "HIGH",
  "channel": "whatsapp",
  "customerPhone": "+1234567890"
}
```

#### POST /api/tickets/{id}/reply
**Auth:** SUPPORT or ADMIN role required
**Request:**
```json
{
  "message": "We've resolved the payment issue. Please try again.",
  "channel": "whatsapp",
  "internal": false
}
```

### Permission Matrix
| Action | Admin | Manager | Sales | Support | Read-only |
|--------|-------|---------|-------|---------|-----------|
| View Dashboard | ✅ | ✅ | ❌ | ✅ | ✅ |
| Create Ticket | ✅ | ✅ | ❌ | ✅ | ❌ |
| Update Own Tickets | ✅ | ✅ | ❌ | ✅ | ❌ |
| Update Team Tickets | ✅ | ✅ | ❌ | ❌ | ❌ |
| Escalate Ticket | ✅ | ✅ | ❌ | ✅ | ❌ |
| Reply via WhatsApp | ✅ | ✅ | ❌ | ✅ | ❌ |
| View SLA Metrics | ✅ | ✅ | ❌ | ✅ | ✅ |

### WhatsApp Usage
- **Incoming Messages:** Create ticket or append to existing
- **Agent Replies:** Sent via WhatsApp API
- **Status Updates:** Template messages for ticket status changes
- **Satisfaction Survey:** Automated WhatsApp survey after ticket closure

### Escalation Rules
- Auto-escalate after SLA threshold (e.g., 4 hours for High priority)
- Kafka event triggers escalation
- Manager receives notification
- Customer receives WhatsApp alert
- Manager receives WhatsApp notification

### Example Flow: WhatsApp Message → Ticket → Reply → Close → Survey
1. Customer sends WhatsApp: "I can't log in"
2. Webhook receives message, creates ticket automatically
3. Support agent assigned, receives notification
4. Agent replies via CRM: "We're looking into this"
5. Message sent via WhatsApp API to customer
6. Agent resolves issue, closes ticket
7. System sends automated satisfaction survey via WhatsApp

### cURL Example: Post WhatsApp Reply to Ticket
```bash
curl -X POST http://localhost:8080/api/tickets/456/reply \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "message": "We've resolved the payment issue. Please try again.",
    "channel": "whatsapp",
    "internal": false
  }'
```

---

## 4. NOTIFICATIONS (System-wide)

### Summary
Unified notification system supporting in-app, email, SMS, and WhatsApp channels with centralized management.

### UI Layout Elements
- **Notification Bell (Topbar):**
  - Unread count badge
  - Dropdown with recent notifications
  - Mark as read action

- **Notification Center Page:**
  - Full notification list
  - Filter by type (all, system, user, approval)
  - Filter by channel
  - Bulk mark as read
  - Notification detail view

- **Notification Types:**
  - System alerts (red)
  - User actions (blue)
  - Approvals (yellow)
  - Success (green)
  - Info (gray)

### User Actions
- **Buttons:**
  - "Mark as Read" → Single notification
  - "Mark All as Read" → Bulk action
  - "Filter by Type" → Type selector
  - "Filter by Channel" → Channel selector
  - "View Details" → Navigate to resource
  - "Dismiss" → Remove notification

### API Endpoints

#### GET /api/notifications
**Auth:** Any authenticated user
**Query Params:** ?type=system&channel=whatsapp&unread=true&page=0&size=20
**Response:**
```json
{
  "content": [
    {
      "id": 123,
      "type": "SYSTEM_ALERT",
      "title": "Database connection issue",
      "message": "Database response time increased",
      "channel": "in-app",
      "read": false,
      "createdAt": "2025-01-15T10:30:00Z",
      "actionUrl": "/admin/system/health"
    }
  ],
  "totalElements": 45,
  "totalPages": 3,
  "unreadCount": 12
}
```

#### PUT /api/notifications/{id}/read
**Auth:** Any authenticated user
**Response:**
```json
{
  "id": 123,
  "read": true,
  "readAt": "2025-01-15T10:35:00Z"
}
```

#### PUT /api/notifications/read-all
**Auth:** Any authenticated user
**Response:**
```json
{
  "markedAsRead": 12,
  "timestamp": "2025-01-15T10:35:00Z"
}
```

### Admin Controls
- **Notification Rules:**
  - Enable/disable channels per event type
  - Set recipients for each event
  - Configure delivery preferences

### Example: Failed WhatsApp Batch Notification
1. WhatsApp batch fails (1000 messages)
2. System generates high-severity notification
3. Admin receives:
   - In-app notification (red badge)
   - Email alert
   - WhatsApp message (if enabled)
4. Notification includes "Requeue" button
5. Admin clicks requeue, system retries batch

### cURL Example: Mark Notifications as Read
```bash
curl -X PUT http://localhost:8080/api/notifications/read-all \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## 5. WHATSAPP MODULE (Admin + Sales + Support)

### Summary
Complete WhatsApp integration for messaging, template management, broadcasting, and conversation tracking.

### UI Layout Elements
- **Inbox (Team-shared):**
  - Conversation list
  - Unread indicators
  - Last message preview
  - Search conversations

- **Template Manager:**
  - Template list with status
  - Create/edit template form
  - Approval workflow
  - Test send functionality

- **Broadcast Module:**
  - Create broadcast campaign
  - Recipient selection
  - Template selection
  - Schedule send
  - Rate limit controls
  - Batch processing status

- **Delivery & Read Receipts:**
  - Message status indicators
  - Delivery timeline
  - Read status
  - Failed message details

- **Media Handling:**
  - Image preview
  - Document download
  - Video playback
  - Audio player

- **Conversation Mapping:**
  - Link to lead
  - Link to ticket
  - Link to contact
  - Entity relationship display

### User Actions
- **Buttons:**
  - "Send Message" → Message composer
  - "Send Template" → Template selector
  - "Create Broadcast" → Broadcast wizard
  - "Approve Template" → Approval action
  - "Reject Template" → Rejection with reason
  - "Map to Lead" → Lead selector
  - "Map to Ticket" → Ticket selector
  - "Re-queue Failed" → Retry failed messages
  - "Export Conversations" → CSV download

### API Endpoints

#### POST /api/whatsapp/send/template
**Auth:** Any authenticated user (role-based template access)
**Request:**
```json
{
  "to": "+1234567890",
  "templateId": "welcome_template_001",
  "parameters": {
    "name": "John Doe",
    "company": "Acme Corp"
  }
}
```

#### GET /api/whatsapp/conversations
**Auth:** Any authenticated user
**Query Params:** ?phone=+1234567890&page=0&size=50
**Response:**
```json
{
  "content": [
    {
      "id": 789,
      "fromPhone": "+1234567890",
      "toPhone": "+0987654321",
      "message": "Hello, I need help",
      "messageType": "text",
      "status": "delivered",
      "fromMe": false,
      "timestamp": "2025-01-15T10:30:00Z"
    }
  ],
  "totalElements": 150
}
```

#### POST /api/whatsapp/conversations/{id}/map
**Auth:** Any authenticated user
**Request:**
```json
{
  "entityType": "LEAD",
  "entityId": 123
}
```

### WhatsApp Event Flow (Kafka)
1. WhatsApp webhook receives message status update
2. Event published to Kafka topic: `whatsapp.message.status`
3. Notification Service consumes event
4. Creates notification for user
5. Audit Log Service consumes event
6. Logs message status change
7. Updates conversation in database

### cURL Example: Send Template Message
```bash
curl -X POST http://localhost:8080/api/whatsapp/send/template \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "to": "+1234567890",
    "templateId": "welcome_template_001",
    "parameters": {
      "name": "John Doe",
      "company": "Acme Corp"
    }
  }'
```

---

## 6. ADMIN CRUD OPERATIONS (Global)

### Entities and Operations

#### Users
- **Create:** POST /api/users
- **Read:** GET /api/users, GET /api/users/{id}
- **Update:** PUT /api/users/{id}
- **Delete:** DELETE /api/users/{id} (marks inactive, reassigns leads)
- **Validation:** Unique email/username, password strength
- **Side-effects:** Audit log, reassign leads on delete

#### Roles
- **Create:** POST /api/roles
- **Read:** GET /api/roles, GET /api/roles/{id}
- **Update:** PUT /api/roles/{id}
- **Delete:** DELETE /api/roles/{id} (only if no users assigned)
- **Validation:** Unique role name
- **Side-effects:** Permission recalculation

#### Leads
- **Create:** POST /api/leads
- **Read:** GET /api/leads, GET /api/leads/{id}
- **Update:** PUT /api/leads/{id}
- **Delete:** DELETE /api/leads/{id}
- **Validation:** Valid email, phone format
- **Side-effects:** AI score calculation, welcome WhatsApp

#### Contacts
- **Create:** POST /api/contacts
- **Read:** GET /api/contacts, GET /api/contacts/{id}
- **Update:** PUT /api/contacts/{id}
- **Delete:** DELETE /api/contacts/{id}
- **Validation:** Unique email per organization
- **Side-effects:** Merge duplicate detection

#### Deals
- **Create:** POST /api/deals
- **Read:** GET /api/deals, GET /api/deals/{id}
- **Update:** PUT /api/deals/{id}
- **Delete:** DELETE /api/deals/{id}
- **Validation:** Amount > 0, valid stage
- **Side-effects:** Revenue recalculation, pipeline update

#### Tickets
- **Create:** POST /api/tickets
- **Read:** GET /api/tickets, GET /api/tickets/{id}
- **Update:** PUT /api/tickets/{id}
- **Delete:** DELETE /api/tickets/{id} (soft delete/archive)
- **Validation:** Required subject, valid priority
- **Side-effects:** SLA calculation, notification triggers

#### Tasks
- **Create:** POST /api/tasks
- **Read:** GET /api/tasks, GET /api/tasks/{id}
- **Update:** PUT /api/tasks/{id}
- **Delete:** DELETE /api/tasks/{id}
- **Validation:** Required due date, assigned user exists
- **Side-effects:** Calendar sync, reminder notifications

#### Templates (WhatsApp)
- **Create:** POST /api/whatsapp/templates
- **Read:** GET /api/whatsapp/templates, GET /api/whatsapp/templates/{id}
- **Update:** PUT /api/whatsapp/templates/{id}
- **Delete:** DELETE /api/whatsapp/templates/{id} (doesn't delete sent history)
- **Validation:** Template format compliance, parameter validation
- **Side-effects:** Approval workflow, WhatsApp API sync

#### Reports
- **Create:** POST /api/reports (generate)
- **Read:** GET /api/reports, GET /api/reports/{id}
- **Update:** N/A (reports are immutable)
- **Delete:** DELETE /api/reports/{id}
- **Validation:** Valid report type, date range
- **Side-effects:** Background generation, email delivery

#### WhatsApp Accounts
- **Create:** POST /api/whatsapp/accounts
- **Read:** GET /api/whatsapp/accounts, GET /api/whatsapp/accounts/{id}
- **Update:** PUT /api/whatsapp/accounts/{id}
- **Delete:** DELETE /api/whatsapp/accounts/{id}
- **Validation:** Valid phone number, API credentials
- **Side-effects:** Webhook registration, account verification

### Bulk Actions

#### Bulk Import Leads (CSV)
- **Endpoint:** POST /api/leads/bulk-import
- **Request:** Multipart file upload
- **Validation:** CSV format, required columns, duplicate detection
- **Response:** Import summary with errors
- **Error Reporting:** Row-level error details

#### Bulk Assign Leads
- **Endpoint:** PUT /api/leads/bulk-assign
- **Request:**
```json
{
  "leadIds": [1, 2, 3, 4, 5],
  "userId": 123
}
```
- **Validation:** User exists, leads exist, user has permission
- **Response:** Assignment summary

#### Bulk Archive Tickets
- **Endpoint:** PUT /api/tickets/bulk-archive
- **Request:**
```json
{
  "ticketIds": [1, 2, 3],
  "reason": "Resolved and archived"
}
```
- **Validation:** Tickets exist, all closed
- **Response:** Archive summary

---

## 7. PERMISSION MATRIX

| Entity | Action | Admin | Manager | Sales | Support | Read-only |
|--------|--------|-------|---------|-------|---------|-----------|
| **Users** | Create | ✅ | ❌ | ❌ | ❌ | ❌ |
| | Read | ✅ | ✅* | ❌ | ❌ | ✅ |
| | Update | ✅ | ✅* | ❌ | ❌ | ❌ |
| | Delete | ✅ | ❌ | ❌ | ❌ | ❌ |
| **Leads** | Create | ✅ | ✅ | ✅ | ❌ | ❌ |
| | Read | ✅ | ✅ | ✅** | ❌ | ✅ |
| | Update | ✅ | ✅ | ✅** | ❌ | ❌ |
| | Delete | ✅ | ✅ | ✅** | ❌ | ❌ |
| | Convert | ✅ | ✅ | ✅ | ❌ | ❌ |
| **Deals** | Create | ✅ | ✅ | ✅ | ❌ | ❌ |
| | Read | ✅ | ✅ | ✅** | ❌ | ✅ |
| | Update | ✅ | ✅ | ✅** | ❌ | ❌ |
| | Delete | ✅ | ✅ | ✅** | ❌ | ❌ |
| **Tickets** | Create | ✅ | ✅ | ❌ | ✅ | ❌ |
| | Read | ✅ | ✅ | ❌ | ✅** | ✅ |
| | Update | ✅ | ✅ | ❌ | ✅** | ❌ |
| | Delete | ✅ | ✅ | ❌ | ✅** | ❌ |
| | Reply | ✅ | ✅ | ❌ | ✅ | ❌ |
| **Templates** | Create | ✅ | ❌ | ❌ | ❌ | ❌ |
| | Approve | ✅ | ❌ | ❌ | ❌ | ❌ |
| | Use | ✅ | ✅ | ✅ | ✅ | ❌ |
| **Reports** | Generate | ✅ | ✅ | ❌ | ❌ | ❌ |
| | View | ✅ | ✅ | ✅ | ✅ | ✅ |
| **Audit Logs** | View | ✅ | ❌ | ❌ | ❌ | ❌ |
| **System Settings** | Modify | ✅ | ❌ | ❌ | ❌ | ❌ |

*Manager can only manage users in their team
**Sales/Support can only manage their own assigned items

---

## 8. TEST & VERIFICATION CHECKS

### Smoke Tests

1. **Admin Dashboard Load**
   - GET /api/dashboard/admin
   - Verify all KPIs returned
   - Verify system health status
   - UI: Check all widgets render

2. **Create User Flow**
   - POST /api/users with valid data
   - Verify user created
   - Verify audit log entry
   - UI: Check user appears in list

3. **Lead Conversion Flow**
   - POST /api/leads (create lead)
   - POST /api/leads/{id}/convert
   - Verify deal created
   - Verify lead status updated
   - UI: Check deal appears in deals page

4. **Ticket Creation & Reply**
   - POST /api/tickets
   - POST /api/tickets/{id}/reply (channel: whatsapp)
   - Verify ticket created
   - Verify reply sent via WhatsApp
   - UI: Check ticket status updates

5. **WhatsApp Template Send**
   - POST /api/whatsapp/send/template
   - Verify message queued
   - Verify delivery status tracked
   - UI: Check conversation updated

6. **Notification System**
   - Trigger system event
   - GET /api/notifications
   - Verify notification created
   - PUT /api/notifications/{id}/read
   - Verify read status updated
   - UI: Check notification badge updates

7. **Permission Enforcement**
   - Login as Sales user
   - Attempt to access /api/users (should fail)
   - Attempt to access /api/dashboard/admin (should fail)
   - UI: Check unauthorized pages redirect

8. **Bulk Operations**
   - POST /api/leads/bulk-import (CSV)
   - Verify leads imported
   - Verify errors reported
   - PUT /api/leads/bulk-assign
   - Verify assignments successful
   - UI: Check bulk action results

9. **System Health Monitoring**
   - GET /api/system/health
   - Verify all services reported
   - Simulate service failure
   - Verify health status updates
   - UI: Check system health widget updates

10. **Audit Logging**
    - Perform CRUD operation
    - GET /api/audit-logs
    - Verify audit entry created
    - Verify all fields logged
    - UI: Check audit log displays entry

### Example Test cURL Commands

```bash
# Test 1: Admin Dashboard
curl -X GET http://localhost:8080/api/dashboard/admin \
  -H "Authorization: Bearer ADMIN_TOKEN"

# Test 2: Create User
curl -X POST http://localhost:8080/api/users \
  -H "Authorization: Bearer ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","password":"Test123!","roles":["SALES"]}'

# Test 3: Convert Lead
curl -X POST http://localhost:8080/api/leads/1/convert \
  -H "Authorization: Bearer SALES_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"dealTitle":"Test Deal","amount":10000,"stage":"PROSPECTING"}'
```

---

## Wireframe: Admin Dashboard

```
┌─────────────────────────────────────────────────────────────────┐
│ Header: Admin Dashboard                    [Manage Users] [Reports]│
├─────────────────────────────────────────────────────────────────┤
│                                                                   │
│ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐│
│ │Total     │ │Total     │ │Open      │ │MRR       │ │WhatsApp  ││
│ │Users     │ │Leads     │ │Tickets   │ │$125K     │ │Messages  ││
│ │156 ↑12%  │ │1248 ↑8%  │ │23 ↓5%    │ │↑15%      │ │1245 ↑23% ││
│ │142 active│ │342 conv  │ │12 in prog│ │Total: $1M│ │Today     ││
│ └──────────┘ └──────────┘ └──────────┘ └──────────┘ └──────────┘│
│                                                                   │
│ ┌──────────────────────────┐ ┌──────────────────────────┐      │
│ │ System Health            │ │ Pending Approvals        │      │
│ │ ✓ Database: operational  │ │ 📱 Templates: 5          │      │
│ │ ✓ Kafka: operational     │ │ 👥 Users: 2             │      │
│ │ ✓ Redis: operational     │ └──────────────────────────┘      │
│ │ ✓ Eureka: operational     │                                   │
│ └──────────────────────────┘                                   │
│                                                                   │
│ ┌──────────────────────────┐ ┌──────────────────────────┐      │
│ │ Revenue Trend            │ │ User Growth               │      │
│ │ [Area Chart]             │ │ [Line Chart]              │      │
│ └──────────────────────────┘ └──────────────────────────┘      │
│                                                                   │
│ Quick Actions: [Users] [Roles] [Audit] [Reports]                 │
└─────────────────────────────────────────────────────────────────┘
```

---

This specification provides complete implementation details for all 8 areas. The implementation includes backend APIs, frontend UI components, permission matrices, and test cases.

