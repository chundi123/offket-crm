import { createSlice, createAsyncThunk } from '@reduxjs/toolkit'
import dashboardApi from '../../api/dashboardApi'

const initialState = {
  data: {},
  loading: false,
  error: null
}

// Async thunks
export const fetchAdminDashboard = createAsyncThunk(
  'dashboard/fetchAdmin',
  async (_, { rejectWithValue }) => {
    try {
      const response = await dashboardApi.getAdmin()
      if (response.data) {
        return { admin: response.data }
      }
      return { admin: {} }
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message)
    }
  }
)

export const fetchSalesDashboard = createAsyncThunk(
  'dashboard/fetchSales',
  async (_, { rejectWithValue }) => {
    try {
      const response = await dashboardApi.getSales()
      if (response.data) {
        return { sales: response.data }
      }
      return { sales: {} }
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message)
    }
  }
)

export const fetchDashboard = createAsyncThunk(
  'dashboard/fetch',
  async (_, { rejectWithValue }) => {
    try {
      const response = await dashboardApi.getDashboard();
      return response.data || { dashboard: {} };
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message);
    }
  }
);

export const fetchSupportDashboard = createAsyncThunk(
  'dashboard/fetchSupport',
  async (_, { rejectWithValue }) => {
    try {
      const response = await dashboardApi.getSupport()
      if (response.data) {
        return { support: response.data }
      }
      return { support: {} }
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message)
    }
  }
)

export const fetchUserDashboard = createAsyncThunk(
  'dashboard/fetchUser',
  async (_, { rejectWithValue }) => {
    try {
      // User dashboard - return empty for now, can be implemented later
      return { personal: {} }
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message)
    }
  }
)

export const fetchSuperAdminDashboard = createAsyncThunk(
  'dashboard/fetchSuperAdmin',
  async (_, { rejectWithValue }) => {
    try {
      const response = await dashboardApi.getSuperAdmin()
      if (response.data) {
        return { superAdmin: response.data }
      }
      return { superAdmin: {} }
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message)
    }
  }
)

const dashboardSlice = createSlice({
  name: 'dashboard',
  initialState,
  reducers: {
    clearDashboard: (state) => {
      state.data = {}
      state.error = null
    }
  },
  extraReducers: (builder) => {
    builder
      // General dashboard
      .addCase(fetchDashboard.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchDashboard.fulfilled, (state, action) => {
        state.loading = false
        state.data = { ...state.data, ...action.payload }
      })
      .addCase(fetchDashboard.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload
      })
      // Admin dashboard
      .addCase(fetchAdminDashboard.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchAdminDashboard.fulfilled, (state, action) => {
        state.loading = false
        // action.payload is already { admin: {...}, manager: {...} }, so merge it correctly
        state.data = { ...state.data, ...action.payload }
      })
      .addCase(fetchAdminDashboard.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload
      })
      // Sales dashboard
      .addCase(fetchSalesDashboard.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchSalesDashboard.fulfilled, (state, action) => {
        state.loading = false
        // action.payload is already { sales: {...} }, so merge it correctly
        state.data = { ...state.data, ...action.payload }
      })
      .addCase(fetchSalesDashboard.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload
      })
      // Support dashboard
      .addCase(fetchSupportDashboard.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchSupportDashboard.fulfilled, (state, action) => {
        state.loading = false
        // action.payload is already { support: {...} }, so merge it correctly
        state.data = { ...state.data, ...action.payload }
      })
      .addCase(fetchSupportDashboard.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload
      })
      // User dashboard
      .addCase(fetchUserDashboard.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchUserDashboard.fulfilled, (state, action) => {
        state.loading = false
        // action.payload is already { personal: {...} }, so merge it correctly
        state.data = { ...state.data, ...action.payload }
      })
      .addCase(fetchUserDashboard.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload
      })
      // Super Admin dashboard
      .addCase(fetchSuperAdminDashboard.pending, (state) => {
        state.loading = true
        state.error = null
      })
      .addCase(fetchSuperAdminDashboard.fulfilled, (state, action) => {
        state.loading = false
        state.data = { ...state.data, ...action.payload }
      })
      .addCase(fetchSuperAdminDashboard.rejected, (state, action) => {
        state.loading = false
        state.error = action.payload
      })
  }
})

export const { clearDashboard } = dashboardSlice.actions
export default dashboardSlice.reducer