# 🚂 Railway.app FREE Deployment - Step by Step

## Deploy Your CRM 100% FREE - Perfect for B.Tech Students!

---

## ⚡ Quick Start (5 Minutes)

### Step 1: Sign Up (FREE)
1. Go to: **https://railway.app**
2. Click "Start a New Project"
3. Sign up with **GitHub** (free account)
4. Verify your email

### Step 2: Deploy from GitHub
1. In Railway dashboard, click **"New Project"**
2. Select **"Deploy from GitHub repo"**
3. Authorize Railway to access your GitHub
4. Choose your **CRM repository**
5. Railway automatically detects it's a Java app and starts building!

### Step 3: Add PostgreSQL Database (FREE)
1. In your Railway project, click **"+ New"**
2. Select **"Database"** → **"PostgreSQL"**
3. Railway creates a free PostgreSQL database automatically!
4. Note: Connection details are auto-provided

### Step 4: Configure Environment Variables
1. Click on your **service** (the one you just deployed)
2. Go to **"Variables"** tab
3. Click **"New Variable"** and add these:

```bash
SPRING_PROFILES_ACTIVE=prod

# Database (Railway auto-provides these)
DB_HOST=${{Postgres.PGHOST}}
DB_PORT=${{Postgres.PGPORT}}
DB_NAME=${{Postgres.PGDATABASE}}
DB_USERNAME=${{Postgres.PGUSER}}
DB_PASSWORD=${{Postgres.PGPASSWORD}}
DB_DRIVER=org.postgresql.Driver

# JWT
JWT_SECRET=GENERATE_STRONG_SECRET_HERE_USE_OPENSSL_RAND_BASE64_64

# Email
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-gmail-app-password

# OAuth (optional)
GOOGLE_CLIENT_ID=your-google-client-id
GOOGLE_CLIENT_SECRET=your-google-secret
GITHUB_CLIENT_ID=your-github-client-id
GITHUB_CLIENT_SECRET=your-github-secret

# Frontend URL (update after deploying frontend)
FRONTEND_URL=https://your-app-name.up.railway.app
CORS_ALLOWED_ORIGINS=https://your-app-name.up.railway.app

# Server
SERVER_PORT=$PORT
```

**Important**: Replace `your-app-name` with your actual Railway app name!

### Step 5: Update Database URL
Railway provides a `DATABASE_URL`. Add this variable:

```bash
DATABASE_URL=postgresql://${{Postgres.PGUSER}}:${{Postgres.PGPASSWORD}}@${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}?sslmode=require
```

### Step 6: Wait for Deployment
- Railway builds your app automatically
- Takes 2-5 minutes
- You'll see logs in real-time
- When done, you get: `https://your-app-name.up.railway.app`

### Step 7: Deploy Frontend
1. In Railway project → **"+ New"** → **"Empty Service"**
2. Connect to your GitHub repo
3. Select the **frontend folder**
4. Settings:
   - **Build Command**: `npm install && npm run build`
   - **Start Command**: `npx serve -s dist -l $PORT`
5. Add environment variable:
   ```bash
   VITE_API_BASE_URL=https://your-backend-app.up.railway.app
   ```
6. Deploy!

---

## 🔧 Important: PostgreSQL Configuration

Since Railway uses PostgreSQL, your app needs to support it. I've already added PostgreSQL dependency to `pom.xml`.

The `application-prod.yml` now auto-detects the database type from the URL.

---

## 🌐 Get FREE Domain

### Option 1: Freenom (100% Free)
1. Go to: https://www.freenom.com
2. Search for: `offketcrm.tk` (or .ml, .ga)
3. Get it FREE for 1 year
4. In Railway → Settings → Domains → Add your domain
5. Update DNS at Freenom to point to Railway

### Option 2: GitHub Student Pack
1. Apply: https://education.github.com/pack
2. Get free Namecheap domain (1 year)
3. Get $200 DigitalOcean credit
4. Many other free tools!

---

## ✅ Verification

After deployment:
1. Visit: `https://your-app-name.up.railway.app/actuator/health`
2. Should return: `{"status":"UP"}`
3. Your app is LIVE and FREE! 🎉

---

## 📋 Checklist

- [ ] Sign up Railway.app (free)
- [ ] Deploy from GitHub
- [ ] Add PostgreSQL database (free)
- [ ] Set environment variables
- [ ] Wait for deployment
- [ ] Test health endpoint
- [ ] Deploy frontend
- [ ] Get free domain (optional)
- [ ] Share your URL!

---

## 💰 Cost: $0/month

- ✅ Railway: FREE ($5 credit/month - more than enough)
- ✅ PostgreSQL: FREE (included)
- ✅ SSL/HTTPS: FREE (automatic)
- ✅ Domain: FREE (Freenom or GitHub Pack)

**Total: $0/month** 🎉

---

## 🎓 Perfect for Your Portfolio!

This shows:
- ✅ Full-stack development
- ✅ Cloud deployment skills
- ✅ Database management
- ✅ Production deployment
- ✅ Real-world experience

**Great for job interviews and proving yourself!**

---

## 🆘 Troubleshooting

### Build Fails?
- Check Railway logs
- Ensure `pom.xml` has PostgreSQL dependency
- Verify Java version (should be 17)

### Database Connection Error?
- Check environment variables are set correctly
- Verify PostgreSQL service is running
- Check `DATABASE_URL` format

### App Not Starting?
- Check logs in Railway dashboard
- Verify all required environment variables
- Check `SERVER_PORT=$PORT` is set

---

## 📚 Resources

- **Railway Docs**: https://docs.railway.app
- **Railway Discord**: Community support
- **GitHub Student Pack**: https://education.github.com/pack

---

## 🚀 Next Steps

1. **Run**: `.\setup-free-deploy.ps1` (prepares your code)
2. **Sign Up**: https://railway.app
3. **Deploy**: Follow steps above
4. **Share**: Add to your portfolio!

**You can do this! Perfect for proving yourself as a B.Tech student!** 🎓🚀

---

**Your app will be live at**: `https://your-app-name.up.railway.app`

**Share this URL - it's completely FREE and accessible from anywhere!** 🌐

