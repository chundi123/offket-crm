# 📸 Step-by-Step: Generate Gmail App Password (With Screenshots Guide)

## ⚠️ Important
I cannot access your Google account. You need to do this yourself, but I'll guide you through every step.

---

## Step 1: Enable 2-Step Verification (If Not Already Enabled)

### 1.1 Go to Google Account Security
- Open your browser
- Go to: **https://myaccount.google.com/security**
- Sign in with: `chandramohan4854@gmail.com`

### 1.2 Find "2-Step Verification"
- Scroll down to find **"2-Step Verification"**
- If it says **"Off"** → Click it and enable it
- If it says **"On"** → Skip to Step 2

### 1.3 Enable 2-Step Verification
- Click **"Get started"**
- Follow the prompts:
  - Enter your phone number
  - Verify with code sent to phone
  - Click **"Turn on"**

**Wait 2-3 minutes after enabling before proceeding to Step 2.**

---

## Step 2: Generate App Password

### 2.1 Go to App Passwords Page
- Go to: **https://myaccount.google.com/apppasswords**
- Or: Google Account → Security → 2-Step Verification → App passwords

### 2.2 Select App and Device
- **Select app**: Click dropdown → Choose **"Mail"**
- **Select device**: Click dropdown → Choose **"Other (Custom name)"**
- **Enter name**: Type `CRM Application` (or any name you want)
- Click **"Generate"**

### 2.3 Copy the Password
- You'll see a **16-character password** like: `abcd efgh ijkl mnop`
- **IMPORTANT**: Copy it exactly, but **remove all spaces**
- Example: `abcd efgh ijkl mnop` → `abcdefghijklmnop`
- Click **"Done"**

---

## Step 3: Update application.yml

### 3.1 Open the File
- Open: `src/main/resources/application.yml`
- Find line 54: `password: ${MAIL_PASSWORD:macharla123456}`

### 3.2 Replace the Password
Change:
```yaml
password: ${MAIL_PASSWORD:macharla123456}
```

To:
```yaml
password: ${MAIL_PASSWORD:YOUR_16_CHAR_APP_PASSWORD_HERE}
```

**Replace `YOUR_16_CHAR_APP_PASSWORD_HERE` with your actual App Password (no spaces)**

### 3.3 Save the File
- Save the file (Ctrl+S)

---

## Step 4: Restart Application

### 4.1 Stop Current Application
- In terminal, press **Ctrl+C** to stop

### 4.2 Restart Application
```powershell
mvn spring-boot:run
```

---

## ✅ Verification

After restart:
1. Go to: http://localhost:8080/forgot-password
2. Enter: `chandramohan4854@gmail.com`
3. Check logs - should see: `Email sent successfully`
4. Check your Gmail inbox for verification code

---

## 🆘 Troubleshooting

### Problem: "The setting that you are looking for is not available"
**Solution**: Enable 2-Step Verification first (Step 1), wait 2-3 minutes, then try again.

### Problem: Still getting authentication error
**Solution**: 
- Make sure you removed all spaces from App Password
- Make sure you saved the file
- Make sure you restarted the application

### Problem: Can't find App Passwords option
**Solution**: 
- Make sure 2-Step Verification is ON
- Wait 5-10 minutes after enabling
- Try refreshing the page

---

## 📝 Quick Checklist

- [ ] Enabled 2-Step Verification
- [ ] Generated App Password
- [ ] Copied 16-character password (no spaces)
- [ ] Updated `application.yml` with App Password
- [ ] Saved the file
- [ ] Restarted application
- [ ] Tested forgot password
- [ ] Received email in inbox

---

**You can do this! It takes about 5 minutes.** ⏱️

