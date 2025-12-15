# CRM Test & Verification Guide

## Overview
This document provides comprehensive test cases and verification steps for all implemented features in the CRM system.

---

## 1. Admin Dashboard Tests

### Test 1.1: Admin Dashboard Load
**Objective:** Verify admin dashboard loads with all KPIs and widgets

**Steps:**
1. Login as Admin user
2. Navigate to `/admin/dashboard`
3. Verify all 6 KPI cards are displayed:
   - Total Users (with active users count)
   - Total Leads (with converted count)
   - Open Tickets (with in-progress count)
   - Monthly Revenue (MRR)
   - Daily WhatsApp Messages
   - Total Deals (with won/lost breakdown)
4. Verify System Health widget shows:
   - Database status
   - Kafka status
   - Redis status
   - Eureka status
5. Verify Pending Approvals widget displays:
   - WhatsApp template approvals count
   - User approvals count
6. Verify charts are rendered (Revenue Trend, User Growth)

**Expected Result:** All widgets load correctly with data

**cURL Test:**
```bash
curl -X GET http://localhost:8080/api/dashboard/admin \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN"
```

---

### Test 1.2: Create User (Admin)
**Objective:** Verify admin can create new users

**Steps:**
1. Navigate to `/admin/users`
2. Click "Add New User" button
3. Fill in form:
   - Username: `testuser`
   - Email: `test@example.com`
   - Password: `Test123!@#`
   - Role: `SALES`
   - Active: Checked
4. Click "Create User"
5. Verify success toast appears
6. Verify user appears in list

**Expected Result:** User created successfully and appears in list

**cURL Test:**
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "Test123!@#",
    "roles": ["SALES"],
    "active": true
  }'
```

---

### Test 1.3: Update User (Admin)
**Objective:** Verify admin can update user details

**Steps:**
1. Navigate to `/admin/users`
2. Click edit icon on any user
3. Update email or role
4. Click "Update User"
5. Verify success toast
6. Verify changes reflected in list

**Expected Result:** User updated successfully

**cURL Test:**
```bash
curl -X PUT http://localhost:8080/api/users/1 \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "updateduser",
    "email": "updated@example.com",
    "roles": ["SALES"],
    "active": true
  }'
```

---

## 2. Sales Dashboard Tests

### Test 2.1: Sales Dashboard Load
**Objective:** Verify sales dashboard displays pipeline data

**Steps:**
1. Login as Sales user
2. Navigate to `/dashboard/sales`
3. Verify KPI cards show:
   - Total Leads
   - Deals Won
   - Revenue
   - Conversion Rate
   - Pipeline Value
   - Avg Deal Size
4. Verify Sales Funnel widget displays stages with counts
5. Verify Hot Leads widget shows leads with AI score > 75
6. Verify charts render correctly

**Expected Result:** Dashboard loads with all sales metrics

**cURL Test:**
```bash
curl -X GET http://localhost:8080/api/dashboard/sales \
  -H "Authorization: Bearer SALES_JWT_TOKEN"
```

---

### Test 2.2: Create Lead
**Objective:** Verify sales user can create leads

**Steps:**
1. Navigate to `/leads`
2. Click "Create Lead" button
3. Fill in form:
   - Name: `Acme Corporation`
   - Company: `Acme Corp`
   - Email: `contact@acme.com`
   - Phone: `+1234567890`
   - Source: `Website`
   - Amount Estimate: `50000`
4. Click "Create Lead"
5. Verify success toast
6. Verify lead appears in list

**Expected Result:** Lead created successfully

**cURL Test:**
```bash
curl -X POST http://localhost:8080/api/leads \
  -H "Authorization: Bearer SALES_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Acme Corporation",
    "company": "Acme Corp",
    "email": "contact@acme.com",
    "phone": "+1234567890",
    "source": "Website",
    "status": "NEW",
    "amountEstimate": 50000
  }'
```

---

### Test 2.3: Convert Lead to Deal
**Objective:** Verify lead conversion functionality

**Steps:**
1. Navigate to `/leads`
2. Click on a qualified lead
3. Click "Convert to Deal" button
4. Fill in deal details:
   - Deal Title: `Acme Corp - Enterprise Package`
   - Amount: `50000`
   - Stage: `PROSPECTING`
   - Expected Close Date: Select future date
5. Click "Convert"
6. Verify success toast
7. Verify redirect to deals page
8. Verify deal appears in deals list

**Expected Result:** Lead converted to deal successfully

**cURL Test:**
```bash
curl -X POST http://localhost:8080/api/leads/1/convert \
  -H "Authorization: Bearer SALES_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -H "X-Performed-By: sales-user-1" \
  -d '{
    "dealTitle": "Acme Corp - Enterprise Package",
    "amount": 50000,
    "stage": "PROSPECTING",
    "expectedCloseDate": "2025-02-15"
  }'
```

---

## 3. Support Dashboard Tests

### Test 3.1: Support Dashboard Load
**Objective:** Verify support dashboard displays ticket metrics

**Steps:**
1. Login as Support user
2. Navigate to `/dashboard/support`
3. Verify KPI cards show:
   - Open Tickets
   - Assigned Tickets
   - SLA Breached
   - Resolved Today
   - Avg Response Time
   - SLA Compliance
4. Verify SLA Breach Warnings widget (if any)
5. Verify Ticket Queue widget shows unassigned tickets
6. Verify charts render correctly

**Expected Result:** Dashboard loads with all support metrics

**cURL Test:**
```bash
curl -X GET http://localhost:8080/api/dashboard/support \
  -H "Authorization: Bearer SUPPORT_JWT_TOKEN"
```

---

### Test 3.2: Create Ticket
**Objective:** Verify support user can create tickets

**Steps:**
1. Navigate to `/tickets`
2. Click "Create Ticket" button
3. Fill in form:
   - Subject: `Login issue`
   - Description: `Customer unable to log in`
   - Priority: `HIGH`
   - Customer Email: `customer@example.com`
4. Click "Create Ticket"
5. Verify success toast
6. Verify ticket appears in list

**Expected Result:** Ticket created successfully

**cURL Test:**
```bash
curl -X POST http://localhost:8080/api/tickets \
  -H "Authorization: Bearer SUPPORT_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "subject": "Login issue",
    "description": "Customer unable to log in",
    "priority": "HIGH",
    "customerEmail": "customer@example.com"
  }'
```

---

### Test 3.3: Reply to Ticket via WhatsApp
**Objective:** Verify support can reply to tickets via WhatsApp

**Steps:**
1. Navigate to `/tickets`
2. Click on an open ticket
3. Click "Reply via WhatsApp" button
4. Enter message: `We've resolved the payment issue. Please try again.`
5. Select channel: `whatsapp`
6. Click "Send Reply"
7. Verify success toast
8. Verify reply appears in ticket thread

**Expected Result:** Reply sent via WhatsApp successfully

**cURL Test:**
```bash
curl -X POST http://localhost:8080/api/tickets/1/reply \
  -H "Authorization: Bearer SUPPORT_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "message": "We have resolved the payment issue. Please try again.",
    "channel": "whatsapp",
    "internal": false
  }'
```

---

## 4. Notifications System Tests

### Test 4.1: View Notifications
**Objective:** Verify user can view all notifications

**Steps:**
1. Navigate to `/notifications`
2. Verify notification list loads
3. Verify stats cards show:
   - Unread count
   - Read count
   - System alerts count
   - Approvals count
4. Test filters:
   - Filter by type (all, unread, system, user, approval)
   - Filter by channel (all, in-app, email, SMS, WhatsApp)
5. Verify pagination works

**Expected Result:** Notifications load and filter correctly

**cURL Test:**
```bash
curl -X GET http://localhost:8080/api/notifications/my?page=0&size=20 \
  -H "Authorization: Bearer USER_JWT_TOKEN"
```

---

### Test 4.2: Mark Notification as Read
**Objective:** Verify user can mark notifications as read

**Steps:**
1. Navigate to `/notifications`
2. Click checkmark icon on unread notification
3. Verify notification status changes to read
4. Verify unread count decreases

**Expected Result:** Notification marked as read

**cURL Test:**
```bash
curl -X PUT http://localhost:8080/api/notifications/1/read \
  -H "Authorization: Bearer USER_JWT_TOKEN"
```

---

### Test 4.3: Mark All as Read
**Objective:** Verify bulk mark as read functionality

**Steps:**
1. Navigate to `/notifications`
2. Click "Mark All Read" button
3. Verify all notifications marked as read
4. Verify unread count becomes 0

**Expected Result:** All notifications marked as read

**cURL Test:**
```bash
curl -X PUT http://localhost:8080/api/notifications/my/read-all \
  -H "Authorization: Bearer USER_JWT_TOKEN"
```

---

## 5. WhatsApp Module Tests

### Test 5.1: View WhatsApp Inbox
**Objective:** Verify WhatsApp inbox loads conversations

**Steps:**
1. Navigate to `/whatsapp`
2. Verify conversation list loads in left panel
3. Click on a conversation
4. Verify messages load in right panel
5. Verify message status indicators (sent, delivered, read)
6. Test search functionality

**Expected Result:** Conversations and messages load correctly

**cURL Test:**
```bash
curl -X GET http://localhost:8080/api/whatsapp/conversations?page=0&size=50 \
  -H "Authorization: Bearer USER_JWT_TOKEN"
```

---

### Test 5.2: Send WhatsApp Message
**Objective:** Verify user can send messages via WhatsApp

**Steps:**
1. Navigate to `/whatsapp`
2. Select a conversation
3. Type message in input field
4. Click send button
5. Verify message appears in conversation
6. Verify message status shows "sent"

**Expected Result:** Message sent successfully

**cURL Test:**
```bash
curl -X POST http://localhost:8080/api/whatsapp/conversations/1/send \
  -H "Authorization: Bearer USER_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "message": "Hello, how can I help you?",
    "type": "text"
  }'
```

---

### Test 5.3: Create WhatsApp Template
**Objective:** Verify admin can create WhatsApp templates

**Steps:**
1. Navigate to `/whatsapp/templates`
2. Click "Create Template" button
3. Fill in form:
   - Template Name: `welcome_message`
   - Content: `Hello {{name}}, welcome to our service!`
   - Category: `Marketing`
4. Click "Create Template"
5. Verify template appears in list with "Pending" status

**Expected Result:** Template created successfully

**cURL Test:**
```bash
curl -X POST http://localhost:8080/api/whatsapp/templates \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "welcome_message",
    "content": "Hello {{name}}, welcome to our service!",
    "category": "Marketing"
  }'
```

---

### Test 5.4: Approve WhatsApp Template
**Objective:** Verify admin can approve templates

**Steps:**
1. Navigate to `/whatsapp/templates`
2. Filter by "Pending" status
3. Click approve icon on pending template
4. Verify template status changes to "Approved"
5. Verify template becomes available for use

**Expected Result:** Template approved successfully

**cURL Test:**
```bash
curl -X PUT http://localhost:8080/api/whatsapp/templates/1/approve \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN"
```

---

### Test 5.5: Send Template Message
**Objective:** Verify user can send template messages

**Steps:**
1. Navigate to `/whatsapp/templates`
2. Click test icon on approved template
3. Enter phone number: `+1234567890`
4. Click "Send Test"
5. Verify success toast
6. Verify test message sent

**Expected Result:** Template message sent successfully

**cURL Test:**
```bash
curl -X POST http://localhost:8080/api/whatsapp/send/template \
  -H "Authorization: Bearer USER_JWT_TOKEN" \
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

## 6. Contact Management Tests

### Test 6.1: Create Contact
**Objective:** Verify user can create contacts

**Steps:**
1. Navigate to `/contacts`
2. Click "Add Contact" button
3. Fill in form:
   - First Name: `John`
   - Last Name: `Doe`
   - Email: `john@example.com`
   - Phone: `+1234567890`
   - Company: `Acme Inc`
   - Title: `CEO`
4. Click "Create Contact"
5. Verify success toast
6. Verify contact appears in list

**Expected Result:** Contact created successfully

**cURL Test:**
```bash
curl -X POST http://localhost:8080/api/contacts \
  -H "Authorization: Bearer USER_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@example.com",
    "phone": "+1234567890",
    "company": "Acme Inc",
    "jobTitle": "CEO",
    "status": "ACTIVE"
  }'
```

---

### Test 6.2: Update Contact
**Objective:** Verify user can update contacts

**Steps:**
1. Navigate to `/contacts`
2. Click edit icon on a contact
3. Update email or company
4. Click "Update Contact"
5. Verify success toast
6. Verify changes reflected in list

**Expected Result:** Contact updated successfully

**cURL Test:**
```bash
curl -X PUT http://localhost:8080/api/contacts/1 \
  -H "Authorization: Bearer USER_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe Updated",
    "email": "john.updated@example.com",
    "company": "Acme Corp Updated"
  }'
```

---

## 7. Task Management Tests

### Test 7.1: Create Task
**Objective:** Verify user can create tasks

**Steps:**
1. Navigate to `/tasks`
2. Click "Add Task" button
3. Fill in form:
   - Title: `Follow up with client`
   - Description: `Call to discuss proposal`
   - Priority: `High`
   - Due Date: Select future date
4. Click "Create Task"
5. Verify success toast
6. Verify task appears in list

**Expected Result:** Task created successfully

**cURL Test:**
```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Authorization: Bearer USER_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Follow up with client",
    "description": "Call to discuss proposal",
    "priority": "HIGH",
    "dueDate": "2025-02-15T10:00:00Z",
    "status": "PENDING"
  }'
```

---

### Test 7.2: Update Task
**Objective:** Verify user can update tasks

**Steps:**
1. Navigate to `/tasks`
2. Click edit icon on a task
3. Update status to "In Progress"
4. Click "Update Task"
5. Verify success toast
6. Verify changes reflected

**Expected Result:** Task updated successfully

**cURL Test:**
```bash
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Authorization: Bearer USER_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Follow up with client - Updated",
    "status": "IN_PROGRESS",
    "priority": "HIGH"
  }'
```

---

### Test 7.3: Complete Task
**Objective:** Verify user can mark tasks as complete

**Steps:**
1. Navigate to `/tasks`
2. Click checkmark icon on a task
3. Verify task status changes to "Completed"
4. Verify success toast

**Expected Result:** Task marked as completed

**cURL Test:**
```bash
curl -X PUT http://localhost:8080/api/tasks/1/complete \
  -H "Authorization: Bearer USER_JWT_TOKEN"
```

---

## 8. Permission Enforcement Tests

### Test 8.1: Sales User Cannot Access Admin Dashboard
**Objective:** Verify role-based access control

**Steps:**
1. Login as Sales user
2. Try to navigate to `/admin/dashboard`
3. Verify redirect to unauthorized page or dashboard
4. Verify error message displayed

**Expected Result:** Access denied for non-admin users

**cURL Test:**
```bash
curl -X GET http://localhost:8080/api/dashboard/admin \
  -H "Authorization: Bearer SALES_JWT_TOKEN"
# Expected: 403 Forbidden
```

---

### Test 8.2: Support User Cannot Access Leads
**Objective:** Verify support users cannot access sales features

**Steps:**
1. Login as Support user
2. Try to navigate to `/leads`
3. Verify redirect or error message
4. Verify leads menu item not visible in sidebar

**Expected Result:** Access denied for support users

**cURL Test:**
```bash
curl -X GET http://localhost:8080/api/leads \
  -H "Authorization: Bearer SUPPORT_JWT_TOKEN"
# Expected: 403 Forbidden
```

---

### Test 8.3: Sales User Cannot Delete Users
**Objective:** Verify sales users cannot perform admin actions

**Steps:**
1. Login as Sales user
2. Try to navigate to `/admin/users`
3. Verify access denied
4. Try to call DELETE `/api/users/{id}` via API
5. Verify 403 Forbidden response

**Expected Result:** Sales users cannot delete users

**cURL Test:**
```bash
curl -X DELETE http://localhost:8080/api/users/1 \
  -H "Authorization: Bearer SALES_JWT_TOKEN"
# Expected: 403 Forbidden
```

---

## 9. Integration Tests

### Test 9.1: Lead Creation Triggers WhatsApp Welcome
**Objective:** Verify lead creation triggers WhatsApp welcome message

**Steps:**
1. Create a new lead with phone number
2. Verify WhatsApp welcome template sent automatically
3. Check WhatsApp inbox for message
4. Verify message status is "delivered"

**Expected Result:** Welcome message sent automatically

---

### Test 9.2: Ticket Creation from WhatsApp
**Objective:** Verify incoming WhatsApp message creates ticket

**Steps:**
1. Send WhatsApp message to system number
2. Verify ticket created automatically
3. Verify ticket assigned to support queue
4. Verify notification sent to support team

**Expected Result:** Ticket created from WhatsApp message

---

### Test 9.3: Lead Conversion Creates Deal
**Objective:** Verify lead conversion creates deal and sends notification

**Steps:**
1. Convert a lead to deal
2. Verify deal created with correct details
3. Verify lead status updated to "CONVERTED"
4. Verify notification sent to sales manager
5. Verify WhatsApp confirmation sent to customer

**Expected Result:** Deal created and notifications sent

---

## 10. System Health Tests

### Test 10.1: System Health Monitoring
**Objective:** Verify system health endpoints work

**Steps:**
1. Navigate to `/admin/dashboard`
2. Verify System Health widget displays all services
3. Check each service status (Database, Kafka, Redis, Eureka)
4. Verify status updates in real-time

**Expected Result:** System health displayed correctly

**cURL Test:**
```bash
curl -X GET http://localhost:8080/api/system/health \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN"
```

---

## Test Execution Checklist

- [ ] Admin Dashboard loads with all KPIs
- [ ] Create User works
- [ ] Update User works
- [ ] Sales Dashboard loads with funnel data
- [ ] Create Lead works
- [ ] Convert Lead to Deal works
- [ ] Support Dashboard loads with SLA metrics
- [ ] Create Ticket works
- [ ] Reply to Ticket via WhatsApp works
- [ ] Notifications load and filter correctly
- [ ] Mark notification as read works
- [ ] WhatsApp Inbox loads conversations
- [ ] Send WhatsApp message works
- [ ] Create WhatsApp template works
- [ ] Approve template works
- [ ] Create Contact works
- [ ] Update Contact works
- [ ] Create Task works
- [ ] Update Task works
- [ ] Complete Task works
- [ ] Permission enforcement works
- [ ] Integration flows work correctly

---

## Performance Benchmarks

- Dashboard load time: < 2 seconds
- API response time: < 500ms
- Page navigation: < 1 second
- Form submission: < 1 second

---

## Error Handling Tests

1. **Invalid Token:** Verify 401 Unauthorized
2. **Missing Required Fields:** Verify validation errors
3. **Duplicate Email:** Verify conflict error
4. **Non-existent ID:** Verify 404 Not Found
5. **Invalid Role:** Verify 403 Forbidden

---

## Browser Compatibility

Test on:
- Chrome (latest)
- Firefox (latest)
- Safari (latest)
- Edge (latest)

---

## Mobile Responsiveness

Test on:
- iPhone (Safari)
- Android (Chrome)
- Tablet (iPad)

---

This test guide covers all implemented features and provides both manual testing steps and cURL commands for API verification.

