# Admin Dashboard Pages

This directory contains dashboard pages specifically for administrative users in the CRM application.

## Dashboards

### Admin Dashboard (`AdminDashboard.jsx`)

The default dashboard for standard administrators.

**Features:**
- User count and activity metrics
- Lead and deal tracking
- Ticket management overview
- Recent system activity feed
- Basic performance charts

### Super Admin Dashboard (`SuperAdminDashboard.jsx`)

For system administrators who oversee the entire platform.

**Features:**
- Organization metrics and growth charts
- User distribution analytics
- License usage tracking
- System health monitoring
- Revenue tracking and forecasting
- Recent organization activity feed

### Manager Dashboard (`ManagerDashboard.jsx`)

For team managers who oversee projects and personnel.

**Features:**
- Team performance metrics
- Project progress tracking
- Resource allocation visualization
- Budget utilization charts
- Individual team member performance
- Project status overview

## Data Structure

Each dashboard uses mock data structures that would typically be populated from API endpoints:

- **Admin**: Basic system metrics and user data
- **Super Admin**: System-wide metrics and organization data
- **Manager**: Team and project performance data

## Components Used

- `StatCard`: Displays KPI metrics with trend indicators
- `DashboardCharts`: Collection of Recharts visualizations
- `Layout`: Main application layout wrapper
- Various Heroicons for visual elements

## Responsive Design

All dashboards are fully responsive and will adapt to different screen sizes:
- Grid layouts adjust based on screen width
- Charts resize dynamically
- Tables convert to card layouts on mobile
- Font sizes adjust for readability

## Dark Mode Support

All dashboards support dark mode with seamless transitions:
- Automatic detection of system preference
- Consistent color scheme across components
- Proper contrast ratios for accessibility