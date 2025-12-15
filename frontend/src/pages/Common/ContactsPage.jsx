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
import Avatar from '../../components/ui/Avatar';
import contactApi from '../../api/contactApi';
import {
  PlusIcon,
  FunnelIcon,
  ArrowDownTrayIcon,
  PencilIcon,
  TrashIcon,
  EyeIcon,
  EnvelopeIcon,
  PhoneIcon,
} from '@heroicons/react/24/outline';
import { useForm } from 'react-hook-form';

const ContactsPage = () => {
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();
  const [contacts, setContacts] = useState([]);
  const [loading, setLoading] = useState(false);
  const [searchTerm, setSearchTerm] = useState('');
  const [currentPage, setCurrentPage] = useState(1);
  const [sortColumn, setSortColumn] = useState('createdAt');
  const [sortDirection, setSortDirection] = useState('desc');
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [showEditModal, setShowEditModal] = useState(false);
  const [showDeleteDialog, setShowDeleteDialog] = useState(false);
  const [selectedContact, setSelectedContact] = useState(null);
  const [toast, setToast] = useState({ show: false, message: '', type: 'success' });
  const [totalPages, setTotalPages] = useState(1);
  const [filters, setFilters] = useState({ type: '', company: '' });
  const [showFilters, setShowFilters] = useState(false);

  const { register, handleSubmit, formState: { errors }, reset, setValue } = useForm();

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
    fetchContacts();
  }, [currentPage, searchTerm, sortColumn, sortDirection, filters]);

  const fetchContacts = async () => {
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
      const response = await contactApi.getAll(params);
      const data = response.data;
      setContacts(data.content || []);
      setTotalPages(data.totalPages || 1);
    } catch (error) {
      console.error('Error fetching contacts:', error);
      setToast({ show: true, message: 'Failed to load contacts', type: 'error' });
    } finally {
      setLoading(false);
    }
  };

  const handleSort = (column, direction) => {
    setSortColumn(column);
    setSortDirection(direction);
  };

  const handleCreateContact = async (data) => {
    try {
      // Combine firstName and lastName into name (backend expects single 'name' field)
      const contactData = {
        ...data,
        name: `${data.firstName || ''} ${data.lastName || ''}`.trim() || data.name || '',
        jobTitle: data.title || data.jobTitle || '',
      };
      // Remove firstName, lastName, title as backend doesn't expect them
      delete contactData.firstName;
      delete contactData.lastName;
      delete contactData.title;
      
      await contactApi.create(contactData);
      setShowCreateModal(false);
      reset();
      setToast({ show: true, message: 'Contact created successfully!', type: 'success' });
      fetchContacts();
    } catch (error) {
      setToast({ show: true, message: error?.response?.data?.message || 'Failed to create contact', type: 'error' });
    }
  };

  const handleEditContact = (contact) => {
    setSelectedContact(contact);
    // Split name into firstName and lastName for form display
    const nameParts = (contact.name || '').split(' ');
    setValue('name', contact.name || '');
    setValue('firstName', nameParts[0] || '');
    setValue('lastName', nameParts.slice(1).join(' ') || '');
    setValue('email', contact.email || '');
    setValue('phone', contact.phone || '');
    setValue('company', contact.company || '');
    setValue('title', contact.jobTitle || '');
    setValue('jobTitle', contact.jobTitle || contact.title || '');
    setValue('status', contact.status || 'ACTIVE');
    setShowEditModal(true);
  };

  const handleUpdateContact = async (data) => {
    try {
      // Combine firstName and lastName into name (backend expects single 'name' field)
      const contactData = {
        ...data,
        name: `${data.firstName || ''} ${data.lastName || ''}`.trim() || data.name || '',
        jobTitle: data.title || data.jobTitle || '',
      };
      // Remove firstName, lastName, title as backend doesn't expect them
      delete contactData.firstName;
      delete contactData.lastName;
      delete contactData.title;
      
      await contactApi.update(selectedContact.id, contactData);
      setShowEditModal(false);
      setSelectedContact(null);
      reset();
      setToast({ show: true, message: 'Contact updated successfully!', type: 'success' });
      fetchContacts();
    } catch (error) {
      setToast({ show: true, message: error?.response?.data?.message || 'Failed to update contact', type: 'error' });
    }
  };

  const handleDeleteContact = async () => {
    try {
      await contactApi.delete(selectedContact.id);
      setShowDeleteDialog(false);
      setSelectedContact(null);
      setToast({ show: true, message: 'Contact deleted successfully!', type: 'success' });
      fetchContacts();
    } catch (error) {
      setToast({ show: true, message: error?.response?.data?.message || 'Failed to delete contact', type: 'error' });
    }
  };

  const columns = [
    {
      key: 'name',
      label: 'Contact',
      sortable: true,
      render: (row) => (
        <div className="flex items-center space-x-3">
          <Avatar name={row.name} size="sm" />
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
          className="text-blue-600 dark:text-blue-400 hover:underline flex items-center"
        >
          <EnvelopeIcon className="h-4 w-4 mr-1" />
          {row.email}
        </a>
      ),
    },
    {
      key: 'phone',
      label: 'Phone',
      render: (row) => (
        row.phone ? (
          <a
            href={`tel:${row.phone}`}
            className="text-blue-600 dark:text-blue-400 hover:underline flex items-center"
          >
            <PhoneIcon className="h-4 w-4 mr-1" />
            {row.phone}
          </a>
        ) : '-'
      ),
    },
    {
      key: 'type',
      label: 'Type',
      sortable: true,
      render: (row) => (
        <span
          className={`px-2 py-1 inline-flex text-xs leading-5 font-semibold rounded-full ${
            row.type === 'Customer'
              ? 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400'
              : 'bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-400'
          }`}
        >
          {row.type}
        </span>
      ),
    },
  ];

  const rowActions = (row) => (
    <div className="flex items-center justify-end space-x-2">
      <button
        onClick={(e) => {
          e.stopPropagation();
          navigate(`/contacts/${row.id}`);
        }}
        className="text-blue-600 dark:text-blue-400 hover:text-blue-900 dark:hover:text-blue-300"
        title="View Details"
      >
        <EyeIcon className="h-5 w-5" />
      </button>
      <button
        onClick={(e) => {
          e.stopPropagation();
          handleEditContact(row);
        }}
        className="text-gray-600 dark:text-gray-400 hover:text-gray-900 dark:hover:text-gray-300"
        title="Edit"
      >
        <PencilIcon className="h-5 w-5" />
      </button>
      <button
        onClick={(e) => {
          e.stopPropagation();
          setSelectedContact(row);
          setShowDeleteDialog(true);
        }}
        className="text-red-600 dark:text-red-400 hover:text-red-900 dark:hover:text-red-300"
        title="Delete"
      >
        <TrashIcon className="h-5 w-5" />
      </button>
    </div>
  );

  if (loading && contacts.length === 0) {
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
              Contacts
            </h1>
            <p className="mt-1 text-sm text-gray-600 dark:text-gray-400">
              Manage your contacts and customer relationships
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
              Add Contact
            </Button>
          </div>
        </div>

        {showFilters && (
          <div className="mb-6 bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-4">
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                  Type
                </label>
                <select
                  value={filters.type}
                  onChange={(e) => setFilters({ ...filters, type: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                >
                  <option value="">All Types</option>
                  <option value="Customer">Customer</option>
                  <option value="Lead">Lead</option>
                  <option value="Partner">Partner</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                  Company
                </label>
                <input
                  type="text"
                  value={filters.company}
                  onChange={(e) => setFilters({ ...filters, company: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                  placeholder="Filter by company"
                />
              </div>
              <div className="flex items-end">
                <Button
                  variant="secondary"
                  onClick={() => setFilters({ type: '', company: '' })}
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
              placeholder="Search contacts by name, email, company..."
              className="max-w-md"
            />
          </div>

          <DataTable
            columns={columns}
            data={contacts}
            loading={loading}
            onRowClick={(row) => navigate(`/contacts/${row.id}`)}
            onSort={handleSort}
            sortColumn={sortColumn}
            sortDirection={sortDirection}
            rowActions={rowActions}
            emptyMessage="No contacts found. Try adjusting your search or filters."
          />

          <div className="px-4 py-3 border-t border-gray-200 dark:border-gray-700">
            <Pagination
              currentPage={currentPage}
              totalPages={totalPages}
              onPageChange={setCurrentPage}
              hasNextPage={currentPage < totalPages}
              hasPrevPage={currentPage > 1}
              totalItems={contacts.length}
              itemsPerPage={20}
            />
          </div>
        </div>

        {/* Edit Contact Modal */}
        <Modal
          isOpen={showEditModal}
          onClose={() => {
            setShowEditModal(false);
            setSelectedContact(null);
            reset();
          }}
          title="Edit Contact"
          size="lg"
        >
          <form onSubmit={handleSubmit(handleUpdateContact)} className="space-y-4">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <FormInput
                label="First Name"
                name="firstName"
                register={register}
                error={errors.firstName}
                required
              />
              <FormInput
                label="Last Name"
                name="lastName"
                register={register}
                error={errors.lastName}
                required
              />
              <FormInput
                label="Email"
                name="email"
                type="email"
                register={register}
                error={errors.email}
                required
              />
              <FormInput
                label="Phone"
                name="phone"
                type="tel"
                register={register}
                error={errors.phone}
              />
              <FormInput
                label="Company"
                name="company"
                register={register}
                error={errors.company}
              />
              <FormInput
                label="Title"
                name="jobTitle"
                register={register}
                error={errors.jobTitle}
              />
            </div>
            <div className="flex justify-end space-x-3 pt-4 border-t border-gray-200 dark:border-gray-700">
              <Button
                type="button"
                variant="secondary"
                onClick={() => {
                  setShowEditModal(false);
                  setSelectedContact(null);
                  reset();
                }}
              >
                Cancel
              </Button>
              <Button type="submit" variant="primary">
                Update Contact
              </Button>
            </div>
          </form>
        </Modal>

        {/* Delete Confirmation */}
        <ConfirmDialog
          isOpen={showDeleteDialog}
          onClose={() => {
            setShowDeleteDialog(false);
            setSelectedContact(null);
          }}
          onConfirm={handleDeleteContact}
          title="Delete Contact"
          message={`Are you sure you want to delete contact "${selectedContact?.name}"? This action cannot be undone.`}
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
            reset();
          }}
          title="Create New Contact"
          size="lg"
        >
          <form onSubmit={handleSubmit(handleCreateContact)} className="space-y-4">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <FormInput
                label="First Name"
                name="firstName"
                register={register}
                error={errors.firstName}
                required
                placeholder="John"
              />
              <FormInput
                label="Last Name"
                name="lastName"
                register={register}
                error={errors.lastName}
                required
                placeholder="Doe"
              />
              <FormInput
                label="Email"
                name="email"
                type="email"
                register={register}
                error={errors.email}
                required
                placeholder="john@example.com"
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
                label="Company"
                name="company"
                register={register}
                error={errors.company}
                placeholder="Acme Inc"
              />
              <FormInput
                label="Title"
                name="title"
                register={register}
                error={errors.title}
                placeholder="CEO"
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
              <Button type="submit" variant="primary">
                Create Contact
              </Button>
            </div>
          </form>
        </Modal>
      </div>
    </Layout>
  );
};

export default ContactsPage;
