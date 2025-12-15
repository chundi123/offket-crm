import React, { useEffect, useState } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { useNavigate } from 'react-router-dom'
import { fetchAdminDashboard } from '../../store/slices/dashboardSlice'
import { createLead } from '../../store/slices/leadSlice'
import { createDeal } from '../../store/slices/dealSlice'
import { createTicket } from '../../store/slices/ticketsSlice'
import Layout from '../../components/layout/Layout'
import KPICard from '../../components/dashboard/KPICard'
import Loader from '../../components/ui/Loader'
import Button from '../../components/ui/Button'
import {
  UserGroupIcon,
  BriefcaseIcon,
  TicketIcon,
  CurrencyDollarIcon,
  ChartBarIcon,
  ShieldCheckIcon,
  ArrowRightIcon,
  ChatBubbleLeftRightIcon,
  ServerIcon,
  CheckCircleIcon,
  ExclamationTriangleIcon,
  PlusIcon,
  Cog6ToothIcon,
  DocumentArrowDownIcon,
  QueueListIcon,
  CreditCardIcon,
  ClockIcon,
  UserIcon,
  PhoneIcon,
  EnvelopeIcon,
  CalendarIcon,
  ListBulletIcon,
  MagnifyingGlassIcon,
  EyeIcon,
  PencilIcon,
  TrashIcon,
  FunnelIcon
} from '@heroicons/react/24/outline'

const AdminDashboard = () => {
  const dispatch = useDispatch()
  const navigate = useNavigate()
  const { data, loading, error } = useSelector(state => state.dashboard)
  const [activeTab, setActiveTab] = useState('overview')

  useEffect(() => {
    dispatch(fetchAdminDashboard())
  }, [dispatch])

  if (loading) {
    return (
      <Layout>
        <div className="flex justify-center items-center h-64">
          <Loader size="lg" />
        </div>
      </Layout>
    )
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
    )
  }

  const adminData = data?.admin || {}
  
  // 6 KPI Cards
  const stats = [
    {
      title: 'Total Users',
      value: adminData.totalUsers || 0,
      change: 12,
      trend: 'up',
      icon: UserGroupIcon,
      iconColor: 'blue',
      description: `${adminData.activeUsers || 0} active`,
      subtitle: `${adminData.activeUsersToday || 0} logged in today`
    },
    {
      title: 'Total Leads',
      value: adminData.totalLeads || 0,
      change: 8,
      trend: 'up',
      icon: UserGroupIcon,
      iconColor: 'green',
      description: `${adminData.convertedLeads || 0} converted`
    },
    {
      title: 'Open Tickets',
      value: adminData.openTickets || 0,
      change: 5,
      trend: 'up',
      icon: TicketIcon,
      iconColor: 'red',
      description: `${adminData.inProgressTickets || 0} in progress`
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
      formatValue: (val) => typeof val === 'string' ? val : `$${val.toLocaleString()}`
    },
    {
      title: 'Daily WhatsApp',
      value: adminData.dailyWhatsAppMessages || 0,
      change: 23,
      trend: 'up',
      icon: ChatBubbleLeftRightIcon,
      iconColor: 'teal',
      description: 'Messages sent today'
    },
    {
      title: 'Total Deals',
      value: adminData.totalDeals || 0,
      change: -2,
      trend: 'down',
      icon: BriefcaseIcon,
      iconColor: 'yellow',
      description: `${adminData.wonDeals || 0} won, ${adminData.lostDeals || 0} lost`
    }
  ]

  // Module Cards for CRUD Operations
  const modules = [
    {
      id: 'leads',
      title: 'Leads',
      description: 'Manage and track potential customers',
      icon: FunnelIcon,
      color: 'green',
      count: adminData.totalLeads || 0,
      href: '/leads',
      actions: [
        { label: 'View All', href: '/leads', icon: EyeIcon },
        { label: 'Create New', href: '/leads?action=create', icon: PlusIcon },
        { label: 'Manage', href: '/leads', icon: ListBulletIcon }
      ]
    },
    {
      id: 'deals',
      title: 'Deals',
      description: 'Track sales opportunities and pipeline',
      icon: BriefcaseIcon,
      color: 'blue',
      count: adminData.totalDeals || 0,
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
      count: adminData.totalContacts || 0,
      href: '/contacts',
      actions: [
        { label: 'View All', href: '/contacts', icon: EyeIcon },
        { label: 'Create New', href: '/contacts?action=create', icon: PlusIcon },
        { label: 'Import', href: '/contacts?action=import', icon: DocumentArrowDownIcon }
      ]
    },
    {
      id: 'tickets',
      title: 'Tickets',
      description: 'Customer support and issue tracking',
      icon: TicketIcon,
      color: 'red',
      count: adminData.openTickets || 0,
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
      count: adminData.totalTasks || 0,
      href: '/tasks',
      actions: [
        { label: 'View All', href: '/tasks', icon: EyeIcon },
        { label: 'Create New', href: '/tasks?action=create', icon: PlusIcon },
        { label: 'My Tasks', href: '/tasks?filter=my', icon: UserIcon }
      ]
    },
    {
      id: 'whatsapp',
      title: 'WhatsApp',
      description: 'WhatsApp messaging and automation',
      icon: ChatBubbleLeftRightIcon,
      color: 'teal',
      count: adminData.dailyWhatsAppMessages || 0,
      href: '/whatsapp',
      actions: [
        { label: 'Inbox', href: '/whatsapp', icon: ChatBubbleLeftRightIcon },
        { label: 'Templates', href: '/whatsapp/templates', icon: ListBulletIcon },
        { label: 'Broadcasts', href: '/whatsapp/broadcasts', icon: QueueListIcon }
      ],
      highlight: true
    },
    {
      id: 'users',
      title: 'Users',
      description: 'User management and permissions',
      icon: UserGroupIcon,
      color: 'indigo',
      count: adminData.totalUsers || 0,
      href: '/admin/users',
      actions: [
        { label: 'View All', href: '/admin/users', icon: EyeIcon },
        { label: 'Create New', href: '/admin/users?action=create', icon: PlusIcon },
        { label: 'Roles', href: '/admin/roles', icon: ShieldCheckIcon }
      ]
    },
    {
      id: 'reports',
      title: 'Reports',
      description: 'Analytics and business intelligence',
      icon: ChartBarIcon,
      color: 'yellow',
      count: null,
      href: '/reports',
      actions: [
        { label: 'View Reports', href: '/reports', icon: ChartBarIcon },
        { label: 'Export Data', href: '/reports/export', icon: DocumentArrowDownIcon },
        { label: 'Analytics', href: '/reports/analytics', icon: ChartBarIcon }
      ]
    }
  ]

  // Mock recent items data
  const recentLeads = [
    { id: 1, name: 'John Smith', company: 'Acme Corp', status: 'New', value: '$50,000', date: '2 hours ago' },
    { id: 2, name: 'Sarah Johnson', company: 'Tech Solutions', status: 'Contacted', value: '$75,000', date: '5 hours ago' },
    { id: 3, name: 'Mike Davis', company: 'Global Inc', status: 'Qualified', value: '$100,000', date: '1 day ago' }
  ]

  const recentDeals = [
    { id: 1, name: 'Enterprise Deal', company: 'Acme Corp', stage: 'Negotiation', value: '$250,000', probability: '75%' },
    { id: 2, name: 'SMB Package', company: 'Tech Solutions', stage: 'Proposal', value: '$50,000', probability: '60%' },
    { id: 3, name: 'Enterprise Plus', company: 'Global Inc', stage: 'Qualification', value: '$500,000', probability: '40%' }
  ]

  const recentContacts = [
    { id: 1, name: 'John Smith', email: 'john@acme.com', phone: '+1 555-0123', type: 'Customer' },
    { id: 2, name: 'Sarah Johnson', email: 'sarah@tech.com', phone: '+1 555-0124', type: 'Partner' },
    { id: 3, name: 'Mike Davis', email: 'mike@global.com', phone: '+1 555-0125', type: 'Lead' }
  ]

  const recentTickets = [
    { id: 1, subject: 'Login Issue', requester: 'John Smith', priority: 'High', status: 'Open', date: '1 hour ago' },
    { id: 2, subject: 'Feature Request', requester: 'Sarah Johnson', priority: 'Medium', status: 'In Progress', date: '3 hours ago' },
    { id: 3, subject: 'Billing Question', requester: 'Mike Davis', priority: 'Low', status: 'Resolved', date: '1 day ago' }
  ]

  return (
    <Layout>
      <div className="px-4 md:px-6 py-6 bg-gray-50 dark:bg-gray-900 min-h-screen">
        {/* Header */}
        <div className="mb-6 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
          <div>
          <h1 className="text-3xl font-bold text-gray-900 dark:text-white">Admin Dashboard</h1>
          <p className="mt-2 text-sm text-gray-600 dark:text-gray-400">
              Complete control center for your CRM system
            </p>
          </div>
          <div className="flex flex-wrap gap-2">
            <button
              onClick={() => navigate('/admin/users')}
              className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-lg text-sm font-medium transition-colors flex items-center gap-2"
            >
              <UserGroupIcon className="w-4 h-4" />
              Users
            </button>
            <button
              onClick={() => navigate('/whatsapp')}
              className="px-4 py-2 bg-teal-600 hover:bg-teal-700 text-white rounded-lg text-sm font-medium transition-colors flex items-center gap-2"
            >
              <ChatBubbleLeftRightIcon className="w-4 h-4" />
              WhatsApp
            </button>
            <button
              onClick={() => navigate('/reports')}
              className="px-4 py-2 bg-green-600 hover:bg-green-700 text-white rounded-lg text-sm font-medium transition-colors flex items-center gap-2"
            >
              <ChartBarIcon className="w-4 h-4" />
              Reports
            </button>
            <button
              onClick={() => navigate('/admin/settings')}
              className="px-4 py-2 bg-gray-600 hover:bg-gray-700 text-white rounded-lg text-sm font-medium transition-colors flex items-center gap-2"
            >
              <Cog6ToothIcon className="w-4 h-4" />
              Settings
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
            <h2 className="text-2xl font-bold text-gray-900 dark:text-white">Modules & Operations</h2>
            <p className="text-sm text-gray-600 dark:text-gray-400">Quick access to all CRM modules</p>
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
                        e.stopPropagation()
                        navigate(action.href)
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
                className="w-full px-3 py-2 bg-green-600 hover:bg-green-700 text-white rounded-lg text-sm font-medium transition-colors flex items-center justify-center gap-2"
              >
                <PlusIcon className="w-4 h-4" />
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
                className="w-full px-3 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-lg text-sm font-medium transition-colors flex items-center justify-center gap-2"
              >
                <PlusIcon className="w-4 h-4" />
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
              <p className="text-sm text-gray-600 dark:text-gray-400 mb-3">Add a new contact to your database</p>
              <button
                onClick={() => navigate('/contacts?action=create')}
                className="w-full px-3 py-2 bg-purple-600 hover:bg-purple-700 text-white rounded-lg text-sm font-medium transition-colors flex items-center justify-center gap-2"
              >
                <PlusIcon className="w-4 h-4" />
                Create Contact
              </button>
            </div>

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
                className="w-full px-3 py-2 bg-red-600 hover:bg-red-700 text-white rounded-lg text-sm font-medium transition-colors flex items-center justify-center gap-2"
              >
                <PlusIcon className="w-4 h-4" />
                Create Ticket
              </button>
            </div>
          </div>

          {/* Additional Quick Actions */}
          <div className="mt-6 grid grid-cols-1 md:grid-cols-3 gap-4">
            <button
              onClick={() => navigate('/tasks?action=create')}
              className="flex items-center gap-3 p-4 border border-gray-200 dark:border-gray-700 rounded-lg hover:bg-gray-50 dark:hover:bg-gray-700/50 transition-colors"
            >
              <div className="p-2 bg-orange-100 dark:bg-orange-900/30 rounded-lg">
                <ListBulletIcon className="w-5 h-5 text-orange-600 dark:text-orange-400" />
              </div>
              <div className="text-left">
                <p className="font-medium text-gray-900 dark:text-white">Create Task</p>
                <p className="text-xs text-gray-600 dark:text-gray-400">Add a new task</p>
              </div>
            </button>
            <button
              onClick={() => navigate('/admin/users?action=create')}
              className="flex items-center gap-3 p-4 border border-gray-200 dark:border-gray-700 rounded-lg hover:bg-gray-50 dark:hover:bg-gray-700/50 transition-colors"
            >
              <div className="p-2 bg-indigo-100 dark:bg-indigo-900/30 rounded-lg">
                <UserGroupIcon className="w-5 h-5 text-indigo-600 dark:text-indigo-400" />
              </div>
              <div className="text-left">
                <p className="font-medium text-gray-900 dark:text-white">Create User</p>
                <p className="text-xs text-gray-600 dark:text-gray-400">Add a new user account</p>
              </div>
            </button>
            <button
              onClick={() => navigate('/whatsapp/templates?action=create')}
              className="flex items-center gap-3 p-4 border border-gray-200 dark:border-gray-700 rounded-lg hover:bg-gray-50 dark:hover:bg-gray-700/50 transition-colors"
            >
              <div className="p-2 bg-teal-100 dark:bg-teal-900/30 rounded-lg">
                <ChatBubbleLeftRightIcon className="w-5 h-5 text-teal-600 dark:text-teal-400" />
              </div>
              <div className="text-left">
                <p className="font-medium text-gray-900 dark:text-white">Create Template</p>
                <p className="text-xs text-gray-600 dark:text-gray-400">Add WhatsApp template</p>
              </div>
            </button>
          </div>
        </div>

        {/* Recent Items & System Status Grid */}
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-8">
          {/* Recent Leads */}
          <div className="bg-white dark:bg-gray-800 rounded-xl shadow-sm border border-gray-200 dark:border-gray-700 p-6">
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-lg font-semibold text-gray-900 dark:text-white flex items-center gap-2">
                <FunnelIcon className="w-5 h-5 text-green-600 dark:text-green-400" />
                Recent Leads
              </h3>
              <button
                onClick={() => navigate('/leads')}
                className="text-sm text-blue-600 dark:text-blue-400 hover:underline"
              >
                View All
              </button>
            </div>
            <div className="space-y-3">
              {recentLeads.map((lead) => (
                <div
                  key={lead.id}
                  onClick={() => navigate(`/leads/${lead.id}`)}
                  className="p-3 rounded-lg border border-gray-200 dark:border-gray-700 hover:bg-gray-50 dark:hover:bg-gray-700/50 cursor-pointer transition-colors"
                >
                  <div className="flex items-start justify-between">
                    <div className="flex-1">
                      <p className="font-medium text-gray-900 dark:text-white">{lead.name}</p>
                      <p className="text-sm text-gray-600 dark:text-gray-400">{lead.company}</p>
                    </div>
                    <span className={`px-2 py-1 rounded text-xs font-medium ${
                      lead.status === 'New' ? 'bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-400' :
                      lead.status === 'Contacted' ? 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400' :
                      'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400'
                    }`}>
                      {lead.status}
                    </span>
                  </div>
                  <div className="flex items-center justify-between mt-2">
                    <span className="text-sm font-semibold text-gray-900 dark:text-white">{lead.value}</span>
                    <span className="text-xs text-gray-500 dark:text-gray-400">{lead.date}</span>
                  </div>
                </div>
              ))}
            </div>
            <button
              onClick={() => navigate('/leads?action=create')}
              className="w-full mt-4 px-4 py-2 bg-green-600 hover:bg-green-700 text-white rounded-lg text-sm font-medium transition-colors flex items-center justify-center gap-2"
            >
              <PlusIcon className="w-4 h-4" />
              Create New Lead
            </button>
          </div>

          {/* Recent Deals */}
          <div className="bg-white dark:bg-gray-800 rounded-xl shadow-sm border border-gray-200 dark:border-gray-700 p-6">
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-lg font-semibold text-gray-900 dark:text-white flex items-center gap-2">
                <BriefcaseIcon className="w-5 h-5 text-blue-600 dark:text-blue-400" />
                Recent Deals
              </h3>
              <button
                onClick={() => navigate('/deals')}
                className="text-sm text-blue-600 dark:text-blue-400 hover:underline"
              >
                View All
              </button>
            </div>
            <div className="space-y-3">
              {recentDeals.map((deal) => (
                <div
                  key={deal.id}
                  onClick={() => navigate(`/deals/${deal.id}`)}
                  className="p-3 rounded-lg border border-gray-200 dark:border-gray-700 hover:bg-gray-50 dark:hover:bg-gray-700/50 cursor-pointer transition-colors"
                >
                  <div className="flex items-start justify-between">
                    <div className="flex-1">
                      <p className="font-medium text-gray-900 dark:text-white">{deal.name}</p>
                      <p className="text-sm text-gray-600 dark:text-gray-400">{deal.company}</p>
                    </div>
                    <span className="px-2 py-1 rounded text-xs font-medium bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-400">
                      {deal.stage}
                    </span>
                  </div>
                  <div className="flex items-center justify-between mt-2">
                    <div>
                      <span className="text-sm font-semibold text-gray-900 dark:text-white">{deal.value}</span>
                      <span className="text-xs text-gray-500 dark:text-gray-400 ml-2">({deal.probability})</span>
                    </div>
                  </div>
                  </div>
              ))}
            </div>
            <button
              onClick={() => navigate('/deals?action=create')}
              className="w-full mt-4 px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-lg text-sm font-medium transition-colors flex items-center justify-center gap-2"
            >
              <PlusIcon className="w-4 h-4" />
              Create New Deal
            </button>
          </div>

          {/* System Health & WhatsApp Status */}
          <div className="space-y-6">
            {/* System Health */}
            <div className="bg-white dark:bg-gray-800 rounded-xl shadow-sm border border-gray-200 dark:border-gray-700 p-6">
              <h3 className="text-lg font-semibold text-gray-900 dark:text-white flex items-center gap-2 mb-4">
                <ServerIcon className="w-5 h-5 text-blue-600 dark:text-blue-400" />
                System Health
              </h3>
              <div className="space-y-3">
                {adminData.systemHealth ? Object.entries(adminData.systemHealth).map(([service, healthData]) => {
                  // Handle both object format {status, component, lastChecked} and string format
                  const status = typeof healthData === 'object' && healthData !== null 
                    ? (healthData.status || healthData) 
                    : healthData;
                  const statusString = typeof status === 'string' ? status : 'unknown';
                  
                  return (
                    <div key={service} className="flex items-center justify-between p-3 bg-gray-50 dark:bg-gray-700/50 rounded-lg">
                      <div className="flex items-center gap-3">
                        {statusString === 'operational' ? (
                          <CheckCircleIcon className="w-5 h-5 text-green-600 dark:text-green-400" />
                        ) : (
                          <ExclamationTriangleIcon className="w-5 h-5 text-yellow-600 dark:text-yellow-400" />
                        )}
                        <span className="text-sm font-medium text-gray-900 dark:text-white capitalize">{service}</span>
                      </div>
                      <span className={`text-sm font-medium ${
                        statusString === 'operational' 
                          ? 'text-green-600 dark:text-green-400' 
                          : 'text-yellow-600 dark:text-yellow-400'
                      }`}>
                        {statusString}
                      </span>
                    </div>
                  );
                }) : (
                  <div className="text-sm text-gray-500 dark:text-gray-400">No system health data available</div>
                )}
          </div>
        </div>

            {/* WhatsApp Quick Access */}
            <div className="bg-gradient-to-br from-teal-50 to-teal-100 dark:from-teal-900/20 dark:to-teal-800/20 rounded-xl shadow-sm border-2 border-teal-200 dark:border-teal-700 p-6">
              <h3 className="text-lg font-semibold text-gray-900 dark:text-white flex items-center gap-2 mb-4">
                <ChatBubbleLeftRightIcon className="w-5 h-5 text-teal-600 dark:text-teal-400" />
                WhatsApp Integration
              </h3>
              <div className="space-y-3 mb-4">
                <div className="flex items-center justify-between p-3 bg-white dark:bg-gray-800 rounded-lg">
                  <span className="text-sm text-gray-700 dark:text-gray-300">Messages Today</span>
                  <span className="text-lg font-bold text-teal-600 dark:text-teal-400">{adminData.dailyWhatsAppMessages || 0}</span>
                </div>
                <div className="flex items-center justify-between p-3 bg-white dark:bg-gray-800 rounded-lg">
                  <span className="text-sm text-gray-700 dark:text-gray-300">In Queue</span>
                  <span className="text-lg font-bold text-gray-900 dark:text-white">{adminData.whatsappQueue?.messagesInQueue || 0}</span>
                </div>
              </div>
              <button
                onClick={() => navigate('/whatsapp')}
                className="w-full px-4 py-2 bg-teal-600 hover:bg-teal-700 text-white rounded-lg text-sm font-medium transition-colors flex items-center justify-center gap-2"
              >
                <ChatBubbleLeftRightIcon className="w-4 h-4" />
                Open WhatsApp Inbox
              </button>
            </div>
          </div>
        </div>

        {/* Recent Contacts & Tickets */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-8">
          {/* Recent Contacts */}
          <div className="bg-white dark:bg-gray-800 rounded-xl shadow-sm border border-gray-200 dark:border-gray-700 p-6">
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-lg font-semibold text-gray-900 dark:text-white flex items-center gap-2">
                <UserIcon className="w-5 h-5 text-purple-600 dark:text-purple-400" />
                Recent Contacts
              </h3>
              <button
                onClick={() => navigate('/contacts')}
                className="text-sm text-blue-600 dark:text-blue-400 hover:underline"
              >
                View All
              </button>
        </div>
            <div className="space-y-3">
              {recentContacts.map((contact) => (
                <div
                  key={contact.id}
                  onClick={() => navigate(`/contacts/${contact.id}`)}
                  className="p-3 rounded-lg border border-gray-200 dark:border-gray-700 hover:bg-gray-50 dark:hover:bg-gray-700/50 cursor-pointer transition-colors"
                >
                  <div className="flex items-center justify-between">
                    <div className="flex-1">
                      <p className="font-medium text-gray-900 dark:text-white">{contact.name}</p>
                      <div className="flex items-center gap-3 mt-1">
                        <span className="text-xs text-gray-600 dark:text-gray-400 flex items-center gap-1">
                          <EnvelopeIcon className="w-3 h-3" />
                          {contact.email}
                        </span>
                        <span className="text-xs text-gray-600 dark:text-gray-400 flex items-center gap-1">
                          <PhoneIcon className="w-3 h-3" />
                          {contact.phone}
                        </span>
                      </div>
                    </div>
                    <span className="px-2 py-1 rounded text-xs font-medium bg-purple-100 text-purple-800 dark:bg-purple-900/30 dark:text-purple-400">
                      {contact.type}
                    </span>
                  </div>
                </div>
              ))}
            </div>
            <button
              onClick={() => navigate('/contacts?action=create')}
              className="w-full mt-4 px-4 py-2 bg-purple-600 hover:bg-purple-700 text-white rounded-lg text-sm font-medium transition-colors flex items-center justify-center gap-2"
            >
              <PlusIcon className="w-4 h-4" />
              Create New Contact
            </button>
          </div>

          {/* Recent Tickets */}
          <div className="bg-white dark:bg-gray-800 rounded-xl shadow-sm border border-gray-200 dark:border-gray-700 p-6">
            <div className="flex items-center justify-between mb-4">
              <h3 className="text-lg font-semibold text-gray-900 dark:text-white flex items-center gap-2">
                <TicketIcon className="w-5 h-5 text-red-600 dark:text-red-400" />
                Recent Tickets
              </h3>
              <button
                onClick={() => navigate('/tickets')}
                className="text-sm text-blue-600 dark:text-blue-400 hover:underline"
              >
                View All
              </button>
            </div>
            <div className="space-y-3">
              {recentTickets.map((ticket) => (
                <div
                  key={ticket.id}
                  onClick={() => navigate(`/tickets/${ticket.id}`)}
                  className="p-3 rounded-lg border border-gray-200 dark:border-gray-700 hover:bg-gray-50 dark:hover:bg-gray-700/50 cursor-pointer transition-colors"
                >
                  <div className="flex items-start justify-between">
                    <div className="flex-1">
                      <p className="font-medium text-gray-900 dark:text-white">{ticket.subject}</p>
                      <p className="text-sm text-gray-600 dark:text-gray-400 mt-1">{ticket.requester}</p>
                    </div>
                    <div className="flex flex-col items-end gap-2">
                      <span className={`px-2 py-1 rounded text-xs font-medium ${
                        ticket.priority === 'High' ? 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400' :
                        ticket.priority === 'Medium' ? 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400' :
                        'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400'
                      }`}>
                        {ticket.priority}
                      </span>
                      <span className={`px-2 py-1 rounded text-xs font-medium ${
                        ticket.status === 'Open' ? 'bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-400' :
                        ticket.status === 'In Progress' ? 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400' :
                        'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400'
                      }`}>
                        {ticket.status}
                      </span>
                    </div>
                  </div>
                  <p className="text-xs text-gray-500 dark:text-gray-400 mt-2">{ticket.date}</p>
                </div>
              ))}
              </div>
            <button
              onClick={() => navigate('/tickets?action=create')}
              className="w-full mt-4 px-4 py-2 bg-red-600 hover:bg-red-700 text-white rounded-lg text-sm font-medium transition-colors flex items-center justify-center gap-2"
            >
              <PlusIcon className="w-4 h-4" />
              Create New Ticket
            </button>
          </div>
        </div>
      </div>
    </Layout>
  )
}

export default AdminDashboard
