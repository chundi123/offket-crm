# Complete Fix Guide: OAuth & Email Issues

## Issues Found

1. **Google OAuth**: Client ID is still set to placeholder `your-google-client-id`
2. **GitHub OAuth**: Client ID is still set to placeholder `your-github-client-id`
3. **Email**: Connection timeout too short (5000ms) and connection refused

## Quick Fix Steps

### 1. Fix Email Configuration

The email connection is timing out. Update `src/main/resources/application.yml`:

```yaml
mail:
  host: ${MAIL_HOST:smtp.gmail.com}
  port: ${MAIL_PORT:587}
  username: ${MAIL_USERNAME:chandramohan4854@gmail.com}
  password: ${MAIL_PASSWORD:macharla123456}
  properties:
    mail:
      smtp:
        auth: true
        starttls:
          enable: true
        connectiontimeout: 30000  # Increased from 5000 to 30000 (30 seconds)
        timeout: 30000            # Increased from 5000 to 30000
        writetimeout: 30000        # Increased from 5000 to 30000
```

**Important**: Make sure you're using a Gmail App Password, not your regular password!

### 2. Set Up Google OAuth

#### Step 1: Create Google OAuth Credentials

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select existing one
3. Enable **Google+ API** (or **Google Identity API**)
4. Go to **APIs & Services** → **Credentials**
5. Click **Create Credentials** → **OAuth 2.0 Client ID**
6. Application type: **Web application**
7. Name: **OffketCRM**
8. **Authorized redirect URIs**: 
   - `http://localhost:8080/login/oauth2/code/google`
   - `http://localhost:3000/auth/oauth2/callback` (for frontend)
9. Click **Create**
10. Copy the **Client ID** and **Client Secret**

#### Step 2: Set Environment Variables

**Windows PowerShell:**
```powershell
$env:GOOGLE_CLIENT_ID="your-actual-client-id-here.apps.googleusercontent.com"
$env:GOOGLE_CLIENT_SECRET="your-actual-client-secret-here"
```

**Or create a `.env` file:**
```env
GOOGLE_CLIENT_ID=your-actual-client-id-here.apps.googleusercontent.com
GOOGLE_CLIENT_SECRET=your-actual-client-secret-here
```

**Or update `application.yml` directly (NOT RECOMMENDED for production):**
```yaml
security:
  oauth2:
    client:
      registration:
        google:
          client-id: your-actual-client-id-here.apps.googleusercontent.com
          client-secret: your-actual-client-secret-here
```

### 3. Set Up GitHub OAuth

#### Step 1: Create GitHub OAuth App

1. Go to [GitHub Developer Settings](https://github.com/settings/developers)
2. Click **OAuth Apps** → **New OAuth App**
3. **Application name**: OffketCRM
4. **Homepage URL**: `http://localhost:3000`
5. **Authorization callback URL**: `http://localhost:8080/login/oauth2/code/github`
6. Click **Register application**
7. Copy the **Client ID** and generate a **Client Secret**

#### Step 2: Set Environment Variables

**Windows PowerShell:**
```powershell
$env:GITHUB_CLIENT_ID="your-actual-github-client-id"
$env:GITHUB_CLIENT_SECRET="your-actual-github-client-secret"
```

**Or create/update `.env` file:**
```env
GITHUB_CLIENT_ID=your-actual-github-client-id
GITHUB_CLIENT_SECRET=your-actual-github-client-secret
```

**Or update `application.yml` directly:**
```yaml
security:
  oauth2:
    client:
      registration:
        github:
          client-id: your-actual-github-client-id
          client-secret: your-actual-github-client-secret
```

### 4. Restart Application

After setting environment variables, **restart your Spring Boot application**.

## Verification

### Test Email:
1. Go to forgot password page
2. Enter your email
3. Check if verification code is received

### Test Google OAuth:
1. Click "Sign in with Google" on login page
2. Should redirect to Google login (not show "invalid_client" error)
3. After login, should redirect back to your app

### Test GitHub OAuth:
1. Click "Sign in with GitHub" on login page
2. Should redirect to GitHub login
3. After authorization, should redirect back to your app

## Troubleshooting

### Email Still Not Working?

1. **Check if you're using App Password**:
   - Go to https://myaccount.google.com/apppasswords
   - Generate a new app password
   - Use that password (not your regular Gmail password)

2. **Check Firewall**:
   - Make sure port 587 is not blocked
   - Try port 465 with SSL instead:
     ```yaml
     port: 465
     properties:
       mail:
         smtp:
           ssl:
             enable: true
           auth: true
     ```

3. **Check Network**:
   - Some networks block SMTP ports
   - Try from a different network or use a VPN

### OAuth Still Not Working?

1. **Check Redirect URIs**:
   - Google: Must match exactly `http://localhost:8080/login/oauth2/code/google`
   - GitHub: Must match exactly `http://localhost:8080/login/oauth2/code/github`

2. **Check Environment Variables**:
   ```powershell
   # Verify they're set
   echo $env:GOOGLE_CLIENT_ID
   echo $env:GOOGLE_CLIENT_SECRET
   ```

3. **Check Application Logs**:
   - Look for OAuth configuration errors
   - Verify client IDs are loaded correctly

4. **Clear Browser Cache**:
   - OAuth errors can be cached
   - Try incognito/private browsing mode

## Quick Setup Script

Create a file `setup-oauth-email.ps1`:

```powershell
# Set Google OAuth
$env:GOOGLE_CLIENT_ID = Read-Host "Enter Google Client ID"
$env:GOOGLE_CLIENT_SECRET = Read-Host "Enter Google Client Secret"

# Set GitHub OAuth
$env:GITHUB_CLIENT_ID = Read-Host "Enter GitHub Client ID"
$env:GITHUB_CLIENT_SECRET = Read-Host "Enter GitHub Client Secret"

# Set Email (if needed)
$env:MAIL_PASSWORD = Read-Host "Enter Gmail App Password"

Write-Host "Environment variables set! Restart your application."
```

Run it:
```powershell
.\setup-oauth-email.ps1
```

