import React from 'react';
import {
  CheckCircleIcon,
  XCircleIcon,
  InformationCircleIcon,
  ClockIcon,
} from '@heroicons/react/24/solid';
import { formatDistanceToNow } from 'date-fns';

/**
 * ActivityTimeline Component
 * Timeline of activities/events
 */
const ActivityTimeline = ({ activities = [], className = '' }) => {
  if (activities.length === 0) {
    return (
      <div className={`text-center py-8 ${className}`}>
        <p className="text-gray-500 dark:text-gray-400">No activities yet</p>
      </div>
    );
  }

  return (
    <div className={`flow-root ${className}`}>
      <ul className="-mb-8">
        {activities.map((activity, index) => (
          <li key={activity.id || index}>
            <div className="relative pb-8">
              {index !== activities.length - 1 && (
                <span
                  className="absolute top-4 left-4 -ml-px h-full w-0.5 bg-gray-200 dark:bg-gray-700"
                  aria-hidden="true"
                />
              )}
              <div className="relative flex space-x-3">
                <div>
                  <span
                    className={`
                      h-8 w-8 rounded-full flex items-center justify-center
                      ${getStatusColor(activity.type)}
                    `}
                  >
                    {getStatusIcon(activity.type)}
                  </span>
                </div>
                <div className="flex-1 min-w-0 pt-1.5">
                  <div>
                    <p className="text-sm text-gray-900 dark:text-white">
                      <span className="font-medium">{activity.user || 'System'}</span>
                      {' '}
                      <span className="text-gray-600 dark:text-gray-400">
                        {activity.action}
                      </span>
                    </p>
                    {activity.description && (
                      <p className="mt-1 text-sm text-gray-500 dark:text-gray-400">
                        {activity.description}
                      </p>
                    )}
                    {activity.metadata && (
                      <div className="mt-2 text-xs text-gray-500 dark:text-gray-400">
                        {Object.entries(activity.metadata).map(([key, value]) => (
                          <span key={key} className="mr-4">
                            <span className="font-medium">{key}:</span> {String(value)}
                          </span>
                        ))}
                      </div>
                    )}
                  </div>
                  <div className="mt-2 text-xs text-gray-400 dark:text-gray-500">
                    {formatTime(activity.timestamp)}
                  </div>
                </div>
              </div>
            </div>
          </li>
        ))}
      </ul>
    </div>
  );
};

const getStatusIcon = (type) => {
  switch (type) {
    case 'success':
      return (
        <CheckCircleIcon className="h-5 w-5 text-white" aria-hidden="true" />
      );
    case 'error':
      return (
        <XCircleIcon className="h-5 w-5 text-white" aria-hidden="true" />
      );
    case 'info':
      return (
        <InformationCircleIcon className="h-5 w-5 text-white" aria-hidden="true" />
      );
    default:
      return (
        <ClockIcon className="h-5 w-5 text-white" aria-hidden="true" />
      );
  }
};

const getStatusColor = (type) => {
  switch (type) {
    case 'success':
      return 'bg-green-500';
    case 'error':
      return 'bg-red-500';
    case 'info':
      return 'bg-blue-500';
    default:
      return 'bg-gray-400';
  }
};

const formatTime = (timestamp) => {
  try {
    return formatDistanceToNow(new Date(timestamp), { addSuffix: true });
  } catch (error) {
    return 'Recently';
  }
};

export default ActivityTimeline;

