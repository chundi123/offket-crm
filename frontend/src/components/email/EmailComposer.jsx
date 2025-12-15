import React, { useState } from 'react'
import emailApi from '../../api/emailApi'
import Button from '../ui/Button'

const EmailComposer = ({ contact, onSend, onCancel }) => {
  const [emailData, setEmailData] = useState({
    to: contact?.email || '',
    subject: '',
    body: ''
  })
  const [loading, setLoading] = useState(false)

  const handleInputChange = (e) => {
    setEmailData({
      ...emailData,
      [e.target.name]: e.target.value
    })
  }

  const handleSend = async (e) => {
    e.preventDefault()
    setLoading(true)
    try {
      await emailApi.sendEmail(emailData)
      if (onSend) onSend()
    } catch (error) {
      console.error('Failed to send email:', error)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center p-4 z-50">
      <div className="bg-white rounded-lg shadow-xl w-full max-w-2xl">
        <div className="px-6 py-4 border-b border-gray-200">
          <h3 className="text-lg font-medium text-gray-900">Compose Email</h3>
        </div>
        
        <form onSubmit={handleSend}>
          <div className="p-6 space-y-4">
            <div>
              <label htmlFor="to" className="form-label">
                To
              </label>
              <input
                type="email"
                id="to"
                name="to"
                value={emailData.to}
                onChange={handleInputChange}
                className="form-input"
                required
              />
            </div>
            
            <div>
              <label htmlFor="subject" className="form-label">
                Subject
              </label>
              <input
                type="text"
                id="subject"
                name="subject"
                value={emailData.subject}
                onChange={handleInputChange}
                className="form-input"
                required
              />
            </div>
            
            <div>
              <label htmlFor="body" className="form-label">
                Message
              </label>
              <textarea
                id="body"
                name="body"
                rows={8}
                value={emailData.body}
                onChange={handleInputChange}
                className="form-input"
                required
              />
            </div>
          </div>
          
          <div className="px-6 py-4 bg-gray-50 flex justify-end space-x-3">
            <Button type="button" variant="secondary" onClick={onCancel} disabled={loading}>
              Cancel
            </Button>
            <Button type="submit" disabled={loading}>
              {loading ? 'Sending...' : 'Send Email'}
            </Button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default EmailComposer