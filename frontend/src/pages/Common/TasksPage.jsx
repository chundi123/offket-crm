import React, { useState, useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import Layout from '../../components/layout/Layout';
import Button from '../../components/ui/Button';
import SearchBar from '../../components/ui/SearchBar';
import DataTable from '../../components/ui/DataTable';
import Pagination from '../../components/ui/Pagination';
import Modal from '../../components/ui/Modal';
import ConfirmDialog from '../../components/ui/ConfirmDialog';
import Loader from '../../components/ui/Loader';
import FormInput from '../../components/forms/FormInput';
import Toast from '../../components/ui/Toast';
import taskApi from '../../api/taskApi';
import {
  PlusIcon,
  FunnelIcon,
  ArrowDownTrayIcon,
  PencilIcon,
  TrashIcon,
  EyeIcon,
  CheckCircleIcon,
  CalendarIcon,
} from '@heroicons/react/24/outline';
import { useForm } from 'react-hook-form';

const TasksPage = () => {
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();
  const [tasks, setTasks] = useState([]);
  const [loading, setLoading] = useState(false);
  const [searchTerm, setSearchTerm] = useState('');
  const [currentPage, setCurrentPage] = useState(1);
  const [sortColumn, setSortColumn] = useState('dueDate');
  const [sortDirection, setSortDirection] = useState('asc');
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [showEditModal, setShowEditModal] = useState(false);
  const [showDeleteDialog, setShowDeleteDialog] = useState(false);
  const [selectedTask, setSelectedTask] = useState(null);
  const [toast, setToast] = useState({ show: false, message: '', type: 'success' });
  const [totalPages, setTotalPages] = useState(1);
  const [filters, setFilters] = useState({
    status: '',
    priority: '',
    assignedTo: '',
  });
  const [showFilters, setShowFilters] = useState(false);

  // Separate form instances for create and edit to avoid validation conflicts
  const createForm = useForm({
    defaultValues: {
      status: 'TODO',
      title: '',
      description: '',
      dueDate: ''
      // Note: priority is NOT in create form
    },
    mode: 'onChange'
  });
  
  const editForm = useForm({
    defaultValues: {
      status: 'TODO',
      title: '',
      description: '',
      dueDate: '',
      priority: 'MEDIUM'
    },
    mode: 'onChange'
  });
  
  // Note: We use createForm and editForm directly in their respective modals
  // No need for a shared formMethods variable

  // Check for action query parameter to open create modal
  useEffect(() => {
    const action = searchParams.get('action');
    if (action === 'create') {
      setShowCreateModal(true);
      // Remove the query parameter from URL
      searchParams.delete('action');
      setSearchParams(searchParams, { replace: true });
    }
  }, [searchParams, setSearchParams]);

  useEffect(() => {
    fetchTasks();
  }, [currentPage, searchTerm, sortColumn, sortDirection, filters]);

  const fetchTasks = async () => {
    try {
      setLoading(true);
      const params = {
        page: currentPage - 1,
        size: 20,
        search: searchTerm || undefined,
        sortBy: sortColumn,
        sortDir: sortDirection.toUpperCase(),
        ...filters,
      };
      const response = await taskApi.getAll(params);
      const data = response.data;
      setTasks(data.content || []);
      setTotalPages(data.totalPages || 1);
    } catch (error) {
      console.error('Error fetching tasks:', error);
      setToast({ show: true, message: 'Failed to load tasks', type: 'error' });
    } finally {
      setLoading(false);
    }
  };

  const handleSort = (column, direction) => {
    setSortColumn(column);
    setSortDirection(direction);
  };

  const handleCreateTask = async (data) => {
    console.log('=== TASK CREATION STARTED ===');
    console.log('Form data received:', data);
    console.log('Form errors:', createForm.formState.errors);
    
    // Validate title
    if (!data.title || data.title.trim().length === 0) {
      console.error('Validation failed: Title is required');
      setToast({ show: true, message: 'Task title is required', type: 'error' });
      return;
    }
    
    if (data.title.trim().length < 3) {
      console.error('Validation failed: Title too short');
      setToast({ show: true, message: 'Task title must be at least 3 characters', type: 'error' });
      return;
    }
    
    try {
      setLoading(true);
      console.log('Loading state set to true');
      
      // Map form data to API format - exclude priority as it's not in create form
      const taskData = {
        title: data.title?.trim(),
        description: data.description?.trim() || null,
        // Convert datetime-local format to ISO string for backend
        dueDate: data.dueDate ? new Date(data.dueDate).toISOString() : null,
        status: data.status || 'TODO', // Default to TODO if not provided
        // Only include assignedToId if it's a valid number (not null, not empty, not 0)
        ...(data.assignedToId && parseInt(data.assignedToId) > 0 ? { assignedToId: parseInt(data.assignedToId) } : {}),
        ...(data.relatedEntityId ? { relatedEntityId: data.relatedEntityId } : {}),
        ...(data.relatedEntityType ? { relatedEntityType: data.relatedEntityType } : {})
      };
      
      // Remove priority from taskData if it exists (shouldn't be in create form)
      delete taskData.priority;
      
      console.log('Creating task with data:', taskData);
      const response = await taskApi.create(taskData);
      console.log('Task created successfully:', response);
      
      // Close modal and reset form first
      setShowCreateModal(false);
      createForm.reset();
      
      // Show success toast immediately
      setToast({ show: true, message: 'Task created successfully!', type: 'success' });
      
      // Refresh task list
      await fetchTasks();
    } catch (error) {
      console.error('Task creation error:', error);
      console.error('Error details:', {
        message: error?.message,
        response: error?.response,
        data: error?.response?.data,
        status: error?.response?.status
      });
      
      const errorMessage = error?.response?.data?.message || 
                          error?.response?.data?.error || 
                          (error?.response?.data?.errors && Array.isArray(error.response.data.errors) 
                            ? error.response.data.errors.map(e => e.defaultMessage || e.message).join(', ')
                            : null) ||
                          error?.message || 
                          'Failed to create task. Please check the console for details.';
      
      setToast({ show: true, message: errorMessage, type: 'error' });
    } finally {
      setLoading(false);
    }
  };

  const handleEditTask = (task) => {
    setSelectedTask(task);
    // Use editForm for setting values
    editForm.setValue('title', task.title || '');
    editForm.setValue('description', task.description || '');
    editForm.setValue('status', task.status || 'PENDING');
    editForm.setValue('priority', task.priority || 'MEDIUM');
    editForm.setValue('dueDate', task.dueDate ? task.dueDate.split('T')[0] : '');
    setShowEditModal(true);
  };

  const handleUpdateTask = async (data) => {
    try {
      await taskApi.update(selectedTask.id, data);
      setShowEditModal(false);
      setSelectedTask(null);
      editForm.reset();
      setToast({ show: true, message: 'Task updated successfully!', type: 'success' });
      fetchTasks();
    } catch (error) {
      setToast({ show: true, message: error?.response?.data?.message || 'Failed to update task', type: 'error' });
    }
  };

  const handleDeleteTask = async () => {
    try {
      await taskApi.delete(selectedTask.id);
      setShowDeleteDialog(false);
      setSelectedTask(null);
      setToast({ show: true, message: 'Task deleted successfully!', type: 'success' });
      fetchTasks();
    } catch (error) {
      setToast({ show: true, message: error?.response?.data?.message || 'Failed to delete task', type: 'error' });
    }
  };

  const handleCompleteTask = async (taskId) => {
    try {
      await taskApi.complete(taskId);
      setToast({ show: true, message: 'Task marked as completed!', type: 'success' });
      fetchTasks();
    } catch (error) {
      setToast({ show: true, message: error?.response?.data?.message || 'Failed to complete task', type: 'error' });
    }
  };

  const StatusBadge = ({ status }) => {
    const statusClasses = {
      Completed: 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400',
      'In Progress': 'bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-400',
      Pending: 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400',
      Overdue: 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400',
    };
    return (
      <span
        className={`px-2 py-1 inline-flex text-xs leading-5 font-semibold rounded-full ${
          statusClasses[status] || 'bg-gray-100 text-gray-800 dark:bg-gray-700 dark:text-gray-300'
        }`}
      >
        {status}
      </span>
    );
  };

  const PriorityBadge = ({ priority }) => {
    const priorityClasses = {
      High: 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400',
      Medium: 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400',
      Low: 'bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-400',
    };
    return (
      <span
        className={`px-2 py-1 inline-flex text-xs leading-5 font-semibold rounded-full ${
          priorityClasses[priority] || 'bg-gray-100 text-gray-800 dark:bg-gray-700 dark:text-gray-300'
        }`}
      >
        {priority}
      </span>
    );
  };

  const columns = [
    {
      key: 'title',
      label: 'Task',
      sortable: true,
      render: (row) => (
        <div>
          <div className="text-sm font-medium text-gray-900 dark:text-white">
            {row.title}
          </div>
          {row.description && (
            <div className="text-sm text-gray-500 dark:text-gray-400">
              {row.description}
            </div>
          )}
        </div>
      ),
    },
    {
      key: 'status',
      label: 'Status',
      sortable: true,
      render: (row) => <StatusBadge status={row.status} />,
    },
    {
      key: 'priority',
      label: 'Priority',
      sortable: true,
      render: (row) => <PriorityBadge priority={row.priority} />,
    },
    {
      key: 'dueDate',
      label: 'Due Date',
      sortable: true,
      render: (row) => (
        <div className="flex items-center text-sm text-gray-900 dark:text-white">
          <CalendarIcon className="h-4 w-4 mr-1 text-gray-400" />
          {row.dueDate
            ? new Date(row.dueDate).toLocaleDateString()
            : 'No due date'}
        </div>
      ),
    },
    {
      key: 'assignedTo',
      label: 'Assigned To',
      sortable: true,
      render: (row) => row.assignedTo?.username || row.assignedTo?.email || 'Unassigned',
    },
  ];

  const rowActions = (row) => (
    <div className="flex items-center justify-end space-x-2">
      {row.status !== 'Completed' && (
        <button
          onClick={(e) => {
            e.stopPropagation();
            handleCompleteTask(row.id);
          }}
          className="text-green-600 dark:text-green-400 hover:text-green-900 dark:hover:text-green-300"
          title="Mark Complete"
        >
          <CheckCircleIcon className="h-5 w-5" />
        </button>
      )}
      <button
        onClick={(e) => {
          e.stopPropagation();
          handleEditTask(row);
        }}
        className="text-gray-600 dark:text-gray-400 hover:text-gray-900 dark:hover:text-gray-300"
        title="Edit"
      >
        <PencilIcon className="h-5 w-5" />
      </button>
      <button
        onClick={(e) => {
          e.stopPropagation();
          setSelectedTask(row);
          setShowDeleteDialog(true);
        }}
        className="text-red-600 dark:text-red-400 hover:text-red-900 dark:hover:text-red-300"
        title="Delete"
      >
        <TrashIcon className="h-5 w-5" />
      </button>
    </div>
  );

  if (loading && tasks.length === 0) {
    return (
      <Layout>
        <div className="flex justify-center items-center h-64">
          <Loader size="lg" />
        </div>
      </Layout>
    );
  }

  return (
    <Layout>
      <div className="px-4 md:px-6 py-6">
        <div className="mb-6 flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-gray-900 dark:text-white">
              Tasks
            </h1>
            <p className="mt-1 text-sm text-gray-600 dark:text-gray-400">
              Manage your tasks and to-dos
            </p>
          </div>
          <div className="flex items-center space-x-3">
            <Button
              variant="secondary"
              onClick={() => setShowFilters(!showFilters)}
              icon={<FunnelIcon className="h-5 w-5" />}
            >
              Filters
            </Button>
            <Button
              variant="secondary"
              icon={<ArrowDownTrayIcon className="h-5 w-5" />}
            >
              Export
            </Button>
            <Button
              variant="primary"
              onClick={() => setShowCreateModal(true)}
              icon={<PlusIcon className="h-5 w-5" />}
            >
              Add Task
            </Button>
          </div>
        </div>

        {showFilters && (
          <div className="mb-6 bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-4">
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                  Status
                </label>
                <select
                  value={filters.status}
                  onChange={(e) => setFilters({ ...filters, status: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                >
                  <option value="">All Statuses</option>
                  <option value="Pending">Pending</option>
                  <option value="In Progress">In Progress</option>
                  <option value="Completed">Completed</option>
                  <option value="Overdue">Overdue</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                  Priority
                </label>
                <select
                  value={filters.priority}
                  onChange={(e) => setFilters({ ...filters, priority: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                >
                  <option value="">All Priorities</option>
                  <option value="High">High</option>
                  <option value="Medium">Medium</option>
                  <option value="Low">Low</option>
                </select>
              </div>
              <div className="flex items-end">
                <Button
                  variant="secondary"
                  onClick={() => setFilters({ status: '', priority: '', assignedTo: '' })}
                >
                  Clear Filters
                </Button>
              </div>
            </div>
          </div>
        )}

        <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700">
          <div className="p-4 border-b border-gray-200 dark:border-gray-700">
            <SearchBar
              value={searchTerm}
              onChange={setSearchTerm}
              placeholder="Search tasks by title, description..."
              className="max-w-md"
            />
          </div>

          <DataTable
            columns={columns}
            data={tasks}
            loading={loading}
            onRowClick={(row) => {
              // TODO: Navigate to task details
            }}
            onSort={handleSort}
            sortColumn={sortColumn}
            sortDirection={sortDirection}
            rowActions={rowActions}
            emptyMessage="No tasks found. Try adjusting your search or filters."
          />

          <div className="px-4 py-3 border-t border-gray-200 dark:border-gray-700">
            <Pagination
              currentPage={currentPage}
              totalPages={totalPages}
              onPageChange={setCurrentPage}
              hasNextPage={currentPage < totalPages}
              hasPrevPage={currentPage > 1}
              totalItems={tasks.length}
              itemsPerPage={20}
            />
          </div>
        </div>

        {/* Edit Task Modal */}
        <Modal
          isOpen={showEditModal}
          onClose={() => {
            setShowEditModal(false);
            setSelectedTask(null);
            editForm.reset();
          }}
          title="Edit Task"
          size="lg"
        >
          <form onSubmit={editForm.handleSubmit(handleUpdateTask)} className="space-y-4">
            <FormInput
              label="Task Title"
              name="title"
              register={editForm.register}
              error={editForm.formState.errors.title}
              required
            />
            <div>
              <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                Description
              </label>
              <textarea
                {...editForm.register('description')}
                rows={4}
                className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
              />
            </div>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                  Status
                </label>
                <select
                  {...editForm.register('status', { required: true })}
                  className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                >
                  <option value="PENDING">Pending</option>
                  <option value="IN_PROGRESS">In Progress</option>
                  <option value="DONE">Completed</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                  Priority
                </label>
                <select
                  {...editForm.register('priority', { required: true })}
                  className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                >
                  <option value="HIGH">High</option>
                  <option value="MEDIUM">Medium</option>
                  <option value="LOW">Low</option>
                </select>
              </div>
              <FormInput
                label="Due Date"
                name="dueDate"
                type="date"
                register={editForm.register}
                error={editForm.formState.errors.dueDate}
              />
            </div>
            <div className="flex justify-end space-x-3 pt-4 border-t border-gray-200 dark:border-gray-700">
              <Button
                type="button"
                variant="secondary"
                onClick={() => {
                  setShowEditModal(false);
                  setSelectedTask(null);
                  reset();
                }}
              >
                Cancel
              </Button>
              <Button type="submit" variant="primary">
                Update Task
              </Button>
            </div>
          </form>
        </Modal>

        {/* Delete Confirmation */}
        <ConfirmDialog
          isOpen={showDeleteDialog}
          onClose={() => {
            setShowDeleteDialog(false);
            setSelectedTask(null);
          }}
          onConfirm={handleDeleteTask}
          title="Delete Task"
          message={`Are you sure you want to delete task "${selectedTask?.title}"? This action cannot be undone.`}
          confirmText="Delete"
          cancelText="Cancel"
          variant="danger"
        />

        {/* Toast Notification */}
        <Toast
          isVisible={toast.show}
          message={toast.message}
          type={toast.type}
          onClose={() => setToast({ ...toast, show: false })}
        />

        <Modal
          isOpen={showCreateModal}
          onClose={() => {
            setShowCreateModal(false);
            createForm.reset();
          }}
          title="Create New Task"
          size="lg"
        >
          <form 
            onSubmit={createForm.handleSubmit(
              (data) => {
                console.log('✅ Form validation passed, submitting:', data);
                handleCreateTask(data);
              },
              (errors) => {
                console.error('❌ Form validation failed:', errors);
                console.error('❌ Validation errors details:', JSON.stringify(errors, null, 2));
                
                // Get the first error message
                const errorEntries = Object.entries(errors);
                if (errorEntries.length > 0) {
                  const [fieldName, error] = errorEntries[0];
                  const errorMessage = error?.message || `${fieldName} is required`;
                  console.error(`❌ First error: ${fieldName} - ${errorMessage}`);
                  setToast({ 
                    show: true, 
                    message: errorMessage, 
                    type: 'error' 
                  });
                } else {
                  setToast({ 
                    show: true, 
                    message: 'Please fix the form errors', 
                    type: 'error' 
                  });
                }
              }
            )} 
            className="space-y-4"
          >
            <div>
              <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                Task Title <span className="text-red-500">*</span>
              </label>
              <input
                {...createForm.register('title', { 
                  required: 'Task title is required',
                  minLength: {
                    value: 3,
                    message: 'Task title must be at least 3 characters'
                  }
                })}
                type="text"
                className={`w-full px-3 py-2 border rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white ${
                  createForm.formState.errors.title ? 'border-red-500' : 'border-gray-300 dark:border-gray-600'
                }`}
                placeholder="Enter task title"
              />
              {createForm.formState.errors.title && (
                <p className="mt-1 text-sm text-red-600 dark:text-red-400">{createForm.formState.errors.title.message}</p>
              )}
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                Description
              </label>
              <textarea
                {...createForm.register('description')}
                rows={4}
                className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                placeholder="Task description"
              />
            </div>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                  Status
                </label>
                <select
                  {...createForm.register('status')}
                  className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                >
                  <option value="TODO">To Do</option>
                  <option value="IN_PROGRESS">In Progress</option>
                  <option value="DONE">Done</option>
                  <option value="OVERDUE">Overdue</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                  Due Date
                </label>
                <input
                  {...createForm.register('dueDate')}
                  type="datetime-local"
                  className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                />
              </div>
            </div>
            <div className="flex justify-end space-x-3 pt-4 border-t border-gray-200 dark:border-gray-700">
              <Button
                type="button"
                variant="secondary"
                onClick={() => {
                  setShowCreateModal(false);
                  reset();
                }}
              >
                Cancel
              </Button>
              <Button 
                type="submit" 
                variant="primary"
                disabled={loading}
                loading={loading}
              >
                Create Task
              </Button>
            </div>
          </form>
        </Modal>
      </div>
    </Layout>
  );
};

export default TasksPage;
