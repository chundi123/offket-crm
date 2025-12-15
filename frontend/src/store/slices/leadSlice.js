import { createSlice, createAsyncThunk } from '@reduxjs/toolkit'
import leadApi from '../../api/leadApi'

const initialState = {
  leads: [],
  lead: null,
  loading: false,
  error: null,
  pagination: {
    page: 1,
    limit: 20,
    totalPages: 0,
    totalLeads: 0
  }
}

// Async thunks
export const fetchLeads = createAsyncThunk(
  'leads/fetchLeads',
  async (params = {}, { rejectWithValue }) => {
    try {
      // Set default limit to 20 for better performance with large datasets
      const queryParams = {
        page: params.page || 1,
        limit: params.size || 20,
        search: params.search || ''
      }
      
      const response = await leadApi.getAll(queryParams)
      return response.data
    } catch (error) {
      return rejectWithValue(error.response.data)
    }
  }
)

export const fetchLeadById = createAsyncThunk(
  'leads/fetchLeadById',
  async (id, { rejectWithValue }) => {
    try {
      const response = await leadApi.getById(id)
      return response.data
    } catch (error) {
      return rejectWithValue(error.response.data)
    }
  }
)

export const createLead = createAsyncThunk(
  'leads/createLead',
  async (leadData, { rejectWithValue }) => {
    try {
      const response = await leadApi.create(leadData)
      return response.data
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message)
    }
  }
)

export const updateLead = createAsyncThunk(
  'leads/updateLead',
  async ({ id, data }, { rejectWithValue }) => {
    try {
      const response = await leadApi.update(id, data)
      return response.data
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message)
    }
  }
)

export const deleteLead = createAsyncThunk(
  'leads/deleteLead',
  async (id, { rejectWithValue }) => {
    try {
      await leadApi.delete(id)
      return id
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message)
    }
  }
)

export const convertLead = createAsyncThunk(
  'leads/convertLead',
  async ({ id, dealData }, { rejectWithValue }) => {
    try {
      const response = await leadApi.convertToDeal(id, dealData || {})
      return response.data
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message)
    }
  }
)

const leadSlice = createSlice({
  name: 'leads',
  initialState,
  reducers: {
    clearLead: (state) => {
      state.lead = null
    },
    clearError: (state) => {
      state.error = null
    },
    // Add a reducer to update leads list efficiently
    updateLeadInList: (state, action) => {
      const index = state.leads.findIndex(lead => lead.id === action.payload.id)
      if (index !== -1) {
        state.leads[index] = action.payload
      }
    }
  },
  extraReducers: (builder) => {
    builder
      // Fetch leads
      .addCase(fetchLeads.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchLeads.fulfilled, (state, action) => {
        state.loading = false
        // Backend returns PageResponse with: content, page (0-based), size, totalElements, totalPages
        if (action.payload) {
          state.leads = action.payload.content || []
          state.pagination = {
            page: (action.payload.page || 0) + 1, // Convert 0-based to 1-based
            limit: action.payload.size || 20,
            totalPages: action.payload.totalPages || 0,
            totalLeads: action.payload.totalElements || 0
          }
        }
      })
      .addCase(fetchLeads.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload
      })
      // Fetch lead by ID
      .addCase(fetchLeadById.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchLeadById.fulfilled, (state, action) => {
        state.loading = false
        state.lead = action.payload
      })
      .addCase(fetchLeadById.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload
      })
      // Create lead
      .addCase(createLead.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(createLead.fulfilled, (state, action) => {
        state.loading = false
        state.leads.unshift(action.payload)
        state.pagination.totalLeads += 1
      })
      .addCase(createLead.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload
      })
      // Update lead
      .addCase(updateLead.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(updateLead.fulfilled, (state, action) => {
        state.loading = false
        const index = state.leads.findIndex(lead => lead.id === action.payload.id)
        if (index !== -1) {
          state.leads[index] = action.payload
        }
        if (state.lead && state.lead.id === action.payload.id) {
          state.lead = action.payload
        }
      })
      .addCase(updateLead.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload
      })
      // Delete lead
      .addCase(deleteLead.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(deleteLead.fulfilled, (state, action) => {
        state.loading = false
        state.leads = state.leads.filter(lead => lead.id !== action.payload)
        state.pagination.totalLeads -= 1
        if (state.lead && state.lead.id === action.payload) {
          state.lead = null
        }
      })
      .addCase(deleteLead.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload
      })
      // Convert lead
      .addCase(convertLead.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(convertLead.fulfilled, (state, action) => {
        state.loading = false
        // Remove converted lead from list
        state.leads = state.leads.filter(lead => lead.id !== action.payload.leadId)
        state.pagination.totalLeads -= 1
        if (state.lead && state.lead.id === action.payload.leadId) {
          state.lead = null
        }
      })
      .addCase(convertLead.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload
      })
  }
})

export const { clearLead, clearError, updateLeadInList } = leadSlice.actions
export default leadSlice.reducer