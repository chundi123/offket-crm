import React, { useState } from 'react';
import Button from '../ui/Button';
import Modal from '../ui/Modal';
import {
  PlusIcon,
  TrashIcon,
  FunnelIcon,
  BoltIcon,
} from '@heroicons/react/24/outline';

/**
 * Rule Builder Component
 * Visual rule builder for creating automation rules
 */
const RuleBuilder = ({ rule, onSave, onCancel }) => {
  const [formData, setFormData] = useState({
    name: rule?.name || '',
    description: rule?.description || '',
    entityType: rule?.entityType || 'LEAD',
    triggerType: rule?.triggerType || 'ON_CREATE',
    triggerConditions: rule?.triggerConditions || {},
    actions: rule?.actions || {},
    isActive: rule?.isActive !== undefined ? rule.isActive : true,
    priority: rule?.priority || 0,
  });

  const [conditions, setConditions] = useState(
    Object.keys(formData.triggerConditions).length > 0
      ? Object.entries(formData.triggerConditions).map(([key, value]) => ({
          field: key,
          operator: 'equals',
          value: value,
        }))
      : [{ field: '', operator: 'equals', value: '' }]
  );

  const [actions, setActions] = useState(
    Object.keys(formData.actions).length > 0
      ? Object.entries(formData.actions).map(([key, value]) => ({
          type: key,
          config: value,
        }))
      : [{ type: '', config: {} }]
  );

  const handleAddCondition = () => {
    setConditions([...conditions, { field: '', operator: 'equals', value: '' }]);
  };

  const handleRemoveCondition = (index) => {
    setConditions(conditions.filter((_, i) => i !== index));
  };

  const handleConditionChange = (index, field, value) => {
    const updated = [...conditions];
    updated[index] = { ...updated[index], [field]: value };
    setConditions(updated);
  };

  const handleAddAction = () => {
    setActions([...actions, { type: '', config: {} }]);
  };

  const handleRemoveAction = (index) => {
    setActions(actions.filter((_, i) => i !== index));
  };

  const handleActionChange = (index, field, value) => {
    const updated = [...actions];
    updated[index] = { ...updated[index], [field]: value };
    setActions(updated);
  };

  const handleSubmit = (e) => {
    e.preventDefault();

    // Convert conditions to triggerConditions object
    const triggerConditions = {};
    conditions.forEach((condition) => {
      if (condition.field && condition.value) {
        triggerConditions[condition.field] = condition.value;
      }
    });

    // Convert actions to actions object
    const actionsObj = {};
    actions.forEach((action) => {
      if (action.type) {
        actionsObj[action.type] = action.config;
      }
    });

    const finalData = {
      ...formData,
      triggerConditions,
      actions: actionsObj,
    };

    onSave(finalData);
  };

  const actionTypes = [
    { value: 'assign_lead', label: 'Assign Lead' },
    { value: 'assign_ticket', label: 'Assign Ticket' },
    { value: 'escalate_ticket', label: 'Escalate Ticket' },
    { value: 'send_notification', label: 'Send Notification' },
    { value: 'send_email', label: 'Send Email' },
    { value: 'send_sms', label: 'Send SMS' },
    { value: 'send_whatsapp', label: 'Send WhatsApp' },
    { value: 'create_task', label: 'Create Task' },
    { value: 'update_field', label: 'Update Field' },
    { value: 'change_status', label: 'Change Status' },
    { value: 'send_reminder', label: 'Send Reminder' },
  ];

  return (
    <form onSubmit={handleSubmit} className="space-y-6">
      {/* Basic Info */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        <div>
          <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
            Rule Name *
          </label>
          <input
            type="text"
            value={formData.name}
            onChange={(e) => setFormData({ ...formData, name: e.target.value })}
            className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
            required
          />
        </div>
        <div>
          <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
            Entity Type *
          </label>
          <select
            value={formData.entityType}
            onChange={(e) => setFormData({ ...formData, entityType: e.target.value })}
            className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
            required
          >
            <option value="LEAD">Lead</option>
            <option value="DEAL">Deal</option>
            <option value="TICKET">Ticket</option>
            <option value="TASK">Task</option>
            <option value="CONTACT">Contact</option>
          </select>
        </div>
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
          Description
        </label>
        <textarea
          value={formData.description}
          onChange={(e) => setFormData({ ...formData, description: e.target.value })}
          rows={2}
          className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
        />
      </div>

      {/* Trigger Configuration */}
      <div className="border-t border-gray-200 dark:border-gray-700 pt-4">
        <div className="flex items-center mb-4">
          <FunnelIcon className="h-5 w-5 text-gray-400 mr-2" />
          <h3 className="text-lg font-semibold text-gray-900 dark:text-white">
            Trigger Conditions
          </h3>
        </div>

        <div className="space-y-3">
          {conditions.map((condition, index) => (
            <div key={index} className="flex items-center space-x-2">
              <input
                type="text"
                placeholder="Field name"
                value={condition.field}
                onChange={(e) =>
                  handleConditionChange(index, 'field', e.target.value)
                }
                className="flex-1 px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
              />
              <select
                value={condition.operator}
                onChange={(e) =>
                  handleConditionChange(index, 'operator', e.target.value)
                }
                className="px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
              >
                <option value="equals">Equals</option>
                <option value="not_equals">Not Equals</option>
                <option value="contains">Contains</option>
                <option value="greater_than">Greater Than</option>
                <option value="less_than">Less Than</option>
              </select>
              <input
                type="text"
                placeholder="Value"
                value={condition.value}
                onChange={(e) =>
                  handleConditionChange(index, 'value', e.target.value)
                }
                className="flex-1 px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
              />
              {conditions.length > 1 && (
                <button
                  type="button"
                  onClick={() => handleRemoveCondition(index)}
                  className="text-red-600 dark:text-red-400 hover:text-red-900 dark:hover:text-red-300"
                >
                  <TrashIcon className="h-5 w-5" />
                </button>
              )}
            </div>
          ))}
        </div>

        <Button
          type="button"
          variant="secondary"
          onClick={handleAddCondition}
          icon={<PlusIcon className="h-5 w-5" />}
          className="mt-3"
        >
          Add Condition
        </Button>
      </div>

      {/* Actions */}
      <div className="border-t border-gray-200 dark:border-gray-700 pt-4">
        <div className="flex items-center mb-4">
          <BoltIcon className="h-5 w-5 text-gray-400 mr-2" />
          <h3 className="text-lg font-semibold text-gray-900 dark:text-white">
            Actions
          </h3>
        </div>

        <div className="space-y-3">
          {actions.map((action, index) => (
            <div key={index} className="space-y-2">
              <div className="flex items-center space-x-2">
                <select
                  value={action.type}
                  onChange={(e) =>
                    handleActionChange(index, 'type', e.target.value)
                  }
                  className="flex-1 px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
                >
                  <option value="">Select Action</option>
                  {actionTypes.map((type) => (
                    <option key={type.value} value={type.value}>
                      {type.label}
                    </option>
                  ))}
                </select>
                {actions.length > 1 && (
                  <button
                    type="button"
                    onClick={() => handleRemoveAction(index)}
                    className="text-red-600 dark:text-red-400 hover:text-red-900 dark:hover:text-red-300"
                  >
                    <TrashIcon className="h-5 w-5" />
                  </button>
                )}
              </div>
              {action.type && (
                <ActionConfig
                  actionType={action.type}
                  config={action.config}
                  onChange={(config) =>
                    handleActionChange(index, 'config', config)
                  }
                />
              )}
            </div>
          ))}
        </div>

        <Button
          type="button"
          variant="secondary"
          onClick={handleAddAction}
          icon={<PlusIcon className="h-5 w-5" />}
          className="mt-3"
        >
          Add Action
        </Button>
      </div>

      {/* Settings */}
      <div className="border-t border-gray-200 dark:border-gray-700 pt-4">
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
              Trigger Type *
            </label>
            <select
              value={formData.triggerType}
              onChange={(e) => setFormData({ ...formData, triggerType: e.target.value })}
              className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
              required
            >
              <option value="ON_CREATE">On Create</option>
              <option value="ON_UPDATE">On Update</option>
              <option value="ON_STATUS_CHANGE">On Status Change</option>
              <option value="ON_FIELD_CHANGE">On Field Change</option>
              <option value="SCHEDULED">Scheduled</option>
              <option value="ON_CONDITION_MET">On Condition Met</option>
              <option value="ON_SLA_BREACH">On SLA Breach</option>
              <option value="ON_DEADLINE_APPROACHING">On Deadline Approaching</option>
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
              Priority
            </label>
            <input
              type="number"
              value={formData.priority}
              onChange={(e) => setFormData({ ...formData, priority: parseInt(e.target.value) || 0 })}
              className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
            />
          </div>
        </div>

        <div className="flex items-center mt-4">
          <input
            type="checkbox"
            id="isActive"
            checked={formData.isActive}
            onChange={(e) => setFormData({ ...formData, isActive: e.target.checked })}
            className="rounded border-gray-300 text-blue-600 focus:ring-blue-500"
          />
          <label htmlFor="isActive" className="ml-2 text-sm text-gray-700 dark:text-gray-300">
            Active
          </label>
        </div>
      </div>

      {/* Form Actions */}
      <div className="flex justify-end space-x-3 pt-4 border-t border-gray-200 dark:border-gray-700">
        <Button type="button" variant="secondary" onClick={onCancel}>
          Cancel
        </Button>
        <Button type="submit" variant="primary">
          {rule ? 'Update Rule' : 'Create Rule'}
        </Button>
      </div>
    </form>
  );
};

// Action Config Component
const ActionConfig = ({ actionType, config, onChange }) => {
  const [localConfig, setLocalConfig] = useState(config || {});

  const updateConfig = (key, value) => {
    const updated = { ...localConfig, [key]: value };
    setLocalConfig(updated);
    onChange(updated);
  };

  switch (actionType) {
    case 'assign_lead':
    case 'assign_ticket':
      return (
        <div>
          <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
            Assign To User ID
          </label>
          <input
            type="number"
            value={localConfig.userId || ''}
            onChange={(e) => updateConfig('userId', e.target.value)}
            className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
            placeholder="User ID"
          />
        </div>
      );

    case 'send_notification':
      return (
        <div className="space-y-2">
          <input
            type="number"
            value={localConfig.userId || ''}
            onChange={(e) => updateConfig('userId', e.target.value)}
            className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
            placeholder="User ID"
          />
          <input
            type="text"
            value={localConfig.title || ''}
            onChange={(e) => updateConfig('title', e.target.value)}
            className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
            placeholder="Notification Title"
          />
          <textarea
            value={localConfig.message || ''}
            onChange={(e) => updateConfig('message', e.target.value)}
            className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
            placeholder="Notification Message"
            rows={2}
          />
        </div>
      );

    case 'send_email':
    case 'send_sms':
    case 'send_whatsapp':
      return (
        <div className="space-y-2">
          <input
            type="text"
            value={localConfig.to || localConfig.phoneNumber || ''}
            onChange={(e) =>
              updateConfig(actionType === 'send_email' ? 'to' : 'phoneNumber', e.target.value)
            }
            className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
            placeholder={actionType === 'send_email' ? 'Email Address' : 'Phone Number'}
          />
          {actionType === 'send_email' && (
            <input
              type="text"
              value={localConfig.subject || ''}
              onChange={(e) => updateConfig('subject', e.target.value)}
              className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
              placeholder="Subject"
            />
          )}
          <textarea
            value={localConfig.body || localConfig.message || ''}
            onChange={(e) =>
              updateConfig(actionType === 'send_email' ? 'body' : 'message', e.target.value)
            }
            className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
            placeholder="Message"
            rows={3}
          />
        </div>
      );

    case 'create_task':
      return (
        <div className="space-y-2">
          <input
            type="text"
            value={localConfig.title || ''}
            onChange={(e) => updateConfig('title', e.target.value)}
            className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
            placeholder="Task Title"
          />
          <textarea
            value={localConfig.description || ''}
            onChange={(e) => updateConfig('description', e.target.value)}
            className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
            placeholder="Task Description"
            rows={2}
          />
          <input
            type="number"
            value={localConfig.assignedToId || ''}
            onChange={(e) => updateConfig('assignedToId', e.target.value)}
            className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white"
            placeholder="Assigned To User ID"
          />
        </div>
      );

    default:
      return (
        <div className="text-sm text-gray-500 dark:text-gray-400">
          Configure action parameters
        </div>
      );
  }
};

export default RuleBuilder;

