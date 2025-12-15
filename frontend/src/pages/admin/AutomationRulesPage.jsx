import React, { useState, useEffect } from 'react';
import Layout from '../../components/layout/Layout';
import Button from '../../components/ui/Button';
import DataTable from '../../components/ui/DataTable';
import Modal from '../../components/ui/Modal';
import Loader from '../../components/ui/Loader';
import RuleBuilder from '../../components/automation/RuleBuilder';
import {
  PlusIcon,
  PencilIcon,
  TrashIcon,
  PlayIcon,
  PauseIcon,
  CheckCircleIcon,
} from '@heroicons/react/24/outline';
import axiosInstance from '../../api/axiosInstance';

const AutomationRulesPage = () => {
  const [rules, setRules] = useState([]);
  const [loading, setLoading] = useState(false);
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [editingRule, setEditingRule] = useState(null);
  const [currentPage, setCurrentPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);

  useEffect(() => {
    fetchRules();
  }, [currentPage]);

  const fetchRules = async () => {
    setLoading(true);
    try {
      const response = await axiosInstance.get('/automation-rules', {
        params: { page: currentPage - 1, size: 20 },
      });
      setRules(response.data.content || []);
      setTotalPages(response.data.totalPages || 1);
    } catch (error) {
      console.error('Error fetching rules:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleToggleStatus = async (id, isActive) => {
    try {
      await axiosInstance.patch(`/automation-rules/${id}/toggle`, null, {
        params: { isActive: !isActive },
      });
      fetchRules();
    } catch (error) {
      console.error('Error toggling rule status:', error);
    }
  };

  const handleDelete = async (id) => {
    if (window.confirm('Are you sure you want to delete this rule?')) {
      try {
        await axiosInstance.delete(`/automation-rules/${id}`);
        fetchRules();
      } catch (error) {
        console.error('Error deleting rule:', error);
      }
    }
  };

  const handleTest = async (id) => {
    try {
      await axiosInstance.post(`/automation-rules/test/${id}`, {});
      alert('Rule test executed. Check logs for results.');
    } catch (error) {
      console.error('Error testing rule:', error);
    }
  };

  const columns = [
    {
      key: 'name',
      label: 'Rule Name',
      sortable: true,
      render: (row) => (
        <div>
          <div className="text-sm font-medium text-gray-900 dark:text-white">
            {row.name}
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
      key: 'entityType',
      label: 'Entity Type',
      sortable: true,
      render: (row) => (
        <span className="px-2 py-1 inline-flex text-xs leading-5 font-semibold rounded-full bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-400">
          {row.entityType}
        </span>
      ),
    },
    {
      key: 'triggerType',
      label: 'Trigger',
      sortable: true,
      render: (row) => (
        <span className="text-sm text-gray-900 dark:text-white">
          {row.triggerType?.replace(/_/g, ' ')}
        </span>
      ),
    },
    {
      key: 'isActive',
      label: 'Status',
      sortable: true,
      render: (row) => (
        <span
          className={`px-2 py-1 inline-flex text-xs leading-5 font-semibold rounded-full ${
            row.isActive
              ? 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-400'
              : 'bg-gray-100 text-gray-800 dark:bg-gray-700 dark:text-gray-300'
          }`}
        >
          {row.isActive ? 'Active' : 'Inactive'}
        </span>
      ),
    },
    {
      key: 'executionCount',
      label: 'Executions',
      sortable: true,
      render: (row) => row.executionCount || 0,
    },
    {
      key: 'lastExecutedAt',
      label: 'Last Executed',
      sortable: true,
      render: (row) =>
        row.lastExecutedAt
          ? new Date(row.lastExecutedAt).toLocaleString()
          : 'Never',
    },
  ];

  const rowActions = (row) => (
    <div className="flex items-center justify-end space-x-2">
      <button
        onClick={() => handleTest(row.id)}
        className="text-blue-600 dark:text-blue-400 hover:text-blue-900 dark:hover:text-blue-300"
        title="Test Rule"
      >
        <PlayIcon className="h-5 w-5" />
      </button>
      <button
        onClick={() => handleToggleStatus(row.id, row.isActive)}
        className={`${
          row.isActive
            ? 'text-yellow-600 dark:text-yellow-400 hover:text-yellow-900 dark:hover:text-yellow-300'
            : 'text-green-600 dark:text-green-400 hover:text-green-900 dark:hover:text-green-300'
        }`}
        title={row.isActive ? 'Deactivate' : 'Activate'}
      >
        {row.isActive ? (
          <PauseIcon className="h-5 w-5" />
        ) : (
          <CheckCircleIcon className="h-5 w-5" />
        )}
      </button>
      <button
        onClick={() => setEditingRule(row)}
        className="text-gray-600 dark:text-gray-400 hover:text-gray-900 dark:hover:text-gray-300"
        title="Edit"
      >
        <PencilIcon className="h-5 w-5" />
      </button>
      <button
        onClick={() => handleDelete(row.id)}
        className="text-red-600 dark:text-red-400 hover:text-red-900 dark:hover:text-red-300"
        title="Delete"
      >
        <TrashIcon className="h-5 w-5" />
      </button>
    </div>
  );

  if (loading && rules.length === 0) {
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
              Automation Rules
            </h1>
            <p className="mt-1 text-sm text-gray-600 dark:text-gray-400">
              Manage automation rules for leads, deals, tickets, and more
            </p>
          </div>
          <Button
            variant="primary"
            onClick={() => {
              setEditingRule(null);
              setShowCreateModal(true);
            }}
            icon={<PlusIcon className="h-5 w-5" />}
          >
            Create Rule
          </Button>
        </div>

        <div className="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700">
          <DataTable
            columns={columns}
            data={rules}
            loading={loading}
            rowActions={rowActions}
            emptyMessage="No automation rules found. Create your first rule to get started."
          />
        </div>

        {showCreateModal && (
          <Modal
            isOpen={showCreateModal}
            onClose={() => {
              setShowCreateModal(false);
              setEditingRule(null);
            }}
            title={editingRule ? 'Edit Automation Rule' : 'Create Automation Rule'}
            size="xl"
          >
            <RuleBuilder
              rule={editingRule}
              onSave={async (formData) => {
                try {
                  const url = editingRule
                    ? `/automation-rules/${editingRule.id}`
                    : '/automation-rules';
                  const method = editingRule ? 'put' : 'post';
                  await axiosInstance[method](url, formData);
                  fetchRules();
                  setShowCreateModal(false);
                  setEditingRule(null);
                } catch (error) {
                  console.error('Error saving rule:', error);
                  alert('Error saving rule. Please try again.');
                }
              }}
              onCancel={() => {
                setShowCreateModal(false);
                setEditingRule(null);
              }}
            />
          </Modal>
        )}
      </div>
    </Layout>
  );
};


export default AutomationRulesPage;

