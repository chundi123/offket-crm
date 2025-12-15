# Quick Fix: OAuth & Email Issues

## Problem Summary
1. **Google OAuth**: Shows "invalid_client" error - client ID is placeholder
2. **GitHub OAuth**: Same issue - client ID is placeholder  
3. **Forgot Password**: Email connection fails

## Quick Solution

### Step 1: Run Setup Script

Open PowerShell in the project directory and run:

```powershell
.\setup-oauth-email.ps1
```

This will prompt you to enter:
- Google Client ID and Secret
- GitHub Client ID and Secret  
- Gmail App Password

### Step 2: Get OAuth Credentials

#### Google OAuth:
1. Visit: https://console.cloud.google.com/apis/credentials
2. Create OAuth 2.0 Client ID
3. Add redirect URI: `http://localhost:8080/login/oauth2/code/google`
4. Copy Client ID and Secret

#### GitHub OAuth:
1. Visit: https://github.com/settings/developers
2. Create new OAuth App
3. Add callback URL: `http://localhost:8080/login/oauth2/code/github`
4. Copy Client ID and generate Secret

#### Gmail App Password:
1. Visit: https://myaccount.google.com/apppasswords
2. Generate App Password for "Mail"
3. Use the 16-character password (not your regular password)

### Step 3: Restart Application

After setting environment variables, restart your Spring Boot application.

## Alternative: Update application.yml Directly

If you prefer to update the config file directly (NOT recommended for production):

Edit `src/main/resources/application.yml`:

```yaml
security:
  oauth2:
    client:
      registration:
        google:
          client-id: YOUR_ACTUAL_GOOGLE_CLIENT_ID_HERE
          client-secret: YOUR_ACTUAL_GOOGLE_CLIENT_SECRET_HERE
        github:
          client-id: YOUR_ACTUAL_GITHUB_CLIENT_ID_HERE
          client-secret: YOUR_ACTUAL_GITHUB_CLIENT_SECRET_HERE

mail:
  password: YOUR_GMAIL_APP_PASSWORD_HERE
```

## What Was Fixed

✅ **Email timeout increased** from 5 seconds to 30 seconds  
✅ **Database migration** to fix token_blacklist expiry_date column  
✅ **Setup script** created for easy configuration  
✅ **Comprehensive guide** created in `OAUTH_EMAIL_FIX_GUIDE.md`

## Test After Fix

1. **Forgot Password**: Should send email successfully
2. **Google Login**: Should redirect to Google (not show error)
3. **GitHub Login**: Should redirect to GitHub (not show error)

