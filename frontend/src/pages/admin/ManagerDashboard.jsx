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
  UserGroupIcon,
  BriefcaseIcon,
  CurrencyDollarIcon,
  ChartBarIcon,
  UserIcon,
  UsersIcon,
  ClockIcon,
  CheckCircleIcon,
} from '@heroicons/react/24/outline';

const ManagerDashboard = () => {
  const dispatch = useDispatch();
  const { data, loading, error } = useSelector((state) => state.dashboard);
  const [aiInsights, setAiInsights] = useState([]);

  useEffect(() => {
    dispatch(fetchAdminDashboard());
    generateAIInsights();
  }, [dispatch]);

  const generateAIInsights = () => {
    const insights = [
      {
        type: 'success',
        title: 'Team Performance Above Target',
        message:
          'Your team is performing 12% above the target this quarter. All team members are meeting their goals.',
        metrics: ['+12% Performance', '100% Goal Achievement'],
      },
      {
        type: 'info',
        title: 'Resource Allocation Optimization',
        message:
          'Project Alpha is consuming 40% of resources but only contributing 25% to revenue. Consider reallocating resources.',
        action: 'Review Resource Allocation',
        metrics: ['40% Resources', '25% Revenue'],
      },
      {
        type: 'warning',
        title: 'Project Deadline Risk',
        message:
          '3 projects are at risk of missing deadlines. Consider adding resources or adjusting scope.',
        action: 'View At-Risk Projects',
        metrics: ['3 Projects', 'Deadline Risk'],
      },
      {
        type: 'info',
        title: 'Top Performer Recognition',
        message:
          'Sarah Johnson has exceeded targets by 35% this month. Consider recognizing her achievement.',
        action: 'View Performance Details',
        metrics: ['+35% Above Target', 'Top Performer'],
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

  // Mock data
  const mockData = {
    teamMembers: 12,
    activeProjects: 8,
    performanceScore: 87,
    budgetUsed: 450000,
    totalBudget: 600000,
    completedProjects: 5,
    onTimeDelivery: 92,
  };

  const kpis = [
    {
      title: 'Team Members',
      value: data.manager?.teamMembers || mockData.teamMembers,
      change: 3,
      trend: 'up',
      icon: UsersIcon,
      iconColor: 'blue',
      description: 'Active team size',
    },
    {
      title: 'Active Projects',
      value: data.manager?.activeProjects || mockData.activeProjects,
      change: 12,
      trend: 'up',
      icon: BriefcaseIcon,
      iconColor: 'green',
      description: 'In progress',
    },
    {
      title: 'Team Performance',
      value: data.manager?.performanceScore || mockData.performanceScore,
      change: 5,
      trend: 'up',
      icon: ChartBarIcon,
      iconColor: 'purple',
      formatValue: (val) => `${val}%`,
      description: 'Overall score',
    },
    {
      title: 'Budget Utilization',
      value: data.manager?.budgetUsed || mockData.budgetUsed,
      change: -2,
      trend: 'neutral',
      icon: CurrencyDollarIcon,
      iconColor: 'yellow',
      formatValue: (val) => `$${(val / 1000).toFixed(0)}K`,
      description: `of $${(mockData.totalBudget / 1000).toFixed(0)}K`,
    },
    {
      title: 'Completed Projects',
      value: data.manager?.completedProjects || mockData.completedProjects,
      change: 2,
      trend: 'up',
      icon: CheckCircleIcon,
      iconColor: 'green',
      description: 'This quarter',
    },
    {
      title: 'On-Time Delivery',
      value: data.manager?.onTimeDelivery || mockData.onTimeDelivery,
      change: 3,
      trend: 'up',
      icon: ClockIcon,
      iconColor: 'blue',
      formatValue: (val) => `${val}%`,
      description: 'Project delivery rate',
    },
  ];

  // Chart data
  const projectProgressData = [
    { name: 'Project Alpha', progress: 75 },
    { name: 'Project Beta', progress: 90 },
    { name: 'Project Gamma', progress: 45 },
    { name: 'Project Delta', progress: 60 },
    { name: 'Project Echo', progress: 85 },
  ];

  const resourceAllocationData = [
    { name: 'Development', value: 35 },
    { name: 'Design', value: 20 },
    { name: 'QA', value: 15 },
    { name: 'Management', value: 10 },
    { name: 'Other', value: 20 },
  ];

  const performanceTrendData = [
    { name: 'Jan', score: 78, target: 75 },
    { name: 'Feb', score: 82, target: 75 },
    { name: 'Mar', score: 85, target: 75 },
    { name: 'Apr', score: 87, target: 75 },
  ];

  const budgetUtilizationData = [
    { name: 'Q1', used: 380000, allocated: 400000 },
    { name: 'Q2', used: 420000, allocated: 400000 },
    { name: 'Q3', used: 450000, allocated: 400000 },
    { name: 'Q4', used: 450000, allocated: 400000 },
  ];

  const teamPerformanceData = [
    { name: 'Sarah J.', tasks: 45, completed: 42 },
    { name: 'Mike T.', tasks: 38, completed: 35 },
    { name: 'Emma L.', tasks: 42, completed: 40 },
    { name: 'John D.', tasks: 35, completed: 32 },
  ];

  return (
    <Layout>
      <div className="px-4 md:px-6 py-6">
        <div className="mb-6">
          <h1 className="text-2xl font-bold text-gray-900 dark:text-white">
            Manager Dashboard
          </h1>
          <p className="mt-1 text-sm text-gray-600 dark:text-gray-400">
            Overview of team performance and project metrics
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
          {/* Project Progress */}
          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">
              Project Progress
            </h3>
            <BarChartComponent
              data={projectProgressData}
              dataKey="progress"
              xAxisKey="name"
              fillColor="#3b82f6"
              height={300}
            />
          </div>

          {/* Resource Allocation */}
          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">
              Resource Allocation
            </h3>
            <PieChartComponent
              data={resourceAllocationData}
              dataKey="value"
              nameKey="name"
              height={300}
            />
          </div>

          {/* Performance Trend */}
          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">
              Performance Trend vs Target
            </h3>
            <MultiLineChart
              data={performanceTrendData}
              lines={[
                { dataKey: 'score', name: 'Actual', stroke: '#10b981' },
                { dataKey: 'target', name: 'Target', stroke: '#ef4444' },
              ]}
              xAxisKey="name"
              height={300}
            />
          </div>

          {/* Budget Utilization */}
          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">
              Budget Utilization
            </h3>
            <StackedBarChart
              data={budgetUtilizationData}
              bars={[
                { dataKey: 'used', name: 'Used', fill: '#3b82f6' },
                { dataKey: 'allocated', name: 'Allocated', fill: '#e5e7eb' },
              ]}
              xAxisKey="name"
              height={300}
            />
          </div>

          {/* Team Performance */}
          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6 lg:col-span-2">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">
              Team Member Performance
            </h3>
            <StackedBarChart
              data={teamPerformanceData}
              bars={[
                { dataKey: 'completed', name: 'Completed', fill: '#10b981' },
                { dataKey: 'tasks', name: 'Total Tasks', fill: '#e5e7eb' },
              ]}
              xAxisKey="name"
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
                Team Members
              </h3>
            </div>
            <div className="border-t border-gray-200 dark:border-gray-700">
              <ul className="divide-y divide-gray-200 dark:divide-gray-700">
                {data.manager?.team?.map((member, index) => (
                  <li
                    key={index}
                    className="px-4 py-4 sm:px-6 hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors"
                  >
                    <div className="flex items-center">
                      <div className="flex-shrink-0 h-10 w-10 rounded-full bg-blue-100 dark:bg-blue-900/30 flex items-center justify-center">
                        <UserIcon className="h-6 w-6 text-blue-600 dark:text-blue-400" />
                      </div>
                      <div className="ml-4 flex-1">
                        <h4 className="text-sm font-medium text-gray-900 dark:text-white">
                          {member.name}
                        </h4>
                        <p className="text-sm text-gray-500 dark:text-gray-400">
                          {member.role}
                        </p>
                      </div>
                      <div className="text-right">
                        <p className="text-sm font-medium text-gray-900 dark:text-white">
                          {member.tasksCompleted} tasks
                        </p>
                        <p className="text-sm text-gray-500 dark:text-gray-400">
                          {member.performance}% performance
                        </p>
                      </div>
                    </div>
                  </li>
                )) || (
                  <li className="px-4 py-4 sm:px-6 text-center text-gray-500 dark:text-gray-400">
                    No team members found
                  </li>
                )}
              </ul>
            </div>
          </div>

          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700">
            <div className="px-4 py-5 sm:px-6 border-b border-gray-200 dark:border-gray-700">
              <h3 className="text-lg font-medium text-gray-900 dark:text-white">
                Project Status
              </h3>
            </div>
            <div className="border-t border-gray-200 dark:border-gray-700">
              <ul className="divide-y divide-gray-200 dark:divide-gray-700">
                {data.manager?.projects?.map((project, index) => (
                  <li
                    key={index}
                    className="px-4 py-4 sm:px-6 hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors"
                  >
                    <div className="flex items-center justify-between">
                      <div>
                        <h4 className="text-sm font-medium text-gray-900 dark:text-white">
                          {project.name}
                        </h4>
                        <p className="text-sm text-gray-500 dark:text-gray-400">
                          {project.deadline}
                        </p>
                      </div>
                      <div className="text-right">
                        <span
                          className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${
                            project.status === 'On Track'
                              ? 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400'
                              : project.status === 'At Risk'
                              ? 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400'
                              : project.status === 'Delayed'
                              ? 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400'
                              : 'bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-400'
                          }`}
                        >
                          {project.status}
                        </span>
                      </div>
                    </div>
                    <div className="mt-2">
                      <div className="flex items-center justify-between text-sm text-gray-500 dark:text-gray-400">
                        <span>Progress</span>
                        <span>{project.progress}%</span>
                      </div>
                      <div className="mt-1 w-full bg-gray-200 dark:bg-gray-700 rounded-full h-2">
                        <div
                          className={`h-2 rounded-full ${
                            project.progress < 30
                              ? 'bg-red-500'
                              : project.progress < 70
                              ? 'bg-yellow-500'
                              : 'bg-green-500'
                          }`}
                          style={{ width: `${project.progress}%` }}
                        ></div>
                      </div>
                    </div>
                  </li>
                )) || (
                  <li className="px-4 py-4 sm:px-6 text-center text-gray-500 dark:text-gray-400">
                    No projects found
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

export default ManagerDashboard;
