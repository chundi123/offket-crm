# 🎯 START HERE - Complete Setup Guide

## Welcome to Your Enterprise-Grade CRM System!

This guide will help you get everything configured and running in **10 minutes**.

---

## 📋 What You Need

- ✅ Java 17+ installed
- ✅ MySQL 8.0+ running
- ✅ Gmail account (for email)
- ✅ Google account (for OAuth - optional)
- ✅ GitHub account (for OAuth - optional)

---

## 🚀 Quick Setup (3 Steps)

### Step 1: Configure Email & OAuth

**Windows:**
```bash
setup-email-oauth.bat
```

**Linux/Mac:**
```bash
chmod +x setup-email-oauth.sh
./setup-email-oauth.sh
```

**Or manually:** See `QUICK_START_GUIDE.md`

### Step 2: Verify Configuration

**Windows:**
```bash
test-configuration.bat
```

**Linux/Mac:**
```bash
chmod +x test-configuration.sh
./test-configuration.sh
```

### Step 3: Start Application

```bash
mvn spring-boot:run
```

---

## 📚 Documentation Files

### Setup Guides
- **`QUICK_START_GUIDE.md`** ⭐ - Start here! Step-by-step setup
- **`OAUTH_EMAIL_SETUP.md`** - Detailed OAuth and Email setup
- **`START_HERE.md`** - This file (overview)

### Verification & Testing
- **`VERIFICATION_GUIDE.md`** - Complete testing checklist
- **`test-configuration.bat`** / **`test-configuration.sh`** - Verify config

### Status & Fixes
- **`ENTERPRISE_READY_STATUS.md`** - System status overview
- **`FIXES_SUMMARY.md`** - All fixes applied

---

## ⚡ Quick Commands Reference

### Setup
```bash
# Windows
setup-email-oauth.bat
test-configuration.bat

# Linux/Mac
./setup-email-oauth.sh
./test-configuration.sh
```

### Run Application
```bash
mvn spring-boot:run
```

### Test Endpoints
```bash
# Health check
curl http://localhost:8080/actuator/health

# Forgot password (test email)
curl -X POST http://localhost:8080/api/auth/forgot-password \
  -H "Content-Type: application/json" \
  -d '{"email":"your-email@gmail.com"}'

# Google OAuth
# Navigate to: http://localhost:8080/oauth2/authorization/google

# GitHub OAuth
# Navigate to: http://localhost:8080/oauth2/authorization/github
```

---

## ✅ Configuration Checklist

### Required (For Forgot Password)
- [ ] Gmail App Password generated
- [ ] `MAIL_USERNAME` environment variable set
- [ ] `MAIL_PASSWORD` environment variable set
- [ ] Email test successful

### Optional (For OAuth Login)
- [ ] Google OAuth app created
- [ ] `GOOGLE_CLIENT_ID` environment variable set
- [ ] `GOOGLE_CLIENT_SECRET` environment variable set
- [ ] Google OAuth test successful

- [ ] GitHub OAuth app created
- [ ] `GITHUB_CLIENT_ID` environment variable set
- [ ] `GITHUB_CLIENT_SECRET` environment variable set
- [ ] GitHub OAuth test successful

---

## 🔧 Troubleshooting

### Email Not Working?
1. Check `MAIL_USERNAME` and `MAIL_PASSWORD` are set
2. Verify Gmail App Password (16 characters, no spaces)
3. Check application logs for errors
4. See `OAUTH_EMAIL_SETUP.md` → Troubleshooting section

### OAuth Not Working?
1. Verify client ID and secret are correct
2. Check redirect URI matches exactly
3. Ensure OAuth app is approved/public
4. See `OAUTH_EMAIL_SETUP.md` → Troubleshooting section

### Application Won't Start?
1. Check MySQL is running
2. Verify database connection in `application.yml`
3. Check Java version (must be 17+)
4. Review startup logs for errors

---

## 📞 Need Help?

1. **Setup Issues**: See `QUICK_START_GUIDE.md`
2. **OAuth/Email Setup**: See `OAUTH_EMAIL_SETUP.md`
3. **Testing**: See `VERIFICATION_GUIDE.md`
4. **Fixes Applied**: See `FIXES_SUMMARY.md`
5. **System Status**: See `ENTERPRISE_READY_STATUS.md`

---

## 🎉 What's Working

✅ **All Critical Issues Fixed**
- Token blacklist working
- Date parsing fixed
- JSON error handling
- Email service ready
- OAuth configured

✅ **Enterprise Features**
- Comprehensive error handling
- Structured logging
- Retry mechanisms
- Security hardening
- Performance optimization

✅ **Documentation**
- Complete setup guides
- Troubleshooting guides
- Verification checklists
- API documentation

---

## 🚀 Next Steps After Setup

1. **Configure Email** → Test forgot password
2. **Configure OAuth** → Test Google/GitHub login
3. **Run Verification Tests** → See `VERIFICATION_GUIDE.md`
4. **Deploy to Production** → Follow production checklist in `ENTERPRISE_READY_STATUS.md`

---

## 📝 Important Notes

- **Email**: Required for forgot password feature
- **OAuth**: Optional but recommended for better UX
- **Environment Variables**: Must be set before starting application
- **Gmail App Password**: Use App Password, not regular password
- **OAuth Redirect URIs**: Must match exactly (no trailing slashes)

---

**Ready to start?** → Go to `QUICK_START_GUIDE.md`

**Status**: ✅ **Enterprise-Ready (100%)**

