import React, { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import { fetchAdminDashboard } from '../../store/slices/dashboardSlice';
import Layout from '../../components/layout/Layout';
import KPICard from '../../components/dashboard/KPICard';
import Loader from '../../components/ui/Loader';
import {
  UserGroupIcon,
  BriefcaseIcon,
  TicketIcon,
  CurrencyDollarIcon,
  ChartBarIcon,
  ShieldCheckIcon,
  ArrowRightIcon,
  CheckCircleIcon,
  ExclamationTriangleIcon,
  ClockIcon,
  ServerIcon,
  ChatBubbleLeftRightIcon,
} from '@heroicons/react/24/outline';
import {
  BarChartComponent,
  LineChartComponent,
  PieChartComponent,
  AreaChartComponent,
} from '../../components/ui/Chart/Chart';

const EnhancedAdminDashboard = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const { data, loading, error } = useSelector((state) => state.dashboard);
  const [systemHealth, setSystemHealth] = useState({});

  useEffect(() => {
    dispatch(fetchAdminDashboard());
  }, [dispatch]);

  useEffect(() => {
    if (data?.admin) {
      setSystemHealth(data.admin.systemHealth || {});
    }
  }, [data]);

  if (loading) {
    return (
      <Layout>
        <div className="flex justify-center items-center h-64">
          <Loader size="lg" />
        </div>
      </Layout>
    );
  }

  if (error) {
    return (
      <Layout>
        <div className="rounded-md bg-red-50 dark:bg-red-900/20 p-4">
          <div className="text-sm text-red-700 dark:text-red-400">
            Error loading dashboard data: {error.message || 'Unknown error'}
          </div>
        </div>
      </Layout>
    );
  }

  const adminData = data?.admin || {};

  // KPI Cards with enhanced metrics
  const kpiCards = [
    {
      title: 'Total Users',
      value: adminData.totalUsers || 0,
      change: 12,
      trend: 'up',
      icon: UserGroupIcon,
      iconColor: 'blue',
      description: `${adminData.activeUsers || 0} active`,
      subtitle: `${adminData.activeUsersToday || 0} logged in today`,
    },
    {
      title: 'Total Leads',
      value: adminData.totalLeads || 0,
      change: 8,
      trend: 'up',
      icon: UserGroupIcon,
      iconColor: 'green',
      description: `${adminData.convertedLeads || 0} converted`,
    },
    {
      title: 'Open Tickets',
      value: adminData.openTickets || 0,
      change: -5,
      trend: 'down',
      icon: TicketIcon,
      iconColor: 'orange',
      description: `${adminData.inProgressTickets || 0} in progress`,
    },
    {
      title: 'Monthly Revenue (MRR)',
      value: adminData.monthlyRecurringRevenue 
        ? `$${parseFloat(adminData.monthlyRecurringRevenue).toLocaleString()}` 
        : '$0',
      change: 15,
      trend: 'up',
      icon: CurrencyDollarIcon,
      iconColor: 'purple',
      description: `Total: $${parseFloat(adminData.totalRevenue || 0).toLocaleString()}`,
    },
    {
      title: 'Daily WhatsApp Messages',
      value: adminData.dailyWhatsAppMessages || 0,
      change: 23,
      trend: 'up',
      icon: ChatBubbleLeftRightIcon,
      iconColor: 'teal',
      description: 'Messages sent today',
    },
    {
      title: 'Total Deals',
      value: adminData.totalDeals || 0,
      change: 10,
      trend: 'up',
      icon: BriefcaseIcon,
      iconColor: 'indigo',
      description: `${adminData.wonDeals || 0} won, ${adminData.lostDeals || 0} lost`,
    },
  ];

  // System Health Status
  const getHealthStatusColor = (status) => {
    switch (status?.toLowerCase()) {
      case 'operational':
        return 'text-green-600 dark:text-green-400';
      case 'degraded':
        return 'text-yellow-600 dark:text-yellow-400';
      case 'down':
        return 'text-red-600 dark:text-red-400';
      default:
        return 'text-gray-600 dark:text-gray-400';
    }
  };

  const getHealthStatusIcon = (status) => {
    switch (status?.toLowerCase()) {
      case 'operational':
        return <CheckCircleIcon className="w-5 h-5 text-green-600 dark:text-green-400" />;
      case 'degraded':
        return <ExclamationTriangleIcon className="w-5 h-5 text-yellow-600 dark:text-yellow-400" />;
      case 'down':
        return <ExclamationTriangleIcon className="w-5 h-5 text-red-600 dark:text-red-400" />;
      default:
        return <ClockIcon className="w-5 h-5 text-gray-600 dark:text-gray-400" />;
    }
  };

  // Pending Approvals
  const pendingApprovals = [
    {
      type: 'template',
      count: adminData.pendingTemplateApprovals || 0,
      label: 'WhatsApp Templates',
      icon: ChatBubbleLeftRightIcon,
      color: 'blue',
      action: () => navigate('/admin/whatsapp/templates'),
    },
    {
      type: 'user',
      count: adminData.pendingUserApprovals || 0,
      label: 'User Approvals',
      icon: UserGroupIcon,
      color: 'purple',
      action: () => navigate('/admin/users'),
    },
  ];

  return (
    <Layout>
      <div className="px-4 md:px-6 py-6 bg-gradient-to-br from-gray-50 via-white to-gray-50 dark:from-gray-900 dark:via-gray-800 dark:to-gray-900 min-h-screen">
        {/* Header */}
        <div className="mb-8">
          <div className="flex items-center justify-between">
            <div>
              <h1 className="text-3xl font-bold text-gray-900 dark:text-white">Admin Dashboard</h1>
              <p className="mt-2 text-sm text-gray-600 dark:text-gray-400">
                Comprehensive overview of your CRM system, users, and performance metrics
              </p>
            </div>
            <div className="flex gap-3">
              <button
                onClick={() => navigate('/admin/users')}
                className="px-4 py-2 bg-white dark:bg-gray-800 border border-gray-300 dark:border-gray-600 rounded-lg text-sm font-medium text-gray-700 dark:text-gray-300 hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors"
              >
                Manage Users
              </button>
              <button
                onClick={() => navigate('/reports')}
                className="px-4 py-2 bg-blue-600 text-white rounded-lg text-sm font-medium hover:bg-blue-700 transition-colors shadow-md"
              >
                View Reports
              </button>
            </div>
          </div>
        </div>

        {/* KPI Cards Grid */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 mb-8">
          {kpiCards.map((kpi, index) => (
            <KPICard key={index} {...kpi} />
          ))}
        </div>

        {/* System Health & Pending Approvals Row */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-8">
          {/* System Health Widget */}
          <div className="bg-white dark:bg-gray-800 rounded-xl shadow-sm border border-gray-200 dark:border-gray-700 p-6">
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-lg font-semibold text-gray-900 dark:text-white flex items-center gap-2">
                <ServerIcon className="w-5 h-5 text-blue-600 dark:text-blue-400" />
                System Health
              </h3>
              <span className="text-xs text-gray-500 dark:text-gray-400">Last checked: Just now</span>
            </div>
            <div className="space-y-3">
              {Object.entries(systemHealth).map(([service, status]) => (
                <div key={service} className="flex items-center justify-between p-3 bg-gray-50 dark:bg-gray-700/50 rounded-lg">
                  <div className="flex items-center gap-3">
                    {getHealthStatusIcon(status)}
                    <span className="text-sm font-medium text-gray-900 dark:text-white capitalize">
                      {service}
                    </span>
                  </div>
                  <span className={`text-sm font-medium ${getHealthStatusColor(status)}`}>
                    {status}
                  </span>
                </div>
              ))}
            </div>
          </div>

          {/* Pending Approvals Widget */}
          <div className="bg-white dark:bg-gray-800 rounded-xl shadow-sm border border-gray-200 dark:border-gray-700 p-6">
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-lg font-semibold text-gray-900 dark:text-white flex items-center gap-2">
                <ShieldCheckIcon className="w-5 h-5 text-purple-600 dark:text-purple-400" />
                Pending Approvals
              </h3>
            </div>
            <div className="space-y-3">
              {pendingApprovals.map((approval, index) => (
                <button
                  key={index}
                  onClick={approval.action}
                  className="w-full flex items-center justify-between p-4 bg-gradient-to-r from-gray-50 to-white dark:from-gray-700/50 dark:to-gray-800 rounded-lg hover:shadow-md transition-all border border-gray-200 dark:border-gray-600"
                >
                  <div className="flex items-center gap-3">
                    <div className={`p-2 bg-${approval.color}-100 dark:bg-${approval.color}-900/30 rounded-lg`}>
                      <approval.icon className={`w-5 h-5 text-${approval.color}-600 dark:text-${approval.color}-400`} />
                    </div>
                    <div className="text-left">
                      <p className="text-sm font-medium text-gray-900 dark:text-white">{approval.label}</p>
                      <p className="text-xs text-gray-500 dark:text-gray-400">Requires your attention</p>
                    </div>
                  </div>
                  <div className="flex items-center gap-2">
                    <span className="px-3 py-1 bg-red-100 dark:bg-red-900/30 text-red-800 dark:text-red-400 rounded-full text-sm font-semibold">
                      {approval.count}
                    </span>
                    <ArrowRightIcon className="w-5 h-5 text-gray-400" />
                  </div>
                </button>
              ))}
            </div>
          </div>
        </div>

        {/* Charts Section */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-8">
          {/* Revenue Trend */}
          <div className="bg-white dark:bg-gray-800 rounded-xl shadow-sm border border-gray-200 dark:border-gray-700 p-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">
              Revenue Trend
            </h3>
            <AreaChartComponent
              data={[
                { name: 'Jan', value: 40000 },
                { name: 'Feb', value: 45000 },
                { name: 'Mar', value: 50000 },
                { name: 'Apr', value: 55000 },
                { name: 'May', value: 60000 },
                { name: 'Jun', value: 65000 },
              ]}
              dataKey="value"
              xAxisKey="name"
              fillColor="#8b5cf6"
              height={250}
            />
          </div>

          {/* User Growth */}
          <div className="bg-white dark:bg-gray-800 rounded-xl shadow-sm border border-gray-200 dark:border-gray-700 p-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">
              User Growth
            </h3>
            <LineChartComponent
              data={[
                { name: 'Jan', value: 120 },
                { name: 'Feb', value: 135 },
                { name: 'Mar', value: 145 },
                { name: 'Apr', value: 160 },
                { name: 'May', value: 175 },
                { name: 'Jun', value: 190 },
              ]}
              dataKey="value"
              xAxisKey="name"
              strokeColor="#3b82f6"
              height={250}
            />
          </div>
        </div>

        {/* Quick Actions */}
        <div className="bg-white dark:bg-gray-800 rounded-xl shadow-sm border border-gray-200 dark:border-gray-700 p-6">
          <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">Quick Actions</h3>
          <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
            {[
              { title: 'User Management', icon: UserGroupIcon, href: '/admin/users', color: 'blue' },
              { title: 'Roles & Permissions', icon: ShieldCheckIcon, href: '/admin/roles', color: 'purple' },
              { title: 'Audit Logs', icon: ChartBarIcon, href: '/admin/audit-logs', color: 'green' },
              { title: 'System Reports', icon: ChartBarIcon, href: '/reports', color: 'orange' },
            ].map((action, index) => (
              <button
                key={index}
                onClick={() => navigate(action.href)}
                className="p-4 bg-gradient-to-br from-gray-50 to-white dark:from-gray-700/50 dark:to-gray-800 rounded-lg hover:shadow-md transition-all border border-gray-200 dark:border-gray-600 text-left group"
              >
                <div className={`w-10 h-10 bg-${action.color}-100 dark:bg-${action.color}-900/30 rounded-lg flex items-center justify-center mb-3 group-hover:scale-110 transition-transform`}>
                  <action.icon className={`w-5 h-5 text-${action.color}-600 dark:text-${action.color}-400`} />
                </div>
                <p className="text-sm font-semibold text-gray-900 dark:text-white">{action.title}</p>
              </button>
            ))}
          </div>
        </div>
      </div>
    </Layout>
  );
};

export default EnhancedAdminDashboard;

