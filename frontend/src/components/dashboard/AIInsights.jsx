import React from 'react';
import {
  SparklesIcon,
  LightBulbIcon,
  ExclamationTriangleIcon,
  CheckCircleIcon,
  InformationCircleIcon,
} from '@heroicons/react/24/outline';

/**
 * AI Insights Component
 * Displays AI-generated insights and recommendations
 */
const AIInsights = ({ insights = [], className = '' }) => {
  if (!insights || insights.length === 0) {
    return (
      <div
        className={`bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6 ${className}`}
      >
        <div className="flex items-center">
          <SparklesIcon className="h-5 w-5 text-purple-600 dark:text-purple-400 mr-2" />
          <h3 className="text-lg font-semibold text-gray-900 dark:text-white">
            AI Insights
          </h3>
        </div>
        <p className="mt-2 text-sm text-gray-500 dark:text-gray-400">
          No insights available at this time.
        </p>
      </div>
    );
  }

  const getInsightIcon = (type) => {
    switch (type) {
      case 'success':
        return (
          <CheckCircleIcon className="h-5 w-5 text-green-600 dark:text-green-400" />
        );
      case 'warning':
        return (
          <ExclamationTriangleIcon className="h-5 w-5 text-yellow-600 dark:text-yellow-400" />
        );
      case 'error':
        return (
          <ExclamationTriangleIcon className="h-5 w-5 text-red-600 dark:text-red-400" />
        );
      case 'info':
        return (
          <InformationCircleIcon className="h-5 w-5 text-blue-600 dark:text-blue-400" />
        );
      default:
        return (
          <LightBulbIcon className="h-5 w-5 text-purple-600 dark:text-purple-400" />
        );
    }
  };

  const getInsightBgColor = (type) => {
    switch (type) {
      case 'success':
        return 'bg-green-50 dark:bg-green-900/20 border-green-200 dark:border-green-800';
      case 'warning':
        return 'bg-yellow-50 dark:bg-yellow-900/20 border-yellow-200 dark:border-yellow-800';
      case 'error':
        return 'bg-red-50 dark:bg-red-900/20 border-red-200 dark:border-red-800';
      case 'info':
        return 'bg-blue-50 dark:bg-blue-900/20 border-blue-200 dark:border-blue-800';
      default:
        return 'bg-purple-50 dark:bg-purple-900/20 border-purple-200 dark:border-purple-800';
    }
  };

  return (
    <div
      className={`bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6 ${className}`}
    >
      <div className="flex items-center mb-4">
        <SparklesIcon className="h-5 w-5 text-purple-600 dark:text-purple-400 mr-2" />
        <h3 className="text-lg font-semibold text-gray-900 dark:text-white">
          AI Insights & Recommendations
        </h3>
      </div>

      <div className="space-y-3">
        {insights.map((insight, index) => (
          <div
            key={index}
            className={`p-4 rounded-lg border ${getInsightBgColor(
              insight.type || 'default'
            )}`}
          >
            <div className="flex items-start">
              <div className="flex-shrink-0 mt-0.5">
                {getInsightIcon(insight.type || 'default')}
              </div>
              <div className="ml-3 flex-1">
                <h4 className="text-sm font-medium text-gray-900 dark:text-white">
                  {insight.title}
                </h4>
                <p className="mt-1 text-sm text-gray-600 dark:text-gray-400">
                  {insight.message}
                </p>
                {insight.action && (
                  <div className="mt-2">
                    <button
                      type="button"
                      className="text-xs font-medium text-purple-600 dark:text-purple-400 hover:text-purple-700 dark:hover:text-purple-300"
                    >
                      {insight.action}
                    </button>
                  </div>
                )}
                {insight.metrics && (
                  <div className="mt-2 flex flex-wrap gap-2">
                    {insight.metrics.map((metric, metricIndex) => (
                      <span
                        key={metricIndex}
                        className="inline-flex items-center px-2 py-1 rounded text-xs font-medium bg-white dark:bg-gray-700 text-gray-700 dark:text-gray-300"
                      >
                        {metric}
                      </span>
                    ))}
                  </div>
                )}
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};

export default AIInsights;

