import React, { useState, useEffect, useCallback } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { fetchLeads, createLead, updateLead, deleteLead, convertLead } from '../../store/slices/leadSlice';
import { canPerformOperation, canConvertLead } from '../../utils/permissions';
import Layout from '../../components/layout/Layout';
import axiosInstance from '../../api/axiosInstance';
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
  CheckCircleIcon,
  ArrowPathIcon,
  UserPlusIcon,
  Squares2X2Icon,
  SparklesIcon,
} from '@heroicons/react/24/outline';
import { useForm } from 'react-hook-form';

const LeadsPage = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();
  const { leads, loading, pagination, error } = useSelector(
    (state) => state.leads
  );
  const { user } = useSelector((state) => state.auth);
  const userRoles = user?.roles || [];

  // Permission checks - Admin has full access
  const normalizedRoles = Array.isArray(userRoles) 
    ? userRoles.map(r => typeof r === 'string' ? r.replace(/^ROLE_/, '').toUpperCase() : r)
    : [userRoles];
  const isAdmin = normalizedRoles.includes('ADMIN') || normalizedRoles.includes('SUPER_ADMIN');
  
  const canCreate = isAdmin || canPerformOperation(userRoles, 'leads', 'create');
  const canUpdate = isAdmin || canPerformOperation(userRoles, 'leads', 'update');
  const canDelete = isAdmin || canPerformOperation(userRoles, 'leads', 'delete');
  const canConvert = isAdmin || canConvertLead(userRoles);

  const [searchTerm, setSearchTerm] = useState('');
  const [debouncedSearchTerm, setDebouncedSearchTerm] = useState('');
  const [currentPage, setCurrentPage] = useState(1);
  const [sortColumn, setSortColumn] = useState('createdAt');
  const [sortDirection, setSortDirection] = useState('desc');
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [showEditModal, setShowEditModal] = useState(false);
  const [showDeleteDialog, setShowDeleteDialog] = useState(false);
  const [selectedLead, setSelectedLead] = useState(null);
  const [toast, setToast] = useState({ show: false, message: '', type: 'success' });
  const [filters, setFilters] = useState({
    status: '',
    source: '',
    assignedTo: '',
  });
  const [showFilters, setShowFilters] = useState(false);
  const [selectedLeads, setSelectedLeads] = useState([]);
  const [showBulkActions, setShowBulkActions] = useState(false);
  const [showConvertModal, setShowConvertModal] = useState(false);
  const [leadToConvert, setLeadToConvert] = useState(null);
  const [salesUsers, setSalesUsers] = useState([]);
  const [loadingSalesUsers, setLoadingSalesUsers] = useState(false);

  const { register, handleSubmit, formState: { errors }, reset, setValue } = useForm();

  // Debounce search term
  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedSearchTerm(searchTerm);
      setCurrentPage(1);
    }, 300);
    return () => clearTimeout(timer);
  }, [searchTerm]);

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

  // Fetch leads
  useEffect(() => {
    dispatch(
      fetchLeads({
        page: currentPage,
        search: debouncedSearchTerm,
        size: 20,
        sort: sortColumn,
        direction: sortDirection,
        ...filters,
      })
    );
  }, [dispatch, currentPage, debouncedSearchTerm, sortColumn, sortDirection, filters]);

  const handleSearch = useCallback((term) => {
    setSearchTerm(term);
  }, []);

  const handleSort = (column, direction) => {
    setSortColumn(column);
    setSortDirection(direction);
  };

  const handleCreateLead = async (data) => {
    try {
      // Transform form data to match backend DTO
      const leadData = {
        title: data.name || data.title, // Map 'name' to 'title'
        source: data.source,
        amountEstimate: data.amountEstimate ? parseFloat(data.amountEstimate) : null,
        status: data.status,
        contactId: data.contactId || null,
        assignedToId: data.assignedToId || null,
      };
      await dispatch(createLead(leadData)).unwrap();
      setShowCreateModal(false);
      reset();
      setToast({ show: true, message: 'Lead created successfully!', type: 'success' });
      dispatch(fetchLeads({ page: currentPage, search: debouncedSearchTerm, size: 20 }));
    } catch (error) {
      setToast({ show: true, message: error?.message || 'Failed to create lead', type: 'error' });
    }
  };

  // Fetch sales users for assign dropdown (admin only)
  useEffect(() => {
    if (isAdmin) {
      const fetchSalesUsers = async () => {
        setLoadingSalesUsers(true);
        try {
          const response = await axiosInstance.get('/users/by-role/SALES');
          setSalesUsers(response.data || []);
        } catch (error) {
          console.error('Failed to fetch sales users:', error);
          setSalesUsers([]);
        } finally {
          setLoadingSalesUsers(false);
        }
      };
      fetchSalesUsers();
    }
  }, [isAdmin]);

  const handleEditLead = (lead) => {
    setSelectedLead(lead);
    setValue('name', lead.name || '');
    setValue('company', lead.company || '');
    setValue('email', lead.email || '');
    setValue('phone', lead.phone || '');
    setValue('title', lead.title || '');
    setValue('amountEstimate', lead.amountEstimate || '');
    setValue('status', lead.status || 'New');
    setValue('source', lead.source || '');
    setValue('assignedToId', lead.assignedTo?.id || lead.assignedToId || '');
    setShowEditModal(true);
  };

  const handleUpdateLead = async (data) => {
    try {
      // Transform form data to match backend DTO
      const leadData = {
        title: data.name || data.title, // Map 'name' to 'title'
        source: data.source,
        amountEstimate: data.amountEstimate ? parseFloat(data.amountEstimate) : null,
        status: data.status,
        contactId: data.contactId || null,
        assignedToId: data.assignedToId || null,
      };
      await dispatch(updateLead({ id: selectedLead.id, data: leadData })).unwrap();
      setShowEditModal(false);
      setSelectedLead(null);
      reset();
      setToast({ show: true, message: 'Lead updated successfully!', type: 'success' });
      dispatch(fetchLeads({ page: currentPage, search: debouncedSearchTerm, size: 20 }));
    } catch (error) {
      setToast({ show: true, message: error?.message || 'Failed to update lead', type: 'error' });
    }
  };

  const handleDeleteLead = async () => {
    try {
      await dispatch(deleteLead(selectedLead.id)).unwrap();
      setShowDeleteDialog(false);
      setSelectedLead(null);
      setToast({ show: true, message: 'Lead deleted successfully!', type: 'success' });
      dispatch(fetchLeads({ page: currentPage, search: debouncedSearchTerm, size: 20 }));
    } catch (error) {
      setToast({ show: true, message: error?.message || 'Failed to delete lead', type: 'error' });
    }
  };

  // Quick convert lead to deal
  const handleQuickConvert = (lead) => {
    setLeadToConvert(lead);
    setShowConvertModal(true);
  };

  const handleConvertLead = async () => {
    if (!leadToConvert) return;
    try {
      await dispatch(convertLead({ id: leadToConvert.id, dealData: {} })).unwrap();
      setShowConvertModal(false);
      setLeadToConvert(null);
      setToast({ show: true, message: 'Lead converted to deal successfully!', type: 'success' });
      dispatch(fetchLeads({ page: currentPage, search: debouncedSearchTerm, size: 20 }));
    } catch (error) {
      setToast({ show: true, message: error?.message || 'Failed to convert lead', type: 'error' });
    }
  };

  // Bulk actions
  const handleBulkDelete = async () => {
    if (selectedLeads.length === 0) return;
    try {
      await Promise.all(selectedLeads.map(id => dispatch(deleteLead(id)).unwrap()));
      setSelectedLeads([]);
      setShowBulkActions(false);
      setToast({ show: true, message: `${selectedLeads.length} leads deleted successfully!`, type: 'success' });
      dispatch(fetchLeads({ page: currentPage, search: debouncedSearchTerm, size: 20 }));
    } catch (error) {
      setToast({ show: true, message: error?.message || 'Failed to delete leads', type: 'error' });
    }
  };

  const handleBulkConvert = async () => {
    if (selectedLeads.length === 0) return;
    try {
      await Promise.all(selectedLeads.map(id => dispatch(convertLead({ id, dealData: {} })).unwrap()));
      setSelectedLeads([]);
      setShowBulkActions(false);
      setToast({ show: true, message: `${selectedLeads.length} leads converted to deals successfully!`, type: 'success' });
      dispatch(fetchLeads({ page: currentPage, search: debouncedSearchTerm, size: 20 }));
    } catch (error) {
      setToast({ show: true, message: error?.message || 'Failed to convert leads', type: 'error' });
    }
  };

  const handleSelectLead = (leadId) => {
    setSelectedLeads(prev => 
      prev.includes(leadId) 
        ? prev.filter(id => id !== leadId)
        : [...prev, leadId]
    );
  };

  const handleSelectAll = () => {
    if (selectedLeads.length === leads.length) {
      setSelectedLeads([]);
    } else {
      setSelectedLeads(leads.map(lead => lead.id));
    }
  };

  // Export functionality
  const handleExport = () => {
    const csvContent = [
      ['Name', 'Company', 'Email', 'Phone', 'Status', 'Source', 'Value', 'Created'].join(','),
      ...leads.map(lead => [
        lead.name || '',
        lead.company || '',
        lead.email || '',
        lead.phone || '',
        lead.status || '',
        lead.source || '',
        lead.amountEstimate || '',
        lead.createdAt ? new Date(lead.createdAt).toLocaleDateString() : ''
      ].join(','))
    ].join('\n');

    const blob = new Blob([csvContent], { type: 'text/csv' });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `leads_export_${new Date().toISOString().split('T')[0]}.csv`;
    a.click();
    window.URL.revokeObjectURL(url);
    setToast({ show: true, message: 'Leads exported successfully!', type: 'success' });
  };

  const StatusBadge = ({ status }) => {
    const statusClasses = {
      New: 'bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-400',
      Contacted: 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400',
      Qualified: 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400',
      Converted: 'bg-purple-100 text-purple-800 dark:bg-purple-900/30 dark:text-purple-400',
      Lost: 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400',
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
      key: 'select',
      label: '',
      sortable: false,
      render: (row) => (
        <input
          type="checkbox"
          checked={selectedLeads.includes(row.id)}
          onChange={() => handleSelectLead(row.id)}
          onClick={(e) => e.stopPropagation()}
          className="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded"
        />
      ),
    },
    {
      key: 'name',
      label: 'Lead Name',
      sortable: true,
      render: (row) => (
        <div>
          <div className="text-sm font-medium text-gray-900 dark:text-white">
            {row.name}
          </div>
          {row.title && (
            <div className="text-sm text-gray-500 dark:text-gray-400">
              {row.title}
            </div>
          )}
        </div>
      ),
    },
    {
      key: 'company',
      label: 'Company',
      sortable: true,
    },
    {
      key: 'email',
      label: 'Email',
      sortable: true,
      render: (row) => (
        <a
          href={`mailto:${row.email}`}
          className="text-blue-600 dark:text-blue-400 hover:underline"
        >
          {row.email}
        </a>
      ),
    },
    {
      key: 'phone',
      label: 'Phone',
      render: (row) => row.phone || '-',
    },
    {
      key: 'status',
      label: 'Status',
      sortable: true,
      render: (row) => <StatusBadge status={row.status} />,
    },
    {
      key: 'amountEstimate',
      label: 'Value',
      sortable: true,
      render: (row) =>
        row.amountEstimate
          ? `$${parseFloat(row.amountEstimate).toLocaleString()}`
          : '-',
    },
    {
      key: 'createdAt',
      label: 'Created',
      sortable: true,
      render: (row) =>
        row.createdAt
          ? new Date(row.createdAt).toLocaleDateString()
          : '-',
    },
  ];

  const rowActions = (row) => (
    <div className="flex items-center justify-end space-x-2">
      {canConvert && row.status !== 'Converted' && (
        <button
          onClick={(e) => {
            e.stopPropagation();
            handleQuickConvert(row);
          }}
          className="text-green-600 dark:text-green-400 hover:text-green-900 dark:hover:text-green-300 p-1 rounded hover:bg-green-50 dark:hover:bg-green-900/20"
          title="Convert to Deal"
        >
          <ArrowPathIcon className="h-5 w-5" />
        </button>
      )}
      <button
        onClick={(e) => {
          e.stopPropagation();
          navigate(`/leads/${row.id}`);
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
            handleEditLead(row);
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
            setSelectedLead(row);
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

  if (loading && leads.length === 0) {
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
              Leads
            </h1>
            <p className="mt-1 text-sm text-gray-600 dark:text-gray-400">
              Manage and track your sales leads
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
              onClick={handleExport}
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
                Add Lead
              </Button>
            )}
          </div>
        </div>

        {/* Filters */}
        {showFilters && (
          <div className="mb-6 bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-4">
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                  Status
                </label>
                <select
                  value={filters.status}
                  onChange={(e) =>
                    setFilters({ ...filters, status: e.target.value })
                  }
                  className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                >
                  <option value="">All Statuses</option>
                  <option value="New">New</option>
                  <option value="Contacted">Contacted</option>
                  <option value="Qualified">Qualified</option>
                  <option value="Converted">Converted</option>
                  <option value="Lost">Lost</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                  Source
                </label>
                <select
                  value={filters.source}
                  onChange={(e) =>
                    setFilters({ ...filters, source: e.target.value })
                  }
                  className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                >
                  <option value="">All Sources</option>
                  <option value="Website">Website</option>
                  <option value="Referral">Referral</option>
                  <option value="Social Media">Social Media</option>
                  <option value="Email">Email</option>
                  <option value="Other">Other</option>
                </select>
              </div>
              <div className="flex items-end">
                <Button
                  variant="secondary"
                  onClick={() => setFilters({ status: '', source: '', assignedTo: '' })}
                >
                  Clear Filters
                </Button>
              </div>
            </div>
          </div>
        )}

        {/* Bulk Actions Bar */}
        {selectedLeads.length > 0 && (
          <div className="mb-4 bg-blue-50 dark:bg-blue-900/20 border border-blue-200 dark:border-blue-800 rounded-lg p-4">
            <div className="flex items-center justify-between">
              <div className="flex items-center space-x-3">
                <span className="text-sm font-medium text-blue-900 dark:text-blue-300">
                  {selectedLeads.length} lead{selectedLeads.length !== 1 ? 's' : ''} selected
                </span>
                <button
                  onClick={() => {
                    setSelectedLeads([]);
                    setShowBulkActions(false);
                  }}
                  className="text-sm text-blue-600 dark:text-blue-400 hover:text-blue-800 dark:hover:text-blue-200"
                >
                  Clear selection
                </button>
              </div>
              <div className="flex items-center space-x-2">
                {canConvert && (
                  <Button
                    variant="secondary"
                    size="sm"
                    onClick={handleBulkConvert}
                    icon={<ArrowPathIcon className="h-4 w-4" />}
                  >
                    Convert to Deals
                  </Button>
                )}
                {canDelete && (
                  <Button
                    variant="danger"
                    size="sm"
                    onClick={handleBulkDelete}
                    icon={<TrashIcon className="h-4 w-4" />}
                  >
                    Delete Selected
                  </Button>
                )}
              </div>
            </div>
          </div>
        )}

        {/* Data Table */}
        <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700">
          <div className="p-4 border-b border-gray-200 dark:border-gray-700">
            <div className="flex items-center justify-between">
              <SearchBar
                value={searchTerm}
                onChange={handleSearch}
                placeholder="Search leads by name, company, email..."
                className="max-w-md"
              />
              {leads.length > 0 && (
                <div className="flex items-center space-x-2">
                  <input
                    type="checkbox"
                    checked={selectedLeads.length === leads.length && leads.length > 0}
                    onChange={handleSelectAll}
                    className="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded"
                  />
                  <span className="text-sm text-gray-600 dark:text-gray-400">Select all</span>
                </div>
              )}
            </div>
          </div>

          {error && (
            <div className="px-4 py-3 bg-red-50 dark:bg-red-900/20 border-b border-red-200 dark:border-red-800">
              <div className="text-sm text-red-700 dark:text-red-400">
                Error loading leads: {error.message || 'Unknown error'}
              </div>
            </div>
          )}

          <DataTable
            columns={columns}
            data={leads}
            loading={loading}
            onRowClick={(row) => navigate(`/leads/${row.id}`)}
            onSort={handleSort}
            sortColumn={sortColumn}
            sortDirection={sortDirection}
            rowActions={rowActions}
            emptyMessage="No leads found. Try adjusting your search or filters."
          />

          {pagination && (
            <div className="px-4 py-3 border-t border-gray-200 dark:border-gray-700">
              <Pagination
                currentPage={pagination.page || currentPage}
                totalPages={pagination.totalPages || 1}
                onPageChange={setCurrentPage}
                hasNextPage={
                  pagination.page ? pagination.page < pagination.totalPages : false
                }
                hasPrevPage={pagination.page ? pagination.page > 1 : false}
                totalItems={pagination.totalElements || 0}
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

        {/* Create Lead Modal */}
        <Modal
          isOpen={showCreateModal}
          onClose={() => {
            setShowCreateModal(false);
            reset();
          }}
          title="Create New Lead"
          size="lg"
        >
          <form onSubmit={handleSubmit(handleCreateLead)} className="space-y-4">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <FormInput
                label="Lead Name"
                name="name"
                register={register}
                error={errors.name}
                required
                placeholder="John Doe"
              />
              <FormInput
                label="Company"
                name="company"
                register={register}
                error={errors.company}
                placeholder="Acme Inc."
              />
              <FormInput
                label="Email"
                name="email"
                type="email"
                register={register}
                error={errors.email}
                required
                placeholder="john@acme.com"
              />
              <FormInput
                label="Phone"
                name="phone"
                type="tel"
                register={register}
                error={errors.phone}
                placeholder="+1 (555) 123-4567"
              />
              <FormInput
                label="Title"
                name="title"
                register={register}
                error={errors.title}
                placeholder="CEO"
              />
              <FormInput
                label="Estimated Value"
                name="amountEstimate"
                type="number"
                register={register}
                error={errors.amountEstimate}
                placeholder="50000"
              />
              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                  Status
                </label>
                <select
                  {...register('status')}
                  className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                >
                  <option value="New">New</option>
                  <option value="Contacted">Contacted</option>
                  <option value="Qualified">Qualified</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                  Source
                </label>
                <select
                  {...register('source')}
                  className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                >
                  <option value="">Select Source</option>
                  <option value="Website">Website</option>
                  <option value="Referral">Referral</option>
                  <option value="Social Media">Social Media</option>
                  <option value="Email">Email</option>
                  <option value="Other">Other</option>
                </select>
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
              <Button type="submit" variant="primary" disabled={loading}>
                {loading ? 'Creating...' : 'Create Lead'}
              </Button>
            </div>
          </form>
        </Modal>

        {/* Edit Lead Modal */}
        <Modal
          isOpen={showEditModal}
          onClose={() => {
            setShowEditModal(false);
            setSelectedLead(null);
            reset();
          }}
          title="Edit Lead"
          size="lg"
        >
          {selectedLead && (
            <form onSubmit={handleSubmit(handleUpdateLead)} className="space-y-4">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <FormInput
                  label="Lead Name"
                  name="name"
                  register={register}
                  error={errors.name}
                  required
                  placeholder="John Doe"
                />
                <FormInput
                  label="Company"
                  name="company"
                  register={register}
                  error={errors.company}
                  placeholder="Acme Inc."
                />
                <FormInput
                  label="Email"
                  name="email"
                  type="email"
                  register={register}
                  error={errors.email}
                  required
                  placeholder="john@acme.com"
                />
                <FormInput
                  label="Phone"
                  name="phone"
                  type="tel"
                  register={register}
                  error={errors.phone}
                  placeholder="+1 (555) 123-4567"
                />
                <FormInput
                  label="Title"
                  name="title"
                  register={register}
                  error={errors.title}
                  placeholder="CEO"
                />
                <FormInput
                  label="Estimated Value"
                  name="amountEstimate"
                  type="number"
                  register={register}
                  error={errors.amountEstimate}
                  placeholder="50000"
                />
                <div>
                  <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                    Status
                  </label>
                  <select
                    {...register('status')}
                    className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                  >
                    <option value="New">New</option>
                    <option value="Contacted">Contacted</option>
                    <option value="Qualified">Qualified</option>
                    <option value="Converted">Converted</option>
                    <option value="Lost">Lost</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                    Source
                  </label>
                  <select
                    {...register('source')}
                    className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                  >
                    <option value="">Select Source</option>
                    <option value="Website">Website</option>
                    <option value="Referral">Referral</option>
                    <option value="Social Media">Social Media</option>
                    <option value="Email">Email</option>
                    <option value="Other">Other</option>
                  </select>
                </div>
                {/* Assign to Sales Person (Admin only) */}
                {isAdmin && (
                  <div>
                    <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                      Assign To (Sales Person)
                    </label>
                    <select
                      {...register('assignedToId')}
                      className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                      disabled={loadingSalesUsers}
                    >
                      <option value="">Unassigned</option>
                      {salesUsers.map((salesUser) => (
                        <option key={salesUser.id} value={salesUser.id}>
                          {salesUser.username} ({salesUser.email})
                        </option>
                      ))}
                    </select>
                    <p className="mt-1 text-xs text-gray-500 dark:text-gray-400">
                      Admin can reassign leads to any sales person
                    </p>
                  </div>
                )}
              </div>
              <div className="flex justify-end space-x-3 pt-4 border-t border-gray-200 dark:border-gray-700">
                <Button
                  type="button"
                  variant="secondary"
                  onClick={() => {
                    setShowEditModal(false);
                    setSelectedLead(null);
                    reset();
                  }}
                >
                  Cancel
                </Button>
                <Button type="submit" variant="primary" disabled={loading}>
                  {loading ? 'Updating...' : 'Update Lead'}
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
            setSelectedLead(null);
          }}
          onConfirm={handleDeleteLead}
          title="Delete Lead"
          message={`Are you sure you want to delete "${selectedLead?.name}"? This action cannot be undone.`}
          confirmVariant="danger"
          loading={loading}
        />

        {/* Convert Lead Modal */}
        <ConfirmDialog
          isOpen={showConvertModal}
          onClose={() => {
            setShowConvertModal(false);
            setLeadToConvert(null);
          }}
          onConfirm={handleConvertLead}
          title="Convert Lead to Deal"
          message={`Are you sure you want to convert "${leadToConvert?.name}" to a deal? This will mark the lead as converted.`}
          confirmText="Convert"
          cancelText="Cancel"
          loading={loading}
        />
      </div>
    </Layout>
  );
};

export default LeadsPage;
