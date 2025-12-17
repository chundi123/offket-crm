import React, { useState, useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { fetchDeals, createDeal, updateDeal, deleteDeal } from '../../store/slices/dealSlice';
import { canPerformOperation } from '../../utils/permissions';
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
  CurrencyDollarIcon,
  ArrowPathIcon,
  Squares2X2Icon,
} from '@heroicons/react/24/outline';
import { useForm } from 'react-hook-form';

const DealsPage = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();
  const { deals, loading, pagination, error } = useSelector(
    (state) => state.deals
  );
  const { user } = useSelector((state) => state.auth);
  const userRoles = user?.roles || [];

  // Permission checks - Admin has full access
  const normalizedRoles = Array.isArray(userRoles) 
    ? userRoles.map(r => typeof r === 'string' ? r.replace(/^ROLE_/, '').toUpperCase() : r)
    : [userRoles];
  const isAdmin = normalizedRoles.includes('ADMIN') || normalizedRoles.includes('SUPER_ADMIN');
  
  const canCreate = isAdmin || canPerformOperation(userRoles, 'deals', 'create');
  const canUpdate = isAdmin || canPerformOperation(userRoles, 'deals', 'update');
  const canDelete = isAdmin || canPerformOperation(userRoles, 'deals', 'delete');

  const [searchTerm, setSearchTerm] = useState('');
  const [debouncedSearchTerm, setDebouncedSearchTerm] = useState('');
  const [currentPage, setCurrentPage] = useState(1);
  const [sortColumn, setSortColumn] = useState('createdAt');
  const [sortDirection, setSortDirection] = useState('desc');
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [showEditModal, setShowEditModal] = useState(false);
  const [showDeleteDialog, setShowDeleteDialog] = useState(false);
  const [selectedDeal, setSelectedDeal] = useState(null);
  const [toast, setToast] = useState({ show: false, message: '', type: 'success' });
  const [filters, setFilters] = useState({
    stage: '',
    status: '',
    assignedTo: '',
  });
  const [showFilters, setShowFilters] = useState(false);
  const [selectedDeals, setSelectedDeals] = useState([]);
  const [showBulkActions, setShowBulkActions] = useState(false);
  const [showStageChangeModal, setShowStageChangeModal] = useState(false);
  const [dealToChangeStage, setDealToChangeStage] = useState(null);
  const [newStage, setNewStage] = useState('');
  const [salesUsers, setSalesUsers] = useState([]);
  const [loadingSalesUsers, setLoadingSalesUsers] = useState(false);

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

  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedSearchTerm(searchTerm);
      setCurrentPage(1);
    }, 300);
    return () => clearTimeout(timer);
  }, [searchTerm]);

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

  useEffect(() => {
    dispatch(
      fetchDeals({
        page: currentPage,
        search: debouncedSearchTerm,
        size: 20,
        sort: sortColumn,
        direction: sortDirection,
        ...filters,
      })
    );
  }, [dispatch, currentPage, debouncedSearchTerm, sortColumn, sortDirection, filters]);

  const handleSort = (column, direction) => {
    setSortColumn(column);
    setSortDirection(direction);
  };

  const handleCreateDeal = async (data) => {
    try {
      // Transform form data to match backend DTO
      const dealData = {
        title: data.title,
        amount: data.value ? parseFloat(data.value) : null, // Map 'value' to 'amount'
        stage: data.stage,
        pipelineStageId: data.pipelineStageId || null,
        ownerId: data.ownerId || null,
        leadId: data.leadId || null,
      };
      await dispatch(createDeal(dealData)).unwrap();
      setShowCreateModal(false);
      reset();
      setToast({ show: true, message: 'Deal created successfully!', type: 'success' });
      dispatch(fetchDeals({ page: currentPage, search: debouncedSearchTerm, size: 20 }));
    } catch (error) {
      setToast({ show: true, message: error?.message || 'Failed to create deal', type: 'error' });
    }
  };

  const handleEditDeal = (deal) => {
    setSelectedDeal(deal);
    setValue('title', deal.title || '');
    setValue('value', deal.value || '');
    setValue('contactId', deal.contact?.id || '');
    setValue('expectedCloseDate', deal.expectedCloseDate ? deal.expectedCloseDate.split('T')[0] : '');
    setValue('stage', deal.stage || 'Prospecting');
    setValue('probability', deal.probability || 0);
    setValue('ownerId', deal.owner?.id || deal.ownerId || '');
    setShowEditModal(true);
  };

  const handleUpdateDeal = async (data) => {
    try {
      // Transform form data to match backend DTO
      const dealData = {
        title: data.title,
        amount: data.value ? parseFloat(data.value) : null, // Map 'value' to 'amount'
        stage: data.stage,
        pipelineStageId: data.pipelineStageId || null,
        ownerId: data.ownerId || null,
        leadId: data.leadId || null,
      };
      await dispatch(updateDeal({ id: selectedDeal.id, data: dealData })).unwrap();
      setShowEditModal(false);
      setSelectedDeal(null);
      reset();
      setToast({ show: true, message: 'Deal updated successfully!', type: 'success' });
      dispatch(fetchDeals({ page: currentPage, search: debouncedSearchTerm, size: 20 }));
    } catch (error) {
      setToast({ show: true, message: error?.message || 'Failed to update deal', type: 'error' });
    }
  };

  const handleDeleteDeal = async () => {
    try {
      await dispatch(deleteDeal(selectedDeal.id)).unwrap();
      setShowDeleteDialog(false);
      setSelectedDeal(null);
      setToast({ show: true, message: 'Deal deleted successfully!', type: 'success' });
      dispatch(fetchDeals({ page: currentPage, search: debouncedSearchTerm, size: 20 }));
    } catch (error) {
      setToast({ show: true, message: error?.message || 'Failed to delete deal', type: 'error' });
    }
  };

  // Quick stage change
  const handleQuickStageChange = (deal) => {
    setDealToChangeStage(deal);
    setNewStage(deal.stage || 'Prospecting');
    setShowStageChangeModal(true);
  };

  const handleUpdateStage = async () => {
    if (!dealToChangeStage || !newStage) return;
    try {
      await dispatch(updateDeal({ 
        id: dealToChangeStage.id, 
        data: { ...dealToChangeStage, stage: newStage } 
      })).unwrap();
      setShowStageChangeModal(false);
      setDealToChangeStage(null);
      setNewStage('');
      setToast({ show: true, message: 'Deal stage updated successfully!', type: 'success' });
      dispatch(fetchDeals({ page: currentPage, search: debouncedSearchTerm, size: 20 }));
    } catch (error) {
      setToast({ show: true, message: error?.message || 'Failed to update stage', type: 'error' });
    }
  };

  // Bulk actions
  const handleBulkDelete = async () => {
    if (selectedDeals.length === 0) return;
    try {
      await Promise.all(selectedDeals.map(id => dispatch(deleteDeal(id)).unwrap()));
      setSelectedDeals([]);
      setShowBulkActions(false);
      setToast({ show: true, message: `${selectedDeals.length} deals deleted successfully!`, type: 'success' });
      dispatch(fetchDeals({ page: currentPage, search: debouncedSearchTerm, size: 20 }));
    } catch (error) {
      setToast({ show: true, message: error?.message || 'Failed to delete deals', type: 'error' });
    }
  };

  const handleBulkStageChange = async (stage) => {
    if (selectedDeals.length === 0 || !stage) return;
    try {
      await Promise.all(selectedDeals.map(id => {
        const deal = deals.find(d => d.id === id);
        if (deal) {
          return dispatch(updateDeal({ id, data: { ...deal, stage } })).unwrap();
        }
      }));
      setSelectedDeals([]);
      setShowBulkActions(false);
      setToast({ show: true, message: `${selectedDeals.length} deals updated successfully!`, type: 'success' });
      dispatch(fetchDeals({ page: currentPage, search: debouncedSearchTerm, size: 20 }));
    } catch (error) {
      setToast({ show: true, message: error?.message || 'Failed to update deals', type: 'error' });
    }
  };

  const handleSelectDeal = (dealId) => {
    setSelectedDeals(prev => 
      prev.includes(dealId) 
        ? prev.filter(id => id !== dealId)
        : [...prev, dealId]
    );
  };

  const handleSelectAll = () => {
    if (selectedDeals.length === deals.length) {
      setSelectedDeals([]);
    } else {
      setSelectedDeals(deals.map(deal => deal.id));
    }
  };

  // Export functionality
  const handleExport = () => {
    const csvContent = [
      ['Title', 'Contact', 'Value', 'Stage', 'Probability', 'Expected Close', 'Assigned To', 'Created'].join(','),
      ...deals.map(deal => [
        deal.title || '',
        deal.contact?.name || '',
        deal.value || '',
        deal.stage || '',
        deal.probability || 0,
        deal.expectedCloseDate ? new Date(deal.expectedCloseDate).toLocaleDateString() : '',
        deal.assignedTo?.name || '',
        deal.createdAt ? new Date(deal.createdAt).toLocaleDateString() : ''
      ].join(','))
    ].join('\n');

    const blob = new Blob([csvContent], { type: 'text/csv' });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `deals_export_${new Date().toISOString().split('T')[0]}.csv`;
    a.click();
    window.URL.revokeObjectURL(url);
    setToast({ show: true, message: 'Deals exported successfully!', type: 'success' });
  };

  const StageBadge = ({ stage }) => {
    const stageClasses = {
      Prospecting: 'bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-400',
      Qualification: 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400',
      Proposal: 'bg-purple-100 text-purple-800 dark:bg-purple-900/30 dark:text-purple-400',
      Negotiation: 'bg-orange-100 text-orange-800 dark:bg-orange-900/30 dark:text-orange-400',
      'Closed Won': 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400',
      'Closed Lost': 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400',
    };
    return (
      <span
        className={`px-2 py-1 inline-flex text-xs leading-5 font-semibold rounded-full ${
          stageClasses[stage] || 'bg-gray-100 text-gray-800 dark:bg-gray-700 dark:text-gray-300'
        }`}
      >
        {stage}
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
          checked={selectedDeals.includes(row.id)}
          onChange={() => handleSelectDeal(row.id)}
          onClick={(e) => e.stopPropagation()}
          className="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded"
        />
      ),
    },
    {
      key: 'title',
      label: 'Deal Name',
      sortable: true,
      render: (row) => (
        <div>
          <div className="text-sm font-medium text-gray-900 dark:text-white">
            {row.title}
          </div>
          {row.contact?.name && (
            <div className="text-sm text-gray-500 dark:text-gray-400">
              {row.contact.name}
            </div>
          )}
        </div>
      ),
    },
    {
      key: 'contact',
      label: 'Contact',
      sortable: true,
      render: (row) => row.contact?.name || '-',
    },
    {
      key: 'value',
      label: 'Value',
      sortable: true,
      render: (row) =>
        row.value ? `$${parseFloat(row.value).toLocaleString()}` : '-',
    },
    {
      key: 'stage',
      label: 'Stage',
      sortable: true,
      render: (row) => (
        <div className="flex items-center space-x-2">
          <StageBadge stage={row.stage} />
          {canUpdate && (
            <button
              onClick={(e) => {
                e.stopPropagation();
                handleQuickStageChange(row);
              }}
              className="text-gray-400 hover:text-gray-600 dark:hover:text-gray-300"
              title="Change Stage"
            >
              <ArrowPathIcon className="h-4 w-4" />
            </button>
          )}
        </div>
      ),
    },
    {
      key: 'probability',
      label: 'Probability',
      sortable: true,
      render: (row) => (
        <div className="flex items-center">
          <div className="w-16 bg-gray-200 dark:bg-gray-700 rounded-full h-2 mr-2">
            <div
              className="bg-blue-600 h-2 rounded-full"
              style={{ width: `${row.probability || 0}%` }}
            ></div>
          </div>
          <span className="text-sm text-gray-900 dark:text-white">
            {row.probability || 0}%
          </span>
        </div>
      ),
    },
    {
      key: 'expectedCloseDate',
      label: 'Expected Close',
      sortable: true,
      render: (row) =>
        row.expectedCloseDate
          ? new Date(row.expectedCloseDate).toLocaleDateString()
          : '-',
    },
    {
      key: 'assignedTo',
      label: 'Assigned To',
      sortable: true,
      render: (row) => row.assignedTo?.name || 'Unassigned',
    },
  ];

  const rowActions = (row) => (
    <div className="flex items-center justify-end space-x-2">
      <button
        onClick={(e) => {
          e.stopPropagation();
          navigate(`/deals/${row.id}`);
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
            handleEditDeal(row);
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
            setSelectedDeal(row);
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

  if (loading && deals.length === 0) {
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
              Deals
            </h1>
            <p className="mt-1 text-sm text-gray-600 dark:text-gray-400">
              Manage your sales deals and pipeline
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
                Add Deal
              </Button>
            )}
          </div>
        </div>

        {/* Bulk Actions Bar */}
        {selectedDeals.length > 0 && (
          <div className="mb-4 bg-blue-50 dark:bg-blue-900/20 border border-blue-200 dark:border-blue-800 rounded-lg p-4">
            <div className="flex items-center justify-between">
              <div className="flex items-center space-x-3">
                <span className="text-sm font-medium text-blue-900 dark:text-blue-300">
                  {selectedDeals.length} deal{selectedDeals.length !== 1 ? 's' : ''} selected
                </span>
                <button
                  onClick={() => {
                    setSelectedDeals([]);
                    setShowBulkActions(false);
                  }}
                  className="text-sm text-blue-600 dark:text-blue-400 hover:text-blue-800 dark:hover:text-blue-200"
                >
                  Clear selection
                </button>
              </div>
              <div className="flex items-center space-x-2">
                {canUpdate && (
                  <select
                    onChange={(e) => {
                      if (e.target.value) {
                        handleBulkStageChange(e.target.value);
                        e.target.value = '';
                      }
                    }}
                    className="text-sm px-3 py-1.5 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                  >
                    <option value="">Change Stage...</option>
                    <option value="Prospecting">Prospecting</option>
                    <option value="Qualification">Qualification</option>
                    <option value="Proposal">Proposal</option>
                    <option value="Negotiation">Negotiation</option>
                    <option value="Closed Won">Closed Won</option>
                    <option value="Closed Lost">Closed Lost</option>
                  </select>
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

        {showFilters && (
          <div className="mb-6 bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-4">
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                  Stage
                </label>
                <select
                  value={filters.stage}
                  onChange={(e) =>
                    setFilters({ ...filters, stage: e.target.value })
                  }
                  className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                >
                  <option value="">All Stages</option>
                  <option value="Prospecting">Prospecting</option>
                  <option value="Qualification">Qualification</option>
                  <option value="Proposal">Proposal</option>
                  <option value="Negotiation">Negotiation</option>
                  <option value="Closed Won">Closed Won</option>
                  <option value="Closed Lost">Closed Lost</option>
                </select>
              </div>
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
                  <option value="Active">Active</option>
                  <option value="On Hold">On Hold</option>
                  <option value="Lost">Lost</option>
                </select>
              </div>
              <div className="flex items-end">
                <Button
                  variant="secondary"
                  onClick={() => setFilters({ stage: '', status: '', assignedTo: '' })}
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
              placeholder="Search deals by name, contact, company..."
              className="max-w-md"
            />
          </div>

          {error && (
            <div className="px-4 py-3 bg-red-50 dark:bg-red-900/20 border-b border-red-200 dark:border-red-800">
              <div className="text-sm text-red-700 dark:text-red-400">
                Error loading deals: {error.message || 'Unknown error'}
              </div>
            </div>
          )}

          <div className="p-4 border-b border-gray-200 dark:border-gray-700">
            <div className="flex items-center justify-between">
              <SearchBar
                value={searchTerm}
                onChange={setSearchTerm}
                placeholder="Search deals by name, contact, company..."
                className="max-w-md"
              />
              {deals.length > 0 && (
                <div className="flex items-center space-x-2">
                  <input
                    type="checkbox"
                    checked={selectedDeals.length === deals.length && deals.length > 0}
                    onChange={handleSelectAll}
                    className="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded"
                  />
                  <span className="text-sm text-gray-600 dark:text-gray-400">Select all</span>
                </div>
              )}
            </div>
          </div>

          <DataTable
            columns={columns}
            data={deals}
            loading={loading}
            onRowClick={(row) => navigate(`/deals/${row.id}`)}
            onSort={handleSort}
            sortColumn={sortColumn}
            sortDirection={sortDirection}
            rowActions={rowActions}
            emptyMessage="No deals found. Try adjusting your search or filters."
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

        {/* Create Deal Modal */}
        <Modal
          isOpen={showCreateModal}
          onClose={() => {
            setShowCreateModal(false);
            reset();
          }}
          title="Create New Deal"
          size="lg"
        >
          <form onSubmit={handleSubmit(handleCreateDeal)} className="space-y-4">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <FormInput
                label="Deal Title"
                name="title"
                register={register}
                error={errors.title}
                required
                placeholder="Q4 Enterprise Deal"
              />
              <FormInput
                label="Deal Value"
                name="value"
                type="number"
                register={register}
                error={errors.value}
                required
                placeholder="50000"
              />
              <FormInput
                label="Contact ID"
                name="contactId"
                type="number"
                register={register}
                error={errors.contactId}
                placeholder="Contact ID (optional)"
              />
              <FormInput
                label="Expected Close Date"
                name="expectedCloseDate"
                type="date"
                register={register}
                error={errors.expectedCloseDate}
              />
              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                  Stage <span className="text-red-500">*</span>
                </label>
                <select
                  {...register('stage', { required: true })}
                  className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                >
                  <option value="">Select Stage</option>
                  <option value="Prospecting">Prospecting</option>
                  <option value="Qualification">Qualification</option>
                  <option value="Proposal">Proposal</option>
                  <option value="Negotiation">Negotiation</option>
                  <option value="Closed Won">Closed Won</option>
                  <option value="Closed Lost">Closed Lost</option>
                </select>
                {errors.stage && (
                  <p className="mt-1 text-sm text-red-600 dark:text-red-400">{errors.stage.message}</p>
                )}
              </div>
              <FormInput
                label="Probability (%)"
                name="probability"
                type="number"
                register={register}
                error={errors.probability}
                placeholder="50"
                min="0"
                max="100"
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
                {loading ? 'Creating...' : 'Create Deal'}
              </Button>
            </div>
          </form>
        </Modal>

        {/* Edit Deal Modal */}
        <Modal
          isOpen={showEditModal}
          onClose={() => {
            setShowEditModal(false);
            setSelectedDeal(null);
            reset();
          }}
          title="Edit Deal"
          size="lg"
        >
          {selectedDeal && (
            <form onSubmit={handleSubmit(handleUpdateDeal)} className="space-y-4">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <FormInput
                  label="Deal Title"
                  name="title"
                  register={register}
                  error={errors.title}
                  required
                  placeholder="Q4 Enterprise Deal"
                />
                <FormInput
                  label="Deal Value"
                  name="value"
                  type="number"
                  register={register}
                  error={errors.value}
                  required
                  placeholder="50000"
                />
                <FormInput
                  label="Contact ID"
                  name="contactId"
                  type="number"
                  register={register}
                  error={errors.contactId}
                  placeholder="Contact ID (optional)"
                />
                <FormInput
                  label="Expected Close Date"
                  name="expectedCloseDate"
                  type="date"
                  register={register}
                  error={errors.expectedCloseDate}
                />
                <div>
                  <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                    Stage <span className="text-red-500">*</span>
                  </label>
                  <select
                    {...register('stage', { required: true })}
                    className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                  >
                    <option value="Prospecting">Prospecting</option>
                    <option value="Qualification">Qualification</option>
                    <option value="Proposal">Proposal</option>
                    <option value="Negotiation">Negotiation</option>
                    <option value="Closed Won">Closed Won</option>
                    <option value="Closed Lost">Closed Lost</option>
                  </select>
                </div>
                <FormInput
                  label="Probability (%)"
                  name="probability"
                  type="number"
                  register={register}
                  error={errors.probability}
                  placeholder="50"
                  min="0"
                  max="100"
                />
                {/* Assign to Sales Person (Admin only) */}
                {isAdmin && (
                  <div>
                    <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                      Assign To (Sales Person)
                    </label>
                    <select
                      {...register('ownerId')}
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
                      Admin can reassign deals to any sales person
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
                    setSelectedDeal(null);
                    reset();
                  }}
                >
                  Cancel
                </Button>
                <Button type="submit" variant="primary" disabled={loading}>
                  {loading ? 'Updating...' : 'Update Deal'}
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
            setSelectedDeal(null);
          }}
          onConfirm={handleDeleteDeal}
          title="Delete Deal"
          message={`Are you sure you want to delete "${selectedDeal?.title}"? This action cannot be undone.`}
          confirmVariant="danger"
          loading={loading}
        />

        {/* Stage Change Modal */}
        <Modal
          isOpen={showStageChangeModal}
          onClose={() => {
            setShowStageChangeModal(false);
            setDealToChangeStage(null);
            setNewStage('');
          }}
          title="Change Deal Stage"
          size="md"
        >
          {dealToChangeStage && (
            <div className="space-y-4">
              <div>
                <p className="text-sm text-gray-600 dark:text-gray-400 mb-2">
                  Deal: <span className="font-medium text-gray-900 dark:text-white">{dealToChangeStage.title}</span>
                </p>
                <p className="text-sm text-gray-600 dark:text-gray-400 mb-4">
                  Current Stage: <span className="font-medium text-gray-900 dark:text-white">{dealToChangeStage.stage}</span>
                </p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                  New Stage <span className="text-red-500">*</span>
                </label>
                <select
                  value={newStage}
                  onChange={(e) => setNewStage(e.target.value)}
                  className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                >
                  <option value="">Select Stage</option>
                  <option value="Prospecting">Prospecting</option>
                  <option value="Qualification">Qualification</option>
                  <option value="Proposal">Proposal</option>
                  <option value="Negotiation">Negotiation</option>
                  <option value="Closed Won">Closed Won</option>
                  <option value="Closed Lost">Closed Lost</option>
                </select>
              </div>
              <div className="flex justify-end space-x-3 pt-4 border-t border-gray-200 dark:border-gray-700">
                <Button
                  type="button"
                  variant="secondary"
                  onClick={() => {
                    setShowStageChangeModal(false);
                    setDealToChangeStage(null);
                    setNewStage('');
                  }}
                >
                  Cancel
                </Button>
                <Button
                  type="button"
                  variant="primary"
                  onClick={handleUpdateStage}
                  disabled={!newStage || loading}
                >
                  {loading ? 'Updating...' : 'Update Stage'}
                </Button>
              </div>
            </div>
          )}
        </Modal>
      </div>
    </Layout>
  );
};

export default DealsPage;
