# OAuth Redirect to Home Page - Fix Guide

## 🔴 Problem
After clicking Google sign-in and selecting email, user is redirected to home page instead of:
- Dashboard (if email is registered)
- Registration page (if email not registered)

## 🔍 Root Cause Analysis

The console warnings (`Self-XSS`) are **just browser security warnings** - ignore them. They don't affect functionality.

The real issue is likely:
1. **Frontend URL mismatch** - Backend redirecting to wrong URL
2. **Callback page not receiving parameters** - Token/roles missing
3. **Error in callback page** - Causing fallback to home

## ✅ Solution Steps

### Step 1: Verify Frontend is Running
Make sure your frontend is running on `http://localhost:3000`:
```bash
cd frontend
npm start
```

### Step 2: Check Backend Logs
After clicking Google sign-in, check Spring Boot console for:
- `OAuth2 authentication success - Provider: GOOGLE, Email: ...`
- `OAuth2 processing result - Has token: ...`
- `Redirecting to callback page: ...`

### Step 3: Check Browser Console
Open browser DevTools (F12) and check Console tab for:
- `OAuth2CallbackPage - URL params: ...`
- Any error messages

### Step 4: Verify Redirect URL
The backend should redirect to:
- **If registered**: `http://localhost:3000/auth/oauth2/callback?token=...&roles=...`
- **If not registered**: `http://localhost:3000/auth/oauth2/complete-registration?userId=...&email=...`

## 🔧 Debugging Added

I've added debug logging to:
1. **Backend** (`OAuth2SuccessHandler.java`):
   - Logs OAuth authentication attempt
   - Logs processing result (has token, has roles)
   - Logs redirect URLs

2. **Frontend** (`OAuth2CallbackPage.jsx`):
   - Logs URL parameters received
   - Logs redirect decisions
   - Better error handling

## 📋 What to Check

1. **Is frontend running?**
   - Check if `http://localhost:3000` is accessible

2. **Check Spring Boot console** after OAuth:
   - Look for redirect logs
   - Check if there are any errors

3. **Check browser console**:
   - Look for OAuth callback logs
   - Check for any JavaScript errors

4. **Check network tab**:
   - See if the redirect is happening
   - Check the final URL after OAuth

## 🚨 Common Issues

1. **Frontend not running**:
   - Backend redirects to `http://localhost:3000` but frontend is down
   - **Fix**: Start frontend with `npm start`

2. **Wrong frontend URL**:
   - Backend configured with wrong URL
   - **Fix**: Check `application.yml` has `frontend.url: http://localhost:3000`

3. **CORS issues**:
   - Frontend can't receive redirect
   - **Fix**: Check CORS configuration

4. **Token not in URL**:
   - Backend not passing token correctly
   - **Fix**: Check backend logs for redirect URL

## 🎯 Next Steps

1. **Try OAuth login again**
2. **Check both consoles** (Spring Boot + Browser)
3. **Share the logs** so I can identify the exact issue

The debug logging will show exactly where the flow is breaking!

