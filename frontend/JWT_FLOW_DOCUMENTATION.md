# JWT Authentication Flow Documentation

## Overview
Complete JWT authentication flow implementation with token storage, request interceptors, automatic token refresh, and auto-logout functionality.

## Flow Diagram

```
Login → Store Tokens → Request Interceptor → Token Refresh → Auto Logout
  ↓         ↓                ↓                    ↓              ↓
User    localStorage    Add Bearer Token    Refresh if 401   Logout on expiry
```

## Components

### 1. Token Service (`services/tokenService.js`)
**Purpose:** Centralized token management

**Functions:**
- `storeTokens(token, refreshToken)` - Store tokens in localStorage
- `getToken()` - Get access token
- `getRefreshToken()` - Get refresh token
- `clearTokens()` - Clear all tokens
- `decodeToken(token)` - Decode JWT token
- `isTokenExpired(token)` - Check if token is expired
- `getTokenTimeRemaining()` - Get time until expiration
- `isTokenExpiringSoon(minutes)` - Check if expiring soon
- `getUserFromToken()` - Extract user info from token

**Storage:**
- `token` - Access token
- `refreshToken` - Refresh token
- `tokenExpiry` - Token expiration timestamp

### 2. Auth Service (`services/authService.js`)
**Purpose:** Authentication operations

**Methods:**
- `login(credentials)` - Login and store tokens
- `register(userData)` - Register new user
- `logout()` - Logout and clear tokens
- `refreshToken()` - Refresh access token
- `isAuthenticated()` - Check authentication status
- `getCurrentUser()` - Get current user from token
- `forceLogout()` - Force logout and redirect

### 3. Axios Instance (`api/axiosInstance.js`)
**Purpose:** HTTP client with JWT interceptors

**Request Interceptor:**
1. Gets token from storage
2. Checks if token is expired
3. If expired, attempts refresh before request
4. Adds `Authorization: Bearer {token}` header

**Response Interceptor:**
1. Handles 401 Unauthorized responses
2. Attempts token refresh
3. Queues failed requests during refresh
4. Retries original request with new token
5. Forces logout if refresh fails

**Features:**
- Prevents multiple concurrent refresh requests
- Queues requests during token refresh
- Handles refresh token expiration
- Automatic retry of failed requests

### 4. Auto Logout Hook (`hooks/useAutoLogout.js`)
**Purpose:** Automatically logout when token expires

**Functionality:**
1. Monitors token expiration time
2. Sets up timer to refresh token 5 minutes before expiry
3. Sets up timer to logout when token expires
4. Handles token refresh before expiration
5. Cleans up timers on unmount

### 5. Auth Provider (`components/auth/AuthProvider.jsx`)
**Purpose:** Initialize auth state and setup auto-logout

**Functionality:**
1. Initializes auth state from stored token on mount
2. Sets up auto-logout hook
3. Validates token on app load
4. Handles token refresh on initialization

## Complete Flow

### Login Flow
1. User submits login form
2. `authService.login()` called
3. API returns `token` and `refreshToken`
4. `tokenService.storeTokens()` stores tokens
5. Token decoded to extract user info
6. Redux state updated with user and tokens
7. User redirected to dashboard

### Request Flow
1. Component makes API request
2. Request interceptor checks for token
3. If token exists and valid, adds to header
4. If token expired, attempts refresh first
5. Request sent with `Authorization: Bearer {token}`
6. Response received or error handled

### Token Refresh Flow
1. Request returns 401 Unauthorized
2. Response interceptor catches error
3. Checks if refresh token exists
4. Calls `authService.refreshToken()`
5. New tokens stored
6. Queued requests retried with new token
7. Original request retried

### Auto Logout Flow
1. `useAutoLogout` hook monitors token
2. Sets timer for 5 minutes before expiry
3. Attempts refresh before expiration
4. Sets timer for exact expiration time
5. If refresh fails or token expires, logout
6. Tokens cleared
7. User redirected to login

## Usage

### 1. Setup Auth Provider
```jsx
// In App.jsx or main.jsx
import AuthProvider from './components/auth/AuthProvider';

function App() {
  return (
    <Provider store={store}>
      <AuthProvider>
        <Router>
          {/* Your app routes */}
        </Router>
      </AuthProvider>
    </Provider>
  );
}
```

### 2. Login Component
```jsx
import { useDispatch } from 'react-redux';
import { login } from '../store/slices/authSlice';
import authService from '../services/authService';

const LoginPage = () => {
  const dispatch = useDispatch();
  
  const handleLogin = async (credentials) => {
    try {
      const result = await dispatch(login(credentials)).unwrap();
      // Tokens automatically stored by authSlice
      // Redirect user
    } catch (error) {
      // Handle error
    }
  };
};
```

### 3. Protected Routes
```jsx
import { useSelector } from 'react-redux';
import { Navigate } from 'react-router-dom';
import tokenService from '../services/tokenService';

const ProtectedRoute = ({ children }) => {
  const isAuthenticated = useSelector(state => state.auth.isAuthenticated);
  const token = tokenService.getToken();
  
  if (!token || !isAuthenticated) {
    return <Navigate to="/login" />;
  }
  
  return children;
};
```

### 4. Making API Calls
```jsx
import axiosInstance from '../api/axiosInstance';

// Token automatically added by interceptor
const fetchData = async () => {
  try {
    const response = await axiosInstance.get('/api/users');
    return response.data;
  } catch (error) {
    // Error handled by interceptor
    // Auto refresh and retry if 401
  }
};
```

## Security Features

### 1. Token Storage
- Tokens stored in localStorage
- Token expiry timestamp stored separately
- Secure token decoding

### 2. Automatic Refresh
- Refreshes 5 minutes before expiration
- Handles concurrent requests during refresh
- Queues requests during refresh

### 3. Error Handling
- Handles network errors
- Handles 401 Unauthorized
- Handles 403 Forbidden
- Handles refresh token expiration

### 4. Auto Logout
- Logs out when token expires
- Logs out when refresh fails
- Clears all tokens on logout
- Redirects to login page

## Configuration

### Environment Variables
```env
VITE_API_BASE_URL=http://localhost:8080
```

### Token Expiry
- Access token: Typically 15-60 minutes
- Refresh token: Typically 7-30 days
- Auto-refresh: 5 minutes before expiry

## Error Scenarios

### 1. Token Expired
- Request interceptor detects expired token
- Attempts refresh before request
- If refresh fails, forces logout

### 2. Refresh Token Expired
- Response interceptor catches 401
- Refresh attempt fails
- All tokens cleared
- User redirected to login

### 3. Network Error
- Request fails
- Error logged
- User can retry manually

### 4. Invalid Token
- Token decode fails
- Token cleared
- User redirected to login

## Best Practices

1. **Always use axiosInstance** for API calls
2. **Don't manually add Authorization header** - interceptor handles it
3. **Use tokenService** for token operations
4. **Use authService** for auth operations
5. **Wrap app with AuthProvider** for auto-logout
6. **Check isAuthenticated** before protected routes
7. **Handle errors gracefully** in components

## Testing

### Test Token Expiry
```javascript
// Manually expire token for testing
localStorage.setItem('tokenExpiry', (Date.now() - 1000).toString());
```

### Test Refresh Flow
```javascript
// Simulate 401 response
// Interceptor should automatically refresh
```

### Test Auto Logout
```javascript
// Set token expiry to 1 second
// Auto logout should trigger
```

## Troubleshooting

### Issue: Infinite refresh loop
**Solution:** Check refresh endpoint URL in interceptor

### Issue: Token not added to requests
**Solution:** Verify tokenService.getToken() returns token

### Issue: Auto logout not working
**Solution:** Ensure useAutoLogout hook is called in AuthProvider

### Issue: Refresh not working
**Solution:** Check refresh token endpoint and token format

## Summary

✅ **Login** - Tokens stored automatically
✅ **Token Storage** - Secure localStorage management
✅ **Request Interceptor** - Automatic token injection
✅ **Token Refresh** - Automatic refresh on 401
✅ **Auto Logout** - Logout on token expiration
✅ **Error Handling** - Comprehensive error management
✅ **Security** - Token validation and expiration checks

