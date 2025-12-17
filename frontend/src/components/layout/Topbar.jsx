import React, { useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { Link } from 'react-router-dom';
import Avatar from '../ui/Avatar';
import NotificationBell from '../ui/Notification/NotificationBell';
import ThemeSwitcher from '../ui/ThemeSwitcher/ThemeSwitcher';

const Topbar = () => {
  const dispatch = useDispatch();
  const { user } = useSelector((state) => state.auth);
  const [isProfileMenuOpen, setIsProfileMenuOpen] = useState(false);

  // Helper function to normalize role
  const normalizeRole = (role) => {
    if (!role) return null;
    const roleStr = typeof role === 'string' ? role.toUpperCase() : String(role).toUpperCase();
    return roleStr.replace(/^ROLE_/, '');
  };

  // Get user roles and check permissions
  const userRoles = user?.roles || user?.role || [];
  let normalizedRoles = [];
  
  if (Array.isArray(userRoles)) {
    normalizedRoles = userRoles.map(role => {
      if (typeof role === 'string') {
        return normalizeRole(role);
      } else if (role && typeof role === 'object') {
        return normalizeRole(role.name || role.role || role.authority || role);
      }
      return normalizeRole(role);
    }).filter(Boolean);
  } else if (typeof userRoles === 'string') {
    normalizedRoles = [normalizeRole(userRoles)].filter(Boolean);
  }
  
  const isAdmin = normalizedRoles.includes('ADMIN') && !normalizedRoles.includes('SUPER_ADMIN');

  return (
    <header className="sticky top-0 z-30 bg-white dark:bg-gray-800 border-b border-gray-200 dark:border-gray-700">
      <div className="px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between h-16">
          {/* Left section */}
          <div className="flex items-center">
            <div className="flex-shrink-0 flex items-center">
              <div className="bg-blue-600 text-white p-1.5 rounded-lg">
                <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4" />
                </svg>
              </div>
              <span className="ml-2 text-xl font-bold text-gray-800 dark:text-white hidden md:block">Offket CRM</span>
            </div>
          </div>

          {/* Right section */}
          <div className="flex items-center space-x-4">
            {/* Theme switcher */}
            <ThemeSwitcher />

            {/* Notifications */}
            <NotificationBell />

            {/* Profile menu */}
            <div className="relative">
              <button
                className="flex items-center max-w-xs rounded-full focus:outline-none"
                onClick={() => setIsProfileMenuOpen(!isProfileMenuOpen)}
              >
                <Avatar 
                  name={user?.name || 'User'} 
                  size="md" 
                />
              </button>

              {/* Profile dropdown */}
              {isProfileMenuOpen && (
                <>
                  <div 
                    className="fixed inset-0 z-10" 
                    onClick={() => setIsProfileMenuOpen(false)}
                  ></div>
                  <div className="origin-top-right absolute right-0 mt-2 w-56 rounded-md shadow-lg bg-white dark:bg-gray-700 ring-1 ring-black ring-opacity-5 z-20">
                    <div className="py-1">
                      <div className="px-4 py-2 border-b border-gray-200 dark:border-gray-600">
                        <p className="text-sm font-medium text-gray-900 dark:text-white">{user?.name}</p>
                        <p className="text-sm text-gray-500 dark:text-gray-300">{user?.email}</p>
                        <p className="text-xs text-gray-400 dark:text-gray-400 mt-1 capitalize">
                          {(user?.roles && Array.isArray(user.roles) && user.roles.length > 0 
                            ? user.roles[0] 
                            : user?.role || 'user')?.toLowerCase()}
                        </p>
                      </div>
                      <Link
                        to="/profile"
                        className="block px-4 py-2 text-sm text-gray-700 hover:bg-gray-100 dark:text-gray-300 dark:hover:bg-gray-600"
                        onClick={() => setIsProfileMenuOpen(false)}
                      >
                        Your Profile
                      </Link>
                      {isAdmin && (
                        <Link
                          to="/settings"
                          className="block px-4 py-2 text-sm text-gray-700 hover:bg-gray-100 dark:text-gray-300 dark:hover:bg-gray-600"
                          onClick={() => setIsProfileMenuOpen(false)}
                        >
                          Settings
                        </Link>
                      )}
                      <button
                        className="block w-full text-left px-4 py-2 text-sm text-gray-700 hover:bg-gray-100 dark:text-gray-300 dark:hover:bg-gray-600"
                        onClick={() => {
                          // dispatch(logout());
                          setIsProfileMenuOpen(false);
                        }}
                      >
                        Sign out
                      </button>
                    </div>
                  </div>
                </>
              )}
            </div>
          </div>
        </div>
      </div>
    </header>
  );
};

export default Topbar;