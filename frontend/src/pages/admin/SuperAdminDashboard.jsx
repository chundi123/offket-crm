import React, { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { fetchSuperAdminDashboard } from '../../store/slices/dashboardSlice';
import { deleteUser, pauseAdmin, unpauseAdmin } from '../../store/slices/usersSlice';
import userApi from '../../api/userApi';
import Layout from '../../components/layout/Layout';
import KPICard from '../../components/dashboard/KPICard';
import Loader from '../../components/ui/Loader';
import {
  UserGroupIcon,
  BriefcaseIcon,
  UserIcon,
  ServerIcon,
  ShieldCheckIcon,
  XMarkIcon,
  ClockIcon,
  EnvelopeIcon,
  CheckCircleIcon,
  XCircleIcon,
  TrashIcon,
  PauseIcon,
  PlayIcon,
} from '@heroicons/react/24/outline';

const SuperAdminDashboard = () => {
  const dispatch = useDispatch();
  const { data, loading, error } = useSelector((state) => state.dashboard);
  const { loading: deleteLoading } = useSelector((state) => state.users || {});
  const [selectedAdmin, setSelectedAdmin] = useState(null);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [deleteConfirmOpen, setDeleteConfirmOpen] = useState(false);
  const [adminToDelete, setAdminToDelete] = useState(null);
  const [adminUsers, setAdminUsers] = useState([]);
  const [loadingUsers, setLoadingUsers] = useState(false);

  useEffect(() => {
    dispatch(fetchSuperAdminDashboard());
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

  const superAdminData = data?.superAdmin || {};

  // Format storage in MB/GB
  const formatStorage = (mb) => {
    if (mb >= 1024) {
      return `${(mb / 1024).toFixed(2)} GB`;
    }
    return `${mb} MB`;
  };

  // Format date
  const formatDate = (dateString) => {
    if (!dateString) return 'N/A';
    try {
      const date = new Date(dateString);
      return date.toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit',
      });
    } catch (e) {
      return 'N/A';
    }
  };

  // Format active time
  const formatActiveTime = (days) => {
    if (!days && days !== 0) return 'N/A';
    if (days === 0) return 'Today';
    if (days === 1) return '1 day';
    if (days < 30) return `${days} days`;
    const months = Math.floor(days / 30);
    const remainingDays = days % 30;
    if (months === 1 && remainingDays === 0) return '1 month';
    if (remainingDays === 0) return `${months} months`;
    return `${months} month${months > 1 ? 's' : ''} ${remainingDays} day${remainingDays > 1 ? 's' : ''}`;
  };

  const handleAdminClick = async (admin) => {
    setSelectedAdmin(admin);
    setIsModalOpen(true);
    setLoadingUsers(true);
    setAdminUsers([]);
    
    try {
      const response = await userApi.getByAdminId(admin.adminId);
      setAdminUsers(response.data || []);
    } catch (error) {
      console.error('Failed to fetch admin users:', error);
      setAdminUsers([]);
    } finally {
      setLoadingUsers(false);
    }
  };

  const closeModal = () => {
    setIsModalOpen(false);
    setSelectedAdmin(null);
    setAdminUsers([]);
  };

  const handleDeleteClick = (e, admin) => {
    e.stopPropagation(); // Prevent row click
    setAdminToDelete(admin);
    setDeleteConfirmOpen(true);
  };

  const handleDeleteConfirm = async () => {
    if (adminToDelete && adminToDelete.adminId) {
      try {
        await dispatch(deleteUser(adminToDelete.adminId)).unwrap();
        // Refresh dashboard after deletion
        dispatch(fetchSuperAdminDashboard());
        setDeleteConfirmOpen(false);
        setAdminToDelete(null);
        // Close modal if the deleted admin was selected
        if (selectedAdmin && selectedAdmin.adminId === adminToDelete.adminId) {
          closeModal();
        }
      } catch (error) {
        console.error('Failed to delete admin:', error);
        alert(error.message || 'Failed to delete admin');
      }
    }
  };

  const handleDeleteCancel = () => {
    setDeleteConfirmOpen(false);
    setAdminToDelete(null);
  };

  const handlePauseClick = async (e, admin) => {
    e.stopPropagation(); // Prevent row click
    if (admin.adminId) {
      try {
        await dispatch(pauseAdmin(admin.adminId)).unwrap();
        // Refresh dashboard after pausing
        dispatch(fetchSuperAdminDashboard());
      } catch (error) {
        console.error('Failed to pause admin:', error);
        alert(error.message || 'Failed to pause admin');
      }
    }
  };

  const handleUnpauseClick = async (e, admin) => {
    e.stopPropagation(); // Prevent row click
    if (admin.adminId) {
      try {
        await dispatch(unpauseAdmin(admin.adminId)).unwrap();
        // Refresh dashboard after unpausing
        dispatch(fetchSuperAdminDashboard());
      } catch (error) {
        console.error('Failed to unpause admin:', error);
        alert(error.message || 'Failed to unpause admin');
      }
    }
  };

  // KPI Cards
  const kpis = [
    {
      title: 'Total Admins',
      value: superAdminData.totalAdmins || 0,
      change: 0,
      trend: 'neutral',
      icon: ShieldCheckIcon,
      iconColor: 'blue',
      description: 'Active admin accounts',
    },
    {
      title: 'Total Sales Users',
      value: superAdminData.totalSalesUsers || 0,
      change: 0,
      trend: 'neutral',
      icon: BriefcaseIcon,
      iconColor: 'green',
      description: 'Sales users across all admins',
    },
    {
      title: 'Total Support Users',
      value: superAdminData.totalSupportUsers || 0,
      change: 0,
      trend: 'neutral',
      icon: UserGroupIcon,
      iconColor: 'purple',
      description: 'Support users across all admins',
    },
    {
      title: 'Total Users',
      value: superAdminData.totalUsers || 0,
      change: 0,
      trend: 'neutral',
      icon: UserIcon,
      iconColor: 'indigo',
      description: 'Total sales + support users',
    },
    {
      title: 'Total Storage Used',
      value: superAdminData.totalStorageUsedMb || 0,
      change: 0,
      trend: 'neutral',
      icon: ServerIcon,
      iconColor: 'yellow',
      formatValue: (val) => formatStorage(val),
      description: 'Storage across all admins',
    },
    {
      title: 'Avg Storage per Admin',
      value: superAdminData.averageStoragePerAdminMb || 0,
      change: 0,
      trend: 'neutral',
      icon: ServerIcon,
      iconColor: 'orange',
      formatValue: (val) => formatStorage(val),
      description: 'Average storage usage',
    },
  ];

  return (
    <Layout>
      <div className="px-4 md:px-6 py-6">
        <div className="mb-6">
          <h1 className="text-2xl font-bold text-gray-900 dark:text-white">
            Super Admin Dashboard
          </h1>
          <p className="mt-1 text-sm text-gray-600 dark:text-gray-400">
            Overview of all admins and their user statistics. Click on an admin to view detailed information.
          </p>
        </div>

        {/* KPI Cards */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 mb-8">
          {kpis.map((kpi, index) => (
            <KPICard key={index} {...kpi} />
          ))}
        </div>

        {/* Admin Statistics Table */}
        <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700">
          <div className="px-4 py-5 sm:px-6 border-b border-gray-200 dark:border-gray-700">
            <h3 className="text-lg font-medium text-gray-900 dark:text-white">
              Admin Statistics
            </h3>
            <p className="mt-1 text-sm text-gray-500 dark:text-gray-400">
              Click on any admin to view detailed information
            </p>
          </div>
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-gray-200 dark:divide-gray-700">
              <thead className="bg-gray-50 dark:bg-gray-900">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wider">
                    Admin Name
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wider">
                    Sales Count
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wider">
                    Support Count
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wider">
                    Total Users
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wider">
                    Storage Used
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wider">
                    Actions
                  </th>
                </tr>
              </thead>
              <tbody className="bg-white dark:bg-gray-800 divide-y divide-gray-200 dark:divide-gray-700">
                {superAdminData.adminStats && superAdminData.adminStats.length > 0 ? (
                  superAdminData.adminStats.map((admin, index) => (
                    <tr
                      key={admin.adminId || index}
                      onClick={() => handleAdminClick(admin)}
                      className="hover:bg-gray-50 dark:hover:bg-gray-700 cursor-pointer transition-colors"
                    >
                      <td className="px-6 py-4 whitespace-nowrap">
                        <div className="flex items-center">
                          <div className="flex-shrink-0 h-10 w-10">
                            <div className="h-10 w-10 rounded-full bg-blue-100 dark:bg-blue-900 flex items-center justify-center">
                              <span className="text-blue-600 dark:text-blue-300 font-semibold text-sm">
                                {admin.adminUsername?.charAt(0)?.toUpperCase() || 'A'}
                              </span>
                            </div>
                          </div>
                          <div className="ml-4">
                            <div className="text-sm font-medium text-gray-900 dark:text-white">
                              {admin.adminUsername || `Admin #${admin.adminId}`}
                            </div>
                            <div className="text-sm text-gray-500 dark:text-gray-400 flex items-center gap-2">
                              {admin.isActive ? (
                                <span className="inline-flex items-center text-green-600 dark:text-green-400">
                                  <CheckCircleIcon className="h-4 w-4 mr-1" />
                                  Active
                                </span>
                              ) : (
                                <span className="inline-flex items-center text-red-600 dark:text-red-400">
                                  <XCircleIcon className="h-4 w-4 mr-1" />
                                  Inactive
                                </span>
                              )}
                              {admin.paused && (
                                <span className="inline-flex items-center text-yellow-600 dark:text-yellow-400">
                                  <PauseIcon className="h-4 w-4 mr-1" />
                                  Paused
                                </span>
                              )}
                            </div>
                          </div>
                        </div>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500 dark:text-gray-400">
                        {admin.salesCount || 0}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500 dark:text-gray-400">
                        {admin.supportCount || 0}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500 dark:text-gray-400">
                        {admin.totalUsersUnderAdmin || 0}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500 dark:text-gray-400">
                        {formatStorage(admin.storageUsedMb || 0)}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm font-medium">
                        <div className="flex items-center gap-2">
                          {admin.paused ? (
                            <button
                              onClick={(e) => handleUnpauseClick(e, admin)}
                              className="inline-flex items-center px-3 py-1.5 border border-transparent text-xs font-medium rounded-md text-green-700 bg-green-100 hover:bg-green-200 dark:bg-green-900/20 dark:text-green-400 dark:hover:bg-green-900/30 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-green-500"
                              title="Unpause Admin"
                            >
                              <PlayIcon className="h-4 w-4 mr-1" />
                              Unpause
                            </button>
                          ) : (
                            <button
                              onClick={(e) => handlePauseClick(e, admin)}
                              className="inline-flex items-center px-3 py-1.5 border border-transparent text-xs font-medium rounded-md text-yellow-700 bg-yellow-100 hover:bg-yellow-200 dark:bg-yellow-900/20 dark:text-yellow-400 dark:hover:bg-yellow-900/30 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-yellow-500"
                              title="Pause Admin"
                            >
                              <PauseIcon className="h-4 w-4 mr-1" />
                              Pause
                            </button>
                          )}
                          <button
                            onClick={(e) => handleDeleteClick(e, admin)}
                            className="inline-flex items-center px-3 py-1.5 border border-transparent text-xs font-medium rounded-md text-red-700 bg-red-100 hover:bg-red-200 dark:bg-red-900/20 dark:text-red-400 dark:hover:bg-red-900/30 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500"
                            title="Delete Admin"
                          >
                            <TrashIcon className="h-4 w-4 mr-1" />
                            Delete
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan="6" className="px-6 py-4 text-center text-sm text-gray-500 dark:text-gray-400">
                      No admin statistics available
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>
      </div>

      {/* Admin Detail Modal */}
      {isModalOpen && selectedAdmin && (
        <div className="fixed inset-0 z-50 overflow-y-auto">
          <div className="flex items-center justify-center min-h-screen px-4 pt-4 pb-20 text-center sm:block sm:p-0">
            {/* Background overlay */}
            <div
              className="fixed inset-0 transition-opacity bg-gray-500 bg-opacity-75 dark:bg-gray-900 dark:bg-opacity-75"
              onClick={closeModal}
            ></div>

            {/* Modal panel - Larger for more details */}
            <div className="inline-block align-bottom bg-white dark:bg-gray-800 rounded-lg text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-4xl sm:w-full">
              <div className="bg-white dark:bg-gray-800 px-4 pt-5 pb-4 sm:p-6 sm:pb-4 max-h-[90vh] overflow-y-auto">
                {/* Header */}
                <div className="flex items-center justify-between mb-6 pb-4 border-b border-gray-200 dark:border-gray-700">
                  <div className="flex items-center space-x-4">
                    <div className="h-16 w-16 rounded-full bg-blue-100 dark:bg-blue-900 flex items-center justify-center">
                      <span className="text-blue-600 dark:text-blue-300 font-bold text-2xl">
                        {selectedAdmin.adminUsername?.charAt(0)?.toUpperCase() || 'A'}
                      </span>
                    </div>
                    <div>
                      <h3 className="text-xl font-bold text-gray-900 dark:text-white">
                        {selectedAdmin.adminUsername || `Admin #${selectedAdmin.adminId}`}
                      </h3>
                      <p className="text-sm text-gray-500 dark:text-gray-400 mt-1">
                        Admin Account Details
                      </p>
                    </div>
                  </div>
                  <button
                    onClick={closeModal}
                    className="text-gray-400 hover:text-gray-500 dark:hover:text-gray-300 p-2 hover:bg-gray-100 dark:hover:bg-gray-700 rounded-full"
                  >
                    <XMarkIcon className="h-6 w-6" />
                  </button>
                </div>

                <div className="space-y-6">
                  {/* Basic Information Card */}
                  <div className="bg-gray-50 dark:bg-gray-700/50 rounded-lg p-5">
                    <h4 className="text-base font-semibold text-gray-900 dark:text-white mb-4 flex items-center">
                      <ShieldCheckIcon className="h-5 w-5 mr-2 text-blue-600 dark:text-blue-400" />
                      Basic Information
                    </h4>
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                      <div>
                        <label className="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">Username</label>
                        <p className="mt-1 text-sm font-semibold text-gray-900 dark:text-white">
                          {selectedAdmin.adminUsername || 'N/A'}
                        </p>
                      </div>
                      <div>
                        <label className="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide flex items-center">
                          <EnvelopeIcon className="h-4 w-4 mr-1" />
                          Email Address
                        </label>
                        <p className="mt-1 text-sm font-semibold text-gray-900 dark:text-white">
                          {selectedAdmin.adminEmail || 'N/A'}
                        </p>
                      </div>
                      <div>
                        <label className="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">Account Status</label>
                        <p className="mt-1 flex flex-col gap-2">
                          {selectedAdmin.isActive ? (
                            <span className="inline-flex items-center px-3 py-1 rounded-full text-xs font-medium bg-green-100 text-green-800 dark:bg-green-900 dark:text-green-200">
                              <CheckCircleIcon className="h-4 w-4 mr-1" />
                              Active
                            </span>
                          ) : (
                            <span className="inline-flex items-center px-3 py-1 rounded-full text-xs font-medium bg-red-100 text-red-800 dark:bg-red-900 dark:text-red-200">
                              <XCircleIcon className="h-4 w-4 mr-1" />
                              Inactive
                            </span>
                          )}
                          {selectedAdmin.paused && (
                            <span className="inline-flex items-center px-3 py-1 rounded-full text-xs font-medium bg-yellow-100 text-yellow-800 dark:bg-yellow-900 dark:text-yellow-200">
                              <PauseIcon className="h-4 w-4 mr-1" />
                              Paused (Subscription Expired)
                            </span>
                          )}
                        </p>
                      </div>
                      <div>
                        <label className="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">Admin ID</label>
                        <p className="mt-1 text-sm font-semibold text-gray-900 dark:text-white">
                          #{selectedAdmin.adminId}
                        </p>
                      </div>
                    </div>
                  </div>

                  {/* Usage Statistics Card */}
                  <div className="bg-gray-50 dark:bg-gray-700/50 rounded-lg p-5">
                    <h4 className="text-base font-semibold text-gray-900 dark:text-white mb-4 flex items-center">
                      <UserGroupIcon className="h-5 w-5 mr-2 text-green-600 dark:text-green-400" />
                      Application Usage Statistics
                    </h4>
                    <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                      <div className="bg-white dark:bg-gray-800 rounded-lg p-4 border border-gray-200 dark:border-gray-600">
                        <div className="flex items-center justify-between">
                          <div>
                            <p className="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">Sales Users</p>
                            <p className="mt-2 text-2xl font-bold text-gray-900 dark:text-white">
                              {selectedAdmin.salesCount || 0}
                            </p>
                          </div>
                          <BriefcaseIcon className="h-8 w-8 text-green-500 dark:text-green-400" />
                        </div>
                      </div>
                      <div className="bg-white dark:bg-gray-800 rounded-lg p-4 border border-gray-200 dark:border-gray-600">
                        <div className="flex items-center justify-between">
                          <div>
                            <p className="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">Support Users</p>
                            <p className="mt-2 text-2xl font-bold text-gray-900 dark:text-white">
                              {selectedAdmin.supportCount || 0}
                            </p>
                          </div>
                          <UserGroupIcon className="h-8 w-8 text-purple-500 dark:text-purple-400" />
                        </div>
                      </div>
                      <div className="bg-white dark:bg-gray-800 rounded-lg p-4 border border-gray-200 dark:border-gray-600">
                        <div className="flex items-center justify-between">
                          <div>
                            <p className="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">Total Users</p>
                            <p className="mt-2 text-2xl font-bold text-gray-900 dark:text-white">
                              {selectedAdmin.totalUsersUnderAdmin || 0}
                            </p>
                          </div>
                          <UserIcon className="h-8 w-8 text-blue-500 dark:text-blue-400" />
                        </div>
                      </div>
                      <div className="bg-white dark:bg-gray-800 rounded-lg p-4 border border-gray-200 dark:border-gray-600">
                        <div className="flex items-center justify-between">
                          <div>
                            <p className="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">Storage Used</p>
                            <p className="mt-2 text-lg font-bold text-gray-900 dark:text-white">
                              {formatStorage(selectedAdmin.storageUsedMb || 0)}
                            </p>
                          </div>
                          <ServerIcon className="h-8 w-8 text-yellow-500 dark:text-yellow-400" />
                        </div>
                      </div>
                    </div>
                  </div>

                  {/* Users List Card */}
                  <div className="bg-gray-50 dark:bg-gray-700/50 rounded-lg p-5">
                    <h4 className="text-base font-semibold text-gray-900 dark:text-white mb-4 flex items-center">
                      <UserGroupIcon className="h-5 w-5 mr-2 text-indigo-600 dark:text-indigo-400" />
                      Users Under This Admin
                    </h4>
                    {loadingUsers ? (
                      <div className="flex justify-center items-center py-8">
                        <Loader size="md" />
                      </div>
                    ) : adminUsers.length === 0 ? (
                      <p className="text-sm text-gray-500 dark:text-gray-400 text-center py-4">
                        No users found under this admin.
                      </p>
                    ) : (
                      <div className="space-y-4">
                        {/* Sales Users Section */}
                        {adminUsers.filter(u => u.roles && (u.roles.includes('SALES') || u.roles.includes('SALE'))).length > 0 && (
                          <div className="bg-white dark:bg-gray-800 rounded-lg p-4 border border-gray-200 dark:border-gray-600">
                            <div className="flex items-center justify-between mb-3">
                              <h5 className="text-sm font-semibold text-gray-900 dark:text-white flex items-center">
                                <BriefcaseIcon className="h-4 w-4 mr-2 text-green-500" />
                                Sales Users ({adminUsers.filter(u => u.roles && (u.roles.includes('SALES') || u.roles.includes('SALE'))).length})
                              </h5>
                            </div>
                            <div className="space-y-2">
                              {adminUsers
                                .filter(u => u.roles && (u.roles.includes('SALES') || u.roles.includes('SALE')))
                                .map((user) => (
                                  <div key={user.id} className="flex items-center justify-between p-2 bg-gray-50 dark:bg-gray-700 rounded">
                                    <div className="flex items-center space-x-3">
                                      <div className="h-8 w-8 rounded-full bg-green-100 dark:bg-green-900 flex items-center justify-center">
                                        <span className="text-green-600 dark:text-green-300 font-semibold text-xs">
                                          {user.username?.charAt(0)?.toUpperCase() || 'U'}
                                        </span>
                                      </div>
                                      <div>
                                        <p className="text-sm font-medium text-gray-900 dark:text-white">
                                          {user.username}
                                        </p>
                                        <p className="text-xs text-gray-500 dark:text-gray-400">
                                          {user.email}
                                        </p>
                                      </div>
                                    </div>
                                    {user.active ? (
                                      <span className="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-green-100 text-green-800 dark:bg-green-900 dark:text-green-200">
                                        Active
                                      </span>
                                    ) : (
                                      <span className="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-red-100 text-red-800 dark:bg-red-900 dark:text-red-200">
                                        Inactive
                                      </span>
                                    )}
                                  </div>
                                ))}
                            </div>
                          </div>
                        )}

                        {/* Support Users Section */}
                        {adminUsers.filter(u => u.roles && u.roles.includes('SUPPORT')).length > 0 && (
                          <div className="bg-white dark:bg-gray-800 rounded-lg p-4 border border-gray-200 dark:border-gray-600">
                            <div className="flex items-center justify-between mb-3">
                              <h5 className="text-sm font-semibold text-gray-900 dark:text-white flex items-center">
                                <UserGroupIcon className="h-4 w-4 mr-2 text-purple-500" />
                                Support Users ({adminUsers.filter(u => u.roles && u.roles.includes('SUPPORT')).length})
                              </h5>
                            </div>
                            <div className="space-y-2">
                              {adminUsers
                                .filter(u => u.roles && u.roles.includes('SUPPORT'))
                                .map((user) => (
                                  <div key={user.id} className="flex items-center justify-between p-2 bg-gray-50 dark:bg-gray-700 rounded">
                                    <div className="flex items-center space-x-3">
                                      <div className="h-8 w-8 rounded-full bg-purple-100 dark:bg-purple-900 flex items-center justify-center">
                                        <span className="text-purple-600 dark:text-purple-300 font-semibold text-xs">
                                          {user.username?.charAt(0)?.toUpperCase() || 'U'}
                                        </span>
                                      </div>
                                      <div>
                                        <p className="text-sm font-medium text-gray-900 dark:text-white">
                                          {user.username}
                                        </p>
                                        <p className="text-xs text-gray-500 dark:text-gray-400">
                                          {user.email}
                                        </p>
                                      </div>
                                    </div>
                                    {user.active ? (
                                      <span className="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-green-100 text-green-800 dark:bg-green-900 dark:text-green-200">
                                        Active
                                      </span>
                                    ) : (
                                      <span className="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-red-100 text-red-800 dark:bg-red-900 dark:text-red-200">
                                        Inactive
                                      </span>
                                    )}
                                  </div>
                                ))}
                            </div>
                          </div>
                        )}
                      </div>
                    )}
                  </div>

                  {/* Activity Information Card */}
                  <div className="bg-gray-50 dark:bg-gray-700/50 rounded-lg p-5">
                    <h4 className="text-base font-semibold text-gray-900 dark:text-white mb-4 flex items-center">
                      <ClockIcon className="h-5 w-5 mr-2 text-orange-600 dark:text-orange-400" />
                      Activity & Timeline
                    </h4>
                    <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                      <div className="bg-white dark:bg-gray-800 rounded-lg p-4 border border-gray-200 dark:border-gray-600">
                        <label className="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">Account Created</label>
                        <p className="mt-2 text-sm font-semibold text-gray-900 dark:text-white">
                          {formatDate(selectedAdmin.createdAt)}
                        </p>
                      </div>
                      <div className="bg-white dark:bg-gray-800 rounded-lg p-4 border border-gray-200 dark:border-gray-600">
                        <label className="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">Last Active</label>
                        <p className="mt-2 text-sm font-semibold text-gray-900 dark:text-white">
                          {formatDate(selectedAdmin.lastActiveAt)}
                        </p>
                      </div>
                      <div className="bg-white dark:bg-gray-800 rounded-lg p-4 border border-gray-200 dark:border-gray-600">
                        <label className="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">Active Duration</label>
                        <p className="mt-2 text-lg font-bold text-gray-900 dark:text-white">
                          {formatActiveTime(selectedAdmin.activeTimeInDays)}
                        </p>
                      </div>
                    </div>
                  </div>

                  {/* Summary Card */}
                  <div className="bg-blue-50 dark:bg-blue-900/20 rounded-lg p-5 border border-blue-200 dark:border-blue-800">
                    <h4 className="text-base font-semibold text-blue-900 dark:text-blue-200 mb-3">
                      Summary
                    </h4>
                    <p className="text-sm text-blue-800 dark:text-blue-300">
                      This admin account has been active for <strong>{formatActiveTime(selectedAdmin.activeTimeInDays)}</strong> and currently manages{' '}
                      <strong>{selectedAdmin.totalUsersUnderAdmin || 0} users</strong> ({selectedAdmin.salesCount || 0} sales, {selectedAdmin.supportCount || 0} support).
                      The account is using <strong>{formatStorage(selectedAdmin.storageUsedMb || 0)}</strong> of storage space.
                    </p>
                  </div>
                </div>
              </div>

              <div className="bg-gray-50 dark:bg-gray-700 px-4 py-3 sm:px-6 sm:flex sm:flex-row-reverse">
                <button
                  type="button"
                  onClick={closeModal}
                  className="w-full inline-flex justify-center rounded-md border border-transparent shadow-sm px-4 py-2 bg-blue-600 text-base font-medium text-white hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 sm:ml-3 sm:w-auto sm:text-sm"
                >
                  Close
                </button>
                {selectedAdmin && selectedAdmin.adminId && (
                  <>
                    {selectedAdmin.paused ? (
                      <button
                        type="button"
                        onClick={(e) => {
                          e.stopPropagation();
                          handleUnpauseClick(e, selectedAdmin);
                          closeModal();
                        }}
                        className="w-full inline-flex justify-center rounded-md border border-transparent shadow-sm px-4 py-2 bg-green-600 text-base font-medium text-white hover:bg-green-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-green-500 sm:mr-3 sm:w-auto sm:text-sm"
                      >
                        <PlayIcon className="h-5 w-5 mr-2" />
                        Unpause Admin
                      </button>
                    ) : (
                      <button
                        type="button"
                        onClick={(e) => {
                          e.stopPropagation();
                          handlePauseClick(e, selectedAdmin);
                          closeModal();
                        }}
                        className="w-full inline-flex justify-center rounded-md border border-transparent shadow-sm px-4 py-2 bg-yellow-600 text-base font-medium text-white hover:bg-yellow-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-yellow-500 sm:mr-3 sm:w-auto sm:text-sm"
                      >
                        <PauseIcon className="h-5 w-5 mr-2" />
                        Pause Admin
                      </button>
                    )}
                    <button
                      type="button"
                      onClick={(e) => {
                        e.stopPropagation();
                        handleDeleteClick(e, selectedAdmin);
                      }}
                      className="w-full inline-flex justify-center rounded-md border border-transparent shadow-sm px-4 py-2 bg-red-600 text-base font-medium text-white hover:bg-red-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500 sm:mr-3 sm:w-auto sm:text-sm"
                    >
                      <TrashIcon className="h-5 w-5 mr-2" />
                      Delete Admin
                    </button>
                  </>
                )}
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Delete Confirmation Modal */}
      {deleteConfirmOpen && adminToDelete && (
        <div className="fixed inset-0 z-50 overflow-y-auto">
          <div className="flex items-center justify-center min-h-screen px-4 pt-4 pb-20 text-center sm:block sm:p-0">
            {/* Background overlay */}
            <div
              className="fixed inset-0 transition-opacity bg-gray-500 bg-opacity-75 dark:bg-gray-900 dark:bg-opacity-75"
              onClick={handleDeleteCancel}
            ></div>

            {/* Modal panel */}
            <div className="inline-block align-bottom bg-white dark:bg-gray-800 rounded-lg text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-lg sm:w-full">
              <div className="bg-white dark:bg-gray-800 px-4 pt-5 pb-4 sm:p-6 sm:pb-4">
                <div className="sm:flex sm:items-start">
                  <div className="mx-auto flex-shrink-0 flex items-center justify-center h-12 w-12 rounded-full bg-red-100 dark:bg-red-900/20 sm:mx-0 sm:h-10 sm:w-10">
                    <TrashIcon className="h-6 w-6 text-red-600 dark:text-red-400" />
                  </div>
                  <div className="mt-3 text-center sm:mt-0 sm:ml-4 sm:text-left">
                    <h3 className="text-lg leading-6 font-medium text-gray-900 dark:text-white">
                      Delete Admin
                    </h3>
                    <div className="mt-2">
                      <p className="text-sm text-gray-500 dark:text-gray-400">
                        Are you sure you want to delete admin <strong>{adminToDelete.adminUsername || `#${adminToDelete.adminId}`}</strong>? 
                        This action cannot be undone and will also delete all associated users (sales and support) under this admin.
                      </p>
                    </div>
                  </div>
                </div>
              </div>
              <div className="bg-gray-50 dark:bg-gray-700 px-4 py-3 sm:px-6 sm:flex sm:flex-row-reverse">
                <button
                  type="button"
                  onClick={handleDeleteConfirm}
                  disabled={deleteLoading}
                  className="w-full inline-flex justify-center rounded-md border border-transparent shadow-sm px-4 py-2 bg-red-600 text-base font-medium text-white hover:bg-red-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500 sm:ml-3 sm:w-auto sm:text-sm disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  {deleteLoading ? 'Deleting...' : 'Delete'}
                </button>
                <button
                  type="button"
                  onClick={handleDeleteCancel}
                  disabled={deleteLoading}
                  className="mt-3 w-full inline-flex justify-center rounded-md border border-gray-300 dark:border-gray-600 shadow-sm px-4 py-2 bg-white dark:bg-gray-800 text-base font-medium text-gray-700 dark:text-gray-300 hover:bg-gray-50 dark:hover:bg-gray-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 sm:mt-0 sm:ml-3 sm:w-auto sm:text-sm disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  Cancel
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </Layout>
  );
};

export default SuperAdminDashboard;
