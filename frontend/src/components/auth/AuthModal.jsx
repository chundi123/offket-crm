import React, { useState } from 'react';
import { useForm } from 'react-hook-form';
import { yupResolver } from '@hookform/resolvers/yup';
import * as yup from 'yup';
import { useDispatch, useSelector } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import { login, register as registerUser } from '../../store/slices/authSlice';
import { ROLES } from '../../constants/roles';
import FormInput from '../forms/FormInput';
import { ButtonLoader } from '../ui/Loader';
import Toast from '../ui/Toast';

const loginSchema = yup.object({
  email: yup.string().email('Please enter a valid email address').required('Email is required'),
  password: yup.string().min(6, 'Password must be at least 6 characters').required('Password is required'),
});

const registerSchema = yup.object({
  username: yup.string().min(3, 'Username must be at least 3 characters').required('Username is required'),
  email: yup.string().email('Please enter a valid email address').required('Email is required'),
  password: yup.string().min(8, 'Password must be at least 8 characters').required('Password is required'),
  confirmPassword: yup.string().oneOf([yup.ref('password'), null], 'Passwords must match').required('Please confirm your password'),
  role: yup.string().required('Role is required'),
});

const AuthModal = ({ mode = 'register', onClose, onSwitchMode }) => {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const { loading, error } = useSelector((state) => state.auth);
  const [passwordStrength, setPasswordStrength] = useState(0);
  const [showSuccessToast, setShowSuccessToast] = useState(false);
  const [successMessage, setSuccessMessage] = useState('');

  const isLogin = mode === 'login';

  const {
    register,
    handleSubmit,
    watch,
    formState: { errors },
  } = useForm({
    resolver: yupResolver(isLogin ? loginSchema : registerSchema),
    defaultValues: isLogin ? {} : {
      role: ROLES.SALES,
    },
  });

  const password = watch('password');
  const selectedRole = watch('role');

  React.useEffect(() => {
    if (!password || isLogin) {
      setPasswordStrength(0);
      return;
    }

    let strength = 0;
    if (password.length >= 8) strength++;
    if (password.length >= 12) strength++;
    if (/[a-z]/.test(password)) strength++;
    if (/[A-Z]/.test(password)) strength++;
    if (/\d/.test(password)) strength++;
    if (/[^a-zA-Z\d]/.test(password)) strength++;

    setPasswordStrength(Math.min(strength, 4));
  }, [password, isLogin]);

  const getPasswordStrengthColor = () => {
    if (passwordStrength === 0) return 'bg-gray-200';
    if (passwordStrength <= 2) return 'bg-red-500';
    if (passwordStrength === 3) return 'bg-yellow-500';
    return 'bg-green-500';
  };

  const getPasswordStrengthText = () => {
    if (passwordStrength === 0) return '';
    if (passwordStrength <= 2) return 'Weak';
    if (passwordStrength === 3) return 'Medium';
    return 'Strong';
  };

  const onLoginSubmit = async (data) => {
    try {
      // Only send email and password for login (remove role field)
      const loginData = {
        email: data.email,
        password: data.password
      };
      const result = await dispatch(login(loginData)).unwrap();
      onClose();
      
      // Roles are returned as an array of strings from backend (e.g., ["ADMIN"], ["SALE"], ["SUPPORT"])
      // Backend returns roles in result.roles (Set<String> serialized to array)
      const roles = result.roles || [];
      const userRole = Array.isArray(roles) && roles.length > 0 ? roles[0] : null;
      
      console.log('Login successful - User roles:', roles, 'Primary role:', userRole);
      
      // Navigate based on user role
      if (userRole === 'ADMIN' || userRole === 'SUPER_ADMIN') {
        navigate('/admin/dashboard');
      } else if (userRole === 'SALE' || userRole === 'SALES') {
        navigate('/dashboard/sales');
      } else if (userRole === 'SUPPORT') {
        navigate('/dashboard/support');
      } else {
        // Default to main dashboard for other roles or no role
        navigate('/dashboard');
      }
    } catch (err) {
      console.error('Login error:', err);
    }
  };

  const onRegisterSubmit = async (data) => {
    try {
      const { confirmPassword, ...userData } = data;
      const result = await dispatch(registerUser(userData)).unwrap();
      
      // Show success message
      setSuccessMessage(`Account created successfully! Welcome, ${userData.username}!`);
      setShowSuccessToast(true);
      
      // Wait a bit to show the message, then close modal and navigate
      setTimeout(() => {
        onClose();
        navigate('/login', { 
          state: { 
            message: 'Registration successful! Please sign in.',
            registeredEmail: userData.email 
          } 
        });
      }, 2000);
    } catch (err) {
      console.error('Registration error:', err);
      // Error is already handled by Redux slice and displayed in the error section
    }
  };

  const roleOptions = [
    { value: ROLES.SALES, label: 'Sales Representative', description: 'Manage leads, deals, and sales pipeline' },
    { value: ROLES.SUPPORT, label: 'Support Agent', description: 'Handle customer tickets and support requests' },
    { value: ROLES.USER, label: 'Regular User', description: 'Basic access to tasks and personal dashboard' },
  ];

  return (
    <div className="p-6">
      {/* Success Toast */}
      <Toast
        message={successMessage}
        type="success"
        isVisible={showSuccessToast}
        onClose={() => setShowSuccessToast(false)}
        duration={3000}
      />
      
      {error && (
        <div className="mb-4 rounded-lg bg-red-50 border border-red-200 p-4">
          <p className="text-sm font-medium text-red-800">{error.message || 'An error occurred'}</p>
        </div>
      )}

      <form onSubmit={handleSubmit(isLogin ? onLoginSubmit : onRegisterSubmit)} className="space-y-4">
        {!isLogin && (
          <FormInput
            label="Username"
            name="username"
            type="text"
            register={register}
            error={errors.username}
            placeholder="johndoe"
            required
          />
        )}

        <FormInput
          label="Email address"
          name="email"
          type="email"
          register={register}
          error={errors.email}
          placeholder="name@company.com"
          required
        />

        {!isLogin && (
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              I am registering as <span className="text-red-500">*</span>
            </label>
            <div className="space-y-2">
              {roleOptions.map((option) => (
                <label
                  key={option.value}
                  className={`
                    relative flex items-center p-3 border-2 rounded-lg cursor-pointer transition-all
                    ${selectedRole === option.value 
                      ? 'border-blue-500 bg-blue-50' 
                      : 'border-gray-200 hover:border-blue-300'
                    }
                  `}
                >
                  <input
                    type="radio"
                    {...register('role')}
                    value={option.value}
                    className="sr-only"
                  />
                  <div className="flex-1">
                    <div className="flex items-center">
                      <div className={`w-4 h-4 rounded-full border-2 mr-3 ${
                        selectedRole === option.value 
                          ? 'border-blue-500 bg-blue-500' 
                          : 'border-gray-300'
                      }`}>
                        {selectedRole === option.value && (
                          <div className="w-full h-full rounded-full bg-white scale-50"></div>
                        )}
                      </div>
                      <span className="font-semibold text-gray-900">{option.label}</span>
                    </div>
                    <p className="text-xs text-gray-500 mt-1 ml-7">{option.description}</p>
                  </div>
                </label>
              ))}
            </div>
            {errors.role && (
              <p className="mt-1 text-sm text-red-600">{errors.role.message}</p>
            )}
          </div>
        )}

        <FormInput
          label="Password"
          name="password"
          type="password"
          register={register}
          error={errors.password}
          placeholder={isLogin ? "Enter your password" : "Create a strong password"}
          required
        />

        {!isLogin && password && (
          <div>
            <div className="flex items-center justify-between mb-1">
              <span className="text-xs text-gray-600">Password strength</span>
              <span className={`text-xs font-medium ${getPasswordStrengthColor().replace('bg-', 'text-')}`}>
                {getPasswordStrengthText()}
              </span>
            </div>
            <div className="w-full bg-gray-200 rounded-full h-1.5">
              <div
                className={`h-1.5 rounded-full transition-all ${getPasswordStrengthColor()}`}
                style={{ width: `${(passwordStrength / 4) * 100}%` }}
              />
            </div>
          </div>
        )}

        {!isLogin && (
          <FormInput
            label="Confirm Password"
            name="confirmPassword"
            type="password"
            register={register}
            error={errors.confirmPassword}
            placeholder="Confirm your password"
            required
          />
        )}

        <button
          type="submit"
          disabled={loading}
          className="w-full flex justify-center items-center py-3 px-4 border border-transparent rounded-lg shadow-sm text-sm font-medium text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 disabled:opacity-50 disabled:cursor-not-allowed transition-all"
        >
          {loading ? (
            <>
              <ButtonLoader className="mr-2" />
              {isLogin ? 'Signing in...' : 'Creating account...'}
            </>
          ) : (
            isLogin ? 'Sign In' : 'Create Account'
          )}
        </button>
      </form>

      <div className="mt-4 text-center">
        <p className="text-sm text-gray-600">
          {isLogin ? "Don't have an account? " : "Already have an account? "}
          <button
            onClick={onSwitchMode}
            className="text-blue-600 hover:text-blue-700 font-medium"
          >
            {isLogin ? 'Sign up here' : 'Sign in here'}
          </button>
        </p>
      </div>
    </div>
  );
};

export default AuthModal;

