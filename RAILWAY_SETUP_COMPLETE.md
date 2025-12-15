# ✅ Railway Setup - Complete Configuration

## Your Deployment Information

- **GitHub**: chundi123
- **Email**: chandramohan4854@gmail.com
- **App Name**: offket-crm
- **Backend URL**: https://offket-crm.up.railway.app (after deployment)
- **Frontend URL**: https://offket-crm-frontend.up.railway.app (after deployment)

---

## 🔑 Environment Variables for Railway

Copy these into Railway → Your Service → Variables:

### Database (Railway Auto-Provides - Just Copy These)
```
DB_HOST=${{Postgres.PGHOST}}
DB_PORT=${{Postgres.PGPORT}}
DB_NAME=${{Postgres.PGDATABASE}}
DB_USERNAME=${{Postgres.PGUSER}}
DB_PASSWORD=${{Postgres.PGPASSWORD}}
DB_DRIVER=org.postgresql.Driver
DATABASE_URL=postgresql://${{Postgres.PGUSER}}:${{Postgres.PGPASSWORD}}@${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}?sslmode=require
```

### Application
```
SPRING_PROFILES_ACTIVE=prod
SERVER_PORT=$PORT
```

### JWT Secret
```
JWT_SECRET=REPLACE_WITH_GENERATED_SECRET
```
*(I'll generate this once you get App Password)*

### Email Configuration
```
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=chandramohan4854@gmail.com
MAIL_PASSWORD=YOUR_APP_PASSWORD_HERE
```
*(Replace with your App Password)*

### Frontend URL (Update After Deploying Frontend)
```
FRONTEND_URL=https://offket-crm-frontend.up.railway.app
CORS_ALLOWED_ORIGINS=https://offket-crm-frontend.up.railway.app
```

### Optional - OAuth (If Using)
```
GOOGLE_CLIENT_ID=
GOOGLE_CLIENT_SECRET=
GITHUB_CLIENT_ID=
GITHUB_CLIENT_SECRET=
```

---

## 🚀 Quick Deployment Steps

### 1. Get Gmail App Password
- See `GET_APP_PASSWORD.md`
- Share the 16-character password with me

### 2. Push to GitHub
```bash
# If repo doesn't exist, create it on GitHub first
git remote add origin https://github.com/chundi123/offket-crm.git
git push -u origin main
```

### 3. Deploy on Railway
1. Sign up: https://railway.app (with GitHub)
2. New Project → Deploy from GitHub
3. Select: offket-crm repository
4. Wait for deployment

### 4. Add PostgreSQL
1. Railway project → "+ New" → "Database" → "PostgreSQL"
2. Railway creates it automatically

### 5. Set Environment Variables
- Copy all variables from above
- Paste into Railway → Variables
- Replace `YOUR_APP_PASSWORD_HERE` with actual App Password
- Replace `REPLACE_WITH_GENERATED_SECRET` with generated JWT secret

### 6. Deploy Frontend
1. Railway → "+ New" → "Empty Service"
2. Connect GitHub → Select "frontend" folder
3. Build: `npm install && npm run build`
4. Start: `npx serve -s dist -l $PORT`
5. Add: `VITE_API_BASE_URL=https://offket-crm.up.railway.app`

---

## 📝 Next Action Required

**Get Gmail App Password and share it with me!**

Then I'll:
1. Generate JWT secret
2. Give you exact commands
3. Guide you through Railway setup
4. Help with domain and Google submission

---

**Everything else is ready! Just need the App Password!** 🚀

