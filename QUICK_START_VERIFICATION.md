# Quick Start & Verification Guide

## 🚀 Quick Start Commands

### Backend (Spring Boot)
```bash
# Compile and run
mvn clean compile
mvn spring-boot:run

# Or if using Maven wrapper
./mvnw spring-boot:run

# Backend will start on: http://localhost:8080
```

### Frontend (React + Vite)
```bash
cd frontend
npm install  # If not already done
npm run dev

# Frontend will start on: http://localhost:3000
```

---

## ✅ Quick Verification Checklist

### 1. Backend Startup
- [ ] Backend compiles without errors
- [ ] Application starts on port 8080
- [ ] Database connection successful
- [ ] No startup errors in console

### 2. Frontend Startup
- [ ] Frontend installs dependencies successfully
- [ ] Dev server starts on port 3000
- [ ] No compilation errors
- [ ] Browser opens automatically

### 3. Login & Authentication
- [ ] Can access login page at `/login`
- [ ] Can login with existing user
- [ ] JWT token received and stored
- [ ] Redirects to correct dashboard based on role

### 4. Admin Dashboard (`/admin/dashboard`)
- [ ] Page loads without errors
- [ ] All 6 KPI cards display
- [ ] System Health widget shows services
- [ ] Pending Approvals widget displays
- [ ] Charts render correctly
- [ ] No console errors

### 5. Sales Dashboard (`/dashboard/sales`)
- [ ] Page loads with sales metrics
- [ ] Sales Funnel widget displays
- [ ] Hot Leads widget shows (if any)
- [ ] Revenue charts render
- [ ] No console errors

### 6. Support Dashboard (`/dashboard/support`)
- [ ] Page loads with ticket metrics
- [ ] SLA Breach Warnings widget displays
- [ ] Ticket Queue widget shows
- [ ] Charts render correctly
- [ ] No console errors

### 7. User Management (`/admin/users`)
- [ ] User list loads
- [ ] "Add New User" button works
- [ ] Create User modal opens
- [ ] Can create new user
- [ ] Edit user works
- [ ] Success/error toasts appear

### 8. Lead Management (`/leads`)
- [ ] Lead list loads
- [ ] Can create new lead
- [ ] Can view lead details
- [ ] Can convert lead to deal
- [ ] Success/error toasts appear

### 9. Contact Management (`/contacts`)
- [ ] Contact list loads
- [ ] Can create new contact
- [ ] Can edit contact
- [ ] Can delete contact
- [ ] Success/error toasts appear

### 10. Task Management (`/tasks`)
- [ ] Task list loads
- [ ] Can create new task
- [ ] Can edit task
- [ ] Can mark task as complete
- [ ] Can delete task
- [ ] Success/error toasts appear

### 11. Notification Center (`/notifications`)
- [ ] Notification list loads
- [ ] Filters work (type, channel)
- [ ] Can mark as read
- [ ] Can mark all as read
- [ ] Can delete notification
- [ ] Click navigates to referenced entity

### 12. WhatsApp Inbox (`/whatsapp`)
- [ ] Conversation list loads
- [ ] Can select conversation
- [ ] Messages display
- [ ] Can send message
- [ ] Message status indicators show

### 13. Template Manager (`/whatsapp/templates`)
- [ ] Template list loads
- [ ] Can create template
- [ ] Can edit template
- [ ] Admin can approve/reject
- [ ] Can send test message
- [ ] Filters work

### 14. Permission Checks
- [ ] Sales user cannot access `/admin/dashboard`
- [ ] Support user cannot access `/leads`
- [ ] Non-admin cannot access `/admin/users`
- [ ] Sidebar shows only allowed menu items

---

## 🔍 Common Issues & Fixes

### Issue 1: Backend Won't Start
**Possible Causes:**
- Port 8080 already in use
- Database connection failed
- Missing dependencies

**Fixes:**
```bash
# Check if port is in use
netstat -ano | findstr :8080

# Kill process if needed
taskkill /PID <PID> /F

# Check database connection in application.properties
```

### Issue 2: Frontend Compilation Errors
**Possible Causes:**
- Missing dependencies
- Import path errors
- Type errors

**Fixes:**
```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
npm run dev
```

### Issue 3: API Calls Failing (401/403)
**Possible Causes:**
- Token expired
- Token not sent
- Wrong role permissions

**Fixes:**
- Check browser console for errors
- Verify token in localStorage
- Re-login if token expired
- Check API endpoint permissions

### Issue 4: Blank Dashboard Pages
**Possible Causes:**
- API not returning data
- Redux state not initialized
- Component errors

**Fixes:**
- Check browser console for errors
- Check Network tab for API calls
- Verify API endpoints are correct
- Check Redux DevTools for state

### Issue 5: Modal Forms Not Working
**Possible Causes:**
- Form validation errors
- API endpoint issues
- Missing required fields

**Fixes:**
- Check form validation messages
- Verify all required fields filled
- Check Network tab for API errors
- Check browser console

---

## 🧪 Quick API Tests

### Test Admin Dashboard API
```bash
# Get your JWT token first (from login)
curl -X GET http://localhost:8080/api/dashboard/admin \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Test Create User
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "Test123!@#",
    "roles": ["SALES"],
    "active": true
  }'
```

### Test Notifications
```bash
curl -X GET http://localhost:8080/api/notifications/my \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## 📊 Expected Behavior

### Admin Dashboard
- Should show 6 KPI cards with data
- System Health should show all services as "operational"
- Pending Approvals may show 0 if no pending items
- Charts should render (may show mock data if no real data)

### Sales Dashboard
- Should show sales funnel with stages
- Hot Leads widget may be empty if no high-scoring leads
- Revenue charts should render

### Support Dashboard
- Should show ticket metrics
- SLA Breach Warnings may be empty if no breaches
- Ticket Queue may be empty if all tickets assigned

### CRUD Operations
- All create operations should show success toast
- All update operations should reflect changes immediately
- All delete operations should remove item from list
- Error toasts should appear for failures

---

## 🐛 Debugging Tips

1. **Check Browser Console:**
   - Open DevTools (F12)
   - Check Console tab for errors
   - Check Network tab for failed API calls

2. **Check Backend Logs:**
   - Look for startup errors
   - Check for database connection issues
   - Verify API endpoints are registered

3. **Check Redux State:**
   - Install Redux DevTools extension
   - Check if data is being fetched
   - Verify state updates correctly

4. **Check API Responses:**
   - Use Network tab in DevTools
   - Verify response status codes
   - Check response data structure

5. **Check Authentication:**
   - Verify token in localStorage
   - Check if token is expired
   - Verify token is sent in headers

---

## ✅ Success Criteria

Your implementation is working correctly if:

1. ✅ All dashboards load without errors
2. ✅ All CRUD operations work (Create, Update)
3. ✅ Notifications load and can be marked as read
4. ✅ WhatsApp inbox loads conversations
5. ✅ Template manager works for admins
6. ✅ Permission checks work (users can't access unauthorized pages)
7. ✅ No console errors in browser
8. ✅ No errors in backend logs
9. ✅ Toast notifications appear for actions
10. ✅ Forms validate correctly

---

## 🎯 Priority Checks

**Must Work:**
1. Login/Logout
2. Dashboard loads (role-based)
3. Create User (Admin)
4. Create Lead (Sales)
5. Create Ticket (Support)

**Should Work:**
1. Update operations
2. Notifications
3. WhatsApp inbox
4. Template manager

**Nice to Have:**
1. All filters working
2. All charts rendering
3. Real-time updates

---

## 📞 If You Encounter Issues

1. **Check the console** - Most errors will show there
2. **Check the Network tab** - See if API calls are failing
3. **Check backend logs** - See if there are server errors
4. **Verify database** - Make sure database is running
5. **Check permissions** - Verify user has correct role

---

## 🎉 Expected Results

When everything works:
- ✅ Smooth navigation between pages
- ✅ All dashboards show data
- ✅ All forms submit successfully
- ✅ Toast notifications appear
- ✅ No console errors
- ✅ Professional UI with dark mode
- ✅ Responsive on all screen sizes

Good luck with testing! 🚀








