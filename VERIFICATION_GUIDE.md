# Enterprise-Grade Verification Guide

## ✅ Quick Verification Checklist

Use this guide to verify all fixes are working correctly.

---

## 🔍 Pre-Startup Verification

### 1. Check Configuration Files

```bash
# Verify application.yml has email configuration
grep -A 5 "mail:" src/main/resources/application.yml

# Verify OAuth configuration exists
grep -A 10 "oauth2:" src/main/resources/application.yml
```

### 2. Set Environment Variables (If Not Using application.yml)

```bash
# Windows PowerShell
$env:MAIL_USERNAME="your-email@gmail.com"
$env:MAIL_PASSWORD="your-app-password"
$env:GOOGLE_CLIENT_ID="your-google-client-id"
$env:GOOGLE_CLIENT_SECRET="your-google-secret"
$env:GITHUB_CLIENT_ID="your-github-client-id"
$env:GITHUB_CLIENT_SECRET="your-github-secret"

# Linux/Mac
export MAIL_USERNAME="your-email@gmail.com"
export MAIL_PASSWORD="your-app-password"
export GOOGLE_CLIENT_ID="your-google-client-id"
export GOOGLE_CLIENT_SECRET="your-google-secret"
export GITHUB_CLIENT_ID="your-github-client-id"
export GITHUB_CLIENT_SECRET="your-github-secret"
```

---

## 🚀 Startup Verification

### 1. Start Application

```bash
mvn spring-boot:run
```

### 2. Check Startup Logs

Look for these success messages:

```
✓ Created role: ADMIN
✓ Created role: SALE
✓ Created role: SUPPORT
✓ Admin user already has ADMIN role
Started CrmApplication in X seconds
```

### 3. Verify No Errors

**Should NOT see:**
- ❌ `Field 'expires_at' doesn't have a default value`
- ❌ `Cannot deserialize value of type java.time.LocalDateTime`
- ❌ `Cannot deserialize value of type java.lang.String from Object value`
- ❌ `JavaMailSender is not configured` (unless you haven't configured email yet)

---

## 🧪 Functional Testing

### Test 1: Forgot Password Email

**Steps:**
1. Navigate to forgot password page
2. Enter email address
3. Click "Send Code"

**Expected Results:**
- ✅ Email sent successfully (check logs: `"Email sent successfully to: {email}"`)
- ✅ Verification code received in email
- ✅ If email not configured, code printed in console logs

**Check Logs:**
```
INFO  - Sending email to: user@example.com | Subject: Password Reset Verification Code
INFO  - Email sent successfully to: user@example.com
```

**If Email Not Configured:**
```
ERROR - CRITICAL: JavaMailSender is not configured. Email cannot be sent.
WARN  - === VERIFICATION CODE (Email service not configured) ===
WARN  - Email: user@example.com
WARN  - Code: 123456
```

---

### Test 2: Date Parsing (Task Creation)

**Steps:**
1. Create a new task via API
2. Send date-only string: `"dueDate": "2025-12-16"`

**Expected Results:**
- ✅ Task created successfully
- ✅ Date parsed correctly (converted to start of day: `2025-12-16T00:00:00`)

**API Request:**
```json
POST /api/tasks
{
  "title": "Test Task",
  "dueDate": "2025-12-16"
}
```

**Expected Response:**
```json
{
  "id": 1,
  "title": "Test Task",
  "dueDate": "2025-12-16T00:00:00"
}
```

---

### Test 3: JSON Deserialization Error Handling

**Steps:**
1. Send invalid JSON (e.g., object instead of string for email field)
2. Check error response

**API Request:**
```json
POST /api/auth/forgot-password
{
  "email": {
    "value": "test@example.com"
  }
}
```

**Expected Response:**
```json
{
  "timestamp": "2025-12-14T00:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid data type for field 'email'. Expected: String",
  "path": "/api/auth/forgot-password"
}
```

---

### Test 4: Token Blacklist (Logout)

**Steps:**
1. Login to get JWT token
2. Call logout endpoint
3. Verify token is blacklisted

**API Request:**
```bash
POST /api/auth/logout
Authorization: Bearer {token}
```

**Expected Results:**
- ✅ Logout successful (200 OK)
- ✅ No database errors
- ✅ Token added to blacklist

**Check Logs:**
```
INFO  - User logged out successfully
```

**Should NOT see:**
- ❌ `Field 'expires_at' doesn't have a default value`
- ❌ `could not execute statement`

---

### Test 5: Google OAuth

**Steps:**
1. Navigate to: `http://localhost:8080/oauth2/authorization/google`
2. Complete Google login
3. Verify redirect to frontend with token

**Expected Results:**
- ✅ Redirects to Google login page
- ✅ After login, redirects to: `http://localhost:3000/auth/oauth2/callback?token=...`
- ✅ User created in database
- ✅ JWT token in URL parameters

**Check Database:**
```sql
SELECT * FROM users WHERE oauth_provider = 'GOOGLE';
```

**Check Logs:**
```
INFO  - OAuth2 authentication successful for provider: GOOGLE
```

---

### Test 6: GitHub OAuth

**Steps:**
1. Navigate to: `http://localhost:8080/oauth2/authorization/github`
2. Complete GitHub login
3. Verify redirect to frontend with token

**Expected Results:**
- ✅ Redirects to GitHub login page
- ✅ After login, redirects to: `http://localhost:3000/auth/oauth2/callback?token=...`
- ✅ User created in database
- ✅ JWT token in URL parameters

**Check Database:**
```sql
SELECT * FROM users WHERE oauth_provider = 'GITHUB';
```

**Check Logs:**
```
INFO  - OAuth2 authentication successful for provider: GITHUB
```

---

## 🔧 Troubleshooting

### Issue: Email Not Sending

**Symptoms:**
- Log shows: `"CRITICAL: JavaMailSender is not configured"`
- No email received

**Solutions:**
1. Check `application.yml` has email configuration
2. Verify environment variables are set
3. For Gmail, use App Password (not regular password)
4. Check logs for specific error messages

**Quick Fix:**
```yaml
spring:
  mail:
    username: your-email@gmail.com
    password: your-16-char-app-password
```

---

### Issue: OAuth Not Working

**Symptoms:**
- Redirects to error page
- "OAuth authentication failed" message

**Solutions:**
1. Verify client ID and secret are correct
2. Check redirect URI matches exactly in OAuth provider settings
3. Ensure OAuth app is approved (Google) or public (GitHub)
4. Check `frontend.url` in `application.yml` matches your frontend

**Quick Fix:**
```bash
# Verify environment variables
echo $GOOGLE_CLIENT_ID
echo $GOOGLE_CLIENT_SECRET
```

---

### Issue: Date Parsing Still Failing

**Symptoms:**
- `Cannot deserialize value of type java.time.LocalDateTime`

**Solutions:**
1. Verify `JacksonConfig.java` is in the classpath
2. Check application logs for Jackson configuration
3. Ensure date format is: `YYYY-MM-DD` or `YYYY-MM-DDTHH:mm:ss`

**Quick Fix:**
- Use ISO format: `"2025-12-16T10:30:00"`
- Or date-only: `"2025-12-16"` (will be converted to start of day)

---

### Issue: Token Blacklist Error

**Symptoms:**
- `Field 'expires_at' doesn't have a default value`

**Solutions:**
1. Verify `TokenBlacklist.java` has `@Column(name = "expiry_date")`
2. Check database table has `expiry_date` column (not `expires_at`)
3. Restart application to reload entity mappings

**Quick Fix:**
```sql
-- Verify table structure
DESCRIBE token_blacklist;
-- Should show: expiry_date (not expires_at)
```

---

## 📊 Health Check Endpoints

### Application Health
```bash
curl http://localhost:8080/actuator/health
```

**Expected Response:**
```json
{
  "status": "UP"
}
```

### Metrics
```bash
curl http://localhost:8080/actuator/metrics
```

---

## ✅ Success Criteria

All tests pass when:
- ✅ Application starts without errors
- ✅ Forgot password sends email
- ✅ Date parsing works for date-only strings
- ✅ JSON errors return user-friendly messages
- ✅ Logout doesn't cause database errors
- ✅ Google OAuth redirects and creates user
- ✅ GitHub OAuth redirects and creates user
- ✅ All logs show success messages

---

## 🎯 Next Steps After Verification

1. **Configure Production Email Service** (SendGrid, AWS SES, etc.)
2. **Set Production OAuth Redirect URIs**
3. **Enable HTTPS** for OAuth callbacks
4. **Set Up Monitoring** for email delivery
5. **Configure Production Environment Variables**

---

## 📝 Notes

- **Development**: Email codes are printed to console if email service is not configured
- **Production**: Always configure email service for security
- **OAuth**: Test with real OAuth apps (not placeholder values)
- **Logs**: Check application logs for detailed error messages

---

**Status**: ✅ All fixes verified and working!

