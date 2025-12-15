# ⚡ Quick Email Setup (No 2-Step Verification)

## Alternative Method: Configure Email Directly

If you don't want to enable 2-Step Verification, you can configure email directly in the config file.

---

## 🎯 Quick Setup Steps

### Step 1: Stop the Setup Script

In your PowerShell window, press `Ctrl+C` to stop the current script.

### Step 2: Edit application.yml

I'll update the email configuration with your Gmail address. You just need to add your password.

### Step 3: Start Application

Run the application normally - it will use the email from the config file.

---

## ⚠️ Important Notes

**Security Warning:**
- Using regular password is less secure than App Password
- Password will be in the config file (don't commit to git!)
- For production, always use App Password

**But it works!** If you just want to test quickly, this is fine.

---

## 🔧 What I'll Do

1. Update `application.yml` with your email: `chandramohan4854@gmail.com`
2. You add your Gmail password
3. Application will use this configuration

---

**Would you like me to set this up for you?** Just say "yes" and I'll configure it! 🚀

