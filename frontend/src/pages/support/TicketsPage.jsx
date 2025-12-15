import React, { useState, useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { useNavigate, useSearchParams, useParams } from 'react-router-dom';
import { fetchTickets, createTicket, updateTicket, deleteTicket } from '../../store/slices/ticketsSlice';
import { canPerformOperation } from '../../utils/permissions';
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
import {
  PlusIcon,
  FunnelIcon,
  ArrowDownTrayIcon,
  PencilIcon,
  TrashIcon,
  EyeIcon,
  ExclamationTriangleIcon,
} from '@heroicons/react/24/outline';
import { useForm } from 'react-hook-form';

const TicketsPage = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const { id } = useParams(); // Get ticket ID from route params
  const [searchParams, setSearchParams] = useSearchParams();
  const { tickets, loading, pagination, error } = useSelector((state) => state.tickets);
  const { user } = useSelector((state) => state.auth);
  const userRoles = user?.roles || [];

  // Permission checks - Admin has full access
  const normalizedRoles = Array.isArray(userRoles) 
    ? userRoles.map(r => typeof r === 'string' ? r.replace(/^ROLE_/, '').toUpperCase() : r)
    : [userRoles];
  const isAdmin = normalizedRoles.includes('ADMIN') || normalizedRoles.includes('SUPER_ADMIN');
  
  const canCreate = isAdmin || canPerformOperation(userRoles, 'tickets', 'create');
  const canUpdate = isAdmin || canPerformOperation(userRoles, 'tickets', 'update');
  const canDelete = isAdmin || canPerformOperation(userRoles, 'tickets', 'delete'); // Admin only

  const [searchTerm, setSearchTerm] = useState('');
  const [debouncedSearchTerm, setDebouncedSearchTerm] = useState('');
  const [currentPage, setCurrentPage] = useState(1);
  const [sortColumn, setSortColumn] = useState('createdAt');
  const [sortDirection, setSortDirection] = useState('desc');
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [showEditModal, setShowEditModal] = useState(false);
  const [showDeleteDialog, setShowDeleteDialog] = useState(false);
  const [selectedTicket, setSelectedTicket] = useState(null);
  const [toast, setToast] = useState({ show: false, message: '', type: 'success' });
  const [filters, setFilters] = useState({
    status: '',
    priority: '',
    assignedTo: '',
  });
  const [showFilters, setShowFilters] = useState(false);

  const { register, handleSubmit, formState: { errors }, reset, setValue } = useForm();

  // Check for action query parameter to open create modal
  useEffect(() => {
    const action = searchParams.get('action');
    if (action === 'create' && canCreate) {
      setShowCreateModal(true);
      // Remove the query parameter from URL
      searchParams.delete('action');
      setSearchParams(searchParams, { replace: true });
    }
  }, [searchParams, setSearchParams, canCreate]);

  // Handle ticket ID from route params - open edit modal if ID is present
  useEffect(() => {
    if (id && tickets.length > 0) {
      const ticket = tickets.find(t => t.id === parseInt(id));
      if (ticket) {
        setSelectedTicket(ticket);
        setShowEditModal(true);
        // Clear the ID from URL to avoid reopening modal on re-render
        navigate('/tickets', { replace: true });
      }
    }
  }, [id, tickets, navigate]);

  // Debounce search
  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedSearchTerm(searchTerm);
      setCurrentPage(1);
    }, 300);
    return () => clearTimeout(timer);
  }, [searchTerm]);

  // Fetch tickets
  useEffect(() => {
    dispatch(
      fetchTickets({
        page: currentPage,
        search: debouncedSearchTerm,
        size: 20,
        sort: sortColumn,
        direction: sortDirection,
        filters,
      })
    );
  }, [dispatch, currentPage, debouncedSearchTerm, sortColumn, sortDirection, filters]);

  const handleSort = (column, direction) => {
    setSortColumn(column);
    setSortDirection(direction);
  };

  const handleCreateTicket = async (data) => {
    try {
      // Map form data to API format - ensure all fields match TicketRequest
      const ticketData = {
        subject: data.subject,
        description: data.description || null,
        status: data.status || 'Open', // Default to Open if not provided
        priority: data.priority || 'Medium', // Default to Medium if not provided
        contactId: data.contactId ? parseInt(data.contactId) : null,
        customerEmail: data.customerEmail || null,
        assignedToUserId: data.assignedToUserId ? parseInt(data.assignedToUserId) : null,
        dealId: data.dealId ? parseInt(data.dealId) : null,
        dueDate: data.dueDate || null
      };
      
      // Remove null/undefined values to avoid sending them
      Object.keys(ticketData).forEach(key => {
        if (ticketData[key] === null || ticketData[key] === undefined || ticketData[key] === '') {
          delete ticketData[key];
        }
      });
      
      await dispatch(createTicket(ticketData)).unwrap();
      setShowCreateModal(false);
      reset();
      setToast({ show: true, message: 'Ticket created successfully!', type: 'success' });
      dispatch(fetchTickets({ page: currentPage, search: debouncedSearchTerm, size: 20 }));
    } catch (error) {
      console.error('Ticket creation error:', error);
      setToast({ show: true, message: error?.message || error?.response?.data?.message || 'Failed to create ticket', type: 'error' });
    }
  };

  const handleEditTicket = (ticket) => {
    setSelectedTicket(ticket);
    setValue('subject', ticket.subject || '');
    setValue('description', ticket.description || '');
    setValue('priority', ticket.priority || 'Medium');
    setValue('status', ticket.status || 'Open');
    setValue('customerEmail', ticket.customerEmail || ticket.customer?.email || '');
    setShowEditModal(true);
  };

  const handleUpdateTicket = async (data) => {
    try {
      await dispatch(updateTicket({ id: selectedTicket.id, ticketData: data })).unwrap();
      setShowEditModal(false);
      setSelectedTicket(null);
      reset();
      setToast({ show: true, message: 'Ticket updated successfully!', type: 'success' });
      dispatch(fetchTickets({ page: currentPage, search: debouncedSearchTerm, size: 20 }));
    } catch (error) {
      setToast({ show: true, message: error?.message || 'Failed to update ticket', type: 'error' });
    }
  };

  const handleDeleteTicket = async () => {
    try {
      await dispatch(deleteTicket(selectedTicket.id)).unwrap();
      setShowDeleteDialog(false);
      setSelectedTicket(null);
      setToast({ show: true, message: 'Ticket deleted successfully!', type: 'success' });
      dispatch(fetchTickets({ page: currentPage, search: debouncedSearchTerm, size: 20 }));
    } catch (error) {
      setToast({ show: true, message: error?.message || 'Failed to delete ticket', type: 'error' });
    }
  };

  const PriorityBadge = ({ priority }) => {
    const priorityClasses = {
      Critical: 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400',
      High: 'bg-orange-100 text-orange-800 dark:bg-orange-900/30 dark:text-orange-400',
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

  const StatusBadge = ({ status }) => {
    const statusClasses = {
      Open: 'bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-400',
      'In Progress': 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400',
      Resolved: 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400',
      Closed: 'bg-gray-100 text-gray-800 dark:bg-gray-700 dark:text-gray-300',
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

  const columns = [
    {
      key: 'id',
      label: 'Ticket ID',
      sortable: true,
      render: (row) => (
        <div className="flex items-center">
          <ExclamationTriangleIcon className="h-4 w-4 text-gray-400 mr-2" />
          <span className="text-sm font-medium text-gray-900 dark:text-white">
            #{row.id}
          </span>
        </div>
      ),
    },
    {
      key: 'subject',
      label: 'Subject',
      sortable: true,
      render: (row) => (
        <div>
          <div className="text-sm font-medium text-gray-900 dark:text-white">
            {row.subject}
          </div>
          <div className="text-sm text-gray-500 dark:text-gray-400">
            {row.customer?.name || row.customer?.email || 'No customer'}
          </div>
        </div>
      ),
    },
    {
      key: 'priority',
      label: 'Priority',
      sortable: true,
      render: (row) => <PriorityBadge priority={row.priority} />,
    },
    {
      key: 'status',
      label: 'Status',
      sortable: true,
      render: (row) => <StatusBadge status={row.status} />,
    },
    {
      key: 'assignedTo',
      label: 'Assigned To',
      sortable: true,
      render: (row) => row.assignedTo?.username || row.assignedTo?.email || row.assignedTo?.name || 'Unassigned',
    },
    {
      key: 'updatedAt',
      label: 'Last Updated',
      sortable: true,
      render: (row) => row.updatedAt || '-',
    },
  ];

  const rowActions = (row) => (
    <div className="flex items-center justify-end space-x-2">
      <button
        onClick={(e) => {
          e.stopPropagation();
          navigate(`/tickets/${row.id}`);
        }}
        className="text-blue-600 dark:text-blue-400 hover:text-blue-900 dark:hover:text-blue-300 p-1 rounded hover:bg-blue-50 dark:hover:bg-blue-900/20"
        title="View Details"
      >
        <EyeIcon className="h-5 w-5" />
      </button>
      {canUpdate && (
        <button
          onClick={(e) => {
            e.stopPropagation();
            handleEditTicket(row);
          }}
          className="text-gray-600 dark:text-gray-400 hover:text-gray-900 dark:hover:text-gray-300 p-1 rounded hover:bg-gray-50 dark:hover:bg-gray-700"
          title="Edit"
        >
          <PencilIcon className="h-5 w-5" />
        </button>
      )}
      {canDelete && (
        <button
          onClick={(e) => {
            e.stopPropagation();
            setSelectedTicket(row);
            setShowDeleteDialog(true);
          }}
          className="text-red-600 dark:text-red-400 hover:text-red-900 dark:hover:text-red-300 p-1 rounded hover:bg-red-50 dark:hover:bg-red-900/20"
          title="Delete"
        >
          <TrashIcon className="h-5 w-5" />
        </button>
      )}
    </div>
  );

  if (loading && tickets.length === 0) {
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
              Support Tickets
            </h1>
            <p className="mt-1 text-sm text-gray-600 dark:text-gray-400">
              Manage and track customer support tickets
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
            {canCreate && (
              <Button
                variant="primary"
                onClick={() => setShowCreateModal(true)}
                icon={<PlusIcon className="h-5 w-5" />}
              >
                Create Ticket
              </Button>
            )}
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
                  <option value="Open">Open</option>
                  <option value="In Progress">In Progress</option>
                  <option value="Resolved">Resolved</option>
                  <option value="Closed">Closed</option>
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
                  <option value="Critical">Critical</option>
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
              placeholder="Search tickets by subject, customer, ID..."
              className="max-w-md"
            />
          </div>

          {error && (
            <div className="px-4 py-3 bg-red-50 dark:bg-red-900/20 border-b border-red-200 dark:border-red-800">
              <div className="text-sm text-red-700 dark:text-red-400">
                Error loading tickets: {error.message || 'Unknown error'}
              </div>
            </div>
          )}

          <DataTable
            columns={columns}
            data={tickets}
            loading={loading}
            onRowClick={(row) => navigate(`/tickets/${row.id}`)}
            onSort={handleSort}
            sortColumn={sortColumn}
            sortDirection={sortDirection}
            rowActions={rowActions}
            emptyMessage="No tickets found. Try adjusting your search or filters."
          />

          {pagination && (
            <div className="px-4 py-3 border-t border-gray-200 dark:border-gray-700">
              <Pagination
                currentPage={pagination.page || currentPage}
                totalPages={pagination.totalPages || 1}
                onPageChange={setCurrentPage}
                hasNextPage={pagination.page ? pagination.page < pagination.totalPages : false}
                hasPrevPage={pagination.page ? pagination.page > 1 : false}
                totalItems={pagination.totalElements || tickets.length}
                itemsPerPage={20}
              />
            </div>
          )}
        </div>

        {/* Toast Notification */}
        <Toast
          message={toast.message}
          type={toast.type}
          isVisible={toast.show}
          onClose={() => setToast({ ...toast, show: false })}
          duration={3000}
        />

        <Modal
          isOpen={showCreateModal}
          onClose={() => {
            setShowCreateModal(false);
            reset();
          }}
          title="Create New Ticket"
          size="lg"
        >
          <form onSubmit={handleSubmit(handleCreateTicket)} className="space-y-4">
            <FormInput
              label="Subject"
              name="subject"
              register={register}
              error={errors.subject}
              required
              placeholder="Brief description of the issue"
            />
            <div>
              <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                Description
              </label>
              <textarea
                {...register('description', { required: true })}
                rows={4}
                className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                placeholder="Detailed description of the issue"
              />
            </div>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                  Priority
                </label>
                <select
                  {...register('priority', { required: true })}
                  className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                >
                  <option value="">Select Priority</option>
                  <option value="Low">Low</option>
                  <option value="Medium">Medium</option>
                  <option value="High">High</option>
                  <option value="Critical">Critical</option>
                </select>
              </div>
              <FormInput
                label="Customer Email"
                name="customerEmail"
                type="email"
                register={register}
                error={errors.customerEmail}
                required
                placeholder="customer@example.com"
              />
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
              <Button type="submit" variant="primary" disabled={loading}>
                {loading ? 'Creating...' : 'Create Ticket'}
              </Button>
            </div>
          </form>
        </Modal>

        {/* Edit Ticket Modal */}
        <Modal
          isOpen={showEditModal}
          onClose={() => {
            setShowEditModal(false);
            setSelectedTicket(null);
            reset();
          }}
          title="Edit Ticket"
          size="lg"
        >
          {selectedTicket && (
            <form onSubmit={handleSubmit(handleUpdateTicket)} className="space-y-4">
              <FormInput
                label="Subject"
                name="subject"
                register={register}
                error={errors.subject}
                required
                placeholder="Brief description of the issue"
              />
              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                  Description
                </label>
                <textarea
                  {...register('description', { required: true })}
                  rows={4}
                  className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                  placeholder="Detailed description of the issue"
                />
              </div>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                    Priority
                  </label>
                  <select
                    {...register('priority', { required: true })}
                    className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                  >
                    <option value="Low">Low</option>
                    <option value="Medium">Medium</option>
                    <option value="High">High</option>
                    <option value="Critical">Critical</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                    Status
                  </label>
                  <select
                    {...register('status', { required: true })}
                    className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                  >
                    <option value="Open">Open</option>
                    <option value="In Progress">In Progress</option>
                    <option value="Resolved">Resolved</option>
                    <option value="Closed">Closed</option>
                  </select>
                </div>
                <FormInput
                  label="Customer Email"
                  name="customerEmail"
                  type="email"
                  register={register}
                  error={errors.customerEmail}
                  required
                  placeholder="customer@example.com"
                />
              </div>
              <div className="flex justify-end space-x-3 pt-4 border-t border-gray-200 dark:border-gray-700">
                <Button
                  type="button"
                  variant="secondary"
                  onClick={() => {
                    setShowEditModal(false);
                    setSelectedTicket(null);
                    reset();
                  }}
                >
                  Cancel
                </Button>
                <Button type="submit" variant="primary" disabled={loading}>
                  {loading ? 'Updating...' : 'Update Ticket'}
                </Button>
              </div>
            </form>
          )}
        </Modal>

        {/* Delete Confirmation Dialog */}
        <ConfirmDialog
          isOpen={showDeleteDialog}
          onClose={() => {
            setShowDeleteDialog(false);
            setSelectedTicket(null);
          }}
          onConfirm={handleDeleteTicket}
          title="Delete Ticket"
          message={`Are you sure you want to delete ticket "${selectedTicket?.subject}"? This action cannot be undone.`}
          confirmVariant="danger"
          loading={loading}
        />
      </div>
    </Layout>
  );
};

export default TicketsPage;
