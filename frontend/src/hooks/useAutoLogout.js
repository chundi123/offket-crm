import { useEffect, useRef } from 'react';
import { useDispatch } from 'react-redux';
import { logout } from '../store/slices/authSlice';
import tokenService from '../services/tokenService';
import authService from '../services/authService';

/**
 * useAutoLogout Hook
 * Automatically logs out user when token expires
 * Also handles token refresh before expiration
 */
const useAutoLogout = () => {
  const dispatch = useDispatch();
  const logoutTimerRef = useRef(null);
  const refreshTimerRef = useRef(null);

  useEffect(() => {
    const token = tokenService.getToken();
    const refreshToken = tokenService.getRefreshToken();

    // If no token, nothing to do
    if (!token) {
      return;
    }

    // Check if token is already expired
    if (tokenService.isTokenExpired(token)) {
      // Token already expired, try to refresh
      if (refreshToken) {
        authService
          .refreshToken()
          .then(() => {
            // Token refreshed, set up new timers
            setupTimers();
          })
          .catch(() => {
            // Refresh failed, logout
            dispatch(logout());
            authService.forceLogout();
          });
      } else {
        // No refresh token, logout immediately
        dispatch(logout());
        authService.forceLogout();
      }
      return;
    }

    // Set up timers for token expiration and refresh
    setupTimers();

    // Cleanup function
    return () => {
      if (logoutTimerRef.current) {
        clearTimeout(logoutTimerRef.current);
      }
      if (refreshTimerRef.current) {
        clearTimeout(refreshTimerRef.current);
      }
    };
  }, [dispatch]);

  const setupTimers = () => {
    const timeRemaining = tokenService.getTokenTimeRemaining();
    const refreshToken = tokenService.getRefreshToken();

    // Clear existing timers
    if (logoutTimerRef.current) {
      clearTimeout(logoutTimerRef.current);
    }
    if (refreshTimerRef.current) {
      clearTimeout(refreshTimerRef.current);
    }

    // Set timer to refresh token 5 minutes before expiration
    const refreshTime = timeRemaining - 5 * 60 * 1000; // 5 minutes before expiry
    if (refreshTime > 0 && refreshToken) {
      refreshTimerRef.current = setTimeout(async () => {
        try {
          await authService.refreshToken();
          // Token refreshed, set up new timers
          setupTimers();
        } catch (error) {
          console.error('Auto-refresh failed:', error);
          // If refresh fails, logout when token expires
          logoutTimerRef.current = setTimeout(() => {
            dispatch(logout());
            authService.forceLogout();
          }, timeRemaining);
        }
      }, refreshTime);
    }

    // Set timer to logout when token expires
    if (timeRemaining > 0) {
      logoutTimerRef.current = setTimeout(() => {
        // Try to refresh one last time before logging out
        if (refreshToken) {
          authService
            .refreshToken()
            .then(() => {
              // Token refreshed, set up new timers
              setupTimers();
            })
            .catch(() => {
              // Refresh failed, logout
              dispatch(logout());
              authService.forceLogout();
            });
        } else {
          // No refresh token, logout
          dispatch(logout());
          authService.forceLogout();
        }
      }, timeRemaining);
    }
  };
};

export default useAutoLogout;
