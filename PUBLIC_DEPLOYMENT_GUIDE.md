# 🌐 Public Deployment Guide - Make Offket CRM Searchable

## Goal: Deploy CRM so it's accessible via "offket crm" search on Google

To make your CRM accessible from any laptop by searching "offket crm" in Google, you need to:

1. **Deploy to a public server** (cloud hosting)
2. **Get a domain name** (e.g., `offketcrm.com`)
3. **Configure DNS** to point to your server
4. **Set up HTTPS** for security
5. **Submit to Google** for indexing

---

## 🚀 Deployment Options

### Option 1: Cloud Platforms (Recommended)

#### A. **AWS (Amazon Web Services)**
- **EC2**: Virtual server
- **Elastic Beanstalk**: Easy deployment
- **Cost**: ~$5-20/month
- **Domain**: Route 53 or external registrar

#### B. **DigitalOcean**
- **Droplet**: Simple VPS
- **Cost**: $6-12/month
- **Domain**: Built-in or external
- **Easiest for beginners**

#### C. **Azure**
- **App Service**: Managed hosting
- **Cost**: ~$10-30/month
- **Domain**: Azure DNS or external

#### D. **Heroku**
- **Platform as a Service**
- **Cost**: Free tier available, then $7+/month
- **Easiest deployment**

#### E. **Vercel/Netlify** (Frontend only)
- **Free tier available**
- **Good for frontend**
- **Need separate backend hosting**

---

## 📋 Step-by-Step: DigitalOcean Deployment (Easiest)

### Step 1: Create DigitalOcean Account
1. Go to: https://www.digitalocean.com
2. Sign up (get $200 free credit)
3. Verify email

### Step 2: Create Droplet (Server)
1. Click "Create" → "Droplets"
2. Choose:
   - **Image**: Ubuntu 22.04 LTS
   - **Plan**: Basic $6/month (1GB RAM) or $12/month (2GB RAM)
   - **Region**: Choose closest to you
   - **Authentication**: SSH keys (recommended) or password
3. Click "Create Droplet"
4. Wait 1-2 minutes for server to be ready

### Step 3: Connect to Server
```bash
# On Windows, use PowerShell or PuTTY
ssh root@YOUR_SERVER_IP

# Or use DigitalOcean's web console
```

### Step 4: Install Required Software
```bash
# Update system
apt update && apt upgrade -y

# Install Java 17
apt install openjdk-17-jdk -y

# Install MySQL
apt install mysql-server -y

# Install Nginx (for reverse proxy)
apt install nginx -y

# Install Node.js (for frontend)
curl -fsSL https://deb.nodesource.com/setup_18.x | bash -
apt install -y nodejs

# Install Maven (for building)
apt install maven -y
```

### Step 5: Set Up Database
```bash
# Secure MySQL installation
mysql_secure_installation

# Create database
mysql -u root -p
CREATE DATABASE crm_db;
CREATE USER 'crm_user'@'localhost' IDENTIFIED BY 'STRONG_PASSWORD_HERE';
GRANT ALL PRIVILEGES ON crm_db.* TO 'crm_user'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

### Step 6: Upload Your Application
```bash
# Option A: Using Git (Recommended)
cd /opt
git clone YOUR_GIT_REPOSITORY_URL
cd crm

# Option B: Using SCP from your laptop
# On your Windows laptop:
# scp -r C:\Users\CHANR\Downloads\crm root@YOUR_SERVER_IP:/opt/crm
```

### Step 7: Configure Environment Variables
```bash
cd /opt/crm
nano .env.prod
```

Update with production values:
```bash
DB_HOST=localhost
DB_PORT=3306
DB_NAME=crm_db
DB_USERNAME=crm_user
DB_PASSWORD=YOUR_DB_PASSWORD
DB_USE_SSL=false
DB_REQUIRE_SSL=false
DB_ALLOW_PUBLIC_KEY=true

JWT_SECRET=GENERATE_STRONG_SECRET_HERE

MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password

GOOGLE_CLIENT_ID=your-google-client-id
GOOGLE_CLIENT_SECRET=your-google-secret
GITHUB_CLIENT_ID=your-github-client-id
GITHUB_CLIENT_SECRET=your-github-secret

FRONTEND_URL=https://offketcrm.com
CORS_ALLOWED_ORIGINS=https://offketcrm.com

SERVER_PORT=8080
```

### Step 8: Build and Run Backend
```bash
cd /opt/crm

# Build
mvn clean package -DskipTests

# Create systemd service
sudo nano /etc/systemd/system/crm.service
```

Add this content:
```ini
[Unit]
Description=Offket CRM Application
After=network.target mysql.service

[Service]
Type=simple
User=root
WorkingDirectory=/opt/crm
EnvironmentFile=/opt/crm/.env.prod
ExecStart=/usr/bin/java -jar /opt/crm/target/crm-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

```bash
# Enable and start service
systemctl daemon-reload
systemctl enable crm
systemctl start crm
systemctl status crm
```

### Step 9: Build and Deploy Frontend
```bash
cd /opt/crm/frontend

# Install dependencies
npm install

# Build for production
npm run build

# The build output will be in 'dist' folder
```

### Step 10: Configure Nginx
```bash
sudo nano /etc/nginx/sites-available/offketcrm
```

Add this configuration:
```nginx
server {
    listen 80;
    server_name offketcrm.com www.offketcrm.com;

    # Frontend
    location / {
        root /opt/crm/frontend/dist;
        index index.html;
        try_files $uri $uri/ /index.html;
    }

    # Backend API
    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # Actuator endpoints
    location /actuator {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

```bash
# Enable site
sudo ln -s /etc/nginx/sites-available/offketcrm /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl restart nginx
```

### Step 11: Set Up SSL (HTTPS) with Let's Encrypt
```bash
# Install Certbot
sudo apt install certbot python3-certbot-nginx -y

# Get SSL certificate (replace with your domain)
sudo certbot --nginx -d offketcrm.com -d www.offketcrm.com

# Auto-renewal is set up automatically
```

---

## 🌍 Step 12: Get a Domain Name

### Option A: Free Domain
- **Freenom**: .tk, .ml, .ga domains (free)
- **No-IP**: Free dynamic DNS

### Option B: Paid Domain (Recommended)
- **Namecheap**: ~$10-15/year
- **GoDaddy**: ~$12-20/year
- **Google Domains**: ~$12/year

### Configure DNS
1. Buy domain (e.g., `offketcrm.com`)
2. Go to domain registrar's DNS settings
3. Add A record:
   - **Type**: A
   - **Name**: @ (or blank)
   - **Value**: YOUR_SERVER_IP
   - **TTL**: 3600
4. Add CNAME for www:
   - **Type**: CNAME
   - **Name**: www
   - **Value**: offketcrm.com
   - **TTL**: 3600

Wait 24-48 hours for DNS propagation.

---

## 🔍 Step 13: Submit to Google Search

### Option 1: Google Search Console
1. Go to: https://search.google.com/search-console
2. Add property: `https://offketcrm.com`
3. Verify ownership (DNS or HTML file)
4. Submit sitemap: `https://offketcrm.com/sitemap.xml`

### Option 2: Create sitemap.xml
```bash
# Create sitemap
sudo nano /opt/crm/frontend/dist/sitemap.xml
```

```xml
<?xml version="1.0" encoding="UTF-8"?>
<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
  <url>
    <loc>https://offketcrm.com</loc>
    <lastmod>2025-12-15</lastmod>
    <changefreq>daily</changefreq>
    <priority>1.0</priority>
  </url>
  <url>
    <loc>https://offketcrm.com/login</loc>
    <lastmod>2025-12-15</lastmod>
    <changefreq>monthly</changefreq>
    <priority>0.8</priority>
  </url>
</urlset>
```

### Option 3: Add Meta Tags
Update `frontend/index.html`:
```html
<head>
  <title>Offket CRM - Enterprise Customer Relationship Management</title>
  <meta name="description" content="Offket CRM - Powerful enterprise CRM solution for managing customers, leads, deals, and more.">
  <meta name="keywords" content="CRM, customer relationship management, offket crm, enterprise crm">
  <meta name="author" content="Offket">
</head>
```

---

## 📊 Quick Deployment Checklist

- [ ] Create cloud server account
- [ ] Create server/droplet
- [ ] Install Java, MySQL, Node.js, Nginx
- [ ] Set up database
- [ ] Upload application code
- [ ] Configure environment variables
- [ ] Build and deploy backend
- [ ] Build and deploy frontend
- [ ] Configure Nginx reverse proxy
- [ ] Get domain name
- [ ] Configure DNS records
- [ ] Set up SSL certificate (HTTPS)
- [ ] Submit to Google Search Console
- [ ] Test from another device

---

## 💰 Estimated Costs

- **Server**: $6-12/month (DigitalOcean)
- **Domain**: $10-15/year
- **SSL**: Free (Let's Encrypt)
- **Total**: ~$7-13/month

---

## 🆘 Alternative: Quick Deploy with Heroku

### Heroku Deployment (Easiest)
```bash
# Install Heroku CLI
# Download from: https://devcenter.heroku.com/articles/heroku-cli

# Login
heroku login

# Create app
cd /path/to/crm
heroku create offket-crm

# Set environment variables
heroku config:set DB_HOST=... DB_PASSWORD=... JWT_SECRET=...

# Deploy
git push heroku main

# Your app will be at: https://offket-crm.herokuapp.com
```

Then:
1. Buy domain: `offketcrm.com`
2. Point DNS to Heroku
3. Enable SSL (free on Heroku)
4. Submit to Google

---

## 📝 Next Steps After Deployment

1. **Test**: Access from another laptop/phone
2. **Monitor**: Set up logging and monitoring
3. **Backup**: Configure database backups
4. **Update**: Keep application updated
5. **SEO**: Optimize for search engines

---

**Once deployed, anyone can search "offket crm" in Google and find your application!** 🎉

