import React, { useState, useEffect } from 'react'
import Layout from '../../components/layout/Layout'
import Button from '../../components/ui/Button'
import Card from '../../components/ui/Card'
import Loader from '../../components/ui/Loader'
import Pagination from '../../components/ui/Pagination'
import auditApi from '../../api/auditApi'
import {
  MagnifyingGlassIcon,
  FunnelIcon,
  ArrowPathIcon,
  UserIcon,
  DocumentTextIcon,
  CogIcon,
  ExclamationTriangleIcon
} from '@heroicons/react/24/outline'

const AuditLogsPage = () => {
  const [loading, setLoading] = useState(false)
  const [logs, setLogs] = useState([])
  const [currentPage, setCurrentPage] = useState(1)
  const [totalPages, setTotalPages] = useState(1)
  const [totalElements, setTotalElements] = useState(0)
  const [searchTerm, setSearchTerm] = useState('')
  const [filterAction, setFilterAction] = useState('ALL')
  const [filterEntityType, setFilterEntityType] = useState('ALL')

  useEffect(() => {
    fetchAuditLogs()
  }, [currentPage, filterAction, filterEntityType])

  const fetchAuditLogs = async () => {
    try {
      setLoading(true)
      const params = {
        page: currentPage - 1,
        size: 20,
        sortBy: 'timestamp',
        sortDir: 'desc'
      }
      
      const response = await auditApi.getAll(params)
      const data = response.data
      
      // Filter by action and entity type
      let filteredLogs = data.content || []
      
      if (filterAction !== 'ALL') {
        filteredLogs = filteredLogs.filter(log => 
          log.action && log.action.toUpperCase() === filterAction.toUpperCase()
        )
      }
      
      if (filterEntityType !== 'ALL') {
        filteredLogs = filteredLogs.filter(log => 
          log.entityType && log.entityType.toUpperCase() === filterEntityType.toUpperCase()
        )
      }
      
      // Search filter
      if (searchTerm) {
        filteredLogs = filteredLogs.filter(log => 
          (log.username && log.username.toLowerCase().includes(searchTerm.toLowerCase())) ||
          (log.action && log.action.toLowerCase().includes(searchTerm.toLowerCase())) ||
          (log.entityType && log.entityType.toLowerCase().includes(searchTerm.toLowerCase()))
        )
      }
      
      setLogs(filteredLogs)
      setTotalPages(data.totalPages || 1)
      setTotalElements(data.totalElements || 0)
    } catch (error) {
      console.error('Error fetching audit logs:', error)
    } finally {
      setLoading(false)
    }
  }

  const getActionIcon = (action) => {
    const actionUpper = action ? action.toUpperCase() : ''
    if (actionUpper.includes('CREATE')) {
      return <UserIcon className="h-5 w-5 text-green-500" />
    } else if (actionUpper.includes('UPDATE') || actionUpper.includes('MODIFY')) {
      return <CogIcon className="h-5 w-5 text-blue-500" />
    } else if (actionUpper.includes('DELETE')) {
      return <ExclamationTriangleIcon className="h-5 w-5 text-red-500" />
    } else if (actionUpper.includes('LOGIN') || actionUpper.includes('VIEW')) {
      return <DocumentTextIcon className="h-5 w-5 text-purple-500" />
    } else {
      return <DocumentTextIcon className="h-5 w-5 text-gray-500" />
    }
  }

  const getActionClass = (action) => {
    const actionUpper = action ? action.toUpperCase() : ''
    if (actionUpper.includes('CREATE')) {
      return 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400'
    } else if (actionUpper.includes('UPDATE') || actionUpper.includes('MODIFY')) {
      return 'bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-400'
    } else if (actionUpper.includes('DELETE')) {
      return 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400'
    } else if (actionUpper.includes('LOGIN') || actionUpper.includes('VIEW')) {
      return 'bg-purple-100 text-purple-800 dark:bg-purple-900/30 dark:text-purple-400'
    } else {
      return 'bg-gray-100 text-gray-800 dark:bg-gray-700 dark:text-gray-300'
    }
  }

  const formatTimestamp = (timestamp) => {
    if (!timestamp) return 'N/A'
    try {
      const date = new Date(timestamp)
      return date.toLocaleString('en-US', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      })
    } catch (e) {
      return timestamp
    }
  }

  const formatAction = (action) => {
    if (!action) return 'Unknown'
    return action.replace(/_/g, ' ').replace(/\b\w/g, l => l.toUpperCase())
  }

  return (
    <Layout>
      <div className="px-4 md:px-6 py-6">
        <div className="mb-6 flex flex-col md:flex-row md:items-center md:justify-between">
          <div>
            <h1 className="text-2xl font-bold text-gray-900 dark:text-white">Audit Logs</h1>
            <p className="mt-1 text-sm text-gray-600 dark:text-gray-400">
              Track user activities and system events in real-time
            </p>
          </div>
          <div className="mt-4 flex space-x-3 md:mt-0">
            <Button 
              variant="outline" 
              icon={<ArrowPathIcon className="h-5 w-5" />}
              onClick={fetchAuditLogs}
            >
              Refresh
            </Button>
          </div>
        </div>

        <Card className="mb-6">
          <div className="flex flex-col md:flex-row md:items-center md:justify-between space-y-4 md:space-y-0">
            <div className="relative w-full md:w-80">
              <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                <MagnifyingGlassIcon className="h-5 w-5 text-gray-400" />
              </div>
              <input
                type="text"
                placeholder="Search logs..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
                onKeyPress={(e) => e.key === 'Enter' && fetchAuditLogs()}
                className="block w-full pl-10 pr-3 py-2 border border-gray-300 dark:border-gray-600 rounded-md leading-5 bg-white dark:bg-gray-700 placeholder-gray-500 dark:placeholder-gray-400 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm text-gray-900 dark:text-white"
              />
            </div>
            
            <div className="flex space-x-3">
              <select 
                value={filterAction}
                onChange={(e) => setFilterAction(e.target.value)}
                className="block w-full md:w-40 pl-3 pr-10 py-2 text-base border-gray-300 dark:border-gray-600 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm rounded-md bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
              >
                <option value="ALL">All Actions</option>
                <option value="CREATE">Created</option>
                <option value="UPDATE">Updated</option>
                <option value="DELETE">Deleted</option>
                <option value="LOGIN">Login</option>
                <option value="LOGOUT">Logout</option>
              </select>
              
              <select 
                value={filterEntityType}
                onChange={(e) => setFilterEntityType(e.target.value)}
                className="block w-full md:w-40 pl-3 pr-10 py-2 text-base border-gray-300 dark:border-gray-600 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm rounded-md bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
              >
                <option value="ALL">All Resources</option>
                <option value="LEAD">Leads</option>
                <option value="DEAL">Deals</option>
                <option value="CONTACT">Contacts</option>
                <option value="TICKET">Tickets</option>
                <option value="TASK">Tasks</option>
                <option value="USER">Users</option>
                <option value="AUTHENTICATION">Authentication</option>
              </select>
            </div>
          </div>
        </Card>

        {loading ? (
          <div className="flex justify-center items-center h-64">
            <Loader size="lg" />
          </div>
        ) : (
          <div className="overflow-hidden shadow ring-1 ring-black ring-opacity-5 md:rounded-lg">
            <table className="min-w-full divide-y divide-gray-300 dark:divide-gray-700">
              <thead className="bg-gray-50 dark:bg-gray-800">
                <tr>
                  <th scope="col" className="py-3.5 pl-4 pr-3 text-left text-sm font-semibold text-gray-900 dark:text-white sm:pl-6">
                    User
                  </th>
                  <th scope="col" className="px-3 py-3.5 text-left text-sm font-semibold text-gray-900 dark:text-white">
                    Action
                  </th>
                  <th scope="col" className="px-3 py-3.5 text-left text-sm font-semibold text-gray-900 dark:text-white">
                    Resource
                  </th>
                  <th scope="col" className="px-3 py-3.5 text-left text-sm font-semibold text-gray-900 dark:text-white">
                    Timestamp
                  </th>
                  <th scope="col" className="px-3 py-3.5 text-left text-sm font-semibold text-gray-900 dark:text-white">
                    IP Address
                  </th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-200 dark:divide-gray-700 bg-white dark:bg-gray-800">
                {logs.length > 0 ? (
                  logs.map((log) => (
                    <tr key={log.id} className="hover:bg-gray-50 dark:hover:bg-gray-700">
                      <td className="whitespace-nowrap py-4 pl-4 pr-3 text-sm font-medium text-gray-900 dark:text-white sm:pl-6">
                        <div className="flex items-center">
                          <div className="h-10 w-10 rounded-full bg-blue-100 dark:bg-blue-900/30 flex items-center justify-center">
                            <UserIcon className="h-6 w-6 text-blue-600 dark:text-blue-400" />
                          </div>
                          <div className="ml-4">
                            <div className="font-medium">{log.username || 'System'}</div>
                            {log.entityId && (
                              <div className="text-gray-500 dark:text-gray-400">ID: {log.entityId}</div>
                            )}
                          </div>
                        </div>
                      </td>
                      <td className="whitespace-nowrap px-3 py-4 text-sm">
                        <div className="flex items-center">
                          {getActionIcon(log.action)}
                          <span className={`ml-2 inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${getActionClass(log.action)}`}>
                            {formatAction(log.action)}
                          </span>
                        </div>
                      </td>
                      <td className="whitespace-nowrap px-3 py-4 text-sm text-gray-500 dark:text-gray-400">
                        <div>
                          <div className="font-medium">{log.entityType || 'N/A'}</div>
                          {log.entityId && (
                            <div className="text-gray-500 dark:text-gray-400">#{log.entityId}</div>
                          )}
                        </div>
                      </td>
                      <td className="whitespace-nowrap px-3 py-4 text-sm text-gray-500 dark:text-gray-400">
                        {formatTimestamp(log.timestamp)}
                      </td>
                      <td className="whitespace-nowrap px-3 py-4 text-sm text-gray-500 dark:text-gray-400">
                        {log.ipAddress || 'N/A'}
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan="5" className="px-6 py-12 text-center">
                      <div className="text-gray-500 dark:text-gray-400">
                        <svg className="mx-auto h-12 w-12 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                        </svg>
                        <p className="mt-2 text-sm font-medium">No audit logs found</p>
                        <p className="mt-1 text-xs">Try adjusting your search or filter criteria</p>
                      </div>
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
            
            {logs.length > 0 && (
              <div className="bg-white dark:bg-gray-800 px-4 py-3 border-t border-gray-200 dark:border-gray-700 sm:px-6">
                <Pagination
                  currentPage={currentPage}
                  totalPages={totalPages}
                  onPageChange={setCurrentPage}
                  hasNextPage={currentPage < totalPages}
                  hasPrevPage={currentPage > 1}
                />
              </div>
            )}
          </div>
        )}
      </div>
    </Layout>
  )
}

export default AuditLogsPage
