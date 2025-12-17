# Google OAuth 2.0 Setup Guide

## Prerequisites
1. **Enable 2-Step Verification (2SV)** - Required by Google Cloud as of May 13, 2025
   - Go to: https://myaccount.google.com/security
   - Enable 2-Step Verification
   - Wait 60 seconds, then refresh Google Cloud Console

## Step-by-Step Setup

### 1. Create Google Cloud Project
1. Go to: https://console.cloud.google.com/
2. Create a new project (or select existing)
3. Name it: "Offket CRM" (or any name you prefer)

### 2. Configure OAuth Consent Screen
1. Go to: https://console.cloud.google.com/apis/credentials/consent
2. Select **"External"** (unless you have Google Workspace)
3. Fill in:
   - **App name**: Offket CRM
   - **User support email**: Your email
   - **Developer contact**: Your email
4. Click through the steps (Scopes, Test users, etc.)
5. Add your email as a test user

### 3. Create OAuth 2.0 Client ID
1. Go to: https://console.cloud.google.com/apis/credentials
2. Click **"+ CREATE CREDENTIALS"** → **"OAuth client ID"**
3. Application type: **"Web application"**
4. Configure:
   - **Name**: Offket CRM Web Client
   - **Authorized JavaScript origins**: 
     - `http://localhost:3000` (for frontend)
   - **Authorized redirect URIs**: 
     - `http://localhost:8080/login/oauth2/code/google` (for backend)
5. Click **"Create"**
6. **Copy the Client ID and Client Secret** (you'll need these!)

### 4. Configure Your Application

#### Option A: Environment Variables (Recommended)
```powershell
# Windows PowerShell
$env:GOOGLE_CLIENT_ID = "your-client-id-here"
$env:GOOGLE_CLIENT_SECRET = "your-client-secret-here"

# Or use the setup script:
.\setup-oauth-env.ps1
```

#### Option B: Update application.yml (Not Recommended for Production)
Edit `src/main/resources/application.yml`:
```yaml
security:
  oauth2:
    client:
      registration:
        google:
          client-id: your-actual-client-id
          client-secret: your-actual-client-secret
```

### 5. Test OAuth Login
1. Start your Spring Boot application
2. Go to: http://localhost:3000/register
3. Click "Sign in with Google"
4. You should be redirected to Google login
5. After authentication, you'll complete registration

## Important Notes

⚠️ **Security Best Practices:**
- Never commit OAuth credentials to Git
- Use environment variables in production
- Keep your Client Secret secure
- For production, update redirect URIs to your production domain

🔗 **Useful Links:**
- Google Cloud Console: https://console.cloud.google.com/
- OAuth Credentials: https://console.cloud.google.com/apis/credentials
- OAuth Consent Screen: https://console.cloud.google.com/apis/credentials/consent
- Google Account Security: https://myaccount.google.com/security

## Troubleshooting

**Error: "Access blocked"**
- Enable 2-Step Verification first (see Prerequisites)

**Error: "redirect_uri_mismatch"**
- Make sure redirect URI exactly matches: `http://localhost:8080/login/oauth2/code/google`
- Check for typos or extra slashes

**Error: "invalid_client"**
- Verify Client ID and Secret are correct
- Check environment variables are set properly
- Restart your Spring Boot application after setting variables

