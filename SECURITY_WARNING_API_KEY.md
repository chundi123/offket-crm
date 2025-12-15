# ⚠️ SECURITY WARNING: API Key Exposed

## Important Security Notice

Your OpenAI API key has been shared in this conversation. For security reasons, you should:

### 1. Rotate Your API Key Immediately

1. Go to: https://platform.openai.com/api-keys
2. Find the key that was exposed
3. Click "Revoke" or delete it
4. Create a new API key
5. Update the application with the new key

### 2. Use Environment Variables (Recommended)

Instead of storing the key in `application.yml`, use environment variables:

**Windows PowerShell:**
```powershell
$env:OPENAI_API_KEY="your-new-api-key-here"
```

**Windows CMD:**
```cmd
set OPENAI_API_KEY=your-new-api-key-here
```

Then remove the key from `application.yml` and use:
```yaml
api-key: ${OPENAI_API_KEY:}
```

### 3. Never Commit API Keys to Git

- API keys should NEVER be committed to version control
- Add `application.yml` to `.gitignore` if it contains secrets
- Use environment variables or secret management tools

### 4. Monitor Your OpenAI Account

- Check your OpenAI dashboard for unusual activity
- Set up usage limits to prevent unexpected charges
- Review API usage regularly

## Current Status

✅ API key has been configured in `application.yml`
⚠️ **You should rotate this key and use environment variables instead**

## Next Steps

1. **Rotate the API key** (most important!)
2. Set up environment variable with new key
3. Remove key from `application.yml`
4. Restart application
5. Test AI Assistant

---

**Remember: API keys are like passwords - keep them secret!**

