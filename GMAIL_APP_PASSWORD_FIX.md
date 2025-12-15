# 🔐 Gmail Authentication Error - Quick Fix

## ❌ Current Error
```
Authentication failed
535-5.7.8 Username and Password not accepted
```

## 🔍 Root Cause
Gmail **requires an App Password** for SMTP authentication. You cannot use your regular Gmail password.

The password `macharla123456` in your `application.yml` is being rejected because it's not an App Password.

---

## ✅ Solution: Generate Gmail App Password

### Step 1: Enable 2-Step Verification (If Not Already Enabled)

1. Go to: https://myaccount.google.com/security
2. Find **"2-Step Verification"**
3. Click **"Get started"** and follow the prompts
4. You'll need to verify with your phone

### Step 2: Generate App Password

1. Go to: https://myaccount.google.com/apppasswords
   - Or: Google Account → Security → 2-Step Verification → App passwords

2. **Select app**: Choose "Mail"
3. **Select device**: Choose "Other (Custom name)"
4. **Enter name**: "CRM Application" (or any name)
5. Click **"Generate"**

6. **Copy the 16-character password** (looks like: `abcd efgh ijkl mnop`)
   - Remove spaces: `abcdefghijklmnop`

### Step 3: Update application.yml

Edit `src/main/resources/application.yml`:

```yaml
spring:
  mail:
    host: smtp.gmail.com
    port: 587
    username: chandramohan4854@gmail.com
    password: YOUR_16_CHARACTER_APP_PASSWORD_HERE  # ← Replace with App Password
```

**Important:** 
- Use the **16-character App Password** (no spaces)
- **NOT** your regular Gmail password

### Step 4: Restart Application

After updating the password, restart your Spring Boot application.

---

## 🚨 If App Passwords Option is Not Available

If you see "The setting that you are looking for is not available for your account":

### Option A: Enable 2-Step Verification First
1. Go to: https://myaccount.google.com/security
2. Enable **"2-Step Verification"**
3. Wait 5-10 minutes
4. Then try App Passwords again

### Option B: Use OAuth2 (Advanced)
For production, consider using OAuth2 instead of App Passwords.

---

## ✅ Verification

After updating with App Password:

1. Restart application
2. Test forgot password
3. Check logs - should see: `Email sent successfully`
4. Check Gmail inbox for verification code

---

## 📝 Quick Reference

**Current (Wrong):**
```yaml
password: macharla123456  # ❌ Regular password - won't work
```

**Correct:**
```yaml
password: abcdefghijklmnop  # ✅ 16-character App Password
```

---

**After generating App Password and updating `application.yml`, restart the application!** 🚀

