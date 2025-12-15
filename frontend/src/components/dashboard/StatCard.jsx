import React from 'react'

const StatCard = ({ title, value, change, icon: Icon, color = 'blue' }) => {
  const colorClasses = {
    blue: 'bg-blue-100 text-blue-600',
    green: 'bg-green-100 text-green-600',
    yellow: 'bg-yellow-100 text-yellow-600',
    red: 'bg-red-100 text-red-600',
    purple: 'bg-purple-100 text-purple-600'
  }

  const borderColorClasses = {
    blue: 'border-l-4 border-blue-500',
    green: 'border-l-4 border-green-500',
    yellow: 'border-l-4 border-yellow-500',
    red: 'border-l-4 border-red-500',
    purple: 'border-l-4 border-purple-500'
  }

  const trendColorClasses = {
    up: 'text-green-600',
    down: 'text-red-600'
  }

  const trendIcon = change > 0 ? (
    <svg className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 15l7-7 7 7" />
    </svg>
  ) : (
    <svg className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 9l-7 7-7-7" />
    </svg>
  )

  return (
    <div className={`overflow-hidden rounded-lg bg-white shadow crm-card ${borderColorClasses[color]}`}>
      <div className="p-5">
        <div className="flex items-center">
          <div className="flex-shrink-0">
            <div className={`rounded-md p-3 ${colorClasses[color]}`}>
              {Icon && <Icon className="h-6 w-6" />}
            </div>
          </div>
          <div className="ml-5 w-0 flex-1">
            <dl>
              <dt className="truncate text-sm font-medium text-gray-500">
                {title}
              </dt>
              <dd className="flex items-baseline justify-between">
                <div className="text-2xl font-bold text-gray-900">
                  {value}
                </div>
                {change !== undefined && (
                  <div className={`flex items-center text-sm font-semibold ${change > 0 ? trendColorClasses.up : trendColorClasses.down}`}>
                    {trendIcon}
                    <span className="ml-1">
                      {Math.abs(change)}%
                    </span>
                  </div>
                )}
              </dd>
            </dl>
          </div>
        </div>
      </div>
    </div>
  )
}

export default StatCard