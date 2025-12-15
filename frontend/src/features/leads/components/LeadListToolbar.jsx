import React from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { fetchLeads, setFilters } from '../../features/leads/leadSlice';

const LeadListToolbar = () => {
  const dispatch = useDispatch();
  const { filters, loading } = useSelector((state) => state.leads);

  const handleStatusChange = (status) => {
    dispatch(setFilters({ status }));
    dispatch(fetchLeads({ ...filters, status }));
  };

  const handleSourceChange = (source) => {
    dispatch(setFilters({ source }));
    dispatch(fetchLeads({ ...filters, source }));
  };

  return (
    <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 mb-6">
      <div className="flex flex-wrap gap-2">
        <button
          onClick={() => handleStatusChange('')}
          className={`px-3 py-1 rounded-full text-sm font-medium ${
            !filters.status
              ? 'bg-blue-500 text-white'
              : 'bg-gray-200 text-gray-700 hover:bg-gray-300'
          }`}
        >
          All Leads
        </button>
        <button
          onClick={() => handleStatusChange('NEW')}
          className={`px-3 py-1 rounded-full text-sm font-medium ${
            filters.status === 'NEW'
              ? 'bg-blue-500 text-white'
              : 'bg-gray-200 text-gray-700 hover:bg-gray-300'
          }`}
        >
          New
        </button>
        <button
          onClick={() => handleStatusChange('CONTACTED')}
          className={`px-3 py-1 rounded-full text-sm font-medium ${
            filters.status === 'CONTACTED'
              ? 'bg-blue-500 text-white'
              : 'bg-gray-200 text-gray-700 hover:bg-gray-300'
          }`}
        >
          Contacted
        </button>
        <button
          onClick={() => handleStatusChange('QUALIFIED')}
          className={`px-3 py-1 rounded-full text-sm font-medium ${
            filters.status === 'QUALIFIED'
              ? 'bg-blue-500 text-white'
              : 'bg-gray-200 text-gray-700 hover:bg-gray-300'
          }`}
        >
          Qualified
        </button>
      </div>
      
      <div className="flex gap-2">
        <select
          value={filters.source || ''}
          onChange={(e) => handleSourceChange(e.target.value)}
          className="border border-gray-300 rounded-md px-3 py-1 text-sm"
          disabled={loading}
        >
          <option value="">All Sources</option>
          <option value="WEBSITE">Website</option>
          <option value="REFERRAL">Referral</option>
          <option value="EMAIL_CAMPAIGN">Email Campaign</option>
          <option value="SOCIAL_MEDIA">Social Media</option>
        </select>
        
        <button
          onClick={() => {
            dispatch(setFilters({ status: '', source: '' }));
            dispatch(fetchLeads());
          }}
          className="px-3 py-1 bg-gray-200 text-gray-700 rounded-md text-sm hover:bg-gray-300"
          disabled={loading}
        >
          Reset Filters
        </button>
      </div>
    </div>
  );
};

export default LeadListToolbar;