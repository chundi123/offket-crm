# OAuth Configuration for Development & Production

## ✅ Permanent Setup (Recommended)

### Windows - Set System Environment Variables

**Option 1: Use PowerShell Script (Easiest)**
```powershell
# Run as Administrator for system-wide, or as user for user-specific
.\set-oauth-permanent.ps1
```

**Option 2: Manual Setup**
1. Press `Win + R`, type `sysdm.cpl`, press Enter
2. Click "Environment Variables"
3. Under "User variables" (or "System variables" for all users), click "New"
4. Add:
   - Variable name: `GOOGLE_CLIENT_ID`
   - Variable value: `1008656029900-do480riqjlgs0prfvbt5k7btc5uo37jt.apps.googleusercontent.com`
5. Click "New" again:
   - Variable name: `GOOGLE_CLIENT_SECRET`
   - Variable value: `your-client-secret-here`
6. Click OK on all dialogs
7. **Restart your IDE/terminal** for changes to take effect

---

## 🚀 Production Deployment

### Platform-Specific Instructions

#### **Heroku**
```bash
heroku config:set GOOGLE_CLIENT_ID=1008656029900-do480riqjlgs0prfvbt5k7btc5uo37jt.apps.googleusercontent.com
heroku config:set GOOGLE_CLIENT_SECRET=your-client-secret
```

#### **AWS (EC2/Elastic Beanstalk)**
```bash
# EC2 - Add to /etc/environment or use AWS Systems Manager Parameter Store
export GOOGLE_CLIENT_ID=1008656029900-do480riqjlgs0prfvbt5k7btc5uo37jt.apps.googleusercontent.com
export GOOGLE_CLIENT_SECRET=your-client-secret

# Elastic Beanstalk - Use EB CLI or Console
eb setenv GOOGLE_CLIENT_ID=1008656029900-do480riqjlgs0prfvbt5k7btc5uo37jt.apps.googleusercontent.com
eb setenv GOOGLE_CLIENT_SECRET=your-client-secret
```

#### **Docker**
```dockerfile
# In Dockerfile or docker-compose.yml
ENV GOOGLE_CLIENT_ID=1008656029900-do480riqjlgs0prfvbt5k7btc5uo37jt.apps.googleusercontent.com
ENV GOOGLE_CLIENT_SECRET=your-client-secret
```

Or use docker-compose.yml:
```yaml
services:
  crm:
    environment:
      - GOOGLE_CLIENT_ID=1008656029900-do480riqjlgs0prfvbt5k7btc5uo37jt.apps.googleusercontent.com
      - GOOGLE_CLIENT_SECRET=your-client-secret
```

#### **Azure App Service**
```bash
az webapp config appsettings set --name <app-name> --resource-group <resource-group> \
  --settings GOOGLE_CLIENT_ID=1008656029900-do480riqjlgs0prfvbt5k7btc5uo37jt.apps.googleusercontent.com \
             GOOGLE_CLIENT_SECRET=your-client-secret
```

#### **Google Cloud Platform (GCP)**
```bash
gcloud run services update <service-name> \
  --set-env-vars GOOGLE_CLIENT_ID=1008656029900-do480riqjlgs0prfvbt5k7btc5uo37jt.apps.googleusercontent.com,GOOGLE_CLIENT_SECRET=your-client-secret
```

#### **Kubernetes**
```yaml
apiVersion: v1
kind: Secret
metadata:
  name: oauth-secrets
type: Opaque
stringData:
  GOOGLE_CLIENT_ID: 1008656029900-do480riqjlgs0prfvbt5k7btc5uo37jt.apps.googleusercontent.com
  GOOGLE_CLIENT_SECRET: your-client-secret
---
apiVersion: apps/v1
kind: Deployment
metadata:
  name: crm
spec:
  template:
    spec:
      containers:
      - name: crm
        envFrom:
        - secretRef:
            name: oauth-secrets
```

---

## ⚠️ Important: Update Redirect URIs for Production

When deploying to production, **update your Google OAuth client**:

1. Go to: https://console.cloud.google.com/apis/credentials
2. Click your OAuth 2.0 Client ID
3. Add **Authorized redirect URIs**:
   - Development: `http://localhost:8080/login/oauth2/code/google`
   - Production: `https://yourdomain.com/login/oauth2/code/google`

---

## 🔒 Security Best Practices

1. **Never commit secrets to Git**
   - Use `.gitignore` to exclude `.env` files
   - Use environment variables or secret management services

2. **Use different OAuth clients for dev/prod**
   - Create separate OAuth clients for development and production
   - This prevents accidental access issues

3. **Rotate secrets regularly**
   - Update Client Secret periodically
   - Update environment variables on all servers

4. **Use secret management services**
   - AWS Secrets Manager
   - Azure Key Vault
   - HashiCorp Vault
   - Google Secret Manager

---

## ✅ Verify Configuration

After setting environment variables, verify they're loaded:

**Windows PowerShell:**
```powershell
echo $env:GOOGLE_CLIENT_ID
echo $env:GOOGLE_CLIENT_SECRET
```

**Linux/Mac:**
```bash
echo $GOOGLE_CLIENT_ID
echo $GOOGLE_CLIENT_SECRET
```

**In Spring Boot Application:**
Check logs on startup - if you see `your-google-client-id` in logs, environment variables aren't loaded.

---

## 🐛 Troubleshooting

**Problem:** OAuth still shows "invalid_client" error
- **Solution:** Restart your application after setting environment variables
- **Solution:** Verify variables are set: `echo $env:GOOGLE_CLIENT_ID`
- **Solution:** Check redirect URI matches exactly in Google Console

**Problem:** Variables not persisting after restart
- **Solution:** Use `set-oauth-permanent.ps1` script
- **Solution:** Set as System variables (requires Admin)
- **Solution:** Restart IDE/terminal after setting

**Problem:** Works locally but not in production
- **Solution:** Check environment variables are set on production server
- **Solution:** Verify redirect URI includes production domain
- **Solution:** Check firewall/network allows OAuth callbacks

