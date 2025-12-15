/**
 * Application Routes Constants
 * Centralized route definitions
 */

export const ROUTES = {
  // Auth Routes
  AUTH: {
    LOGIN: '/login',
    REGISTER: '/register',
    FORGOT_PASSWORD: '/forgot-password',
    RESET_PASSWORD: '/reset-password',
  },

  // Dashboard Routes
  DASHBOARD: {
    ROOT: '/dashboard',
    PERSONAL: '/dashboard/personal',
    SALES: '/dashboard/sales',
    SUPPORT: '/dashboard/support',
    ADMIN: '/dashboard/admin',
    MANAGER: '/dashboard/manager',
    SUPER_ADMIN: '/dashboard/super-admin',
  },

  // Feature Routes
  LEADS: {
    LIST: '/leads',
    DETAIL: '/leads/:id',
    CREATE: '/leads/new',
    EDIT: '/leads/:id/edit',
  },

  DEALS: {
    LIST: '/deals',
    DETAIL: '/deals/:id',
    CREATE: '/deals/new',
    EDIT: '/deals/:id/edit',
    PIPELINE: '/deals/pipeline',
  },

  CONTACTS: {
    LIST: '/contacts',
    DETAIL: '/contacts/:id',
    CREATE: '/contacts/new',
    EDIT: '/contacts/:id/edit',
  },

  TICKETS: {
    LIST: '/tickets',
    DETAIL: '/tickets/:id',
    CREATE: '/tickets/new',
    EDIT: '/tickets/:id/edit',
  },

  TASKS: {
    LIST: '/tasks',
    DETAIL: '/tasks/:id',
    CREATE: '/tasks/new',
    EDIT: '/tasks/:id/edit',
  },

  // Admin Routes
  ADMIN: {
    USERS: '/admin/users',
    ROLES: '/admin/roles',
    SETTINGS: '/admin/settings',
    AUDIT_LOGS: '/admin/audit-logs',
  },

  // Common Routes
  COMMON: {
    PROFILE: '/profile',
    SETTINGS: '/settings',
    NOTIFICATIONS: '/notifications',
    REPORTS: '/reports',
    AI_ASSISTANT: '/ai-assistant',
    EMAIL_SETTINGS: '/email-settings',
    WHATSAPP: '/whatsapp',
  },

  // Error Routes
  ERROR: {
    NOT_FOUND: '/404',
    UNAUTHORIZED: '/401',
    FORBIDDEN: '/403',
    SERVER_ERROR: '/500',
  },
};

// Helper function to generate route with params
export const generateRoute = (route, params = {}) => {
  let generatedRoute = route;
  Object.keys(params).forEach((key) => {
    generatedRoute = generatedRoute.replace(`:${key}`, params[key]);
  });
  return generatedRoute;
};

export default ROUTES;

