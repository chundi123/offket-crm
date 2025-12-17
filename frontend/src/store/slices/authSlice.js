import { createSlice, createAsyncThunk } from '@reduxjs/toolkit'
import authApi from '../../api/authApi'
import tokenService from '../../services/tokenService'

// Helper function to initialize auth state from localStorage
const initializeAuthState = () => {
  const token = tokenService.getToken()
  const refreshToken = tokenService.getRefreshToken()
  
  if (token && !tokenService.isTokenExpired(token)) {
    // Token is valid, restore user from token
    const userFromToken = tokenService.getUserFromToken()
    
    // Try to get user from localStorage (has more complete info including username)
    let user = userFromToken;
    try {
      const storedUser = localStorage.getItem('user');
      if (storedUser) {
        const parsedUser = JSON.parse(storedUser);
        // Merge stored user with token user (stored user has priority for username)
        user = {
          ...userFromToken,
          ...parsedUser,
          username: parsedUser.username || userFromToken?.username,
          email: parsedUser.email || userFromToken?.email
        };
      }
    } catch (e) {
      console.error('Error reading user from localStorage:', e);
    }
    
    return {
      user: user,
      token: token,
      refreshToken: refreshToken,
      isAuthenticated: true,
      loading: false,
      error: null
    }
  }
  
  // No valid token, return unauthenticated state
  return {
    user: null,
    token: null,
    refreshToken: null,
    isAuthenticated: false,
    loading: false,
    error: null
  }
}

// Initial state
const initialState = initializeAuthState()

// Async thunks
export const login = createAsyncThunk(
  'auth/login',
  async (credentials, { rejectWithValue }) => {
    try {
      const response = await authApi.login(credentials)
      return response.data
    } catch (error) {
      console.error('Login error:', error)
      // Handle different types of errors
      if (error.response) {
        // Server responded with error status
        return rejectWithValue(error.response.data)
      } else if (error.request) {
        // Request was made but no response received
        return rejectWithValue({ message: 'Network error. Please check your connection.' })
      } else {
        // Something else happened
        return rejectWithValue({ message: error.message || 'An unknown error occurred' })
      }
    }
  }
)

export const register = createAsyncThunk(
  'auth/register',
  async (userData, { rejectWithValue }) => {
    try {
      const response = await authApi.register(userData)
      return response.data
    } catch (error) {
      console.error('Registration error:', error)
      // Handle different types of errors
      if (error.response) {
        // Server responded with error status
        return rejectWithValue(error.response.data)
      } else if (error.request) {
        // Request was made but no response received
        return rejectWithValue({ message: 'Network error. Please check your connection.' })
      } else {
        // Something else happened
        return rejectWithValue({ message: error.message || 'An unknown error occurred' })
      }
    }
  }
)

export const logout = createAsyncThunk(
  'auth/logout',
  async (_, { rejectWithValue }) => {
    try {
      await authApi.logout()
      return
    } catch (error) {
      console.error('Logout error:', error)
      // Handle different types of errors
      if (error.response) {
        // Server responded with error status
        return rejectWithValue(error.response.data)
      } else if (error.request) {
        // Request was made but no response received
        return rejectWithValue({ message: 'Network error. Please check your connection.' })
      } else {
        // Something else happened
        return rejectWithValue({ message: error.message || 'An unknown error occurred' })
      }
    }
  }
)

// Slice
const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    setUser: (state, action) => {
      state.user = action.payload
      state.isAuthenticated = true
    },
    clearAuth: (state) => {
      state.user = null
      state.token = null
      state.refreshToken = null
      state.isAuthenticated = false
      
      // Clear tokens using token service
      tokenService.clearTokens()
    },
    setTokens: (state, action) => {
      state.token = action.payload.token
      state.refreshToken = action.payload.refreshToken || state.refreshToken
      
      // Store tokens using token service
      tokenService.storeTokens(action.payload.token, action.payload.refreshToken)
    },
    initializeAuth: (state) => {
      // Re-initialize auth state from localStorage
      const token = tokenService.getToken()
      const refreshToken = tokenService.getRefreshToken()
      
      if (token && !tokenService.isTokenExpired(token)) {
        const user = tokenService.getUserFromToken()
        state.user = user
        state.token = token
        state.refreshToken = refreshToken
        state.isAuthenticated = true
      } else {
        // Token expired or doesn't exist
        state.user = null
        state.token = null
        state.refreshToken = null
        state.isAuthenticated = false
        if (token) {
          // Clear expired token
          tokenService.clearTokens()
        }
      }
    }
  },
  extraReducers: (builder) => {
    builder
      // Login
      .addCase(login.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(login.fulfilled, (state, action) => {
        state.loading = false
        state.isAuthenticated = true
        
        // Clear previous tokens before storing new ones (prevent conflicts when switching users)
        tokenService.clearTokens()
        
        // Handle roles - ensure it's an array
        let roles = action.payload.roles || [];
        if (typeof roles === 'string') {
          roles = [roles];
        } else if (!Array.isArray(roles)) {
          roles = [];
        }
        
        // Clean up role names (remove "ROLE_" prefix)
        roles = roles.map(role => {
          if (typeof role === 'string') {
            return role.replace(/^ROLE_/, '').toUpperCase();
          }
          return role;
        });
        
        // The backend AuthResponse contains user fields directly
        state.user = {
          id: action.payload.id || action.payload.user?.id,
          username: action.payload.username || action.payload.user?.username,
          email: action.payload.email || action.payload.user?.email,
          name: action.payload.name || action.payload.user?.name,
          roles: roles,
          registrationCode: action.payload.registrationCode // Include registration code for admins
        }
        state.token = action.payload.token
        state.refreshToken = action.payload.refreshToken || null
        
        // Store user info in localStorage for persistence
        try {
          localStorage.setItem('user', JSON.stringify(state.user));
        } catch (e) {
          console.error('Error storing user in localStorage:', e);
        }
        
        // Store tokens using token service
        tokenService.storeTokens(action.payload.token, action.payload.refreshToken)
        
        console.log('Login fulfilled - User set:', state.user);
      })
      .addCase(login.rejected, (state, action) => {
        state.loading = false
        // Extract error message from payload
        const errorPayload = action.payload
        state.error = {
          message: errorPayload?.message || errorPayload?.error || 'Invalid email or password. Please try again.',
          error: errorPayload?.error,
          status: errorPayload?.status
        }
      })
      // Register
      .addCase(register.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(register.fulfilled, (state, action) => {
        state.loading = false
        state.error = null
        state.isAuthenticated = true
        
        // Handle roles - ensure it's an array
        let roles = action.payload.roles || [];
        if (typeof roles === 'string') {
          roles = [roles];
        } else if (!Array.isArray(roles)) {
          roles = [];
        }
        
        // Clean up role names (remove "ROLE_" prefix)
        roles = roles.map(role => {
          if (typeof role === 'string') {
            return role.replace(/^ROLE_/, '').toUpperCase();
          }
          return role;
        });
        
        // Store user data and tokens after registration
        state.user = {
          id: action.payload.id || action.payload.user?.id,
          username: action.payload.username || action.payload.user?.username,
          email: action.payload.email || action.payload.user?.email,
          roles: roles
        }
        state.token = action.payload.token || action.payload.accessToken
        state.refreshToken = action.payload.refreshToken
        
        // Store tokens using token service
        if (state.token) {
          tokenService.storeTokens(state.token, state.refreshToken)
        }
      })
      .addCase(register.rejected, (state, action) => {
        state.loading = false
        // Extract error message from payload
        const errorPayload = action.payload
        state.error = {
          message: errorPayload?.message || errorPayload?.error || 'Registration failed. Please try again.',
          error: errorPayload?.error,
          status: errorPayload?.status
        }
      })
      // Logout
      .addCase(logout.fulfilled, (state) => {
        state.user = null
        state.token = null
        state.refreshToken = null
        state.isAuthenticated = false
        localStorage.removeItem('token')
        localStorage.removeItem('refreshToken')
      })
      .addCase(logout.rejected, (state) => {
        // Even if logout fails on server, clear local state
        state.user = null
        state.token = null
        state.refreshToken = null
        state.isAuthenticated = false
        localStorage.removeItem('token')
        localStorage.removeItem('refreshToken')
      })
  }
})

export const { setUser, clearAuth, setTokens, initializeAuth } = authSlice.actions

// Selectors
export const selectCurrentUser = (state) => state.auth.user
export const selectIsAuthenticated = (state) => state.auth.isAuthenticated
export const selectAuthLoading = (state) => state.auth.loading
export const selectAuthError = (state) => state.auth.error

export default authSlice.reducer