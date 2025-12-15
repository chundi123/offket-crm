# CRM Port Configuration

## Fixed Port Configuration

The CRM system is now configured to use **fixed ports** that will be consistent every time you run the project:

### Backend (Spring Boot)
- **Port: 8080** (Fixed)
- Configuration: `src/main/resources/application.yml`
  ```yaml
  server:
    port: 8080
  ```

### Frontend (Vite/React)
- **Port: 3000** (Fixed)
- Configuration: `frontend/vite.config.js`
  ```javascript
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',  // Points to backend on 8080
        changeOrigin: true,
        secure: false
      }
    }
  }
  ```

## Access URLs

Every time you run the project, use these URLs:

- **Frontend Homepage**: http://localhost:3000
- **Backend API**: http://localhost:8080
- **Health Check**: http://localhost:8080/actuator/health
- **Swagger UI**: http://localhost:8080/swagger-ui.html

## Startup Scripts

### Using Batch File (Recommended)
```bash
start-crm.bat
```
This will:
- Start backend on port **8080**
- Start frontend on port **3000**
- Open browser automatically

### Using PowerShell Script
```powershell
powershell -ExecutionPolicy Bypass -File check-and-start-crm.ps1
```

### Manual Start

**Backend:**
```bash
cd c:\Users\CHANR\Downloads\crm
mvn spring-boot:run
```
Backend will start on port **8080**

**Frontend:**
```bash
cd c:\Users\CHANR\Downloads\crm\frontend
npm run dev
```
Frontend will start on port **3000**

## Verification

To verify ports are correct:

```powershell
# Check backend port
netstat -ano | findstr :8080

# Check frontend port
netstat -ano | findstr :3000
```

## Important Notes

1. **Backend always uses port 8080** - Configured in `application.yml`
2. **Frontend always uses port 3000** - Configured in `vite.config.js`
3. **Frontend proxy points to 8080** - API calls from frontend go to backend on 8080
4. **No port conflicts** - Make sure ports 8080 and 3000 are free before starting

## Troubleshooting

### Port Already in Use

If you get "port already in use" error:

**Windows:**
```powershell
# Find process using port 8080
netstat -ano | findstr :8080

# Kill process (replace PID with actual process ID)
taskkill /PID <PID> /F

# Same for port 3000
netstat -ano | findstr :3000
taskkill /PID <PID> /F
```

### Verify Configuration

Check these files to ensure ports are correct:

1. `src/main/resources/application.yml` - Should have `port: 8080`
2. `frontend/vite.config.js` - Should have `port: 3000` and proxy target `http://localhost:8080`

## Summary

✅ **Backend: Port 8080** (Fixed)  
✅ **Frontend: Port 3000** (Fixed)  
✅ **Consistent every time you run the project**

