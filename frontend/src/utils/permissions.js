/**
 * Permission utility functions for role-based access control
 */

/**
 * Check if user has a specific role
 * @param {Array|string} userRoles - User's roles
 * @param {string|Array} requiredRoles - Required role(s)
 * @returns {boolean}
 */
export const hasRole = (userRoles, requiredRoles) => {
  if (!userRoles || !requiredRoles) return false;
  
  const normalizedUserRoles = Array.isArray(userRoles) 
    ? userRoles.map(r => normalizeRole(r))
    : [normalizeRole(userRoles)];
  
  const normalizedRequiredRoles = Array.isArray(requiredRoles)
    ? requiredRoles.map(r => normalizeRole(r))
    : [normalizeRole(requiredRoles)];
  
  return normalizedRequiredRoles.some(role => normalizedUserRoles.includes(role));
};

/**
 * Normalize role name (remove ROLE_ prefix, uppercase)
 */
export const normalizeRole = (role) => {
  if (!role) return null;
  const roleStr = typeof role === 'string' ? role.toUpperCase() : String(role).toUpperCase();
  return roleStr.replace(/^ROLE_/, '');
};

/**
 * Check if user can perform CRUD operations on a module
 * @param {Array|string} userRoles - User's roles
 * @param {string} module - Module name (leads, deals, contacts, tasks, tickets)
 * @param {string} operation - Operation (create, read, update, delete)
 * @returns {boolean}
 */
export const canPerformOperation = (userRoles, module, operation) => {
  const normalizedRoles = Array.isArray(userRoles) 
    ? userRoles.map(normalizeRole)
    : [normalizeRole(userRoles)];
  
  const isAdmin = normalizedRoles.includes('ADMIN') || normalizedRoles.includes('SUPER_ADMIN');
  
  // Admin can do everything
  if (isAdmin) return true;
  
  // Define permissions by role and module
  const permissions = {
    ADMIN: {
      leads: ['create', 'read', 'update', 'delete'],
      deals: ['create', 'read', 'update', 'delete'],
      contacts: ['create', 'read', 'update', 'delete'],
      tasks: ['create', 'read', 'update', 'delete'],
      tickets: ['create', 'read', 'update', 'delete'],
    },
    SALES: {
      leads: ['create', 'read', 'update'], // Sales can't delete leads
      deals: ['create', 'read', 'update'], // Sales can't delete deals
      contacts: ['create', 'read', 'update'], // Sales can't delete contacts
      tasks: ['create', 'read', 'update', 'delete'],
      tickets: [], // Sales can't access tickets
    },
    SUPPORT: {
      leads: [], // Support can't access leads
      deals: [], // Support can't access deals
      contacts: ['read'], // Support can only read contacts
      tasks: ['create', 'read', 'update', 'delete'],
      tickets: ['create', 'read', 'update'], // Support can't delete tickets
    },
  };
  
  // Check each role the user has
  for (const role of normalizedRoles) {
    const rolePermissions = permissions[role];
    if (rolePermissions && rolePermissions[module]) {
      if (rolePermissions[module].includes(operation)) {
        return true;
      }
    }
  }
  
  return false;
};

/**
 * Check if user can convert leads to deals
 */
export const canConvertLead = (userRoles) => {
  return hasRole(userRoles, ['ADMIN', 'SALES', 'SALE']);
};

/**
 * Check if user can assign items
 */
export const canAssign = (userRoles) => {
  return hasRole(userRoles, ['ADMIN', 'SALES', 'SALE', 'SUPPORT']);
};

/**
 * Get user's primary role
 */
export const getPrimaryRole = (userRoles) => {
  if (!userRoles || (Array.isArray(userRoles) && userRoles.length === 0)) {
    return null;
  }
  
  const roles = Array.isArray(userRoles) ? userRoles : [userRoles];
  const normalizedRoles = roles.map(normalizeRole);
  
  // Priority: ADMIN > SALES > SUPPORT
  if (normalizedRoles.includes('ADMIN') || normalizedRoles.includes('SUPER_ADMIN')) {
    return 'ADMIN';
  }
  if (normalizedRoles.includes('SALES') || normalizedRoles.includes('SALE')) {
    return 'SALES';
  }
  if (normalizedRoles.includes('SUPPORT')) {
    return 'SUPPORT';
  }
  
  return normalizedRoles[0] || null;
};

