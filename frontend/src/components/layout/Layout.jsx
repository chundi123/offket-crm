import React from 'react'
import Topbar from './Topbar'
import Sidebar from './Sidebar'

const Layout = ({ children }) => {
  return (
    <div className="flex h-screen bg-gray-50 dark:bg-gray-900 overflow-hidden">
      <Sidebar />
      <div className="flex flex-col flex-1 overflow-hidden ml-0 md:ml-64 w-full min-w-0">
        <Topbar />
        <main className="flex-1 overflow-y-auto p-4 md:p-6 bg-gray-50 dark:bg-gray-900 min-h-0 w-full">
          {children}
        </main>
      </div>
    </div>
  )
}

export default Layout