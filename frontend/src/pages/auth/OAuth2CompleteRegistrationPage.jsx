import React, { useState, useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { yupResolver } from '@hookform/resolvers/yup';
import * as yup from 'yup';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { useDispatch } from 'react-redux';
import { setUser, setTokens } from '../../store/slices/authSlice';
import tokenService from '../../services/tokenService';
import { ButtonLoader } from '../../components/ui/Loader';
import { 
  CheckCircleIcon, 
  ShieldCheckIcon,
  UserIcon,
  LockClosedIcon,
  BriefcaseIcon,
  CheckBadgeIcon,
  SparklesIcon
} from '@heroicons/react/24/outline';
import Toast from '../../components/ui/Toast';
import axiosInstance from '../../api/axiosInstance';
import { ArrowRightIcon } from '@heroicons/react/24/solid';

// Validation schema
const schema = yup.object({
  password: yup
    .string()
    .min(8, 'Password must be at least 8 characters')
    .matches(
      /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)/,
      'Password must contain at least one uppercase letter, one lowercase letter, and one number'
    )
    .required('Password is required'),
  confirmPassword: yup
    .string()
    .oneOf([yup.ref('password'), null], 'Passwords must match')
    .required('Please confirm your password'),
  role: yup.string().required('Role is required'),
  adminUsername: yup.string().when('role', {
    is: (role) => role !== 'ADMIN' && role !== 'SUPER_ADMIN',
    then: (schema) => schema.required('Admin username is required for SALES and SUPPORT users'),
    otherwise: (schema) => schema.notRequired()
  }),
}).required();

const OAuth2CompleteRegistrationPage = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(false);

  const userId = searchParams.get('userId');
  const email = searchParams.get('email');
  const provider = searchParams.get('provider');
  const providerId = searchParams.get('providerId');
  const emailNotRegistered = searchParams.get('emailNotRegistered') === 'true';

  const {
    register,
    handleSubmit,
    formState: { errors },
    watch,
  } = useForm({
    resolver: yupResolver(schema),
    defaultValues: {
      role: 'SALE',
    },
  });

  const selectedRole = watch('role');
  const password = watch('password');

  // Redirect if required params are missing
  useEffect(() => {
    if (!userId || !email || !provider || !providerId) {
      setError('Invalid registration link. Please try logging in with OAuth again.');
      setTimeout(() => {
        navigate('/login');
      }, 3000);
    }
  }, [userId, email, provider, providerId, navigate]);

  const onSubmit = async (data) => {
    setLoading(true);
    setError(null);

    try {
      // Prepare registration data - username will be auto-generated from email
      const registerData = {
        password: data.password,
        role: data.role,
        oauthProvider: provider.toUpperCase(),
        oauthProviderId: providerId,
      };
      
      // Add adminUsername only for SALES/SUPPORT (required, not optional)
      if (data.role !== 'ADMIN' && data.role !== 'SUPER_ADMIN') {
        if (!data.adminUsername || data.adminUsername.trim() === '') {
          setError('Admin username is required for SALES and SUPPORT registration');
          setLoading(false);
          return;
        }
        registerData.adminUsername = data.adminUsername.trim();
      }
      
      const response = await axiosInstance.post('/auth/oauth2/complete-registration', registerData);

      const { token, refreshToken, id, username, email: userEmail, roles } = response.data;

      // Store tokens
      tokenService.storeTokens(token, refreshToken || null);

      // Update Redux store
      dispatch(setUser({
        id,
        email: userEmail,
        username,
        provider: provider.toLowerCase(),
        roles: roles || [],
      }));
      dispatch(setTokens({
        token,
        refreshToken,
      }));

      setSuccess(true);
      
      // Redirect based on role - SUPER_ADMIN to super admin dashboard, ADMIN to admin dashboard
      setTimeout(() => {
        const userRole = roles && roles.length > 0 ? roles[0] : 'SALE';
        if (userRole === 'SUPER_ADMIN') {
          // SUPER_ADMIN: Redirect to Super Admin Dashboard
          navigate('/dashboard/super-admin', {
            state: {
              username: username,
              showUsername: true,
              message: 'Registration completed successfully!'
            }
          });
        } else if (userRole === 'ADMIN') {
          // ADMIN: Redirect to admin dashboard with username for display
          navigate('/admin/dashboard', {
            state: {
              username: username,
              showUsername: true,
              message: 'Registration completed successfully!'
            }
          });
        } else if (userRole === 'SALE' || userRole === 'SALES') {
          navigate('/dashboard/sales');
        } else if (userRole === 'SUPPORT') {
          navigate('/dashboard/support');
        } else {
          navigate('/dashboard');
        }
      }, 1500);

    } catch (err) {
      console.error('Registration completion error:', err);
      setError(
        err.response?.data?.message || 
        err.response?.data?.error || 
        'Failed to complete registration. Please try again.'
      );
    } finally {
      setLoading(false);
    }
  };

  if (!userId || !email || !provider || !providerId) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gray-50 dark:bg-gray-900">
        <div className="text-center">
          <p className="text-red-600 dark:text-red-400">Invalid registration link</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen flex">
      {/* Left Side - Branding */}
      <div className="hidden lg:flex lg:w-1/2 bg-gradient-to-br from-blue-600 via-indigo-700 to-purple-800 relative overflow-hidden">
        <div className="absolute inset-0 opacity-10">
          <div className="absolute top-0 left-0 w-96 h-96 bg-white rounded-full blur-3xl"></div>
          <div className="absolute bottom-0 right-0 w-96 h-96 bg-white rounded-full blur-3xl"></div>
        </div>
        
        <div className="relative z-10 flex flex-col justify-between p-12 text-white">
          <div>
            <div className="flex items-center mb-8">
              <div className="w-12 h-12 bg-white/20 backdrop-blur-sm rounded-xl flex items-center justify-center shadow-lg">
                <span className="text-white font-bold text-2xl">O</span>
              </div>
              <span className="ml-3 text-2xl font-bold">OffketCRM</span>
            </div>
            
            <h1 className="text-4xl font-bold mb-4 leading-tight">
              Almost there!
              <br />
              <span className="text-yellow-300">Set your password</span>
            </h1>
            <p className="text-xl text-blue-100 mb-8">
              You've successfully authenticated with {provider === 'google' ? 'Google' : 'GitHub'}. 
              Set your password and select your role to complete registration.
            </p>
          </div>

          <div className="space-y-6">
            <div className="flex items-start">
              <CheckBadgeIcon className="h-6 w-6 text-yellow-300 mr-3 flex-shrink-0 mt-1" />
              <div>
                <h3 className="font-semibold text-lg mb-1">Secure & Private</h3>
                <p className="text-blue-100">Your information is encrypted and protected</p>
              </div>
            </div>
            <div className="flex items-start">
              <SparklesIcon className="h-6 w-6 text-yellow-300 mr-3 flex-shrink-0 mt-1" />
              <div>
                <h3 className="font-semibold text-lg mb-1">Quick Setup</h3>
                <p className="text-blue-100">Get started in less than 2 minutes</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Right Side - Registration Form */}
      <div className="w-full lg:w-1/2 flex items-center justify-center p-8 bg-gray-50 dark:bg-gray-900">
        <div className="w-full max-w-md">
          {/* Mobile Logo */}
          <div className="lg:hidden text-center mb-8">
            <div className="flex justify-center mb-4">
              <div className="w-16 h-16 bg-gradient-to-br from-blue-600 to-indigo-600 rounded-2xl flex items-center justify-center shadow-lg">
                <span className="text-white font-bold text-2xl">O</span>
              </div>
            </div>
            <h2 className="text-2xl font-bold text-gray-900 dark:text-white">OffketCRM</h2>
          </div>

          {/* Desktop Header */}
          <div className="hidden lg:block mb-8">
            <h2 className="text-3xl font-bold text-gray-900 dark:text-white mb-2">
              Complete Your Registration
            </h2>
            <p className="text-gray-600 dark:text-gray-400">
              You've successfully authenticated with {provider === 'google' ? 'Google' : 'GitHub'}. 
              Set your password and select your role to continue.
            </p>
          </div>

          {/* Registration Card */}
          <div className="bg-white dark:bg-gray-800 rounded-2xl shadow-xl border border-gray-200 dark:border-gray-700 p-8">
            <form className="space-y-6" onSubmit={handleSubmit(onSubmit)}>
              {error && (
                <Toast
                  message={error}
                  type="error"
                  isVisible={true}
                  onClose={() => setError(null)}
                  duration={5000}
                />
              )}

              {success && (
                <div className="rounded-md bg-green-50 dark:bg-green-900/20 p-4">
                  <div className="flex">
                    <CheckCircleIcon className="h-5 w-5 text-green-400" />
                    <div className="ml-3">
                      <p className="text-sm font-medium text-green-800 dark:text-green-200">
                        Registration completed successfully! Redirecting...
                      </p>
                    </div>
                  </div>
                </div>
              )}

              {/* Email (read-only) */}
              <div>
                <label className="block text-sm font-semibold text-gray-700 dark:text-gray-300 mb-2">
                  Email (from {provider === 'google' ? 'Google' : 'GitHub'})
                </label>
                <div className="relative">
                  <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                    <UserIcon className="h-5 w-5 text-gray-400" />
                  </div>
                  <input
                    type="email"
                    value={email}
                    disabled
                    className="block w-full pl-10 pr-3 py-3 border border-gray-300 dark:border-gray-600 rounded-lg bg-gray-50 dark:bg-gray-700 text-gray-500 dark:text-gray-400 cursor-not-allowed"
                  />
                </div>
              </div>

              {/* Password */}
              <div>
                <label htmlFor="password" className="block text-sm font-semibold text-gray-700 dark:text-gray-300 mb-2">
                  Password
                </label>
                <div className="relative">
                  <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                    <LockClosedIcon className="h-5 w-5 text-gray-400" />
                  </div>
                  <input
                    id="password"
                    type="password"
                    {...register('password')}
                    className="block w-full pl-10 pr-3 py-3 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white placeholder-gray-400 dark:placeholder-gray-500 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all"
                    placeholder="Create a password"
                    autoComplete="new-password"
                  />
                </div>
                {errors.password && (
                  <p className="mt-1 text-sm text-red-600 dark:text-red-400">{errors.password.message}</p>
                )}
              </div>

              {/* Confirm Password */}
              <div>
                <label htmlFor="confirmPassword" className="block text-sm font-semibold text-gray-700 dark:text-gray-300 mb-2">
                  Confirm Password
                </label>
                <div className="relative">
                  <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                    <LockClosedIcon className="h-5 w-5 text-gray-400" />
                  </div>
                  <input
                    id="confirmPassword"
                    type="password"
                    {...register('confirmPassword')}
                    className="block w-full pl-10 pr-3 py-3 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white placeholder-gray-400 dark:placeholder-gray-500 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all"
                    placeholder="Confirm your password"
                    autoComplete="new-password"
                  />
                </div>
                {errors.confirmPassword && (
                  <p className="mt-1 text-sm text-red-600 dark:text-red-400">{errors.confirmPassword.message}</p>
                )}
              </div>

              {/* Role Selection */}
              <div>
                <label className="block text-sm font-semibold text-gray-700 dark:text-gray-300 mb-3">
                  <BriefcaseIcon className="h-5 w-5 inline mr-1" />
                  Select Your Role
                </label>
                <div className="grid grid-cols-3 gap-3">
                  <label className={`relative flex flex-col p-4 border-2 rounded-lg cursor-pointer transition-all ${
                    selectedRole === 'ADMIN' 
                      ? 'border-blue-500 bg-blue-50 dark:bg-blue-900/20' 
                      : 'border-gray-300 dark:border-gray-600 hover:border-blue-300 dark:hover:border-blue-600'
                  }`}>
                    <input
                      type="radio"
                      value="ADMIN"
                      {...register('role')}
                      className="sr-only"
                    />
                    <div className="flex items-center mb-2">
                      <div className={`w-4 h-4 rounded-full border-2 mr-2 flex items-center justify-center ${
                        selectedRole === 'ADMIN' ? 'border-blue-500' : 'border-gray-300 dark:border-gray-600'
                      }`}>
                        {selectedRole === 'ADMIN' && (
                          <div className="w-2 h-2 bg-blue-500 rounded-full"></div>
                        )}
                      </div>
                      <span className="font-semibold text-gray-900 dark:text-white">Admin</span>
                    </div>
                    <span className="text-xs text-gray-600 dark:text-gray-400 ml-6">Manage team</span>
                  </label>
                  
                  <label className={`relative flex flex-col p-4 border-2 rounded-lg cursor-pointer transition-all ${
                    selectedRole === 'SALE' 
                      ? 'border-blue-500 bg-blue-50 dark:bg-blue-900/20' 
                      : 'border-gray-300 dark:border-gray-600 hover:border-blue-300 dark:hover:border-blue-600'
                  }`}>
                    <input
                      type="radio"
                      value="SALE"
                      {...register('role')}
                      className="sr-only"
                    />
                    <div className="flex items-center mb-2">
                      <div className={`w-4 h-4 rounded-full border-2 mr-2 flex items-center justify-center ${
                        selectedRole === 'SALE' ? 'border-blue-500' : 'border-gray-300 dark:border-gray-600'
                      }`}>
                        {selectedRole === 'SALE' && (
                          <div className="w-2 h-2 bg-blue-500 rounded-full"></div>
                        )}
                      </div>
                      <span className="font-semibold text-gray-900 dark:text-white">Sales</span>
                    </div>
                    <span className="text-xs text-gray-600 dark:text-gray-400 ml-6">Manage leads & deals</span>
                  </label>
                  
                  <label className={`relative flex flex-col p-4 border-2 rounded-lg cursor-pointer transition-all ${
                    selectedRole === 'SUPPORT' 
                      ? 'border-blue-500 bg-blue-50 dark:bg-blue-900/20' 
                      : 'border-gray-300 dark:border-gray-600 hover:border-blue-300 dark:hover:border-blue-600'
                  }`}>
                    <input
                      type="radio"
                      value="SUPPORT"
                      {...register('role')}
                      className="sr-only"
                    />
                    <div className="flex items-center mb-2">
                      <div className={`w-4 h-4 rounded-full border-2 mr-2 flex items-center justify-center ${
                        selectedRole === 'SUPPORT' ? 'border-blue-500' : 'border-gray-300 dark:border-gray-600'
                      }`}>
                        {selectedRole === 'SUPPORT' && (
                          <div className="w-2 h-2 bg-blue-500 rounded-full"></div>
                        )}
                      </div>
                      <span className="font-semibold text-gray-900 dark:text-white">Support</span>
                    </div>
                    <span className="text-xs text-gray-600 dark:text-gray-400 ml-6">Handle tickets</span>
                  </label>
                </div>
                {errors.role && (
                  <p className="mt-2 text-sm text-red-600 dark:text-red-400">{errors.role.message}</p>
                )}
              </div>

              {/* Admin Username Input (Required only for SALES/SUPPORT, hidden for ADMIN) */}
              {selectedRole !== 'ADMIN' && selectedRole !== 'SUPER_ADMIN' && (
                <div>
                  <label htmlFor="adminUsername" className="block text-sm font-semibold text-gray-700 dark:text-gray-300 mb-2">
                    Admin Username <span className="text-red-500">*</span>
                  </label>
                  <div className="relative">
                    <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                      <UserIcon className="h-5 w-5 text-gray-400" />
                    </div>
                    <input
                      id="adminUsername"
                      type="text"
                      {...register('adminUsername')}
                      className="block w-full pl-10 pr-3 py-3 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white placeholder-gray-400 dark:placeholder-gray-500 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all"
                      placeholder="Enter your admin's username (e.g., cm)"
                      autoComplete="off"
                    />
                  </div>
                  <p className="mt-1 text-xs text-gray-500 dark:text-gray-400">
                    Enter the username of your admin. Your account will be linked to that admin.
                  </p>
                  {errors.adminUsername && (
                    <p className="mt-1 text-sm text-red-600 dark:text-red-400">{errors.adminUsername.message}</p>
                  )}
                </div>
              )}

              {/* Submit Button */}
              <button
                type="submit"
                disabled={loading || success}
                className="w-full flex justify-center items-center py-3.5 px-4 border border-transparent rounded-lg shadow-sm text-sm font-semibold text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 disabled:opacity-50 disabled:cursor-not-allowed transition-all duration-200 transform hover:scale-[1.02] active:scale-[0.98]"
              >
                {loading ? (
                  <>
                    <ButtonLoader className="mr-2" />
                    Completing registration...
                  </>
                ) : (
                  <>
                    Complete Registration
                    <ArrowRightIcon className="ml-2 h-5 w-5" />
                  </>
                )}
              </button>
            </form>

            {/* Note */}
            <div className="mt-6 p-4 bg-blue-50 dark:bg-blue-900/20 rounded-lg border border-blue-200 dark:border-blue-800">
              <p className="text-xs text-blue-800 dark:text-blue-200">
                <ShieldCheckIcon className="h-4 w-4 inline mr-1" />
                Your password is encrypted and stored securely. You can use it to log in directly in the future.
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default OAuth2CompleteRegistrationPage;
