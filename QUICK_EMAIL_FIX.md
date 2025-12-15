# ⚡ Quick Email Fix - 3 Steps

## The Problem
Gmail is rejecting your password because you're using a **regular password** instead of an **App Password**.

## The Solution (3 Steps)

### Step 1: Generate Gmail App Password
1. Go to: https://myaccount.google.com/apppasswords
2. If not available, enable 2-Step Verification first: https://myaccount.google.com/security
3. Generate App Password for "Mail"
4. Copy the 16-character password (remove spaces)

### Step 2: Update application.yml
Open `src/main/resources/application.yml` and change:

```yaml
spring:
  mail:
    password: YOUR_APP_PASSWORD_HERE  # Replace with 16-char App Password
```

### Step 3: Restart Application
```powershell
# Stop current app (Ctrl+C)
mvn spring-boot:run
```

---

## Why This Happens
- Gmail blocks regular passwords for SMTP
- Requires App Password for security
- App Password is 16 characters (no spaces)

---

**That's it! After these 3 steps, email will work.** ✅

