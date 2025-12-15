import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import { fetchLeadById, convertLead, updateLead, deleteLead } from '../../store/slices/leadSlice';
import { canPerformOperation, canConvertLead } from '../../utils/permissions';
import Layout from '../../components/layout/Layout';
import Button from '../../components/ui/Button';
import Modal from '../../components/ui/Modal';
import ConfirmDialog from '../../components/ui/ConfirmDialog';
import Loader from '../../components/ui/Loader';
import ActivityTimeline from '../../components/ui/ActivityTimeline';
import Avatar from '../../components/ui/Avatar';
import FormInput from '../../components/forms/FormInput';
import Toast from '../../components/ui/Toast';
import {
  ArrowLeftIcon,
  PencilIcon,
  TrashIcon,
  CheckCircleIcon,
  PhoneIcon,
  EnvelopeIcon,
  BuildingOfficeIcon,
  CurrencyDollarIcon,
  CalendarIcon,
  UserIcon,
} from '@heroicons/react/24/outline';
import { useForm } from 'react-hook-form';

const LeadDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const { lead, loading, error } = useSelector((state) => state.leads);
  const { user } = useSelector((state) => state.auth);
  const userRoles = user?.roles || [];

  // Permission checks
  const canUpdate = canPerformOperation(userRoles, 'leads', 'update');
  const canDelete = canPerformOperation(userRoles, 'leads', 'delete');
  const canConvert = canConvertLead(userRoles);

  const [showConvertDialog, setShowConvertDialog] = useState(false);
  const [showConvertModal, setShowConvertModal] = useState(false);
  const [showEditModal, setShowEditModal] = useState(false);
  const [showDeleteDialog, setShowDeleteDialog] = useState(false);
  const [converting, setConverting] = useState(false);
  const [toast, setToast] = useState({ show: false, message: '', type: 'success' });

  const { register, handleSubmit, formState: { errors }, reset, setValue } = useForm();

  useEffect(() => {
    if (id) {
      dispatch(fetchLeadById(id));
    }
  }, [dispatch, id]);

  const handleConvert = async (dealData) => {
    setConverting(true);
    try {
      await dispatch(convertLead({ id, dealData })).unwrap();
      setShowConvertModal(false);
      setShowConvertDialog(false);
      setToast({ show: true, message: 'Lead converted to deal successfully!', type: 'success' });
      setTimeout(() => {
        navigate('/deals');
      }, 1500);
    } catch (error) {
      setToast({ show: true, message: error?.message || 'Failed to convert lead', type: 'error' });
    } finally {
      setConverting(false);
    }
  };

  const handleEdit = () => {
    if (lead) {
      setValue('name', lead.name || '');
      setValue('company', lead.company || '');
      setValue('email', lead.email || '');
      setValue('phone', lead.phone || '');
      setValue('title', lead.title || '');
      setValue('amountEstimate', lead.amountEstimate || '');
      setValue('status', lead.status || 'New');
      setValue('source', lead.source || '');
      setShowEditModal(true);
    }
  };

  const handleUpdate = async (data) => {
    try {
      await dispatch(updateLead({ id, data })).unwrap();
      setShowEditModal(false);
      reset();
      setToast({ show: true, message: 'Lead updated successfully!', type: 'success' });
    } catch (error) {
      setToast({ show: true, message: error?.message || 'Failed to update lead', type: 'error' });
    }
  };

  const handleDelete = async () => {
    try {
      await dispatch(deleteLead(id)).unwrap();
      setShowDeleteDialog(false);
      setToast({ show: true, message: 'Lead deleted successfully!', type: 'success' });
      setTimeout(() => {
        navigate('/leads');
      }, 1500);
    } catch (error) {
      setToast({ show: true, message: error?.message || 'Failed to delete lead', type: 'error' });
    }
  };

  if (loading && !lead) {
    return (
      <Layout>
        <div className="flex justify-center items-center h-64">
          <Loader size="lg" />
        </div>
      </Layout>
    );
  }

  if (error || !lead) {
    return (
      <Layout>
        <div className="px-4 md:px-6 py-6">
          <div className="rounded-md bg-red-50 dark:bg-red-900/20 p-4">
            <div className="text-sm text-red-700 dark:text-red-400">
              {error?.message || 'Lead not found'}
            </div>
              <Button
                variant="secondary"
                onClick={() => navigate('/leads')}
                className="mt-4"
              >
                Back to Leads
              </Button>
          </div>
        </div>
      </Layout>
    );
  }

  const activities = [
    {
      id: 1,
      user: 'System',
      action: 'created',
      target: 'Lead',
      time: new Date(lead.createdAt).toLocaleString(),
      description: `Lead "${lead.name}" was created`,
      tags: ['lead', 'created'],
    },
    {
      id: 2,
      user: 'John Doe',
      action: 'updated',
      target: 'Status',
      time: '2 hours ago',
      description: 'Status changed to Qualified',
      tags: ['status', 'update'],
    },
  ];

  return (
    <Layout>
      <div className="px-4 md:px-6 py-6">
        {/* Header */}
        <div className="mb-6">
          <Button
            variant="secondary"
            onClick={() => navigate('/leads')}
            icon={<ArrowLeftIcon className="h-5 w-5" />}
            className="mb-4"
          >
            Back to Leads
          </Button>
          <div className="flex items-center justify-between">
            <div className="flex items-center space-x-4">
              <Avatar name={lead.name} size="lg" />
              <div>
                <h1 className="text-2xl font-bold text-gray-900 dark:text-white">
                  {lead.name}
                </h1>
                <p className="text-sm text-gray-600 dark:text-gray-400">
                  {lead.title} at {lead.company}
                </p>
              </div>
            </div>
            <div className="flex items-center space-x-3">
              {canUpdate && (
                <Button
                  variant="secondary"
                  icon={<PencilIcon className="h-5 w-5" />}
                  onClick={handleEdit}
                >
                  Edit
                </Button>
              )}
              {canDelete && (
                <Button
                  variant="danger"
                  icon={<TrashIcon className="h-5 w-5" />}
                  onClick={() => setShowDeleteDialog(true)}
                >
                  Delete
                </Button>
              )}
              {canConvert && lead?.status !== 'Converted' && (
                <Button
                  variant="primary"
                  icon={<CheckCircleIcon className="h-5 w-5" />}
                  onClick={() => setShowConvertModal(true)}
                >
                  Convert to Deal
                </Button>
              )}
            </div>
          </div>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Main Content */}
          <div className="lg:col-span-2 space-y-6">
            {/* Overview Card */}
            <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
              <h2 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">
                Overview
              </h2>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div className="flex items-start space-x-3">
                  <EnvelopeIcon className="h-5 w-5 text-gray-400 mt-0.5" />
                  <div>
                    <p className="text-sm text-gray-500 dark:text-gray-400">
                      Email
                    </p>
                    <a
                      href={`mailto:${lead.email}`}
                      className="text-sm font-medium text-blue-600 dark:text-blue-400 hover:underline"
                    >
                      {lead.email}
                    </a>
                  </div>
                </div>
                <div className="flex items-start space-x-3">
                  <PhoneIcon className="h-5 w-5 text-gray-400 mt-0.5" />
                  <div>
                    <p className="text-sm text-gray-500 dark:text-gray-400">
                      Phone
                    </p>
                    <a
                      href={`tel:${lead.phone}`}
                      className="text-sm font-medium text-blue-600 dark:text-blue-400 hover:underline"
                    >
                      {lead.phone || 'Not provided'}
                    </a>
                  </div>
                </div>
                <div className="flex items-start space-x-3">
                  <BuildingOfficeIcon className="h-5 w-5 text-gray-400 mt-0.5" />
                  <div>
                    <p className="text-sm text-gray-500 dark:text-gray-400">
                      Company
                    </p>
                    <p className="text-sm font-medium text-gray-900 dark:text-white">
                      {lead.company}
                    </p>
                  </div>
                </div>
                <div className="flex items-start space-x-3">
                  <CurrencyDollarIcon className="h-5 w-5 text-gray-400 mt-0.5" />
                  <div>
                    <p className="text-sm text-gray-500 dark:text-gray-400">
                      Estimated Value
                    </p>
                    <p className="text-sm font-medium text-gray-900 dark:text-white">
                      {lead.amountEstimate
                        ? `$${parseFloat(lead.amountEstimate).toLocaleString()}`
                        : 'Not specified'}
                    </p>
                  </div>
                </div>
                <div className="flex items-start space-x-3">
                  <UserIcon className="h-5 w-5 text-gray-400 mt-0.5" />
                  <div>
                    <p className="text-sm text-gray-500 dark:text-gray-400">
                      Assigned To
                    </p>
                    <p className="text-sm font-medium text-gray-900 dark:text-white">
                      {lead.assignedTo?.name || 'Unassigned'}
                    </p>
                  </div>
                </div>
                <div className="flex items-start space-x-3">
                  <CalendarIcon className="h-5 w-5 text-gray-400 mt-0.5" />
                  <div>
                    <p className="text-sm text-gray-500 dark:text-gray-400">
                      Created
                    </p>
                    <p className="text-sm font-medium text-gray-900 dark:text-white">
                      {new Date(lead.createdAt).toLocaleDateString()}
                    </p>
                  </div>
                </div>
              </div>
            </div>

            {/* Activity Timeline */}
            <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
              <h2 className="text-lg font-semibold text-gray-900 dark:text-white mb-4">
                Activity Timeline
              </h2>
              <ActivityTimeline activities={activities} />
            </div>
          </div>

          {/* Sidebar */}
          <div className="space-y-6">
            {/* Status Card */}
            <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
              <h3 className="text-sm font-medium text-gray-500 dark:text-gray-400 mb-2">
                Status
              </h3>
              <span
                className={`px-3 py-1 inline-flex text-sm font-semibold rounded-full ${
                  lead.status === 'New'
                    ? 'bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-400'
                    : lead.status === 'Qualified'
                    ? 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400'
                    : 'bg-gray-100 text-gray-800 dark:bg-gray-700 dark:text-gray-300'
                }`}
              >
                {lead.status}
              </span>
            </div>

            {/* Source Card */}
            <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
              <h3 className="text-sm font-medium text-gray-500 dark:text-gray-400 mb-2">
                Source
              </h3>
              <p className="text-sm font-medium text-gray-900 dark:text-white">
                {lead.source || 'Not specified'}
              </p>
            </div>

            {/* Quick Actions */}
            <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6">
              <h3 className="text-sm font-medium text-gray-500 dark:text-gray-400 mb-4">
                Quick Actions
              </h3>
              <div className="space-y-2">
                <Button variant="secondary" className="w-full justify-start">
                  <PhoneIcon className="h-5 w-5 mr-2" />
                  Call Lead
                </Button>
                <Button variant="secondary" className="w-full justify-start">
                  <EnvelopeIcon className="h-5 w-5 mr-2" />
                  Send Email
                </Button>
                <Button variant="secondary" className="w-full justify-start">
                  <CalendarIcon className="h-5 w-5 mr-2" />
                  Schedule Meeting
                </Button>
              </div>
            </div>
          </div>
        </div>

        {/* Toast Notification */}
        <Toast
          message={toast.message}
          type={toast.type}
          isVisible={toast.show}
          onClose={() => setToast({ ...toast, show: false })}
          duration={3000}
        />

        {/* Convert to Deal Modal */}
        <Modal
          isOpen={showConvertModal}
          onClose={() => {
            setShowConvertModal(false);
            reset();
          }}
          title="Convert Lead to Deal"
          size="lg"
        >
          {lead && (
            <form onSubmit={handleSubmit((data) => handleConvert(data))} className="space-y-4">
              <div className="bg-blue-50 dark:bg-blue-900/20 border border-blue-200 dark:border-blue-800 rounded-lg p-4 mb-4">
                <p className="text-sm text-blue-800 dark:text-blue-200">
                  <strong>Converting:</strong> {lead.name} from {lead.company}
                </p>
                {lead.amountEstimate && (
                  <p className="text-sm text-blue-700 dark:text-blue-300 mt-1">
                    Estimated Value: ${parseFloat(lead.amountEstimate).toLocaleString()}
                  </p>
                )}
              </div>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <FormInput
                  label="Deal Title"
                  name="title"
                  register={register}
                  error={errors.title}
                  required
                  defaultValue={`Deal with ${lead.company}`}
                  placeholder="Q4 Enterprise Deal"
                />
                <FormInput
                  label="Deal Value"
                  name="value"
                  type="number"
                  register={register}
                  error={errors.value}
                  required
                  defaultValue={lead.amountEstimate || ''}
                  placeholder="50000"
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
                  </select>
                </div>
                <FormInput
                  label="Expected Close Date"
                  name="expectedCloseDate"
                  type="date"
                  register={register}
                  error={errors.expectedCloseDate}
                />
                <FormInput
                  label="Probability (%)"
                  name="probability"
                  type="number"
                  register={register}
                  error={errors.probability}
                  defaultValue="50"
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
                    setShowConvertModal(false);
                    reset();
                  }}
                >
                  Cancel
                </Button>
                <Button type="submit" variant="primary" disabled={converting}>
                  {converting ? 'Converting...' : 'Convert to Deal'}
                </Button>
              </div>
            </form>
          )}
        </Modal>

        {/* Edit Lead Modal */}
        <Modal
          isOpen={showEditModal}
          onClose={() => {
            setShowEditModal(false);
            reset();
          }}
          title="Edit Lead"
          size="lg"
        >
          {lead && (
            <form onSubmit={handleSubmit(handleUpdate)} className="space-y-4">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <FormInput
                  label="Lead Name"
                  name="name"
                  register={register}
                  error={errors.name}
                  required
                />
                <FormInput
                  label="Company"
                  name="company"
                  register={register}
                  error={errors.company}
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
                  label="Title"
                  name="title"
                  register={register}
                  error={errors.title}
                />
                <FormInput
                  label="Estimated Value"
                  name="amountEstimate"
                  type="number"
                  register={register}
                  error={errors.amountEstimate}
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
              </div>
              <div className="flex justify-end space-x-3 pt-4 border-t border-gray-200 dark:border-gray-700">
                <Button
                  type="button"
                  variant="secondary"
                  onClick={() => {
                    setShowEditModal(false);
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

        {/* Delete Dialog */}
        <ConfirmDialog
          isOpen={showDeleteDialog}
          onClose={() => setShowDeleteDialog(false)}
          onConfirm={handleDelete}
          title="Delete Lead"
          message={`Are you sure you want to delete "${lead?.name}"? This action cannot be undone.`}
          confirmVariant="danger"
          loading={loading}
        />
      </div>
    </Layout>
  );
};

export default LeadDetails;
