# Reset OAuth Client Secret - Step by Step Guide

## 🔴 Problem
Google is rejecting the token exchange with 401 Unauthorized. This means the Client Secret in Google Cloud Console doesn't match what we have in the environment variable.

## ✅ Solution: Reset Client Secret

### Step 1: Go to Google Cloud Console
1. Open: https://console.cloud.google.com/apis/credentials
2. Make sure you're in the correct project: `crm-oauth-481405`

### Step 2: Find Your OAuth Client
1. Look for Client ID: `1008656029900-do480riqjlgs0prfvbt5k7btc5uo37jt.apps.googleusercontent.com`
2. Click on it to open details

### Step 3: Reset the Client Secret
1. In the "Client secrets" section, click **"+ Add secret"** button
2. Google will generate a NEW secret
3. **IMPORTANT**: Copy the secret IMMEDIATELY - you can only see it once!
4. The secret will look like: `GOCSPX-xxxxxxxxxxxxxxxxxxxxxxxxxxxxx`

### Step 4: Update Environment Variable
1. Open PowerShell in your project directory
2. Run this command (replace `YOUR_NEW_SECRET` with the actual secret):

```powershell
[System.Environment]::SetEnvironmentVariable("GOOGLE_CLIENT_SECRET", "YOUR_NEW_SECRET", "User")
```

Or edit `set-oauth-now.ps1` and update the secret, then run:
```powershell
.\set-oauth-now.ps1
```

### Step 5: Verify Environment Variable
```powershell
$env:GOOGLE_CLIENT_SECRET
```

### Step 6: RESTART Spring Boot
**CRITICAL**: Environment variables only load when the app starts!

1. Stop Spring Boot (Ctrl+C)
2. Start it again
3. Check console for:
   ```
   ✅ Google OAuth Client Secret is configured
   Google Client Secret: GOCSPX-... (length: XX)
   ```

### Step 7: Test OAuth Login
1. Go to: http://localhost:3000/login
2. Click "Sign in with Google"
3. It should work now!

## 🔍 Alternative: Check Current Secret

If you want to verify what Spring Boot is reading, check the console logs after restart. The new `OAuth2ConfigLogger` will show:
- Client ID preview and length
- Client Secret preview and length

This helps verify the values are correct.

## ⚠️ Important Notes

1. **You can only see the secret once** when you create it in Google Cloud Console
2. **Old secrets remain valid** until you delete them (you can have multiple secrets)
3. **Restart Spring Boot** after updating environment variables
4. **No trailing spaces** in the secret

## 🐛 If Still Not Working

1. Check the console logs for the secret preview
2. Verify the length matches what you copied
3. Make sure there are no extra spaces
4. Try deleting the old secret in Google Cloud Console (after creating new one)
5. Wait a few minutes for Google's changes to propagate

