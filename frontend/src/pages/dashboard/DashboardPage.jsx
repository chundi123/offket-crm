import React, { useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { selectCurrentUser } from '../../store/slices/authSlice';
import { fetchUserDashboard } from '../../store/slices/dashboardSlice';
import Layout from '../../components/layout/Layout';
import StatCard from '../../components/dashboard/StatCard';
import DashboardCards from '../../components/dashboard/DashboardCards';
import DashboardCharts from '../../components/dashboard/DashboardCharts';
import Loader from '../../components/ui/Loader';

const DashboardPage = () => {
  const dispatch = useDispatch();
  const currentUser = useSelector(selectCurrentUser);
  const { data, loading, error } = useSelector((state) => state.dashboard);

  useEffect(() => {
    dispatch(fetchUserDashboard());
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
        <div className="px-4 md:px-6 py-6">
          <div className="rounded-md bg-red-50 dark:bg-red-900/20 p-4">
            <div className="text-sm text-red-700 dark:text-red-400">
              Error loading dashboard: {error?.message || 'Unknown error'}
            </div>
          </div>
        </div>
      </Layout>
    );
  }

  // Use data from API or fallback to mock data
  const dashboardData = data?.dashboard || {};
  const stats = [
    {
      title: 'Total Leads',
      value: dashboardData.leadsCount || 128,
      change: 12,
      isPositive: true,
    },
    {
      title: 'Deals Won',
      value: dashboardData.dealsWon || 24,
      change: 5,
      isPositive: true,
    },
    {
      title: 'Conversion Rate',
      value: dashboardData.conversionRate ? `${dashboardData.conversionRate}%` : '24%',
      change: 2,
      isPositive: true,
    },
    {
      title: 'Revenue',
      value: dashboardData.revenue ? `$${parseFloat(dashboardData.revenue).toLocaleString()}` : '$42,560',
      change: -3,
      isPositive: false,
    },
  ];

  return (
    <Layout>
      <div className="px-4 md:px-6 py-6 w-full bg-gray-50 dark:bg-gray-900">
        <div className="space-y-6">
          <div className="bg-white dark:bg-gray-800 shadow rounded-lg p-6 mb-6">
            <h1 className="text-2xl font-bold text-gray-800 dark:text-white">
              Welcome, {currentUser?.username || currentUser?.name || 'User'}!
            </h1>
            <p className="text-gray-600 dark:text-gray-400">
              Here's what's happening with your business today.
            </p>
          </div>
          
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
            {stats.map((stat, index) => (
              <StatCard 
                key={index}
                title={stat.title} 
                value={stat.value} 
                change={stat.change} 
                isPositive={stat.isPositive} 
              />
            ))}
          </div>
          
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
            <div className="lg:col-span-2">
              <DashboardCharts 
                barChartData={dashboardData.monthlyData || [
                  { name: 'Jan', value: 45 },
                  { name: 'Feb', value: 52 },
                  { name: 'Mar', value: 48 },
                  { name: 'Apr', value: 61 },
                  { name: 'May', value: 55 },
                  { name: 'Jun', value: 67 }
                ]}
                pieChartData={[
                  { name: 'Leads', value: dashboardData.leadsCount || 35 },
                  { name: 'Deals', value: dashboardData.dealsCount || 25 },
                  { name: 'Won', value: dashboardData.dealsWon || 20 },
                  { name: 'Lost', value: dashboardData.dealsLost || 10 }
                ]}
                lineChartData={dashboardData.weeklyData || [
                  { name: 'Week 1', value: 120 },
                  { name: 'Week 2', value: 135 },
                  { name: 'Week 3', value: 145 },
                  { name: 'Week 4', value: 160 }
                ]}
                areaChartData={dashboardData.quarterlyData || [
                  { name: 'Q1', value: 400 },
                  { name: 'Q2', value: 600 },
                  { name: 'Q3', value: 800 },
                  { name: 'Q4', value: 1000 }
                ]}
              />
            </div>
            <div>
              <DashboardCards 
                stats={[
                  { title: 'Active Tasks', value: dashboardData.activeTasks || 12, change: 3, color: 'blue' },
                  { title: 'Pending', value: dashboardData.pendingTasks || 5, change: -2, color: 'yellow' }
                ]}
              />
            </div>
          </div>
        </div>
      </div>
    </Layout>
  );
};

export default DashboardPage;