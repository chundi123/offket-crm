# Production Deployment Guide

## ✅ Security Fixes Applied

All critical security issues have been fixed:

1. ✅ **Hardcoded credentials removed** - All secrets now use environment variables
2. ✅ **Database SSL enabled** - Production profile requires SSL connections
3. ✅ **CSRF protection enabled** - Conditionally enabled in production
4. ✅ **CORS restricted** - Production uses configured origins only
5. ✅ **Swagger disabled** - Disabled in production profile
6. ✅ **Production profile created** - `application-prod.yml` with secure defaults

---

## 🚀 Deployment Steps

### Step 1: Set Environment Variables

**CRITICAL**: Set all required environment variables before deployment.

#### Database Configuration
```bash
export DB_HOST=your-database-host
export DB_PORT=3306
export DB_NAME=crm_db
export DB_USERNAME=your-db-username
export DB_PASSWORD=your-secure-db-password
export DB_USE_SSL=true
export DB_REQUIRE_SSL=true
export DB_ALLOW_PUBLIC_KEY=false
```

#### JWT Configuration
```bash
# Generate a strong secret: openssl rand -base64 64
export JWT_SECRET=your-generated-secret-key-here
```

#### Email Configuration
```bash
export MAIL_HOST=smtp.gmail.com
export MAIL_PORT=587
export MAIL_USERNAME=your-email@gmail.com
export MAIL_PASSWORD=your-app-password  # Use Gmail App Password
```

#### OAuth Configuration
```bash
export GOOGLE_CLIENT_ID=your-google-client-id
export GOOGLE_CLIENT_SECRET=your-google-client-secret
export GITHUB_CLIENT_ID=your-github-client-id
export GITHUB_CLIENT_SECRET=your-github-client-secret
```

#### Frontend Configuration
```bash
export FRONTEND_URL=https://crm.yourcompany.com
```

#### CORS Configuration (Production)
```bash
# Comma-separated list of allowed origins
export CORS_ALLOWED_ORIGINS=https://crm.yourcompany.com,https://www.yourcompany.com
```

#### Optional Services
```bash
# OpenAI (if using AI features)
export OPENAI_API_KEY=your-openai-api-key

# WhatsApp (if using WhatsApp)
export WHATSAPP_ACCESS_TOKEN=your-whatsapp-token
export WHATSAPP_PHONE_NUMBER_ID=your-phone-number-id
export WHATSAPP_BUSINESS_ACCOUNT_ID=your-business-account-id
export WHATSAPP_WEBHOOK_VERIFY_TOKEN=your-webhook-token

# Twilio (if using SMS)
export TWILIO_ACCOUNT_SID=your-account-sid
export TWILIO_AUTH_TOKEN=your-auth-token
export TWILIO_FROM_NUMBER=+1234567890
```

---

### Step 2: Build Production JAR

```bash
# Clean and build
mvn clean package -DskipTests

# The JAR will be in: target/crm-0.0.1-SNAPSHOT.jar
```

---

### Step 3: Run with Production Profile

```bash
java -jar target/crm-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

Or set the profile via environment variable:
```bash
export SPRING_PROFILES_ACTIVE=prod
java -jar target/crm-0.0.1-SNAPSHOT.jar
```

---

### Step 4: Verify Deployment

1. **Health Check**:
   ```bash
   curl http://localhost:8080/actuator/health
   ```

2. **Verify SSL**:
   - Check database connection uses SSL
   - Check application logs for SSL connection confirmation

3. **Verify Swagger is Disabled**:
   ```bash
   curl http://localhost:8080/swagger-ui.html
   # Should return 404 or require authentication
   ```

4. **Verify CORS**:
   - Test from production frontend
   - Should only allow configured origins

---

## 🔒 Security Checklist

Before going live, verify:

- [ ] All environment variables are set (no defaults used)
- [ ] Database SSL is enabled and working
- [ ] JWT secret is strong and unique
- [ ] Swagger UI is disabled (returns 404)
- [ ] CORS only allows production frontend URL
- [ ] CSRF protection is enabled
- [ ] All API keys are rotated (if previously exposed)
- [ ] HTTPS/TLS is configured (via reverse proxy or Spring Boot)
- [ ] Database credentials are strong
- [ ] Email credentials use App Password (not regular password)
- [ ] OAuth redirect URIs match production URLs
- [ ] Logging is configured to file (not just console)
- [ ] Health endpoints are accessible for monitoring
- [ ] Actuator endpoints are restricted to admins

---

## 📋 Environment Variables Template

Create a `.env.prod` file (DO NOT commit to git):

```bash
# Database
DB_HOST=your-db-host
DB_PORT=3306
DB_NAME=crm_db
DB_USERNAME=your-username
DB_PASSWORD=your-password
DB_USE_SSL=true
DB_REQUIRE_SSL=true
DB_ALLOW_PUBLIC_KEY=false

# JWT
JWT_SECRET=generate-with-openssl-rand-base64-64

# Email
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password

# OAuth
GOOGLE_CLIENT_ID=your-google-client-id
GOOGLE_CLIENT_SECRET=your-google-client-secret
GITHUB_CLIENT_ID=your-github-client-id
GITHUB_CLIENT_SECRET=your-github-client-secret

# Frontend
FRONTEND_URL=https://crm.yourcompany.com

# CORS
CORS_ALLOWED_ORIGINS=https://crm.yourcompany.com

# Optional
OPENAI_API_KEY=your-openai-key
WHATSAPP_ACCESS_TOKEN=your-whatsapp-token
WHATSAPP_PHONE_NUMBER_ID=your-phone-id
```

---

## 🐳 Docker Deployment

### Dockerfile Example

```dockerfile
FROM openjdk:17-jdk-slim

WORKDIR /app

COPY target/crm-0.0.1-SNAPSHOT.jar app.jar

# Expose port
EXPOSE 8080

# Run with production profile
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.profiles.active=prod"]
```

### Docker Compose Example

```yaml
version: '3.8'

services:
  crm:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - DB_HOST=mysql
      - DB_USERNAME=${DB_USERNAME}
      - DB_PASSWORD=${DB_PASSWORD}
      - JWT_SECRET=${JWT_SECRET}
      # ... add all other env vars
    depends_on:
      - mysql

  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: ${DB_ROOT_PASSWORD}
      MYSQL_DATABASE: crm_db
    volumes:
      - mysql_data:/var/lib/mysql

volumes:
  mysql_data:
```

---

## 🔄 Reverse Proxy Setup (Nginx)

Example Nginx configuration for HTTPS:

```nginx
server {
    listen 80;
    server_name crm.yourcompany.com;
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name crm.yourcompany.com;

    ssl_certificate /path/to/cert.pem;
    ssl_certificate_key /path/to/key.pem;

    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

---

## 📊 Monitoring

### Health Endpoints

- **Health**: `GET /actuator/health` (public)
- **Info**: `GET /actuator/info` (admin only)
- **Metrics**: `GET /actuator/metrics` (admin only)
- **Prometheus**: `GET /actuator/prometheus` (admin only)

### Logging

Production logs are written to:
- File: `/var/log/crm/application.log` (configurable via `LOG_FILE_PATH`)
- Console: Standard output
- Max file size: 100MB
- Max history: 30 files

---

## 🚨 Troubleshooting

### Application won't start

1. **Check environment variables**:
   ```bash
   env | grep -E "DB_|JWT_|MAIL_|GOOGLE_|GITHUB_"
   ```

2. **Check database connection**:
   - Verify database is accessible
   - Check SSL certificate if using SSL
   - Verify credentials

3. **Check logs**:
   ```bash
   tail -f /var/log/crm/application.log
   ```

### Database connection fails

- Verify `DB_USE_SSL=true` matches your database configuration
- Check if database requires SSL certificates
- Verify `DB_ALLOW_PUBLIC_KEY=false` doesn't block connection

### CORS errors

- Verify `CORS_ALLOWED_ORIGINS` includes your frontend URL
- Check browser console for exact error
- Verify frontend URL matches exactly (including protocol and port)

---

## 📝 Post-Deployment

1. **Monitor logs** for errors
2. **Test all critical features**:
   - User login
   - OAuth login (Google/GitHub)
   - Forgot password (email)
   - API endpoints
3. **Set up alerts** for:
   - Application down
   - Database connection failures
   - High error rates
4. **Backup database** regularly
5. **Review security logs** periodically

---

## ✅ Production Ready Checklist

- [x] Hardcoded credentials removed
- [x] Database SSL enabled
- [x] CSRF protection enabled
- [x] CORS restricted
- [x] Swagger disabled
- [x] Production profile created
- [ ] Environment variables configured
- [ ] Database backups configured
- [ ] Monitoring set up
- [ ] HTTPS/TLS configured
- [ ] Load balancer configured (if needed)
- [ ] Auto-scaling configured (if needed)

---

**Last Updated**: $(date)
**Version**: 1.0.0

