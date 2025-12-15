import React, { useEffect, useState } from 'react'
import { useParams, Link, useNavigate } from 'react-router-dom'
import Layout from '../../components/layout/Layout'
import Button from '../../components/ui/Button'
import Loader from '../../components/ui/Loader'
import contactApi from '../../api/contactApi'
import Toast from '../../components/ui/Toast'

const ContactsDetailPage = () => {
  const { id } = useParams()
  const navigate = useNavigate()
  
  const [loading, setLoading] = useState(true)
  const [contact, setContact] = useState(null)
  const [toast, setToast] = useState({ show: false, message: '', type: 'success' })

  useEffect(() => {
    const fetchContact = async () => {
      try {
        setLoading(true)
        const response = await contactApi.getById(id)
        setContact(response.data)
      } catch (error) {
        console.error('Error fetching contact:', error)
        setToast({ 
          show: true, 
          message: error?.response?.data?.message || 'Failed to load contact', 
          type: 'error' 
        })
        // Redirect to contacts list after a delay if contact not found
        setTimeout(() => {
          navigate('/contacts')
        }, 2000)
      } finally {
        setLoading(false)
      }
    }

    if (id) {
      fetchContact()
    }
  }, [id, navigate])

  if (loading && !contact) {
    return (
      <Layout>
        <div className="flex justify-center items-center h-64">
          <Loader size="lg" />
        </div>
      </Layout>
    )
  }

  if (!contact) {
    return (
      <Layout>
        <div className="px-4 md:px-6">
          <div className="rounded-md bg-yellow-50 p-4">
            <div className="text-sm text-yellow-700">
              Contact not found
            </div>
          </div>
        </div>
      </Layout>
    )
  }

  return (
    <Layout>
      <div className="px-4 md:px-6 py-6">
        <div className="mb-6">
          <Link to="/contacts" className="text-sm text-gray-500 dark:text-gray-400 hover:text-gray-700 dark:hover:text-gray-300 mb-2 inline-block">
            ← Back to Contacts
          </Link>
          <h1 className="text-2xl font-bold text-gray-900 dark:text-white">Contact Details</h1>
          <p className="mt-1 text-sm text-gray-500 dark:text-gray-400">
            View and manage contact information
          </p>
        </div>

        <div className="bg-white dark:bg-gray-800 shadow rounded-lg border border-gray-200 dark:border-gray-700">
          <div className="px-4 py-5 sm:px-6 border-b border-gray-200 dark:border-gray-700">
            <div className="flex flex-col md:flex-row md:items-center md:justify-between">
              <div>
                <h3 className="text-lg font-medium text-gray-900 dark:text-white">{contact.name}</h3>
                <p className="mt-1 text-sm text-gray-500 dark:text-gray-400">{contact.company || 'No company'}</p>
              </div>
              <div className="mt-4 md:mt-0">
                <Button 
                  variant="primary"
                  onClick={() => navigate(`/contacts/${id}?action=edit`)}
                >
                  Edit Contact
                </Button>
              </div>
            </div>
          </div>
          
          <div className="px-4 py-5 sm:px-6">
            <dl className="grid grid-cols-1 gap-x-4 gap-y-6 sm:grid-cols-2">
              <div>
                <dt className="text-sm font-medium text-gray-500 dark:text-gray-400">Email</dt>
                <dd className="mt-1 text-sm text-gray-900 dark:text-white">{contact.email || 'N/A'}</dd>
              </div>
              <div>
                <dt className="text-sm font-medium text-gray-500 dark:text-gray-400">Phone</dt>
                <dd className="mt-1 text-sm text-gray-900 dark:text-white">{contact.phone || 'N/A'}</dd>
              </div>
              <div>
                <dt className="text-sm font-medium text-gray-500 dark:text-gray-400">Company</dt>
                <dd className="mt-1 text-sm text-gray-900 dark:text-white">{contact.company || 'N/A'}</dd>
              </div>
              <div>
                <dt className="text-sm font-medium text-gray-500 dark:text-gray-400">Job Title</dt>
                <dd className="mt-1 text-sm text-gray-900 dark:text-white">{contact.jobTitle || 'N/A'}</dd>
              </div>
              <div>
                <dt className="text-sm font-medium text-gray-500 dark:text-gray-400">Status</dt>
                <dd className="mt-1 text-sm text-gray-900 dark:text-white">{contact.status || 'N/A'}</dd>
              </div>
              <div>
                <dt className="text-sm font-medium text-gray-500 dark:text-gray-400">Owner</dt>
                <dd className="mt-1 text-sm text-gray-900 dark:text-white">{contact.owner?.name || contact.owner?.username || 'Unassigned'}</dd>
              </div>
            </dl>
          </div>
        </div>
      </div>

      <Toast
        isVisible={toast.show}
        message={toast.message}
        type={toast.type}
        onClose={() => setToast({ ...toast, show: false })}
      />
    </Layout>
  )
}

export default ContactsDetailPage

