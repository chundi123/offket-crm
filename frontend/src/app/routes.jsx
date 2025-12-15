import React from 'react'
import HomePage from '../pages/HomePage'
import LoginPage from '../pages/Auth/LoginPage'
import RegisterPage from '../pages/Auth/RegisterPage'
import AdminDashboard from '../pages/Admin/AdminDashboard'
import SalesDashboard from '../pages/Sales/SalesDashboard'
import SupportDashboard from '../pages/Support/SupportDashboard'
import SuperAdminDashboard from '../pages/Admin/SuperAdminDashboard'
import ManagerDashboard from '../pages/Admin/ManagerDashboard'
import PersonalDashboard from '../pages/Common/PersonalDashboard'
import LeadsPage from '../pages/Sales/LeadsPage'
import LeadDetails from '../pages/Sales/LeadDetails'
import DealsPage from '../pages/Sales/DealsPage'
import DealPipeline from '../pages/Sales/DealPipeline'
import TicketsPage from '../pages/Support/TicketsPage'
import ContactsPage from '../pages/Common/ContactsPage'
import TasksPage from '../pages/Common/TasksPage'
import NotificationsPage from '../pages/Common/NotificationsPage'
import SettingsPage from '../pages/Common/SettingsPage'
import UsersPage from '../pages/Admin/UsersPage'
import RolesPage from '../pages/Admin/RolesPage'
import AuditLogsPage from '../pages/Admin/AuditLogsPage'
import ProfilePage from '../pages/Common/ProfilePage'
import EmailSettings from '../pages/Common/EmailSettings'
import ReportsPage from '../pages/Common/ReportsPage'
import NotificationSettings from '../pages/Common/NotificationSettings'
import UnauthorizedPage from '../pages/Common/UnauthorizedPage'
import ProtectedRoute from '../components/layout/ProtectedRoute'
import ComponentDemo from '../components/ui/ComponentDemo'
import ComponentStories from '../components/ui/ComponentStories'
import ForgotPasswordPage from '../pages/Auth/ForgotPasswordPage'
import AIAssistantPage from '../pages/Common/AIAssistantPage'

const routes = [
  {
    path: '/',
    component: HomePage
  },
  {
    path: '/login',
    component: LoginPage
  },
  {
    path: '/register',
    component: RegisterPage
  },
  {
    path: '/forgot-password',
    component: ForgotPasswordPage
  },
  {
    path: '/unauthorized',
    component: UnauthorizedPage
  },
  {
    path: '/app/admin',
    component: () => (
      <ProtectedRoute allowedRoles={['ADMIN']}>
        <AdminDashboard />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/admin/super',
    component: () => (
      <ProtectedRoute allowedRoles={['ADMIN']}>
        <SuperAdminDashboard />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/manager',
    component: () => (
      <ProtectedRoute allowedRoles={['ADMIN']}>
        <ManagerDashboard />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/admin/users',
    component: () => (
      <ProtectedRoute allowedRoles={['ADMIN']}>
        <UsersPage />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/sales',
    component: () => (
      <ProtectedRoute allowedRoles={['SALE']}>
        <SalesDashboard />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/sales/leads',
    component: () => (
      <ProtectedRoute allowedRoles={['SALE']}>
        <LeadsPage />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/sales/leads/:id',
    component: () => (
      <ProtectedRoute allowedRoles={['SALE']}>
        <LeadDetails />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/sales/deals',
    component: () => (
      <ProtectedRoute allowedRoles={['SALE']}>
        <DealsPage />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/support',
    component: () => (
      <ProtectedRoute allowedRoles={['SUPPORT']}>
        <SupportDashboard />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/support/tickets',
    component: () => (
      <ProtectedRoute allowedRoles={['SUPPORT']}>
        <TicketsPage />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/contacts',
    component: () => (
      <ProtectedRoute allowedRoles={['SALE', 'SUPPORT']}>
        <ContactsPage />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/tasks',
    component: () => (
      <ProtectedRoute allowedRoles={['SALE', 'SUPPORT']}>
        <TasksPage />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/personal-dashboard',
    component: () => (
      <ProtectedRoute allowedRoles={['SALE', 'SUPPORT', 'ADMIN']}>
        <PersonalDashboard />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/notifications',
    component: () => (
      <ProtectedRoute allowedRoles={['SALE', 'SUPPORT', 'ADMIN']}>
        <NotificationsPage />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/notification-settings',
    component: () => (
      <ProtectedRoute allowedRoles={['SALE', 'SUPPORT', 'ADMIN']}>
        <NotificationSettings />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/reports',
    component: () => (
      <ProtectedRoute allowedRoles={['SALE', 'SUPPORT', 'ADMIN']}>
        <ReportsPage />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/settings',
    component: () => (
      <ProtectedRoute allowedRoles={['SALE', 'SUPPORT', 'ADMIN']}>
        <SettingsPage />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/email-settings',
    component: () => (
      <ProtectedRoute allowedRoles={['SALE', 'SUPPORT', 'ADMIN']}>
        <EmailSettings />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/components-demo',
    component: () => (
      <ProtectedRoute allowedRoles={['SALE', 'SUPPORT', 'ADMIN']}>
        <ComponentDemo />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/sales/deal-pipeline',
    component: () => (
      <ProtectedRoute allowedRoles={['SALE', 'ADMIN']}>
        <DealPipeline />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/admin/roles',
    component: () => (
      <ProtectedRoute allowedRoles={['ADMIN']}>
        <RolesPage />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/admin/audit-logs',
    component: () => (
      <ProtectedRoute allowedRoles={['ADMIN']}>
        <AuditLogsPage />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/profile',
    component: () => (
      <ProtectedRoute allowedRoles={['SALE', 'SUPPORT', 'ADMIN']}>
        <ProfilePage />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/ai-assistant',
    component: () => (
      <ProtectedRoute allowedRoles={['SALE', 'SUPPORT', 'ADMIN']}>
        <AIAssistantPage />
      </ProtectedRoute>
    )
  },
  {
    path: '/app/components-stories',
    component: () => (
      <ProtectedRoute allowedRoles={['SALE', 'SUPPORT', 'ADMIN']}>
        <ComponentStories />
      </ProtectedRoute>
    )
  }
]

export default routes