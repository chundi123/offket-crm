import React, { useState, useEffect } from 'react'
import emailApi from '../../api/emailApi'
import Button from '../ui/Button'

const EmailIntegration = () => {
  const [emailStatus, setEmailStatus] = useState(null)
  const [loading, setLoading] = useState(false)
  const [formData, setFormData] = useState({
    provider: 'gmail',
    email: '',
    password: ''
  })

  useEffect(() => {
    fetchEmailStatus()
  }, [])

  const fetchEmailStatus = async () => {
    try {
      const response = await emailApi.getEmailStatus()
      setEmailStatus(response.data)
    } catch (error) {
      console.error('Failed to fetch email status:', error)
    }
  }

  const handleInputChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    })
  }

  const handleConnect = async (e) => {
    e.preventDefault()
    setLoading(true)
    try {
      await emailApi.connectEmail(formData.provider, {
        email: formData.email,
        password: formData.password
      })
      fetchEmailStatus()
    } catch (error) {
      console.error('Failed to connect email:', error)
    } finally {
      setLoading(false)
    }
  }

  const handleDisconnect = async (provider) => {
    setLoading(true)
    try {
      await emailApi.disconnectEmail(provider)
      fetchEmailStatus()
    } catch (error) {
      console.error('Failed to disconnect email:', error)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="crm-card">
      <div className="crm-card-header">
        <h3 className="text-lg font-medium text-gray-900">Email Integration</h3>
      </div>
      <div className="crm-card-body">
        {emailStatus ? (
          <div className="space-y-4">
            <div className="flex items-center justify-between">
              <div>
                <h4 className="font-medium text-gray-900">Connected Accounts</h4>
                <p className="text-sm text-gray-500">
                  {emailStatus.connectedAccounts.length} account(s) connected
                </p>
              </div>
              <Button
                onClick={() => handleDisconnect(emailStatus.connectedAccounts[0]?.provider)}
                variant="danger"
                size="sm"
                disabled={loading}
              >
                {loading ? 'Disconnecting...' : 'Disconnect'}
              </Button>
            </div>
            
            <div className="bg-gray-50 rounded-lg p-4">
              {emailStatus.connectedAccounts.map((account, index) => (
                <div key={index} className="flex items-center">
                  <div className="flex-shrink-0 h-10 w-10 rounded-full bg-blue-100 flex items-center justify-center">
                    <span className="text-blue-600 font-medium">
                      {account.provider.charAt(0).toUpperCase()}
                    </span>
                  </div>
                  <div className="ml-3">
                    <p className="text-sm font-medium text-gray-900">{account.email}</p>
                    <p className="text-sm text-gray-500">
                      Connected on {new Date(account.connectedAt).toLocaleDateString()}
                    </p>
                  </div>
                </div>
              ))}
            </div>
          </div>
        ) : (
          <form onSubmit={handleConnect} className="space-y-4">
            <div>
              <label htmlFor="provider" className="form-label">
                Email Provider
              </label>
              <select
                id="provider"
                name="provider"
                value={formData.provider}
                onChange={handleInputChange}
                className="form-input"
              >
                <option value="gmail">Gmail</option>
                <option value="outlook">Outlook</option>
              </select>
            </div>
            
            <div>
              <label htmlFor="email" className="form-label">
                Email Address
              </label>
              <input
                type="email"
                id="email"
                name="email"
                value={formData.email}
                onChange={handleInputChange}
                className="form-input"
                required
              />
            </div>
            
            <div>
              <label htmlFor="password" className="form-label">
                Password
              </label>
              <input
                type="password"
                id="password"
                name="password"
                value={formData.password}
                onChange={handleInputChange}
                className="form-input"
                required
              />
            </div>
            
            <div className="flex justify-end">
              <Button type="submit" disabled={loading}>
                {loading ? 'Connecting...' : 'Connect Email'}
              </Button>
            </div>
          </form>
        )}
      </div>
    </div>
  )
}

export default EmailIntegration