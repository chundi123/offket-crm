import { useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { initializeAuth } from '../store/slices/authSlice';
import { isTokenExpired } from '../utils/authUtils';

/**
 * Custom hook to periodically check authentication status
 * and logout user if token is expired
 */
const useAuthCheck = (interval = 60000) => { // Check every minute by default
  const dispatch = useDispatch();
  const { token } = useSelector(state => state.auth);

  useEffect(() => {
    // Initialize auth status immediately on mount
    dispatch(initializeAuth());

    // Set up interval to check auth status
    const intervalId = setInterval(() => {
      dispatch(initializeAuth());
      
      // If token is expired, trigger logout
      if (token && isTokenExpired(token)) {
        // We don't dispatch logout here because it's handled by axios interceptors
        // and the useAutoLogout hook
      }
    }, interval);

    // Clean up interval on unmount
    return () => clearInterval(intervalId);
  }, [dispatch, token, interval]);
};

export default useAuthCheck;