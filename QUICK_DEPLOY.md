# Quick Deployment Guide

## 🚀 Fastest Way to Deploy

### Option 1: Docker Deployment (Recommended)

#### Step 1: Set Environment Variables
```bash
# Copy template
cp env.prod.template .env.prod

# Edit .env.prod and fill in all required values
# Use your favorite editor: nano, vim, or notepad
```

#### Step 2: Deploy
```bash
# Linux/Mac
chmod +x deploy.sh
./deploy.sh build-docker
./deploy.sh start

# Windows PowerShell
.\deploy.ps1 build-docker
.\deploy.ps1 start
```

#### Step 3: Check Status
```bash
# View logs
./deploy.sh logs    # Linux/Mac
.\deploy.ps1 logs   # Windows

# Check status
./deploy.sh status  # Linux/Mac
.\deploy.ps1 status # Windows
```

---

### Option 2: Traditional JAR Deployment

#### Step 1: Set Environment Variables
```bash
# Export all required variables (see .env.prod.template)
export DB_HOST=your-db-host
export DB_USERNAME=your-username
export DB_PASSWORD=your-password
export JWT_SECRET=your-jwt-secret
# ... (all other required variables)
```

#### Step 2: Build
```bash
mvn clean package -DskipTests
```

#### Step 3: Run
```bash
java -jar target/crm-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

---

## 📋 Required Environment Variables

**MUST SET THESE** (no defaults in production):

1. **Database**:
   - `DB_HOST`, `DB_USERNAME`, `DB_PASSWORD`, `DB_NAME`

2. **JWT**:
   - `JWT_SECRET` (generate with: `openssl rand -base64 64`)

3. **Email**:
   - `MAIL_USERNAME`, `MAIL_PASSWORD` (use Gmail App Password)

4. **OAuth**:
   - `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`
   - `GITHUB_CLIENT_ID`, `GITHUB_CLIENT_SECRET`

5. **Frontend**:
   - `FRONTEND_URL` (your production frontend URL)

6. **CORS**:
   - `CORS_ALLOWED_ORIGINS` (comma-separated list)

---

## ✅ Verify Deployment

1. **Health Check**:
   ```bash
   curl http://localhost:8080/actuator/health
   ```
   Should return: `{"status":"UP"}`

2. **Check Logs**:
   ```bash
   # Docker
   docker-compose -f docker-compose.prod.yml logs -f crm
   
   # JAR
   tail -f logs/application.log
   ```

3. **Test API**:
   ```bash
   curl http://localhost:8080/api/auth/test
   ```

---

## 🔧 Common Commands

### Docker Deployment
```bash
# Build and start
./deploy.sh build-docker && ./deploy.sh start

# Stop
./deploy.sh stop

# Restart
./deploy.sh restart

# View logs
./deploy.sh logs

# Check status
./deploy.sh status
```

### Traditional Deployment
```bash
# Build
mvn clean package -DskipTests

# Run
java -jar target/crm-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod

# Run in background
nohup java -jar target/crm-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod > app.log 2>&1 &
```

---

## 🐛 Troubleshooting

### Application won't start
1. Check environment variables are set
2. Check database is accessible
3. Check logs for errors

### Database connection fails
- Verify `DB_HOST`, `DB_USERNAME`, `DB_PASSWORD` are correct
- Check if database requires SSL certificates
- Verify database is running

### Port already in use
- Change `SERVER_PORT` in environment variables
- Or stop the process using port 8080

---

## 📝 Next Steps After Deployment

1. ✅ Verify health endpoint
2. ✅ Test user registration/login
3. ✅ Test OAuth (Google/GitHub)
4. ✅ Test forgot password (email)
5. ✅ Set up monitoring
6. ✅ Configure backups
7. ✅ Set up reverse proxy (Nginx/Apache) for HTTPS

---

## 🔒 Security Reminders

- ✅ All credentials use environment variables
- ✅ Database SSL enabled in production
- ✅ CSRF protection enabled
- ✅ CORS restricted to production domains
- ✅ Swagger disabled in production
- ⚠️ **Set up HTTPS/TLS** (via reverse proxy or Spring Boot)
- ⚠️ **Rotate any exposed API keys**

---

**Ready to deploy!** 🚀

For detailed information, see `PRODUCTION_DEPLOYMENT_GUIDE.md`

