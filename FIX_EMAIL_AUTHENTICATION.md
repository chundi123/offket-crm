# 🔧 Fix Email Authentication

## Problem
Email verification codes are not being sent because Gmail is rejecting the App Password.

**Error:** `535-5.7.8 Username and Password not accepted`

## Solution: Get a New Gmail App Password

### Step 1: Enable 2-Step Verification (if not already enabled)
1. Go to: https://myaccount.google.com/security
2. Under "Signing in to Google", click **2-Step Verification**
3. Follow the steps to enable it

### Step 2: Generate App Password
1. Go to: https://myaccount.google.com/apppasswords
2. Select app: **Mail**
3. Select device: **Other (Custom name)** → Enter "CRM Application"
4. Click **Generate**
5. Copy the **16-character password** (no spaces)

### Step 3: Update Configuration
1. Open `src/main/resources/application.yml`
2. Find line 57: `password: ${MAIL_PASSWORD:vkyeieeoneontfpr}`
3. Replace `vkyeieeoneontfpr` with your NEW App Password
4. Save the file
5. **Restart the Spring Boot application**

### Step 4: Verify
1. Try registering a new admin
2. Check your email inbox for the verification code
3. The code should arrive within seconds

## Important Notes
- App Password is **16 characters** with **no spaces**
- App Password is **different** from your regular Gmail password
- If you can't see "App passwords" option, enable 2-Step Verification first
- App Passwords are safer than using your regular password

## After Fixing
- ✅ Verification codes will be sent to email
- ✅ No codes in console logs
- ✅ Registration requires email verification
- ✅ Better error messages if email fails

