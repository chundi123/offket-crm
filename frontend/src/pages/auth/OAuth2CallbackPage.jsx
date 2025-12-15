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
          setError(errorMessage || 'OAuth authentication failed');
          setLoading(false);
          setTimeout(() => {
            navigate('/login');
          }, 3000);
          return;
        }

        if (!token) {
          setError('No authentication token received');
          setLoading(false);
          setTimeout(() => {
            navigate('/login');
          }, 3000);
          return;
        }

        // Store tokens
        tokenService.setToken(token);
        if (refreshToken) {
          tokenService.setRefreshToken(refreshToken);
        }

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

        setLoading(false);
        
        // Redirect based on user role
        const userRole = roles.length > 0 ? roles[0] : 'SALE';
        if (userRole === 'ADMIN' || userRole === 'SUPER_ADMIN') {
          navigate('/admin/dashboard');
        } else if (userRole === 'SALE' || userRole === 'SALES') {
          navigate('/dashboard/sales');
        } else if (userRole === 'SUPPORT') {
          navigate('/dashboard/support');
        } else {
          navigate('/dashboard');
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

