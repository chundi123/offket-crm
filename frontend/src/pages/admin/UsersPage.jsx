import React, { useState, useEffect } from 'react'
import { useForm } from 'react-hook-form'
import { yupResolver } from '@hookform/resolvers/yup'
import * as yup from 'yup'
import Layout from '../../components/layout/Layout'
import Button from '../../components/ui/Button'
import SearchBar from '../../components/ui/SearchBar'
import Pagination from '../../components/ui/Pagination'
import Modal from '../../components/ui/Modal'
import FormInput from '../../components/forms/FormInput'
import Toast from '../../components/ui/Toast'
import ConfirmDialog from '../../components/ui/ConfirmDialog'
import userApi from '../../api/userApi'
import { 
  PlusIcon, 
  PencilIcon, 
  TrashIcon,
  UserPlusIcon,
  MagnifyingGlassIcon,
  FunnelIcon
} from '@heroicons/react/24/outline'
import { ROLES } from '../../constants/roles'

// Validation schema - dynamic based on edit mode
const createUserSchema = yup.object({
  username: yup.string().min(3, 'Username must be at least 3 characters').required('Username is required'),
  email: yup.string().email('Invalid email').required('Email is required'),
  password: yup.string().min(8, 'Password must be at least 8 characters').required('Password is required'),
  roles: yup.string().required('Role is required'),
  active: yup.boolean()
})

const updateUserSchema = yup.object({
  username: yup.string().min(3, 'Username must be at least 3 characters').required('Username is required'),
  email: yup.string().email('Invalid email').required('Email is required'),
  password: yup.string().min(8, 'Password must be at least 8 characters'),
  roles: yup.string().required('Role is required'),
  active: yup.boolean()
})

const UsersPage = () => {
  const [users, setUsers] = useState([])
  const [loading, setLoading] = useState(true)
  const [searchTerm, setSearchTerm] = useState('')
  const [currentPage, setCurrentPage] = useState(1)
  const [totalPages, setTotalPages] = useState(1)
  const [totalUsers, setTotalUsers] = useState(0)
  const [filterRole, setFilterRole] = useState('ALL')
  const [showAddModal, setShowAddModal] = useState(false)
  const [showEditModal, setShowEditModal] = useState(false)
  const [showDeleteDialog, setShowDeleteDialog] = useState(false)
  const [selectedUser, setSelectedUser] = useState(null)
  const [toast, setToast] = useState({ show: false, message: '', type: 'success' })

  const [isEdit, setIsEdit] = useState(false)
  
  const { register, handleSubmit, formState: { errors }, reset, setValue, watch } = useForm({
    resolver: yupResolver(isEdit ? updateUserSchema : createUserSchema),
    defaultValues: {
      active: true,
      roles: ''
    }
  })

  // Fetch users from API
  useEffect(() => {
    fetchUsers()
  }, [currentPage, searchTerm, filterRole])

  const fetchUsers = async () => {
    try {
      setLoading(true)
      const params = {
        page: currentPage - 1,
        size: 10,
        search: searchTerm || undefined,
        active: filterRole !== 'ALL' ? undefined : null
      }
      
      const response = await userApi.search(params)
      const data = response.data
      
      // Filter by role if needed (backend already filters out admins)
      let filteredUsers = data.content || []
      if (filterRole !== 'ALL') {
        filteredUsers = filteredUsers.filter(user => {
          // Handle roles - can be array, Set, or single value
          let userRole = user.role
          if (!userRole && user.roles) {
            if (Array.isArray(user.roles) && user.roles.length > 0) {
              userRole = user.roles[0]
            } else if (user.roles instanceof Set && user.roles.size > 0) {
              userRole = Array.from(user.roles)[0]
            } else if (typeof user.roles === 'string') {
              userRole = user.roles
            }
          }
          // Remove ROLE_ prefix and compare
          const normalizedRole = userRole ? userRole.replace(/^ROLE_/, '').toUpperCase() : ''
          return normalizedRole === filterRole.toUpperCase()
        })
      }
      
      setUsers(filteredUsers)
      setTotalUsers(data.totalElements || 0)
      setTotalPages(data.totalPages || 1)
    } catch (error) {
      console.error('Error fetching users:', error)
      setToast({ show: true, message: 'Failed to load users', type: 'error' })
    } finally {
      setLoading(false)
    }
  }

  const handleCreateUser = async (data) => {
    try {
      // Format roles array
      const userData = {
        ...data,
        roles: Array.isArray(data.roles) ? data.roles : [data.roles || ROLES.SALES]
      }
      await userApi.create(userData)
      setShowAddModal(false)
      reset()
      setToast({ show: true, message: 'User created successfully!', type: 'success' })
      fetchUsers()
    } catch (error) {
      setToast({ show: true, message: error?.response?.data?.message || 'Failed to create user', type: 'error' })
    }
  }

  const handleEditUser = (user) => {
    setSelectedUser(user)
    setIsEdit(true)
    setValue('username', user.username || '')
    setValue('email', user.email || '')
    setValue('active', user.active !== false)
    // Handle roles - can be array, Set, or single value
    let roleValue = ROLES.SALES
    if (user.roles) {
      if (Array.isArray(user.roles) && user.roles.length > 0) {
        roleValue = user.roles[0]
      } else if (user.roles instanceof Set && user.roles.size > 0) {
        roleValue = Array.from(user.roles)[0]
      } else if (typeof user.roles === 'string') {
        roleValue = user.roles
      } else if (user.role) {
        roleValue = user.role
      }
    }
    setValue('roles', roleValue)
    setShowEditModal(true)
  }

  const handleUpdateUser = async (data) => {
    try {
      const userData = {
        ...data,
        roles: Array.isArray(data.roles) ? data.roles : [data.roles || ROLES.SALES]
      }
      // Remove password if not provided
      if (!data.password || data.password.trim() === '') {
        delete userData.password
      }
      await userApi.update(selectedUser.id, userData)
      setShowEditModal(false)
      setSelectedUser(null)
      setIsEdit(false)
      reset()
      setToast({ show: true, message: 'User updated successfully!', type: 'success' })
      fetchUsers()
    } catch (error) {
      setToast({ show: true, message: error?.response?.data?.message || 'Failed to update user', type: 'error' })
    }
  }

  const handleDeleteUser = async () => {
    try {
      await userApi.delete(selectedUser.id)
      setShowDeleteDialog(false)
      setSelectedUser(null)
      setToast({ show: true, message: 'User deleted successfully!', type: 'success' })
      fetchUsers()
    } catch (error) {
      setToast({ show: true, message: error?.response?.data?.message || 'Failed to delete user', type: 'error' })
    }
  }

  const handleSearch = (term) => {
    setSearchTerm(term)
    setCurrentPage(1)
  }

  const getRoleBadgeColor = (role) => {
    switch (role) {
      case 'ADMIN':
        return 'bg-purple-100 text-purple-800 dark:bg-purple-900/30 dark:text-purple-300'
      case 'SALES':
        return 'bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-300'
      case 'SUPPORT':
        return 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-300'
      default:
        return 'bg-gray-100 text-gray-800 dark:bg-gray-700 dark:text-gray-300'
    }
  }

  const roles = ['ALL', 'SALES', 'SUPPORT'] // Removed ADMIN - admins are not shown in user management

  return (
    <Layout>
      <div className="px-4 md:px-6 py-6 bg-gray-50 dark:bg-gray-900 min-h-screen">
        {/* Header */}
        <div className="mb-6">
          <div className="flex items-center justify-between">
            <div>
              <h1 className="text-3xl font-bold text-gray-900 dark:text-white">User Management</h1>
              <p className="mt-2 text-sm text-gray-600 dark:text-gray-400">
                Manage users, roles, and permissions across your organization
              </p>
            </div>
            <Button 
              variant="primary" 
              onClick={() => setShowAddModal(true)}
              className="flex items-center gap-2"
            >
              <UserPlusIcon className="w-5 h-5" />
              Add New User
            </Button>
          </div>
        </div>

        {/* Stats Cards */}
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-6">
          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-4">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-600 dark:text-gray-400">Total Users</p>
                <p className="text-2xl font-bold text-gray-900 dark:text-white mt-1">{totalUsers}</p>
              </div>
              <div className="p-3 bg-blue-100 dark:bg-blue-900/30 rounded-lg">
                <UserPlusIcon className="w-6 h-6 text-blue-600 dark:text-blue-400" />
              </div>
            </div>
          </div>
          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-4">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-600 dark:text-gray-400">Active Users</p>
                <p className="text-2xl font-bold text-gray-900 dark:text-white mt-1">
                  {users.filter(u => u.active !== false).length}
                </p>
              </div>
              <div className="p-3 bg-green-100 dark:bg-green-900/30 rounded-lg">
                <svg className="w-6 h-6 text-green-600 dark:text-green-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
              </div>
            </div>
          </div>
          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-4">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-600 dark:text-gray-400">Sales Users</p>
                <p className="text-2xl font-bold text-gray-900 dark:text-white mt-1">
                  {users.filter(u => {
                    const role = u.role || (Array.isArray(u.roles) ? u.roles[0] : (u.roles instanceof Set ? Array.from(u.roles)[0] : u.roles))
                    const normalizedRole = role ? role.replace(/^ROLE_/, '').toUpperCase() : ''
                    return normalizedRole === 'SALES' || normalizedRole === 'SALE'
                  }).length}
                </p>
              </div>
              <div className="p-3 bg-purple-100 dark:bg-purple-900/30 rounded-lg">
                <svg className="w-6 h-6 text-purple-600 dark:text-purple-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z" />
                </svg>
              </div>
            </div>
          </div>
          <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-4">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm font-medium text-gray-600 dark:text-gray-400">Inactive</p>
                <p className="text-2xl font-bold text-gray-900 dark:text-white mt-1">
                  {users.filter(u => u.active === false).length}
                </p>
              </div>
              <div className="p-3 bg-red-100 dark:bg-red-900/30 rounded-lg">
                <svg className="w-6 h-6 text-red-600 dark:text-red-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M10 14l2-2m0 0l2-2m-2 2l-2-2m2 2l2 2m7-2a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
              </div>
            </div>
          </div>
        </div>

        {/* Filters and Search */}
        <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-4 mb-6">
          <div className="flex flex-col md:flex-row gap-4 items-center">
            <div className="flex-1 w-full">
              <div className="relative">
                <MagnifyingGlassIcon className="absolute left-3 top-1/2 transform -translate-y-1/2 w-5 h-5 text-gray-400" />
                <input
                  type="text"
                  value={searchTerm}
                  onChange={(e) => handleSearch(e.target.value)}
                  placeholder="Search by name or email..."
                  className="w-full pl-10 pr-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent dark:bg-gray-700 dark:text-white"
                />
              </div>
            </div>
            <div className="flex items-center gap-2">
              <FunnelIcon className="w-5 h-5 text-gray-400" />
              <select
                value={filterRole}
                onChange={(e) => setFilterRole(e.target.value)}
                className="px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent dark:bg-gray-700 dark:text-white"
              >
                {roles.map(role => (
                  <option key={role} value={role}>{role === 'ALL' ? 'All Roles' : role}</option>
                ))}
              </select>
            </div>
          </div>
        </div>

        {/* Users Table */}
        <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 overflow-hidden">
          {loading ? (
            <div className="px-4 py-12 flex justify-center">
              <div className="h-8 w-8 animate-spin rounded-full border-4 border-blue-600 border-t-transparent"></div>
            </div>
          ) : (
            <>
              <div className="overflow-x-auto">
                <table className="min-w-full divide-y divide-gray-200 dark:divide-gray-700">
                  <thead className="bg-gray-50 dark:bg-gray-700">
                    <tr>
                      <th scope="col" className="px-6 py-3 text-left text-xs font-semibold text-gray-700 dark:text-gray-300 uppercase tracking-wider">
                        User
                      </th>
                      <th scope="col" className="px-6 py-3 text-left text-xs font-semibold text-gray-700 dark:text-gray-300 uppercase tracking-wider">
                        Role
                      </th>
                      <th scope="col" className="px-6 py-3 text-left text-xs font-semibold text-gray-700 dark:text-gray-300 uppercase tracking-wider">
                        Status
                      </th>
                      <th scope="col" className="px-6 py-3 text-left text-xs font-semibold text-gray-700 dark:text-gray-300 uppercase tracking-wider">
                        Last Login
                      </th>
                      <th scope="col" className="px-6 py-3 text-left text-xs font-semibold text-gray-700 dark:text-gray-300 uppercase tracking-wider">
                        Created
                      </th>
                      <th scope="col" className="relative px-6 py-3">
                        <span className="sr-only">Actions</span>
                      </th>
                    </tr>
                  </thead>
                  <tbody className="bg-white dark:bg-gray-800 divide-y divide-gray-200 dark:divide-gray-700">
                    {users.length > 0 ? (
                      users.map((user) => (
                        <tr key={user.id} className="hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors">
                          <td className="px-6 py-4 whitespace-nowrap">
                            <div className="flex items-center">
                              <div className="flex-shrink-0 h-10 w-10">
                                <div className="h-10 w-10 rounded-full bg-gradient-to-br from-blue-500 to-indigo-600 flex items-center justify-center shadow-md">
                                  <span className="text-white font-semibold text-sm">
                                    {(user.username || user.name || 'U').charAt(0).toUpperCase()}
                                  </span>
                                </div>
                              </div>
                              <div className="ml-4">
                                <div className="text-sm font-semibold text-gray-900 dark:text-white">{user.username || user.name || 'N/A'}</div>
                                <div className="text-sm text-gray-500 dark:text-gray-400">{user.email}</div>
                              </div>
                            </div>
                          </td>
                          <td className="px-6 py-4 whitespace-nowrap">
                            {(() => {
                              // Handle roles - can be array, Set, or single value
                              let roleDisplay = 'USER'
                              if (user.role) {
                                roleDisplay = user.role
                              } else if (user.roles) {
                                if (Array.isArray(user.roles) && user.roles.length > 0) {
                                  roleDisplay = user.roles[0]
                                } else if (user.roles instanceof Set && user.roles.size > 0) {
                                  roleDisplay = Array.from(user.roles)[0]
                                } else if (typeof user.roles === 'string') {
                                  roleDisplay = user.roles
                                }
                              }
                              // Remove ROLE_ prefix if present
                              roleDisplay = roleDisplay.replace(/^ROLE_/, '').toUpperCase()
                              return (
                                <span className={`px-3 py-1 inline-flex text-xs leading-5 font-semibold rounded-full ${getRoleBadgeColor(roleDisplay)}`}>
                                  {roleDisplay}
                                </span>
                              )
                            })()}
                          </td>
                          <td className="px-6 py-4 whitespace-nowrap">
                            <span className={`px-3 py-1 inline-flex text-xs leading-5 font-semibold rounded-full ${
                              user.active !== false
                                ? 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-300' 
                                : 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-300'
                            }`}>
                              {user.active !== false ? 'Active' : 'Inactive'}
                            </span>
                          </td>
                          <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500 dark:text-gray-400">
                            {user.lastLogin || 'Never'}
                          </td>
                          <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500 dark:text-gray-400">
                            {user.createdAt ? new Date(user.createdAt).toLocaleDateString() : '-'}
                          </td>
                          <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                            <div className="flex items-center justify-end gap-2">
                              <button
                                onClick={() => handleEditUser(user)}
                                className="text-blue-600 hover:text-blue-900 dark:text-blue-400 dark:hover:text-blue-300 p-2 rounded-lg hover:bg-blue-50 dark:hover:bg-blue-900/20 transition-colors"
                                title="Edit user"
                              >
                                <PencilIcon className="w-5 h-5" />
                              </button>
                              <button
                                onClick={() => {
                                  setSelectedUser(user)
                                  setShowDeleteDialog(true)
                                }}
                                className="text-red-600 hover:text-red-900 dark:text-red-400 dark:hover:text-red-300 p-2 rounded-lg hover:bg-red-50 dark:hover:bg-red-900/20 transition-colors"
                                title="Delete user"
                              >
                                <TrashIcon className="w-5 h-5" />
                              </button>
                            </div>
                          </td>
                        </tr>
                      ))
                    ) : (
                      <tr>
                        <td colSpan="6" className="px-6 py-12 text-center">
                          <div className="text-gray-500 dark:text-gray-400">
                            <svg className="mx-auto h-12 w-12 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
                            </svg>
                            <p className="mt-2 text-sm font-medium">No users found</p>
                            <p className="mt-1 text-xs">Try adjusting your search or filter criteria</p>
                          </div>
                        </td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </div>
              {users.length > 0 && (
                <div className="px-4 py-3 border-t border-gray-200 dark:border-gray-700">
                  <Pagination
                    currentPage={currentPage}
                    totalPages={totalPages}
                    onPageChange={setCurrentPage}
                    hasNextPage={currentPage < totalPages}
                    hasPrevPage={currentPage > 1}
                  />
                </div>
              )}
            </>
          )}
        </div>

        {/* Toast Notification */}
        <Toast
          isVisible={toast.show}
          message={toast.message}
          type={toast.type}
          onClose={() => setToast({ ...toast, show: false })}
        />

        {/* Create User Modal */}
        <Modal
          isOpen={showAddModal}
          onClose={() => {
            setShowAddModal(false)
            reset()
          }}
          title="Create New User"
          size="lg"
        >
          <form onSubmit={handleSubmit(handleCreateUser)} className="space-y-4">
            <FormInput
              label="Username"
              name="username"
              type="text"
              register={register}
              error={errors.username}
              placeholder="johndoe"
              required
            />
            <FormInput
              label="Email"
              name="email"
              type="email"
              register={register}
              error={errors.email}
              placeholder="john@example.com"
              required
            />
            <FormInput
              label="Password"
              name="password"
              type="password"
              register={register}
              error={errors.password}
              placeholder="Enter password"
              required
            />
            <div>
              <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                Role <span className="text-red-500">*</span>
              </label>
              <select
                {...register('roles')}
                className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent dark:bg-gray-700 dark:text-white"
              >
                <option value="">Select a role</option>
                <option value={ROLES.SALES}>Sales</option>
                <option value={ROLES.SUPPORT}>Support</option>
              </select>
              {errors.roles && (
                <p className="mt-1 text-sm text-red-600 dark:text-red-400">{errors.roles.message}</p>
              )}
            </div>
            <div className="flex items-center">
              <input
                type="checkbox"
                {...register('active')}
                className="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded"
              />
              <label className="ml-2 block text-sm text-gray-900 dark:text-gray-300">
                Active
              </label>
            </div>
            <div className="flex justify-end gap-3 pt-4">
              <Button
                type="button"
                variant="secondary"
                onClick={() => {
                  setShowAddModal(false)
                  reset()
                }}
              >
                Cancel
              </Button>
              <Button type="submit" variant="primary">
                Create User
              </Button>
            </div>
          </form>
        </Modal>

        {/* Edit User Modal */}
        <Modal
          isOpen={showEditModal}
          onClose={() => {
            setShowEditModal(false)
            setSelectedUser(null)
            reset()
            setIsEdit(false)
          }}
          title="Edit User"
          size="lg"
        >
          <form onSubmit={handleSubmit(handleUpdateUser)} className="space-y-4">
            <FormInput
              label="Username"
              name="username"
              type="text"
              register={register}
              error={errors.username}
              placeholder="johndoe"
              required
            />
            <FormInput
              label="Email"
              name="email"
              type="email"
              register={register}
              error={errors.email}
              placeholder="john@example.com"
              required
            />
            <FormInput
              label="Password (leave blank to keep current)"
              name="password"
              type="password"
              register={register}
              error={errors.password}
              placeholder="Enter new password"
            />
            <div>
              <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                Role <span className="text-red-500">*</span>
              </label>
              <select
                {...register('roles')}
                className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent dark:bg-gray-700 dark:text-white"
              >
                <option value="">Select a role</option>
                <option value={ROLES.SALES}>Sales</option>
                <option value={ROLES.SUPPORT}>Support</option>
              </select>
              {errors.roles && (
                <p className="mt-1 text-sm text-red-600 dark:text-red-400">{errors.roles.message}</p>
              )}
            </div>
            <div className="flex items-center">
              <input
                type="checkbox"
                {...register('active')}
                className="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded"
              />
              <label className="ml-2 block text-sm text-gray-900 dark:text-gray-300">
                Active
              </label>
            </div>
            <div className="flex justify-end gap-3 pt-4">
              <Button
                type="button"
                variant="secondary"
                onClick={() => {
                  setShowEditModal(false)
                  setSelectedUser(null)
                  reset()
                  setIsEdit(false)
                }}
              >
                Cancel
              </Button>
              <Button type="submit" variant="primary">
                Update User
              </Button>
            </div>
          </form>
        </Modal>

        {/* Delete Confirmation Dialog */}
        <ConfirmDialog
          isOpen={showDeleteDialog}
          onClose={() => {
            setShowDeleteDialog(false)
            setSelectedUser(null)
          }}
          onConfirm={handleDeleteUser}
          title="Delete User"
          message={`Are you sure you want to delete user "${selectedUser?.username || selectedUser?.email}"? This action cannot be undone.`}
          confirmText="Delete"
          cancelText="Cancel"
          variant="danger"
        />
      </div>
    </Layout>
  )
}

export default UsersPage
