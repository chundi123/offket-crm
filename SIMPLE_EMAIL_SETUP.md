# ✅ Email Configuration - Almost Done!

## What I Did For You

I've already configured your email address (`chandramohan4854@gmail.com`) in the config file!

---

## 🎯 What You Need to Do (Just 1 Step!)

### Step 1: Add Your Gmail Password

1. Open this file: `src/main/resources/application.yml`
2. Find this line (around line 54):
   ```yaml
   password: ${MAIL_PASSWORD:YOUR_GMAIL_PASSWORD_HERE}
   ```
3. Replace `YOUR_GMAIL_PASSWORD_HERE` with your actual Gmail password
4. Save the file

**Example:**
```yaml
password: ${MAIL_PASSWORD:your-actual-password}
```

---

## ⚠️ Important Security Note

**For Production:** You should use App Password (more secure), but for testing, your regular password will work.

**To use App Password later:**
1. Enable 2-Step Verification
2. Generate App Password
3. Replace the password in application.yml with the App Password

---

## 🚀 After Adding Password

1. **Stop the setup script** (if still running): Press `Ctrl+C` in PowerShell
2. **Start the application:**
   ```powershell
   mvn spring-boot:run
   ```
3. **Test forgot password** to verify email works!

---

## ✅ That's It!

Just add your password to the config file and you're done! 🎉

---

**Need help finding the file?** It's at: `src\main\resources\application.yml`

