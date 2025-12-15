# UI Components Documentation

This directory contains reusable UI components for the CRM application. All components are built with React, Tailwind CSS, and follow accessibility best practices.

## Components

### ActivityTimeline

Displays a timeline of activities with user avatars, actions, and timestamps.

**Props:**
- `activities` (Array): Array of activity objects with properties:
  - `id` (String|Number): Unique identifier
  - `user` (String): Name of the user who performed the action
  - `avatar` (String, optional): URL to user's avatar image
  - `action` (String): Description of the action
  - `target` (String, optional): Target of the action
  - `time` (String): Timestamp of the action
  - `description` (String, optional): Additional details
  - `tags` (Array, optional): Tags associated with the activity
- `className` (String, optional): Additional CSS classes

### Avatar

Displays a user avatar with initials or image.

**Props:**
- `name` (String): User's name for generating initials
- `size` (String, optional): Size of avatar ('xs', 'sm', 'md', 'lg', 'xl'), defaults to 'md'
- `className` (String, optional): Additional CSS classes
- `src` (String, optional): Image source URL
- `alt` (String, optional): Alternative text for image
- `badgeContent` (Node, optional): Content to display in badge (e.g., notification count)
- `badgeColor` (String, optional): Badge color ('red', 'green', 'blue', 'yellow', 'purple')
- `shape` (String, optional): Shape of avatar ('circle', 'square', 'rounded')

### Button

Interactive button component with multiple variants.

**Props:**
- `variant` (String, optional): Style variant ('primary', 'secondary', 'danger', 'success', 'outline', 'ghost')
- `size` (String, optional): Button size ('sm', 'md', 'lg')
- `loading` (Boolean, optional): Show loading spinner
- `disabled` (Boolean, optional): Disable button
- `icon` (Node, optional): Icon to display in button
- `fullWidth` (Boolean, optional): Make button full width
- `className` (String, optional): Additional CSS classes
- All other standard button props

### Card

Container component for grouping related content.

**Props:**
- `title` (String, optional): Card title
- `actions` (Node, optional): Action buttons or controls
- `className` (String, optional): Additional CSS classes
- `children` (Node): Card content

### ConfirmDialog

Dialog for confirming critical actions.

**Props:**
- `isOpen` (Boolean): Controls dialog visibility
- `onClose` (Function): Called when dialog is closed
- `onConfirm` (Function): Called when confirm button is clicked
- `title` (String, optional): Dialog title, defaults to "Confirm Action"
- `message` (String, optional): Confirmation message, defaults to "Are you sure you want to perform this action?"
- `confirmText` (String, optional): Confirm button text, defaults to "Confirm"
- `cancelText` (String, optional): Cancel button text, defaults to "Cancel"
- `confirmVariant` (String, optional): Confirm button variant, defaults to "danger"
- `loading` (Boolean, optional): Show loading state
- `closeOnBackdrop` (Boolean, optional): Close dialog when clicking backdrop, defaults to true
- `closeOnEscape` (Boolean, optional): Close dialog when pressing Escape key, defaults to true

### Loader

Loading indicator with multiple variants.

**Props:**
- `variant` (String, optional): Style ('spinner', 'dots', 'bars'), defaults to 'spinner'
- `size` (String, optional): Size ('sm', 'md', 'lg'), defaults to 'md'
- `message` (String, optional): Loading message
- `className` (String, optional): Additional CSS classes

### Modal

Overlay dialog for displaying content over the main interface.

**Props:**
- `isOpen` (Boolean): Controls modal visibility
- `onClose` (Function): Called when modal is closed
- `title` (String): Modal title
- `size` (String, optional): Modal size ('sm', 'md', 'lg', 'xl', 'full', '2xl'), defaults to 'md'
- `footer` (Node, optional): Footer content
- `showCloseButton` (Boolean, optional): Show close button, defaults to true
- `closeOnBackdrop` (Boolean, optional): Close modal when clicking backdrop, defaults to true
- `closeOnEscape` (Boolean, optional): Close modal when pressing Escape key, defaults to true
- `children` (Node): Modal content

### NotificationBell

Notification indicator with dropdown panel.

**Props:**
- `count` (Number, optional): Number of unread notifications
- `notifications` (Array): Array of notification objects
- `onViewAll` (Function): Called when "View All" is clicked
- `onMarkAsRead` (Function): Called when marking notification as read
- `loading` (Boolean, optional): Show loading state

### Pagination

Component for navigating between pages of data.

**Props:**
- `currentPage` (Number): Current page number
- `totalPages` (Number): Total number of pages
- `onPageChange` (Function): Called when page is changed
- `hasNextPage` (Boolean): Whether there is a next page
- `hasPrevPage` (Boolean): Whether there is a previous page
- `itemsPerPage` (Number, optional): Items per page for calculating ranges
- `totalItems` (Number, optional): Total number of items
- `showInfo` (Boolean, optional): Show pagination info text

### SearchBar

Search input with debouncing and clear functionality.

**Props:**
- `value` (String): Current search value
- `onChange` (Function): Called when search value changes
- `placeholder` (String, optional): Placeholder text, defaults to "Search..."
- `onSearch` (Function, optional): Called when search is submitted
- `onClear` (Function, optional): Called when search is cleared
- `className` (String, optional): Additional CSS classes
- `debounceMs` (Number, optional): Debounce delay in milliseconds, defaults to 300
- `showClearButton` (Boolean, optional): Show clear button, defaults to true

### ThemeSwitcher

Toggle between light and dark themes.

**Props:**
- `className` (String, optional): Additional CSS classes

## Usage Examples

```jsx
// ActivityTimeline
<ActivityTimeline 
  activities={[
    {
      id: 1,
      user: "John Doe",
      action: "created deal",
      target: "BigCorp Contract",
      time: "2 hours ago",
      description: "Signed contract worth $50,000",
      tags: ["deal", "sales"]
    }
  ]} 
/>

// Avatar
<Avatar 
  name="Jane Smith" 
  size="lg" 
  badgeContent={3}
  badgeColor="red"
/>

// Button
<Button 
  variant="primary" 
  onClick={handleClick}
  icon={<PlusIcon />}
>
  Add Item
</Button>

// ConfirmDialog
<ConfirmDialog
  isOpen={showDialog}
  onClose={() => setShowDialog(false)}
  onConfirm={handleDelete}
  title="Delete Contact"
  message="Are you sure you want to delete this contact? This action cannot be undone."
  confirmVariant="danger"
  loading={isDeleting}
/>

// Loader
<Loader 
  variant="spinner" 
  size="lg" 
  message="Loading contacts..." 
/>

// Modal
<Modal
  isOpen={showModal}
  onClose={() => setShowModal(false)}
  title="Edit Profile"
  size="lg"
>
  <ProfileForm />
</Modal>

// NotificationBell
<NotificationBell
  count={unreadCount}
  notifications={notifications}
  onViewAll={handleViewAll}
  onMarkAsRead={markAsRead}
/>

// Pagination
<Pagination
  currentPage={currentPage}
  totalPages={totalPages}
  onPageChange={handlePageChange}
  hasNextPage={currentPage < totalPages}
  hasPrevPage={currentPage > 1}
  totalItems={totalItems}
/>

// SearchBar
<SearchBar
  value={searchTerm}
  onChange={setSearchTerm}
  onSearch={handleSearch}
  onClear={handleClear}
  debounceMs={500}
/>

// ThemeSwitcher
<ThemeSwitcher />
```