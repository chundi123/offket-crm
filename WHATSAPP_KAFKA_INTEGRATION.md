# WhatsApp Kafka Event Integration

## Overview

This document describes the Kafka event-driven architecture for the WhatsApp integration in the CRM system. Events are used for asynchronous communication between services and for triggering automated WhatsApp messages.

## Kafka Topics

### WhatsApp Service Topics

1. `whatsapp.messages` - Published when WhatsApp messages are sent or received
2. `whatsapp.webhooks` - Published when webhook events are received from WhatsApp
3. `whatsapp.status.updates` - Published when message status updates are received
4. `whatsapp.broadcasts.completed` - Published when a broadcast is completed
5. `whatsapp.broadcasts.failed` - Published when a broadcast fails

### CRM System Topics (Consumed by WhatsApp Service)

1. `crm.leads.created` - Triggers welcome message to new leads
2. `crm.tickets.status.changed` - Triggers status update messages to customers
3. `crm.tickets.sla.warning` - Triggers SLA warning messages to support team
4. `crm.deals.won` - Triggers congratulations messages to customers
5. `crm.tasks.due.reminder` - Triggers task reminder messages to assignees
6. `crm.payments.overdue` - Triggers payment reminder messages to customers

## Event Payloads

### whatsapp.messages

```json
{
  "id": 12345,
  "chatSessionId": 67890,
  "messageId": "wamid.HBgLMjU0NzczOTc0N...",
  "fromPhoneNumber": "+12547739747",
  "toPhoneNumber": "+12547739748",
  "fromMe": true,
  "messageType": "text",
  "content": "Hello, how can I help you?",
  "mediaUrl": null,
  "status": "sent",
  "timestamp": "1678828930",
  "retryCount": 0,
  "category": "support",
  "sentiment": "neutral",
  "leadScore": null,
  "summary": null,
  "createdAt": "2023-03-14T16:22:10Z",
  "updatedAt": "2023-03-14T16:22:10Z"
}
```

### whatsapp.webhooks

```json
{
  "id": 98765,
  "payload": "{...}",
  "receivedAt": "2023-03-14T16:22:10Z",
  "createdAt": "2023-03-14T16:22:10Z",
  "updatedAt": "2023-03-14T16:22:10Z"
}
```

### whatsapp.status.updates

```json
{
  "messageId": 12345,
  "status": "delivered"
}
```

### crm.leads.created

```json
{
  "leadId": 54321,
  "leadName": "John Doe",
  "leadPhoneNumber": "+12547739747",
  "leadEmail": "john@example.com",
  "assignedTo": "agent1",
  "source": "website",
  "createdAt": "2023-03-14T16:22:10Z"
}
```

### crm.tickets.status.changed

```json
{
  "ticketId": 98765,
  "ticketTitle": "Issue with product",
  "oldStatus": "open",
  "newStatus": "in-progress",
  "customerName": "John Doe",
  "customerPhoneNumber": "+12547739747",
  "assignedTo": "support-agent1",
  "updatedAt": "2023-03-14T16:22:10Z"
}
```

### crm.tickets.sla.warning

```json
{
  "ticketId": 98765,
  "ticketTitle": "Issue with product",
  "customerName": "John Doe",
  "customerPhoneNumber": "+12547739747",
  "assignedTo": "support-agent1",
  "slaDeadline": "2023-03-14T18:00:00Z",
  "hoursRemaining": 2
}
```

### crm.deals.won

```json
{
  "dealId": 11223,
  "dealName": "Enterprise Contract",
  "dealValue": 50000.00,
  "customerName": "John Doe",
  "customerPhoneNumber": "+12547739747",
  "assignedTo": "sales-rep1",
  "closedAt": "2023-03-14T16:22:10Z"
}
```

### crm.tasks.due.reminder

```json
{
  "taskId": 44556,
  "taskTitle": "Follow up with client",
  "assignedTo": "sales-rep1",
  "assignedToPhoneNumber": "+12547739748",
  "dueDate": "2023-03-15T09:00:00Z",
  "priority": "high"
}
```

### crm.payments.overdue

```json
{
  "paymentId": 77889,
  "customerName": "John Doe",
  "customerPhoneNumber": "+12547739747",
  "amount": 1500.00,
  "dueDate": "2023-03-10T00:00:00Z",
  "daysOverdue": 4,
  "invoiceNumber": "INV-2023-001"
}
```

## Event Processing Flow

### Outbound Message Flow

1. CRM or user initiates WhatsApp message via API
2. WhatsApp service sends message via WhatsApp Business API
3. WhatsApp service saves message to database
4. WhatsApp service publishes `whatsapp.messages` event
5. Other services consume event for analytics, notifications, etc.

### Inbound Message Flow

1. WhatsApp sends webhook to WhatsApp service
2. WhatsApp service validates and parses webhook
3. WhatsApp service saves message to database
4. WhatsApp service publishes `whatsapp.messages` and `whatsapp.webhooks` events
5. CRM consumes events to update UI and trigger automations

### Status Update Flow

1. WhatsApp sends status update webhook
2. WhatsApp service processes status update
3. WhatsApp service updates message status in database
4. WhatsApp service publishes `whatsapp.status.updates` event
5. CRM consumes event to update message status in UI

### Automation Flow

1. CRM service detects trigger condition (e.g., new lead created)
2. CRM service publishes event to appropriate topic (e.g., `crm.leads.created`)
3. WhatsApp service consumes event
4. WhatsApp service sends appropriate WhatsApp message
5. WhatsApp service publishes `whatsapp.messages` event for tracking

## Error Handling

- Failed message sends are retried up to 3 times
- Failed events are stored in dead letter queues for manual processing
- All errors are logged with full context for debugging