# Bulk Messaging System - Quick Setup Guide

## 🚀 Quick Start

### 1. Database Migration
The system will automatically create the required tables on startup via Flyway migration `V10__create_bulk_messaging_tables.sql`.

### 2. Configure Providers

#### Email (Already Configured)
✅ Email is already configured in `application.yml`

#### SMS (Twilio) - Optional
```yaml
sms:
  provider: twilio
  twilio:
    account-sid: ${TWILIO_ACCOUNT_SID}
    auth-token: ${TWILIO_AUTH_TOKEN}
    from-number: ${TWILIO_FROM_NUMBER}
```

**Get Twilio Credentials:**
1. Sign up at https://console.twilio.com/
2. Get Account SID and Auth Token from dashboard
3. Get a phone number
4. Set environment variables:
   ```powershell
   $env:TWILIO_ACCOUNT_SID="your-account-sid"
   $env:TWILIO_AUTH_TOKEN="your-auth-token"
   $env:TWILIO_FROM_NUMBER="+1234567890"
   ```

#### WhatsApp - Optional
```yaml
whatsapp:
  api-url: https://graph.facebook.com/v18.0
  access-token: ${WHATSAPP_ACCESS_TOKEN}
  phone-number-id: ${WHATSAPP_PHONE_NUMBER_ID}
```

**Get WhatsApp Credentials:**
1. Create app at https://developers.facebook.com/apps/
2. Add WhatsApp Business API
3. Get Access Token and Phone Number ID
4. Set environment variables

### 3. Test the System

#### Create a Test Campaign (10 recipients)
```bash
POST http://localhost:8080/api/messaging/bulk
Content-Type: application/json

{
  "name": "Test Campaign",
  "channel": "EMAIL",
  "messageContent": "Hello {{name}}, this is a test message!",
  "subject": "Test Email",
  "recipients": [
    {"email": "user1@example.com", "name": "User 1"},
    {"email": "user2@example.com", "name": "User 2"},
    // ... add 8 more
  ],
  "batchSize": 5,
  "delayBetweenBatches": 500
}
```

#### Start the Campaign
```bash
POST http://localhost:8080/api/messaging/bulk/{campaignId}/start
```

#### Check Status
```bash
GET http://localhost:8080/api/messaging/bulk/{campaignId}
```

## 📊 Sending to 100K Users

### Example: Email Campaign to 100K Users

```json
{
  "name": "Product Launch - 100K Users",
  "channel": "EMAIL",
  "messageContent": "Hello {{name}}, check out our new product!",
  "subject": "New Product Launch",
  "recipients": [
    // ... 100,000 recipients
  ],
  "batchSize": 100,
  "delayBetweenBatches": 1000,
  "rateLimitPerMinute": 1000
}
```

**Processing:**
- 100 messages per batch
- 1 second delay between batches
- Max 1000 messages per minute
- Estimated time: ~100 minutes
- Estimated cost: ~$10.00

## 🎯 Features

✅ **Multi-Channel**: WhatsApp, Email, SMS
✅ **Bulk Processing**: 100K+ recipients
✅ **Queue-Based**: Async processing
✅ **Rate Limiting**: Automatic throttling
✅ **Retry Mechanism**: Automatic retries
✅ **Cost Tracking**: Per message and campaign
✅ **Progress Tracking**: Real-time updates
✅ **Template Support**: Variable substitution
✅ **Scheduling**: Future execution

## 📝 API Endpoints

- `POST /api/messaging/bulk` - Create campaign
- `GET /api/messaging/bulk/{id}` - Get status
- `POST /api/messaging/bulk/{id}/start` - Start
- `POST /api/messaging/bulk/{id}/pause` - Pause
- `POST /api/messaging/bulk/{id}/resume` - Resume
- `POST /api/messaging/bulk/{id}/cancel` - Cancel
- `GET /api/messaging/bulk` - List all
- `GET /api/messaging/bulk/status/{status}` - Filter by status

## 🔧 Configuration

All configuration is in `application.yml`. Use environment variables for production.

---

**The system is ready to use! Start with a small test campaign, then scale up.** 🚀

