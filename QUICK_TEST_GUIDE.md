# Quick Test Guide - CRM Application

## ✅ Current Status

### Backend (Spring Boot)
- ✅ **Running on:** `http://localhost:8080`
- ✅ **Status:** Started successfully
- ✅ **Database:** Connected to MySQL (crm_db)
- ✅ **CORS:** Configured for `http://localhost:3000`

### Frontend (React + Vite)
- ✅ **Running on:** `http://localhost:3000`
- ✅ **Status:** Running (PID 10704)

### Default Admin User
- **Email:** `admin@offket.com`
- **Password:** `admin123`
- **Role:** ADMIN
- **Auto-created:** Yes (on application startup)

---

## 🧪 Testing Steps

### 1. Test Registration

**URL:** `http://localhost:3000/register`

**Test User:**
- Username: `testuser`
- Email: `test@example.com`
- Password: `Test1234` (must have uppercase, lowercase, number)
- Role: Sales Representative

**Expected Result:**
- ✅ Form validates correctly
- ✅ Success toast appears: "Account created successfully! Welcome, testuser!"
- ✅ Redirects to login page
- ✅ Login page shows: "Registration successful! Please sign in."

---

### 2. Test Login

**URL:** `http://localhost:3000/login`

#### Option A: Login with Admin
- **Email:** `admin@offket.com`
- **Password:** `admin123`
- **Expected:** Redirects to `/admin/dashboard`

#### Option B: Login with Test User
- **Email:** `test@example.com`
- **Password:** `Test1234`
- **Expected:** Redirects to `/dashboard/sales` (if Sales role)

**Expected Result:**
- ✅ Form validates
- ✅ On success: Redirects to appropriate dashboard
- ✅ On error: Shows error message in red alert box

---

### 3. Test Dashboards

#### Main Dashboard (`/dashboard`)
- ✅ Shows welcome message
- ✅ Displays stat cards (Total Leads, Deals Won, etc.)
- ✅ Shows charts (Bar, Pie, Line, Area)
- ✅ Sidebar visible on left
- ✅ Topbar visible on top

#### Sales Dashboard (`/dashboard/sales`)
- ✅ Shows Sales-specific KPIs
- ✅ Displays sales charts
- ✅ Shows AI insights
- ✅ Pipeline data tables

#### Admin Dashboard (`/admin/dashboard`)
- ✅ Shows admin stats (Users, Leads, Deals, Tickets)
- ✅ Displays admin charts
- ✅ Recent activity list

#### Support Dashboard (`/dashboard/support`)
- ✅ Shows ticket metrics
- ✅ SLA compliance data
- ✅ Support charts
- ✅ AI insights

---

## 🔍 Troubleshooting

### If Login Fails:

1. **Check Browser Console (F12 → Console)**
   - Look for JavaScript errors
   - Check for API errors

2. **Check Network Tab (F12 → Network)**
   - Find `/api/auth/login` request
   - Check status code:
     - `200` = Success
     - `401` = Invalid credentials
     - `500` = Server error
   - Check response body for error message

3. **Check Backend Logs**
   - Look for login attempts
   - Check for exceptions

4. **Verify User Exists**
   ```sql
   USE crm_db;
   SELECT id, username, email, active FROM users WHERE email = 'admin@offket.com';
   ```

### If Dashboards Are Blank:

1. **Check Browser Console**
   - Look for component errors
   - Check for missing imports

2. **Inspect Element (F12 → Elements)**
   - Check if Layout component is rendering
   - Verify Sidebar is visible
   - Check if content div has proper margin

3. **Check Network Tab**
   - Look for failed API calls
   - Check if dashboard data endpoints are called

4. **Verify Components**
   - All dashboard components should be wrapped in `<Layout>`
   - Check if components are imported correctly

---

## 🎯 Quick Verification Checklist

- [ ] Backend running on port 8080
- [ ] Frontend running on port 3000
- [ ] Can access `http://localhost:3000`
- [ ] Registration form works
- [ ] Login form works
- [ ] Can login with `admin@offket.com` / `admin123`
- [ ] Redirects to correct dashboard after login
- [ ] Sidebar visible on dashboard
- [ ] Topbar visible on dashboard
- [ ] Dashboard content displays
- [ ] No console errors

---

## 📝 Test Credentials

### Admin User (Auto-created)
- **Email:** `admin@offket.com`
- **Password:** `admin123`
- **Role:** ADMIN

### Test User (Create via Registration)
- **Email:** `test@example.com`
- **Password:** `Test1234`
- **Role:** SALE (Sales Representative)

---

## 🚀 Next Steps After Testing

1. **If Login Works:**
   - Test all dashboard pages
   - Test navigation between pages
   - Test role-based access

2. **If Login Fails:**
   - Check backend logs
   - Verify user exists in database
   - Check CORS configuration
   - Verify API endpoint is accessible

3. **If Dashboards Blank:**
   - Check browser console for errors
   - Verify all components are imported
   - Check Layout component rendering
   - Verify CSS is loading

---

## 💡 Tips

- **Hard Refresh:** Press `Ctrl + Shift + R` to clear cache
- **Clear LocalStorage:** Open DevTools → Application → Local Storage → Clear
- **Check Backend:** Visit `http://localhost:8080/actuator/health` to verify backend is up
- **Network Issues:** Check if proxy is configured in `vite.config.js`

