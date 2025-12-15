# Offket CRM Frontend

Enterprise-grade CRM frontend built with React 18, Vite, Tailwind CSS, and Redux Toolkit.

## Tech Stack

- **React 18** - UI library
- **Vite** - Build tool and development server
- **Tailwind CSS** - Utility-first CSS framework
- **Redux Toolkit** - State management
- **React Router v6** - Routing
- **React Hook Form** - Form handling
- **Yup** - Form validation
- **Axios** - HTTP client
- **Recharts** - Data visualization

## Folder Structure

```
src/
├── app/                 # App configuration and root component
├── assets/              # Images, icons, and other static assets
├── components/          # Shared UI components
│   ├── common/          # Generic reusable components
│   ├── dashboard/       # Dashboard-specific components
│   ├── forms/           # Form components and utilities
│   ├── layout/          # Layout components (header, sidebar, footer)
│   └── ui/              # Low-level UI components
├── features/            # Feature-based modules
│   ├── auth/            # Authentication feature
│   ├── contacts/        # Contacts management
│   ├── deals/           # Deals/pipeline management
│   ├── leads/           # Leads management
│   ├── notifications/   # Notifications
│   ├── tasks/           # Tasks management
│   └── tickets/         # Support tickets
├── hooks/               # Custom React hooks
├── lib/                 # External library configurations
├── pages/               # Page components
├── routes/              # Routing configuration
├── store/               # Redux store configuration
├── styles/              # Global styles
├── types/               # TypeScript types
├── utils/               # Utility functions
└── main.jsx            # Entry point
```

## Development

1. Install dependencies:
   ```bash
   npm install
   ```

2. Start development server:
   ```bash
   npm run dev
   ```

3. Build for production:
   ```bash
   npm run build
   ```

4. Preview production build:
   ```bash
   npm run preview
   ```

## Enterprise Features

- Role-based access control (RBAC)
- Responsive design for all device sizes
- Dark mode support
- Comprehensive form validation
- Real-time notifications
- Data visualization dashboards
- Advanced filtering and sorting
- Internationalization-ready
- Accessibility-compliant components
- Performance-optimized with code splitting
- Comprehensive error handling
- Type-safe with TypeScript
- Testable architecture

## Code Quality

- ESLint and Prettier for code formatting
- Husky and lint-staged for pre-commit hooks
- Jest and React Testing Library for unit tests
- Storybook for component development
- SonarQube for code quality analysis

## Deployment

The application is configured for deployment on:
- AWS S3 + CloudFront
- Azure Static Web Apps
- Netlify
- Vercel
- Traditional web servers

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Write tests if applicable
5. Commit your changes
6. Push to the branch
7. Create a pull request

## License

MIT License