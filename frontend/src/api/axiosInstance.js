import axios from 'axios';
import tokenService from '../services/tokenService';
import authService from '../services/authService';

// Create axios instance with base configuration
const axiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Flag to prevent multiple concurrent refresh requests
let isRefreshing = false;
// Queue for requests waiting for token refresh
let failedQueue = [];

const processQueue = (error, token = null) => {
  failedQueue.forEach((prom) => {
    if (error) {
      prom.reject(error);
    } else {
      prom.resolve(token);
    }
  });
  failedQueue = [];
};

// Request interceptor to add auth token
axiosInstance.interceptors.request.use(
  async (config) => {
    const token = tokenService.getToken();
    
    // Check if token exists and is not expired
    if (token && !tokenService.isTokenExpired(token)) {
      config.headers.Authorization = `Bearer ${token}`;
    } else if (token && tokenService.isTokenExpired(token)) {
      // Token expired, try to refresh
      const refreshToken = tokenService.getRefreshToken();
      if (refreshToken && !isRefreshing) {
        try {
          isRefreshing = true;
          const { token: newToken } = await authService.refreshToken();
          config.headers.Authorization = `Bearer ${newToken}`;
          isRefreshing = false;
        } catch (error) {
          isRefreshing = false;
          // Refresh failed, clear tokens and redirect to login
          authService.forceLogout();
          return Promise.reject(error);
        }
      } else if (!refreshToken) {
        // No refresh token, clear and redirect
        authService.forceLogout();
        return Promise.reject(new Error('No refresh token available'));
      }
    }
    
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor to handle errors and token refresh
axiosInstance.interceptors.response.use(
  (response) => {
    return response;
  },
  async (error) => {
    const originalRequest = error.config;

    // Enhanced error logging
    if (error.response) {
      console.error('API Error:', {
        status: error.response.status,
        statusText: error.response.statusText,
        url: error.config?.url,
        method: error.config?.method,
        data: error.response.data,
      });
    } else if (error.request) {
      console.error('Network Error:', error.request);
    } else {
      console.error('Error:', error.message);
    }

    // Handle 401 Unauthorized - Token expired or invalid
    if (error.response?.status === 401 && !originalRequest._retry) {
      // Prevent infinite loops - don't retry refresh token endpoint
      if (originalRequest.url?.includes('/auth/refresh')) {
        // Refresh token expired or invalid, force logout
        authService.forceLogout();
        return Promise.reject(error);
      }

      originalRequest._retry = true;
      const refreshToken = tokenService.getRefreshToken();

      if (refreshToken) {
        // If already refreshing, add to queue
        if (isRefreshing) {
          return new Promise((resolve, reject) => {
            failedQueue.push({ resolve, reject });
          })
            .then((token) => {
              originalRequest.headers.Authorization = `Bearer ${token}`;
              return axiosInstance(originalRequest);
            })
            .catch((err) => {
              return Promise.reject(err);
            });
        }

        // Set refreshing flag
        isRefreshing = true;

        try {
          const { token } = await authService.refreshToken();

          // Process queued requests
          processQueue(null, token);

          // Retry original request with new token
          originalRequest.headers.Authorization = `Bearer ${token}`;
          return axiosInstance(originalRequest);
        } catch (refreshError) {
          // Process queued requests with error
          processQueue(refreshError, null);

          // If refresh fails, force logout
          authService.forceLogout();
          return Promise.reject(refreshError);
        } finally {
          isRefreshing = false;
        }
      } else {
        // No refresh token available, force logout
        authService.forceLogout();
        return Promise.reject(error);
      }
    }

    // Handle 403 Forbidden - User doesn't have permission
    if (error.response?.status === 403) {
      console.error('Access forbidden:', error.response.data);
      // Optionally redirect to unauthorized page
      // window.location.href = '/unauthorized';
    }

    return Promise.reject(error);
  }
);

export default axiosInstance