import React, { useState, useEffect } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import { logout } from '../../store/slices/authSlice';
import Avatar from '../ui/Avatar';

const Sidebar = () => {
  const dispatch = useDispatch();
  const location = useLocation();
  const { user } = useSelector((state) => state.auth);
  
  const [isOpen, setIsOpen] = useState(false);
  const [expandedMenus, setExpandedMenus] = useState({});

  const toggleMenu = (menuName) => {
    setExpandedMenus(prev => ({
      ...prev,
      [menuName]: !prev[menuName]
    }));
  };

  // Helper function to normalize role
  const normalizeRole = (role) => {
    if (!role) return null;
    const roleStr = typeof role === 'string' ? role.toUpperCase() : String(role).toUpperCase();
    return roleStr.replace(/^ROLE_/, '');
  };

  // Get user roles and check permissions
  // Handle multiple possible formats: user.roles (array), user.role (string), or from token
  const userRoles = user?.roles || user?.role || [];
  
  // Handle different role formats: array of strings, array of objects, or single value
  let normalizedRoles = [];
  
  // If it's an array
  if (Array.isArray(userRoles)) {
    normalizedRoles = userRoles.map(role => {
      if (typeof role === 'string') {
        return normalizeRole(role);
      } else if (role && typeof role === 'object') {
        // Handle role objects like {id: 1, name: 'ADMIN'} or {authority: 'ROLE_ADMIN'}
        return normalizeRole(role.name || role.role || role.authority || role);
      }
      return normalizeRole(role);
    }).filter(Boolean);
  } 
  // If it's a single string value
  else if (typeof userRoles === 'string') {
    normalizedRoles = [normalizeRole(userRoles)].filter(Boolean);
  }
  // If it's a Set (from backend)
  else if (userRoles && typeof userRoles === 'object' && userRoles.size !== undefined) {
    normalizedRoles = Array.from(userRoles).map(role => normalizeRole(role)).filter(Boolean);
  }
  
  // Fallback: Check if user has a single role field
  if (normalizedRoles.length === 0 && user?.role && typeof user.role === 'string') {
    normalizedRoles = [normalizeRole(user.role)].filter(Boolean);
  }
  
  // Final fallback: If still no roles, try to extract from token or assume admin for testing
  // This is a safety net to ensure admin users always see navigation
  if (normalizedRoles.length === 0 && user?.email === 'admin@offket.com') {
    normalizedRoles = ['ADMIN'];
  }
  
  const isSuperAdmin = normalizedRoles.includes('SUPER_ADMIN');
  const isAdmin = normalizedRoles.includes('ADMIN') && !isSuperAdmin; // Regular admin, not super admin
  const isSales = normalizedRoles.includes('SALE') || normalizedRoles.includes('SALES');
  const isSupport = normalizedRoles.includes('SUPPORT');
  
  // Get primary role for dashboard routing
  const primaryRole = isSuperAdmin ? 'SUPER_ADMIN' : isAdmin ? 'ADMIN' : isSales ? 'SALE' : isSupport ? 'SUPPORT' : null;

  // Build navigation items based on role permissions
  // SUPER_ADMIN only sees Super Admin dashboard
  const allNavItems = isSuperAdmin ? [
    {
      name: 'Super Admin Dashboard',
      href: '/dashboard/super-admin',
      icon: (
        <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6" />
        </svg>
      ),
      allowedRoles: ['SUPER_ADMIN'], // Super Admin only
    },
  ] : [
    {
      name: 'Dashboard',
      href: isAdmin ? '/admin/dashboard' : 
            isSales ? '/dashboard/sales' : 
            isSupport ? '/dashboard/support' : '/dashboard',
      icon: (
        <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6" />
        </svg>
      ),
      allowedRoles: ['ADMIN', 'SALE', 'SALES', 'SUPPORT'], // All roles can access dashboard
    },
    {
      name: 'Leads',
      href: '/leads',
      icon: (
        <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
        </svg>
      ),
      submenu: [
        { name: 'All Leads', href: '/leads' },
        { name: 'My Leads', href: '/leads/my' },
        { name: 'Lead Sources', href: '/leads/sources' },
      ],
      allowedRoles: ['ADMIN', 'SALE', 'SALES'], // Admin and Sales only
    },
    {
      name: 'Deals',
      href: '/deals',
      icon: (
        <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
        </svg>
      ),
      submenu: [
        { name: 'All Deals', href: '/deals' },
        { name: 'My Deals', href: '/deals/my' },
        { name: 'Pipeline', href: '/deals/pipeline' },
      ],
      allowedRoles: ['ADMIN', 'SALE', 'SALES'], // Admin and Sales only
    },
    {
      name: 'Contacts',
      href: '/contacts',
      icon: (
        <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
        </svg>
      ),
      allowedRoles: ['ADMIN', 'SALE', 'SALES', 'SUPPORT'], // All roles can access contacts
    },
    {
      name: 'Tasks',
      href: '/tasks',
      icon: (
        <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2" />
        </svg>
      ),
      allowedRoles: ['ADMIN', 'SALE', 'SALES', 'SUPPORT'], // All roles can access tasks
    },
    {
      name: 'Tickets',
      href: '/tickets',
      icon: (
        <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 5v2m0 4v2m0 4v2M5 5a2 2 0 00-2 2v3a2 2 0 110 4v3a2 2 0 002 2h14a2 2 0 002-2v-3a2 2 0 110-4V7a2 2 0 00-2-2H5z" />
        </svg>
      ),
      allowedRoles: ['ADMIN', 'SUPPORT'], // Admin and Support only
    },
    {
      name: 'WhatsApp',
      href: '/whatsapp',
      icon: (
        <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
        </svg>
      ),
      submenu: [
        { name: 'Inbox', href: '/whatsapp' },
        { name: 'Templates', href: '/whatsapp/templates' },
      ],
      allowedRoles: ['ADMIN'], // Admin only - WhatsApp access restricted
    },
    {
      name: 'Notifications',
      href: '/notifications',
      icon: (
        <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9" />
        </svg>
      ),
      allowedRoles: ['ADMIN', 'SALE', 'SALES', 'SUPPORT'], // All roles can access notifications
    },
    {
      name: 'Reports',
      href: '/reports',
      icon: (
        <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" />
        </svg>
      ),
      allowedRoles: ['ADMIN', 'SALE', 'SALES'], // Admin and Sales only
    },
    {
      name: 'Admin',
      href: '/admin/dashboard',
      icon: (
        <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" />
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
        </svg>
      ),
      submenu: [
        { name: 'Dashboard', href: '/admin/dashboard' },
        { name: 'User Management', href: '/admin/users' },
        { name: 'Roles & Permissions', href: '/admin/roles' },
        { name: 'Audit Logs', href: '/admin/audit-logs' },
      ],
      allowedRoles: ['ADMIN'], // Regular Admin only (not SUPER_ADMIN)
    }
  ];

  // Filter navigation items based on user roles
  // SUPER_ADMIN only sees Super Admin dashboard (already filtered above)
  const isAdminUser = isAdmin && !isSuperAdmin; // Regular admin, not super admin
  
  const navItems = allNavItems.filter(item => {
    // SUPER_ADMIN only sees Super Admin dashboard (already filtered in allNavItems)
    if (isSuperAdmin) {
      return true; // All items in allNavItems are already for SUPER_ADMIN
    }
    
    // Regular admin users can see everything
    if (isAdminUser) {
      return true;
    }
    
    // If no role restrictions, show to everyone
    if (!item.allowedRoles || item.allowedRoles.length === 0) {
      return true;
    }
    
    // Check if user has any of the allowed roles
    return item.allowedRoles.some(role => {
      const normalizedRole = role.toUpperCase().replace(/^ROLE_/, '');
      return normalizedRoles.includes(normalizedRole) || 
             normalizedRoles.includes(role.toUpperCase()) ||
             (normalizedRole === 'SALE' && normalizedRoles.includes('SALES')) ||
             (normalizedRole === 'SALES' && normalizedRoles.includes('SALE'));
    });
  });
  
  // CRITICAL FALLBACK: If no items found, check if user is admin by email/username
  // This ensures admin always sees everything even if role detection completely fails
  let finalNavItems = navItems;
  if (finalNavItems.length === 0 || finalNavItems.length < 5) {
    // If very few items or none, check admin status by email/username
    if (user?.email === 'admin@offket.com' || user?.username === 'admin' || user?.email?.includes('admin')) {
      console.warn('Role detection failed but user appears to be admin - showing all items');
      finalNavItems = allNavItems;
    }
  }
  
  // Final safety: If still no items and user exists, show at least basic items
  if (finalNavItems.length === 0 && user) {
    console.warn('No nav items found for user - showing basic items');
    finalNavItems = allNavItems.filter(item => 
      !item.allowedRoles || item.allowedRoles.length === 0
    );
  }

  const bottomNavItems = [
    {
      name: 'Settings',
      href: '/settings',
      icon: (
        <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" />
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
        </svg>
      ),
      allowedRoles: ['ADMIN'], // Admin only - Settings access restricted
    },
    {
      name: 'Profile',
      href: '/profile',
      icon: (
        <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
        </svg>
      ),
    },
    {
      name: 'AI Assistant',
      href: '/ai-assistant',
      icon: (
        <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9.663 17h4.673M12 3v1m6.364 1.636l-.707.707M21 12h-1M4 12H3m3.343-5.657l-.707-.707m2.828 9.9a5 5 0 117.072 0l-.548.547A3.374 3.374 0 0014 18.469V19a2 2 0 11-4 0v-.531c0-.895-.356-1.754-.988-2.386l-.548-.547z" />
        </svg>
      ),
    }
  ];

  const isActive = (path) => {
    return location.pathname === path;
  };

  const handleLogout = () => {
    dispatch(logout());
  };

  return (
    <>
      {/* Mobile menu button */}
      <button
        className="md:hidden fixed top-4 left-4 z-50 p-2 rounded-md text-gray-700 dark:text-gray-300 bg-white dark:bg-gray-800 shadow-md"
        onClick={() => setIsOpen(!isOpen)}
      >
        <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d={isOpen ? "M6 18L18 6M6 6l12 12" : "M4 6h16M4 12h16M4 18h16"} />
        </svg>
      </button>

      {/* Sidebar backdrop for mobile */}
      {isOpen && (
        <div 
          className="fixed inset-0 z-40 bg-black bg-opacity-50 md:hidden"
          onClick={() => setIsOpen(false)}
        ></div>
      )}

      {/* Sidebar */}
      <div 
        className={`fixed inset-y-0 left-0 z-40 w-64 bg-white dark:bg-gray-800 shadow-lg transform transition-transform duration-300 ease-in-out md:translate-x-0 ${
          isOpen ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        <div className="flex flex-col h-full">
          {/* Logo */}
          <div className="flex items-center justify-between p-4 border-b border-gray-200 dark:border-gray-700">
            <div className="flex items-center space-x-2">
              <div className="bg-blue-600 text-white p-2 rounded-lg">
                <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4" />
                </svg>
              </div>
              <span className="text-xl font-bold text-gray-800 dark:text-white">Offket CRM</span>
            </div>
          </div>

          {/* Navigation */}
          <nav className="flex-1 px-2 py-4 overflow-y-auto">
            <ul className="space-y-1">
              {finalNavItems.length === 0 && (
                <li className="px-3 py-2 text-sm text-gray-500 dark:text-gray-400">
                  No navigation items available. Check your role permissions.
                </li>
              )}
              {finalNavItems.map((item) => (
                <li key={item.name}>
                  {!item.submenu ? (
                    <Link
                      to={item.href}
                      className={`flex items-center p-3 text-base font-normal rounded-lg transition-colors duration-200 ${
                        isActive(item.href)
                          ? 'bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-100'
                          : 'text-gray-700 hover:bg-gray-100 dark:text-gray-300 dark:hover:bg-gray-700'
                      }`}
                      onClick={() => setIsOpen(false)}
                    >
                      {item.icon}
                      <span className="ml-3">{item.name}</span>
                    </Link>
                  ) : (
                    <>
                      <button
                        onClick={() => toggleMenu(item.name)}
                        className={`w-full flex items-center justify-between p-3 text-base font-normal rounded-lg transition-colors duration-200 ${
                          isActive(item.href)
                            ? 'bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-100'
                            : 'text-gray-700 hover:bg-gray-100 dark:text-gray-300 dark:hover:bg-gray-700'
                        }`}
                      >
                        <div className="flex items-center">
                          {item.icon}
                          <span className="ml-3">{item.name}</span>
                        </div>
                        <svg 
                          className={`w-4 h-4 transition-transform duration-200 ${
                            expandedMenus[item.name] ? 'rotate-180' : ''
                          }`} 
                          fill="none" 
                          stroke="currentColor" 
                          viewBox="0 0 24 24"
                        >
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 9l-7 7-7-7" />
                        </svg>
                      </button>
                      
                      {expandedMenus[item.name] && (
                        <ul className="mt-1 ml-8 space-y-1 border-l border-gray-200 dark:border-gray-700">
                          {item.submenu.map((subItem) => (
                            <li key={subItem.name}>
                              <Link
                                to={subItem.href}
                                className={`block px-3 py-2 text-sm rounded-lg transition-colors duration-200 ${
                                  isActive(subItem.href)
                                    ? 'bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-100'
                                    : 'text-gray-600 hover:bg-gray-100 dark:text-gray-400 dark:hover:bg-gray-700'
                                }`}
                                onClick={() => setIsOpen(false)}
                              >
                                {subItem.name}
                              </Link>
                            </li>
                          ))}
                        </ul>
                      )}
                    </>
                  )}
                </li>
              ))}
            </ul>
          </nav>

          {/* Bottom Navigation */}
          <nav className="px-2 py-4 border-t border-gray-200 dark:border-gray-700">
            <ul className="space-y-1">
              {bottomNavItems
                .filter(item => {
                  // If no role restrictions, show to everyone
                  if (!item.allowedRoles || item.allowedRoles.length === 0) {
                    return true;
                  }
                  // Check if user has any of the allowed roles
                  return item.allowedRoles.some(role => {
                    const normalizedRole = role.toUpperCase().replace(/^ROLE_/, '');
                    return normalizedRoles.includes(normalizedRole) || 
                           normalizedRoles.includes(role.toUpperCase()) ||
                           (normalizedRole === 'SALE' && normalizedRoles.includes('SALES')) ||
                           (normalizedRole === 'SALES' && normalizedRoles.includes('SALE'));
                  });
                })
                .map((item) => (
                <li key={item.name}>
                  <Link
                    to={item.href}
                    className={`flex items-center p-3 text-base font-normal rounded-lg transition-colors duration-200 ${
                      isActive(item.href)
                        ? 'bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-100'
                        : 'text-gray-700 hover:bg-gray-100 dark:text-gray-300 dark:hover:bg-gray-700'
                    }`}
                    onClick={() => setIsOpen(false)}
                  >
                    {item.icon}
                    <span className="ml-3">{item.name}</span>
                  </Link>
                </li>
              ))}
            </ul>
          </nav>

          {/* User Profile */}
          <div className="p-4 border-t border-gray-200 dark:border-gray-700">
            <div className="flex items-center justify-between">
              <div className="flex items-center space-x-3">
                <Avatar 
                  name={user?.name || 'User'} 
                  size="sm" 
                />
                  <div className="font-medium dark:text-white">
                    <div>{user?.name || user?.username || 'User'}</div>
                    <div className="text-sm text-gray-500 dark:text-gray-400 capitalize">
                      {primaryRole?.toLowerCase() || normalizedRoles[0]?.toLowerCase() || 'user'}
                    </div>
                  </div>
              </div>
              <button 
                onClick={handleLogout}
                className="p-1 text-gray-500 hover:text-gray-700 dark:text-gray-400 dark:hover:text-gray-300"
              >
                <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" />
                </svg>
              </button>
            </div>
          </div>
        </div>
      </div>
    </>
  );
};

export default Sidebar;