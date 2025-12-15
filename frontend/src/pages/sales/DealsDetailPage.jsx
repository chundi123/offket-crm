import React, { useEffect, useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { useDispatch, useSelector } from 'react-redux'
import Layout from '../../components/layout/Layout'
import Button from '../../components/ui/Button'
import Loader from '../../components/ui/Loader'
import Card from '../../components/ui/Card'

const DealsDetailPage = () => {
  const { id } = useParams()
  const dispatch = useDispatch()
  const { deals } = useSelector(state => state.deals)
  
  const [loading, setLoading] = useState(false)
  const [deal, setDeal] = useState(null)

  useEffect(() => {
    // Fetch deal by ID
    if (deals && deals.length > 0) {
      const foundDeal = deals.find(d => d.id === parseInt(id))
      if (foundDeal) {
        setDeal(foundDeal)
      }
    }
  }, [id, deals])

  if (loading && !deal) {
    return (
      <Layout>
        <div className="flex justify-center items-center h-64">
          <Loader size="lg" />
        </div>
      </Layout>
    )
  }

  if (!deal) {
    return (
      <Layout>
        <div className="px-4 md:px-6">
          <div className="rounded-md bg-yellow-50 p-4">
            <div className="text-sm text-yellow-700">
              Deal not found
            </div>
          </div>
        </div>
      </Layout>
    )
  }

  return (
    <Layout>
      <div className="px-4 md:px-6">
        <div className="mb-6">
          <Link to="/deals" className="text-sm text-gray-500 hover:text-gray-700 mb-2 inline-block">
            ← Back to Deals
          </Link>
          <h1 className="text-2xl font-bold text-gray-900">Deal Details</h1>
          <p className="mt-1 text-sm text-gray-500">
            View and manage deal information
          </p>
        </div>

        <div className="bg-white shadow rounded-lg">
          <div className="px-4 py-5 sm:px-6 border-b border-gray-200">
            <div className="flex flex-col md:flex-row md:items-center md:justify-between">
              <div>
                <h3 className="text-lg font-medium text-gray-900">{deal.title || deal.name}</h3>
                <p className="mt-1 text-sm text-gray-500">
                  {deal.stage || 'No stage set'}
                </p>
              </div>
              <div className="mt-4 md:mt-0">
                <Button variant="primary">
                  Edit Deal
                </Button>
              </div>
            </div>
          </div>
          
          <div className="px-4 py-5 sm:px-6">
            <dl className="grid grid-cols-1 gap-x-4 gap-y-6 sm:grid-cols-2">
              <div>
                <dt className="text-sm font-medium text-gray-500">Amount</dt>
                <dd className="mt-1 text-sm text-gray-900">
                  ${deal.amount ? deal.amount.toLocaleString() : '0.00'}
                </dd>
              </div>
              <div>
                <dt className="text-sm font-medium text-gray-500">Stage</dt>
                <dd className="mt-1 text-sm text-gray-900">{deal.stage || 'N/A'}</dd>
              </div>
              <div>
                <dt className="text-sm font-medium text-gray-500">Probability</dt>
                <dd className="mt-1 text-sm text-gray-900">{deal.probability || 0}%</dd>
              </div>
              <div>
                <dt className="text-sm font-medium text-gray-500">Owner</dt>
                <dd className="mt-1 text-sm text-gray-900">{deal.owner?.name || 'Unassigned'}</dd>
              </div>
            </dl>
          </div>
        </div>
      </div>
    </Layout>
  )
}

export default DealsDetailPage

