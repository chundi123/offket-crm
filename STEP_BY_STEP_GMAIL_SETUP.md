# 📧 Step-by-Step Gmail App Password Setup

## ⚠️ Important: I Cannot Access Your Account

For your security, I cannot access your Google account or use your password. But I'll guide you through every step!

---

## 🎯 Two Options

### Option 1: Enable 2-Step Verification (Recommended - 5 minutes)

This is the proper way and adds security to your account.

### Option 2: Use application.yml Directly (Quick - No 2-Step needed)

Skip App Password and configure email directly in the config file.

---

## ✅ Option 1: Step-by-Step Guide (Enable 2-Step Verification)

### Step 1: Open Security Settings
1. Click this link: **https://myaccount.google.com/security**
2. Sign in with: **chandramohan4854@gmail.com**

### Step 2: Find 2-Step Verification
1. Scroll down the page
2. Look for a section called **"2-Step Verification"**
3. You'll see it says "Off" or "Not turned on"
4. Click on **"2-Step Verification"**

### Step 3: Turn On 2-Step Verification
1. Click **"Get Started"** or **"Turn On"** button
2. Enter your Google password to confirm
3. Click **"Next"**

### Step 4: Add Your Phone Number
1. Select your country (India)
2. Enter your phone number
3. Choose verification method:
   - **Text message (SMS)** - Easiest option
   - **Phone call** - Alternative
4. Click **"Next"**

### Step 5: Verify Your Phone
1. Google will send a code to your phone
2. Enter the 6-digit code in the website
3. Click **"Next"**
4. Click **"Turn On"** to confirm

### Step 6: Get App Password
1. After 2-Step is enabled, go to: **https://myaccount.google.com/apppasswords**
2. You should now see the App Passwords page (not the error!)
3. Click **"Select app"** dropdown → Choose **"Mail"**
4. Click **"Select device"** dropdown → Choose **"Other (Custom name)"**
5. Type: **CRM System**
6. Click **"Generate"**
7. **Copy the 16-character password** (looks like: `abcd efgh ijkl mnop`)

### Step 7: Enter in PowerShell
1. Go back to your PowerShell window
2. When it asks for password, paste the password
3. **Remove all spaces** (if it shows `abcd efgh`, type `abcdefgh`)
4. Press Enter

---

## ✅ Option 2: Quick Setup (No 2-Step Verification Needed)

If you don't want to enable 2-Step Verification, we can configure email directly in the config file.

### Step 1: Edit application.yml

I'll update the file for you with your email. You just need to add your regular Gmail password.

**Note:** This is less secure but works without 2-Step Verification.

---

## 🎯 Which Option Do You Prefer?

**Option 1** (Recommended):
- More secure
- Takes 5 minutes
- Requires 2-Step Verification
- Uses App Password

**Option 2** (Quick):
- Less secure
- Takes 1 minute
- No 2-Step needed
- Uses regular password

---

## 💡 My Recommendation

I recommend **Option 1** because:
- It's more secure
- App Passwords are safer than regular passwords
- It's a one-time setup
- It protects your account better

But if you want to skip it, I can help with Option 2!

---

**Which option would you like? I'll guide you through whichever you choose!** 🚀

