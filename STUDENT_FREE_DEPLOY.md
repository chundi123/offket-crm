# 🎓 FREE Deployment for B.Tech Students

## Deploy Your CRM 100% FREE - Perfect for Your Portfolio!

---

## 🎯 Quick Start: Railway.app (Recommended)

### Why Railway for Students?
- ✅ **$5 free credit/month** (more than enough)
- ✅ **Free PostgreSQL** database
- ✅ **Automatic HTTPS**
- ✅ **One-click deployment**
- ✅ **Perfect for portfolio projects**

### 5-Minute Setup:

1. **Sign Up**: https://railway.app (use GitHub)
2. **Deploy**: Connect your GitHub repo
3. **Add Database**: Click "+ New" → PostgreSQL (free)
4. **Set Variables**: Add environment variables
5. **Done!**: Your app is live at `your-app.up.railway.app`

**That's it! Completely FREE!**

---

## 📝 Detailed Steps

### Step 1: Prepare Code for PostgreSQL

Since Railway uses PostgreSQL (not MySQL), update your code:

**Update `pom.xml`**:
```xml
<!-- Add this dependency -->
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

**Update `application-prod.yml`**:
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

### Step 2: Push to GitHub
```bash
git add .
git commit -m "Ready for Railway deployment"
git push origin main
```

### Step 3: Deploy on Railway
1. Go to https://railway.app
2. Click "Start a New Project"
3. Select "Deploy from GitHub repo"
4. Choose your CRM repository
5. Railway auto-builds and deploys!

### Step 4: Add PostgreSQL Database
1. In Railway project → "+ New"
2. Select "Database" → "PostgreSQL"
3. Railway creates it automatically (FREE!)

### Step 5: Set Environment Variables
In Railway → Your Service → Variables, add:

```bash
SPRING_PROFILES_ACTIVE=prod
DB_HOST=${{Postgres.PGHOST}}
DB_PORT=${{Postgres.PGPORT}}
DB_NAME=${{Postgres.PGDATABASE}}
DB_USERNAME=${{Postgres.PGUSER}}
DB_PASSWORD=${{Postgres.PGPASSWORD}}
JWT_SECRET=GENERATE_STRONG_SECRET
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password
FRONTEND_URL=https://your-app.up.railway.app
CORS_ALLOWED_ORIGINS=https://your-app.up.railway.app
```

### Step 6: Deploy Frontend
1. In Railway → "+ New" → "Empty Service"
2. Connect frontend folder from GitHub
3. Settings:
   - Build: `npm install && npm run build`
   - Start: `npx serve -s dist -l $PORT`
4. Deploy!

---

## 🌐 Get FREE Domain

### Option 1: Freenom (100% Free)
1. Go to: https://www.freenom.com
2. Search: `offketcrm.tk` (or .ml, .ga)
3. Get it FREE for 1 year
4. Point DNS to Railway URL

### Option 2: GitHub Student Pack
1. Apply: https://education.github.com/pack
2. Get free Namecheap domain
3. Get $200 DigitalOcean credit
4. Many other free tools!

---

## 🎁 Bonus: GitHub Student Pack Benefits

As a B.Tech student, you get:
- ✅ **Free Domain**: Namecheap (1 year)
- ✅ **$200 DigitalOcean**: 4 months free hosting
- ✅ **Free Heroku**: Hobby dyno
- ✅ **Free Canva Pro**: Design tools
- ✅ **Free JetBrains**: IDE licenses
- ✅ **And 100+ more tools!**

**Apply Now**: https://education.github.com/pack

---

## 📋 Complete Checklist

- [ ] Sign up Railway.app (free)
- [ ] Push code to GitHub
- [ ] Add PostgreSQL dependency
- [ ] Deploy backend on Railway
- [ ] Add PostgreSQL database
- [ ] Set environment variables
- [ ] Deploy frontend on Railway
- [ ] Get free domain (optional)
- [ ] Test from another device
- [ ] Add to your portfolio!

---

## 💰 Cost Breakdown

- **Railway**: FREE ($5 credit/month)
- **PostgreSQL**: FREE (included)
- **Domain**: FREE (Freenom or GitHub Pack)
- **SSL**: FREE (automatic)
- **Total**: **$0/month** 🎉

---

## 🚀 Your Deployment URL

After deployment, you'll get:
- Backend: `https://your-app.up.railway.app`
- Frontend: `https://your-frontend.up.railway.app`

**Share this URL in your portfolio!**

---

## 🎓 Perfect for Your Portfolio

This deployment shows:
- ✅ Full-stack development skills
- ✅ Cloud deployment knowledge
- ✅ Database management
- ✅ Production-ready application
- ✅ Real-world project experience

**Great for job interviews and proving your skills!**

---

## 🆘 Need Help?

- **Railway Docs**: https://docs.railway.app
- **Railway Discord**: Community support
- **GitHub Issues**: Ask questions

---

## ✅ Next Steps

1. **Read**: `FREE_DEPLOYMENT_GUIDE.md` (detailed guide)
2. **Sign Up**: Railway.app
3. **Deploy**: Follow steps above
4. **Share**: Add to your portfolio!

**You can do this! Perfect for proving yourself as a B.Tech student!** 🎓🚀

