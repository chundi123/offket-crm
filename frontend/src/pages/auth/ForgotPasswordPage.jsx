import React, { useState, useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { yupResolver } from '@hookform/resolvers/yup';
import * as yup from 'yup';
import { useNavigate, Link } from 'react-router-dom';
import { ROUTES } from '../../constants/routes';
import FormInput from '../../components/forms/FormInput';
import { ButtonLoader } from '../../components/ui/Loader';
import { CheckCircleIcon, EnvelopeIcon, LockClosedIcon } from '@heroicons/react/24/solid';
import authApi from '../../api/authApi';
import EmailVerificationModal from '../../components/modals/EmailVerificationModal';

// Validation schema
const schema = yup.object({
  email: yup
    .string()
    .email('Please enter a valid email address')
    .required('Email is required'),
}).required();

// Password reset schema
const passwordResetSchema = yup.object({
  newPassword: yup
    .string()
    .min(8, 'Password must be at least 8 characters')
    .matches(
      /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)/,
      'Password must contain at least one uppercase letter, one lowercase letter, and one number'
    )
    .required('Password is required'),
  confirmPassword: yup
    .string()
    .oneOf([yup.ref('newPassword'), null], 'Passwords must match')
    .required('Please confirm your password'),
}).required();

const ForgotPasswordPage = () => {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [step, setStep] = useState('email'); // 'email', 'verify', 'reset'
  const [countdown, setCountdown] = useState(0);
  const [emailSent, setEmailSent] = useState('');
  const [showVerificationModal, setShowVerificationModal] = useState(false);
  const [verificationLoading, setVerificationLoading] = useState(false);
  const [verificationError, setVerificationError] = useState(null);
  const [verifiedEmail, setVerifiedEmail] = useState('');
  const [resetCode, setResetCode] = useState('');

  const {
    register,
    handleSubmit,
    watch,
    formState: { errors },
  } = useForm({
    resolver: yupResolver(schema),
  });

  const {
    register: registerPassword,
    handleSubmit: handlePasswordSubmit,
    formState: { errors: passwordErrors },
    watch: watchPassword,
  } = useForm({
    resolver: yupResolver(passwordResetSchema),
  });

  const email = watch('email');
  const newPassword = watchPassword('newPassword');

  // Countdown timer for resend
  useEffect(() => {
    let timer;
    if (countdown > 0) {
      timer = setTimeout(() => setCountdown(countdown - 1), 1000);
    }
    return () => clearTimeout(timer);
  }, [countdown]);

  const onSubmit = async (data) => {
    setLoading(true);
    setError(null);

    try {
      await authApi.forgotPassword({ email: data.email });
      
      setEmailSent(data.email);
      setShowVerificationModal(true);
      setCountdown(60); // 60 second countdown
    } catch (err) {
      setError({
        message:
          err.response?.data?.message ||
          'Failed to send verification code. Please try again.',
      });
    } finally {
      setLoading(false);
    }
  };

  const handleVerifyCode = async (code) => {
    if (!emailSent) return;
    
    setVerificationLoading(true);
    setVerificationError(null);
    
    try {
      const verifyResponse = await authApi.verifyPasswordResetCode({ 
        email: emailSent, 
        code 
      });
      
      if (verifyResponse.data.verified) {
        // Code verified, proceed to password reset
        setResetCode(code);
        setVerifiedEmail(emailSent);
        setStep('reset');
        setShowVerificationModal(false);
      } else {
        setVerificationError('Invalid verification code. Please try again.');
      }
    } catch (err) {
      setVerificationError(err?.response?.data?.message || 'Verification failed. Please try again.');
    } finally {
      setVerificationLoading(false);
    }
  };

  const handleResendCode = async () => {
    if (!emailSent) return;
    
    setVerificationLoading(true);
    setVerificationError(null);
    
    try {
      await authApi.forgotPassword({ email: emailSent });
      setCountdown(60);
      setVerificationError(null);
    } catch (err) {
      setVerificationError(err?.response?.data?.message || 'Failed to resend code. Please try again.');
    } finally {
      setVerificationLoading(false);
    }
  };

  const handleResend = () => {
    if (countdown === 0 && emailSent) {
      handleResendCode();
    }
  };

  const onPasswordReset = async (data) => {
    if (!verifiedEmail || !resetCode) return;
    
    setLoading(true);
    setError(null);
    
    try {
      await authApi.resetPassword({
        email: verifiedEmail,
        code: resetCode,
        newPassword: data.newPassword
      });
      
      // Success - redirect to login
      navigate(ROUTES.AUTH.LOGIN, {
        state: {
          message: 'Password reset successful! Please sign in with your new password.',
        },
      });
    } catch (err) {
      setError({
        message:
          err.response?.data?.message ||
          'Failed to reset password. Please try again.',
      });
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-blue-50 via-white to-blue-50 dark:from-gray-900 dark:via-gray-800 dark:to-gray-900 py-12 px-4 sm:px-6 lg:px-8">
      <div className="max-w-md w-full">
        {/* Logo and Header */}
        <div className="text-center mb-8">
          <div className="flex justify-center mb-4">
            <div className="w-16 h-16 bg-blue-600 rounded-2xl flex items-center justify-center shadow-lg">
              <span className="text-white font-bold text-2xl">O</span>
            </div>
          </div>
          <h2 className="text-3xl font-bold text-gray-900 dark:text-white">
            {step === 'reset' ? 'Set New Password' : 'Reset your password'}
          </h2>
          <p className="mt-2 text-sm text-gray-600 dark:text-gray-400">
              {step === 'reset' 
                ? 'Enter your new password below'
                : "Enter your email address and we'll send you a verification code"}
          </p>
        </div>

        {/* Reset Form */}
        <div className="bg-white dark:bg-gray-800 rounded-2xl shadow-xl p-8 border border-gray-200 dark:border-gray-700">
          {step === 'reset' ? (
            /* Password Reset Form */
            <form onSubmit={handlePasswordSubmit(onPasswordReset)} className="space-y-6">
              {/* Success Message */}
              <div className="rounded-lg bg-green-50 dark:bg-green-900/20 border border-green-200 dark:border-green-800 p-4">
                <div className="flex items-center">
                  <CheckCircleIcon className="w-5 h-5 text-green-600 dark:text-green-400 mr-3" />
                  <div>
                    <p className="text-sm font-medium text-green-900 dark:text-green-200">
                      Email verified successfully
                    </p>
                    <p className="text-xs text-green-700 dark:text-green-300 mt-1">
                      {verifiedEmail}
                    </p>
                  </div>
                </div>
              </div>

              {/* Error Message */}
              {error && (
                <div className="rounded-lg bg-red-50 dark:bg-red-900/20 border border-red-200 dark:border-red-800 p-4">
                  <p className="text-sm font-medium text-red-800 dark:text-red-200">
                    {error.message}
                  </p>
                </div>
              )}

              {/* New Password */}
              <div>
                <FormInput
                  label="New Password"
                  name="newPassword"
                  type="password"
                  register={registerPassword}
                  error={passwordErrors.newPassword}
                  placeholder="Enter new password"
                  autoComplete="new-password"
                  required
                />
                {newPassword && (
                  <div className="mt-2">
                    <div className="flex items-center justify-between mb-1">
                      <span className="text-xs text-gray-600 dark:text-gray-400">
                        Password strength
                      </span>
                    </div>
                    <div className="w-full bg-gray-200 dark:bg-gray-700 rounded-full h-1.5">
                      <div
                        className={`h-1.5 rounded-full transition-all duration-300 ${
                          newPassword.length >= 8 && /[a-z]/.test(newPassword) && /[A-Z]/.test(newPassword) && /\d/.test(newPassword)
                            ? 'bg-green-500'
                            : newPassword.length >= 6
                            ? 'bg-yellow-500'
                            : 'bg-red-500'
                        }`}
                        style={{ 
                          width: `${Math.min(
                            (newPassword.length >= 8 ? 25 : 0) +
                            (/[a-z]/.test(newPassword) ? 25 : 0) +
                            (/[A-Z]/.test(newPassword) ? 25 : 0) +
                            (/\d/.test(newPassword) ? 25 : 0),
                            100
                          )}%` 
                        }}
                      />
                    </div>
                  </div>
                )}
              </div>

              {/* Confirm Password */}
              <FormInput
                label="Confirm New Password"
                name="confirmPassword"
                type="password"
                register={registerPassword}
                error={passwordErrors.confirmPassword}
                placeholder="Confirm new password"
                autoComplete="new-password"
                required
              />

              {/* Submit Button */}
              <button
                type="submit"
                disabled={loading}
                className="w-full flex justify-center items-center py-3 px-4 border border-transparent rounded-lg shadow-sm text-sm font-medium text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 disabled:opacity-50 disabled:cursor-not-allowed transition-all duration-200 transform hover:scale-[1.02] active:scale-[0.98]"
              >
                {loading ? (
                  <>
                    <ButtonLoader className="mr-2" />
                    Resetting password...
                  </>
                ) : (
                  <>
                    <LockClosedIcon className="w-5 h-5 mr-2" />
                    Reset Password
                  </>
                )}
              </button>

              {/* Back to Login */}
              <div className="text-center">
                <Link
                  to={ROUTES.AUTH.LOGIN}
                  className="text-sm font-medium text-blue-600 hover:text-blue-500 dark:text-blue-400 dark:hover:text-blue-300 transition-colors"
                >
                  ← Back to sign in
                </Link>
              </div>
            </form>
          ) : (
            /* Email Input Form */
            <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
              {/* Error Message */}
              {error && (
                <div className="rounded-lg bg-red-50 dark:bg-red-900/20 border border-red-200 dark:border-red-800 p-4">
                  <div className="flex">
                    <div className="flex-shrink-0">
                      <svg
                        className="h-5 w-5 text-red-400"
                        viewBox="0 0 20 20"
                        fill="currentColor"
                      >
                        <path
                          fillRule="evenodd"
                          d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z"
                          clipRule="evenodd"
                        />
                      </svg>
                    </div>
                    <div className="ml-3">
                      <p className="text-sm font-medium text-red-800 dark:text-red-200">
                        {error.message}
                      </p>
                    </div>
                  </div>
                </div>
              )}

              {/* Info Message */}
              <div className="rounded-lg bg-blue-50 dark:bg-blue-900/20 border border-blue-200 dark:border-blue-800 p-4">
                <div className="flex">
                  <div className="flex-shrink-0">
                    <svg
                      className="h-5 w-5 text-blue-400"
                      viewBox="0 0 20 20"
                      fill="currentColor"
                    >
                      <path
                        fillRule="evenodd"
                        d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7-4a1 1 0 11-2 0 1 1 0 012 0zM9 9a1 1 0 000 2v3a1 1 0 001 1h1a1 1 0 100-2v-3a1 1 0 00-1-1H9z"
                        clipRule="evenodd"
                      />
                    </svg>
                  </div>
                  <div className="ml-3">
                    <p className="text-sm text-blue-700 dark:text-blue-300">
                      Enter the email address associated with your account and
                      we'll send you a link to reset your password.
                    </p>
                  </div>
                </div>
              </div>

              {/* Email Input */}
              <FormInput
                label="Email address"
                name="email"
                type="email"
                register={register}
                error={errors.email}
                placeholder="name@company.com"
                autoComplete="email"
                required
              />

              {/* Submit Button */}
              <button
                type="submit"
                disabled={loading}
                className="w-full flex justify-center items-center py-3 px-4 border border-transparent rounded-lg shadow-sm text-sm font-medium text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 disabled:opacity-50 disabled:cursor-not-allowed transition-all duration-200 transform hover:scale-[1.02] active:scale-[0.98]"
              >
                {loading ? (
                  <>
                    <ButtonLoader className="mr-2" />
                    Sending...
                  </>
                ) : (
                  'Send reset instructions'
                )}
              </button>

              {/* Back to Login */}
              <div className="text-center">
                <Link
                  to={ROUTES.AUTH.LOGIN}
                  className="text-sm font-medium text-blue-600 hover:text-blue-500 dark:text-blue-400 dark:hover:text-blue-300 transition-colors"
                >
                  ← Back to sign in
                </Link>
              </div>
            </form>
          )}
        </div>

        {/* Footer */}
        <p className="mt-8 text-center text-xs text-gray-500 dark:text-gray-400">
          Need help? Contact{' '}
          <a
            href="mailto:support@offket.com"
            className="text-blue-600 hover:text-blue-500 dark:text-blue-400"
          >
            support@offket.com
          </a>
        </p>
      </div>

      {/* Email Verification Modal */}
      <EmailVerificationModal
        isOpen={showVerificationModal}
        onClose={() => {
          setShowVerificationModal(false);
          setEmailSent('');
          setVerificationError(null);
        }}
        email={emailSent}
        onVerify={handleVerifyCode}
        onResend={handleResendCode}
        loading={verificationLoading}
      />
    </div>
    );
};

export default ForgotPasswordPage;
