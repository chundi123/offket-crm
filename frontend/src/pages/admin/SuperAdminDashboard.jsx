import React, { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { fetchAdminDashboard } from '../../store/slices/dashboardSlice';
import Layout from '../../components/layout/Layout';
import KPICard from '../../components/dashboard/KPICard';
import AIInsights from '../../components/dashboard/AIInsights';
import {
  BarChartComponent,
  LineChartComponent,
  PieChartComponent,
  AreaChartComponent,
  MultiLineChart,
  StackedBarChart,
} from '../../components/ui/Chart/Chart';
import Loader from '../../components/ui/Loader';
import {
  BuildingOfficeIcon,
  UserGroupIcon,
  ArrowsRightLeftIcon,
  CurrencyDollarIcon,
  ServerIcon,
  ShieldCheckIcon,
  ChartBarIcon,
  ClockIcon,
} from '@heroicons/react/24/outline';

const SuperAdminDashboard = () => {
  const dispatch = useDispatch();
  const { data, loading, error } = useSelector((state) => state.dashboard);
  const [aiInsights, setAiInsights] = useState([]);

  useEffect(() => {
    dispatch(fetchAdminDashboard());
    // Simulate AI insights generation
    generateAIInsights();
  }, [dispatch]);

  const generateAIInsights = () => {
    // In production, this would come from an AI service
    const insights = [
      {
        type: 'success',
        title: 'System Health Excellent',
        message:
          'All system components are operating at optimal levels. Uptime is at 99.9% for the past 30 days.',
        metrics: ['99.9% Uptime', '0 Critical Issues'],
      },
      {
        type: 'info',
        title: 'User Growth Trend',
        message:
          'User registrations have increased by 15% this month. Consider scaling infrastructure to handle the growth.',
        action: 'View Growth Report',
        metrics: ['+15% Growth', '1,234 New Users'],
      },
      {
        type: 'warning',
        title: 'License Utilization',
        message:
          '85% of available licenses are in use. Consider reviewing license allocation or purchasing additional licenses.',
        action: 'Manage Licenses',
        metrics: ['85% Used', '150 Available'],
      },
      {
        type: 'info',
        title: 'Revenue Optimization',
        message:
          'Revenue has grown 12% quarter-over-quarter. Top-performing organizations are on Enterprise plans.',
        action: 'View Revenue Report',
        metrics: ['+12% QoQ', '$2.4M Revenue'],
      },
    ];
    setAiInsights(insights);
  };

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

  // Mock data for demonstration
  const mockData = {
    organizationsCount: 245,
    usersCount: 12450,
    licensesCount: 15000,
    revenue: 2400000,
    activeServices: 8,
    systemUptime: 99.9,
  };

  const kpis = [
    {
      title: 'Total Organizations',
      value: data.admin?.organizationsCount || mockData.organizationsCount,
      change: 5,
      trend: 'up',
      icon: BuildingOfficeIcon,
      iconColor: 'blue',
      description: 'Active organizations',
    },
    {
      title: 'Total Users',
      value: data.admin?.usersCount || mockData.usersCount,
      change: 12,
      trend: 'up',
      icon: UserGroupIcon,
      iconColor: 'green',
      description: 'Registered users',
    },
    {
      title: 'Active Licenses',
      value: data.admin?.licensesCount || mockData.licensesCount,
      change: 8,
      trend: 'up',
      icon: ArrowsRightLeftIcon,
      iconColor: 'purple',
      description: 'Licenses in use',
    },
    {
      title: 'System Revenue',
      value: data.admin?.revenue || mockData.revenue,
      change: 15,
      trend: 'up',
      icon: CurrencyDollarIcon,
      iconColor: 'yellow',
      formatValue: (val) => `$${(val / 1000000).toFixed(2)}M`,
      description: 'Total revenue',
    },
    {
      title: 'Active Services',
      value: data.admin?.activeServices || mockData.activeServices,
      change: 0,
      trend: 'neutral',
      icon: ServerIcon,
      iconColor: 'indigo',
      description: 'Microservices running',
    },
    {
      title: 'System Uptime',
      value: data.admin?.systemUptime || mockData.systemUptime,
      change: 0.1,
      trend: 'up',
      icon: ShieldCheckIcon,
      iconColor: 'green',
      formatValue: (val) => `${val}%`,
      description: 'Last 30 days',
    },
  ];

  // Chart data
  const monthlyGrowthData = [
    { name: 'Jan', users: 1000, revenue: 200000 },
    { name: 'Feb', users: 1200, revenue: 240000 },
    { name: 'Mar', users: 1400, revenue: 280000 },
    { name: 'Apr', users: 1600, revenue: 320000 },
    { name: 'May', users: 1800, revenue: 360000 },
    { name: 'Jun', users: 2000, revenue: 400000 },
  ];

  const userDistributionData = [
    { name: 'Enterprise', value: 45 },
    { name: 'Professional', value: 30 },
    { name: 'Standard', value: 20 },
    { name: 'Basic', value: 5 },
  ];

  const licenseUsageData = [
    { name: 'Week 1', used: 12000, available: 3000 },
    { name: 'Week 2', used: 12500, available: 2500 },
    { name: 'Week 3', used: 12800, available: 2200 },
    { name: 'Week 4', used: 13000, available: 2000 },
  ];

  const revenueGrowthData = [
    { name: 'Q1', amount: 1800000 },
    { name: 'Q2', amount: 2100000 },
    { name: 'Q3', amount: 2300000 },
    { name: 'Q4', amount: 2400000 },
  ];

  return (
    <Layout>
      <div className="px-4 md:px-6 py-6">
        <div className="mb-6">
          <h1 className="text-2xl font-bold text-gray-900 dark:text-white">
            Super Admin Dashboard
          </h1>
          <p className="mt-1 text-sm text-gray-600 dark:text-gray-400">
            Complete system overview and performance metrics
          </p>
        </div>

        {/* KPI Cards */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 mb-8">
          {kpis.map((kpi, index) => (
            <KPICard key={index} {...kpi} />
          ))}
        </div>

        {/* Charts Section */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-8">
          {/* Monthly Growth - Multi-line Chart */}
          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">
              Monthly Growth Trend
            </h3>
            <MultiLineChart
              data={monthlyGrowthData}
              lines={[
                { dataKey: 'users', name: 'Users', stroke: '#3b82f6' },
                { dataKey: 'revenue', name: 'Revenue ($)', stroke: '#10b981' },
              ]}
              xAxisKey="name"
              height={300}
            />
          </div>

          {/* User Distribution - Pie Chart */}
          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">
              User Distribution by Plan
            </h3>
            <PieChartComponent
              data={userDistributionData}
              dataKey="value"
              nameKey="name"
              height={300}
            />
          </div>

          {/* License Usage - Stacked Bar Chart */}
          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">
              License Utilization
            </h3>
            <StackedBarChart
              data={licenseUsageData}
              bars={[
                { dataKey: 'used', name: 'Used', fill: '#3b82f6' },
                { dataKey: 'available', name: 'Available', fill: '#e5e7eb' },
              ]}
              xAxisKey="name"
              height={300}
            />
          </div>

          {/* Revenue Growth - Area Chart */}
          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">
              Quarterly Revenue Growth
            </h3>
            <AreaChartComponent
              data={revenueGrowthData}
              dataKey="amount"
              xAxisKey="name"
              fillColor="#10b981"
              height={300}
            />
          </div>
        </div>

        {/* AI Insights */}
        <div className="mb-8">
          <AIInsights insights={aiInsights} />
        </div>

        {/* Additional Data Tables */}
        <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700">
            <div className="px-4 py-5 sm:px-6 border-b border-gray-200 dark:border-gray-700">
              <h3 className="text-lg font-medium text-gray-900 dark:text-white">
                Recent Organizations
              </h3>
            </div>
            <div className="border-t border-gray-200 dark:border-gray-700">
              <ul className="divide-y divide-gray-200 dark:divide-gray-700">
                {data.admin?.recentOrganizations?.map((org, index) => (
                  <li
                    key={index}
                    className="px-4 py-4 sm:px-6 hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors"
                  >
                    <div className="flex items-center justify-between">
                      <div>
                        <h4 className="text-sm font-medium text-gray-900 dark:text-white">
                          {org.name}
                        </h4>
                        <p className="text-sm text-gray-500 dark:text-gray-400">
                          {org.plan} Plan
                        </p>
                      </div>
                      <div className="text-right">
                        <p className="text-sm font-medium text-gray-900 dark:text-white">
                          {org.users} users
                        </p>
                        <p className="text-sm text-gray-500 dark:text-gray-400">
                          Created {org.createdAt}
                        </p>
                      </div>
                    </div>
                  </li>
                )) || (
                  <li className="px-4 py-4 sm:px-6 text-center text-gray-500 dark:text-gray-400">
                    No organizations found
                  </li>
                )}
              </ul>
            </div>
          </div>

          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700">
            <div className="px-4 py-5 sm:px-6 border-b border-gray-200 dark:border-gray-700">
              <h3 className="text-lg font-medium text-gray-900 dark:text-white">
                System Health
              </h3>
            </div>
            <div className="border-t border-gray-200 dark:border-gray-700">
              <ul className="divide-y divide-gray-200 dark:divide-gray-700">
                {data.admin?.systemHealth?.map((item, index) => (
                  <li key={index} className="px-4 py-4 sm:px-6">
                    <div className="flex items-center justify-between">
                      <div>
                        <h4 className="text-sm font-medium text-gray-900 dark:text-white">
                          {item.component}
                        </h4>
                      </div>
                      <div className="text-right">
                        <span
                          className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${
                            item.status === 'Operational'
                              ? 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400'
                              : item.status === 'Degraded'
                              ? 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400'
                              : 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400'
                          }`}
                        >
                          {item.status}
                        </span>
                      </div>
                    </div>
                    <div className="mt-2 flex items-center text-sm text-gray-500 dark:text-gray-400">
                      <ClockIcon className="h-4 w-4 mr-1" />
                      <span>Last checked: {item.lastChecked}</span>
                    </div>
                  </li>
                )) || (
                  <li className="px-4 py-4 sm:px-6 text-center text-gray-500 dark:text-gray-400">
                    No health data available
                  </li>
                )}
              </ul>
            </div>
          </div>
        </div>
      </div>
    </Layout>
  );
};

export default SuperAdminDashboard;
