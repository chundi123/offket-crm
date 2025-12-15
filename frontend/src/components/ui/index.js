/**
 * UI Components Barrel Export
 * Centralized export for all UI components
 */

// Layout Components
export { default as Sidebar } from './Sidebar/Sidebar';
export { default as Topbar } from './Topbar/Topbar';

// UI Primitives
export { default as Avatar } from './Avatar/Avatar';
export { default as Modal, ConfirmModal } from './Modal/Modal';
export { default as Loader, Spinner, DotsLoader, PulseLoader, Skeleton, PageLoader, ButtonLoader, TableLoader, CardLoader } from './Loader/Loader';
export { default as ThemeSwitcher } from './ThemeSwitcher/ThemeSwitcher';
export { default as ActivityTimeline } from './ActivityTimeline/ActivityTimeline';

// Charts
export {
  default as Chart,
  LineChartComponent,
  BarChartComponent,
  PieChartComponent,
  AreaChartComponent,
  MultiLineChart,
  StackedBarChart,
} from './Chart/Chart';

// Notifications
export { default as NotificationBell } from './Notification/NotificationBell';
export { default as NotificationList } from './Notification/NotificationList';
