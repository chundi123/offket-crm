import React, { useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { setUser } from '../../store/slices/authSlice';
import tokenService from '../../services/tokenService';
import useAutoLogout from '../../hooks/useAutoLogout';

/**
 * AuthProvider Component
 * Handles authentication state initialization and auto-logout
 * Should wrap the entire application
 */
const AuthProvider = ({ children }) => {
  const dispatch = useDispatch();
  const { isAuthenticated } = useSelector((state) => state.auth);

  // Initialize auth state from stored token
  useEffect(() => {
    const token = tokenService.getToken();
    
    if (token && !tokenService.isTokenExpired(token)) {
      // Token is valid, get user info from token
      const user = tokenService.getUserFromToken();
      if (user) {
        dispatch(setUser(user));
      }
    } else if (token && tokenService.isTokenExpired(token)) {
      // Token expired, try to refresh
      const refreshToken = tokenService.getRefreshToken();
      if (refreshToken) {
        // Refresh will be handled by axios interceptor
        // Just clear invalid token for now
        tokenService.clearTokens();
      }
    }
  }, [dispatch]);

  // Set up auto-logout when token expires
  useAutoLogout();

  return <>{children}</>;
};

export default AuthProvider;

