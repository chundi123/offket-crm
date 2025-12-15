/**
 * API Endpoints Constants
 * Centralized API endpoint definitions
 */

const API_BASE = '/api';

export const API_ENDPOINTS = {
  // Auth Endpoints
  AUTH: {
    LOGIN: `${API_BASE}/auth/login`,
    REGISTER: `${API_BASE}/auth/register`,
    LOGOUT: `${API_BASE}/auth/logout`,
    REFRESH: `${API_BASE}/auth/refresh`,
    FORGOT_PASSWORD: `${API_BASE}/auth/forgot-password`,
    RESET_PASSWORD: `${API_BASE}/auth/reset-password`,
    ME: `${API_BASE}/auth/me`,
  },

  // Lead Endpoints
  LEADS: {
    BASE: `${API_BASE}/leads`,
    LIST: `${API_BASE}/leads`,
    DETAIL: (id) => `${API_BASE}/leads/${id}`,
    CREATE: `${API_BASE}/leads`,
    UPDATE: (id) => `${API_BASE}/leads/${id}`,
    DELETE: (id) => `${API_BASE}/leads/${id}`,
    CONVERT: (id) => `${API_BASE}/leads/${id}/convert`,
    ASSIGN: (id) => `${API_BASE}/leads/${id}/assign`,
    SCORE: (id) => `${API_BASE}/leads/${id}/score`,
  },

  // Deal Endpoints
  DEALS: {
    BASE: `${API_BASE}/deals`,
    LIST: `${API_BASE}/deals`,
    DETAIL: (id) => `${API_BASE}/deals/${id}`,
    CREATE: `${API_BASE}/deals`,
    UPDATE: (id) => `${API_BASE}/deals/${id}`,
    DELETE: (id) => `${API_BASE}/deals/${id}`,
    PIPELINE: `${API_BASE}/deals/pipeline`,
    REVENUE: `${API_BASE}/deals/revenue`,
  },

  // Contact Endpoints
  CONTACTS: {
    BASE: `${API_BASE}/contacts`,
    LIST: `${API_BASE}/contacts`,
    DETAIL: (id) => `${API_BASE}/contacts/${id}`,
    CREATE: `${API_BASE}/contacts`,
    UPDATE: (id) => `${API_BASE}/contacts/${id}`,
    DELETE: (id) => `${API_BASE}/contacts/${id}`,
  },

  // Ticket Endpoints
  TICKETS: {
    BASE: `${API_BASE}/tickets`,
    LIST: `${API_BASE}/tickets`,
    DETAIL: (id) => `${API_BASE}/tickets/${id}`,
    CREATE: `${API_BASE}/tickets`,
    UPDATE: (id) => `${API_BASE}/tickets/${id}`,
    CLOSE: (id) => `${API_BASE}/tickets/${id}/close`,
    ESCALATE: (id) => `${API_BASE}/tickets/${id}/escalate`,
  },

  // Task Endpoints
  TASKS: {
    BASE: `${API_BASE}/tasks`,
    LIST: `${API_BASE}/tasks`,
    DETAIL: (id) => `${API_BASE}/tasks/${id}`,
    CREATE: `${API_BASE}/tasks`,
    UPDATE: (id) => `${API_BASE}/tasks/${id}`,
    DELETE: (id) => `${API_BASE}/tasks/${id}`,
    COMPLETE: (id) => `${API_BASE}/tasks/${id}/complete`,
  },

  // User Endpoints
  USERS: {
    BASE: `${API_BASE}/users`,
    LIST: `${API_BASE}/users`,
    DETAIL: (id) => `${API_BASE}/users/${id}`,
    CREATE: `${API_BASE}/users`,
    UPDATE: (id) => `${API_BASE}/users/${id}`,
    DELETE: (id) => `${API_BASE}/users/${id}`,
    PROFILE: `${API_BASE}/users/profile`,
  },

  // Notification Endpoints
  NOTIFICATIONS: {
    BASE: `${API_BASE}/notifications`,
    LIST: `${API_BASE}/notifications`,
    UNREAD: `${API_BASE}/notifications/unread`,
    MARK_READ: (id) => `${API_BASE}/notifications/${id}/read`,
    MARK_ALL_READ: `${API_BASE}/notifications/read-all`,
  },

  // Dashboard Endpoints
  DASHBOARD: {
    SALES: `${API_BASE}/dashboard/sales`,
    SUPPORT: `${API_BASE}/dashboard/support`,
    ADMIN: `${API_BASE}/dashboard/admin`,
  },

  // Report Endpoints
  REPORTS: {
    BASE: `${API_BASE}/reports`,
    SALES: `${API_BASE}/reports/sales`,
    SUPPORT: `${API_BASE}/reports/support`,
    EXPORT: (type) => `${API_BASE}/reports/export/${type}`,
  },

  // WhatsApp Endpoints
  WHATSAPP: {
    BASE: `${API_BASE}/whatsapp`,
    MESSAGES: `${API_BASE}/whatsapp/messages`,
    SEND: `${API_BASE}/whatsapp/send`,
    TEMPLATES: `${API_BASE}/whatsapp/templates`,
  },

  // AI Endpoints
  AI: {
    BASE: `${API_BASE}/ai`,
    LEAD_SCORE: `${API_BASE}/ai/lead-score`,
    DEAL_PREDICTION: `${API_BASE}/ai/deal-prediction`,
    SENTIMENT: `${API_BASE}/ai/sentiment`,
  },
};

export default API_ENDPOINTS;

