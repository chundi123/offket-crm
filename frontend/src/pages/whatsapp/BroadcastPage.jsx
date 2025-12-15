import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import axiosInstance from '../../api/axiosInstance';
import {
  ArrowLeftIcon,
  PaperAirplaneIcon,
  CalendarIcon,
  UsersIcon,
  ChartBarIcon,
  ClockIcon,
  CheckCircleIcon,
  XCircleIcon,
} from '@heroicons/react/24/outline';
import Toast from '../../components/ui/Toast';
import { ButtonLoader } from '../../components/ui/Loader';

const BroadcastPage = () => {
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState('create');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);
  
  // Form state
  const [campaignName, setCampaignName] = useState('');
  const [messageContent, setMessageContent] = useState('');
  const [recipients, setRecipients] = useState([]);
  const [selectedRecipients, setSelectedRecipients] = useState([]);
  const [scheduled, setScheduled] = useState(false);
  const [scheduleDate, setScheduleDate] = useState('');
  const [scheduleTime, setScheduleTime] = useState('');
  const [batchSize, setBatchSize] = useState(100);
  const [delayBetweenBatches, setDelayBetweenBatches] = useState(1000);
  const [rateLimitPerMinute, setRateLimitPerMinute] = useState(600);
  
  // Campaigns list
  const [campaigns, setCampaigns] = useState([]);
  const [loadingCampaigns, setLoadingCampaigns] = useState(false);

  useEffect(() => {
    if (activeTab === 'history') {
      fetchCampaigns();
    }
  }, [activeTab]);

  const fetchCampaigns = async () => {
    setLoadingCampaigns(true);
    try {
      const response = await axiosInstance.get('/messaging/bulk');
      setCampaigns(Array.isArray(response.data) ? response.data : []);
    } catch (err) {
      console.error('Failed to fetch campaigns:', err);
      setError('Failed to load campaign history');
    } finally {
      setLoadingCampaigns(false);
    }
  };

  const fetchRecipients = async () => {
    try {
      // Fetch contacts/leads for recipient selection
      const [contactsRes, leadsRes] = await Promise.all([
        axiosInstance.get('/contacts', { params: { page: 0, size: 1000 } }),
        axiosInstance.get('/leads', { params: { page: 0, size: 1000 } })
      ]);
      
      const contacts = (contactsRes.data.content || contactsRes.data || []).map(c => ({
        id: c.id,
        name: c.name || c.firstName + ' ' + c.lastName,
        phone: c.phone,
        email: c.email,
        type: 'CONTACT'
      }));
      
      const leads = (leadsRes.data.content || leadsRes.data || []).map(l => ({
        id: l.id,
        name: l.title || 'Lead #' + l.id,
        phone: l.contact?.phone,
        email: l.contact?.email,
        type: 'LEAD'
      }));
      
      setRecipients([...contacts, ...leads].filter(r => r.phone));
    } catch (err) {
      console.error('Failed to fetch recipients:', err);
      setError('Failed to load recipients');
    }
  };

  useEffect(() => {
    fetchRecipients();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError(null);
    setSuccess(null);

    try {
      if (!campaignName || !messageContent) {
        throw new Error('Campaign name and message content are required');
      }

      if (selectedRecipients.length === 0) {
        throw new Error('Please select at least one recipient');
      }

      // Build recipient list in the format expected by backend
      const recipientList = selectedRecipients.map(r => ({
        recipientId: r.id,
        recipientType: r.type,
        phone: r.phone,
        email: r.email,
        name: r.name
      })).filter(r => r.phone); // Only include recipients with phone numbers

      if (recipientList.length === 0) {
        throw new Error('Please select at least one recipient with a phone number');
      }

      // Build request
      const request = {
        name: campaignName,
        channel: 'WHATSAPP',
        messageContent: messageContent,
        recipients: recipientList,
        batchSize: batchSize,
        delayBetweenBatches: delayBetweenBatches,
        rateLimitPerMinute: rateLimitPerMinute,
        scheduledAt: scheduled && scheduleDate && scheduleTime
          ? new Date(`${scheduleDate}T${scheduleTime}`).toISOString()
          : null
      };

      const response = await axiosInstance.post('/messaging/bulk', request);
      
      setSuccess(`Campaign "${campaignName}" created successfully!`);
      
      // Start campaign if not scheduled
      if (!scheduled || !scheduleDate || !scheduleTime) {
        const campaignId = response.data.campaignId || response.data.id;
        if (campaignId) {
          await axiosInstance.post(`/messaging/bulk/${campaignId}/start`);
        }
      }
      
      // Reset form
      setCampaignName('');
      setMessageContent('');
      setSelectedRecipients([]);
      setScheduled(false);
      setScheduleDate('');
      setScheduleTime('');
      
      // Switch to history tab after a delay
      setTimeout(() => {
        setActiveTab('history');
        fetchCampaigns();
      }, 2000);
      
    } catch (err) {
      setError(err.response?.data?.message || err.message || 'Failed to create campaign');
    } finally {
      setLoading(false);
    }
  };

  const toggleRecipient = (recipient) => {
    setSelectedRecipients(prev => {
      const exists = prev.find(r => r.id === recipient.id && r.type === recipient.type);
      if (exists) {
        return prev.filter(r => !(r.id === recipient.id && r.type === recipient.type));
      } else {
        return [...prev, recipient];
      }
    });
  };

  const getStatusBadge = (status) => {
    const statusConfig = {
      PENDING: { color: 'bg-yellow-100 text-yellow-800', icon: ClockIcon },
      PROCESSING: { color: 'bg-blue-100 text-blue-800', icon: ClockIcon },
      COMPLETED: { color: 'bg-green-100 text-green-800', icon: CheckCircleIcon },
      FAILED: { color: 'bg-red-100 text-red-800', icon: XCircleIcon },
      CANCELLED: { color: 'bg-gray-100 text-gray-800', icon: XCircleIcon },
    };
    
    const config = statusConfig[status] || statusConfig.PENDING;
    const Icon = config.icon;
    
    return (
      <span className={`inline-flex items-center gap-1 px-2 py-1 rounded-full text-xs font-medium ${config.color}`}>
        <Icon className="h-3 w-3" />
        {status}
      </span>
    );
  };

  return (
    <div className="min-h-screen bg-gray-50 dark:bg-gray-900">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Header */}
        <div className="mb-6">
          <button
            onClick={() => navigate('/whatsapp')}
            className="flex items-center text-gray-600 dark:text-gray-400 hover:text-gray-900 dark:hover:text-white mb-4"
          >
            <ArrowLeftIcon className="h-5 w-5 mr-2" />
            Back to Inbox
          </button>
          <h1 className="text-3xl font-bold text-gray-900 dark:text-white">
            WhatsApp Broadcast
          </h1>
          <p className="text-gray-600 dark:text-gray-400 mt-2">
            Send messages to multiple contacts at once
          </p>
        </div>

        {error && (
          <Toast
            message={error}
            type="error"
            isVisible={true}
            onClose={() => setError(null)}
            duration={5000}
          />
        )}

        {success && (
          <Toast
            message={success}
            type="success"
            isVisible={true}
            onClose={() => setSuccess(null)}
            duration={5000}
          />
        )}

        {/* Tabs */}
        <div className="bg-white dark:bg-gray-800 rounded-lg shadow">
          <div className="border-b border-gray-200 dark:border-gray-700">
            <nav className="flex -mb-px">
              <button
                onClick={() => setActiveTab('create')}
                className={`py-4 px-6 text-sm font-medium border-b-2 ${
                  activeTab === 'create'
                    ? 'border-blue-500 text-blue-600 dark:text-blue-400'
                    : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 dark:text-gray-400 dark:hover:text-gray-300'
                }`}
              >
                Create Broadcast
              </button>
              <button
                onClick={() => setActiveTab('history')}
                className={`py-4 px-6 text-sm font-medium border-b-2 ${
                  activeTab === 'history'
                    ? 'border-blue-500 text-blue-600 dark:text-blue-400'
                    : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 dark:text-gray-400 dark:hover:text-gray-300'
                }`}
              >
                Broadcast History
              </button>
            </nav>
          </div>

          <div className="p-6">
            {/* Create Tab */}
            {activeTab === 'create' && (
              <form onSubmit={handleSubmit} className="space-y-6">
                <div>
                  <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                    Campaign Name *
                  </label>
                  <input
                    type="text"
                    value={campaignName}
                    onChange={(e) => setCampaignName(e.target.value)}
                    className="w-full px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:text-white"
                    placeholder="e.g., Summer Sale Promotion"
                    required
                  />
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                    Message Content *
                  </label>
                  <textarea
                    value={messageContent}
                    onChange={(e) => setMessageContent(e.target.value)}
                    rows={6}
                    className="w-full px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:text-white"
                    placeholder="Type your message here... Use {{name}} for personalization"
                    required
                  />
                  <p className="mt-1 text-sm text-gray-500">
                    {messageContent.length} characters
                  </p>
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                    Select Recipients * ({selectedRecipients.length} selected)
                  </label>
                  <div className="border border-gray-300 dark:border-gray-600 rounded-lg p-4 max-h-64 overflow-y-auto">
                    {recipients.length === 0 ? (
                      <p className="text-gray-500 text-sm">No recipients available</p>
                    ) : (
                      <div className="space-y-2">
                        {recipients.map((recipient) => (
                          <label
                            key={`${recipient.type}-${recipient.id}`}
                            className="flex items-center space-x-3 p-2 hover:bg-gray-50 dark:hover:bg-gray-700 rounded cursor-pointer"
                          >
                            <input
                              type="checkbox"
                              checked={selectedRecipients.some(
                                r => r.id === recipient.id && r.type === recipient.type
                              )}
                              onChange={() => toggleRecipient(recipient)}
                              className="rounded border-gray-300 text-blue-600 focus:ring-blue-500"
                            />
                            <div className="flex-1">
                              <p className="text-sm font-medium text-gray-900 dark:text-white">
                                {recipient.name}
                              </p>
                              <p className="text-xs text-gray-500">{recipient.phone}</p>
                            </div>
                          </label>
                        ))}
                      </div>
                    )}
                  </div>
                </div>

                <div className="grid grid-cols-3 gap-4">
                  <div>
                    <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                      Batch Size
                    </label>
                    <input
                      type="number"
                      value={batchSize}
                      onChange={(e) => setBatchSize(parseInt(e.target.value) || 100)}
                      min="1"
                      className="w-full px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 dark:bg-gray-700 dark:text-white"
                    />
                  </div>
                  <div>
                    <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                      Delay (ms)
                    </label>
                    <input
                      type="number"
                      value={delayBetweenBatches}
                      onChange={(e) => setDelayBetweenBatches(parseInt(e.target.value) || 1000)}
                      min="0"
                      className="w-full px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 dark:bg-gray-700 dark:text-white"
                    />
                  </div>
                  <div>
                    <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                      Rate Limit/min
                    </label>
                    <input
                      type="number"
                      value={rateLimitPerMinute}
                      onChange={(e) => setRateLimitPerMinute(parseInt(e.target.value) || 600)}
                      min="1"
                      className="w-full px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 dark:bg-gray-700 dark:text-white"
                    />
                  </div>
                </div>

                <div className="flex items-center space-x-2">
                  <input
                    type="checkbox"
                    id="scheduled"
                    checked={scheduled}
                    onChange={(e) => setScheduled(e.target.checked)}
                    className="rounded border-gray-300 text-blue-600 focus:ring-blue-500"
                  />
                  <label htmlFor="scheduled" className="text-sm font-medium text-gray-700 dark:text-gray-300">
                    Schedule for later
                  </label>
                </div>

                {scheduled && (
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                        Date
                      </label>
                      <input
                        type="date"
                        value={scheduleDate}
                        onChange={(e) => setScheduleDate(e.target.value)}
                        className="w-full px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 dark:bg-gray-700 dark:text-white"
                      />
                    </div>
                    <div>
                      <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
                        Time
                      </label>
                      <input
                        type="time"
                        value={scheduleTime}
                        onChange={(e) => setScheduleTime(e.target.value)}
                        className="w-full px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg focus:ring-2 focus:ring-blue-500 dark:bg-gray-700 dark:text-white"
                      />
                    </div>
                  </div>
                )}

                <div className="flex justify-end space-x-3">
                  <button
                    type="button"
                    onClick={() => navigate('/whatsapp')}
                    className="px-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg text-gray-700 dark:text-gray-300 hover:bg-gray-50 dark:hover:bg-gray-700"
                  >
                    Cancel
                  </button>
                  <button
                    type="submit"
                    disabled={loading}
                    className="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed flex items-center"
                  >
                    {loading ? (
                      <>
                        <ButtonLoader className="mr-2" />
                        Creating...
                      </>
                    ) : (
                      <>
                        <PaperAirplaneIcon className="h-5 w-5 mr-2" />
                        Create & Send
                      </>
                    )}
                  </button>
                </div>
              </form>
            )}

            {/* History Tab */}
            {activeTab === 'history' && (
              <div>
                {loadingCampaigns ? (
                  <div className="text-center py-12">
                    <ButtonLoader />
                    <p className="mt-4 text-gray-500">Loading campaigns...</p>
                  </div>
                ) : campaigns.length === 0 ? (
                  <div className="text-center py-12">
                    <p className="text-gray-500">No campaigns found</p>
                  </div>
                ) : (
                  <div className="space-y-4">
                    {campaigns.map((campaign) => (
                      <div
                        key={campaign.campaignId || campaign.id}
                        className="border border-gray-200 dark:border-gray-700 rounded-lg p-4 hover:shadow-md transition-shadow"
                      >
                        <div className="flex justify-between items-start mb-4">
                          <div>
                            <h3 className="font-semibold text-gray-900 dark:text-white">
                              {campaign.name}
                            </h3>
                            <p className="text-sm text-gray-500 mt-1">
                              {campaign.description || 'No description'}
                            </p>
                            <div className="flex items-center gap-4 mt-2 text-sm text-gray-500">
                              <span className="flex items-center gap-1">
                                <UsersIcon className="h-4 w-4" />
                                {campaign.totalRecipients || 0} recipients
                              </span>
                              <span className="flex items-center gap-1">
                                <ClockIcon className="h-4 w-4" />
                                {campaign.startedAt 
                                  ? new Date(campaign.startedAt).toLocaleDateString()
                                  : campaign.scheduledAt 
                                    ? new Date(campaign.scheduledAt).toLocaleDateString()
                                    : 'Not started'}
                              </span>
                            </div>
                          </div>
                          {getStatusBadge(campaign.status)}
                        </div>
                        
                        <div className="grid grid-cols-4 gap-4 pt-4 border-t border-gray-200 dark:border-gray-700">
                          <div className="text-center">
                            <div className="text-lg font-semibold text-gray-900 dark:text-white">
                              {campaign.sentCount || 0}
                            </div>
                            <div className="text-xs text-gray-500">Sent</div>
                          </div>
                          <div className="text-center">
                            <div className="text-lg font-semibold text-green-600">
                              {campaign.deliveredCount || 0}
                            </div>
                            <div className="text-xs text-gray-500">Delivered</div>
                          </div>
                          <div className="text-center">
                            <div className="text-lg font-semibold text-blue-600">
                              {campaign.readCount || 0}
                            </div>
                            <div className="text-xs text-gray-500">Read</div>
                          </div>
                          <div className="text-center">
                            <div className="text-lg font-semibold text-red-600">
                              {campaign.failedCount || 0}
                            </div>
                            <div className="text-xs text-gray-500">Failed</div>
                          </div>
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default BroadcastPage;

