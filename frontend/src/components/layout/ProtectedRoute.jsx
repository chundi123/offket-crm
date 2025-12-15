import React from 'react'
import { useSelector } from 'react-redux'
import { Navigate, Outlet } from 'react-router-dom'
import { isTokenExpired } from '../../utils/authUtils'
import tokenService from '../../services/tokenService'

const ProtectedRoute = ({ children, allowedRoles }) => {
  const { isAuthenticated, user, token } = useSelector(state => state.auth)
  
  // Check if token is expired
  const tokenExpired = token ? isTokenExpired(token) : true
  
  // If not authenticated or token is expired, redirect to login
  if (!isAuthenticated || tokenExpired) {
    return <Navigate to="/login" replace />
  }
  
  // Extract and normalize user roles - handle multiple formats
  let userRoles = [];
  if (user?.roles) {
    if (Array.isArray(user.roles)) {
      userRoles = user.roles.map(role => {
        if (typeof role === 'string') {
          return role.replace(/^ROLE_/, '').toUpperCase();
        } else if (role && typeof role === 'object') {
          // Handle role objects like {name: 'ADMIN'} or {authority: 'ROLE_ADMIN'}
          const roleName = role.name || role.role || role.authority || role;
          return roleName.toString().replace(/^ROLE_/, '').toUpperCase();
        }
        return role;
      });
    } else if (typeof user.roles === 'string') {
      userRoles = [user.roles.replace(/^ROLE_/, '').toUpperCase()];
    }
  }
  
  // Also check token for roles as fallback
  if (userRoles.length === 0 && token) {
    try {
      const decoded = tokenService.decodeToken(token);
      if (decoded?.roles || decoded?.authorities) {
        const tokenRoles = decoded.roles || decoded.authorities;
        userRoles = Array.isArray(tokenRoles) 
          ? tokenRoles.map(r => String(r).replace(/^ROLE_/, '').toUpperCase())
          : [String(tokenRoles).replace(/^ROLE_/, '').toUpperCase()];
      }
    } catch (e) {
      // Ignore token decode errors
      console.warn('Could not decode token for roles:', e);
    }
  }
  
  // CRITICAL: Admin users can access EVERYTHING - check this FIRST
  const isAdmin = userRoles.includes('ADMIN') || userRoles.includes('SUPER_ADMIN') || 
                  user?.email === 'admin@offket.com' || user?.username === 'admin' ||
                  user?.email?.toLowerCase() === 'admin@offket.com';
  
  if (isAdmin) {
    // Admin has access to all routes regardless of allowedRoles
    return children ? <>{children}</> : <Outlet />
  }
  
  // If allowedRoles is specified and user is not admin, check permissions
  if (allowedRoles && allowedRoles.length > 0) {
    // If user has no roles, deny access
    if (!userRoles || userRoles.length === 0) {
      console.warn('User has no roles. User object:', user);
      return <Navigate to="/unauthorized" replace />
    }
    
    const normalizedAllowedRoles = allowedRoles.map(role => {
      if (typeof role === 'string') {
        return role.replace(/^ROLE_/, '').toUpperCase();
      }
      return role;
    });
    
    const hasPermission = normalizedAllowedRoles.some(role => userRoles.includes(role))
    
    // If user doesn't have required role, redirect to unauthorized
    if (!hasPermission) {
      console.warn('Access denied. User roles:', userRoles, 'Required:', normalizedAllowedRoles, 'User:', user);
      return <Navigate to="/unauthorized" replace />
    }
  }
  
  // If used as layout route (with nested routes), use Outlet
  // If used with children prop, render children
  return children ? <>{children}</> : <Outlet />
}

export default ProtectedRoute