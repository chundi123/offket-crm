# 🔧 OAuth "invalid_client" Error Fix Guide

## Problem
You're getting `Error 401: invalid_client` when trying to login with Google account.

## Root Cause
The OAuth client ID and secret are not configured. The application is using placeholder values:
- `your-google-client-id`
- `your-google-client-secret`

## Solution: Configure Google OAuth

### Step 1: Create Google OAuth Credentials

1. **Go to Google Cloud Console**
   - Visit: https://console.cloud.google.com/
   - Sign in with your Google account

2. **Create a New Project** (or select existing)
   - Click "Select a project" → "New Project"
   - Name: "CRM Application" (or any name)
   - Click "Create"

3. **Enable Google+ API**
   - Go to "APIs & Services" → "Library"
   - Search for "Google+ API"
   - Click "Enable"

4. **Create OAuth 2.0 Credentials**
   - Go to "APIs & Services" → "Credentials"
   - Click "+ CREATE CREDENTIALS" → "OAuth client ID"
   - If prompted, configure OAuth consent screen first:
     - User Type: "External" (for testing)
     - App name: "CRM Application"
     - User support email: Your email
     - Developer contact: Your email
     - Click "Save and Continue"
     - Scopes: Click "Save and Continue"
     - Test users: Add your email, Click "Save and Continue"
   
5. **Configure OAuth Client**
   - Application type: "Web application"
   - Name: "CRM Web Client"
   - **Authorized redirect URIs**: 
     ```
     http://localhost:8080/login/oauth2/code/google
     ```
   - Click "Create"
   - **Copy the Client ID and Client Secret**

### Step 2: Configure in Application

#### Option A: Environment Variables (Recommended)

**Windows PowerShell:**
```powershell
$env:GOOGLE_CLIENT_ID="your-actual-client-id-here"
$env:GOOGLE_CLIENT_SECRET="your-actual-client-secret-here"
```

**Windows Command Prompt:**
```cmd
set GOOGLE_CLIENT_ID=your-actual-client-id-here
set GOOGLE_CLIENT_SECRET=your-actual-client-secret-here
```

**Linux/Mac:**
```bash
export GOOGLE_CLIENT_ID="your-actual-client-id-here"
export GOOGLE_CLIENT_SECRET="your-actual-client-secret-here"
```

#### Option B: Edit application.yml (Not Recommended for Production)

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

### Step 3: Restart Application

After setting environment variables, restart your Spring Boot application.

### Step 4: Test OAuth Login

1. Go to: http://localhost:8080
2. Click "Login with Google"
3. You should be redirected to Google login page
4. After login, you'll be redirected back to your application

---

## GitHub OAuth Setup (Optional)

If you also want GitHub login:

1. **Go to GitHub Developer Settings**
   - Visit: https://github.com/settings/developers
   - Click "New OAuth App"

2. **Configure OAuth App**
   - Application name: "CRM Application"
   - Homepage URL: `http://localhost:8080`
   - Authorization callback URL: `http://localhost:8080/login/oauth2/code/github`
   - Click "Register application"
   - **Copy Client ID and generate Client Secret**

3. **Set Environment Variables:**
```powershell
$env:GITHUB_CLIENT_ID="your-github-client-id"
$env:GITHUB_CLIENT_SECRET="your-github-client-secret"
```

---

## Quick Setup Script (Windows)

Create `setup-oauth.ps1`:

```powershell
Write-Host "Google OAuth Setup" -ForegroundColor Cyan
Write-Host "===================" -ForegroundColor Cyan
Write-Host ""

$clientId = Read-Host "Enter Google Client ID"
$clientSecret = Read-Host "Enter Google Client Secret" -AsSecureString
$clientSecretPlain = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($clientSecret))

[System.Environment]::SetEnvironmentVariable("GOOGLE_CLIENT_ID", $clientId, "User")
[System.Environment]::SetEnvironmentVariable("GOOGLE_CLIENT_SECRET", $clientSecretPlain, "User")

Write-Host ""
Write-Host "✅ OAuth credentials configured!" -ForegroundColor Green
Write-Host "Please restart your application for changes to take effect." -ForegroundColor Yellow
```

Run it:
```powershell
.\setup-oauth.ps1
```

---

## Troubleshooting

### Error: "redirect_uri_mismatch"
- Make sure the redirect URI in Google Console exactly matches: `http://localhost:8080/login/oauth2/code/google`
- No trailing slashes!

### Error: "invalid_client"
- Verify environment variables are set correctly
- Restart application after setting variables
- Check that client ID and secret are correct (no extra spaces)

### Error: "access_denied"
- Make sure you added your email as a test user in OAuth consent screen
- For production, you need to verify your app with Google

---

## Security Note

⚠️ **Never commit OAuth credentials to Git!**

- Use environment variables
- Add `.env` to `.gitignore`
- Use secrets management in production (AWS Secrets Manager, Azure Key Vault, etc.)

---

**After configuration, OAuth login should work!** 🎉

