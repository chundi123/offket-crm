# OAuth2 Testing Guide

## Quick Test Checklist

### Before Testing

1. ✅ **Database Migration Applied**
   - Run the application to ensure `V8__add_oauth_support.sql` is applied
   - Or manually run the migration if Flyway is disabled

2. ✅ **OAuth2 Credentials Configured**
   - Update `application.yml` with your Google and GitHub OAuth2 credentials
   - Or set environment variables:
     ```bash
     export GOOGLE_CLIENT_ID=your-client-id
     export GOOGLE_CLIENT_SECRET=your-client-secret
     export GITHUB_CLIENT_ID=your-client-id
     export GITHUB_CLIENT_SECRET=your-client-secret
     ```

3. ✅ **OAuth2 Apps Configured**
   - Google: Redirect URI must be `http://localhost:8080/login/oauth2/code/google`
   - GitHub: Redirect URI must be `http://localhost:8080/login/oauth2/code/github`

### Testing Steps

#### Test 1: Google OAuth2 Login
1. Start backend: `mvn spring-boot:run` (or your IDE)
2. Start frontend: `npm run dev` (or `npm start`)
3. Navigate to `http://localhost:3000/login`
4. Click the "Google" button
5. You should be redirected to Google login page
6. After authentication, you should be redirected back to the app
7. You should be logged in and redirected to the sales dashboard (default role)

#### Test 2: GitHub OAuth2 Login
1. On the login page, click the "GitHub" button
2. You should be redirected to GitHub login page
3. After authentication, you should be redirected back to the app
4. You should be logged in and redirected to the sales dashboard

#### Test 3: Account Linking
1. Create a regular user account with email `test@example.com`
2. Log out
3. Use Google/GitHub OAuth2 with the same email
4. The OAuth account should be linked to the existing account
5. You should be able to log in with either method

#### Test 4: New OAuth User
1. Use OAuth2 with an email that doesn't exist in the system
2. A new user should be created automatically
3. User should have the default "SALE" role
4. User should be able to access the sales dashboard

### Expected Behavior

✅ **Success Cases:**
- OAuth buttons redirect to provider login
- After authentication, user is redirected to frontend callback page
- Token is stored in localStorage
- User is redirected to appropriate dashboard based on role
- User can access protected routes

❌ **Error Cases:**
- Invalid OAuth credentials → Error message on login page
- OAuth callback fails → Redirect to login with error message
- Missing token → Error message and redirect to login

### Debugging

#### Backend Logs
Check for:
- OAuth2 authentication success/failure
- User creation/linking
- JWT token generation
- Redirect URL construction

#### Frontend Console
Check for:
- OAuth callback parameters
- Token storage
- Redux state updates
- Navigation errors

#### Common Issues

1. **"Invalid redirect URI"**
   - Check OAuth app settings match exactly: `http://localhost:8080/login/oauth2/code/{provider}`

2. **"Client ID not found"**
   - Verify credentials in `application.yml` or environment variables

3. **"User not created"**
   - Check database migration is applied
   - Verify default "SALE" role exists
   - Check backend logs for errors

4. **"Token not received"**
   - Check OAuth2SuccessHandler logs
   - Verify frontend URL in handler matches your frontend URL
   - Check CORS configuration

5. **"Redirect loop"**
   - Clear browser cookies/localStorage
   - Check if user is already authenticated
   - Verify callback URL is correct

### Database Verification

After OAuth login, verify in database:
```sql
SELECT id, username, email, oauth_provider, oauth_provider_id, oauth_name 
FROM users 
WHERE oauth_provider IS NOT NULL;
```

Expected:
- `oauth_provider` = "GOOGLE" or "GITHUB"
- `oauth_provider_id` = Provider's user ID
- `oauth_name` = User's name from provider
- `password` = NULL (for OAuth users)

### Security Verification

1. ✅ OAuth users cannot use password login (password is NULL)
2. ✅ OAuth users can only authenticate via OAuth2
3. ✅ JWT tokens are properly generated and validated
4. ✅ User roles are correctly assigned
5. ✅ Account linking works securely (same email)

