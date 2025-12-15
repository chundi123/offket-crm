# AI Assistant Setup Guide

The AI Assistant now uses real AI (OpenAI GPT) to provide intelligent responses like ChatGPT!

## ✅ What's Been Implemented

1. **Backend API Endpoint**: `/api/ai/chat` - Real AI chat endpoint
2. **OpenAI Integration**: Connects to OpenAI API for intelligent responses
3. **Conversation History**: Maintains context from previous messages
4. **Frontend Integration**: Updated AI Assistant page to use real AI

## 🔧 Setup Instructions

### Step 1: Get OpenAI API Key

1. Go to [OpenAI Platform](https://platform.openai.com/)
2. Sign up or log in
3. Navigate to [API Keys](https://platform.openai.com/api-keys)
4. Click "Create new secret key"
5. Copy the API key (you won't be able to see it again!)

### Step 2: Configure API Key

**Option A: Environment Variable (Recommended)**
```bash
# Windows PowerShell
$env:OPENAI_API_KEY="your-api-key-here"

# Windows CMD
set OPENAI_API_KEY=your-api-key-here

# Linux/Mac
export OPENAI_API_KEY=your-api-key-here
```

**Option B: application.yml**
Edit `src/main/resources/application.yml`:
```yaml
ai:
  openai:
    api-key: your-api-key-here
    model: gpt-3.5-turbo  # or gpt-4 for better responses
    temperature: 0.7
    max-tokens: 2000
```

### Step 3: Restart Application

After setting the API key, restart your Spring Boot application.

## 🎯 Features

- **Real AI Responses**: Uses OpenAI GPT models for intelligent answers
- **CRM Context**: AI understands CRM context (sales, leads, deals, etc.)
- **Conversation History**: Maintains context from previous messages (last 10 messages)
- **Error Handling**: Graceful fallback if API is not configured
- **Token Usage**: Tracks token usage for cost monitoring

## 📝 API Configuration Options

You can customize the AI behavior in `application.yml`:

```yaml
ai:
  openai:
    api-key: ${OPENAI_API_KEY:your-openai-api-key}
    model: ${OPENAI_MODEL:gpt-3.5-turbo}  # Options: gpt-3.5-turbo, gpt-4, gpt-4-turbo
    api-url: ${OPENAI_API_URL:https://api.openai.com/v1/chat/completions}
    temperature: ${OPENAI_TEMPERATURE:0.7}  # 0.0-2.0 (higher = more creative)
    max-tokens: ${OPENAI_MAX_TOKENS:2000}  # Maximum response length
```

### Model Options:
- **gpt-3.5-turbo**: Fast and cost-effective (recommended for most use cases)
- **gpt-4**: More capable but slower and more expensive
- **gpt-4-turbo**: Latest GPT-4 with better performance

### Temperature:
- **0.0-0.3**: More focused and deterministic
- **0.7**: Balanced (default)
- **1.0-2.0**: More creative and varied

## 💰 Cost Considerations

OpenAI charges per token used:
- **gpt-3.5-turbo**: ~$0.0015 per 1K tokens (input) + $0.002 per 1K tokens (output)
- **gpt-4**: ~$0.03 per 1K tokens (input) + $0.06 per 1K tokens (output)

A typical conversation uses 500-2000 tokens per exchange.

## 🔒 Security Notes

1. **Never commit API keys to Git** - Use environment variables
2. **Rotate keys regularly** - Change API keys periodically
3. **Monitor usage** - Check OpenAI dashboard for usage and costs
4. **Set usage limits** - Configure spending limits in OpenAI dashboard

## 🐛 Troubleshooting

### "API key not configured" message
- Check that `OPENAI_API_KEY` environment variable is set
- Or verify `ai.openai.api-key` in `application.yml`
- Restart the application after setting the key

### "Error calling OpenAI API"
- Verify your API key is valid
- Check your internet connection
- Ensure you have credits in your OpenAI account
- Check application logs for detailed error messages

### Slow responses
- Consider using `gpt-3.5-turbo` instead of `gpt-4` for faster responses
- Reduce `max-tokens` to limit response length
- Check your network connection

## 📚 Example Usage

Once configured, the AI Assistant can help with:
- "Show me my best leads for this week"
- "What is the status of my current deals?"
- "Generate a summary of this month's sales performance"
- "What meetings do I have today?"
- "How can I improve my conversion rate?"
- General CRM questions and best practices

## 🚀 Next Steps

1. Set up your OpenAI API key
2. Test the AI Assistant in the application
3. Monitor usage and costs
4. Adjust temperature and model settings as needed

Enjoy your intelligent AI Assistant! 🤖✨

