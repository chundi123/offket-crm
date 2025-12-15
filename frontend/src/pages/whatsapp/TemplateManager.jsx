import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useSelector } from 'react-redux';
import Layout from '../../components/layout/Layout';
import Loader from '../../components/ui/Loader';
import Button from '../../components/ui/Button';
import Modal from '../../components/ui/Modal';
import ConfirmDialog from '../../components/ui/ConfirmDialog';
import Toast from '../../components/ui/Toast';
import {
  ChatBubbleLeftRightIcon,
  PlusIcon,
  PencilIcon,
  TrashIcon,
  CheckCircleIcon,
  XCircleIcon,
  ClockIcon,
  PaperAirplaneIcon,
} from '@heroicons/react/24/outline';
import axiosInstance from '../../api/axiosInstance';
import { useForm } from 'react-hook-form';

const TemplateManager = () => {
  const navigate = useNavigate();
  const { user } = useSelector((state) => state.auth);
  const [templates, setTemplates] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [showEditModal, setShowEditModal] = useState(false);
  const [showDeleteDialog, setShowDeleteDialog] = useState(false);
  const [showTestModal, setShowTestModal] = useState(false);
  const [selectedTemplate, setSelectedTemplate] = useState(null);
  const [toast, setToast] = useState({ show: false, message: '', type: 'success' });
  const [filter, setFilter] = useState('all'); // all, pending, approved, rejected

  const { register, handleSubmit, formState: { errors }, reset, setValue } = useForm();

  useEffect(() => {
    fetchTemplates();
  }, [filter]);

  const fetchTemplates = async () => {
    try {
      setLoading(true);
      const params = filter !== 'all' ? { status: filter.toUpperCase() } : {};
      const response = await axiosInstance.get('/api/whatsapp/templates', { params });
      setTemplates(response.data || []);
    } catch (error) {
      console.error('Error fetching templates:', error);
      setToast({ show: true, message: 'Failed to load templates', type: 'error' });
    } finally {
      setLoading(false);
    }
  };

  const handleCreate = async (data) => {
    try {
      await axiosInstance.post('/api/whatsapp/templates', data);
      setShowCreateModal(false);
      reset();
      setToast({ show: true, message: 'Template created successfully', type: 'success' });
      fetchTemplates();
    } catch (error) {
      setToast({ show: true, message: error?.response?.data?.message || 'Failed to create template', type: 'error' });
    }
  };

  const handleEdit = (template) => {
    setSelectedTemplate(template);
    setValue('name', template.name);
    setValue('content', template.content);
    setValue('category', template.category);
    setShowEditModal(true);
  };

  const handleUpdate = async (data) => {
    try {
      await axiosInstance.put(`/api/whatsapp/templates/${selectedTemplate.id}`, data);
      setShowEditModal(false);
      setSelectedTemplate(null);
      reset();
      setToast({ show: true, message: 'Template updated successfully', type: 'success' });
      fetchTemplates();
    } catch (error) {
      setToast({ show: true, message: error?.response?.data?.message || 'Failed to update template', type: 'error' });
    }
  };

  const handleDelete = async () => {
    try {
      await axiosInstance.delete(`/api/whatsapp/templates/${selectedTemplate.id}`);
      setShowDeleteDialog(false);
      setSelectedTemplate(null);
      setToast({ show: true, message: 'Template deleted successfully', type: 'success' });
      fetchTemplates();
    } catch (error) {
      setToast({ show: true, message: error?.response?.data?.message || 'Failed to delete template', type: 'error' });
    }
  };

  const handleApprove = async (templateId) => {
    try {
      await axiosInstance.put(`/api/whatsapp/templates/${templateId}/approve`);
      setToast({ show: true, message: 'Template approved successfully', type: 'success' });
      fetchTemplates();
    } catch (error) {
      setToast({ show: true, message: error?.response?.data?.message || 'Failed to approve template', type: 'error' });
    }
  };

  const handleReject = async (templateId, reason) => {
    try {
      await axiosInstance.put(`/api/whatsapp/templates/${templateId}/reject`, { reason });
      setToast({ show: true, message: 'Template rejected', type: 'success' });
      fetchTemplates();
    } catch (error) {
      setToast({ show: true, message: error?.response?.data?.message || 'Failed to reject template', type: 'error' });
    }
  };

  const handleTestSend = async (phoneNumber) => {
    try {
      await axiosInstance.post(`/api/whatsapp/templates/${selectedTemplate.id}/test`, {
        phoneNumber
      });
      setShowTestModal(false);
      setToast({ show: true, message: 'Test message sent successfully', type: 'success' });
    } catch (error) {
      setToast({ show: true, message: error?.response?.data?.message || 'Failed to send test message', type: 'error' });
    }
  };

  const getStatusBadge = (status) => {
    switch (status) {
      case 'APPROVED':
        return (
          <span className="px-2 py-1 bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400 rounded-full text-xs font-semibold flex items-center gap-1">
            <CheckCircleIcon className="w-3 h-3" />
            Approved
          </span>
        );
      case 'PENDING':
        return (
          <span className="px-2 py-1 bg-yellow-100 text-yellow-800 dark:bg-yellow-900/30 dark:text-yellow-400 rounded-full text-xs font-semibold flex items-center gap-1">
            <ClockIcon className="w-3 h-3" />
            Pending
          </span>
        );
      case 'REJECTED':
        return (
          <span className="px-2 py-1 bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400 rounded-full text-xs font-semibold flex items-center gap-1">
            <XCircleIcon className="w-3 h-3" />
            Rejected
          </span>
        );
      default:
        return null;
    }
  };

  const isAdmin = user?.roles?.some(r => r === 'ADMIN' || r === 'ROLE_ADMIN');

  return (
    <Layout>
      <div className="px-4 md:px-6 py-6 bg-gray-50 dark:bg-gray-900 min-h-screen">
        {/* Header */}
        <div className="mb-6">
          <div className="flex items-center justify-between">
            <div>
              <h1 className="text-3xl font-bold text-gray-900 dark:text-white flex items-center gap-3">
                <ChatBubbleLeftRightIcon className="w-8 h-8 text-green-600 dark:text-green-400" />
                WhatsApp Template Manager
              </h1>
              <p className="mt-2 text-sm text-gray-600 dark:text-gray-400">
                Create and manage WhatsApp message templates
              </p>
            </div>
            <Button
              variant="primary"
              onClick={() => {
                reset();
                setShowCreateModal(true);
              }}
              className="flex items-center gap-2"
            >
              <PlusIcon className="w-5 h-5" />
              Create Template
            </Button>
          </div>
        </div>

        {/* Filters */}
        <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-4 mb-6">
          <div className="flex items-center gap-4">
            <span className="text-sm font-medium text-gray-700 dark:text-gray-300">Filter:</span>
            {['all', 'pending', 'approved', 'rejected'].map((f) => (
              <button
                key={f}
                onClick={() => setFilter(f)}
                className={`px-4 py-2 rounded-lg text-sm font-medium transition-colors ${
                  filter === f
                    ? 'bg-green-600 text-white'
                    : 'bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300 hover:bg-gray-200 dark:hover:bg-gray-600'
                }`}
              >
                {f.charAt(0).toUpperCase() + f.slice(1)}
              </button>
            ))}
          </div>
        </div>

        {/* Templates Grid */}
        {loading ? (
          <div className="flex justify-center items-center py-12">
            <Loader size="lg" />
          </div>
        ) : templates.length === 0 ? (
          <div className="text-center py-12 bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700">
            <ChatBubbleLeftRightIcon className="w-16 h-16 text-gray-400 mx-auto mb-4" />
            <p className="text-gray-500 dark:text-gray-400">No templates found</p>
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {templates.map((template) => (
              <div
                key={template.id}
                className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-6 hover:shadow-md transition-shadow"
              >
                <div className="flex items-start justify-between mb-4">
                  <div className="flex-1">
                    <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-1">
                      {template.name}
                    </h3>
                    {getStatusBadge(template.status)}
                  </div>
                  <div className="flex items-center gap-2">
                    {isAdmin && template.status === 'PENDING' && (
                      <>
                        <button
                          onClick={() => handleApprove(template.id)}
                          className="p-2 text-green-600 hover:bg-green-50 dark:hover:bg-green-900/20 rounded-lg transition-colors"
                          title="Approve"
                        >
                          <CheckCircleIcon className="w-5 h-5" />
                        </button>
                        <button
                          onClick={() => {
                            const reason = prompt('Rejection reason:');
                            if (reason) handleReject(template.id, reason);
                          }}
                          className="p-2 text-red-600 hover:bg-red-50 dark:hover:bg-red-900/20 rounded-lg transition-colors"
                          title="Reject"
                        >
                          <XCircleIcon className="w-5 h-5" />
                        </button>
                      </>
                    )}
                    <button
                      onClick={() => {
                        setSelectedTemplate(template);
                        setShowTestModal(true);
                      }}
                      className="p-2 text-blue-600 hover:bg-blue-50 dark:hover:bg-blue-900/20 rounded-lg transition-colors"
                      title="Send Test"
                    >
                      <PaperAirplaneIcon className="w-5 h-5" />
                    </button>
                    <button
                      onClick={() => handleEdit(template)}
                      className="p-2 text-gray-600 hover:bg-gray-50 dark:hover:bg-gray-700 rounded-lg transition-colors"
                      title="Edit"
                    >
                      <PencilIcon className="w-5 h-5" />
                    </button>
                    <button
                      onClick={() => {
                        setSelectedTemplate(template);
                        setShowDeleteDialog(true);
                      }}
                      className="p-2 text-red-600 hover:bg-red-50 dark:hover:bg-red-900/20 rounded-lg transition-colors"
                      title="Delete"
                    >
                      <TrashIcon className="w-5 h-5" />
                    </button>
                  </div>
                </div>
                <p className="text-sm text-gray-600 dark:text-gray-400 mb-4 line-clamp-3">
                  {template.content}
                </p>
                <div className="flex items-center justify-between text-xs text-gray-500 dark:text-gray-400">
                  <span>Category: {template.category || 'General'}</span>
                  <span>{new Date(template.createdAt).toLocaleDateString()}</span>
                </div>
              </div>
            ))}
          </div>
        )}

        {/* Create Template Modal */}
        <Modal
          isOpen={showCreateModal}
          onClose={() => {
            setShowCreateModal(false);
            reset();
          }}
          title="Create WhatsApp Template"
          size="lg"
        >
          <form onSubmit={handleSubmit(handleCreate)} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                Template Name *
              </label>
              <input
                {...register('name', { required: 'Template name is required' })}
                className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-green-500 focus:border-transparent dark:bg-gray-700 dark:text-white"
                placeholder="e.g., welcome_message"
              />
              {errors.name && (
                <p className="mt-1 text-sm text-red-600 dark:text-red-400">{errors.name.message}</p>
              )}
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                Content *
              </label>
              <textarea
                {...register('content', { required: 'Content is required' })}
                rows={6}
                className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-green-500 focus:border-transparent dark:bg-gray-700 dark:text-white"
                placeholder="Enter template content. Use {{variable}} for parameters."
              />
              {errors.content && (
                <p className="mt-1 text-sm text-red-600 dark:text-red-400">{errors.content.message}</p>
              )}
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                Category
              </label>
              <input
                {...register('category')}
                className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-green-500 focus:border-transparent dark:bg-gray-700 dark:text-white"
                placeholder="e.g., Marketing, Support"
              />
            </div>
            <div className="flex justify-end gap-3 pt-4">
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
                Create Template
              </Button>
            </div>
          </form>
        </Modal>

        {/* Edit Template Modal */}
        <Modal
          isOpen={showEditModal}
          onClose={() => {
            setShowEditModal(false);
            setSelectedTemplate(null);
            reset();
          }}
          title="Edit WhatsApp Template"
          size="lg"
        >
          <form onSubmit={handleSubmit(handleUpdate)} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                Template Name *
              </label>
              <input
                {...register('name', { required: 'Template name is required' })}
                className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-green-500 focus:border-transparent dark:bg-gray-700 dark:text-white"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                Content *
              </label>
              <textarea
                {...register('content', { required: 'Content is required' })}
                rows={6}
                className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-green-500 focus:border-transparent dark:bg-gray-700 dark:text-white"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                Category
              </label>
              <input
                {...register('category')}
                className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-green-500 focus:border-transparent dark:bg-gray-700 dark:text-white"
              />
            </div>
            <div className="flex justify-end gap-3 pt-4">
              <Button
                type="button"
                variant="secondary"
                onClick={() => {
                  setShowEditModal(false);
                  setSelectedTemplate(null);
                  reset();
                }}
              >
                Cancel
              </Button>
              <Button type="submit" variant="primary">
                Update Template
              </Button>
            </div>
          </form>
        </Modal>

        {/* Test Send Modal */}
        <Modal
          isOpen={showTestModal}
          onClose={() => {
            setShowTestModal(false);
            setSelectedTemplate(null);
          }}
          title="Send Test Message"
        >
          <form
            onSubmit={(e) => {
              e.preventDefault();
              const phoneNumber = e.target.phoneNumber.value;
              if (phoneNumber) handleTestSend(phoneNumber);
            }}
            className="space-y-4"
          >
            <div>
              <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                Phone Number *
              </label>
              <input
                name="phoneNumber"
                type="tel"
                required
                className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-green-500 focus:border-transparent dark:bg-gray-700 dark:text-white"
                placeholder="+1234567890"
              />
            </div>
            <div className="flex justify-end gap-3 pt-4">
              <Button
                type="button"
                variant="secondary"
                onClick={() => {
                  setShowTestModal(false);
                  setSelectedTemplate(null);
                }}
              >
                Cancel
              </Button>
              <Button type="submit" variant="primary">
                Send Test
              </Button>
            </div>
          </form>
        </Modal>

        {/* Delete Confirmation */}
        <ConfirmDialog
          isOpen={showDeleteDialog}
          onClose={() => {
            setShowDeleteDialog(false);
            setSelectedTemplate(null);
          }}
          onConfirm={handleDelete}
          title="Delete Template"
          message={`Are you sure you want to delete template "${selectedTemplate?.name}"? This action cannot be undone.`}
          confirmText="Delete"
          cancelText="Cancel"
          variant="danger"
        />

        <Toast
          isVisible={toast.show}
          message={toast.message}
          type={toast.type}
          onClose={() => setToast({ ...toast, show: false })}
        />
      </div>
    </Layout>
  );
};

export default TemplateManager;

