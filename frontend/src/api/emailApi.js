import axiosInstance from './axiosInstance'

const emailApi = {
  // Connect to email service
  connectEmail: (provider, credentials) => {
    return axiosInstance.post('/email/connect', { provider, credentials })
  },

  // Disconnect from email service
  disconnectEmail: (provider) => {
    return axiosInstance.delete(`/email/disconnect/${provider}`)
  },

  // Get email connection status
  getEmailStatus: () => {
    return axiosInstance.get('/email/status')
  },

  // Send email
  sendEmail: (emailData) => {
    return axiosInstance.post('/email/send', emailData)
  },

  // Get emails for a contact
  getContactEmails: (contactId) => {
    return axiosInstance.get(`/email/contact/${contactId}`)
  },

  // Sync emails
  syncEmails: () => {
    return axiosInstance.post('/email/sync')
  }
}

export default emailApi