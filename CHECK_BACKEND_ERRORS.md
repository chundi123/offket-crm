# How to Check Backend Errors

## Step 1: Look at the Spring Boot Terminal Window

When you start the backend, a new PowerShell window opens. Look for:

### ✅ Good Signs (Backend is starting correctly):
- `Starting CrmApplication`
- `Tomcat started on port(s): 8080`
- `Started CrmApplication in X.XXX seconds`

### ❌ Error Signs (Backend has problems):
- Red text with "ERROR"
- "Exception" messages
- "Failed to start" messages
- Database connection errors
- "Bean creation" errors
- "Port already in use" errors

## Step 2: Common Errors and Fixes

### Error: "Port 8080 already in use"
**Fix:** 
```powershell
netstat -ano | findstr :8080
taskkill /PID <PID_NUMBER> /F
```

### Error: "Cannot connect to database"
**Fix:** Make sure MySQL is running and database `crm_db` exists

### Error: "Bean creation failed"
**Fix:** Usually means missing dependency or configuration issue

### Error: "Role not found"
**Fix:** Database roles table is empty - backend should seed them automatically

## Step 3: Share the Errors

**Please copy the ERROR messages from the Spring Boot terminal window and share them with me.**

I need to see the actual error messages to fix them properly.

## Step 4: Quick Test

After backend starts, test:
```
http://localhost:8080/actuator/health
```

Should return: `{"status":"UP"}`

