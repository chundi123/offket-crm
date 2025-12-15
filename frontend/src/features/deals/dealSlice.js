import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import api from '../../api/axiosInstance';

// Define initial state
const initialState = {
  deals: [],
  currentDeal: null,
  loading: false,
  error: null,
  pagination: {
    page: 1,
    pageSize: 10,
    total: 0,
    totalPages: 0,
  },
  filters: {
    stage: '',
    ownerId: '',
  },
};

// Async thunk for fetching deals
export const fetchDeals = createAsyncThunk(
  'deals/fetchDeals',
  async (params = {}, { rejectWithValue }) => {
    try {
      const response = await api.get('/api/deals', { params });
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch deals');
    }
  }
);

// Async thunk for fetching a single deal
export const fetchDeal = createAsyncThunk(
  'deals/fetchDeal',
  async (dealId, { rejectWithValue }) => {
    try {
      const response = await api.get(`/api/deals/${dealId}`);
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Failed to fetch deal');
    }
  }
);

// Async thunk for creating a deal
export const createDeal = createAsyncThunk(
  'deals/createDeal',
  async (dealData, { rejectWithValue }) => {
    try {
      const response = await api.post('/api/deals', dealData);
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Failed to create deal');
    }
  }
);

// Async thunk for updating a deal
export const updateDeal = createAsyncThunk(
  'deals/updateDeal',
  async ({ dealId, dealData }, { rejectWithValue }) => {
    try {
      const response = await api.put(`/api/deals/${dealId}`, dealData);
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Failed to update deal');
    }
  }
);

// Async thunk for deleting a deal
export const deleteDeal = createAsyncThunk(
  'deals/deleteDeal',
  async (dealId, { rejectWithValue }) => {
    try {
      await api.delete(`/api/deals/${dealId}`);
      return dealId;
    } catch (error) {
      return rejectWithValue(error.response?.data?.message || 'Failed to delete deal');
    }
  }
);

// Deal slice
const dealSlice = createSlice({
  name: 'deals',
  initialState,
  reducers: {
    clearError: (state) => {
      state.error = null;
    },
    setCurrentDeal: (state, action) => {
      state.currentDeal = action.payload;
    },
    setFilters: (state, action) => {
      state.filters = { ...state.filters, ...action.payload };
    },
    clearFilters: (state) => {
      state.filters = {
        stage: '',
        ownerId: '',
      };
    },
  },
  extraReducers: (builder) => {
    builder
      // Fetch deals cases
      .addCase(fetchDeals.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchDeals.fulfilled, (state, action) => {
        state.loading = false;
        state.deals = action.payload.content;
        state.pagination = {
          page: action.payload.pageNumber,
          pageSize: action.payload.pageSize,
          total: action.payload.totalElements,
          totalPages: action.payload.totalPages,
        };
      })
      .addCase(fetchDeals.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })
      // Fetch deal cases
      .addCase(fetchDeal.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchDeal.fulfilled, (state, action) => {
        state.loading = false;
        state.currentDeal = action.payload;
      })
      .addCase(fetchDeal.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })
      // Create deal cases
      .addCase(createDeal.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(createDeal.fulfilled, (state, action) => {
        state.loading = false;
        state.deals.unshift(action.payload);
      })
      .addCase(createDeal.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })
      // Update deal cases
      .addCase(updateDeal.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(updateDeal.fulfilled, (state, action) => {
        state.loading = false;
        const index = state.deals.findIndex(deal => deal.id === action.payload.id);
        if (index !== -1) {
          state.deals[index] = action.payload;
        }
        if (state.currentDeal && state.currentDeal.id === action.payload.id) {
          state.currentDeal = action.payload;
        }
      })
      .addCase(updateDeal.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })
      // Delete deal cases
      .addCase(deleteDeal.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(deleteDeal.fulfilled, (state, action) => {
        state.loading = false;
        state.deals = state.deals.filter(deal => deal.id !== action.payload);
      })
      .addCase(deleteDeal.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      });
  },
});

export const { clearError, setCurrentDeal, setFilters, clearFilters } = dealSlice.actions;

export default dealSlice.reducer;