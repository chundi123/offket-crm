import React, { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { fetchUserDashboard } from '../../store/slices/dashboardSlice';
import Layout from '../../components/layout/Layout';
import KPICard from '../../components/dashboard/KPICard';
import AIInsights from '../../components/dashboard/AIInsights';
import {
  BarChartComponent,
  LineChartComponent,
  PieChartComponent,
  AreaChartComponent,
  MultiLineChart,
} from '../../components/ui/Chart/Chart';
import Loader from '../../components/ui/Loader';
import {
  UserIcon,
  CalendarIcon,
  ClipboardDocumentCheckIcon,
  ChartBarIcon,
  ClockIcon,
  TrophyIcon,
  FireIcon,
  CheckCircleIcon,
} from '@heroicons/react/24/outline';

const PersonalDashboard = () => {
  const dispatch = useDispatch();
  const { data, loading, error } = useSelector((state) => state.dashboard);
  const { user } = useSelector((state) => state.auth);
  const [aiInsights, setAiInsights] = useState([]);

  useEffect(() => {
    dispatch(fetchUserDashboard());
    generateAIInsights();
  }, [dispatch]);

  const generateAIInsights = () => {
    const insights = [
      {
        type: 'success',
        title: 'Productivity Streak!',
        message:
          'You have completed tasks for 12 consecutive days. Keep up the momentum!',
        metrics: ['12 Days', '100% Completion'],
      },
      {
        type: 'info',
        title: 'Peak Productivity Hours',
        message:
          'You are most productive between 9 AM - 11 AM. Schedule important tasks during this time.',
        action: 'View Time Analysis',
        metrics: ['9-11 AM', 'Peak Hours'],
      },
      {
        type: 'warning',
        title: 'Upcoming Deadlines',
        message:
          '3 tasks are due in the next 2 days. Consider prioritizing these to avoid delays.',
        action: 'View Tasks',
        metrics: ['3 Tasks', '2 Days'],
      },
      {
        type: 'info',
        title: 'Task Completion Rate',
        message:
          'Your task completion rate is 15% higher than last month. Great improvement!',
        action: 'View Details',
        metrics: ['+15% Rate', 'Top Performer'],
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
    tasksCompleted: 45,
    meetingsScheduled: 12,
    productivityScore: 87,
    hoursLogged: 38,
    tasksInProgress: 8,
    streakDays: 12,
  };

  const kpis = [
    {
      title: 'Tasks Completed',
      value: data.personal?.tasksCompleted || mockData.tasksCompleted,
      change: data.personal?.tasksCompletedChange || 8,
      trend: 'up',
      icon: ClipboardDocumentCheckIcon,
      iconColor: 'blue',
      description: 'This month',
    },
    {
      title: 'Meetings Scheduled',
      value: data.personal?.meetingsScheduled || mockData.meetingsScheduled,
      change: data.personal?.meetingsChange || 3,
      trend: 'up',
      icon: CalendarIcon,
      iconColor: 'green',
      description: 'Upcoming',
    },
    {
      title: 'Productivity Score',
      value: data.personal?.productivityScore || mockData.productivityScore,
      change: data.personal?.productivityChange || 5,
      trend: 'up',
      icon: ChartBarIcon,
      iconColor: 'purple',
      formatValue: (val) => `${val}%`,
      description: 'Overall performance',
    },
    {
      title: 'Hours Logged',
      value: data.personal?.hoursLogged || mockData.hoursLogged,
      change: data.personal?.hoursChange || 4,
      trend: 'up',
      icon: ClockIcon,
      iconColor: 'yellow',
      description: 'This week',
    },
    {
      title: 'Tasks In Progress',
      value: data.personal?.tasksInProgress || mockData.tasksInProgress,
      change: -2,
      trend: 'down',
      icon: FireIcon,
      iconColor: 'orange',
      description: 'Active tasks',
    },
    {
      title: 'Streak Days',
      value: data.personal?.streakDays || mockData.streakDays,
      change: 2,
      trend: 'up',
      icon: TrophyIcon,
      iconColor: 'yellow',
      description: 'Consecutive days',
    },
  ];

  // Chart data
  const weeklyActivityData = [
    { name: 'Mon', hours: 7.5, tasks: 8 },
    { name: 'Tue', hours: 8.0, tasks: 9 },
    { name: 'Wed', hours: 7.0, tasks: 7 },
    { name: 'Thu', hours: 8.5, tasks: 10 },
    { name: 'Fri', hours: 7.5, tasks: 8 },
    { name: 'Sat', hours: 3.0, tasks: 3 },
    { name: 'Sun', hours: 2.0, tasks: 2 },
  ];

  const taskDistributionData = [
    { name: 'Completed', value: 45 },
    { name: 'In Progress', value: 8 },
    { name: 'Pending', value: 5 },
    { name: 'Overdue', value: 2 },
  ];

  const productivityTrendData = [
    { name: 'Week 1', score: 78 },
    { name: 'Week 2', score: 82 },
    { name: 'Week 3', score: 85 },
    { name: 'Week 4', score: 87 },
  ];

  const timeTrackingData = [
    { name: 'Mon', hours: 7.5 },
    { name: 'Tue', hours: 8.0 },
    { name: 'Wed', hours: 7.0 },
    { name: 'Thu', hours: 8.5 },
    { name: 'Fri', hours: 7.5 },
    { name: 'Sat', hours: 3.0 },
    { name: 'Sun', hours: 2.0 },
  ];

  const taskCategoryData = [
    { name: 'Development', value: 25 },
    { name: 'Meetings', value: 15 },
    { name: 'Documentation', value: 10 },
    { name: 'Testing', value: 8 },
    { name: 'Other', value: 7 },
  ];

  return (
    <Layout>
      <div className="px-4 md:px-6 py-6">
        <div className="mb-6">
          <h1 className="text-2xl font-bold text-gray-900 dark:text-white">
            Personal Dashboard
          </h1>
          <p className="mt-1 text-sm text-gray-600 dark:text-gray-400">
            Welcome back, {user?.username || 'User'}! Here's your personal
            overview.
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
          {/* Weekly Activity */}
          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">
              Weekly Activity
            </h3>
            <MultiLineChart
              data={weeklyActivityData}
              lines={[
                { dataKey: 'hours', name: 'Hours', stroke: '#3b82f6' },
                { dataKey: 'tasks', name: 'Tasks', stroke: '#10b981' },
              ]}
              xAxisKey="name"
              height={300}
            />
          </div>

          {/* Task Distribution */}
          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">
              Task Distribution
            </h3>
            <PieChartComponent
              data={taskDistributionData}
              dataKey="value"
              nameKey="name"
              height={300}
            />
          </div>

          {/* Productivity Trend */}
          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">
              Productivity Trend
            </h3>
            <LineChartComponent
              data={productivityTrendData}
              dataKey="score"
              xAxisKey="name"
              strokeColor="#8b5cf6"
              height={300}
            />
          </div>

          {/* Time Tracking */}
          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">
              Time Tracking
            </h3>
            <AreaChartComponent
              data={timeTrackingData}
              dataKey="hours"
              xAxisKey="name"
              fillColor="#f59e0b"
              height={300}
            />
          </div>

          {/* Task Categories */}
          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6 lg:col-span-2">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">
              Tasks by Category
            </h3>
            <BarChartComponent
              data={taskCategoryData}
              dataKey="value"
              xAxisKey="name"
              fillColor="#ec4899"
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
                Upcoming Tasks
              </h3>
            </div>
            <div className="border-t border-gray-200 dark:border-gray-700">
              <ul className="divide-y divide-gray-200 dark:divide-gray-700">
                {data.personal?.upcomingTasks?.map((task, index) => (
                  <li
                    key={index}
                    className="px-4 py-4 sm:px-6 hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors"
                  >
                    <div className="flex items-center justify-between">
                      <div>
                        <h4 className="text-sm font-medium text-gray-900 dark:text-white">
                          {task.title}
                        </h4>
                        <p className="text-sm text-gray-500 dark:text-gray-400">
                          {task.project}
                        </p>
                      </div>
                      <div className="text-right">
                        <span
                          className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${
                            task.priority === 'High'
                              ? 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400'
                              : task.priority === 'Medium'
                              ? 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400'
                              : 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400'
                          }`}
                        >
                          {task.priority}
                        </span>
                      </div>
                    </div>
                    <div className="mt-2 flex items-center text-sm text-gray-500 dark:text-gray-400">
                      <CalendarIcon className="h-4 w-4 mr-1" />
                      <span>Due {task.dueDate}</span>
                    </div>
                  </li>
                )) || (
                  <li className="px-4 py-4 sm:px-6 text-center text-gray-500 dark:text-gray-400">
                    No upcoming tasks
                  </li>
                )}
              </ul>
            </div>
          </div>

          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700">
            <div className="px-4 py-5 sm:px-6 border-b border-gray-200 dark:border-gray-700">
              <h3 className="text-lg font-medium text-gray-900 dark:text-white">
                Recent Achievements
              </h3>
            </div>
            <div className="border-t border-gray-200 dark:border-gray-700">
              <ul className="divide-y divide-gray-200 dark:divide-gray-700">
                {data.personal?.achievements?.map((achievement, index) => (
                  <li
                    key={index}
                    className="px-4 py-4 sm:px-6 hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors"
                  >
                    <div className="flex items-start">
                      <div className="flex-shrink-0 h-10 w-10 rounded-full bg-yellow-100 dark:bg-yellow-900/30 flex items-center justify-center">
                        <TrophyIcon className="h-6 w-6 text-yellow-600 dark:text-yellow-400" />
                      </div>
                      <div className="ml-4">
                        <h4 className="text-sm font-medium text-gray-900 dark:text-white">
                          {achievement.title}
                        </h4>
                        <p className="text-sm text-gray-500 dark:text-gray-400">
                          {achievement.description}
                        </p>
                        <p className="mt-1 text-xs text-gray-400 dark:text-gray-500">
                          {achievement.date}
                        </p>
                      </div>
                    </div>
                  </li>
                )) || (
                  <li className="px-4 py-4 sm:px-6 text-center text-gray-500 dark:text-gray-400">
                    No achievements yet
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

export default PersonalDashboard;
