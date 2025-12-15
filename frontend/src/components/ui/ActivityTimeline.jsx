import React from 'react'
import Avatar from './Avatar'

const ActivityTimeline = ({ activities = [], className = '' }) => {
  if (!activities || activities.length === 0) {
    return (
      <div className={`text-center py-8 ${className}`}>
        <svg className="mx-auto h-12 w-12 text-gray-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
        </svg>
        <h3 className="mt-2 text-sm font-medium text-gray-900">No activity</h3>
        <p className="mt-1 text-sm text-gray-500">No recent activity to display.</p>
      </div>
    )
  }

  return (
    <div className={`flow-root ${className}`}>
      <ul className="-mb-8">
        {activities.map((activity, activityIdx) => (
          <li key={activity.id}>
            <div className="relative pb-8">
              {activityIdx !== activities.length - 1 ? (
                <span className="absolute top-4 left-4 -ml-px h-full w-0.5 bg-gray-200" aria-hidden="true" />
              ) : null}
              <div className="relative flex space-x-3">
                <div>
                  <span className="h-8 w-8 rounded-full flex items-center justify-center ring-8 ring-white">
                    {activity.avatar ? (
                      <img
                        src={activity.avatar}
                        alt={activity.user}
                        className="h-8 w-8 rounded-full"
                      />
                    ) : (
                      <Avatar name={activity.user} size="sm" />
                    )}
                  </span>
                </div>
                <div className="min-w-0 flex-1 py-1.5">
                  <div className="text-sm text-gray-500">
                    <span className="font-medium text-gray-900">{activity.user}</span> {activity.action}
                    {activity.target && (
                      <>
                        {' '}<span className="font-medium text-gray-900">{activity.target}</span>
                      </>
                    )}
                    <span className="whitespace-nowrap ml-1">{activity.time}</span>
                  </div>
                  {activity.description && (
                    <div className="mt-1 text-sm text-gray-700">
                      <p>{activity.description}</p>
                    </div>
                  )}
                  {activity.tags && activity.tags.length > 0 && (
                    <div className="mt-2 flex flex-wrap gap-1">
                      {activity.tags.map((tag, tagIdx) => (
                        <span 
                          key={tagIdx}
                          className="inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800"
                        >
                          {tag}
                        </span>
                      ))}
                    </div>
                  )}
                </div>
              </div>
            </div>
          </li>
        ))}
      </ul>
    </div>
  )
}

export default ActivityTimeline