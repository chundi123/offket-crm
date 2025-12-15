/**
 * Token Service
 * Handles JWT token storage, retrieval, and validation
 */

const TOKEN_KEY = 'token';
const REFRESH_TOKEN_KEY = 'refreshToken';
const TOKEN_EXPIRY_KEY = 'tokenExpiry';

/**
 * Store tokens in localStorage
 */
export const storeTokens = (token, refreshToken = null) => {
  try {
    if (token) {
      localStorage.setItem(TOKEN_KEY, token);
      
      // Decode and store token expiry
      const decoded = decodeToken(token);
      if (decoded && decoded.exp) {
        const expiryTime = decoded.exp * 1000; // Convert to milliseconds
        localStorage.setItem(TOKEN_EXPIRY_KEY, expiryTime.toString());
      }
    }
    
    if (refreshToken) {
      localStorage.setItem(REFRESH_TOKEN_KEY, refreshToken);
    }
  } catch (error) {
    console.error('Error storing tokens:', error);
  }
};

/**
 * Get access token from storage
 */
export const getToken = () => {
  try {
    return localStorage.getItem(TOKEN_KEY);
  } catch (error) {
    console.error('Error getting token:', error);
    return null;
  }
};

/**
 * Get refresh token from storage
 */
export const getRefreshToken = () => {
  try {
    return localStorage.getItem(REFRESH_TOKEN_KEY);
  } catch (error) {
    console.error('Error getting refresh token:', error);
    return null;
  }
};

/**
 * Clear all tokens from storage
 */
export const clearTokens = () => {
  try {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(REFRESH_TOKEN_KEY);
    localStorage.removeItem(TOKEN_EXPIRY_KEY);
  } catch (error) {
    console.error('Error clearing tokens:', error);
  }
};

/**
 * Decode JWT token
 */
export const decodeToken = (token) => {
  if (!token) return null;
  
  try {
    const base64Url = token.split('.')[1];
    if (!base64Url) return null;
    
    const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
    const jsonPayload = decodeURIComponent(
      atob(base64)
        .split('')
        .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    );
    
    return JSON.parse(jsonPayload);
  } catch (error) {
    console.error('Error decoding token:', error);
    return null;
  }
};

/**
 * Check if token is expired
 */
export const isTokenExpired = (token = null) => {
  const tokenToCheck = token || getToken();
  if (!tokenToCheck) return true;
  
  const decoded = decodeToken(tokenToCheck);
  if (!decoded || !decoded.exp) return true;
  
  const currentTime = Date.now() / 1000;
  return decoded.exp < currentTime;
};

/**
 * Get token expiration time
 */
export const getTokenExpiry = () => {
  try {
    const expiry = localStorage.getItem(TOKEN_EXPIRY_KEY);
    return expiry ? parseInt(expiry, 10) : null;
  } catch (error) {
    console.error('Error getting token expiry:', error);
    return null;
  }
};

/**
 * Get time remaining until token expires (in milliseconds)
 */
export const getTokenTimeRemaining = () => {
  const expiry = getTokenExpiry();
  if (!expiry) return 0;
  
  const currentTime = Date.now();
  const timeRemaining = expiry - currentTime;
  
  return Math.max(0, timeRemaining);
};

/**
 * Check if token will expire soon (within specified minutes)
 */
export const isTokenExpiringSoon = (minutes = 5) => {
  const timeRemaining = getTokenTimeRemaining();
  const minutesRemaining = timeRemaining / (1000 * 60);
  
  return minutesRemaining <= minutes && minutesRemaining > 0;
};

/**
 * Get user info from token
 */
export const getUserFromToken = () => {
  const token = getToken();
  if (!token) return null;
  
  const decoded = decodeToken(token);
  if (!decoded) return null;
  
  // Handle roles - convert string to array if needed
  let roles = decoded.roles || decoded.authorities || [];
  if (typeof roles === 'string') {
    // If roles is a string like "ROLE_SALE", convert to array
    roles = [roles];
  } else if (!Array.isArray(roles)) {
    roles = [];
  }
  
  // Clean up role names (remove "ROLE_" prefix if present)
  roles = roles.map(role => {
    if (typeof role === 'string') {
      // Remove "ROLE_" prefix and convert to uppercase
      const cleanRole = role.replace(/^ROLE_/, '').toUpperCase();
      return cleanRole;
    }
    return role;
  });

  return {
    id: decoded.sub || decoded.id || decoded.userId,
    username: decoded.username || decoded.preferred_username,
    email: decoded.email || decoded.sub, // Use sub (email) if email not present
    roles: roles,
    exp: decoded.exp,
    iat: decoded.iat,
  };
};

export default {
  storeTokens,
  getToken,
  getRefreshToken,
  clearTokens,
  decodeToken,
  isTokenExpired,
  getTokenExpiry,
  getTokenTimeRemaining,
  isTokenExpiringSoon,
  getUserFromToken,
};

