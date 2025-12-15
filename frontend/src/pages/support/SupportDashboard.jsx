import React, { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import { fetchSupportDashboard } from '../../store/slices/dashboardSlice';
import Layout from '../../components/layout/Layout';
import KPICard from '../../components/dashboard/KPICard';
import Loader from '../../components/ui/Loader';
import Button from '../../components/ui/Button';
import {
  TicketIcon,
  ClockIcon,
  ExclamationTriangleIcon,
  CheckCircleIcon,
  UserGroupIcon,
  ChartBarIcon,
  ArrowRightIcon,
  ListBulletIcon,
  EyeIcon,
  PlusIcon,
  UserIcon,
  MagnifyingGlassIcon,
} from '@heroicons/react/24/outline';

const SupportDashboard = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const { data, loading, error } = useSelector((state) => state.dashboard);

  useEffect(() => {
    dispatch(fetchSupportDashboard());
  }, [dispatch]);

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

  const supportData = data?.support || {};
  
  // 6 KPI Cards
  const stats = [
    {
      title: 'Open Tickets',
      value: supportData.openTickets || 0,
      change: 5,
      trend: 'up',
      icon: TicketIcon,
      iconColor: 'blue',
      description: `${supportData.inProgressTickets || 0} in progress`
    },
    {
      title: 'Assigned Tickets',
      value: supportData.assignedTickets || 0,
      change: -2,
      trend: 'down',
      icon: UserGroupIcon,
      iconColor: 'indigo',
      description: 'My tickets'
    },
    {
      title: 'SLA Breached',
      value: supportData.breachedTickets || 0,
      change: -8,
      trend: 'down',
      icon: ExclamationTriangleIcon,
      iconColor: 'red',
      description: 'Past SLA deadline'
    },
    {
      title: 'Resolved Today',
      value: supportData.resolvedTickets || 0,
      change: 12,
      trend: 'up',
      icon: CheckCircleIcon,
      iconColor: 'green',
      description: 'Tickets closed'
    },
    {
      title: 'Avg Response Time',
      value: supportData.averageResponseTime 
        ? parseFloat(supportData.averageResponseTime).toFixed(1) 
        : '0.0',
      change: -15,
      trend: 'down',
      icon: ClockIcon,
      iconColor: 'purple',
      formatValue: (val) => `${val} hrs`,
      description: 'Hours to first response'
    },
    {
      title: 'SLA Compliance',
      value: supportData.slaCompliance 
        ? `${parseFloat(supportData.slaCompliance).toFixed(1)}%` 
        : '0%',
      change: 2,
      trend: 'up',
      icon: ChartBarIcon,
      iconColor: 'teal',
      formatValue: (val) => typeof val === 'string' ? val : `${val}%`,
      description: 'Meeting SLA targets'
    }
  ];

  // Module Cards for Support Operations
  const modules = [
    {
      id: 'tickets',
      title: 'Tickets',
      description: 'Customer support and issue tracking',
      icon: TicketIcon,
      color: 'red',
      count: supportData.openTickets || 0,
      href: '/tickets',
      actions: [
        { label: 'View All', href: '/tickets', icon: EyeIcon },
        { label: 'Create New', href: '/tickets?action=create', icon: PlusIcon },
        { label: 'Open Tickets', href: '/tickets?status=open', icon: ListBulletIcon }
      ]
    },
    {
      id: 'tasks',
      title: 'Tasks',
      description: 'Manage tasks and activities',
      icon: ListBulletIcon,
      color: 'orange',
      count: supportData.totalTasks || 0,
      href: '/tasks',
      actions: [
        { label: 'View All', href: '/tasks', icon: EyeIcon },
        { label: 'Create New', href: '/tasks?action=create', icon: PlusIcon },
        { label: 'My Tasks', href: '/tasks?filter=my', icon: UserIcon }
      ]
    },
    {
      id: 'contacts',
      title: 'Contacts',
      description: 'Manage customer contacts',
      icon: UserIcon,
      color: 'purple',
      count: supportData.totalContacts || 0,
      href: '/contacts',
      actions: [
        { label: 'View All', href: '/contacts', icon: EyeIcon },
        { label: 'Create New', href: '/contacts?action=create', icon: PlusIcon },
        { label: 'Search', href: '/contacts', icon: MagnifyingGlassIcon }
      ]
    },
    {
      id: 'reports',
      title: 'Reports',
      description: 'Support analytics and reports',
      icon: ChartBarIcon,
      color: 'yellow',
      count: null,
      href: '/reports',
      actions: [
        { label: 'View Reports', href: '/reports', icon: ChartBarIcon },
        { label: 'SLA Reports', href: '/reports/sla', icon: ClockIcon },
        { label: 'Analytics', href: '/reports/analytics', icon: ChartBarIcon }
      ]
    }
  ];

  // Recent items from API or mock
  const recentTickets = supportData.recentTickets || [
    { id: 1, subject: 'Login Issue', customer: 'John Smith', priority: 'High', status: 'Open', createdAt: '1 hour ago' },
    { id: 2, subject: 'Feature Request', customer: 'Sarah Johnson', priority: 'Medium', status: 'In Progress', createdAt: '3 hours ago' },
    { id: 3, subject: 'Billing Question', customer: 'Mike Davis', priority: 'Low', status: 'Resolved', createdAt: '1 day ago' }
  ];

  const slaBreachWarnings = supportData.slaBreachWarnings || [];

  return (
    <Layout>
      <div className="px-4 md:px-6 py-6 bg-gray-50 dark:bg-gray-900 min-h-screen">
        {/* Header */}
        <div className="mb-6 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
          <div>
            <h1 className="text-3xl font-bold text-gray-900 dark:text-white">Support Dashboard</h1>
            <p className="mt-2 text-sm text-gray-600 dark:text-gray-400">
              Track support ticket metrics and performance
            </p>
          </div>
          <div className="flex flex-wrap gap-2">
            <button
              onClick={() => navigate('/tickets?action=create')}
              className="px-4 py-2 bg-red-600 hover:bg-red-700 text-white rounded-lg text-sm font-medium transition-colors flex items-center gap-2"
            >
              <PlusIcon className="w-4 h-4" />
              New Ticket
            </button>
            <button
              onClick={() => navigate('/tickets?status=open')}
              className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-lg text-sm font-medium transition-colors flex items-center gap-2"
            >
              <TicketIcon className="w-4 h-4" />
              Open Tickets
            </button>
            <button
              onClick={() => navigate('/reports')}
              className="px-4 py-2 bg-purple-600 hover:bg-purple-700 text-white rounded-lg text-sm font-medium transition-colors flex items-center gap-2"
            >
              <ChartBarIcon className="w-4 h-4" />
              Reports
            </button>
          </div>
        </div>

        {/* KPI Cards */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 mb-8">
          {stats.map((stat, index) => (
            <KPICard key={index} {...stat} />
          ))}
        </div>

        {/* Module Cards - Enterprise Style */}
        <div className="mb-8">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-2xl font-bold text-gray-900 dark:text-white">Support Modules</h2>
            <p className="text-sm text-gray-600 dark:text-gray-400">Quick access to all support operations</p>
          </div>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
            {modules.map((module) => (
              <div
                key={module.id}
                className={`bg-white dark:bg-gray-800 rounded-xl shadow-sm border-2 ${
                  module.highlight 
                    ? 'border-teal-500 dark:border-teal-400' 
                    : 'border-gray-200 dark:border-gray-700'
                } p-6 hover:shadow-lg transition-all cursor-pointer group`}
                onClick={() => navigate(module.href)}
              >
                <div className="flex items-start justify-between mb-4">
                  <div className={`p-3 rounded-lg bg-${module.color}-100 dark:bg-${module.color}-900/30`}>
                    <module.icon className={`w-6 h-6 text-${module.color}-600 dark:text-${module.color}-400`} />
                  </div>
                  {module.count !== null && (
                    <span className={`px-2 py-1 rounded-full text-xs font-semibold bg-${module.color}-100 text-${module.color}-800 dark:bg-${module.color}-900/30 dark:text-${module.color}-400`}>
                      {module.count}
                    </span>
                  )}
                </div>
                <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-1">{module.title}</h3>
                <p className="text-sm text-gray-600 dark:text-gray-400 mb-4">{module.description}</p>
                <div className="space-y-2">
                  {module.actions.map((action, idx) => (
                    <button
                      key={idx}
                      onClick={(e) => {
                        e.stopPropagation();
                        navigate(action.href);
                      }}
                      className="w-full flex items-center gap-2 px-3 py-2 text-sm text-gray-700 dark:text-gray-300 hover:bg-gray-100 dark:hover:bg-gray-700 rounded-lg transition-colors group/action"
                    >
                      <action.icon className="w-4 h-4" />
                      <span>{action.label}</span>
                      <ArrowRightIcon className="w-3 h-3 ml-auto opacity-0 group-hover/action:opacity-100 transition-opacity" />
                    </button>
                  ))}
                </div>
              </div>
            ))}
          </div>
        </div>

        {/* Quick CRUD Actions Section */}
        <div className="mb-8 bg-white dark:bg-gray-800 rounded-xl shadow-sm border border-gray-200 dark:border-gray-700 p-6">
          <div className="flex items-center justify-between mb-6">
            <div>
              <h2 className="text-2xl font-bold text-gray-900 dark:text-white">Quick Actions</h2>
              <p className="mt-1 text-sm text-gray-600 dark:text-gray-400">Create new records directly from the dashboard</p>
            </div>
          </div>
          
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
            {/* Quick Create Ticket */}
            <div className="border border-gray-200 dark:border-gray-700 rounded-lg p-4 hover:border-red-500 dark:hover:border-red-400 transition-colors">
              <div className="flex items-center gap-3 mb-3">
                <div className="p-2 bg-red-100 dark:bg-red-900/30 rounded-lg">
                  <TicketIcon className="w-5 h-5 text-red-600 dark:text-red-400" />
                </div>
                <h3 className="font-semibold text-gray-900 dark:text-white">Create Ticket</h3>
              </div>
              <p className="text-sm text-gray-600 dark:text-gray-400 mb-3">Open a new support ticket</p>
              <button
                onClick={() => navigate('/tickets?action=create')}
                className="w-full px-4 py-2 bg-red-600 hover:bg-red-700 text-white rounded-lg text-sm font-medium transition-colors"
              >
                Create Ticket
              </button>
            </div>

            {/* Quick Create Task */}
            <div className="border border-gray-200 dark:border-gray-700 rounded-lg p-4 hover:border-orange-500 dark:hover:border-orange-400 transition-colors">
              <div className="flex items-center gap-3 mb-3">
                <div className="p-2 bg-orange-100 dark:bg-orange-900/30 rounded-lg">
                  <ListBulletIcon className="w-5 h-5 text-orange-600 dark:text-orange-400" />
                </div>
                <h3 className="font-semibold text-gray-900 dark:text-white">Create Task</h3>
              </div>
              <p className="text-sm text-gray-600 dark:text-gray-400 mb-3">Add a new task</p>
              <button
                onClick={() => navigate('/tasks?action=create')}
                className="w-full px-4 py-2 bg-orange-600 hover:bg-orange-700 text-white rounded-lg text-sm font-medium transition-colors"
              >
                Create Task
              </button>
            </div>

            {/* Quick Create Contact */}
            <div className="border border-gray-200 dark:border-gray-700 rounded-lg p-4 hover:border-purple-500 dark:hover:border-purple-400 transition-colors">
              <div className="flex items-center gap-3 mb-3">
                <div className="p-2 bg-purple-100 dark:bg-purple-900/30 rounded-lg">
                  <UserIcon className="w-5 h-5 text-purple-600 dark:text-purple-400" />
                </div>
                <h3 className="font-semibold text-gray-900 dark:text-white">Create Contact</h3>
              </div>
              <p className="text-sm text-gray-600 dark:text-gray-400 mb-3">Add a new contact</p>
              <button
                onClick={() => navigate('/contacts?action=create')}
                className="w-full px-4 py-2 bg-purple-600 hover:bg-purple-700 text-white rounded-lg text-sm font-medium transition-colors"
              >
                Create Contact
              </button>
            </div>

            {/* View Reports */}
            <div className="border border-gray-200 dark:border-gray-700 rounded-lg p-4 hover:border-yellow-500 dark:hover:border-yellow-400 transition-colors">
              <div className="flex items-center gap-3 mb-3">
                <div className="p-2 bg-yellow-100 dark:bg-yellow-900/30 rounded-lg">
                  <ChartBarIcon className="w-5 h-5 text-yellow-600 dark:text-yellow-400" />
                </div>
                <h3 className="font-semibold text-gray-900 dark:text-white">View Reports</h3>
              </div>
              <p className="text-sm text-gray-600 dark:text-gray-400 mb-3">Analytics and insights</p>
              <button
                onClick={() => navigate('/reports')}
                className="w-full px-4 py-2 bg-yellow-600 hover:bg-yellow-700 text-white rounded-lg text-sm font-medium transition-colors"
              >
                View Reports
              </button>
            </div>
          </div>
        </div>

        {/* SLA Breach Warnings & Recent Tickets */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-8">
          {/* SLA Breach Warnings */}
          {slaBreachWarnings.length > 0 && (
            <div className="bg-gradient-to-br from-red-50 to-orange-50 dark:from-red-900/20 dark:to-orange-900/20 rounded-xl shadow-sm border-2 border-red-200 dark:border-red-800 p-6">
              <div className="flex items-center justify-between mb-4">
                <h3 className="text-lg font-semibold text-red-900 dark:text-red-300 flex items-center gap-2">
                  <ExclamationTriangleIcon className="w-5 h-5" />
                  SLA Breach Warnings
                </h3>
                <span className="px-3 py-1 bg-red-100 dark:bg-red-900/30 text-red-800 dark:text-red-400 rounded-full text-sm font-semibold">
                  {slaBreachWarnings.length}
                </span>
              </div>
              <div className="space-y-3">
                {slaBreachWarnings.slice(0, 5).map((warning, index) => (
                  <div
                    key={index}
                    onClick={() => navigate(`/tickets/${warning.id}`)}
                    className="p-3 bg-white dark:bg-gray-800 rounded-lg border border-red-200 dark:border-red-800 cursor-pointer hover:shadow-md transition-all"
                  >
                    <div className="flex items-center justify-between">
                      <div className="flex-1">
                        <h4 className="text-sm font-semibold text-gray-900 dark:text-white">
                          {warning.subject}
                        </h4>
                        <p className="text-xs text-gray-600 dark:text-gray-400 mt-1">
                          {warning.hoursRemaining} hours remaining • Priority: {warning.priority}
                        </p>
                      </div>
                      <ArrowRightIcon className="w-5 h-5 text-red-600 dark:text-red-400" />
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* Recent Tickets */}
          <div className="bg-white dark:bg-gray-800 rounded-xl shadow-sm border border-gray-200 dark:border-gray-700">
            <div className="px-6 py-4 border-b border-gray-200 dark:border-gray-700 flex items-center justify-between">
              <h3 className="text-lg font-semibold text-gray-900 dark:text-white">Recent Tickets</h3>
              <button
                onClick={() => navigate('/tickets')}
                className="text-sm text-blue-600 dark:text-blue-400 hover:underline flex items-center gap-1"
              >
                View All
                <ArrowRightIcon className="w-4 h-4" />
              </button>
            </div>
            <div className="divide-y divide-gray-200 dark:divide-gray-700">
              {recentTickets.length > 0 ? (
                recentTickets.map((ticket) => (
                  <div
                    key={ticket.id}
                    onClick={() => navigate(`/tickets/${ticket.id}`)}
                    className="px-6 py-4 hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors cursor-pointer"
                  >
                    <div className="flex items-center justify-between">
                      <div className="flex-1">
                        <h4 className="text-sm font-medium text-gray-900 dark:text-white">
                          #{ticket.id} {ticket.subject}
                        </h4>
                        <p className="text-sm text-gray-600 dark:text-gray-400 mt-1">
                          {ticket.customer} • {ticket.status}
                        </p>
                        <p className="text-xs text-gray-500 dark:text-gray-500 mt-1">
                          Priority: {ticket.priority} • {ticket.createdAt || 'Recently'}
                        </p>
                      </div>
                      <ArrowRightIcon className="w-5 h-5 text-gray-400" />
                    </div>
                  </div>
                ))
              ) : (
                <div className="px-6 py-8 text-center text-gray-500 dark:text-gray-400">
                  No recent tickets
                </div>
              )}
            </div>
            <div className="px-6 py-4 border-t border-gray-200 dark:border-gray-700">
              <button
                onClick={() => navigate('/tickets?action=create')}
                className="w-full px-4 py-2 bg-red-600 hover:bg-red-700 text-white rounded-lg text-sm font-medium transition-colors flex items-center justify-center gap-2"
              >
                <PlusIcon className="w-4 h-4" />
                Create New Ticket
              </button>
            </div>
          </div>
        </div>
      </div>
    </Layout>
  );
};

export default SupportDashboard;
