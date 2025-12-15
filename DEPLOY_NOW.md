# 🚀 Deploy Now - Step by Step

## Your Information:
- GitHub: **chundi123**
- Email: **chandramohan4854@gmail.com**
- App: **offket-crm**
- JWT Secret: **Generated** ✅

---

## ⚠️ First: Get Gmail App Password

**You shared your regular password, but we need App Password!**

1. Go to: **https://myaccount.google.com/apppasswords**
2. Sign in
3. Select "Mail" → "Other (Custom name)" → "Offket CRM"
4. Generate → Copy 16-character password
5. **Share it with me**

**See `QUICK_APP_PASSWORD.md` for detailed steps.**

---

## 🚀 Deployment Steps

### Step 1: Push to GitHub

**If you don't have a repository yet:**
1. Go to: https://github.com/new
2. Repository name: `offket-crm`
3. Make it **Private** (or Public - your choice)
4. Click "Create repository"

**Then run these commands:**
```bash
git remote add origin https://github.com/chundi123/offket-crm.git
git branch -M main
git push -u origin main
```

---

### Step 2: Sign Up Railway (2 minutes)

1. Go to: **https://railway.app**
2. Click **"Start a New Project"**
3. Click **"Login with GitHub"**
4. Authorize Railway
5. **Done!** (Completely FREE)

---

### Step 3: Deploy Backend

1. In Railway dashboard → **"New Project"**
2. Select **"Deploy from GitHub repo"**
3. Choose **"offket-crm"** repository
4. Railway automatically:
   - Detects Java app
   - Builds it
   - Starts deployment
5. Wait 2-5 minutes
6. **Your backend is live!**

---

### Step 4: Add PostgreSQL Database (FREE)

1. In your Railway project → **"+ New"**
2. Select **"Database"** → **"PostgreSQL"**
3. Railway creates it automatically (FREE!)
4. **Done!**

---

### Step 5: Set Environment Variables

1. Click on your **service** (the backend)
2. Go to **"Variables"** tab
3. Click **"New Variable"** for each

**Copy from `FINAL_RAILWAY_CONFIG.txt`** (I created this for you)

**Important:**
- Replace `REPLACE_WITH_YOUR_APP_PASSWORD` with your actual App Password
- All other values are ready to copy-paste!

---

### Step 6: Deploy Frontend

1. Railway project → **"+ New"** → **"Empty Service"**
2. Connect to GitHub → Select **"offket-crm"** repo
3. **Root Directory**: Set to `frontend`
4. Settings:
   - **Build Command**: `npm install && npm run build`
   - **Start Command**: `npx serve -s dist -l $PORT`
5. Add environment variable:
   ```
   VITE_API_BASE_URL=https://offket-crm.up.railway.app
   ```
   (Replace with your actual backend URL from Railway)
6. Deploy!

---

### Step 7: Get FREE Domain (Optional)

**Option 1: Freenom (100% Free)**
1. Go to: https://www.freenom.com
2. Search: `offketcrm.tk`
3. Get it FREE
4. In Railway → Settings → Domains → Add domain
5. Update DNS at Freenom

**Option 2: GitHub Student Pack**
1. Apply: https://education.github.com/pack
2. Get free Namecheap domain
3. Point to Railway

---

### Step 8: Make It Searchable on Google

1. Get domain (Freenom or GitHub Pack)
2. Point DNS to Railway URL
3. Go to: https://search.google.com/search-console
4. Add property → Your domain
5. Verify ownership
6. Submit sitemap
7. Wait 1-2 weeks for Google to index

---

## ✅ Checklist

- [ ] Get Gmail App Password
- [ ] Create GitHub repository (if needed)
- [ ] Push code to GitHub
- [ ] Sign up Railway
- [ ] Deploy backend
- [ ] Add PostgreSQL database
- [ ] Set environment variables
- [ ] Deploy frontend
- [ ] Get free domain (optional)
- [ ] Submit to Google (optional)

---

## 🎯 Your URLs (After Deployment)

- **Backend**: `https://offket-crm.up.railway.app`
- **Frontend**: `https://offket-crm-frontend.up.railway.app`
- **Health Check**: `https://offket-crm.up.railway.app/actuator/health`

---

## 📞 Next Action

**Get Gmail App Password and share it!**

Then I'll:
1. ✅ Update Railway config with App Password
2. ✅ Give you exact commands
3. ✅ Help with any issues
4. ✅ Guide you through domain setup

---

**Everything is ready! Just need the App Password!** 🚀

