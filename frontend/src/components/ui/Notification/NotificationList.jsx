import React from 'react';
import {
  CheckCircleIcon,
  XCircleIcon,
  InformationCircleIcon,
  ExclamationTriangleIcon,
} from '@heroicons/react/24/outline';

/**
 * NotificationList Component
 * List of notifications with different types
 */
const NotificationList = ({ notifications, onMarkAsRead, onViewAll }) => {
  const getIcon = (type) => {
    switch (type) {
      case 'success':
        return <CheckCircleIcon className="w-5 h-5 text-green-500" />;
      case 'error':
        return <XCircleIcon className="w-5 h-5 text-red-500" />;
      case 'warning':
        return <ExclamationTriangleIcon className="w-5 h-5 text-yellow-500" />;
      default:
        return <InformationCircleIcon className="w-5 h-5 text-blue-500" />;
    }
  };

  if (notifications.length === 0) {
    return (
      <div className="p-8 text-center">
        <div className="text-gray-400 dark:text-gray-500 mb-2">
          <svg
            className="w-12 h-12 mx-auto"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              strokeLinecap="round"
              strokeLinejoin="round"
              strokeWidth={2}
              d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9"
            />
          </svg>
        </div>
        <p className="text-gray-500 dark:text-gray-400">No notifications</p>
      </div>
    );
  }

  return (
    <div className="max-h-96 overflow-y-auto">
      {notifications.map((notification) => (
        <div
          key={notification.id}
          className={`
            p-4 border-b border-gray-200 dark:border-gray-700
            hover:bg-gray-50 dark:hover:bg-gray-700 cursor-pointer
            transition-colors
            ${!notification.read ? 'bg-blue-50 dark:bg-blue-900/10' : ''}
          `}
          onClick={() => !notification.read && onMarkAsRead(notification.id)}
        >
          <div className="flex items-start space-x-3">
            <div className="flex-shrink-0 mt-0.5">
              {getIcon(notification.type)}
            </div>
            <div className="flex-1 min-w-0">
              <p className="text-sm font-medium text-gray-900 dark:text-white">
                {notification.title}
              </p>
              <p className="text-sm text-gray-500 dark:text-gray-400 mt-1">
                {notification.message}
              </p>
              <p className="text-xs text-gray-400 dark:text-gray-500 mt-1">
                {formatTime(notification.createdAt)}
              </p>
            </div>
            {!notification.read && (
              <div className="flex-shrink-0">
                <div className="w-2 h-2 bg-blue-600 rounded-full" />
              </div>
            )}
          </div>
        </div>
      ))}

      <div className="p-4 border-t border-gray-200 dark:border-gray-700">
        <button
          onClick={onViewAll}
          className="w-full text-center text-sm font-medium text-blue-600 hover:text-blue-700 dark:text-blue-400"
        >
          View all notifications
        </button>
      </div>
    </div>
  );
};

const formatTime = (dateString) => {
  const date = new Date(dateString);
  const now = new Date();
  const diffInSeconds = Math.floor((now - date) / 1000);

  if (diffInSeconds < 60) return 'Just now';
  if (diffInSeconds < 3600) return `${Math.floor(diffInSeconds / 60)}m ago`;
  if (diffInSeconds < 86400) return `${Math.floor(diffInSeconds / 3600)}h ago`;
  if (diffInSeconds < 604800) return `${Math.floor(diffInSeconds / 86400)}d ago`;
  return date.toLocaleDateString();
};

export default NotificationList;

