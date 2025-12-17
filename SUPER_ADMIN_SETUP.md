# Super Admin Account Setup

## ✅ Your Super Admin Account Created

### Login Credentials:
- **Username:** `ChandraMohan`
- **Password:** `ChandraMohanReddyOffKet`
- **Email:** `chandramohan@offket.com`
- **Role:** `SUPER_ADMIN`

## 🔐 What Was Done:

1. **Database Migration Created**
   - `V14__seed_super_admin_role.sql` - Ensures SUPER_ADMIN role exists

2. **Application Startup Seeding**
   - Updated `CrmApplication.java` to automatically create/update your super admin account
   - Account is created or updated every time the application starts
   - Password is always kept in sync with your specified password

3. **Registration Code**
   - A unique registration code is automatically generated for your account
   - You can share this code with admins if needed
   - Code format: `ADMIN-XXXXXX-XXXXXXXX`

## 🚀 How to Use:

1. **Start the Application**
   - The super admin account will be automatically created/updated on startup

2. **Login**
   - Use username: `ChandraMohan`
   - Use password: `ChandraMohanReddyOffKet`
   - You'll be logged in as SUPER_ADMIN

3. **Access Super Admin Dashboard**
   - After login, navigate to the Super Admin Dashboard
   - You'll see all admins and their statistics
   - Monitor storage usage, user counts, etc.

## 📋 Features Available:

- ✅ View all admins and their statistics
- ✅ See sales/support counts per admin
- ✅ Monitor storage usage per admin
- ✅ Access all system features with SUPER_ADMIN privileges

## 🔄 Automatic Updates:

- If the account already exists, it will be updated to ensure:
  - Password matches your specified password
  - SUPER_ADMIN role is assigned
  - Account is active

## ⚠️ Important Notes:

- The account is created/updated automatically on application startup
- Password is always synchronized with: `ChandraMohanReddyOffKet`
- Only one SUPER_ADMIN account exists (your account)
- Registration code is generated automatically

---

**Your super admin account is ready to use!** 🎉

