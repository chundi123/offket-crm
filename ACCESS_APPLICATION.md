# 🌐 Access Your Offket CRM Application

## ✅ Application Status

- **Backend**: ✅ Running on http://localhost:8080
- **Frontend**: ✅ Starting on http://localhost:3000
- **API**: ✅ Available at http://localhost:8080/api

---

## 🚀 How to Access

### Option 1: Direct Browser Access

1. **Open your web browser** (Chrome, Firefox, Edge, etc.)
2. **Navigate to**: `http://localhost:3000`
3. You should see the **Offket CRM** login page

### Option 2: Search in Browser

Since the application runs on `localhost`, you cannot search "offket crm" in a search engine. However, you can:

1. **Bookmark the URL**: `http://localhost:3000`
2. **Type in address bar**: `localhost:3000` or `offket-crm.localhost:3000`
3. **Create a shortcut** on your desktop pointing to `http://localhost:3000`

---

## 🔗 Application URLs

### Frontend (User Interface)
- **URL**: http://localhost:3000
- **Description**: Main application interface
- **Status**: Development server

### Backend API
- **URL**: http://localhost:8080/api
- **Health Check**: http://localhost:8080/actuator/health
- **Status**: Production profile

### API Documentation (if enabled)
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/v3/api-docs

---

## 📱 First Time Access

1. **Open Browser**: Go to `http://localhost:3000`
2. **Login Page**: You'll see the login screen
3. **Create Account**: Click "Register" to create a new account
4. **Or Login**: Use existing credentials if you have them

---

## 🔧 Troubleshooting

### Frontend Not Loading

**Problem**: Cannot access http://localhost:3000

**Solutions**:
1. Check if frontend is running:
   ```powershell
   Get-Process -Name node
   ```

2. Restart frontend:
   ```powershell
   .\start-frontend.ps1
   ```

3. Check if port 3000 is in use:
   ```powershell
   Get-NetTCPConnection -LocalPort 3000
   ```

### Backend Not Responding

**Problem**: Frontend shows connection errors

**Solutions**:
1. Verify backend is running:
   ```powershell
   Invoke-WebRequest -Uri "http://localhost:8080/actuator/health"
   ```

2. Check backend logs for errors

3. Restart backend if needed

### CORS Errors

**Problem**: Browser shows CORS errors in console

**Solutions**:
1. Verify `.env.prod` has correct `CORS_ALLOWED_ORIGINS`
2. Should include: `http://localhost:3000`
3. Restart backend after changing CORS settings

---

## 🌍 Making It Accessible via Domain Name

### For Local Development

You can add a local domain entry:

1. **Edit hosts file** (requires admin):
   - Windows: `C:\Windows\System32\drivers\etc\hosts`
   - Add line: `127.0.0.1 offket-crm.local`

2. **Access via**: `http://offket-crm.local:3000`

### For Production Deployment

To make it accessible via a real domain (e.g., `offketcrm.com`):

1. **Deploy to a server** (AWS, Azure, DigitalOcean, etc.)
2. **Configure domain DNS** to point to your server
3. **Set up reverse proxy** (Nginx/Apache) for HTTPS
4. **Update `.env.prod`** with production URLs
5. **Build and deploy** frontend for production

---

## 📋 Quick Commands

### Start Frontend
```powershell
.\start-frontend.ps1
```

Or manually:
```powershell
cd frontend
npm run dev
```

### Check Status
```powershell
# Backend health
Invoke-WebRequest -Uri "http://localhost:8080/actuator/health"

# Frontend (check if node is running)
Get-Process -Name node
```

### Stop Services
```powershell
# Stop frontend
Get-Process -Name node | Stop-Process

# Stop backend
Get-Process -Name java | Where-Object { $_.Path -like "*crm*" } | Stop-Process
```

---

## 🎯 Next Steps

1. ✅ **Access Application**: Open http://localhost:3000
2. ✅ **Create Account**: Register a new user
3. ✅ **Explore Features**: Test the CRM functionality
4. 🔄 **Configure**: Update settings as needed
5. 🚀 **Deploy**: When ready, deploy to production server

---

## 📞 Support

If you encounter issues:
1. Check application logs
2. Verify both frontend and backend are running
3. Check browser console for errors
4. Review `DEPLOYMENT_SUCCESS.md` for details

---

**Your Offket CRM is ready to use!** 🎉

Open http://localhost:3000 in your browser to get started.

