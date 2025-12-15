# 🚀 Quick Start Guide - Email & OAuth Configuration

## Step-by-Step Setup Instructions

This guide will help you configure email and OAuth in **5 minutes**.

---

## 📧 Step 1: Configure Email (Required for Forgot Password)

### Option A: Use Setup Script (Recommended)

**Windows:**
```bash
setup-email-oauth.bat
```

**Linux/Mac:**
```bash
chmod +x setup-email-oauth.sh
./setup-email-oauth.sh
```

### Option B: Manual Configuration

#### 1.1 Generate Gmail App Password

1. Go to: https://myaccount.google.com/apppasswords
2. Sign in with your Google account
3. Select **"Mail"** from the app dropdown
4. Select **"Other (Custom name)"** from device dropdown
5. Enter **"CRM System"** as the name
6. Click **"Generate"**
7. **Copy the 16-character password** (it looks like: `abcd efgh ijkl mnop`)

#### 1.2 Set Environment Variables

**Windows (PowerShell):**
```powershell
$env:MAIL_USERNAME="your-email@gmail.com"
$env:MAIL_PASSWORD="your-16-char-app-password"
```

**Windows (Command Prompt):**
```cmd
set MAIL_USERNAME=your-email@gmail.com
set MAIL_PASSWORD=your-16-char-app-password
```

**Linux/Mac:**
```bash
export MAIL_USERNAME="your-email@gmail.com"
export MAIL_PASSWORD="your-16-char-app-password"
```

#### 1.3 Verify Configuration

**Windows:**
```bash
test-configuration.bat
```

**Linux/Mac:**
```bash
chmod +x test-configuration.sh
./test-configuration.sh
```

---

## 🔐 Step 2: Configure Google OAuth (Optional)

### 2.1 Create Google OAuth App

1. Go to: https://console.cloud.google.com/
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
7. Click **Create**
8. **Copy Client ID and Client Secret**

### 2.2 Set Environment Variables

**Windows (PowerShell):**
```powershell
$env:GOOGLE_CLIENT_ID="your-client-id.apps.googleusercontent.com"
$env:GOOGLE_CLIENT_SECRET="your-client-secret"
```

**Linux/Mac:**
```bash
export GOOGLE_CLIENT_ID="your-client-id.apps.googleusercontent.com"
export GOOGLE_CLIENT_SECRET="your-client-secret"
```

---

## 🐙 Step 3: Configure GitHub OAuth (Optional)

### 3.1 Create GitHub OAuth App

1. Go to: https://github.com/settings/developers
2. Click **New OAuth App**
3. Fill in:
   - **Application name**: CRM System
   - **Homepage URL**: `http://localhost:3000` (or your frontend URL)
   - **Authorization callback URL**: 
     - `http://localhost:8080/login/oauth2/code/github` (development)
     - `https://yourdomain.com/login/oauth2/code/github` (production)
4. Click **Register application**
5. **Copy Client ID**
6. Click **Generate a new client secret**
7. **Copy Client Secret**

### 3.2 Set Environment Variables

**Windows (PowerShell):**
```powershell
$env:GITHUB_CLIENT_ID="your-github-client-id"
$env:GITHUB_CLIENT_SECRET="your-github-client-secret"
```

**Linux/Mac:**
```bash
export GITHUB_CLIENT_ID="your-github-client-id"
export GITHUB_CLIENT_SECRET="your-github-client-secret"
```

---

## ✅ Step 4: Verify Configuration

Run the verification script:

**Windows:**
```bash
test-configuration.bat
```

**Linux/Mac:**
```bash
./test-configuration.sh
```

**Expected Output:**
```
✅ All required configurations are set!
Email service: READY
Google OAuth: READY (or NOT CONFIGURED)
GitHub OAuth: READY (or NOT CONFIGURED)
```

---

## 🚀 Step 5: Start Application

```bash
mvn spring-boot:run
```

**Look for these success messages:**
```
✓ Created role: ADMIN
✓ Admin user already has ADMIN role
Started CrmApplication in X seconds
```

---

## 🧪 Step 6: Test the System

### Test 1: Forgot Password Email

1. Navigate to: `http://localhost:8080/api/auth/forgot-password`
2. Send POST request:
   ```json
   {
     "email": "your-test-email@gmail.com"
   }
   ```
3. **Check your email** for verification code
4. **Check application logs** for:
   ```
   INFO - Email sent successfully to: your-test-email@gmail.com
   ```

### Test 2: Google OAuth

1. Navigate to: `http://localhost:8080/oauth2/authorization/google`
2. Complete Google login
3. Should redirect to: `http://localhost:3000/auth/oauth2/callback?token=...`

### Test 3: GitHub OAuth

1. Navigate to: `http://localhost:8080/oauth2/authorization/github`
2. Complete GitHub login
3. Should redirect to: `http://localhost:3000/auth/oauth2/callback?token=...`

---

## 🔧 Troubleshooting

### Email Not Sending?

1. **Check environment variables are set:**
   ```bash
   echo $MAIL_USERNAME  # Linux/Mac
   echo %MAIL_USERNAME%  # Windows
   ```

2. **Verify Gmail App Password:**
   - Must be 16 characters
   - No spaces (remove spaces if copied with spaces)
   - Must be App Password, not regular password

3. **Check application logs:**
   - Look for: `"Email sent successfully"`
   - Or: `"CRITICAL: JavaMailSender is not configured"`

### OAuth Not Working?

1. **Verify redirect URI matches exactly:**
   - Must be: `http://localhost:8080/login/oauth2/code/google`
   - Check for typos, trailing slashes, http vs https

2. **Check client ID and secret:**
   ```bash
   echo $GOOGLE_CLIENT_ID
   echo $GOOGLE_CLIENT_SECRET
   ```

3. **Verify OAuth app is approved:**
   - Google: Check OAuth consent screen
   - GitHub: Check app is public

---

## 📝 Making Environment Variables Permanent

### Windows

**Option 1: System Properties**
1. Right-click **This PC** → **Properties**
2. Click **Advanced system settings**
3. Click **Environment Variables**
4. Add variables under **User variables**

**Option 2: PowerShell (Current User)**
```powershell
[System.Environment]::SetEnvironmentVariable('MAIL_USERNAME', 'your-email@gmail.com', 'User')
[System.Environment]::SetEnvironmentVariable('MAIL_PASSWORD', 'your-password', 'User')
```

### Linux/Mac

Variables are automatically added to your shell config file (`.bashrc`, `.zshrc`, or `.profile`) by the setup script.

To reload:
```bash
source ~/.bashrc  # or ~/.zshrc
```

---

## 🎯 Quick Reference

### Required Variables
- `MAIL_USERNAME` - Your Gmail address
- `MAIL_PASSWORD` - Gmail App Password (16 characters)

### Optional Variables
- `GOOGLE_CLIENT_ID` - Google OAuth Client ID
- `GOOGLE_CLIENT_SECRET` - Google OAuth Client Secret
- `GITHUB_CLIENT_ID` - GitHub OAuth Client ID
- `GITHUB_CLIENT_SECRET` - GitHub OAuth Client Secret

### Useful Commands
```bash
# Verify configuration
./test-configuration.sh  # Linux/Mac
test-configuration.bat    # Windows

# Start application
mvn spring-boot:run

# Check logs for email
tail -f logs/application.log  # Linux/Mac
```

---

## ✅ Success Checklist

- [ ] Gmail App Password generated
- [ ] `MAIL_USERNAME` environment variable set
- [ ] `MAIL_PASSWORD` environment variable set
- [ ] Email test successful (verification code received)
- [ ] Google OAuth configured (optional)
- [ ] GitHub OAuth configured (optional)
- [ ] Application starts without errors
- [ ] All tests pass

---

**Need Help?** See `OAUTH_EMAIL_SETUP.md` for detailed instructions.

