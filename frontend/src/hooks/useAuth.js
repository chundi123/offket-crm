import { useSelector, useDispatch } from 'react-redux';
import { logout as logoutAction } from '../features/auth/store/authSlice';

/**
 * useAuth Hook
 * Custom hook for authentication state and actions
 */
export const useAuth = () => {
  const dispatch = useDispatch();
  const user = useSelector((state) => state.auth?.user);
  const isAuthenticated = useSelector((state) => state.auth?.isAuthenticated);
  const isLoading = useSelector((state) => state.auth?.isLoading);
  const error = useSelector((state) => state.auth?.error);

  const logout = async () => {
    try {
      dispatch(logoutAction());
      // Clear any stored tokens
      localStorage.removeItem('token');
      localStorage.removeItem('refreshToken');
    } catch (error) {
      console.error('Logout error:', error);
      throw error;
    }
  };

  return {
    user,
    isAuthenticated,
    isLoading,
    error,
    logout,
  };
};

export default useAuth;

