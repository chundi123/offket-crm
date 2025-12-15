# Quick Start: AI Assistant Setup

## 🚀 Fastest Way to Set Up AI Assistant

### Method 1: Automated Setup (Easiest) ⭐

**Windows:**
1. Double-click `SETUP_OPENAI_API.bat`
2. Enter your OpenAI API key when prompted
3. Restart your application
4. Done! ✅

**Or use PowerShell:**
```powershell
.\setup-openai-api-key.ps1
```

### Method 2: Update application.yml

**Windows:**
1. Double-click `UPDATE_API_KEY.bat`
2. Enter your OpenAI API key when prompted
3. Restart your application
4. Done! ✅

**Or manually edit:**
1. Open `src/main/resources/application.yml`
2. Find the line: `api-key: ${OPENAI_API_KEY:your-openai-api-key}`
3. Replace `your-openai-api-key` with your actual key
4. Save and restart

### Method 3: Environment Variable (Best for Production)

**Windows PowerShell:**
```powershell
$env:OPENAI_API_KEY="sk-your-actual-key-here"
```

**Windows CMD:**
```cmd
set OPENAI_API_KEY=sk-your-actual-key-here
```

**Linux/Mac:**
```bash
export OPENAI_API_KEY="sk-your-actual-key-here"
```

## 📝 Get Your API Key

1. Go to: https://platform.openai.com/api-keys
2. Sign in or create account
3. Click "Create new secret key"
4. Copy the key (starts with `sk-`)

## ✅ Verify Setup

After setting up:
1. Restart your CRM application
2. Go to AI Assistant page
3. Send a test message
4. You should get a real AI response!

## 🆘 Troubleshooting

**"API key not configured" message:**
- Make sure you restarted the application after setting the key
- Check that the key is correct (starts with `sk-`)
- Verify environment variable is set (if using that method)

**Still not working?**
- See `AI_ASSISTANT_SETUP.md` for detailed troubleshooting
- Check application logs for error messages

## 💡 Tips

- **Environment variables** are better for production (more secure)
- **application.yml** is easier for development
- Use `gpt-3.5-turbo` for faster, cheaper responses
- Use `gpt-4` for better quality (more expensive)

---

**That's it! Your AI Assistant is ready to use! 🤖✨**

