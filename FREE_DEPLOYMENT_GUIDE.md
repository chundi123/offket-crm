# 🆓 FREE Deployment Guide for Students

## Deploy Offket CRM Completely FREE - Perfect for B.Tech Students!

This guide shows you how to deploy your CRM **100% FREE** using student-friendly platforms.

---

## 🎯 Best FREE Options (Ranked)

### 1. **Railway.app** ⭐ (BEST - Recommended)
- ✅ **Completely FREE** with $5/month credit
- ✅ Easy deployment
- ✅ Free PostgreSQL database
- ✅ Automatic HTTPS
- ✅ Custom domain support
- ✅ Perfect for students

### 2. **Render.com**
- ✅ **FREE tier** available
- ✅ Free PostgreSQL
- ✅ Automatic HTTPS
- ✅ 750 hours/month free
- ✅ Good for students

### 3. **Fly.io**
- ✅ **FREE tier** (3 shared VMs)
- ✅ Global deployment
- ✅ Free PostgreSQL
- ✅ Good performance

### 4. **Cyclic.sh**
- ✅ **Completely FREE**
- ✅ Serverless
- ✅ Easy deployment
- ✅ Good for small projects

### 5. **Vercel/Netlify** (Frontend only)
- ✅ **FREE forever**
- ✅ Great for frontend
- ✅ Need separate backend

---

## 🚀 Option 1: Railway.app (Easiest & Best)

### Why Railway?
- ✅ **$5 free credit/month** (enough for small apps)
- ✅ **Free PostgreSQL** database
- ✅ **Automatic HTTPS**
- ✅ **One-click deployment**
- ✅ **Perfect for students**

### Step 1: Sign Up
1. Go to: https://railway.app
2. Click "Start a New Project"
3. Sign up with **GitHub** (free)
4. Verify email

### Step 2: Connect GitHub Repository
1. In Railway dashboard, click "New Project"
2. Select "Deploy from GitHub repo"
3. Choose your CRM repository
4. Railway will auto-detect it's a Java app

### Step 3: Add PostgreSQL Database
1. In Railway project, click "+ New"
2. Select "Database" → "PostgreSQL"
3. Railway creates free database automatically
4. Note the connection details

### Step 4: Configure Environment Variables
1. Go to your service → "Variables"
2. Add these variables:

```bash
SPRING_PROFILES_ACTIVE=prod
DB_HOST=${{Postgres.PGHOST}}
DB_PORT=${{Postgres.PGPORT}}
DB_NAME=${{Postgres.PGDATABASE}}
DB_USERNAME=${{Postgres.PGUSER}}
DB_PASSWORD=${{Postgres.PGPASSWORD}}
DB_USE_SSL=true
DB_REQUIRE_SSL=true
DB_ALLOW_PUBLIC_KEY=false

JWT_SECRET=GENERATE_STRONG_SECRET_HERE
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password

FRONTEND_URL=https://your-app-name.up.railway.app
CORS_ALLOWED_ORIGINS=https://your-app-name.up.railway.app

SERVER_PORT=$PORT
```

### Step 5: Update for PostgreSQL
Since Railway uses PostgreSQL, update `pom.xml`:

```xml
<!-- Add PostgreSQL dependency -->
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

Update `application-prod.yml`:
```yaml
spring:
  datasource:
    driver-class-name: org.postgresql.Driver
    url: jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}?sslmode=require
```

### Step 6: Deploy
1. Railway auto-deploys on git push
2. Or click "Deploy" in dashboard
3. Wait 2-3 minutes
4. Your app: `https://your-app-name.up.railway.app`

### Step 7: Deploy Frontend
1. Create new service in Railway
2. Connect frontend folder
3. Set build command: `npm install && npm run build`
4. Set start command: `npx serve -s dist -l 3000`
5. Deploy!

---

## 🆓 Option 2: Render.com (Also Great)

### Step 1: Sign Up
1. Go to: https://render.com
2. Sign up with GitHub (free)
3. Verify email

### Step 2: Create Web Service
1. Click "New" → "Web Service"
2. Connect your GitHub repo
3. Settings:
   - **Name**: offket-crm
   - **Environment**: Java
   - **Build Command**: `mvn clean package -DskipTests`
   - **Start Command**: `java -jar target/crm-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod`
   - **Plan**: Free

### Step 3: Add PostgreSQL
1. Click "New" → "PostgreSQL"
2. Select "Free" plan
3. Note connection details

### Step 4: Set Environment Variables
In your web service → Environment:
```bash
SPRING_PROFILES_ACTIVE=prod
DATABASE_URL=your-postgres-url
JWT_SECRET=your-secret
# ... (all other variables)
```

### Step 5: Deploy Frontend
1. New → "Static Site"
2. Connect frontend folder
3. Build: `npm install && npm run build`
4. Publish directory: `dist`

---

## 🌐 FREE Domain Options

### Option 1: Freenom (100% Free)
1. Go to: https://www.freenom.com
2. Search for domain (e.g., `offketcrm.tk`)
3. Get it for FREE
4. Point DNS to your Railway/Render URL

### Option 2: No-IP (Free Dynamic DNS)
1. Go to: https://www.noip.com
2. Sign up (free)
3. Get: `offketcrm.ddns.net`
4. Point to your server

### Option 3: GitHub Student Pack
1. Apply: https://education.github.com/pack
2. Get free domain from Namecheap
3. Get $200 DigitalOcean credit
4. Get many other free tools

---

## 📝 Step-by-Step: Railway Deployment (Complete)

### Prerequisites
- GitHub account (free)
- Your code pushed to GitHub

### Step 1: Prepare Your Code

Update `pom.xml` to add PostgreSQL:
```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

Create `railway.json` in project root:
```json
{
  "$schema": "https://railway.app/railway.schema.json",
  "build": {
    "builder": "NIXPACKS"
  },
  "deploy": {
    "startCommand": "java -jar target/crm-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod",
    "restartPolicyType": "ON_FAILURE",
    "restartPolicyMaxRetries": 10
  }
}
```

### Step 2: Push to GitHub
```bash
git add .
git commit -m "Prepare for Railway deployment"
git push origin main
```

### Step 3: Deploy on Railway
1. Go to https://railway.app
2. New Project → Deploy from GitHub
3. Select your repo
4. Railway auto-detects and builds

### Step 4: Add Database
1. In project → "+ New" → "Database" → "PostgreSQL"
2. Railway provides connection automatically

### Step 5: Configure Variables
Add all environment variables in Railway dashboard

### Step 6: Get Your URL
- Railway provides: `https://your-app.up.railway.app`
- Share this URL!

---

## 🎓 GitHub Student Pack (Bonus!)

As a B.Tech student, you can get:

1. **Free Domain**: Namecheap (1 year free)
2. **$200 DigitalOcean Credit**: 4 months free
3. **Free Heroku**: Hobby dyno
4. **Many more tools**

Apply: https://education.github.com/pack

---

## 🔧 Converting MySQL to PostgreSQL

Since free tiers use PostgreSQL, update your code:

### 1. Update `pom.xml`
```xml
<!-- Remove MySQL, add PostgreSQL -->
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
</dependency>
```

### 2. Update `application-prod.yml`
```yaml
spring:
  datasource:
    driver-class-name: org.postgresql.Driver
    url: jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}?sslmode=require
  jpa:
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
```

### 3. Update Flyway (if needed)
Flyway works with PostgreSQL automatically!

---

## 📋 Complete Free Deployment Checklist

- [ ] Sign up for Railway/Render (free)
- [ ] Push code to GitHub
- [ ] Add PostgreSQL dependency
- [ ] Deploy backend service
- [ ] Add environment variables
- [ ] Deploy frontend service
- [ ] Get free domain (Freenom or GitHub Pack)
- [ ] Configure DNS
- [ ] Test from another device
- [ ] Share your deployed URL!

---

## 💡 Pro Tips for Students

1. **Use Railway**: Best free option, $5 credit/month
2. **GitHub Student Pack**: Get free domain + credits
3. **Freenom Domain**: Free .tk, .ml domains
4. **Let's Encrypt**: Free SSL (automatic on Railway/Render)
5. **GitHub Actions**: Free CI/CD

---

## 🎯 Your Free Stack

- **Hosting**: Railway.app (FREE)
- **Database**: PostgreSQL (FREE on Railway)
- **Domain**: Freenom or GitHub Student Pack (FREE)
- **SSL**: Automatic (FREE)
- **Total Cost**: **$0/month** 🎉

---

## 🚀 Quick Start Commands

```bash
# 1. Add PostgreSQL to pom.xml
# 2. Push to GitHub
git add .
git commit -m "Ready for free deployment"
git push origin main

# 3. Go to Railway.app
# 4. Deploy from GitHub
# 5. Add PostgreSQL database
# 6. Set environment variables
# 7. Done! Your app is live for FREE!
```

---

## 📚 Resources

- **Railway Docs**: https://docs.railway.app
- **Render Docs**: https://render.com/docs
- **GitHub Student Pack**: https://education.github.com/pack
- **Freenom**: https://www.freenom.com

---

## ✅ Result

After deployment:
- ✅ Your CRM is live on the internet
- ✅ Accessible from any laptop
- ✅ FREE hosting
- ✅ FREE domain (optional)
- ✅ Perfect for your portfolio!

**Perfect for proving yourself as a B.Tech student!** 🎓🚀

---

**Next Step**: Follow Railway deployment steps above. It's the easiest and best free option!

