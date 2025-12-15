# Frontend Testing & Integration Guide

## ✅ Current Status

### Backend
- ✅ Running on: http://localhost:8080
- ✅ Database: Connected to `crm_db`
- ✅ JPA EntityManager: Initialized successfully

### Frontend
- ✅ Running on: http://localhost:3000
- ✅ API Proxy: Configured to http://localhost:8080
- ✅ Dependencies: Installed

---

## 🧪 Testing Checklist

### 1. **Access Frontend**
- Open browser: http://localhost:3000
- You should see the CRM homepage/login page

### 2. **Test Authentication Module**

#### A. User Registration
1. Navigate to registration page
2. Fill in:
   - Username: `testuser`
   - Email: `test@example.com`
   - Password: `Test123!@#`
   - Role: Select a role (Sales/Support/User)
3. Click "Register"
4. **Verify in Database:**
   ```sql
   SELECT * FROM users WHERE email = 'test@example.com';
   ```
   - Should see new user record
   - Password should be hashed (not plain text)

#### B. User Login
1. Navigate to login page
2. Enter credentials:
   - Email: `admin@offket.com` (default admin)
   - Password: `admin123`
3. Click "Login"
4. **Verify:**
   - Should redirect to dashboard
   - JWT token should be stored in localStorage
   - Check browser DevTools → Application → Local Storage

### 3. **Test Lead Management Module**

#### A. Create a Lead
1. Navigate to Leads page
2. Click "Create New Lead"
3. Fill in:
   - Title: "Test Lead"
   - Source: Select a source
   - Amount: 50000
   - Status: New
4. Click "Save"
5. **Verify in Database:**
   ```sql
   SELECT * FROM leads ORDER BY id DESC LIMIT 1;
   ```
   - Should see new lead record
   - `created_by_id` should match logged-in user ID

#### B. View Leads List
1. Navigate to Leads list page
2. **Verify:**
   - Should display all leads
   - Data should load from backend API
   - Check browser DevTools → Network tab → Look for `/api/leads` request

#### C. Update Lead
1. Click on a lead to edit
2. Change status or amount
3. Click "Save"
4. **Verify in Database:**
   ```sql
   SELECT * FROM leads WHERE id = <lead_id>;
   ```
   - Changes should be reflected in database

### 4. **Test Contact Management Module**

#### A. Create Contact
1. Navigate to Contacts page
2. Click "Add Contact"
3. Fill in:
   - Name: "John Doe"
   - Email: "john@example.com"
   - Phone: "1234567890"
   - Company: "Test Company"
4. Click "Save"
5. **Verify in Database:**
   ```sql
   SELECT * FROM contacts ORDER BY id DESC LIMIT 1;
   ```
   - Should see new contact record

### 5. **Test Deal Management Module**

#### A. Create Deal
1. Navigate to Deals page
2. Click "Create Deal"
3. Fill in:
   - Title: "Test Deal"
   - Amount: 100000
   - Stage: Select a pipeline stage
4. Click "Save"
5. **Verify in Database:**
   ```sql
   SELECT * FROM deals ORDER BY id DESC LIMIT 1;
   ```
   - Should see new deal record

### 6. **Test Task Management Module**

#### A. Create Task
1. Navigate to Tasks page
2. Click "Create Task"
3. Fill in:
   - Title: "Test Task"
   - Description: "This is a test task"
   - Due Date: Select a future date
   - Assign To: Select a user
4. Click "Save"
5. **Verify in Database:**
   ```sql
   SELECT * FROM tasks ORDER BY id DESC LIMIT 1;
   ```
   - Should see new task record

### 7. **Test Ticket Management Module**

#### A. Create Ticket
1. Navigate to Tickets page
2. Click "Create Ticket"
3. Fill in:
   - Subject: "Test Ticket"
   - Description: "This is a test ticket"
   - Priority: High
   - Assign To: Select a user
4. Click "Save"
5. **Verify in Database:**
   ```sql
   SELECT * FROM tickets ORDER BY id DESC LIMIT 1;
   ```
   - Should see new ticket record

---

## 🔍 Backend-Frontend Integration Verification

### Check API Calls in Browser DevTools

1. **Open Browser DevTools** (F12)
2. **Go to Network Tab**
3. **Perform actions in frontend** (login, create lead, etc.)
4. **Verify:**
   - API calls are going to `http://localhost:8080/api/...`
   - Requests have proper headers (Content-Type: application/json)
   - Responses return 200 OK status
   - Response data is in JSON format

### Check Console for Errors

1. **Open Browser DevTools** (F12)
2. **Go to Console Tab**
3. **Look for:**
   - ❌ Red errors (CORS, 404, 500, etc.)
   - ⚠️ Yellow warnings
   - ✅ Successful API calls logged

### Common Issues & Solutions

#### Issue: CORS Error
**Error:** `Access to XMLHttpRequest at 'http://localhost:8080/api/...' from origin 'http://localhost:3000' has been blocked by CORS policy`

**Solution:** Check backend CORS configuration in `SecurityConfig.java`

#### Issue: 404 Not Found
**Error:** `GET http://localhost:8080/api/leads 404 (Not Found)`

**Solution:** 
- Verify backend is running on port 8080
- Check API endpoint path matches backend controller

#### Issue: 401 Unauthorized
**Error:** `401 Unauthorized`

**Solution:**
- Check if JWT token is being sent in request headers
- Verify token is valid and not expired
- Try logging in again

---

## 📊 Database Verification Queries

Run these in MySQL Workbench to verify data is being stored:

```sql
USE crm_db;

-- Check all users
SELECT id, username, email, active, created_at FROM users;

-- Check all leads
SELECT id, title, status, amount_estimate, created_by_id, created_at FROM leads;

-- Check all contacts
SELECT id, name, email, phone, company, created_at FROM contacts;

-- Check all deals
SELECT id, title, amount, status, created_at FROM deals;

-- Check all tasks
SELECT id, title, status, due_date, assigned_to_id, created_at FROM tasks;

-- Check all tickets
SELECT id, subject, status, priority, assigned_to_id, created_at FROM tickets;

-- Check recent audit logs
SELECT id, action, entity_type, entity_id, user_id, created_at 
FROM audit_logs 
ORDER BY created_at DESC 
LIMIT 10;
```

---

## 🎯 Quick Test Flow

1. **Open Frontend:** http://localhost:3000
2. **Login:** Use `admin@offket.com` / `admin123`
3. **Create a Lead:** Fill form and save
4. **Check Database:** Run SQL query to verify lead was saved
5. **Check Network Tab:** Verify API call was made successfully
6. **Update Lead:** Edit the lead and save
7. **Check Database:** Verify changes were saved

---

## ✅ Success Indicators

- ✅ Frontend loads without errors
- ✅ Login works and redirects to dashboard
- ✅ API calls show in Network tab with 200 status
- ✅ Data appears in frontend after creation
- ✅ Data persists in database after page refresh
- ✅ No CORS errors in console
- ✅ JWT token is stored and sent with requests

---

## 🐛 Troubleshooting

### Frontend not loading?
- Check if frontend is running: `netstat -ano | findstr :3000`
- Check console for errors
- Verify dependencies: `cd frontend && npm install`

### Backend not responding?
- Check if backend is running: `netstat -ano | findstr :8080`
- Check backend logs for errors
- Verify database connection

### Data not saving?
- Check browser console for API errors
- Check backend logs for exceptions
- Verify database connection
- Check foreign key constraints

---

## 📝 Notes

- Default admin user: `admin@offket.com` / `admin123`
- Frontend runs on port 3000
- Backend runs on port 8080
- Database: `crm_db` on MySQL
- All API calls go through `/api` proxy to backend

