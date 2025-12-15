import React, { useState, useEffect } from 'react'
import Layout from '../../components/layout/Layout'
import Button from '../../components/ui/Button'
import Card from '../../components/ui/Card'
import Loader from '../../components/ui/Loader'
import Pagination from '../../components/ui/Pagination'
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
  const [filterOpen, setFilterOpen] = useState(false)

  // Mock data for audit logs
  const mockLogs = [
    {
      id: 1,
      user: 'John Doe',
      action: 'Created',
      resource: 'Lead',
      resourceId: 'LD-12345',
      timestamp: '2023-06-15 14:30:22',
      ip: '192.168.1.100',
      userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/114.0.0.0'
    },
    {
      id: 2,
      user: 'Jane Smith',
      action: 'Updated',
      resource: 'Deal',
      resourceId: 'DL-67890',
      timestamp: '2023-06-15 13:45:17',
      ip: '192.168.1.101',
      userAgent: 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) Safari/605.1.15'
    },
    {
      id: 3,
      user: 'Bob Johnson',
      action: 'Deleted',
      resource: 'Contact',
      resourceId: 'CT-54321',
      timestamp: '2023-06-15 12:20:05',
      ip: '192.168.1.102',
      userAgent: 'Mozilla/5.0 (X11; Linux x86_64) Firefox/114.0'
    },
    {
      id: 4,
      user: 'Alice Williams',
      action: 'Viewed',
      resource: 'Report',
      resourceId: 'RP-98765',
      timestamp: '2023-06-15 11:15:33',
      ip: '192.168.1.103',
      userAgent: 'Mozilla/5.0 (iPhone; CPU iPhone OS 16_5 like Mac OS X) Mobile/15E148'
    },
    {
      id: 5,
      user: 'Charlie Brown',
      action: 'Exported',
      resource: 'Data',
      resourceId: 'DT-11111',
      timestamp: '2023-06-15 10:05:42',
      ip: '192.168.1.104',
      userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Edge/114.0.1823.51'
    },
    {
      id: 6,
      user: 'Diana Miller',
      action: 'Logged in',
      resource: 'User',
      resourceId: 'USR-22222',
      timestamp: '2023-06-15 09:30:11',
      ip: '192.168.1.105',
      userAgent: 'Mozilla/5.0 (Android 13; Mobile; rv:109.0) Gecko/114.0 Firefox/114.0'
    },
    {
      id: 7,
      user: 'Ethan Davis',
      action: 'Modified',
      resource: 'Settings',
      resourceId: 'ST-33333',
      timestamp: '2023-06-15 08:45:29',
      ip: '192.168.1.106',
      userAgent: 'Mozilla/5.0 (iPad; CPU OS 16_5 like Mac OS X) Mobile/15E148'
    },
    {
      id: 8,
      user: 'Fiona Clark',
      action: 'Created',
      resource: 'Task',
      resourceId: 'TS-44444',
      timestamp: '2023-06-15 07:20:55',
      ip: '192.168.1.107',
      userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/114.0.0.0'
    }
  ]

  useEffect(() => {
    setLoading(true)
    // Simulate API call
    setTimeout(() => {
      setLogs(mockLogs)
      setTotalPages(5)
      setLoading(false)
    }, 800)
  }, [currentPage])

  const getActionIcon = (action) => {
    switch (action) {
      case 'Created':
        return <UserIcon className="h-5 w-5 text-green-500" />
      case 'Updated':
      case 'Modified':
        return <CogIcon className="h-5 w-5 text-blue-500" />
      case 'Deleted':
        return <ExclamationTriangleIcon className="h-5 w-5 text-red-500" />
      case 'Viewed':
      case 'Logged in':
        return <DocumentTextIcon className="h-5 w-5 text-purple-500" />
      case 'Exported':
        return <ArrowPathIcon className="h-5 w-5 text-yellow-500" />
      default:
        return <DocumentTextIcon className="h-5 w-5 text-gray-500" />
    }
  }

  const getActionClass = (action) => {
    switch (action) {
      case 'Created':
        return 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400'
      case 'Updated':
      case 'Modified':
        return 'bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-400'
      case 'Deleted':
        return 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400'
      case 'Viewed':
      case 'Logged in':
        return 'bg-purple-100 text-purple-800 dark:bg-purple-900/30 dark:text-purple-400'
      case 'Exported':
        return 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400'
      default:
        return 'bg-gray-100 text-gray-800 dark:bg-gray-700 dark:text-gray-300'
    }
  }

  return (
    <Layout>
      <div className="px-4 md:px-6 py-6">
        <div className="mb-6 flex flex-col md:flex-row md:items-center md:justify-between">
          <div>
            <h1 className="text-2xl font-bold text-gray-900 dark:text-white">Audit Logs</h1>
            <p className="mt-1 text-sm text-gray-600 dark:text-gray-400">
              Track user activities and system events
            </p>
          </div>
          <div className="mt-4 flex space-x-3 md:mt-0">
            <Button variant="outline" icon={<FunnelIcon className="h-5 w-5" />}>
              Filter
            </Button>
            <Button variant="outline" icon={<ArrowPathIcon className="h-5 w-5" />}>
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
                className="block w-full pl-10 pr-3 py-2 border border-gray-300 dark:border-gray-600 rounded-md leading-5 bg-white dark:bg-gray-700 placeholder-gray-500 dark:placeholder-gray-400 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm text-gray-900 dark:text-white"
              />
            </div>
            
            <div className="flex space-x-3">
              <select className="block w-full md:w-40 pl-3 pr-10 py-2 text-base border-gray-300 dark:border-gray-600 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm rounded-md bg-white dark:bg-gray-700 text-gray-900 dark:text-white">
                <option>All Actions</option>
                <option>Created</option>
                <option>Updated</option>
                <option>Deleted</option>
                <option>Viewed</option>
              </select>
              
              <select className="block w-full md:w-40 pl-3 pr-10 py-2 text-base border-gray-300 dark:border-gray-600 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm rounded-md bg-white dark:bg-gray-700 text-gray-900 dark:text-white">
                <option>All Resources</option>
                <option>Leads</option>
                <option>Deals</option>
                <option>Contacts</option>
                <option>Users</option>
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
                {logs.map((log) => (
                  <tr key={log.id} className="hover:bg-gray-50 dark:hover:bg-gray-700">
                    <td className="whitespace-nowrap py-4 pl-4 pr-3 text-sm font-medium text-gray-900 dark:text-white sm:pl-6">
                      <div className="flex items-center">
                        <div className="h-10 w-10 rounded-full bg-blue-100 dark:bg-blue-900/30 flex items-center justify-center">
                          <UserIcon className="h-6 w-6 text-blue-600 dark:text-blue-400" />
                        </div>
                        <div className="ml-4">
                          <div className="font-medium">{log.user}</div>
                          <div className="text-gray-500 dark:text-gray-400">{log.resourceId}</div>
                        </div>
                      </div>
                    </td>
                    <td className="whitespace-nowrap px-3 py-4 text-sm">
                      <div className="flex items-center">
                        {getActionIcon(log.action)}
                        <span className={`ml-2 inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${getActionClass(log.action)}`}>
                          {log.action}
                        </span>
                      </div>
                    </td>
                    <td className="whitespace-nowrap px-3 py-4 text-sm text-gray-500 dark:text-gray-400">
                      <div>
                        <div className="font-medium">{log.resource}</div>
                        <div className="text-gray-500 dark:text-gray-400">{log.resourceId}</div>
                      </div>
                    </td>
                    <td className="whitespace-nowrap px-3 py-4 text-sm text-gray-500 dark:text-gray-400">
                      {log.timestamp}
                    </td>
                    <td className="whitespace-nowrap px-3 py-4 text-sm text-gray-500 dark:text-gray-400">
                      {log.ip}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            
            <div className="bg-white dark:bg-gray-800 px-4 py-3 border-t border-gray-200 dark:border-gray-700 sm:px-6">
              <Pagination
                currentPage={currentPage}
                totalPages={totalPages}
                onPageChange={setCurrentPage}
                hasNextPage={currentPage < totalPages}
                hasPrevPage={currentPage > 1}
              />
            </div>
          </div>
        )}
      </div>
    </Layout>
  )
}

export default AuditLogsPage