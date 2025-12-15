import React from 'react'
import StatCard from './StatCard'

const DashboardCards = ({ stats = [] }) => {
  if (!stats || stats.length === 0) {
    return (
      <div className="text-center text-gray-500 py-8">
        <p>No stats available</p>
      </div>
    )
  }
  
  return (
    <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-4">
      {stats.map((stat, index) => (
        <StatCard
          key={index}
          title={stat.title}
          value={stat.value}
          change={stat.change}
          icon={stat.icon}
          color={stat.color}
        />
      ))}
    </div>
  )
}

export default DashboardCards