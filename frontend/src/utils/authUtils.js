// Utility functions for authentication

/**
 * Decode a JWT token and return its payload
 * @param {string} token - JWT token to decode
 * @returns {Object|null} Decoded payload or null if invalid
 */
export const decodeToken = (token) => {
  if (!token) return null;
  
  try {
    const base64Url = token.split('.')[1];
    const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
    const jsonPayload = decodeURIComponent(atob(base64).split('').map(c => {
      return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
    }).join(''));
    
    return JSON.parse(jsonPayload);
  } catch (error) {
    return null;
  }
};

/**
 * Check if a JWT token is expired
 * @param {string} token - JWT token to check
 * @returns {boolean} True if token is expired, false otherwise
 */
export const isTokenExpired = (token) => {
  if (!token) return true;
  
  const decoded = decodeToken(token);
  if (!decoded || !decoded.exp) return true;
  
  const currentTime = Date.now() / 1000;
  return decoded.exp < currentTime;
};

/**
 * Get remaining time until token expiration in milliseconds
 * @param {string} token - JWT token to check
 * @returns {number} Milliseconds until expiration, or 0 if already expired
 */
export const getTokenTimeRemaining = (token) => {
  if (!token) return 0;
  
  const decoded = decodeToken(token);
  if (!decoded || !decoded.exp) return 0;
  
  const currentTime = Date.now() / 1000;
  const timeRemaining = (decoded.exp - currentTime) * 1000;
  
  return Math.max(0, timeRemaining);
};

/**
 * Check if user has required role
 * @param {Array} userRoles - Array of user roles
 * @param {string|Array} requiredRoles - Role(s) required to access resource
 * @returns {boolean} True if user has required role(s)
 */
export const hasRequiredRole = (userRoles, requiredRoles) => {
  if (!userRoles || userRoles.length === 0) return false;
  
  if (typeof requiredRoles === 'string') {
    return userRoles.includes(requiredRoles);
  }
  
  if (Array.isArray(requiredRoles)) {
    return requiredRoles.some(role => userRoles.includes(role));
  }
  
  return false;
};

export default {
  decodeToken,
  isTokenExpired,
  getTokenTimeRemaining,
  hasRequiredRole
};