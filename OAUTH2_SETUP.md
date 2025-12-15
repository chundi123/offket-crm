# OAuth2 Social Login Setup Guide

This guide explains how to set up OAuth2 social login (Google and GitHub) for the CRM application.

## Backend Configuration

### 1. Google OAuth2 Setup

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select an existing one
3. Enable the Google+ API
4. Go to "Credentials" → "Create Credentials" → "OAuth 2.0 Client ID"
5. Configure the OAuth consent screen:
   - Application name: Your CRM name
   - User support email: Your email
   - Authorized domains: Your domain (or localhost for development)
6. Create OAuth 2.0 Client ID:
   - Application type: Web application
   - Name: CRM Web Client
   - Authorized JavaScript origins: `http://localhost:8080`
   - Authorized redirect URIs: `http://localhost:8080/login/oauth2/code/google`
7. Copy the Client ID and Client Secret

### 2. GitHub OAuth2 Setup

1. Go to [GitHub Developer Settings](https://github.com/settings/developers)
2. Click "New OAuth App"
3. Fill in the application details:
   - Application name: Your CRM name
   - Homepage URL: `http://localhost:8080`
   - Authorization callback URL: `http://localhost:8080/login/oauth2/code/github`
4. Click "Register application"
5. Copy the Client ID and Client Secret

### 3. Update application.yml

Update the `application.yml` file with your OAuth2 credentials:

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: YOUR_GOOGLE_CLIENT_ID
            client-secret: YOUR_GOOGLE_CLIENT_SECRET
          github:
            client-id: YOUR_GITHUB_CLIENT_ID
            client-secret: YOUR_GITHUB_CLIENT_SECRET
```

**OR** use environment variables:

```bash
export GOOGLE_CLIENT_ID=your-google-client-id
export GOOGLE_CLIENT_SECRET=your-google-client-secret
export GITHUB_CLIENT_ID=your-github-client-id
export GITHUB_CLIENT_SECRET=your-github-client-secret
```

## Frontend Configuration

The frontend is already configured to work with OAuth2. The OAuth buttons on the login page will redirect to the backend OAuth2 endpoints.

## How It Works

1. User clicks "Google" or "GitHub" button on the login page
2. Frontend redirects to backend OAuth2 endpoint: `/oauth2/authorization/{provider}`
3. Spring Security redirects to the OAuth provider (Google/GitHub)
4. User authenticates with the provider
5. Provider redirects back to: `/login/oauth2/code/{provider}`
6. Spring Security processes the OAuth2 callback
7. `OAuth2SuccessHandler` creates/links user account and generates JWT token
8. User is redirected to frontend callback page with token in URL
9. Frontend stores token and redirects to appropriate dashboard

## Database Changes

The migration `V8__add_oauth_support.sql` adds the following fields to the `users` table:
- `oauth_provider` - The OAuth provider (GOOGLE, GITHUB, etc.)
- `oauth_provider_id` - The user's ID from the OAuth provider
- `oauth_name` - The user's name from the OAuth provider
- `oauth_picture_url` - The user's profile picture URL
- `password` - Made nullable (OAuth users don't have passwords)

## User Creation

- New OAuth users are automatically created with the default "SALE" role
- If a user with the same email already exists, the OAuth account is linked to the existing account
- OAuth users can be identified by having a non-null `oauth_provider` field

## Testing

1. Start the backend server
2. Start the frontend server
3. Navigate to the login page
4. Click "Google" or "GitHub" button
5. Complete OAuth authentication
6. You should be redirected to the appropriate dashboard

## Troubleshooting

### "Invalid redirect URI" error
- Make sure the redirect URI in your OAuth provider settings matches exactly: `http://localhost:8080/login/oauth2/code/{provider}`

### "Client ID not found" error
- Verify your client ID and secret are correctly set in `application.yml` or environment variables

### OAuth callback not working
- Check that the frontend URL in `OAuth2SuccessHandler` matches your frontend URL
- Verify CORS is properly configured in `SecurityConfig`

### User not created
- Check backend logs for errors
- Verify database migration `V8__add_oauth_support.sql` has been applied
- Ensure the default "SALE" role exists in the database

