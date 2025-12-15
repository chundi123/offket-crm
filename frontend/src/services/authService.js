/**
 * Auth Service
 * Handles authentication operations including login, logout, and token refresh
 */
import axiosInstance from '../api/axiosInstance';
import tokenService from './tokenService';

class AuthService {
  /**
   * Login user and store tokens
   */
  async login(credentials) {
    try {
      const response = await axiosInstance.post('/auth/login', credentials);
      const { token, refreshToken, user } = response.data;
      
      // Store tokens
      tokenService.storeTokens(token, refreshToken);
      
      return {
        token,
        refreshToken,
        user,
      };
    } catch (error) {
      console.error('Login error:', error);
      throw error;
    }
  }

  /**
   * Register new user
   */
  async register(userData) {
    try {
      const response = await axiosInstance.post('/auth/register', userData);
      return response.data;
    } catch (error) {
      console.error('Registration error:', error);
      throw error;
    }
  }

  /**
   * Logout user and clear tokens
   */
  async logout() {
    try {
      // Call logout endpoint to invalidate token on server
      await axiosInstance.post('/auth/logout');
    } catch (error) {
      console.error('Logout API error:', error);
      // Continue with local logout even if API call fails
    } finally {
      // Clear tokens locally
      tokenService.clearTokens();
    }
  }

  /**
   * Refresh access token using refresh token
   */
  async refreshToken() {
    try {
      const refreshToken = tokenService.getRefreshToken();
      
      if (!refreshToken) {
        throw new Error('No refresh token available');
      }

      // Use a separate axios instance without interceptors to avoid infinite loop
      const baseURL = import.meta.env.VITE_API_BASE_URL || '/api';
      const response = await axios.post(`${baseURL}/auth/refresh`, {
        refreshToken,
      }, {
        headers: {
          'Content-Type': 'application/json',
        },
      });

      const { token, refreshToken: newRefreshToken } = response.data;
      
      // Store new tokens
      tokenService.storeTokens(token, newRefreshToken || refreshToken);
      
      return {
        token,
        refreshToken: newRefreshToken || refreshToken,
      };
    } catch (error) {
      console.error('Token refresh error:', error);
      // Clear tokens on refresh failure
      tokenService.clearTokens();
      throw error;
    }
  }

  /**
   * Check if user is authenticated
   */
  isAuthenticated() {
    const token = tokenService.getToken();
    if (!token) return false;
    
    return !tokenService.isTokenExpired(token);
  }

  /**
   * Get current user from token
   */
  getCurrentUser() {
    return tokenService.getUserFromToken();
  }

  /**
   * Force logout (clear tokens and redirect)
   */
  forceLogout() {
    tokenService.clearTokens();
    
    // Redirect to login page
    if (typeof window !== 'undefined') {
      window.location.href = '/login';
    }
  }
}

// Import axios for refresh token call (without interceptors)
import axios from 'axios';

const authService = new AuthService();
export default authService;

