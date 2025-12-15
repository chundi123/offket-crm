import React, { useState, useEffect } from 'react'
import Layout from '../../components/layout/Layout'
import Button from '../../components/ui/Button'
import Card from '../../components/ui/Card'
import Loader from '../../components/ui/Loader'
import {
  PlusIcon,
  PencilIcon,
  TrashIcon,
  ShieldCheckIcon,
  UserGroupIcon
} from '@heroicons/react/24/outline'

const RolesPage = () => {
  const [loading, setLoading] = useState(false)
  const [roles, setRoles] = useState([])
  const [showModal, setShowModal] = useState(false)
  const [editingRole, setEditingRole] = useState(null)

  // Mock data for roles
  const mockRoles = [
    {
      id: 1,
      name: 'Administrator',
      description: 'Full access to all system features and settings',
      permissions: ['users.manage', 'roles.manage', 'settings.modify', 'reports.view'],
      userCount: 3
    },
    {
      id: 2,
      name: 'Sales Manager',
      description: 'Manage sales team, leads, and deals',
      permissions: ['leads.view', 'leads.edit', 'deals.view', 'deals.edit', 'reports.view'],
      userCount: 5
    },
    {
      id: 3,
      name: 'Sales Representative',
      description: 'Manage personal leads and deals',
      permissions: ['leads.view', 'leads.edit', 'deals.view', 'deals.edit'],
      userCount: 12
    },
    {
      id: 4,
      name: 'Support Agent',
      description: 'Handle customer support tickets',
      permissions: ['tickets.view', 'tickets.edit', 'contacts.view'],
      userCount: 8
    },
    {
      id: 5,
      name: 'Support Manager',
      description: 'Manage support team and tickets',
      permissions: ['tickets.view', 'tickets.edit', 'tickets.delete', 'reports.view', 'contacts.view', 'contacts.edit'],
      userCount: 3
    }
  ]

  useEffect(() => {
    setLoading(true)
    // Simulate API call
    setTimeout(() => {
      setRoles(mockRoles)
      setLoading(false)
    }, 800)
  }, [])

  const handleAddRole = () => {
    setEditingRole(null)
    setShowModal(true)
  }

  const handleEditRole = (role) => {
    setEditingRole(role)
    setShowModal(true)
  }

  const handleDeleteRole = (roleId) => {
    if (window.confirm('Are you sure you want to delete this role?')) {
      setRoles(roles.filter(role => role.id !== roleId))
    }
  }

  return (
    <Layout>
      <div className="px-4 md:px-6 py-6">
        <div className="mb-6 flex flex-col md:flex-row md:items-center md:justify-between">
          <div>
            <h1 className="text-2xl font-bold text-gray-900 dark:text-white">Roles</h1>
            <p className="mt-1 text-sm text-gray-600 dark:text-gray-400">
              Manage user roles and permissions
            </p>
          </div>
          <div className="mt-4 md:mt-0">
            <Button 
              variant="primary" 
              icon={<PlusIcon className="h-5 w-5" />}
              onClick={handleAddRole}
            >
              Add Role
            </Button>
          </div>
        </div>

        {loading ? (
          <div className="flex justify-center items-center h-64">
            <Loader size="lg" />
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {roles.map((role) => (
              <Card key={role.id} className="hover:shadow-md transition-shadow">
                <div className="flex items-start justify-between">
                  <div className="flex items-center">
                    <div className="flex-shrink-0 h-10 w-10 rounded-md bg-blue-100 dark:bg-blue-900/30 flex items-center justify-center">
                      <ShieldCheckIcon className="h-6 w-6 text-blue-600 dark:text-blue-400" />
                    </div>
                    <div className="ml-3">
                      <h3 className="text-lg font-medium text-gray-900 dark:text-white">{role.name}</h3>
                      <p className="text-sm text-gray-500 dark:text-gray-400">{role.userCount} users</p>
                    </div>
                  </div>
                  <div className="flex space-x-2">
                    <button
                      onClick={() => handleEditRole(role)}
                      className="text-gray-400 hover:text-gray-600 dark:hover:text-gray-300"
                    >
                      <PencilIcon className="h-5 w-5" />
                    </button>
                    <button
                      onClick={() => handleDeleteRole(role.id)}
                      className="text-gray-400 hover:text-red-600 dark:hover:text-red-400"
                    >
                      <TrashIcon className="h-5 w-5" />
                    </button>
                  </div>
                </div>
                
                <div className="mt-4">
                  <p className="text-sm text-gray-600 dark:text-gray-400">{role.description}</p>
                </div>
                
                <div className="mt-4">
                  <div className="flex items-center text-sm text-gray-500 dark:text-gray-400">
                    <UserGroupIcon className="h-4 w-4 mr-1.5" />
                    <span>{role.permissions.length} permissions</span>
                  </div>
                </div>
                
                <div className="mt-4 flex flex-wrap gap-1">
                  {role.permissions.slice(0, 3).map((permission, index) => (
                    <span 
                      key={index}
                      className="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium bg-gray-100 text-gray-800 dark:bg-gray-700 dark:text-gray-300"
                    >
                      {permission}
                    </span>
                  ))}
                  {role.permissions.length > 3 && (
                    <span className="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium bg-gray-100 text-gray-800 dark:bg-gray-700 dark:text-gray-300">
                      +{role.permissions.length - 3} more
                    </span>
                  )}
                </div>
              </Card>
            ))}
          </div>
        )}
      </div>

      {/* Role Modal */}
      {showModal && (
        <div className="fixed inset-0 z-50 overflow-y-auto">
          <div className="flex items-center justify-center min-h-screen px-4 pt-4 pb-20 text-center sm:block sm:p-0">
            <div className="fixed inset-0 bg-black bg-opacity-50 transition-opacity" onClick={() => setShowModal(false)} />
            
            <div className="inline-block align-bottom bg-white dark:bg-gray-800 rounded-lg text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-lg sm:w-full">
              <div className="bg-white dark:bg-gray-800 px-4 pt-5 pb-4 sm:p-6 sm:pb-4">
                <div className="sm:flex sm:items-start">
                  <div className="mx-auto flex-shrink-0 flex items-center justify-center h-12 w-12 rounded-full bg-blue-100 dark:bg-blue-900/30 sm:mx-0 sm:h-10 sm:w-10">
                    <ShieldCheckIcon className="h-6 w-6 text-blue-600 dark:text-blue-400" />
                  </div>
                  <div className="mt-3 text-center sm:mt-0 sm:ml-4 sm:text-left w-full">
                    <h3 className="text-lg leading-6 font-medium text-gray-900 dark:text-white">
                      {editingRole ? 'Edit Role' : 'Add Role'}
                    </h3>
                    <div className="mt-4 space-y-4">
                      <div>
                        <label htmlFor="role-name" className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
                          Role Name
                        </label>
                        <input
                          type="text"
                          id="role-name"
                          defaultValue={editingRole?.name || ''}
                          className="appearance-none block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-md shadow-sm placeholder-gray-400 dark:placeholder-gray-500 focus:outline-none focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:text-white sm:text-sm"
                        />
                      </div>
                      
                      <div>
                        <label htmlFor="role-description" className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
                          Description
                        </label>
                        <textarea
                          id="role-description"
                          rows={3}
                          defaultValue={editingRole?.description || ''}
                          className="appearance-none block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-md shadow-sm placeholder-gray-400 dark:placeholder-gray-500 focus:outline-none focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:text-white sm:text-sm"
                        />
                      </div>
                      
                      <div>
                        <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
                          Permissions
                        </label>
                        <div className="grid grid-cols-2 gap-2 max-h-40 overflow-y-auto p-2 border border-gray-300 dark:border-gray-600 rounded-md dark:bg-gray-700">
                          {[
                            'users.view', 'users.manage', 'roles.view', 'roles.manage',
                            'leads.view', 'leads.edit', 'deals.view', 'deals.edit',
                            'contacts.view', 'contacts.edit', 'tickets.view', 'tickets.edit',
                            'reports.view', 'settings.view', 'settings.modify'
                          ].map((permission) => (
                            <div key={permission} className="flex items-center">
                              <input
                                id={`permission-${permission}`}
                                type="checkbox"
                                defaultChecked={editingRole?.permissions?.includes(permission)}
                                className="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded"
                              />
                              <label htmlFor={`permission-${permission}`} className="ml-2 text-sm text-gray-700 dark:text-gray-300">
                                {permission}
                              </label>
                            </div>
                          ))}
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <div className="bg-gray-50 dark:bg-gray-700/50 px-4 py-3 sm:px-6 sm:flex sm:flex-row-reverse">
                <Button
                  variant="primary"
                  className="w-full inline-flex justify-center rounded-md border border-transparent shadow-sm px-4 py-2 text-base font-medium text-white focus:outline-none focus:ring-2 focus:ring-offset-2 sm:ml-3 sm:w-auto sm:text-sm"
                >
                  {editingRole ? 'Update Role' : 'Create Role'}
                </Button>
                <Button
                  variant="outline"
                  onClick={() => setShowModal(false)}
                  className="mt-3 w-full inline-flex justify-center rounded-md border border-gray-300 shadow-sm px-4 py-2 bg-white dark:bg-gray-600 dark:border-gray-600 dark:text-white text-base font-medium text-gray-700 hover:bg-gray-50 dark:hover:bg-gray-600/80 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 sm:mt-0 sm:ml-3 sm:w-auto sm:text-sm"
                >
                  Cancel
                </Button>
              </div>
            </div>
          </div>
        </div>
      )}
    </Layout>
  )
}

export default RolesPage