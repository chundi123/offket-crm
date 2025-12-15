import React from 'react';

const KPICard = ({ 
  title, 
  value, 
  change, 
  trend = 'neutral', 
  icon: Icon, 
  iconColor = 'blue',
  description,
  formatValue 
}) => {
  const colorClasses = {
    blue: 'bg-blue-100 text-blue-600 dark:bg-blue-900/30 dark:text-blue-400',
    green: 'bg-green-100 text-green-600 dark:bg-green-900/30 dark:text-green-400',
    yellow: 'bg-yellow-100 text-yellow-600 dark:bg-yellow-900/30 dark:text-yellow-400',
    red: 'bg-red-100 text-red-600 dark:bg-red-900/30 dark:text-red-400',
    purple: 'bg-purple-100 text-purple-600 dark:bg-purple-900/30 dark:text-purple-400',
    indigo: 'bg-indigo-100 text-indigo-600 dark:bg-indigo-900/30 dark:text-indigo-400'
  };

  const borderColorClasses = {
    blue: 'border-l-4 border-blue-500',
    green: 'border-l-4 border-green-500',
    yellow: 'border-l-4 border-yellow-500',
    red: 'border-l-4 border-red-500',
    purple: 'border-l-4 border-purple-500',
    indigo: 'border-l-4 border-indigo-500'
  };

  const trendColorClasses = {
    up: 'text-green-600 dark:text-green-400',
    down: 'text-red-600 dark:text-red-400',
    neutral: 'text-gray-600 dark:text-gray-400'
  };

  const getTrendIcon = () => {
    if (trend === 'up') {
      return (
        <svg className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 15l7-7 7 7" />
        </svg>
      );
    } else if (trend === 'down') {
      return (
        <svg className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 9l-7 7-7-7" />
        </svg>
      );
    }
    return null;
  };

  const displayValue = formatValue ? formatValue(value) : value;
  const displayChange = change !== undefined && change !== null ? Math.abs(change) : null;

  return (
    <div className={`overflow-hidden rounded-lg bg-white dark:bg-gray-800 shadow-sm border border-gray-200 dark:border-gray-700 ${borderColorClasses[iconColor] || borderColorClasses.blue}`}>
      <div className="p-5">
        <div className="flex items-center">
          <div className="flex-shrink-0">
            <div className={`rounded-md p-3 ${colorClasses[iconColor] || colorClasses.blue}`}>
              {Icon && <Icon className="h-6 w-6" />}
            </div>
          </div>
          <div className="ml-5 w-0 flex-1">
            <dl>
              <dt className="truncate text-sm font-medium text-gray-500 dark:text-gray-400">
                {title}
              </dt>
              <dd className="flex items-baseline justify-between">
                <div className="text-2xl font-bold text-gray-900 dark:text-white">
                  {displayValue}
                </div>
                {displayChange !== null && trend !== 'neutral' && (
                  <div className={`flex items-center text-sm font-semibold ${trendColorClasses[trend] || trendColorClasses.neutral}`}>
                    {getTrendIcon()}
                    <span className="ml-1">
                      {displayChange}%
                    </span>
                  </div>
                )}
              </dd>
              {description && (
                <dd className="mt-1 text-xs text-gray-500 dark:text-gray-400">
                  {description}
                </dd>
              )}
            </dl>
          </div>
        </div>
      </div>
    </div>
  );
};

export default KPICard;

