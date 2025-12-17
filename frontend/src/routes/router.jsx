import { createBrowserRouter, createRoutesFromElements, Route } from 'react-router-dom';
import App from '../app/App';
import ProtectedRoute from '../components/layout/ProtectedRoute';
import ErrorBoundary from '../components/ErrorBoundary';
import ErrorBoundaryRoute from '../components/ErrorBoundaryRoute';
import HomePage from '../pages/HomePage';
import LoginPage from '../pages/auth/LoginPage';
import RegisterPage from '../pages/auth/RegisterPage';
import ForgotPasswordPage from '../pages/auth/ForgotPasswordPage';
import OAuth2CallbackPage from '../pages/auth/OAuth2CallbackPage';
import OAuth2CompleteRegistrationPage from '../pages/auth/OAuth2CompleteRegistrationPage';
import DashboardPage from '../pages/dashboard/DashboardPage';
import SalesDashboard from '../pages/sales/SalesDashboard';
import SupportDashboard from '../pages/support/SupportDashboard';
import LeadsPage from '../pages/sales/LeadsPage';
import LeadsDetailPage from '../pages/sales/LeadDetails';
import DealsPage from '../pages/sales/DealsPage';
import DealsDetailPage from '../pages/sales/DealsDetailPage';
import DealPipeline from '../pages/sales/DealPipeline';
import ContactsPage from '../pages/Common/ContactsPage';
import ContactsDetailPage from '../pages/Common/ContactsDetailPage';
import TasksPage from '../pages/Common/TasksPage';
import TicketsPage from '../pages/support/TicketsPage';
import SettingsPage from '../pages/Common/SettingsPage';
import ProfilePage from '../pages/Common/ProfilePage';
import UnauthorizedPage from '../pages/Common/UnauthorizedPage';
import AdminPage, { 
  AdminDashboard, 
  UsersPage, 
  RolesPage, 
  AuditLogsPage,
  SuperAdminDashboard,
  ManagerDashboard
} from '../pages/admin/AdminPage';
import NotificationCenter from '../pages/notifications/NotificationCenter';
import WhatsAppInbox from '../pages/whatsapp/WhatsAppInbox';
import TemplateManager from '../pages/whatsapp/TemplateManager';
import BroadcastPage from '../pages/whatsapp/BroadcastPage';
import AIAssistantPage from '../pages/Common/AIAssistantPage';
import EmailSettings from '../pages/Common/EmailSettings';
import ReportsPage from '../pages/Common/ReportsPage';

const router = createBrowserRouter(
  createRoutesFromElements(
    <>
      <Route path="/" element={<App />}>
        {/* Public routes */}
        <Route index element={<HomePage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/forgot-password" element={<ForgotPasswordPage />} />
        <Route path="/reset-password" element={<ForgotPasswordPage />} />
        <Route path="/auth/oauth2/callback" element={<OAuth2CallbackPage />} />
        <Route path="/auth/oauth2/complete-registration" element={<OAuth2CompleteRegistrationPage />} />
        <Route path="/unauthorized" element={<UnauthorizedPage />} />
        
        {/* Protected routes */}
        <Route element={<ProtectedRoute />} errorElement={<ErrorBoundaryRoute />}>
          {/* Dashboard routes - role-based */}
          <Route path="/dashboard" element={<DashboardPage />} errorElement={<ErrorBoundaryRoute />} />
          <Route path="/dashboard/sales" element={<ProtectedRoute allowedRoles={['SALE', 'SALES', 'ADMIN']}><SalesDashboard /></ProtectedRoute>} errorElement={<ErrorBoundaryRoute />} />
          <Route path="/dashboard/support" element={<ProtectedRoute allowedRoles={['SUPPORT', 'ADMIN']}><SupportDashboard /></ProtectedRoute>} errorElement={<ErrorBoundaryRoute />} />
          
          {/* Leads routes - Admin and Sales only */}
          <Route path="/leads" element={<ProtectedRoute allowedRoles={['ADMIN', 'SALE', 'SALES']}><LeadsPage /></ProtectedRoute>} errorElement={<ErrorBoundaryRoute />} />
          <Route path="/leads/:id" element={<ProtectedRoute allowedRoles={['ADMIN', 'SALE', 'SALES']}><LeadsDetailPage /></ProtectedRoute>} errorElement={<ErrorBoundaryRoute />} />
          
          {/* Deals routes - Admin and Sales only */}
          <Route path="/deals" element={<ProtectedRoute allowedRoles={['ADMIN', 'SALE', 'SALES']}><DealsPage /></ProtectedRoute>} errorElement={<ErrorBoundaryRoute />} />
          <Route path="/deals/pipeline" element={<ProtectedRoute allowedRoles={['ADMIN', 'SALE', 'SALES']}><DealPipeline /></ProtectedRoute>} errorElement={<ErrorBoundaryRoute />} />
          <Route path="/deals/:id" element={<ProtectedRoute allowedRoles={['ADMIN', 'SALE', 'SALES']}><DealsDetailPage /></ProtectedRoute>} errorElement={<ErrorBoundaryRoute />} />
          
          {/* Contacts routes - All authenticated users */}
          <Route path="/contacts" element={<ContactsPage />} errorElement={<ErrorBoundaryRoute />} />
          <Route path="/contacts/:id" element={<ContactsDetailPage />} errorElement={<ErrorBoundaryRoute />} />
          
          {/* Tasks routes - All authenticated users */}
          <Route path="/tasks" element={<TasksPage />} errorElement={<ErrorBoundaryRoute />} />
          
          {/* Tickets routes - Admin and Support only */}
          <Route path="/tickets" element={<ProtectedRoute allowedRoles={['ADMIN', 'SUPPORT']}><TicketsPage /></ProtectedRoute>} errorElement={<ErrorBoundaryRoute />} />
          <Route path="/tickets/:id" element={<ProtectedRoute allowedRoles={['ADMIN', 'SUPPORT']}><TicketsPage /></ProtectedRoute>} errorElement={<ErrorBoundaryRoute />} />
          
          {/* Settings routes - All authenticated users */}
          <Route path="/settings" element={<SettingsPage />} errorElement={<ErrorBoundaryRoute />} />
          <Route path="/email-settings" element={<EmailSettings />} errorElement={<ErrorBoundaryRoute />} />
          <Route path="/profile" element={<ProfilePage />} errorElement={<ErrorBoundaryRoute />} />
          
          {/* Notifications routes - All authenticated users */}
          <Route path="/notifications" element={<NotificationCenter />} errorElement={<ErrorBoundaryRoute />} />
          
          {/* AI Assistant route - All authenticated users */}
          <Route path="/ai-assistant" element={<AIAssistantPage />} errorElement={<ErrorBoundaryRoute />} />
          
          {/* WhatsApp routes - Admin only */}
          <Route path="/whatsapp" element={<ProtectedRoute allowedRoles={['ADMIN']}><WhatsAppInbox /></ProtectedRoute>} errorElement={<ErrorBoundaryRoute />} />
          <Route path="/whatsapp/templates" element={<ProtectedRoute allowedRoles={['ADMIN']}><TemplateManager /></ProtectedRoute>} errorElement={<ErrorBoundaryRoute />} />
          <Route path="/whatsapp/broadcast" element={<ProtectedRoute allowedRoles={['ADMIN']}><BroadcastPage /></ProtectedRoute>} errorElement={<ErrorBoundaryRoute />} />
          
          {/* Reports route - Admin and Sales only */}
          <Route path="/reports" element={<ProtectedRoute allowedRoles={['ADMIN', 'SALE', 'SALES']}><ReportsPage /></ProtectedRoute>} errorElement={<ErrorBoundaryRoute />} />
          
          {/* Super Admin route - SUPER_ADMIN only */}
          <Route path="/dashboard/super-admin" element={<ProtectedRoute allowedRoles={['SUPER_ADMIN']}><SuperAdminDashboard /></ProtectedRoute>} errorElement={<ErrorBoundaryRoute />} />
          
          {/* Admin routes - Admin only (SUPER_ADMIN cannot access) */}
          <Route path="/admin" element={<AdminPage />} errorElement={<ErrorBoundaryRoute />}>
            <Route path="dashboard" element={<ProtectedRoute allowedRoles={['ADMIN']}><AdminDashboard /></ProtectedRoute>} errorElement={<ErrorBoundaryRoute />} />
            <Route path="users" element={<ProtectedRoute allowedRoles={['ADMIN']}><UsersPage /></ProtectedRoute>} errorElement={<ErrorBoundaryRoute />} />
            <Route path="roles" element={<ProtectedRoute allowedRoles={['ADMIN']}><RolesPage /></ProtectedRoute>} errorElement={<ErrorBoundaryRoute />} />
            <Route path="audit-logs" element={<ProtectedRoute allowedRoles={['ADMIN']}><AuditLogsPage /></ProtectedRoute>} errorElement={<ErrorBoundaryRoute />} />
            <Route path="settings" element={<ProtectedRoute allowedRoles={['ADMIN']}><SettingsPage /></ProtectedRoute>} errorElement={<ErrorBoundaryRoute />} />
            <Route path="manager" element={<ProtectedRoute allowedRoles={['ADMIN']}><ManagerDashboard /></ProtectedRoute>} errorElement={<ErrorBoundaryRoute />} />
          </Route>
        </Route>
      </Route>
    </>
  ),
  {
    future: {
      v7_startTransition: true
    }
  }
);

export default router;