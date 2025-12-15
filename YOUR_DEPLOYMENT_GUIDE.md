# 🚀 Your Personal Deployment Guide

## Your Information:
- **GitHub Username**: chundi123
- **Email**: chandramohan4854@gmail.com
- **App Name**: offket-crm
- **Gmail App Password**: (Need to get this - see GET_APP_PASSWORD.md)

---

## 📋 Step-by-Step Deployment

### STEP 1: Get Gmail App Password ⚠️ IMPORTANT

**You gave me your regular password, but we need App Password!**

1. Go to: https://myaccount.google.com/apppasswords
2. Sign in
3. Select "Mail" → "Other (Custom name)" → Type "Offket CRM"
4. Click "Generate"
5. Copy the 16-character password
6. **Share it with me** (I'll use it in Railway, not in code)

**See `GET_APP_PASSWORD.md` for detailed steps.**

---

### STEP 2: Connect to GitHub

I'll set this up for you. Just need to know:
- Do you have a repository named `crm` or similar on GitHub?
- Or should I guide you to create a new one?

**Commands I'll give you:**
```bash
git remote add origin https://github.com/chundi123/YOUR_REPO_NAME.git
git push -u origin main
```

---

### STEP 3: Sign Up Railway (2 minutes)

1. Go to: **https://railway.app**
2. Click **"Start a New Project"**
3. Click **"Login with GitHub"**
4. Authorize Railway
5. **Done!** (Completely FREE)

---

### STEP 4: Deploy Backend

1. In Railway → **"New Project"**
2. **"Deploy from GitHub repo"**
3. Select your repository
4. Railway auto-deploys!

---

### STEP 5: Add Database (FREE)

1. In Railway project → **"+ New"**
2. **"Database"** → **"PostgreSQL"**
3. Railway creates it automatically (FREE!)

---

### STEP 6: Set Environment Variables

I'll give you exact values to set in Railway:

**Database (Railway auto-provides):**
```
DB_HOST=${{Postgres.PGHOST}}
DB_PORT=${{Postgres.PGPORT}}
DB_NAME=${{Postgres.PGDATABASE}}
DB_USERNAME=${{Postgres.PGUSER}}
DB_PASSWORD=${{Postgres.PGPASSWORD}}
DB_DRIVER=org.postgresql.Driver
```

**Application:**
```
SPRING_PROFILES_ACTIVE=prod
SERVER_PORT=$PORT
```

**JWT (I'll generate for you):**
```
JWT_SECRET=GENERATED_SECRET_HERE
```

**Email:**
```
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=chandramohan4854@gmail.com
MAIL_PASSWORD=YOUR_APP_PASSWORD_HERE
```

**Frontend (update after deploying frontend):**
```
FRONTEND_URL=https://offket-crm.up.railway.app
CORS_ALLOWED_ORIGINS=https://offket-crm.up.railway.app
```

---

### STEP 7: Deploy Frontend

1. Railway → **"+ New"** → **"Empty Service"**
2. Connect GitHub repo
3. Select **"frontend"** folder
4. Build: `npm install && npm run build`
5. Start: `npx serve -s dist -l $PORT`
6. Add variable: `VITE_API_BASE_URL=https://your-backend-url.up.railway.app`

---

### STEP 8: Get FREE Domain

**Option 1: Freenom (100% Free)**
1. Go to: https://www.freenom.com
2. Search: `offketcrm.tk`
3. Get it FREE
4. Point DNS to Railway

**Option 2: GitHub Student Pack**
1. Apply: https://education.github.com/pack
2. Get free Namecheap domain
3. Point to Railway

---

### STEP 9: Make It Searchable on Google

1. Get domain (Freenom or GitHub Pack)
2. Point DNS to Railway URL
3. Submit to Google Search Console
4. Wait 1-2 weeks for indexing

---

## 🎯 Next Steps

1. **Get Gmail App Password** (see GET_APP_PASSWORD.md)
2. **Share App Password with me**
3. **I'll generate JWT secret**
4. **I'll give you exact Railway commands**
5. **Deploy!**

---

## 📞 What I Need Now

1. ✅ GitHub Username: chundi123
2. ✅ Email: chandramohan4854@gmail.com
3. ⏳ **Gmail App Password**: (Need to get this)
4. ✅ App Name: offket-crm

**Once you get the App Password, share it and I'll set everything up!**

