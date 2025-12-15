import React, { useState, useEffect } from 'react'
import Layout from '../../components/layout/Layout'
import Button from '../../components/ui/Button'
import Card from '../../components/ui/Card'
import Loader from '../../components/ui/Loader'
import {
  PlusIcon,
  FunnelIcon,
  ArrowPathIcon,
  EllipsisVerticalIcon
} from '@heroicons/react/24/outline'

const DealPipeline = () => {
  const [loading, setLoading] = useState(false)
  const [pipelineData, setPipelineData] = useState([])
  const [filterOpen, setFilterOpen] = useState(false)

  // Mock data for pipeline stages
  const pipelineStages = [
    {
      id: 1,
      name: 'Prospecting',
      deals: [
        { id: 1, name: 'ABC Corporation', value: 25000, probability: 20, company: 'ABC Corp', contact: 'John Doe' },
        { id: 2, name: 'XYZ Industries', value: 18000, probability: 25, company: 'XYZ Industries', contact: 'Jane Smith' }
      ],
      totalValue: 43000
    },
    {
      id: 2,
      name: 'Qualification',
      deals: [
        { id: 3, name: 'Tech Solutions', value: 32000, probability: 50, company: 'Tech Solutions Inc', contact: 'Bob Johnson' },
        { id: 4, name: 'Global Services', value: 15000, probability: 45, company: 'Global Services Ltd', contact: 'Alice Williams' }
      ],
      totalValue: 47000
    },
    {
      id: 3,
      name: 'Proposal',
      deals: [
        { id: 5, name: 'Innovation Labs', value: 45000, probability: 70, company: 'Innovation Labs', contact: 'Charlie Brown' }
      ],
      totalValue: 45000
    },
    {
      id: 4,
      name: 'Negotiation',
      deals: [
        { id: 6, name: 'Future Enterprises', value: 60000, probability: 85, company: 'Future Enterprises', contact: 'Diana Miller' }
      ],
      totalValue: 60000
    },
    {
      id: 5,
      name: 'Closed Won',
      deals: [
        { id: 7, name: 'Alpha Partners', value: 35000, probability: 100, company: 'Alpha Partners', contact: 'Ethan Davis' }
      ],
      totalValue: 35000
    }
  ]

  useEffect(() => {
    setLoading(true)
    // Simulate API call
    setTimeout(() => {
      setPipelineData(pipelineStages)
      setLoading(false)
    }, 800)
  }, [])

  const handleDragStart = (e, dealId, fromStageId) => {
    e.dataTransfer.setData('dealId', dealId)
    e.dataTransfer.setData('fromStageId', fromStageId)
  }

  const handleDragOver = (e) => {
    e.preventDefault()
  }

  const handleDrop = (e, toStageId) => {
    e.preventDefault()
    const dealId = e.dataTransfer.getData('dealId')
    const fromStageId = e.dataTransfer.getData('fromStageId')
    
    // In a real app, you would update the deal's stage via an API call
    console.log(`Moving deal ${dealId} from stage ${fromStageId} to ${toStageId}`)
  }

  return (
    <Layout>
      <div className="px-4 md:px-6 py-6">
        <div className="mb-6 flex flex-col md:flex-row md:items-center md:justify-between">
          <div>
            <h1 className="text-2xl font-bold text-gray-900 dark:text-white">Deal Pipeline</h1>
            <p className="mt-1 text-sm text-gray-600 dark:text-gray-400">
              Track and manage deals through different stages of the sales process
            </p>
          </div>
          <div className="mt-4 flex space-x-3 md:mt-0">
            <Button variant="outline" icon={<FunnelIcon className="h-5 w-5" />}>
              Filter
            </Button>
            <Button variant="outline" icon={<ArrowPathIcon className="h-5 w-5" />}>
              Refresh
            </Button>
            <Button variant="primary" icon={<PlusIcon className="h-5 w-5" />}>
              Add Deal
            </Button>
          </div>
        </div>

        {loading ? (
          <div className="flex justify-center items-center h-64">
            <Loader size="lg" />
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-6">
            {pipelineData.map((stage) => (
              <div 
                key={stage.id}
                className="bg-gray-50 dark:bg-gray-800 rounded-lg p-4"
                onDragOver={handleDragOver}
                onDrop={(e) => handleDrop(e, stage.id)}
              >
                <div className="flex items-center justify-between mb-4">
                  <h3 className="font-medium text-gray-900 dark:text-white">{stage.name}</h3>
                  <span className="text-sm text-gray-500 dark:text-gray-400">
                    ${stage.totalValue.toLocaleString()}
                  </span>
                </div>
                
                <div className="space-y-3">
                  {stage.deals.map((deal) => (
                    <Card 
                      key={deal.id}
                      className="cursor-move hover:shadow-md transition-shadow"
                      draggable
                      onDragStart={(e) => handleDragStart(e, deal.id, stage.id)}
                    >
                      <div className="flex items-start justify-between">
                        <div>
                          <h4 className="font-medium text-gray-900 dark:text-white text-sm">{deal.name}</h4>
                          <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">{deal.company}</p>
                        </div>
                        <button className="text-gray-400 hover:text-gray-600 dark:hover:text-gray-300">
                          <EllipsisVerticalIcon className="h-4 w-4" />
                        </button>
                      </div>
                      
                      <div className="mt-3 flex items-center justify-between">
                        <span className="text-sm font-medium text-gray-900 dark:text-white">
                          ${deal.value.toLocaleString()}
                        </span>
                        <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-400">
                          {deal.probability}%
                        </span>
                      </div>
                      
                      <div className="mt-2 flex items-center text-xs text-gray-500 dark:text-gray-400">
                        <span>Contact: {deal.contact}</span>
                      </div>
                    </Card>
                  ))}
                  
                  {stage.deals.length === 0 && (
                    <div className="text-center py-8 text-gray-500 dark:text-gray-400">
                      <p className="text-sm">No deals in this stage</p>
                    </div>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </Layout>
  )
}

export default DealPipeline