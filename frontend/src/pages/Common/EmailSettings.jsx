import React from 'react'
import Layout from '../../components/layout/Layout'
import EmailIntegration from '../../components/email/EmailIntegration'

const EmailSettings = () => {
  return (
    <Layout>
      <div className="px-4 md:px-6 py-6">
        <div className="mb-6">
          <h1 className="text-2xl font-bold text-gray-900">Email Settings</h1>
          <p className="mt-1 text-sm text-gray-600">
            Connect and manage your email accounts
          </p>
        </div>
        
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <div className="lg:col-span-2">
            <EmailIntegration />
          </div>
          
          <div className="space-y-6">
            <div className="crm-card">
              <div className="crm-card-header">
                <h3 className="text-lg font-medium text-gray-900">Email Integration Guide</h3>
              </div>
              <div className="crm-card-body">
                <div className="prose prose-sm text-gray-600">
                  <p>
                    Connect your email account to automatically log communications with contacts and sync emails.
                  </p>
                  <h4 className="font-medium text-gray-900 mt-4">Supported Providers</h4>
                  <ul className="list-disc pl-5 space-y-1 mt-2">
                    <li>Gmail (Recommended)</li>
                    <li>Outlook/Hotmail</li>
                  </ul>
                  <h4 className="font-medium text-gray-900 mt-4">How it works</h4>
                  <ul className="list-disc pl-5 space-y-1 mt-2">
                    <li>Connect your email account using OAuth (secure)</li>
                    <li>Communications are automatically logged to contact history</li>
                    <li>Send emails directly from the CRM</li>
                    <li>Sync incoming emails with contact records</li>
                  </ul>
                </div>
              </div>
            </div>
            
            <div className="crm-card">
              <div className="crm-card-header">
                <h3 className="text-lg font-medium text-gray-900">Tips</h3>
              </div>
              <div className="crm-card-body">
                <ul className="space-y-2 text-sm text-gray-600">
                  <li className="flex items-start">
                    <svg className="h-5 w-5 text-green-500 mr-2 flex-shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
                    </svg>
                    <span>Use app-specific passwords for Gmail if 2FA is enabled</span>
                  </li>
                  <li className="flex items-start">
                    <svg className="h-5 w-5 text-green-500 mr-2 flex-shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
                    </svg>
                    <span>Check spam folder for verification emails</span>
                  </li>
                  <li className="flex items-start">
                    <svg className="h-5 w-5 text-green-500 mr-2 flex-shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
                    </svg>
                    <span>Review permissions granted to the app</span>
                  </li>
                </ul>
              </div>
            </div>
          </div>
        </div>
      </div>
    </Layout>
  )
}

export default EmailSettings