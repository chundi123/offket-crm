# Enterprise Folder Structure Documentation

This document outlines the comprehensive folder structure for our React 18 + Vite + Tailwind + Redux CRM application, following enterprise best practices.

## Overall Structure

```
src/
├── app/                     # Application configuration and providers
├── assets/                  # Static assets (images, fonts, etc.)
├── components/              # Shared UI components
│   ├── common/              # Generic reusable components
│   ├── dashboard/           # Dashboard-specific components
│   ├── forms/               # Form components and utilities
│   ├── layout/              # Layout components (header, sidebar, footer)
│   └── ui/                  # Low-level UI components (buttons, inputs, etc.)
├── features/                # Feature-based modules (Redux slices, components, hooks)
│   ├── auth/                # Authentication feature
│   ├── contacts/            # Contacts management feature
│   ├── deals/               # Deals/pipeline management feature
│   ├── leads/               # Leads management feature
│   ├── notifications/       # Notifications feature
│   ├── tasks/               # Tasks management feature
│   └── tickets/             # Support tickets feature
├── hooks/                   # Custom React hooks
│   ├── auth/                # Authentication-related hooks
│   ├── data/                # Data fetching hooks
│   └── ui/                  # UI interaction hooks
├── lib/                     # External library configurations and utilities
├── pages/                   # Page components (route-level components)
│   ├── auth/                # Authentication pages
│   ├── contacts/            # Contacts pages
│   ├── dashboard/           # Dashboard pages
│   ├── deals/               # Deals pages
│   ├── leads/               # Leads pages
│   ├── settings/            # Settings pages
│   ├── tasks/               # Tasks pages
│   └── tickets/             # Tickets pages
├── routes/                  # Routing configuration
├── store/                   # Redux store configuration
├── styles/                  # Global styles and Tailwind configuration
├── types/                   # TypeScript types and interfaces
├── utils/                   # Utility functions and helpers
└── main.jsx                 # Application entry point
```

## Detailed Breakdown

### `/app/`
Application-wide configurations, providers, and layouts.
- `App.jsx` - Main application component
- `routes.jsx` - Route definitions
- Providers and context wrappers

### `/assets/`
Static assets including images, icons, fonts, and other media files.

### `/components/`
Shared and reusable UI components organized by purpose:
- `common/` - Highly reusable generic components (cards, modals, etc.)
- `dashboard/` - Dashboard-specific components
- `forms/` - Form components and validation utilities
- `layout/` - Structural components (header, sidebar, footer)
- `ui/` - Primitive UI components (buttons, inputs, dropdowns)

### `/features/`
Feature-based modules containing all related code for specific business domains:
- `[feature]/[feature]Slice.js` - Redux slice for state management
- `[feature]/components/` - Components specific to this feature
- `[feature]/hooks/` - Hooks specific to this feature
- `[feature]/utils/` - Utilities specific to this feature

### `/hooks/`
Custom React hooks organized by category:
- `auth/` - Authentication-related hooks
- `data/` - Data fetching and caching hooks
- `ui/` - UI interaction and state management hooks

### `/lib/`
External library configurations and enhanced utilities:
- Library wrappers and extensions
- Third-party service integrations

### `/pages/`
Page-level components that correspond to routes:
- Organized by feature/domain
- Usually connected to Redux store
- May compose multiple components

### `/routes/`
Routing configuration and route protection:
- Route definitions and layouts
- Protected route components
- Route guards and redirects

### `/store/`
Redux store configuration:
- `store.js` - Store creation and middleware configuration
- `rootReducer.js` - Combination of all feature reducers

### `/styles/`
Global styles and Tailwind CSS configuration:
- Global CSS files
- Tailwind plugins and theme extensions

### `/types/`
TypeScript types and interfaces:
- Shared type definitions
- API response types
- Component prop types

### `/utils/`
Utility functions and helpers:
- Date formatting
- String manipulation
- Validation functions
- API helpers

## Benefits of This Structure

1. **Scalability**: Easy to add new features without disrupting existing code
2. **Maintainability**: Clear separation of concerns makes code easier to understand
3. **Collaboration**: Teams can work on different features with minimal conflicts
4. **Reusability**: Well-organized components and utilities can be easily reused
5. **Testing**: Isolated features are easier to test independently
6. **Performance**: Code splitting can be implemented effectively based on features

This structure follows industry best practices and ensures our CRM application can grow and evolve efficiently over time.