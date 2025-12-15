import React, { useState, useEffect } from 'react'
import Layout from '../../components/layout/Layout'
import DashboardCharts from '../../components/dashboard/DashboardCharts'
import Button from '../../components/ui/Button'

const ReportsPage = () => {
  const [reportData, setReportData] = useState({
    barChartData: [],
    pieChartData: [],
    lineChartData: [],
    areaChartData: []
  })
  const [dateRange, setDateRange] = useState('last30days')

  // Mock data - in a real app, this would come from an API
  useEffect(() => {
    // Simulate API call
    setTimeout(() => {
      setReportData({
        barChartData: [
          { name: 'Jan', value: 4000 },
          { name: 'Feb', value: 3000 },
          { name: 'Mar', value: 2000 },
          { name: 'Apr', value: 2780 },
          { name: 'May', value: 1890 },
          { name: 'Jun', value: 2390 }
        ],
        pieChartData: [
          { name: 'New Leads', value: 400 },
          { name: 'Contacted', value: 300 },
          { name: 'Qualified', value: 300 },
          { name: 'Proposal', value: 200 },
          { name: 'Negotiation', value: 100 },
          { name: 'Closed', value: 100 }
        ],
        lineChartData: [
          { name: 'Week 1', value: 120 },
          { name: 'Week 2', value: 200 },
          { name: 'Week 3', value: 180 },
          { name: 'Week 4', value: 320 },
          { name: 'Week 5', value: 250 },
          { name: 'Week 6', value: 400 }
        ],
        areaChartData: [
          { name: 'Q1', value: 1200 },
          { name: 'Q2', value: 2100 },
          { name: 'Q3', value: 1800 },
          { name: 'Q4', value: 3200 }
        ]
      })
    }, 500)
  }, [dateRange])

  const dateRangeOptions = [
    { value: 'last7days', label: 'Last 7 days' },
    { value: 'last30days', label: 'Last 30 days' },
    { value: 'last90days', label: 'Last 90 days' },
    { value: 'yearToDate', label: 'Year to date' }
  ]

  return (
    <Layout>
      <div className="px-4 md:px-6 py-6">
        <div className="mb-6 flex flex-col md:flex-row md:items-center md:justify-between">
          <div>
            <h1 className="text-2xl font-bold text-gray-900">Reports & Analytics</h1>
            <p className="mt-1 text-sm text-gray-600">
              Detailed insights into your sales performance and customer metrics
            </p>
          </div>
          
          <div className="mt-4 md:mt-0 flex space-x-3">
            <select
              value={dateRange}
              onChange={(e) => setDateRange(e.target.value)}
              className="form-input"
            >
              {dateRangeOptions.map(option => (
                <option key={option.value} value={option.value}>
                  {option.label}
                </option>
              ))}
            </select>
            
            <Button variant="secondary">
              Export Report
            </Button>
          </div>
        </div>
        
        <div className="grid grid-cols-1 md:grid-cols-4 gap-6 mb-6">
          <div className="crm-card">
            <div className="crm-card-body">
              <div className="flex items-center">
                <div className="rounded-md bg-blue-100 p-3">
                  <svg className="h-6 w-6 text-blue-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
                  </svg>
                </div>
                <div className="ml-4">
                  <h3 className="text-sm font-medium text-gray-500">Total Leads</h3>
                  <p className="text-2xl font-bold text-gray-900">1,248</p>
                  <p className="text-sm text-green-600 flex items-center">
                    <svg className="h-4 w-4 mr-1" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 15l7-7 7 7" />
                    </svg>
                    12.4% increase
                  </p>
                </div>
              </div>
            </div>
          </div>
          
          <div className="crm-card">
            <div className="crm-card-body">
              <div className="flex items-center">
                <div className="rounded-md bg-green-100 p-3">
                  <svg className="h-6 w-6 text-green-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
                  </svg>
                </div>
                <div className="ml-4">
                  <h3 className="text-sm font-medium text-gray-500">Conversion Rate</h3>
                  <p className="text-2xl font-bold text-gray-900">24.8%</p>
                  <p className="text-sm text-green-600 flex items-center">
                    <svg className="h-4 w-4 mr-1" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 15l7-7 7 7" />
                    </svg>
                    3.2% increase
                  </p>
                </div>
              </div>
            </div>
          </div>
          
          <div className="crm-card">
            <div className="crm-card-body">
              <div className="flex items-center">
                <div className="rounded-md bg-yellow-100 p-3">
                  <svg className="h-6 w-6 text-yellow-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                  </svg>
                </div>
                <div className="ml-4">
                  <h3 className="text-sm font-medium text-gray-500">Revenue</h3>
                  <p className="text-2xl font-bold text-gray-900">$86,420</p>
                  <p className="text-sm text-green-600 flex items-center">
                    <svg className="h-4 w-4 mr-1" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 15l7-7 7 7" />
                    </svg>
                    8.7% increase
                  </p>
                </div>
              </div>
            </div>
          </div>
          
          <div className="crm-card">
            <div className="crm-card-body">
              <div className="flex items-center">
                <div className="rounded-md bg-purple-100 p-3">
                  <svg className="h-6 w-6 text-purple-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
                  </svg>
                </div>
                <div className="ml-4">
                  <h3 className="text-sm font-medium text-gray-500">Customer Satisfaction</h3>
                  <p className="text-2xl font-bold text-gray-900">4.8/5</p>
                  <p className="text-sm text-green-600 flex items-center">
                    <svg className="h-4 w-4 mr-1" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 15l7-7 7 7" />
                    </svg>
                    0.3 increase
                  </p>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div className="crm-card mb-6">
          <div className="crm-card-header">
            <h3 className="text-lg font-medium text-gray-900">Detailed Reports</h3>
          </div>
          <div className="crm-card-body">
            <DashboardCharts 
              barChartData={reportData.barChartData} 
              pieChartData={reportData.pieChartData} 
              lineChartData={reportData.lineChartData} 
              areaChartData={reportData.areaChartData} 
            />
          </div>
        </div>
        
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div className="crm-card">
            <div className="crm-card-header">
              <h3 className="text-lg font-medium text-gray-900">Top Performing Agents</h3>
            </div>
            <div className="crm-card-body">
              <div className="overflow-x-auto">
                <table className="crm-table">
                  <thead>
                    <tr>
                      <th>Agent</th>
                      <th>Leads</th>
                      <th>Deals Closed</th>
                      <th>Revenue</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr>
                      <td>
                        <div className="flex items-center">
                          <div className="h-10 w-10 rounded-full bg-blue-100 flex items-center justify-center">
                            <span className="text-blue-800 font-medium">JD</span>
                          </div>
                          <div className="ml-3">
                            <p className="text-sm font-medium text-gray-900">John Doe</p>
                            <p className="text-sm text-gray-500">Senior Sales Rep</p>
                          </div>
                        </div>
                      </td>
                      <td>142</td>
                      <td>32</td>
                      <td>$42,500</td>
                    </tr>
                    <tr>
                      <td>
                        <div className="flex items-center">
                          <div className="h-10 w-10 rounded-full bg-green-100 flex items-center justify-center">
                            <span className="text-green-800 font-medium">SJ</span>
                          </div>
                          <div className="ml-3">
                            <p className="text-sm font-medium text-gray-900">Sarah Johnson</p>
                            <p className="text-sm text-gray-500">Sales Rep</p>
                          </div>
                        </div>
                      </td>
                      <td>128</td>
                      <td>28</td>
                      <td>$38,200</td>
                    </tr>
                    <tr>
                      <td>
                        <div className="flex items-center">
                          <div className="h-10 w-10 rounded-full bg-purple-100 flex items-center justify-center">
                            <span className="text-purple-800 font-medium">MR</span>
                          </div>
                          <div className="ml-3">
                            <p className="text-sm font-medium text-gray-900">Mike Roberts</p>
                            <p className="text-sm text-gray-500">Sales Rep</p>
                          </div>
                        </div>
                      </td>
                      <td>115</td>
                      <td>24</td>
                      <td>$32,100</td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
          </div>
          
          <div className="crm-card">
            <div className="crm-card-header">
              <h3 className="text-lg font-medium text-gray-900">Recent Activity</h3>
            </div>
            <div className="crm-card-body">
              <ul className="space-y-4">
                <li className="pb-4 border-b border-gray-200 last:border-0 last:pb-0">
                  <div className="flex">
                    <div className="flex-shrink-0">
                      <div className="h-8 w-8 rounded-full bg-blue-100 flex items-center justify-center">
                        <svg className="h-4 w-4 text-blue-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
                        </svg>
                      </div>
                    </div>
                    <div className="ml-3">
                      <p className="text-sm font-medium text-gray-900">Deal Closed</p>
                      <p className="text-sm text-gray-500">Acme Corp contract signed by John Doe</p>
                      <p className="text-xs text-gray-400 mt-1">2 hours ago</p>
                    </div>
                  </div>
                </li>
                <li className="pb-4 border-b border-gray-200 last:border-0 last:pb-0">
                  <div className="flex">
                    <div className="flex-shrink-0">
                      <div className="h-8 w-8 rounded-full bg-green-100 flex items-center justify-center">
                        <svg className="h-4 w-4 text-green-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
                        </svg>
                      </div>
                    </div>
                    <div className="ml-3">
                      <p className="text-sm font-medium text-gray-900">New Lead</p>
                      <p className="text-sm text-gray-500">Global Tech Inc. added by Sarah Johnson</p>
                      <p className="text-xs text-gray-400 mt-1">5 hours ago</p>
                    </div>
                  </div>
                </li>
                <li className="pb-4 border-b border-gray-200 last:border-0 last:pb-0">
                  <div className="flex">
                    <div className="flex-shrink-0">
                      <div className="h-8 w-8 rounded-full bg-yellow-100 flex items-center justify-center">
                        <svg className="h-4 w-4 text-yellow-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                        </svg>
                      </div>
                    </div>
                    <div className="ml-3">
                      <p className="text-sm font-medium text-gray-900">Task Completed</p>
                      <p className="text-sm text-gray-500">Follow-up call with Beta Client completed</p>
                      <p className="text-xs text-gray-400 mt-1">Yesterday</p>
                    </div>
                  </div>
                </li>
              </ul>
            </div>
          </div>
        </div>
      </div>
    </Layout>
  )
}

export default ReportsPage