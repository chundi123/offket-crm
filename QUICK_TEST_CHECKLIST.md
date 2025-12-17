# Quick Manual Testing Checklist

## 🚀 Quick Start

1. **Application URL**: http://localhost:8080
2. **Frontend URL**: http://localhost:3000 (if running)
3. **Swagger UI**: http://localhost:8080/swagger-ui.html

---

## ✅ Essential Tests (5-10 minutes)

### 1. Application Health ✅
- [ ] Open: http://localhost:8080/actuator/health
- [ ] Should return: `{"status":"UP"}`
- [ ] **Status:** ⏳ Testing...

### 2. User Registration ✅
- [ ] Go to registration page
- [ ] Register new admin: `testadmin@test.com` / `TestAdmin` / `password123`
- [ ] Should redirect to admin dashboard (NO email verification)
- [ ] **Status:** ⏳ Testing...

### 3. Login ✅
- [ ] Logout (if logged in)
- [ ] Login with: `testadmin@test.com` / `password123`
- [ ] Should see admin dashboard
- [ ] **Status:** ⏳ Testing...

### 4. Multi-Admin Isolation ✅
- [ ] Register Admin A: `admina@test.com` / `AdminA` / `pass123`
- [ ] Logout
- [ ] Register Admin B: `adminb@test.com` / `AdminB` / `pass123`
- [ ] Login as Admin A
- [ ] Create a Lead: "Test Lead A"
- [ ] Logout
- [ ] Login as Admin B
- [ ] Verify: Admin B should NOT see "Test Lead A"
- [ ] **Status:** ⏳ Testing...

### 5. Create Sales User ✅
- [ ] Login as Admin A
- [ ] Go to Users page
- [ ] Create Sales User: `sales1@test.com` / `Sales1` / `pass123`
- [ ] Verify user created
- [ ] **Status:** ⏳ Testing...

### 6. Create Lead ✅
- [ ] As Admin A, create Lead: "Admin Lead 1"
- [ ] Assign to Sales1
- [ ] Logout
- [ ] Login as Sales1
- [ ] Verify: Sales1 sees "Admin Lead 1"
- [ ] **Status:** ⏳ Testing...

### 7. Super Admin Dashboard ✅
- [ ] Login as super admin (ChandraMohan)
- [ ] Go to Super Admin Dashboard
- [ ] Verify: Can see all admins
- [ ] Click on an admin
- [ ] Verify: Shows sales/support user counts
- [ ] **Status:** ⏳ Testing...

### 8. Subscription Status ✅
- [ ] Login as Admin A
- [ ] Check subscription status
- [ ] Should show: "Free trial active" (1 hour)
- [ ] **Status:** ⏳ Testing...

---

## 📊 Test Results Summary

| Test | Status | Notes |
|------|--------|-------|
| Application Health | ⏳ | |
| User Registration | ⏳ | |
| Login | ⏳ | |
| Multi-Admin Isolation | ⏳ | |
| Create Sales User | ⏳ | |
| Create Lead | ⏳ | |
| Super Admin Dashboard | ⏳ | |
| Subscription Status | ⏳ | |

---

## 🎯 Next Steps After Testing

1. ✅ All tests pass → Ready for GitHub
2. ❌ Issues found → Fix and retest
3. ✅ Ready → Commit to GitHub → Deploy

---

**Start Testing Now!** 🚀

