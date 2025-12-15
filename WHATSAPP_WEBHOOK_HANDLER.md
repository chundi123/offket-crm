# WhatsApp Webhook Handler Implementation

## Overview

This document describes the implementation of the WhatsApp webhook handler for receiving incoming messages, status updates, and other events from the WhatsApp Business API.

## Webhook Endpoint

The WhatsApp service exposes a single endpoint for receiving all webhook events:

```
POST /webhook/whatsapp
```

This endpoint handles all incoming events from WhatsApp including:
- Incoming messages from customers
- Message status updates (sent, delivered, read)
- Media upload notifications
- Account restrictions and warnings

## Verification Endpoint

```
GET /webhook/whatsapp
```

This endpoint is used by WhatsApp to verify the webhook URL during setup.

Parameters:
- `hub.mode` - Must be "subscribe"
- `hub.verify_token` - Must match configured verify token
- `hub.challenge` - Challenge string to echo back

## Webhook Event Structure

WhatsApp sends webhook events in JSON format with the following general structure:

```json
{
  "object": "whatsapp_business_account",
  "entry": [{
    "id": "WHATSAPP_BUSINESS_ACCOUNT_ID",
    "changes": [{
      "field": "messages",
      "value": {
        "messaging_product": "whatsapp",
        "metadata": {
          "display_phone_number": "PHONE_NUMBER",
          "phone_number_id": "PHONE_NUMBER_ID"
        },
        "contacts": [{
          "profile": {
            "name": "NAME"
          },
          "wa_id": "WHATSAPP_USER_ID"
        }],
        "messages": [{
          "id": "MESSAGE_ID",
          "from": "SENDER_PHONE",
          "timestamp": "UNIX_TIMESTAMP",
          "text": {
            "body": "MESSAGE_CONTENT"
          },
          "type": "text"
        }]
      }
    }]
  }]
}
```

## Supported Message Types

### Text Messages

```json
{
  "text": {
    "body": "Hello, how can I help you?"
  },
  "type": "text"
}
```

### Media Messages

#### Image
```json
{
  "image": {
    "id": "MEDIA_ID",
    "mime_type": "image/jpeg",
    "sha256": "CHECKSUM",
    "caption": "Image caption"
  },
  "type": "image"
}
```

#### Document
```json
{
  "document": {
    "id": "MEDIA_ID",
    "mime_type": "application/pdf",
    "sha256": "CHECKSUM",
    "filename": "document.pdf",
    "caption": "Document caption"
  },
  "type": "document"
}
```

#### Audio
```json
{
  "audio": {
    "id": "MEDIA_ID",
    "mime_type": "audio/ogg",
    "sha256": "CHECKSUM"
  },
  "type": "audio"
}
```

#### Video
```json
{
  "video": {
    "id": "MEDIA_ID",
    "mime_type": "video/mp4",
    "sha256": "CHECKSUM",
    "caption": "Video caption"
  },
  "type": "video"
}
```

### Location Messages

```json
{
  "location": {
    "latitude": 37.7749,
    "longitude": -122.4194,
    "name": "Location name",
    "address": "Location address"
  },
  "type": "location"
}
```

### Contacts Messages

```json
{
  "contacts": [{
    "addresses": [{
      "city": "City",
      "country": "Country",
      "country_code": "CC",
      "state": "State",
      "street": "Street",
      "type": "HOME",
      "zip": "ZIP"
    }],
    "birthday": "1990-01-01",
    "emails": [{
      "email": "email@example.com",
      "type": "WORK"
    }],
    "name": {
      "formatted_name": "Full Name",
      "first_name": "First",
      "last_name": "Last",
      "middle_name": "Middle",
      "suffix": "Jr",
      "prefix": "Mr."
    },
    "org": {
      "company": "Company",
      "department": "Department",
      "title": "Title"
    },
    "phones": [{
      "phone": "+1234567890",
      "type": "WORK",
      "wa_id": "WHATSAPP_ID"
    }],
    "urls": [{
      "url": "https://example.com",
      "type": "WORK"
    }]
  }],
  "type": "contacts"
}
```

### Interactive Messages

#### Reply Button
```json
{
  "interactive": {
    "type": "button_reply",
    "button_reply": {
      "id": "BUTTON_ID",
      "title": "Button Title"
    },
    "list_reply": {
      "id": "ROW_ID",
      "title": "Row Title",
      "description": "Row Description"
    }
  },
  "type": "interactive"
}
```

#### List Reply
```json
{
  "interactive": {
    "type": "list_reply",
    "list_reply": {
      "id": "ROW_ID",
      "title": "Row Title",
      "description": "Row Description"
    }
  },
  "type": "interactive"
}
```

## Status Updates

Status updates are sent for messages to inform about their delivery status:

```json
{
  "statuses": [{
    "id": "MESSAGE_ID",
    "status": "sent",
    "timestamp": "UNIX_TIMESTAMP",
    "recipient_id": "RECIPIENT_PHONE"
  }]
}
```

Supported status values:
- `sent` - Message sent from WhatsApp server
- `delivered` - Message delivered to recipient
- `read` - Message read by recipient
- `failed` - Message failed to send

## Error Handling

When a message fails to send, WhatsApp includes error information:

```json
{
  "statuses": [{
    "id": "MESSAGE_ID",
    "status": "failed",
    "timestamp": "UNIX_TIMESTAMP",
    "recipient_id": "RECIPIENT_PHONE",
    "errors": [{
      "code": 1234,
      "title": "Error title",
      "message": "Error message",
      "error_data": {
        "details": "Error details"
      }
    }]
  }]
}
```

## Implementation Details

### Webhook Verification

The verification process ensures that the webhook URL belongs to a legitimate WhatsApp Business account:

1. WhatsApp makes a GET request to the webhook URL with verification parameters
2. Service checks that `hub.mode` is "subscribe" and `hub.verify_token` matches configuration
3. Service responds with the `hub.challenge` parameter to confirm verification

### Message Processing

1. Parse incoming webhook payload
2. Validate payload structure and required fields
3. Extract message content and metadata
4. Match message to existing chat session or create new session
5. Save message to database
6. Trigger AI processing (categorization, sentiment analysis, etc.)
7. Publish events to Kafka for other services
8. Send real-time updates via WebSocket to connected clients

### Status Update Processing

1. Parse status update payload
2. Find corresponding message in database
3. Update message status
4. Publish status update event to Kafka
5. Send real-time updates via WebSocket to connected clients

### Security Considerations

1. All webhook requests must be validated
2. Message signatures should be verified when possible
3. Sensitive data should be encrypted at rest
4. Rate limiting should be implemented to prevent abuse
5. Access logs should be maintained for auditing purposes

## Best Practices

1. Acknowledge webhook requests quickly (within 20 seconds)
2. Process messages asynchronously to avoid timeouts
3. Implement idempotency to handle duplicate deliveries
4. Log all webhook events for debugging and auditing
5. Monitor webhook delivery rates and investigate failures
6. Implement proper error handling and retry mechanisms
7. Use HTTPS for all webhook endpoints
8. Keep webhook URLs secret and rotate them periodically