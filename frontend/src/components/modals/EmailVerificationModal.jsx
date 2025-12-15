import React, { useState, useEffect } from 'react';
import Modal from '../ui/Modal';
import { EnvelopeIcon, CheckCircleIcon, XCircleIcon } from '@heroicons/react/24/outline';
import Button from '../ui/Button';
import FormInput from '../forms/FormInput';
import { useForm } from 'react-hook-form';

const EmailVerificationModal = ({ 
  isOpen, 
  onClose, 
  email, 
  onVerify, 
  onResend,
  loading = false 
}) => {
  const [countdown, setCountdown] = useState(0);
  const [verificationSent, setVerificationSent] = useState(false);
  
  const {
    register,
    handleSubmit,
    formState: { errors },
    reset,
  } = useForm();

  useEffect(() => {
    if (isOpen && email) {
      setVerificationSent(true);
      setCountdown(60); // 60 second countdown
      reset();
    }
  }, [isOpen, email, reset]);

  useEffect(() => {
    let timer;
    if (countdown > 0) {
      timer = setTimeout(() => setCountdown(countdown - 1), 1000);
    }
    return () => clearTimeout(timer);
  }, [countdown]);

  const handleResend = () => {
    if (countdown === 0 && onResend) {
      onResend();
      setCountdown(60);
    }
  };

  const onSubmit = (data) => {
    if (onVerify) {
      onVerify(data.verificationCode);
    }
  };

  return (
    <Modal
      isOpen={isOpen}
      onClose={onClose}
      title="Verify Your Email"
      size="md"
    >
      <div className="space-y-6">
        {/* Success Icon */}
        <div className="flex justify-center">
          <div className="w-16 h-16 bg-blue-100 dark:bg-blue-900/30 rounded-full flex items-center justify-center">
            <EnvelopeIcon className="w-8 h-8 text-blue-600 dark:text-blue-400" />
          </div>
        </div>

        {/* Instructions */}
        <div className="text-center">
          <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-2">
            Check your email
          </h3>
          <p className="text-sm text-gray-600 dark:text-gray-400 mb-1">
            We've sent a verification code to
          </p>
          <p className="text-sm font-medium text-gray-900 dark:text-white">
            {email}
          </p>
        </div>

        {/* Info Box */}
        <div className="bg-blue-50 dark:bg-blue-900/20 rounded-lg p-4">
          <div className="flex items-start">
            <EnvelopeIcon className="w-5 h-5 text-blue-600 dark:text-blue-400 mt-0.5 mr-3 flex-shrink-0" />
            <div className="text-left">
              <p className="text-sm font-medium text-blue-900 dark:text-blue-200 mb-1">
                Enter the 6-digit code
              </p>
              <p className="text-xs text-blue-700 dark:text-blue-300">
                The code will expire in 10 minutes. Check your spam folder if you don't see it.
                {process.env.NODE_ENV === 'development' && (
                  <span className="block mt-1 font-medium">
                    💡 Development: If email is not configured, check the backend console for the verification code.
                  </span>
                )}
              </p>
            </div>
          </div>
        </div>

        {/* Verification Form */}
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
              Verification Code <span className="text-red-500">*</span>
            </label>
            <input
              type="text"
              {...register('verificationCode', {
                required: 'Verification code is required',
                pattern: {
                  value: /^\d{6}$/,
                  message: 'Please enter a valid 6-digit code'
                }
              })}
              placeholder="000000"
              maxLength={6}
              autoComplete="one-time-code"
              className={`
                block w-full px-4 py-3 border rounded-lg
                bg-white dark:bg-gray-700
                text-gray-900 dark:text-white
                placeholder-gray-400 dark:placeholder-gray-500
                focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent
                text-center text-2xl tracking-widest font-mono
                ${errors.verificationCode 
                  ? 'border-red-300 dark:border-red-500 focus:ring-red-500'
                  : 'border-gray-300 dark:border-gray-600'
                }
              `}
            />
            {errors.verificationCode && (
              <p className="mt-1.5 text-sm text-red-600 dark:text-red-400">
                {errors.verificationCode.message}
              </p>
            )}
          </div>

          {/* Resend Code */}
          <div className="text-center">
            <p className="text-sm text-gray-600 dark:text-gray-400 mb-2">
              Didn't receive the code?
            </p>
            <button
              type="button"
              onClick={handleResend}
              disabled={countdown > 0 || loading}
              className="text-sm font-medium text-blue-600 hover:text-blue-500 dark:text-blue-400 dark:hover:text-blue-300 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
            >
              {countdown > 0 ? `Resend in ${countdown}s` : 'Resend code'}
            </button>
          </div>

          {/* Submit Button */}
          <div className="flex space-x-3 pt-4">
            <Button
              type="button"
              variant="secondary"
              onClick={onClose}
              className="flex-1"
            >
              Cancel
            </Button>
            <Button
              type="submit"
              variant="primary"
              loading={loading}
              disabled={loading}
              className="flex-1"
            >
              Verify Email
            </Button>
          </div>
        </form>
      </div>
    </Modal>
  );
};

export default EmailVerificationModal;

