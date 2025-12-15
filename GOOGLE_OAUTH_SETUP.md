# Google OAuth Setup Guide

## Error: "The OAuth client was not found" / "Error 401: invalid_client"

This error occurs because Google OAuth credentials are not configured. Follow these steps:

## Step 1: Create Google OAuth Credentials

1. **Go to Google Cloud Console:**
   - Visit: https://console.cloud.google.com/

2. **Create or Select a Project:**
   - Click on the project dropdown at the top
   - Click "New Project"
   - Name it "OffketCRM" (or any name you prefer)
   - Click "Create"

3. **Enable Google+ API:**
   - Go to "APIs & Services" > "Library"
   - Search for "Google+ API" or "Google Identity"
   - Click on it and click "Enable"

4. **Create OAuth 2.0 Credentials:**
   - Go to "APIs & Services" > "Credentials"
   - Click "+ CREATE CREDENTIALS" at the top
   - Select "OAuth client ID"

5. **Configure OAuth Consent Screen (if prompted):**
   - Choose "External" (unless you have a Google Workspace)
   - Fill in:
     - App name: "OffketCRM"
     - User support email: your email
     - Developer contact: your email
   - Click "Save and Continue"
   - Add scopes: `openid`, `profile`, `email`
   - Click "Save and Continue"
   - Add test users (your email) if needed
   - Click "Save and Continue"
   - Review and click "Back to Dashboard"

6. **Create OAuth Client ID:**
   - Application type: "Web application"
   - Name: "OffketCRM Web Client"
   - **Authorized redirect URIs:** Add these:
     ```
     http://localhost:8080/login/oauth2/code/google
     http://localhost:3000/auth/oauth2/callback
     ```
   - Click "Create"

7. **Copy Credentials:**
   - You'll see a popup with:
     - **Client ID** (looks like: `123456789-abcdefghijklmnop.apps.googleusercontent.com`)
     - **Client Secret** (looks like: `GOCSPX-abcdefghijklmnopqrstuvwxyz`)
   - **IMPORTANT:** Copy both values immediately (you won't see the secret again!)

## Step 2: Configure Credentials

### Option A: Using Environment Variables (Recommended)

**Windows PowerShell:**
```powershell
$env:GOOGLE_CLIENT_ID="your-client-id-here"
$env:GOOGLE_CLIENT_SECRET="your-client-secret-here"
```

**Windows Command Prompt:**
```cmd
set GOOGLE_CLIENT_ID=your-client-id-here
set GOOGLE_CLIENT_SECRET=your-client-secret-here
```

### Option B: Update application.yml (For Development Only)

Edit `src/main/resources/application.yml`:
```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: your-actual-client-id-here
            client-secret: your-actual-client-secret-here
```

⚠️ **WARNING:** Never commit real credentials to Git! Use environment variables in production.

## Step 3: Restart Application

After setting credentials, restart your Spring Boot application.

## Step 4: Test

1. Go to: http://localhost:3000/login (or http://localhost:8080)
2. Click "Sign in with Google"
3. You should be redirected to Google login
4. After login, you'll be redirected back to complete registration

## Troubleshooting

### "Redirect URI mismatch"
- Make sure the redirect URI in Google Console exactly matches:
  - `http://localhost:8080/login/oauth2/code/google`
- Check for typos, trailing slashes, or http vs https

### "Access blocked: This app's request is invalid"
- Make sure you've completed the OAuth consent screen setup
- Add your email as a test user if the app is in testing mode

### Still getting "invalid_client" error
- Double-check the Client ID and Secret are correct
- Make sure there are no extra spaces when copying
- Restart the application after setting environment variables

## Quick Setup Script

Run `setup-google-oauth.ps1` (see below) for automated setup.

