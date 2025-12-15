# 🚀 Quick Start: Deploy Offket CRM to Public Server

## Goal: Make it accessible via "offket crm" Google search

---

## 🎯 Simplest Method: Heroku (Recommended for Beginners)

### Why Heroku?
- ✅ Easiest deployment
- ✅ Free tier available
- ✅ Automatic HTTPS
- ✅ No server management
- ✅ Quick setup (15 minutes)

### Step 1: Prepare Application

```bash
# Create Procfile in project root
echo "web: java -jar target/crm-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod" > Procfile

# Create system.properties
echo "java.runtime.version=17" > system.properties
```

### Step 2: Install Heroku CLI
1. Download: https://devcenter.heroku.com/articles/heroku-cli
2. Install and login: `heroku login`

### Step 3: Deploy
```bash
# Initialize git if not already
git init
git add .
git commit -m "Initial commit"

# Create Heroku app
heroku create offket-crm

# Set environment variables
heroku config:set DB_HOST=your-db-host
heroku config:set DB_USERNAME=your-username
heroku config:set DB_PASSWORD=your-password
# ... (set all variables from .env.prod)

# Deploy
git push heroku main

# Your app: https://offket-crm.herokuapp.com
```

### Step 4: Add Database
```bash
# Add MySQL addon (JawsDB or ClearDB)
heroku addons:create jawsdb:kitefree
# Or
heroku addons:create cleardb:ignite

# Get database URL
heroku config:get CLEARDB_DATABASE_URL
```

### Step 5: Get Domain & Point to Heroku
1. Buy domain: `offketcrm.com` (Namecheap, GoDaddy)
2. In Heroku dashboard: Settings → Domains
3. Add domain: `offketcrm.com`
4. Update DNS:
   - Type: CNAME
   - Name: @
   - Value: `offket-crm.herokuapp.com`

---

## 🌐 Alternative: DigitalOcean (More Control)

### Quick Setup Script

Save as `deploy-server.sh`:

```bash
#!/bin/bash
# Run on your new Ubuntu server

# Update system
apt update && apt upgrade -y

# Install Java
apt install openjdk-17-jdk -y

# Install MySQL
apt install mysql-server -y
mysql_secure_installation

# Install Nginx
apt install nginx -y

# Install Node.js
curl -fsSL https://deb.nodesource.com/setup_18.x | bash -
apt install -y nodejs

# Install Maven
apt install maven -y

# Install Certbot (for SSL)
apt install certbot python3-certbot-nginx -y

echo "Server setup complete!"
echo "Next: Upload your application and configure"
```

### Upload Application
```bash
# From your Windows laptop
scp -r C:\Users\CHANR\Downloads\crm root@YOUR_SERVER_IP:/opt/crm

# Or use Git
cd /opt
git clone YOUR_REPO_URL
```

### Configure & Run
```bash
cd /opt/crm

# Configure .env.prod
nano .env.prod

# Build
mvn clean package -DskipTests

# Create service (see PUBLIC_DEPLOYMENT_GUIDE.md)
# Configure Nginx (see PUBLIC_DEPLOYMENT_GUIDE.md)
# Set up SSL
```

---

## 🔍 Make It Searchable on Google

### 1. Submit to Google Search Console
- Go to: https://search.google.com/search-console
- Add property: Your domain
- Verify ownership
- Submit sitemap

### 2. Add SEO Meta Tags
Update `frontend/index.html`:
```html
<head>
  <title>Offket CRM - Enterprise CRM Solution</title>
  <meta name="description" content="Offket CRM: Powerful enterprise customer relationship management platform. Manage leads, deals, contacts, and more.">
  <meta name="keywords" content="offket crm, crm software, customer relationship management, enterprise crm">
  <meta property="og:title" content="Offket CRM">
  <meta property="og:description" content="Enterprise CRM Solution">
  <meta property="og:url" content="https://offketcrm.com">
</head>
```

### 3. Create robots.txt
```txt
User-agent: *
Allow: /
Sitemap: https://offketcrm.com/sitemap.xml
```

### 4. Create sitemap.xml
```xml
<?xml version="1.0" encoding="UTF-8"?>
<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
  <url>
    <loc>https://offketcrm.com</loc>
    <changefreq>daily</changefreq>
    <priority>1.0</priority>
  </url>
</urlset>
```

---

## 📋 Deployment Checklist

### Pre-Deployment
- [ ] Application tested locally
- [ ] All environment variables documented
- [ ] Database schema ready
- [ ] Frontend built successfully

### Deployment
- [ ] Cloud server created
- [ ] Application uploaded
- [ ] Environment variables set
- [ ] Database configured
- [ ] Backend running
- [ ] Frontend deployed
- [ ] Nginx configured
- [ ] SSL certificate installed

### Post-Deployment
- [ ] Domain name purchased
- [ ] DNS configured
- [ ] HTTPS working
- [ ] Application accessible
- [ ] Submitted to Google
- [ ] Tested from another device

---

## 💡 Pro Tips

1. **Start with Heroku** - Easiest for beginners
2. **Use managed database** - Easier than self-hosting
3. **Enable auto-backups** - Protect your data
4. **Set up monitoring** - Know if something breaks
5. **Use CDN** - Faster loading worldwide

---

## 🆘 Need Help?

- **Heroku Docs**: https://devcenter.heroku.com
- **DigitalOcean Tutorials**: https://www.digitalocean.com/community/tutorials
- **Google Search Console**: https://search.google.com/search-console

---

**Once deployed, anyone searching "offket crm" in Google will find your application!** 🎉

