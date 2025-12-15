import React from 'react';
import { Outlet, Navigate, useLocation } from 'react-router-dom';
import ProtectedRoute from '../../components/layout/ProtectedRoute';
import AdminDashboard from './AdminDashboard';
import UsersPage from './UsersPage';
import RolesPage from './RolesPage';
import AuditLogsPage from './AuditLogsPage';
import SuperAdminDashboard from './SuperAdminDashboard';
import ManagerDashboard from './ManagerDashboard';

/**
 * AdminPage - Main container for admin routes
 * Handles nested routing for admin section
 */
const AdminPage = () => {
  const location = useLocation();

  // If accessing /admin without a sub-route, redirect to dashboard
  if (location.pathname === '/admin' || location.pathname === '/admin/') {
    return <Navigate to="/admin/dashboard" replace />;
  }

  return (
    <ProtectedRoute allowedRoles={['ADMIN']}>
      <Outlet />
    </ProtectedRoute>
  );
};

// Export individual admin components for use in router
export { AdminDashboard, UsersPage, RolesPage, AuditLogsPage, SuperAdminDashboard, ManagerDashboard };
export default AdminPage;

