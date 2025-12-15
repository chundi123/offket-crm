import React, { useState } from 'react'
import { useSelector } from 'react-redux'
import { Link } from 'react-router-dom'
import Layout from '../../components/layout/Layout'
import Button from '../../components/ui/Button'

const SettingsPage = () => {
  const { user } = useSelector(state => state.auth)
  const [formData, setFormData] = useState({
    name: user?.name || '',
    email: user?.email || '',
    notifications: {
      email: true,
      push: false,
      sms: false
    }
  })

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target
    if (name.startsWith('notifications.')) {
      const notificationType = name.split('.')[1]
      setFormData({
        ...formData,
        notifications: {
          ...formData.notifications,
          [notificationType]: checked
        }
      })
    } else {
      setFormData({
        ...formData,
        [name]: value
      })
    }
  }

  const handleSubmit = (e) => {
    e.preventDefault()
    // In a real app, you would send this data to your API
    console.log('Saving settings:', formData)
    alert('Settings saved successfully!')
  }

  return (
    <Layout>
      <div className="px-4 md:px-6">
        <div className="mb-6">
          <h1 className="text-2xl font-bold text-gray-900">Settings</h1>
          <p className="mt-1 text-sm text-gray-600">
            Manage your account settings and preferences
          </p>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <div className="lg:col-span-2 space-y-6">
            <div className="bg-white shadow rounded-lg crm-card">
              <div className="px-4 py-5 sm:px-6 border-b border-gray-200 crm-card-header">
                <h3 className="text-lg font-medium text-gray-900">Profile Settings</h3>
              </div>
              
              <div className="px-4 py-5 sm:px-6 crm-card-body">
                <form onSubmit={handleSubmit} className="space-y-6">
                  <div>
                    <label htmlFor="name" className="form-label">
                      Full Name
                    </label>
                    <div className="mt-1">
                      <input
                        type="text"
                        name="name"
                        id="name"
                        value={formData.name}
                        onChange={handleChange}
                        className="form-input"
                      />
                    </div>
                  </div>

                  <div>
                    <label htmlFor="email" className="form-label">
                      Email Address
                    </label>
                    <div className="mt-1">
                      <input
                        type="email"
                        name="email"
                        id="email"
                        value={formData.email}
                        onChange={handleChange}
                        className="form-input"
                      />
                    </div>
                  </div>

                  <div>
                    <fieldset>
                      <legend className="text-base font-medium text-gray-900">Notifications</legend>
                      <div className="mt-4 space-y-4">
                        <div className="relative flex items-start">
                          <div className="flex items-center h-5">
                            <input
                              id="notifications-email"
                              name="notifications.email"
                              type="checkbox"
                              checked={formData.notifications.email}
                              onChange={handleChange}
                              className="focus:ring-blue-500 h-4 w-4 text-blue-600 border-gray-300 rounded"
                            />
                          </div>
                          <div className="ml-3 text-sm">
                            <label htmlFor="notifications-email" className="font-medium text-gray-700">
                              Email
                            </label>
                            <p className="text-gray-500">Receive email notifications</p>
                          </div>
                        </div>
                        <div className="relative flex items-start">
                          <div className="flex items-center h-5">
                            <input
                              id="notifications-push"
                              name="notifications.push"
                              type="checkbox"
                              checked={formData.notifications.push}
                              onChange={handleChange}
                              className="focus:ring-blue-500 h-4 w-4 text-blue-600 border-gray-300 rounded"
                            />
                          </div>
                          <div className="ml-3 text-sm">
                            <label htmlFor="notifications-push" className="font-medium text-gray-700">
                              Push
                            </label>
                            <p className="text-gray-500">Receive push notifications</p>
                          </div>
                        </div>
                        <div className="relative flex items-start">
                          <div className="flex items-center h-5">
                            <input
                              id="notifications-sms"
                              name="notifications.sms"
                              type="checkbox"
                              checked={formData.notifications.sms}
                              onChange={handleChange}
                              className="focus:ring-blue-500 h-4 w-4 text-blue-600 border-gray-300 rounded"
                            />
                          </div>
                          <div className="ml-3 text-sm">
                            <label htmlFor="notifications-sms" className="font-medium text-gray-700">
                              SMS
                            </label>
                            <p className="text-gray-500">Receive SMS notifications</p>
                          </div>
                        </div>
                      </div>
                    </fieldset>
                  </div>

                  <div className="flex justify-end">
                    <Button type="submit" variant="primary">
                      Save Changes
                    </Button>
                  </div>
                </form>
              </div>
            </div>
          </div>
          
          <div className="space-y-6">
            <div className="bg-white shadow rounded-lg crm-card">
              <div className="px-4 py-5 sm:px-6 border-b border-gray-200 crm-card-header">
                <h3 className="text-lg font-medium text-gray-900">Integrations</h3>
              </div>
              
              <div className="px-4 py-5 sm:px-6 crm-card-body">
                <div className="space-y-4">
                  <Link to="/email-settings" className="block">
                    <div className="flex items-center p-4 rounded-lg hover:bg-gray-50 transition-colors">
                      <div className="flex-shrink-0 h-10 w-10 rounded-md bg-blue-100 flex items-center justify-center">
                        <svg className="h-6 w-6 text-blue-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M3 8l7.89 5.26a2 2 0 002.22 0L21 8M5 19h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z" />
                        </svg>
                      </div>
                      <div className="ml-4">
                        <h4 className="text-sm font-medium text-gray-900">Email Integration</h4>
                        <p className="text-sm text-gray-500">Connect Gmail or Outlook</p>
                      </div>
                      <div className="ml-auto">
                        <svg className="h-5 w-5 text-gray-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5l7 7-7 7" />
                        </svg>
                      </div>
                    </div>
                  </Link>
                </div>
              </div>
            </div>
            
            <div className="bg-white shadow rounded-lg crm-card">
              <div className="px-4 py-5 sm:px-6 border-b border-gray-200 crm-card-header">
                <h3 className="text-lg font-medium text-gray-900">Preferences</h3>
              </div>
              
              <div className="px-4 py-5 sm:px-6 crm-card-body">
                <div className="prose prose-sm text-gray-600">
                  <p>
                    Customize your CRM experience with personal preferences.
                  </p>
                  <p className="mt-2">
                    Adjust timezone, language, and other display settings.
                  </p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </Layout>
  )
}

export default SettingsPage