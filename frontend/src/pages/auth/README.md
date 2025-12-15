# Authentication Pages

This directory contains all authentication-related UI pages for the CRM application.

## Pages

### LoginPage (`LoginPage.jsx`)

The login page allows users to authenticate with their email and password.

**Features:**
- Form validation with Yup schema
- Error handling for failed login attempts
- Loading states during authentication
- Link to Register and Forgot Password pages
- Responsive design with dark mode support
- Smooth animations and transitions

### RegisterPage (`RegisterPage.jsx`)

The registration page allows new users to create an account.

**Features:**
- Form validation with Yup schema
- Password confirmation validation
- Role selection dropdown
- Error handling for registration failures
- Loading states during registration
- Link to Login page
- Responsive design with dark mode support
- Smooth animations and transitions

### ForgotPasswordPage (`ForgotPasswordPage.jsx`)

The forgot password page allows users to reset their password via email.

**Features:**
- Form validation with Yup schema
- Error handling for failed reset requests
- Success messaging with automatic redirect
- Resend functionality with countdown timer
- Loading states during request
- Link back to Login page
- Responsive design with dark mode support
- Smooth animations and transitions

## Validation

All forms use [React Hook Form](https://react-hook-form.com/) with [Yup](https://github.com/jquense/yup) for validation:

- Email validation (valid email format)
- Password validation (minimum 6 characters)
- Password confirmation matching
- Required field validation

## Animations

Auth pages include subtle animations for enhanced UX:

- Fade-in on page load
- Shake animation for validation errors
- Hover effects on interactive elements
- Smooth transitions between states
- Dark mode transition animations

## Error Handling

Each page includes comprehensive error handling:

- Network error detection
- Server-side error messaging
- User-friendly error display
- Automatic error clearing on form interactions

## Responsive Design

All auth pages are fully responsive and will adapt to different screen sizes:

- Mobile-first approach
- Flexible layouts
- Appropriate spacing and sizing
- Touch-friendly elements

## Dark Mode Support

All auth pages support dark mode with seamless transitions:

- Automatic detection of system preference
- Manual toggle support
- Consistent color scheme
- Proper contrast ratios