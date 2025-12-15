import React, { useState } from 'react';
import ActivityTimeline from './ActivityTimeline';
import Avatar from './Avatar';
import Button from './Button';
import Card from './Card';
import ConfirmDialog from './ConfirmDialog';
import Loader from './Loader';
import Modal from './Modal';
import NotificationBell from './NotificationBell';
import Pagination from './Pagination';
import SearchBar from './SearchBar';
import ThemeSwitcher from './ThemeSwitcher';

const ComponentDemo = () => {
  const [modalOpen, setModalOpen] = useState(false);
  const [confirmOpen, setConfirmOpen] = useState(false);
  const [searchTerm, setSearchTerm] = useState('');
  const [currentPage, setCurrentPage] = useState(1);
  const [loading, setLoading] = useState(false);

  const sampleActivities = [
    {
      id: 1,
      user: 'John Doe',
      action: 'created deal',
      target: 'BigCorp Contract',
      time: '2 hours ago',
      description: 'Signed contract worth $50,000',
      tags: ['deal', 'sales']
    },
    {
      id: 2,
      user: 'Jane Smith',
      action: 'updated contact',
      target: 'Acme Inc.',
      time: '4 hours ago',
      description: 'Changed primary contact to John Manager',
      tags: ['contact', 'update']
    },
    {
      id: 3,
      user: 'Bob Johnson',
      action: 'completed task',
      target: 'Follow up call',
      time: '1 day ago',
      description: 'Called prospect and scheduled meeting',
      tags: ['task', 'completed']
    }
  ];

  const sampleNotifications = [
    {
      id: 1,
      title: 'New message',
      description: 'You have a new message from John Doe',
      time: '5 minutes ago',
      read: false
    },
    {
      id: 2,
      title: 'Task completed',
      description: 'Jane Smith completed the task assigned to her',
      time: '1 hour ago',
      read: true
    }
  ];

  const handleConfirmAction = () => {
    setLoading(true);
    // Simulate API call
    setTimeout(() => {
      setLoading(false);
      setConfirmOpen(false);
    }, 1500);
  };

  const modalFooter = (
    <div className="flex justify-end space-x-3">
      <Button variant="outline" onClick={() => setModalOpen(false)}>
        Cancel
      </Button>
      <Button variant="primary" onClick={() => setModalOpen(false)}>
        Save
      </Button>
    </div>
  );

  return (
    <div className="p-6 space-y-8">
      <h1 className="text-3xl font-bold text-gray-900 dark:text-white">UI Components Demo</h1>
      
      {/* Theme Switcher */}
      <Card title="Theme Switcher">
        <div className="flex items-center justify-center p-4">
          <ThemeSwitcher />
        </div>
      </Card>

      {/* Buttons */}
      <Card title="Buttons">
        <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-4">
          <Button variant="primary">Primary</Button>
          <Button variant="secondary">Secondary</Button>
          <Button variant="success">Success</Button>
          <Button variant="danger">Danger</Button>
          <Button variant="outline">Outline</Button>
          <Button variant="ghost">Ghost</Button>
          <Button variant="primary" loading>Loading</Button>
          <Button variant="primary" disabled>Disabled</Button>
          <Button variant="primary" size="sm">Small</Button>
          <Button variant="primary" size="md">Medium</Button>
          <Button variant="primary" size="lg">Large</Button>
          <Button variant="primary" fullWidth>Full Width</Button>
        </div>
      </Card>

      {/* Avatars */}
      <Card title="Avatars">
        <div className="flex flex-wrap items-center gap-4 p-4">
          <Avatar name="John Doe" size="xs" />
          <Avatar name="Jane Smith" size="sm" />
          <Avatar name="Bob Johnson" size="md" />
          <Avatar name="Alice Williams" size="lg" />
          <Avatar name="Charlie Brown" size="xl" />
          <Avatar name="John Doe" size="md" badgeContent={3} />
          <Avatar name="Jane Smith" size="md" badgeContent="!" badgeColor="green" />
          <Avatar name="Bob Johnson" size="md" shape="rounded" />
          <Avatar name="Alice Williams" size="md" shape="square" />
        </div>
      </Card>

      {/* Search Bar */}
      <Card title="Search Bar">
        <div className="p-4">
          <SearchBar
            value={searchTerm}
            onChange={setSearchTerm}
            placeholder="Search anything..."
            onSearch={(term) => console.log('Searching for:', term)}
          />
        </div>
      </Card>

      {/* Loaders */}
      <Card title="Loaders">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 p-4">
          <div className="flex flex-col items-center">
            <Loader variant="spinner" size="lg" />
            <span className="mt-2 text-sm text-gray-500">Spinner</span>
          </div>
          <div className="flex flex-col items-center">
            <Loader variant="dots" size="lg" />
            <span className="mt-2 text-sm text-gray-500">Dots</span>
          </div>
          <div className="flex flex-col items-center">
            <Loader variant="bars" size="lg" />
            <span className="mt-2 text-sm text-gray-500">Bars</span>
          </div>
        </div>
      </Card>

      {/* Notifications */}
      <Card title="Notification Bell">
        <div className="flex justify-center p-4">
          <NotificationBell 
            count={3}
            notifications={sampleNotifications}
            onViewAll={() => console.log('View all notifications')}
            onMarkAsRead={(id) => console.log('Mark as read:', id)}
          />
        </div>
      </Card>

      {/* Modals */}
      <Card title="Modals & Dialogs">
        <div className="flex flex-wrap gap-4 p-4">
          <Button variant="primary" onClick={() => setModalOpen(true)}>
            Open Modal
          </Button>
          <Button variant="danger" onClick={() => setConfirmOpen(true)}>
            Open Confirm Dialog
          </Button>
        </div>
      </Card>

      {/* Pagination */}
      <Card title="Pagination">
        <div className="p-4">
          <Pagination
            currentPage={currentPage}
            totalPages={10}
            onPageChange={setCurrentPage}
            hasNextPage={currentPage < 10}
            hasPrevPage={currentPage > 1}
            totalItems={95}
            itemsPerPage={10}
          />
        </div>
      </Card>

      {/* Activity Timeline */}
      <Card title="Activity Timeline">
        <div className="p-4">
          <ActivityTimeline activities={sampleActivities} />
        </div>
      </Card>

      {/* Modal Component */}
      <Modal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        title="Sample Modal"
        size="lg"
        footer={modalFooter}
      >
        <div className="space-y-4">
          <p className="text-gray-600 dark:text-gray-300">
            This is a sample modal demonstrating the Modal component. You can put any content here.
          </p>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
                Name
              </label>
              <input
                type="text"
                className="w-full rounded-md border-0 py-1.5 px-3 text-gray-900 dark:text-white dark:bg-gray-700 ring-1 ring-inset ring-gray-300 dark:ring-gray-600 placeholder:text-gray-400 dark:placeholder:text-gray-500 focus:ring-2 focus:ring-inset focus:ring-blue-600 dark:focus:ring-blue-500 sm:text-sm sm:leading-6"
                placeholder="Enter name"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
                Email
              </label>
              <input
                type="email"
                className="w-full rounded-md border-0 py-1.5 px-3 text-gray-900 dark:text-white dark:bg-gray-700 ring-1 ring-inset ring-gray-300 dark:ring-gray-600 placeholder:text-gray-400 dark:placeholder:text-gray-500 focus:ring-2 focus:ring-inset focus:ring-blue-600 dark:focus:ring-blue-500 sm:text-sm sm:leading-6"
                placeholder="Enter email"
              />
            </div>
          </div>
        </div>
      </Modal>

      {/* Confirm Dialog */}
      <ConfirmDialog
        isOpen={confirmOpen}
        onClose={() => setConfirmOpen(false)}
        onConfirm={handleConfirmAction}
        title="Confirm Action"
        message="Are you sure you want to perform this action? This cannot be undone."
        confirmText="Yes, Confirm"
        cancelText="Cancel"
        confirmVariant="danger"
        loading={loading}
      />
    </div>
  );
};

export default ComponentDemo;