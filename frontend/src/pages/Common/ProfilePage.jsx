import React, { useState } from 'react'
import { useSelector } from 'react-redux'
import Layout from '../../components/layout/Layout'
import Button from '../../components/ui/Button'
import Card from '../../components/ui/Card'
import Avatar from '../../components/ui/Avatar'
import {
  CameraIcon,
  UserIcon,
  EnvelopeIcon,
  PhoneIcon,
  BuildingOfficeIcon,
  CalendarIcon,
  KeyIcon
} from '@heroicons/react/24/outline'

const ProfilePage = () => {
  const { user } = useSelector(state => state.auth)
  const [editing, setEditing] = useState(false)
  const [formData, setFormData] = useState({
    name: user?.username || '',
    email: user?.email || '',
    phone: '+1 (555) 123-4567',
    department: 'Sales',
    position: 'Senior Sales Representative',
    joinDate: '2022-03-15'
  })

  const handleChange = (e) => {
    const { name, value } = e.target
    setFormData(prev => ({
      ...prev,
      [name]: value
    }))
  }

  const handleSubmit = (e) => {
    e.preventDefault()
    // In a real app, you would submit the form data to an API
    console.log('Profile updated:', formData)
    setEditing(false)
  }

  return (
    <Layout>
      <div className="px-4 md:px-6 py-6">
        <div className="mb-6">
          <h1 className="text-2xl font-bold text-gray-900 dark:text-white">Profile</h1>
          <p className="mt-1 text-sm text-gray-600 dark:text-gray-400">
            Manage your personal information and preferences
          </p>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Profile Info */}
          <div className="lg:col-span-1">
            <Card className="text-center">
              <div className="relative inline-block">
                <Avatar 
                  name={user?.username || 'User'} 
                  size="xl" 
                />
                <button className="absolute bottom-0 right-0 bg-white dark:bg-gray-800 rounded-full p-1 shadow-md">
                  <CameraIcon className="h-4 w-4 text-gray-600 dark:text-gray-300" />
                </button>
              </div>
              
              <div className="mt-4">
                <h3 className="text-lg font-medium text-gray-900 dark:text-white">{user?.username}</h3>
                <p className="text-sm text-gray-500 dark:text-gray-400">{user?.email}</p>
                <p className="mt-1 text-sm text-gray-500 dark:text-gray-400 capitalize">
                  {user?.roles?.map(role => role.toLowerCase()).join(', ') || 'User'}
                </p>
              </div>
              
              <div className="mt-6 border-t border-gray-200 dark:border-gray-700 pt-6">
                <div className="space-y-4">
                  <div className="flex items-center">
                    <BuildingOfficeIcon className="h-5 w-5 text-gray-400 dark:text-gray-500" />
                    <div className="ml-3 text-sm">
                      <p className="text-gray-500 dark:text-gray-400">Department</p>
                      <p className="text-gray-900 dark:text-white">{formData.department}</p>
                    </div>
                  </div>
                  
                  <div className="flex items-center">
                    <UserIcon className="h-5 w-5 text-gray-400 dark:text-gray-500" />
                    <div className="ml-3 text-sm">
                      <p className="text-gray-500 dark:text-gray-400">Position</p>
                      <p className="text-gray-900 dark:text-white">{formData.position}</p>
                    </div>
                  </div>
                  
                  <div className="flex items-center">
                    <CalendarIcon className="h-5 w-5 text-gray-400 dark:text-gray-500" />
                    <div className="ml-3 text-sm">
                      <p className="text-gray-500 dark:text-gray-400">Join Date</p>
                      <p className="text-gray-900 dark:text-white">{formData.joinDate}</p>
                    </div>
                  </div>
                </div>
              </div>
            </Card>
          </div>
          
          {/* Profile Form */}
          <div className="lg:col-span-2">
            <Card>
              <div className="flex items-center justify-between">
                <h3 className="text-lg font-medium text-gray-900 dark:text-white">Personal Information</h3>
                <Button 
                  variant={editing ? "outline" : "primary"}
                  onClick={() => setEditing(!editing)}
                >
                  {editing ? 'Cancel' : 'Edit Profile'}
                </Button>
              </div>
              
              <form onSubmit={handleSubmit} className="mt-6 space-y-6">
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  <div>
                    <label htmlFor="name" className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
                      Full Name
                    </label>
                    {editing ? (
                      <input
                        type="text"
                        id="name"
                        name="name"
                        value={formData.name}
                        onChange={handleChange}
                        className="appearance-none block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-md shadow-sm placeholder-gray-400 dark:placeholder-gray-500 focus:outline-none focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:text-white sm:text-sm"
                      />
                    ) : (
                      <p className="text-gray-900 dark:text-white">{formData.name}</p>
                    )}
                  </div>
                  
                  <div>
                    <label htmlFor="email" className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
                      Email Address
                    </label>
                    {editing ? (
                      <input
                        type="email"
                        id="email"
                        name="email"
                        value={formData.email}
                        onChange={handleChange}
                        className="appearance-none block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-md shadow-sm placeholder-gray-400 dark:placeholder-gray-500 focus:outline-none focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:text-white sm:text-sm"
                      />
                    ) : (
                      <p className="text-gray-900 dark:text-white">{formData.email}</p>
                    )}
                  </div>
                  
                  <div>
                    <label htmlFor="phone" className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
                      Phone Number
                    </label>
                    {editing ? (
                      <input
                        type="tel"
                        id="phone"
                        name="phone"
                        value={formData.phone}
                        onChange={handleChange}
                        className="appearance-none block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-md shadow-sm placeholder-gray-400 dark:placeholder-gray-500 focus:outline-none focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:text-white sm:text-sm"
                      />
                    ) : (
                      <p className="text-gray-900 dark:text-white">{formData.phone}</p>
                    )}
                  </div>
                  
                  <div>
                    <label htmlFor="department" className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
                      Department
                    </label>
                    {editing ? (
                      <input
                        type="text"
                        id="department"
                        name="department"
                        value={formData.department}
                        onChange={handleChange}
                        className="appearance-none block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-md shadow-sm placeholder-gray-400 dark:placeholder-gray-500 focus:outline-none focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:text-white sm:text-sm"
                      />
                    ) : (
                      <p className="text-gray-900 dark:text-white">{formData.department}</p>
                    )}
                  </div>
                  
                  <div>
                    <label htmlFor="position" className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
                      Position
                    </label>
                    {editing ? (
                      <input
                        type="text"
                        id="position"
                        name="position"
                        value={formData.position}
                        onChange={handleChange}
                        className="appearance-none block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-md shadow-sm placeholder-gray-400 dark:placeholder-gray-500 focus:outline-none focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:text-white sm:text-sm"
                      />
                    ) : (
                      <p className="text-gray-900 dark:text-white">{formData.position}</p>
                    )}
                  </div>
                  
                  <div>
                    <label htmlFor="joinDate" className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
                      Join Date
                    </label>
                    {editing ? (
                      <input
                        type="date"
                        id="joinDate"
                        name="joinDate"
                        value={formData.joinDate}
                        onChange={handleChange}
                        className="appearance-none block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-md shadow-sm placeholder-gray-400 dark:placeholder-gray-500 focus:outline-none focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:text-white sm:text-sm"
                      />
                    ) : (
                      <p className="text-gray-900 dark:text-white">{formData.joinDate}</p>
                    )}
                  </div>
                </div>
                
                {editing && (
                  <div className="flex justify-end">
                    <Button
                      type="submit"
                      variant="primary"
                    >
                      Save Changes
                    </Button>
                  </div>
                )}
              </form>
            </Card>
            
            <Card className="mt-6">
              <div className="flex items-center justify-between">
                <h3 className="text-lg font-medium text-gray-900 dark:text-white">Security</h3>
                <Button variant="outline" icon={<KeyIcon className="h-5 w-5" />}>
                  Change Password
                </Button>
              </div>
              
              <div className="mt-4">
                <p className="text-sm text-gray-600 dark:text-gray-400">
                  Last password change: 2 months ago
                </p>
                <p className="mt-2 text-sm text-gray-600 dark:text-gray-400">
                  Two-factor authentication is enabled
                </p>
              </div>
            </Card>
          </div>
        </div>
      </div>
    </Layout>
  )
}

export default ProfilePage