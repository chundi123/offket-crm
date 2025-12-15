# 🚀 Quick Setup - Just Follow These Steps!

## ⚡ Super Easy Setup (2 Commands)

### 1️⃣ Run Setup (First Time Only)

Open PowerShell in this folder and run:

```powershell
.\setup-config.ps1
```

**It will ask you:**
- Your Gmail address
- Your Gmail App Password (get it from: https://myaccount.google.com/apppasswords)
- Google OAuth credentials (optional - press Enter to skip)
- GitHub OAuth credentials (optional - press Enter to skip)

**That's it!** Everything is saved automatically.

---

### 2️⃣ Start Application

Run this command:

```powershell
.\start-crm-with-config.ps1
```

The application will start and you're ready to go! 🎉

---

## 📧 Getting Gmail App Password

1. Go to: **https://myaccount.google.com/apppasswords**
2. Sign in
3. Select **"Mail"** → **"Other (Custom name)"**
4. Enter **"CRM System"**
5. Click **"Generate"**
6. Copy the **16-character password** (remove spaces when entering)

---

## ✅ That's All!

After running those 2 commands, your CRM system is ready!

**Test it:**
- Go to: http://localhost:8080
- Try "Forgot Password" to test email
- Try "Login with Google/GitHub" to test OAuth

---

## ❓ Need Help?

- **Detailed guide**: See `EASY_SETUP_WINDOWS.md`
- **Troubleshooting**: Check application logs
- **OAuth setup**: See `OAUTH_EMAIL_SETUP.md`

---

**Status**: ✅ Ready to use!

