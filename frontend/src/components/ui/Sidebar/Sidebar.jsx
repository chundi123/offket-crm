import React, { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import {
  HomeIcon,
  UserGroupIcon,
  ChartBarIcon,
  Cog6ToothIcon,
  BellIcon,
  DocumentTextIcon,
  TicketIcon,
  CheckCircleIcon,
  XMarkIcon,
  Bars3Icon,
} from '@heroicons/react/24/outline';
import { ROUTES } from '../../../constants/routes';
import { ROLES } from '../../../constants/roles';
import { useAuth } from '../../../hooks/useAuth';

/**
 * Sidebar Component
 * Enterprise-grade sidebar navigation with role-based menu items
 */
const Sidebar = ({ isOpen, onClose, user }) => {
  const location = useLocation();
  const navigate = useNavigate();
  const { logout, user: authUser } = useAuth();
  const currentUser = user || authUser;

  const menuItems = [
    {
      name: 'Dashboard',
      icon: HomeIcon,
      path: ROUTES.DASHBOARD.ROOT,
      roles: [ROLES.SUPER_ADMIN, ROLES.ADMIN, ROLES.MANAGER, ROLES.SALES, ROLES.SUPPORT],
    },
    {
      name: 'Leads',
      icon: UserGroupIcon,
      path: ROUTES.LEADS.LIST,
      roles: [ROLES.SUPER_ADMIN, ROLES.ADMIN, ROLES.MANAGER, ROLES.SALES],
      badge: null,
    },
    {
      name: 'Deals',
      icon: ChartBarIcon,
      path: ROUTES.DEALS.LIST,
      roles: [ROLES.SUPER_ADMIN, ROLES.ADMIN, ROLES.MANAGER, ROLES.SALES],
    },
    {
      name: 'Contacts',
      icon: UserGroupIcon,
      path: ROUTES.CONTACTS.LIST,
      roles: [ROLES.SUPER_ADMIN, ROLES.ADMIN, ROLES.MANAGER, ROLES.SALES, ROLES.SUPPORT],
    },
    {
      name: 'Tickets',
      icon: TicketIcon,
      path: ROUTES.TICKETS.LIST,
      roles: [ROLES.SUPER_ADMIN, ROLES.ADMIN, ROLES.SUPPORT],
    },
    {
      name: 'Tasks',
      icon: CheckCircleIcon,
      path: ROUTES.TASKS.LIST,
      roles: [ROLES.SUPER_ADMIN, ROLES.ADMIN, ROLES.MANAGER, ROLES.SALES, ROLES.SUPPORT, ROLES.USER],
    },
    {
      name: 'Reports',
      icon: DocumentTextIcon,
      path: ROUTES.COMMON.REPORTS,
      roles: [ROLES.SUPER_ADMIN, ROLES.ADMIN, ROLES.MANAGER],
    },
    {
      name: 'Notifications',
      icon: BellIcon,
      path: ROUTES.COMMON.NOTIFICATIONS,
      roles: [ROLES.SUPER_ADMIN, ROLES.ADMIN, ROLES.MANAGER, ROLES.SALES, ROLES.SUPPORT, ROLES.USER],
      badge: null,
    },
    {
      name: 'Settings',
      icon: Cog6ToothIcon,
      path: ROUTES.COMMON.SETTINGS,
      roles: [ROLES.SUPER_ADMIN, ROLES.ADMIN, ROLES.MANAGER, ROLES.SALES, ROLES.SUPPORT, ROLES.USER],
    },
  ];

  const adminMenuItems = [
    {
      name: 'Users',
      icon: UserGroupIcon,
      path: ROUTES.ADMIN.USERS,
      roles: [ROLES.SUPER_ADMIN, ROLES.ADMIN],
    },
    {
      name: 'Roles',
      icon: Cog6ToothIcon,
      path: ROUTES.ADMIN.ROLES,
      roles: [ROLES.SUPER_ADMIN, ROLES.ADMIN],
    },
    {
      name: 'Audit Logs',
      icon: DocumentTextIcon,
      path: ROUTES.ADMIN.AUDIT_LOGS,
      roles: [ROLES.SUPER_ADMIN, ROLES.ADMIN],
    },
  ];

  const userRole = currentUser?.roles?.[0]?.name || ROLES.USER;

  const filteredMenuItems = menuItems.filter((item) =>
    item.roles.includes(userRole)
  );

  const filteredAdminItems = adminMenuItems.filter((item) =>
    item.roles.includes(userRole)
  );

  const isActive = (path) => {
    if (path === ROUTES.DASHBOARD.ROOT) {
      return location.pathname === path;
    }
    return location.pathname.startsWith(path);
  };

  const handleLogout = async () => {
    try {
      await logout();
      navigate(ROUTES.AUTH.LOGIN);
    } catch (error) {
      console.error('Logout error:', error);
    }
  };

  return (
    <>
      {/* Mobile Overlay */}
      {isOpen && (
        <div
          className="fixed inset-0 bg-gray-900/50 z-40 lg:hidden"
          onClick={onClose}
          aria-hidden="true"
        />
      )}

      {/* Sidebar */}
      <aside
        className={`
          fixed top-0 left-0 z-50 h-full w-64 bg-white dark:bg-gray-900 border-r border-gray-200 dark:border-gray-800
          transform transition-transform duration-300 ease-in-out
          lg:translate-x-0 lg:static lg:z-auto
          ${isOpen ? 'translate-x-0' : '-translate-x-full'}
        `}
      >
        <div className="flex flex-col h-full">
          {/* Header */}
          <div className="flex items-center justify-between p-4 border-b border-gray-200 dark:border-gray-800">
            <Link to={ROUTES.DASHBOARD.ROOT} className="flex items-center space-x-2">
              <div className="w-8 h-8 bg-blue-600 rounded-lg flex items-center justify-center">
                <span className="text-white font-bold text-lg">O</span>
              </div>
              <span className="text-xl font-bold text-gray-900 dark:text-white">
                Offket CRM
              </span>
            </Link>
            <button
              onClick={onClose}
              className="lg:hidden p-1 rounded-md text-gray-500 hover:text-gray-700 dark:hover:text-gray-300"
              aria-label="Close sidebar"
            >
              <XMarkIcon className="w-6 h-6" />
            </button>
          </div>

          {/* Navigation */}
          <nav className="flex-1 overflow-y-auto p-4 space-y-1">
            {filteredMenuItems.map((item) => {
              const Icon = item.icon;
              const active = isActive(item.path);

              return (
                <Link
                  key={item.name}
                  to={item.path}
                  onClick={() => {
                    if (window.innerWidth < 1024) {
                      onClose();
                    }
                  }}
                  className={`
                    flex items-center space-x-3 px-4 py-3 rounded-lg transition-colors
                    ${
                      active
                        ? 'bg-blue-50 text-blue-600 dark:bg-blue-900/20 dark:text-blue-400'
                        : 'text-gray-700 hover:bg-gray-50 dark:text-gray-300 dark:hover:bg-gray-800'
                    }
                  `}
                >
                  <Icon className="w-5 h-5" />
                  <span className="font-medium">{item.name}</span>
                  {item.badge && (
                    <span className="ml-auto bg-red-500 text-white text-xs px-2 py-1 rounded-full">
                      {item.badge}
                    </span>
                  )}
                </Link>
              );
            })}

            {/* Admin Section */}
            {filteredAdminItems.length > 0 && (
              <>
                <div className="pt-4 mt-4 border-t border-gray-200 dark:border-gray-800">
                  <p className="px-4 text-xs font-semibold text-gray-500 dark:text-gray-400 uppercase tracking-wider">
                    Administration
                  </p>
                </div>
                <div className="mt-2 space-y-1">
                  {filteredAdminItems.map((item) => {
                    const Icon = item.icon;
                    const active = isActive(item.path);

                    return (
                      <Link
                        key={item.name}
                        to={item.path}
                        onClick={() => {
                          if (window.innerWidth < 1024) {
                            onClose();
                          }
                        }}
                        className={`
                          flex items-center space-x-3 px-4 py-3 rounded-lg transition-colors
                          ${
                            active
                              ? 'bg-blue-50 text-blue-600 dark:bg-blue-900/20 dark:text-blue-400'
                              : 'text-gray-700 hover:bg-gray-50 dark:text-gray-300 dark:hover:bg-gray-800'
                          }
                        `}
                      >
                        <Icon className="w-5 h-5" />
                        <span className="font-medium">{item.name}</span>
                      </Link>
                    );
                  })}
                </div>
              </>
            )}
          </nav>

          {/* Footer */}
          <div className="p-4 border-t border-gray-200 dark:border-gray-800">
            <div className="flex items-center space-x-3 mb-3">
              <div className="w-10 h-10 rounded-full bg-blue-600 flex items-center justify-center">
                <span className="text-white font-semibold">
                  {currentUser?.username?.charAt(0).toUpperCase() || 'U'}
                </span>
              </div>
              <div className="flex-1 min-w-0">
                <p className="text-sm font-medium text-gray-900 dark:text-white truncate">
                  {currentUser?.username || 'User'}
                </p>
                <p className="text-xs text-gray-500 dark:text-gray-400 truncate">
                  {currentUser?.email || ''}
                </p>
              </div>
            </div>
            <button
              onClick={handleLogout}
              className="w-full px-4 py-2 text-sm text-red-600 hover:bg-red-50 dark:hover:bg-red-900/20 rounded-lg transition-colors"
            >
              Sign Out
            </button>
          </div>
        </div>
      </aside>
    </>
  );
};

export default Sidebar;

