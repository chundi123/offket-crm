import React, { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { useDispatch } from 'react-redux';
import { setUser, setTokens } from '../../store/slices/authSlice';
import tokenService from '../../services/tokenService';
import { Spinner } from '../../components/ui/Loader';
import Toast from '../../components/ui/Toast';

const OAuth2CallbackPage = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const handleOAuthCallback = async () => {
      try {
        // Debug logging
        console.log('OAuth2CallbackPage - URL params:', {
          token: searchParams.get('token') ? 'present' : 'missing',
          userId: searchParams.get('userId'),
          email: searchParams.get('email'),
          roles: searchParams.get('roles'),
          error: searchParams.get('error'),
        });

        const token = searchParams.get('token');
        const refreshToken = searchParams.get('refreshToken');
        const userId = searchParams.get('userId');
        const email = searchParams.get('email');
        const username = searchParams.get('username');
        const provider = searchParams.get('provider');
        const rolesParam = searchParams.get('roles');
        const errorParam = searchParams.get('error');
        const errorMessage = searchParams.get('message');
        
        // Parse roles
        const roles = rolesParam ? rolesParam.split(',') : [];

        if (errorParam) {
          console.error('OAuth error:', errorMessage);
          setError(errorMessage || 'OAuth authentication failed');
          setLoading(false);
          setTimeout(() => {
            navigate('/login');
          }, 3000);
          return;
        }

        // If no token, check if we should redirect to registration
        // This shouldn't happen if backend is working correctly, but handle it
        if (!token) {
          console.warn('No token received in callback - checking if registration needed');
          // If we have userId and email, redirect to registration
          if (userId && email) {
            const providerId = searchParams.get('providerId');
            const emailNotRegistered = searchParams.get('emailNotRegistered') === 'true';
            console.log('Redirecting to registration page');
            navigate(`/auth/oauth2/complete-registration?userId=${userId}&email=${encodeURIComponent(email)}&provider=${provider || 'google'}&providerId=${providerId || ''}&emailNotRegistered=${emailNotRegistered}`);
            return;
          }
          
          setError('No authentication token received. Please try logging in again.');
          setLoading(false);
          setTimeout(() => {
            navigate('/login');
          }, 3000);
          return;
        }

        // Store tokens
        tokenService.storeTokens(token, refreshToken || null);

        // Update Redux store
        dispatch(setUser({
          id: userId,
          email: email,
          username: username,
          provider: provider,
          roles: roles,
        }));
        dispatch(setTokens({
          token: token,
          refreshToken: refreshToken,
        }));

        console.log('OAuth callback successful - User roles:', roles, 'Redirecting...');
        setLoading(false);
        
        // Redirect based on user role
        const userRole = roles.length > 0 ? roles[0] : 'SALE';
        console.log('Redirecting user with role:', userRole);
        
        if (userRole === 'SUPER_ADMIN') {
          // SUPER_ADMIN goes to Super Admin Dashboard
          console.log('Redirecting SUPER_ADMIN to /dashboard/super-admin');
          navigate('/dashboard/super-admin', { replace: true });
        } else if (userRole === 'ADMIN') {
          // Regular ADMIN goes to Admin Dashboard
          console.log('Redirecting ADMIN to /admin/dashboard');
          navigate('/admin/dashboard', { replace: true });
        } else if (userRole === 'SALE' || userRole === 'SALES') {
          console.log('Redirecting SALES to /dashboard/sales');
          navigate('/dashboard/sales', { replace: true });
        } else if (userRole === 'SUPPORT') {
          console.log('Redirecting SUPPORT to /dashboard/support');
          navigate('/dashboard/support', { replace: true });
        } else {
          console.log('Redirecting to default /dashboard');
          navigate('/dashboard', { replace: true });
        }
      } catch (err) {
        console.error('OAuth callback error:', err);
        setError('Failed to complete authentication');
        setLoading(false);
        setTimeout(() => {
          navigate('/login');
        }, 3000);
      }
    };

    handleOAuthCallback();
  }, [searchParams, navigate, dispatch]);

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gray-50 dark:bg-gray-900">
        <div className="text-center">
          <Spinner size="lg" />
          <p className="mt-4 text-gray-600 dark:text-gray-400">
            Completing authentication...
          </p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50 dark:bg-gray-900">
      <div className="text-center">
        {error && (
          <Toast
            message={error}
            type="error"
            isVisible={true}
            onClose={() => setError(null)}
            duration={5000}
          />
        )}
        <p className="text-gray-600 dark:text-gray-400">
          {error ? 'Redirecting to login...' : 'Authentication successful! Redirecting...'}
        </p>
      </div>
    </div>
  );
};

export default OAuth2CallbackPage;

