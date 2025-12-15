# OAuth & Email Configuration Guide

## ENTERPRISE-GRADE Setup Instructions

This guide explains how to configure OAuth (Google/GitHub) and Email services for the CRM system.

---

## 📧 Email Configuration (Required for Forgot Password)

### Gmail Setup

1. **Enable 2-Factor Authentication** on your Google account
2. **Generate App Password**:
   - Go to: https://myaccount.google.com/apppasswords
   - Select "Mail" and "Other (Custom name)"
   - Enter "CRM System" as the name
   - Copy the 16-character app password

3. **Configure in `application.yml`**:
   ```yaml
   spring:
     mail:
       host: smtp.gmail.com
       port: 587
       username: your-email@gmail.com
       password: your-16-char-app-password
   ```

   **OR use environment variables** (recommended for production):
   ```bash
   export MAIL_USERNAME=your-email@gmail.com
   export MAIL_PASSWORD=your-16-char-app-password
   ```

### Other Email Providers

For other providers (Outlook, SendGrid, etc.), update the configuration:

```yaml
spring:
  mail:
    host: smtp.office365.com  # For Outlook
    port: 587
    username: your-email@outlook.com
    password: your-password
```

---

## 🔐 Google OAuth Setup

### Step 1: Create OAuth 2.0 Credentials

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select existing one
3. Enable **Google+ API** (or **Google Identity API**)
4. Go to **APIs & Services** → **Credentials**
5. Click **Create Credentials** → **OAuth 2.0 Client ID**
6. Configure:
   - **Application type**: Web application
   - **Name**: CRM System
   - **Authorized redirect URIs**: 
     - `http://localhost:8080/login/oauth2/code/google` (development)
     - `https://yourdomain.com/login/oauth2/code/google` (production)

### Step 2: Configure in Application

**Option 1: Environment Variables** (Recommended)
```bash
export GOOGLE_CLIENT_ID=your-client-id.apps.googleusercontent.com
export GOOGLE_CLIENT_SECRET=your-client-secret
```

**Option 2: application.yml**
```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: your-client-id.apps.googleusercontent.com
            client-secret: your-client-secret
```

### Step 3: Test

1. Start the application
2. Navigate to: `http://localhost:8080/oauth2/authorization/google`
3. You should be redirected to Google login

---

## 🐙 GitHub OAuth Setup

### Step 1: Create OAuth App

1. Go to [GitHub Developer Settings](https://github.com/settings/developers)
2. Click **New OAuth App**
3. Fill in:
   - **Application name**: CRM System
   - **Homepage URL**: `http://localhost:3000` (or your frontend URL)
   - **Authorization callback URL**: 
     - `http://localhost:8080/login/oauth2/code/github` (development)
     - `https://yourdomain.com/login/oauth2/code/github` (production)
4. Click **Register application**
5. Copy **Client ID** and generate **Client Secret**

### Step 2: Configure in Application

**Option 1: Environment Variables** (Recommended)
```bash
export GITHUB_CLIENT_ID=your-github-client-id
export GITHUB_CLIENT_SECRET=your-github-client-secret
```

**Option 2: application.yml**
```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          github:
            client-id: your-github-client-id
            client-secret: your-github-client-secret
```

### Step 3: Test

1. Start the application
2. Navigate to: `http://localhost:8080/oauth2/authorization/github`
3. You should be redirected to GitHub login

---

## 🔧 Troubleshooting

### Email Not Sending

1. **Check JavaMailSender is configured**:
   - Look for log: `"CRITICAL: JavaMailSender is not configured"`
   - Verify `spring.mail.*` properties are set

2. **Gmail App Password**:
   - Must use App Password, not regular password
   - App Password is 16 characters (no spaces)

3. **Check logs**:
   - Look for: `"Email sent successfully to: {email}"`
   - If error: `"Failed to send email"`, check SMTP settings

### OAuth Not Working

1. **Check redirect URI matches exactly**:
   - Must match exactly what's configured in OAuth provider
   - Check for trailing slashes, http vs https

2. **Verify client ID and secret**:
   - Check environment variables are set
   - Verify no typos in credentials

3. **Check OAuth provider logs**:
   - Google: Check OAuth consent screen is configured
   - GitHub: Verify callback URL is correct

4. **Frontend URL**:
   - Ensure `frontend.url` in `application.yml` matches your frontend
   - Default: `http://localhost:3000`

---

## ✅ Verification

### Email Service
- ✅ Forgot password sends email with verification code
- ✅ Registration sends verification code
- ✅ Check application logs for email sending status

### OAuth Service
- ✅ Google login redirects to Google
- ✅ GitHub login redirects to GitHub
- ✅ After login, redirects back to frontend with token
- ✅ User is created/linked in database

---

## 🚀 Production Checklist

- [ ] Use environment variables for all secrets
- [ ] Configure production redirect URIs
- [ ] Use production email service (SendGrid, AWS SES, etc.)
- [ ] Enable HTTPS for OAuth callbacks
- [ ] Set up monitoring for email delivery
- [ ] Configure OAuth consent screen (Google)
- [ ] Test OAuth flow end-to-end

---

## 📝 Notes

- **Email**: Verification codes are valid for 10 minutes
- **OAuth**: Users are automatically created on first OAuth login
- **Security**: Never commit OAuth secrets or email passwords to git
- **Development**: Email codes are printed to console if email service is not configured

