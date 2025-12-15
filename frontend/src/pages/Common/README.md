# Dashboard Pages

This directory contains dashboard pages for various user roles in the CRM application.

## Dashboards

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

### Sales Dashboard (`../../sales/SalesDashboard.jsx`)

For sales representatives tracking their performance.

**Features:**
- Lead and deal conversion metrics
- Revenue tracking
- Pipeline analysis
- Performance trends
- Top deals tracking
- Pipeline summary with progress indicators

### Support Dashboard (`../../support/SupportDashboard.jsx`)

For support agents managing customer tickets.

**Features:**
- Ticket volume metrics
- SLA compliance tracking
- Priority ticket distribution
- Resolution rate analytics
- Recent ticket activity feed

### Personal Dashboard (`PersonalDashboard.jsx`)

For all users to track their individual performance.

**Features:**
- Personal task completion metrics
- Time tracking and productivity scores
- Upcoming task calendar
- Achievement recognition
- Weekly activity trends
- Task distribution analytics

## Data Structure

Each dashboard uses mock data structures that would typically be populated from API endpoints:

- **Super Admin**: System-wide metrics and organization data
- **Manager**: Team and project performance data
- **Sales**: Lead, deal, and revenue metrics
- **Support**: Ticket volume and resolution data
- **Personal**: Individual user performance and task data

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