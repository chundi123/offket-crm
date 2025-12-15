import React, { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import { fetchSalesDashboard } from '../../store/slices/dashboardSlice';
import Layout from '../../components/layout/Layout';
import KPICard from '../../components/dashboard/KPICard';
import Loader from '../../components/ui/Loader';
import Button from '../../components/ui/Button';
import {
  UserGroupIcon,
  BriefcaseIcon,
  CurrencyDollarIcon,
  ChartBarIcon,
  ArrowTrendingUpIcon,
  ClockIcon,
  CheckCircleIcon,
  ArrowRightIcon,
  FunnelIcon,
  UserIcon,
  PhoneIcon,
  EnvelopeIcon,
  CalendarIcon,
  ListBulletIcon,
  EyeIcon,
  PlusIcon,
  PencilIcon,
  MagnifyingGlassIcon,
} from '@heroicons/react/24/outline';

const SalesDashboard = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const { data, loading, error } = useSelector((state) => state.dashboard);

  useEffect(() => {
    dispatch(fetchSalesDashboard());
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

  const salesData = data?.sales || {};
  
  // 6 KPI Cards
  const stats = [
    {
      title: 'Total Leads',
      value: salesData.leadsCount || 0,
      change: 12,
      trend: 'up',
      icon: FunnelIcon,
      iconColor: 'green',
      description: `${salesData.convertedLeads || 0} converted`
    },
    {
      title: 'Deals Won',
      value: salesData.dealsWon || 0,
      change: 8,
      trend: 'up',
      icon: CheckCircleIcon,
      iconColor: 'green',
      description: 'This month'
    },
    {
      title: 'Revenue',
      value: salesData.revenue 
        ? `$${parseFloat(salesData.revenue).toLocaleString()}` 
        : '$0',
      change: 15,
      trend: 'up',
      icon: CurrencyDollarIcon,
      iconColor: 'yellow',
      description: 'Total revenue',
      formatValue: (val) => typeof val === 'string' ? val : `$${val.toLocaleString()}`
    },
    {
      title: 'Conversion Rate',
      value: salesData.conversionRate || 0,
      change: 2,
      trend: 'up',
      icon: ChartBarIcon,
      iconColor: 'purple',
      formatValue: (val) => `${val}%`,
      description: 'Lead to deal'
    },
    {
      title: 'Pipeline Value',
      value: salesData.pipelineValue 
        ? `$${parseFloat(salesData.pipelineValue).toLocaleString()}` 
        : '$0',
      change: 18,
      trend: 'up',
      icon: BriefcaseIcon,
      iconColor: 'blue',
      description: 'Total pipeline',
      formatValue: (val) => typeof val === 'string' ? val : `$${val.toLocaleString()}`
    },
    {
      title: 'Avg Deal Size',
      value: salesData.avgDealSize 
        ? `$${parseFloat(salesData.avgDealSize).toLocaleString()}` 
        : '$0',
      change: 5,
      trend: 'up',
      icon: ArrowTrendingUpIcon,
      iconColor: 'indigo',
      description: 'Average deal value',
      formatValue: (val) => typeof val === 'string' ? val : `$${val.toLocaleString()}`
    }
  ];

  // Module Cards for Sales Operations (NO TICKETS - Sales role doesn't have access)
  const modules = [
    {
      id: 'leads',
      title: 'Leads',
      description: 'Manage and track potential customers',
      icon: FunnelIcon,
      color: 'green',
      count: salesData.leadsCount || 0,
      href: '/leads',
      actions: [
        { label: 'View All', href: '/leads', icon: EyeIcon },
        { label: 'Create New', href: '/leads?action=create', icon: PlusIcon },
        { label: 'Hot Leads', href: '/leads?filter=hot', icon: FunnelIcon }
      ]
    },
    {
      id: 'deals',
      title: 'Deals',
      description: 'Track sales opportunities and pipeline',
      icon: BriefcaseIcon,
      color: 'blue',
      count: salesData.totalDeals || 0,
      href: '/deals',
      actions: [
        { label: 'View All', href: '/deals', icon: EyeIcon },
        { label: 'Create New', href: '/deals?action=create', icon: PlusIcon },
        { label: 'Pipeline', href: '/deals/pipeline', icon: ChartBarIcon }
      ]
    },
    {
      id: 'contacts',
      title: 'Contacts',
      description: 'Manage customer and partner contacts',
      icon: UserIcon,
      color: 'purple',
      count: salesData.totalContacts || 0,
      href: '/contacts',
      actions: [
        { label: 'View All', href: '/contacts', icon: EyeIcon },
        { label: 'Create New', href: '/contacts?action=create', icon: PlusIcon },
        { label: 'Import', href: '/contacts?action=import', icon: ListBulletIcon }
      ]
    },
    {
      id: 'tasks',
      title: 'Tasks',
      description: 'Manage tasks and activities',
      icon: ListBulletIcon,
      color: 'orange',
      count: salesData.totalTasks || 0,
      href: '/tasks',
      actions: [
        { label: 'View All', href: '/tasks', icon: EyeIcon },
        { label: 'Create New', href: '/tasks?action=create', icon: PlusIcon },
        { label: 'My Tasks', href: '/tasks?filter=my', icon: UserIcon }
      ]
    }
  ];

  // Recent items from API or mock
  const recentLeads = salesData.recentLeads || [
    { id: 1, title: 'John Smith', company: 'Acme Corp', status: 'New', estimatedValue: 50000, createdAt: '2 hours ago' },
    { id: 2, title: 'Sarah Johnson', company: 'Tech Solutions', status: 'Contacted', estimatedValue: 75000, createdAt: '5 hours ago' },
    { id: 3, title: 'Mike Davis', company: 'Global Inc', status: 'Qualified', estimatedValue: 100000, createdAt: '1 day ago' }
  ];

  const recentDeals = salesData.recentDeals || [
    { id: 1, title: 'Enterprise Deal', company: 'Acme Corp', stage: 'Negotiation', amount: 250000, probability: 75 },
    { id: 2, title: 'SMB Package', company: 'Tech Solutions', stage: 'Proposal', amount: 50000, probability: 60 },
    { id: 3, title: 'Enterprise Plus', company: 'Global Inc', stage: 'Qualification', amount: 500000, probability: 40 }
  ];

  return (
    <Layout>
      <div className="px-4 md:px-6 py-6 bg-gray-50 dark:bg-gray-900 min-h-screen">
        {/* Header */}
        <div className="mb-6 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
          <div>
            <h1 className="text-3xl font-bold text-gray-900 dark:text-white">Sales Dashboard</h1>
            <p className="mt-2 text-sm text-gray-600 dark:text-gray-400">
              Track your sales performance and pipeline metrics
            </p>
          </div>
          <div className="flex flex-wrap gap-2">
            <button
              onClick={() => navigate('/leads?action=create')}
              className="px-4 py-2 bg-green-600 hover:bg-green-700 text-white rounded-lg text-sm font-medium transition-colors flex items-center gap-2"
            >
              <PlusIcon className="w-4 h-4" />
              New Lead
            </button>
            <button
              onClick={() => navigate('/deals?action=create')}
              className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-lg text-sm font-medium transition-colors flex items-center gap-2"
            >
              <PlusIcon className="w-4 h-4" />
              New Deal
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
            <h2 className="text-2xl font-bold text-gray-900 dark:text-white">Sales Modules</h2>
            <p className="text-sm text-gray-600 dark:text-gray-400">Quick access to all sales operations</p>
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
            {/* Quick Create Lead */}
            <div className="border border-gray-200 dark:border-gray-700 rounded-lg p-4 hover:border-green-500 dark:hover:border-green-400 transition-colors">
              <div className="flex items-center gap-3 mb-3">
                <div className="p-2 bg-green-100 dark:bg-green-900/30 rounded-lg">
                  <FunnelIcon className="w-5 h-5 text-green-600 dark:text-green-400" />
                </div>
                <h3 className="font-semibold text-gray-900 dark:text-white">Create Lead</h3>
              </div>
              <p className="text-sm text-gray-600 dark:text-gray-400 mb-3">Add a new potential customer</p>
              <button
                onClick={() => navigate('/leads?action=create')}
                className="w-full px-4 py-2 bg-green-600 hover:bg-green-700 text-white rounded-lg text-sm font-medium transition-colors"
              >
                Create Lead
              </button>
            </div>

            {/* Quick Create Deal */}
            <div className="border border-gray-200 dark:border-gray-700 rounded-lg p-4 hover:border-blue-500 dark:hover:border-blue-400 transition-colors">
              <div className="flex items-center gap-3 mb-3">
                <div className="p-2 bg-blue-100 dark:bg-blue-900/30 rounded-lg">
                  <BriefcaseIcon className="w-5 h-5 text-blue-600 dark:text-blue-400" />
                </div>
                <h3 className="font-semibold text-gray-900 dark:text-white">Create Deal</h3>
              </div>
              <p className="text-sm text-gray-600 dark:text-gray-400 mb-3">Start a new sales opportunity</p>
              <button
                onClick={() => navigate('/deals?action=create')}
                className="w-full px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-lg text-sm font-medium transition-colors"
              >
                Create Deal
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
          </div>
        </div>

        {/* Recent Leads & Deals */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-8">
          {/* Recent Leads */}
          <div className="bg-white dark:bg-gray-800 rounded-xl shadow-sm border border-gray-200 dark:border-gray-700">
            <div className="px-6 py-4 border-b border-gray-200 dark:border-gray-700 flex items-center justify-between">
              <h3 className="text-lg font-semibold text-gray-900 dark:text-white">Recent Leads</h3>
              <button
                onClick={() => navigate('/leads')}
                className="text-sm text-blue-600 dark:text-blue-400 hover:underline flex items-center gap-1"
              >
                View All
                <ArrowRightIcon className="w-4 h-4" />
              </button>
            </div>
            <div className="divide-y divide-gray-200 dark:divide-gray-700">
              {recentLeads.length > 0 ? (
                recentLeads.map((lead) => (
                  <div
                    key={lead.id}
                    onClick={() => navigate(`/leads/${lead.id}`)}
                    className="px-6 py-4 hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors cursor-pointer"
                  >
                    <div className="flex items-center justify-between">
                      <div className="flex-1">
                        <h4 className="text-sm font-medium text-gray-900 dark:text-white">
                          {lead.title || lead.name}
                        </h4>
                        <p className="text-sm text-gray-600 dark:text-gray-400 mt-1">
                          {lead.company} • {lead.status}
                        </p>
                        <p className="text-xs text-gray-500 dark:text-gray-500 mt-1">
                          Value: ${parseFloat(lead.estimatedValue || 0).toLocaleString()} • {lead.createdAt || 'Recently'}
                        </p>
                      </div>
                      <ArrowRightIcon className="w-5 h-5 text-gray-400" />
                    </div>
                  </div>
                ))
              ) : (
                <div className="px-6 py-8 text-center text-gray-500 dark:text-gray-400">
                  No recent leads
                </div>
              )}
            </div>
            <div className="px-6 py-4 border-t border-gray-200 dark:border-gray-700">
              <button
                onClick={() => navigate('/leads?action=create')}
                className="w-full px-4 py-2 bg-green-600 hover:bg-green-700 text-white rounded-lg text-sm font-medium transition-colors flex items-center justify-center gap-2"
              >
                <PlusIcon className="w-4 h-4" />
                Create New Lead
              </button>
            </div>
          </div>

          {/* Recent Deals */}
          <div className="bg-white dark:bg-gray-800 rounded-xl shadow-sm border border-gray-200 dark:border-gray-700">
            <div className="px-6 py-4 border-b border-gray-200 dark:border-gray-700 flex items-center justify-between">
              <h3 className="text-lg font-semibold text-gray-900 dark:text-white">Recent Deals</h3>
              <button
                onClick={() => navigate('/deals')}
                className="text-sm text-blue-600 dark:text-blue-400 hover:underline flex items-center gap-1"
              >
                View All
                <ArrowRightIcon className="w-4 h-4" />
              </button>
            </div>
            <div className="divide-y divide-gray-200 dark:divide-gray-700">
              {recentDeals.length > 0 ? (
                recentDeals.map((deal) => (
                  <div
                    key={deal.id}
                    onClick={() => navigate(`/deals/${deal.id}`)}
                    className="px-6 py-4 hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors cursor-pointer"
                  >
                    <div className="flex items-center justify-between">
                      <div className="flex-1">
                        <h4 className="text-sm font-medium text-gray-900 dark:text-white">
                          {deal.title || deal.name}
                        </h4>
                        <p className="text-sm text-gray-600 dark:text-gray-400 mt-1">
                          {deal.company} • {deal.stage}
                        </p>
                        <p className="text-xs text-gray-500 dark:text-gray-500 mt-1">
                          ${parseFloat(deal.amount || 0).toLocaleString()} • {deal.probability}% probability
                        </p>
                      </div>
                      <ArrowRightIcon className="w-5 h-5 text-gray-400" />
                    </div>
                  </div>
                ))
              ) : (
                <div className="px-6 py-8 text-center text-gray-500 dark:text-gray-400">
                  No recent deals
                </div>
              )}
            </div>
            <div className="px-6 py-4 border-t border-gray-200 dark:border-gray-700">
              <button
                onClick={() => navigate('/deals?action=create')}
                className="w-full px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-lg text-sm font-medium transition-colors flex items-center justify-center gap-2"
              >
                <PlusIcon className="w-4 h-4" />
                Create New Deal
              </button>
            </div>
          </div>
        </div>
      </div>
    </Layout>
  );
};

export default SalesDashboard;
