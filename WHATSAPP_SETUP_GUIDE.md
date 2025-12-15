# WhatsApp Business API Setup Guide

## Why Messages Aren't Being Sent

Your campaign shows **"WhatsApp service not configured"** because the WhatsApp Business API credentials are missing. You need to configure:

1. **WhatsApp Access Token** - Your Facebook App's access token
2. **WhatsApp Phone Number ID** - Your WhatsApp Business phone number ID

## Step-by-Step Setup

### 1. Create a Facebook App

1. Go to [Facebook Developers](https://developers.facebook.com/)
2. Click **"My Apps"** → **"Create App"**
3. Select **"Business"** as the app type
4. Fill in your app details and create the app

### 2. Add WhatsApp Product

1. In your Facebook App dashboard, go to **"Add Products"**
2. Find **"WhatsApp"** and click **"Set Up"**
3. Follow the setup wizard

### 3. Get Your Credentials

#### Get Access Token:
1. In your app dashboard, go to **WhatsApp** → **API Setup**
2. Under **"Temporary access token"**, copy the token
3. For production, create a **System User** and generate a permanent token

#### Get Phone Number ID:
1. In **WhatsApp** → **API Setup**
2. Find **"Phone number ID"** (starts with numbers)
3. Copy this ID

### 4. Configure in Application

#### Option A: Environment Variables (Recommended)

Create a `.env` file in your project root:

```env
WHATSAPP_ACCESS_TOKEN=your_access_token_here
WHATSAPP_PHONE_NUMBER_ID=your_phone_number_id_here
```

#### Option B: Update application.yml

Edit `src/main/resources/application.yml`:

```yaml
whatsapp:
  api-url: https://graph.facebook.com/v18.0
  access-token: ${WHATSAPP_ACCESS_TOKEN:your_access_token_here}
  phone-number-id: ${WHATSAPP_PHONE_NUMBER_ID:your_phone_number_id_here}
```

### 5. Restart Application

After configuring, restart your Spring Boot application.

## Phone Number Format

The system now automatically formats phone numbers:

- **Indian numbers** (10 digits starting with 6-9): `9381113806` → `+919381113806`
- **US/Canada numbers** (10 digits): `1234567890` → `+11234567890`
- **UK numbers** (10-11 digits): `07123456789` → `+447123456789`

**Important**: WhatsApp requires phone numbers in international format with country code (e.g., `+919381113806` for India).

## Testing

1. Make sure your WhatsApp Business account is approved
2. The recipient phone number must have WhatsApp installed
3. The recipient must have your WhatsApp Business number saved in their contacts (for some message types)

## Troubleshooting

### Error: "WhatsApp service not configured"
- Check that `WHATSAPP_ACCESS_TOKEN` and `WHATSAPP_PHONE_NUMBER_ID` are set
- Restart the application after setting environment variables

### Error: "Invalid phone number"
- Ensure phone numbers are in correct format
- For Indian numbers: 10 digits starting with 6-9
- The system will automatically add country code

### Messages not received
- Verify the recipient has WhatsApp installed
- Check that your WhatsApp Business account is active
- Ensure you're not sending to test numbers (use verified business numbers)
- Check Facebook App permissions and webhook configuration

## Production Setup

For production use:

1. **Use System User Token**: Create a System User in Facebook Business Manager and generate a permanent token
2. **Set up Webhooks**: Configure webhooks to receive delivery status updates
3. **Verify Business**: Complete WhatsApp Business verification process
4. **Use Templates**: For production, use approved message templates instead of free-form messages

## Additional Resources

- [WhatsApp Business API Documentation](https://developers.facebook.com/docs/whatsapp)
- [WhatsApp Cloud API Guide](https://developers.facebook.com/docs/whatsapp/cloud-api)
- [Phone Number Formatting](https://developers.facebook.com/docs/whatsapp/cloud-api/guides/send-messages)

