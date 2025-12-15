# Quick Start: Frontend Testing

## 🚀 Current Status

✅ **Backend:** Running on http://localhost:8080  
✅ **Frontend:** Starting on http://localhost:3000  
✅ **Database:** Connected to `crm_db`

---

## 📋 Step-by-Step Testing Guide

### Step 1: Open Frontend
1. Open your browser
2. Go to: **http://localhost:3000**
3. You should see the CRM homepage or login page

### Step 2: Test Login
**Default Admin Credentials:**
- Email: `admin@offket.com`
- Password: `admin123`

**What to Check:**
- ✅ Login form appears
- ✅ Can enter credentials
- ✅ After login, redirects to dashboard
- ✅ No errors in browser console (F12)

### Step 3: Test Creating a Lead
1. Navigate to **Leads** section
2. Click **"Create New Lead"** or **"Add Lead"**
3. Fill in the form:
   - Title: "Test Lead 1"
   - Source: Select any option
   - Amount: 50000
   - Status: New
4. Click **"Save"** or **"Create"**

**Verify in Database:**
```sql
USE crm_db;
SELECT * FROM leads ORDER BY id DESC LIMIT 1;
```
You should see your newly created lead!

### Step 4: Test Creating a Contact
1. Navigate to **Contacts** section
2. Click **"Add Contact"**
3. Fill in:
   - Name: "John Doe"
   - Email: "john@example.com"
   - Phone: "1234567890"
   - Company: "Test Company"
4. Click **"Save"**

**Verify in Database:**
```sql
SELECT * FROM contacts ORDER BY id DESC LIMIT 1;
```

### Step 5: Test Creating a Deal
1. Navigate to **Deals** section
2. Click **"Create Deal"**
3. Fill in:
   - Title: "Test Deal"
   - Amount: 100000
   - Stage: Select a stage
4. Click **"Save"**

**Verify in Database:**
```sql
SELECT * FROM deals ORDER BY id DESC LIMIT 1;
```

### Step 6: Check API Integration
1. Open **Browser DevTools** (Press F12)
2. Go to **Network** tab
3. Perform any action (create lead, contact, etc.)
4. Look for API calls:
   - Should see requests to `http://localhost:8080/api/...`
   - Status should be **200 OK** (green)
   - Response should contain JSON data

---

## 🔍 Verification Checklist

### Frontend Working?
- [ ] Frontend loads at http://localhost:3000
- [ ] No console errors (F12 → Console)
- [ ] Pages load without blank screens
- [ ] Forms are interactive

### Backend Integration?
- [ ] API calls appear in Network tab
- [ ] API calls go to `localhost:8080/api/...`
- [ ] Responses return 200 status
- [ ] Data appears in UI after API call

### Database Storage?
- [ ] Created leads appear in `leads` table
- [ ] Created contacts appear in `contacts` table
- [ ] Created deals appear in `deals` table
- [ ] Data persists after page refresh

---

## 🐛 Common Issues

### Frontend not loading?
```powershell
# Check if frontend is running
netstat -ano | findstr :3000

# If not running, start it:
cd frontend
npm run dev
```

### API calls failing?
1. Check backend is running: `netstat -ano | findstr :8080`
2. Check browser console for errors
3. Check Network tab for failed requests

### Data not saving?
1. Check browser console for errors
2. Check Network tab - look for failed API calls
3. Verify database connection in backend logs

---

## 📊 Quick Database Queries

Run these in MySQL Workbench to verify data:

```sql
USE crm_db;

-- See all users
SELECT id, username, email, active FROM users;

-- See all leads
SELECT id, title, status, amount_estimate, created_at FROM leads;

-- See all contacts  
SELECT id, name, email, phone, created_at FROM contacts;

-- See all deals
SELECT id, title, amount, status, created_at FROM deals;

-- See all tasks
SELECT id, title, status, due_date, created_at FROM tasks;

-- See all tickets
SELECT id, subject, status, priority, created_at FROM tickets;
```

---

## ✅ Success Indicators

You'll know everything is working when:
- ✅ Frontend loads without errors
- ✅ You can login successfully
- ✅ You can create leads/contacts/deals
- ✅ Data appears in the UI immediately
- ✅ Data persists in database
- ✅ API calls show 200 status in Network tab
- ✅ No CORS errors in console

---

## 🎯 Next Steps

Once basic functionality is verified:
1. Test all CRUD operations (Create, Read, Update, Delete)
2. Test different user roles (Admin, Sales, Support)
3. Test pagination and filtering
4. Test search functionality
5. Test dashboard and analytics

---

**Need Help?** Check `FRONTEND_TESTING_GUIDE.md` for detailed testing instructions.

