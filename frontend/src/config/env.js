/**
 * Environment Configuration
 * Centralized environment variable management
 */

const env = import.meta.env;

export const config = {
  // API Configuration
  api: {
    baseURL: env.VITE_API_BASE_URL || 'http://localhost:8080',
    timeout: parseInt(env.VITE_API_TIMEOUT || '30000'),
    retryAttempts: parseInt(env.VITE_API_RETRY_ATTEMPTS || '3'),
  },

  // Application Configuration
  app: {
    name: env.VITE_APP_NAME || 'Offket CRM',
    version: env.VITE_APP_VERSION || '1.0.0',
    environment: env.MODE || 'development',
    isDevelopment: env.MODE === 'development',
    isProduction: env.MODE === 'production',
  },

  // Feature Flags
  features: {
    enableAnalytics: env.VITE_ENABLE_ANALYTICS === 'true',
    enableErrorTracking: env.VITE_ENABLE_ERROR_TRACKING === 'true',
    enableMockData: env.VITE_ENABLE_MOCK_DATA === 'false',
  },

  // External Services
  services: {
    whatsapp: {
      enabled: env.VITE_WHATSAPP_ENABLED === 'true',
      apiUrl: env.VITE_WHATSAPP_API_URL || '',
    },
    email: {
      enabled: env.VITE_EMAIL_ENABLED === 'true',
    },
  },
};

export default config;

