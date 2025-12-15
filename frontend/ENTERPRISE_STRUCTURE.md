# Enterprise React 18 + Vite + Tailwind + Redux Folder Structure

## 📁 Complete Folder Structure

```
frontend/
├── public/                          # Static assets
│   ├── favicon.ico
│   ├── logo.svg
│   └── images/
│       ├── icons/
│       └── illustrations/
│
├── src/
│   ├── app/                         # App-level configuration
│   │   ├── App.jsx                  # Root component
│   │   ├── App.css                  # Global styles
│   │   ├── routes.jsx               # Route configuration
│   │   └── providers/               # Context providers
│   │       ├── ReduxProvider.jsx
│   │       ├── ThemeProvider.jsx
│   │       └── AuthProvider.jsx
│   │
│   ├── assets/                      # Static assets (images, fonts, etc.)
│   │   ├── images/
│   │   ├── icons/
│   │   ├── fonts/
│   │   └── styles/
│   │
│   ├── components/                  # Shared/reusable components
│   │   ├── layout/                  # Layout components
│   │   │   ├── Layout.jsx
│   │   │   ├── Header.jsx
│   │   │   ├── Sidebar.jsx
│   │   │   ├── Footer.jsx
│   │   │   └── Navigation.jsx
│   │   │
│   │   ├── ui/                      # UI primitives (Button, Input, etc.)
│   │   │   ├── Button/
│   │   │   │   ├── Button.jsx
│   │   │   │   ├── Button.test.jsx
│   │   │   │   └── index.js
│   │   │   ├── Input/
│   │   │   ├── Card/
│   │   │   ├── Modal/
│   │   │   ├── Dialog/
│   │   │   ├── Table/
│   │   │   ├── Form/
│   │   │   └── index.js            # Barrel export
│   │   │
│   │   ├── forms/                   # Form components
│   │   │   ├── FormField/
│   │   │   ├── FormSelect/
│   │   │   ├── FormDatePicker/
│   │   │   └── FormTextarea/
│   │   │
│   │   ├── feedback/                # Feedback components (Loaders, Toasts, etc.)
│   │   │   ├── Loader/
│   │   │   ├── Toast/
│   │   │   ├── Alert/
│   │   │   └── Skeleton/
│   │   │
│   │   ├── data-display/            # Data display components
│   │   │   ├── Table/
│   │   │   ├── Card/
│   │   │   ├── List/
│   │   │   └── Grid/
│   │   │
│   │   └── common/                  # Common shared components
│   │       ├── ErrorBoundary/
│   │       ├── PageHeader/
│   │       └── EmptyState/
│   │
│   ├── features/                     # Feature-based modules (Redux slices + components)
│   │   ├── auth/
│   │   │   ├── components/          # Feature-specific components
│   │   │   │   ├── LoginForm/
│   │   │   │   ├── RegisterForm/
│   │   │   │   └── ForgotPasswordForm/
│   │   │   ├── hooks/               # Feature-specific hooks
│   │   │   │   └── useAuth.js
│   │   │   ├── services/            # Feature-specific API services
│   │   │   │   └── authService.js
│   │   │   ├── store/              # Redux slice
│   │   │   │   ├── authSlice.js
│   │   │   │   └── authThunks.js
│   │   │   ├── types/              # TypeScript types (if using TS)
│   │   │   │   └── auth.types.ts
│   │   │   └── utils/             # Feature-specific utilities
│   │   │       └── authUtils.js
│   │   │
│   │   ├── leads/
│   │   │   ├── components/
│   │   │   │   ├── LeadList/
│   │   │   │   ├── LeadForm/
│   │   │   │   ├── LeadCard/
│   │   │   │   └── LeadFilters/
│   │   │   ├── hooks/
│   │   │   │   └── useLeads.js
│   │   │   ├── services/
│   │   │   │   └── leadService.js
│   │   │   ├── store/
│   │   │   │   ├── leadSlice.js
│   │   │   │   └── leadThunks.js
│   │   │   └── types/
│   │   │
│   │   ├── deals/
│   │   ├── contacts/
│   │   ├── tickets/
│   │   ├── tasks/
│   │   ├── notifications/
│   │   ├── reports/
│   │   ├── users/
│   │   ├── dashboard/
│   │   └── settings/
│   │
│   ├── pages/                       # Page components (route-level)
│   │   ├── auth/
│   │   │   ├── LoginPage.jsx
│   │   │   ├── RegisterPage.jsx
│   │   │   └── ForgotPasswordPage.jsx
│   │   ├── dashboard/
│   │   │   ├── DashboardPage.jsx
│   │   │   └── components/         # Page-specific components
│   │   ├── leads/
│   │   │   ├── LeadsPage.jsx
│   │   │   └── LeadDetailPage.jsx
│   │   ├── deals/
│   │   ├── contacts/
│   │   ├── tickets/
│   │   ├── tasks/
│   │   └── admin/
│   │
│   ├── store/                       # Redux store configuration
│   │   ├── index.js                 # Store setup
│   │   ├── rootReducer.js          # Root reducer
│   │   ├── middleware/              # Custom middleware
│   │   │   ├── logger.js
│   │   │   └── errorHandler.js
│   │   └── selectors/               # Reusable selectors
│   │       └── commonSelectors.js
│   │
│   ├── services/                     # API services layer
│   │   ├── api/
│   │   │   ├── client.js           # Axios instance
│   │   │   ├── interceptors.js     # Request/Response interceptors
│   │   │   └── endpoints.js        # API endpoints config
│   │   ├── auth/
│   │   │   └── authApi.js
│   │   ├── leads/
│   │   │   └── leadApi.js
│   │   ├── deals/
│   │   ├── contacts/
│   │   └── ... (other services)
│   │
│   ├── hooks/                       # Custom React hooks
│   │   ├── useAuth.js
│   │   ├── useDebounce.js
│   │   ├── useLocalStorage.js
│   │   ├── useMediaQuery.js
│   │   └── useApi.js               # Generic API hook
│   │
│   ├── utils/                       # Utility functions
│   │   ├── formatters.js           # Date, currency, etc.
│   │   ├── validators.js           # Validation functions
│   │   ├── helpers.js              # Helper functions
│   │   ├── constants.js            # App constants
│   │   └── errors.js               # Error handling
│   │
│   ├── types/                       # TypeScript types (if using TS)
│   │   ├── index.ts
│   │   ├── api.types.ts
│   │   ├── auth.types.ts
│   │   └── common.types.ts
│   │
│   ├── constants/                   # Application constants
│   │   ├── routes.js
│   │   ├── api.js
│   │   ├── roles.js
│   │   └── permissions.js
│   │
│   ├── config/                      # Configuration files
│   │   ├── env.js                  # Environment config
│   │   ├── theme.js                # Theme configuration
│   │   └── routes.js               # Route configuration
│   │
│   ├── styles/                      # Global styles
│   │   ├── index.css               # Main CSS file
│   │   ├── tailwind.css            # Tailwind imports
│   │   ├── variables.css           # CSS variables
│   │   └── utilities.css           # Utility classes
│   │
│   ├── __tests__/                   # Global tests
│   │   ├── setup.js
│   │   └── mocks/
│   │
│   ├── __mocks__/                   # Mock data
│   │   └── data/
│   │
│   └── main.jsx                     # Entry point
│
├── .env                             # Environment variables
├── .env.local
├── .env.development
├── .env.production
│
├── vite.config.js                  # Vite configuration
├── tailwind.config.js               # Tailwind configuration
├── postcss.config.js                # PostCSS configuration
├── package.json
├── tsconfig.json                    # TypeScript config (if using TS)
└── README.md
```

## 🏗️ Architecture Principles

### 1. Feature-Based Structure
- Each feature is self-contained with its own components, hooks, services, and Redux slice
- Promotes code organization and maintainability
- Easy to locate and modify feature-specific code

### 2. Separation of Concerns
- **Components**: UI components only
- **Services**: API calls and data fetching
- **Store**: State management (Redux)
- **Utils**: Pure utility functions
- **Hooks**: Reusable logic

### 3. Scalability
- Easy to add new features
- Clear boundaries between modules
- Reusable components and utilities

## 📦 Key Directories Explained

### `/src/app`
Application-level configuration and providers

### `/src/components`
Shared, reusable components used across multiple features

### `/src/features`
Feature modules containing everything related to a specific feature

### `/src/pages`
Page-level components that represent routes

### `/src/services`
API service layer for backend communication

### `/src/store`
Redux store configuration and root reducer

### `/src/hooks`
Custom React hooks for reusable logic

### `/src/utils`
Pure utility functions

### `/src/constants`
Application-wide constants

### `/src/config`
Configuration files for environment, theme, routes

## 🎯 Best Practices

1. **Component Organization**: Group by feature, not by type
2. **Naming Conventions**: Use PascalCase for components, camelCase for utilities
3. **File Structure**: One component per file, co-locate related files
4. **Barrel Exports**: Use `index.js` for clean imports
5. **Type Safety**: Use TypeScript or PropTypes for type checking
6. **Testing**: Co-locate tests with components

