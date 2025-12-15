# 🎯 Easy Setup Guide for Windows

## Super Simple 3-Step Setup

### Step 1: Run Setup Script

Open PowerShell in the project folder and run:

```powershell
.\setup-config.ps1
```

**What it does:**
- Asks for your Gmail address
- Asks for your Gmail App Password
- Asks for Google OAuth (optional)
- Asks for GitHub OAuth (optional)
- Saves everything automatically

**You'll need:**
- Gmail App Password (get it from: https://myaccount.google.com/apppasswords)

---

### Step 2: Start Application

Run this command:

```powershell
.\start-crm-with-config.ps1
```

**What it does:**
- Loads your configuration
- Checks everything is set up
- Starts the application

---

### Step 3: Test It Works

1. **Test Forgot Password:**
   - Go to: http://localhost:8080
   - Click "Forgot Password"
   - Enter your email
   - Check your email for verification code

2. **Test OAuth (if configured):**
   - Click "Login with Google" or "Login with GitHub"
   - Complete login
   - Should redirect back with token

---

## 📋 Detailed Instructions

### Getting Gmail App Password

1. Go to: https://myaccount.google.com/apppasswords
2. Sign in with your Google account
3. Select **"Mail"** from the app dropdown
4. Select **"Other (Custom name)"** from device dropdown
5. Enter **"CRM System"** as the name
6. Click **"Generate"**
7. **Copy the 16-character password** (it looks like: `abcd efgh ijkl mnop`)
   - **Important**: Remove spaces when entering (just type: `abcdefghijklmnop`)

---

### Getting Google OAuth Credentials (Optional)

1. Go to: https://console.cloud.google.com/
2. Create a new project (or select existing)
3. Go to **APIs & Services** → **Credentials**
4. Click **Create Credentials** → **OAuth 2.0 Client ID**
5. Configure:
   - **Application type**: Web application
   - **Name**: CRM System
   - **Authorized redirect URIs**: 
     - `http://localhost:8080/login/oauth2/code/google`
6. Click **Create**
7. **Copy Client ID and Client Secret**

---

### Getting GitHub OAuth Credentials (Optional)

1. Go to: https://github.com/settings/developers
2. Click **New OAuth App**
3. Fill in:
   - **Application name**: CRM System
   - **Homepage URL**: `http://localhost:3000`
   - **Authorization callback URL**: `http://localhost:8080/login/oauth2/code/github`
4. Click **Register application**
5. **Copy Client ID**
6. Click **Generate a new client secret**
7. **Copy Client Secret**

---

## 🔧 Troubleshooting

### "Script cannot be run" Error

If you get an error about scripts not being allowed:

1. Open PowerShell as Administrator
2. Run:
   ```powershell
   Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
   ```
3. Type `Y` and press Enter
4. Try running the script again

### Email Not Sending

1. Check you used **App Password** (not regular password)
2. App Password should be **16 characters** (no spaces)
3. Check application logs for errors
4. Verify `MAIL_USERNAME` and `MAIL_PASSWORD` are set:
   ```powershell
   echo $env:MAIL_USERNAME
   echo $env:MAIL_PASSWORD
   ```

### OAuth Not Working

1. Verify redirect URI matches exactly (no trailing slashes)
2. Check client ID and secret are correct
3. Ensure OAuth app is approved (Google) or public (GitHub)

---

## 📁 Files Created

After running `setup-config.ps1`, you'll have:

- **`.env`** - Configuration file (contains your credentials)
- Environment variables set permanently

**Important**: The `.env` file contains sensitive information. Don't commit it to git!

---

## ✅ Quick Commands

```powershell
# Setup (first time only)
.\setup-config.ps1

# Start application
.\start-crm-with-config.ps1

# Check configuration
echo $env:MAIL_USERNAME
echo $env:GOOGLE_CLIENT_ID
```

---

## 🎉 That's It!

Once you run `setup-config.ps1` and `start-crm-with-config.ps1`, everything should work!

**Need help?** Check the application logs for any errors.

