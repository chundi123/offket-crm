import axiosInstance from './axiosInstance'
import tokenService from '../services/tokenService'

const authApi = {
  login: async (credentials) => {
    try {
      const response = await axiosInstance.post('/auth/login', credentials)
      return response
    } catch (error) {
      console.error('Login API Error:', error)
      throw error
    }
  },
  
  register: async (userData) => {
    try {
      const response = await axiosInstance.post('/auth/register', userData)
      return response
    } catch (error) {
      console.error('Register API Error:', error)
      throw error
    }
  },
  
  logout: async () => {
    try {
      // Get token from storage
      const token = tokenService.getToken()
      // Backend expects token in request body
      const response = await axiosInstance.post('/auth/logout', { 
        token: token ? `Bearer ${token}` : '' 
      })
      return response
    } catch (error) {
      console.error('Logout API Error:', error)
      throw error
    }
  },

  refreshToken: async (refreshToken) => {
    try {
      const response = await axiosInstance.post('/auth/refresh', { refreshToken })
      return response
    } catch (error) {
      console.error('Refresh Token API Error:', error)
      throw error
    }
  },

  // Email Verification
  sendVerificationCode: async (email) => {
    try {
      const response = await axiosInstance.post('/auth/send-verification-code', { email })
      return response
    } catch (error) {
      console.error('Send Verification Code API Error:', error)
      throw error
    }
  },

  verifyCode: async (email, code) => {
    try {
      const response = await axiosInstance.post('/auth/verify-code', { email, code })
      return response
    } catch (error) {
      console.error('Verify Code API Error:', error)
      throw error
    }
  },

  // Forgot Password
  forgotPassword: async (emailOrObject) => {
    try {
      // Handle both string and object formats
      const email = typeof emailOrObject === 'string' ? emailOrObject : emailOrObject.email;
      const response = await axiosInstance.post('/auth/forgot-password', { email })
      return response
    } catch (error) {
      console.error('Forgot Password API Error:', error)
      throw error
    }
  },

  verifyPasswordResetCode: async (email, code) => {
    try {
      const response = await axiosInstance.post('/auth/verify-password-reset-code', { email, code })
      return response
    } catch (error) {
      console.error('Verify Password Reset Code API Error:', error)
      throw error
    }
  },

  resetPassword: async (email, code, newPassword) => {
    try {
      // Ensure all values are strings
      const requestBody = {
        email: String(email),
        code: String(code),
        newPassword: String(newPassword)
      };
      console.log('Sending reset password request:', { ...requestBody, newPassword: '***' });
      const response = await axiosInstance.post('/auth/reset-password', requestBody)
      return response
    } catch (error) {
      console.error('Reset Password API Error:', error)
      throw error
    }
  }
}

export default authApi