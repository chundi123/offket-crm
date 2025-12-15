import { createSlice, createAsyncThunk } from '@reduxjs/toolkit'
import dealApi from '../../api/dealApi'

const initialState = {
  deals: [],
  deal: null,
  loading: false,
  error: null,
  pagination: {
    page: 1,
    limit: 10,
    totalPages: 0,
    totalDeals: 0
  }
}

// Async thunks
export const fetchDeals = createAsyncThunk(
  'deals/fetchDeals',
  async (params = {}, { rejectWithValue }) => {
    try {
      const response = await dealApi.getAll(params)
      return response.data
    } catch (error) {
      return rejectWithValue(error.response.data)
    }
  }
)

export const fetchDealById = createAsyncThunk(
  'deals/fetchDealById',
  async (id, { rejectWithValue }) => {
    try {
      const response = await dealApi.getById(id)
      return response.data
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message)
    }
  }
)

export const createDeal = createAsyncThunk(
  'deals/createDeal',
  async (dealData, { rejectWithValue }) => {
    try {
      const response = await dealApi.create(dealData)
      return response.data
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message)
    }
  }
)

export const updateDeal = createAsyncThunk(
  'deals/updateDeal',
  async ({ id, data }, { rejectWithValue }) => {
    try {
      const response = await dealApi.update(id, data)
      return response.data
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message)
    }
  }
)

export const deleteDeal = createAsyncThunk(
  'deals/deleteDeal',
  async (id, { rejectWithValue }) => {
    try {
      await dealApi.delete(id)
      return id
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message)
    }
  }
)

const dealSlice = createSlice({
  name: 'deals',
  initialState,
  reducers: {
    clearDeal: (state) => {
      state.deal = null
    },
    clearError: (state) => {
      state.error = null
    }
  },
  extraReducers: (builder) => {
    builder
      // Fetch deals
      .addCase(fetchDeals.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchDeals.fulfilled, (state, action) => {
        state.loading = false
        // Backend returns PageResponse with: content, page (0-based), size, totalElements, totalPages
        if (action.payload) {
          state.deals = action.payload.content || []
          state.pagination = {
            page: (action.payload.page || 0) + 1, // Convert 0-based to 1-based
            limit: action.payload.size || 20,
            totalPages: action.payload.totalPages || 0,
            totalDeals: action.payload.totalElements || 0
          }
        }
      })
      .addCase(fetchDeals.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload
      })
      // Fetch deal by ID
      .addCase(fetchDealById.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchDealById.fulfilled, (state, action) => {
        state.loading = false
        state.deal = action.payload
      })
      .addCase(fetchDealById.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload
      })
      // Create deal
      .addCase(createDeal.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(createDeal.fulfilled, (state, action) => {
        state.loading = false
        state.deal = action.payload
        state.deals.unshift(action.payload)
        state.pagination.totalDeals += 1
      })
      .addCase(createDeal.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload
      })
      // Update deal
      .addCase(updateDeal.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(updateDeal.fulfilled, (state, action) => {
        state.loading = false
        const index = state.deals.findIndex(deal => deal.id === action.payload.id)
        if (index !== -1) {
          state.deals[index] = action.payload
        }
        if (state.deal && state.deal.id === action.payload.id) {
          state.deal = action.payload
        }
      })
      .addCase(updateDeal.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload
      })
      // Delete deal
      .addCase(deleteDeal.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(deleteDeal.fulfilled, (state, action) => {
        state.loading = false
        state.deals = state.deals.filter(deal => deal.id !== action.payload)
        state.pagination.totalDeals -= 1
        if (state.deal && state.deal.id === action.payload) {
          state.deal = null
        }
      })
      .addCase(deleteDeal.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload
      })
  }
})

export const { clearDeal, clearError } = dealSlice.actions
export default dealSlice.reducer