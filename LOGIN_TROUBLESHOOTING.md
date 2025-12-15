# Login Error Troubleshooting Guide

## 🔴 Current Error

**Error:** `POST http://localhost:3000/api/auth/login 500 (Internal Server Error)`

**User attempting login:** `naveen@crm.com`

---

## ✅ Solution

### Option 1: Use Default Admin Credentials (Recommended)

The default admin user is automatically created when the application starts:

**Email:** `admin@offket.com`  
**Password:** `admin123`

**Steps:**
1. Go to http://localhost:3000
2. Click "Login" or "Sign In"
3. Enter:
   - Email: `admin@offket.com`
   - Password: `admin123`
4. Click "Login"

This should work immediately!

---

### Option 2: Register a New User

If you want to create `naveen@crm.com`:

1. Go to http://localhost:3000
2. Click "Register" or "Sign Up"
3. Fill in the registration form:
   - Username: `naveen`
   - Email: `naveen@crm.com`
   - Password: `naveen@123`
   - Role: Select a role (Sales/Support/User)
4. Click "Register"
5. After registration, you'll be automatically logged in

---

### Option 3: Check if User Exists in Database

Run this in MySQL Workbench:

```sql
USE crm_db;

-- Check all users
SELECT id, username, email, active, created_at FROM users;

-- Check if naveen@crm.com exists
SELECT * FROM users WHERE email = 'naveen@crm.com';
```

If the user doesn't exist, you need to either:
- Register through the UI (Option 2)
- Or use the default admin (Option 1)

---

## 🔍 Why the Error Occurred

The 500 error happens because:
1. The user `naveen@crm.com` doesn't exist in the database
2. Spring Security tries to authenticate but can't find the user
3. This causes an exception that results in a 500 error

**Note:** The error handling has been improved to return a proper 401 (Unauthorized) instead of 500 for invalid credentials.

---

## ✅ Verification Steps

After logging in with admin credentials:

1. **Check Browser Console:**
   - Open DevTools (F12)
   - Go to Console tab
   - Should see no red errors
   - Should see successful login message

2. **Check Network Tab:**
   - Go to Network tab
   - Look for `/api/auth/login` request
   - Status should be **200 OK** (green)
   - Response should contain `token` and `refreshToken`

3. **Check Application:**
   - Should redirect to dashboard
   - Should see user menu/profile
   - Should be able to navigate to different modules

---

## 🎯 Next Steps After Login

Once logged in, test these modules:

1. **Leads Module:**
   - Navigate to Leads
   - Create a new lead
   - Verify it appears in the list
   - Check database: `SELECT * FROM leads;`

2. **Contacts Module:**
   - Navigate to Contacts
   - Add a new contact
   - Verify it's saved
   - Check database: `SELECT * FROM contacts;`

3. **Deals Module:**
   - Navigate to Deals
   - Create a new deal
   - Verify it's saved
   - Check database: `SELECT * FROM deals;`

---

## 📝 Default Users

The application automatically creates these on startup:

| Email | Password | Role |
|-------|----------|------|
| admin@offket.com | admin123 | ADMIN |

**Note:** Only the admin user is created automatically. Other users must be registered through the UI.

---

## 🐛 If Login Still Fails

1. **Check Backend Logs:**
   - Look at the Spring Boot console
   - Check for any exceptions or errors
   - Look for authentication-related errors

2. **Check Database Connection:**
   ```sql
   USE crm_db;
   SELECT COUNT(*) FROM users;
   ```
   Should return at least 1 (the admin user)

3. **Verify Roles Exist:**
   ```sql
   SELECT * FROM roles;
   ```
   Should show: ADMIN, SALE, SUPPORT

4. **Check JWT Configuration:**
   - Verify `jwt.secret` is set in `application.yml`
   - Should be: `offketcrm2025securekey!@#1234567890`

---

## ✅ Success Indicators

You'll know login is working when:
- ✅ No 500 errors in console
- ✅ Status 200 in Network tab
- ✅ Token received in response
- ✅ Redirected to dashboard
- ✅ Can access protected routes

---

**Try logging in with `admin@offket.com` / `admin123` first!**

