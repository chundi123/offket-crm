import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import axiosInstance from '../../api/axiosInstance';

const initialState = {
  payments: [],
  payment: null,
  loading: false,
  error: null,
  pagination: {
    page: 1,
    limit: 20,
    totalPages: 0,
    totalElements: 0,
  },
  statistics: {
    totalRevenue: 0,
    totalTransactions: 0,
    pendingAmount: 0,
    completedAmount: 0,
  },
};

// Async thunks
export const fetchPayments = createAsyncThunk(
  'payments/fetchPayments',
  async (params = {}, { rejectWithValue }) => {
    try {
      const queryParams = {
        page: params.page || 1,
        size: params.size || 20,
        search: params.search || '',
        ...params.filters,
      };
      const response = await axiosInstance.get('/payments', { params: queryParams });
      return response.data;
    } catch (error) {
      return rejectWithValue(
        error.response?.data || { message: 'Failed to fetch payments' }
      );
    }
  }
);

export const fetchPaymentById = createAsyncThunk(
  'payments/fetchPaymentById',
  async (id, { rejectWithValue }) => {
    try {
      const response = await axiosInstance.get(`/payments/${id}`);
      return response.data;
    } catch (error) {
      return rejectWithValue(
        error.response?.data || { message: 'Failed to fetch payment' }
      );
    }
  }
);

export const createPayment = createAsyncThunk(
  'payments/createPayment',
  async (paymentData, { rejectWithValue }) => {
    try {
      const response = await axiosInstance.post('/payments', paymentData);
      return response.data;
    } catch (error) {
      return rejectWithValue(
        error.response?.data || { message: 'Failed to create payment' }
      );
    }
  }
);

export const updatePayment = createAsyncThunk(
  'payments/updatePayment',
  async ({ id, paymentData }, { rejectWithValue }) => {
    try {
      const response = await axiosInstance.put(`/payments/${id}`, paymentData);
      return response.data;
    } catch (error) {
      return rejectWithValue(
        error.response?.data || { message: 'Failed to update payment' }
      );
    }
  }
);

export const deletePayment = createAsyncThunk(
  'payments/deletePayment',
  async (id, { rejectWithValue }) => {
    try {
      await axiosInstance.delete(`/payments/${id}`);
      return id;
    } catch (error) {
      return rejectWithValue(
        error.response?.data || { message: 'Failed to delete payment' }
      );
    }
  }
);

export const updatePaymentStatus = createAsyncThunk(
  'payments/updatePaymentStatus',
  async ({ id, status }, { rejectWithValue }) => {
    try {
      const response = await axiosInstance.patch(`/payments/${id}/status`, { status });
      return response.data;
    } catch (error) {
      return rejectWithValue(
        error.response?.data || { message: 'Failed to update payment status' }
      );
    }
  }
);

export const fetchPaymentStatistics = createAsyncThunk(
  'payments/fetchPaymentStatistics',
  async (params = {}, { rejectWithValue }) => {
    try {
      const queryParams = {
        startDate: params.startDate,
        endDate: params.endDate,
      };
      const response = await axiosInstance.get('/payments/statistics', { params: queryParams });
      return response.data;
    } catch (error) {
      return rejectWithValue(
        error.response?.data || { message: 'Failed to fetch payment statistics' }
      );
    }
  }
);

const paymentsSlice = createSlice({
  name: 'payments',
  initialState,
  reducers: {
    clearPayment: (state) => {
      state.payment = null;
    },
    clearError: (state) => {
      state.error = null;
    },
    updatePaymentInList: (state, action) => {
      const index = state.payments.findIndex((payment) => payment.id === action.payload.id);
      if (index !== -1) {
        state.payments[index] = action.payload;
      }
    },
  },
  extraReducers: (builder) => {
    builder
      // Fetch payments
      .addCase(fetchPayments.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchPayments.fulfilled, (state, action) => {
        state.loading = false;
        state.payments = action.payload.content || action.payload.payments || [];
        state.pagination = {
          page: action.payload.number !== undefined ? action.payload.number + 1 : action.payload.page || 1,
          limit: action.payload.size || action.payload.limit || 20,
          totalPages: action.payload.totalPages || 1,
          totalElements: action.payload.totalElements || action.payload.total || 0,
        };
      })
      .addCase(fetchPayments.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })
      // Fetch payment by ID
      .addCase(fetchPaymentById.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchPaymentById.fulfilled, (state, action) => {
        state.loading = false;
        state.payment = action.payload;
      })
      .addCase(fetchPaymentById.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })
      // Create payment
      .addCase(createPayment.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(createPayment.fulfilled, (state, action) => {
        state.loading = false;
        state.payments.unshift(action.payload);
        state.statistics.totalTransactions += 1;
        if (action.payload.status === 'COMPLETED') {
          state.statistics.completedAmount += parseFloat(action.payload.amount || 0);
          state.statistics.totalRevenue += parseFloat(action.payload.amount || 0);
        } else if (action.payload.status === 'PENDING') {
          state.statistics.pendingAmount += parseFloat(action.payload.amount || 0);
        }
      })
      .addCase(createPayment.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })
      // Update payment
      .addCase(updatePayment.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(updatePayment.fulfilled, (state, action) => {
        state.loading = false;
        const index = state.payments.findIndex((payment) => payment.id === action.payload.id);
        if (index !== -1) {
          const oldPayment = state.payments[index];
          state.payments[index] = action.payload;
          
          // Update statistics based on status change
          if (oldPayment.status !== action.payload.status) {
            if (oldPayment.status === 'COMPLETED') {
              state.statistics.completedAmount -= parseFloat(oldPayment.amount || 0);
              state.statistics.totalRevenue -= parseFloat(oldPayment.amount || 0);
            } else if (oldPayment.status === 'PENDING') {
              state.statistics.pendingAmount -= parseFloat(oldPayment.amount || 0);
            }
            
            if (action.payload.status === 'COMPLETED') {
              state.statistics.completedAmount += parseFloat(action.payload.amount || 0);
              state.statistics.totalRevenue += parseFloat(action.payload.amount || 0);
            } else if (action.payload.status === 'PENDING') {
              state.statistics.pendingAmount += parseFloat(action.payload.amount || 0);
            }
          }
        }
        if (state.payment && state.payment.id === action.payload.id) {
          state.payment = action.payload;
        }
      })
      .addCase(updatePayment.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })
      // Delete payment
      .addCase(deletePayment.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(deletePayment.fulfilled, (state, action) => {
        state.loading = false;
        const deletedPayment = state.payments.find((p) => p.id === action.payload);
        if (deletedPayment) {
          if (deletedPayment.status === 'COMPLETED') {
            state.statistics.completedAmount -= parseFloat(deletedPayment.amount || 0);
            state.statistics.totalRevenue -= parseFloat(deletedPayment.amount || 0);
          } else if (deletedPayment.status === 'PENDING') {
            state.statistics.pendingAmount -= parseFloat(deletedPayment.amount || 0);
          }
          state.statistics.totalTransactions = Math.max(0, state.statistics.totalTransactions - 1);
        }
        state.payments = state.payments.filter((payment) => payment.id !== action.payload);
        if (state.payment && state.payment.id === action.payload) {
          state.payment = null;
        }
      })
      .addCase(deletePayment.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })
      // Update payment status
      .addCase(updatePaymentStatus.fulfilled, (state, action) => {
        const index = state.payments.findIndex((payment) => payment.id === action.payload.id);
        if (index !== -1) {
          const oldPayment = state.payments[index];
          state.payments[index] = action.payload;
          
          // Update statistics
          if (oldPayment.status !== action.payload.status) {
            if (oldPayment.status === 'COMPLETED') {
              state.statistics.completedAmount -= parseFloat(oldPayment.amount || 0);
              state.statistics.totalRevenue -= parseFloat(oldPayment.amount || 0);
            } else if (oldPayment.status === 'PENDING') {
              state.statistics.pendingAmount -= parseFloat(oldPayment.amount || 0);
            }
            
            if (action.payload.status === 'COMPLETED') {
              state.statistics.completedAmount += parseFloat(action.payload.amount || 0);
              state.statistics.totalRevenue += parseFloat(action.payload.amount || 0);
            } else if (action.payload.status === 'PENDING') {
              state.statistics.pendingAmount += parseFloat(action.payload.amount || 0);
            }
          }
        }
        if (state.payment && state.payment.id === action.payload.id) {
          state.payment = action.payload;
        }
      })
      // Fetch payment statistics
      .addCase(fetchPaymentStatistics.fulfilled, (state, action) => {
        state.statistics = {
          totalRevenue: action.payload.totalRevenue || 0,
          totalTransactions: action.payload.totalTransactions || 0,
          pendingAmount: action.payload.pendingAmount || 0,
          completedAmount: action.payload.completedAmount || 0,
        };
      });
  },
});

export const { clearPayment, clearError, updatePaymentInList } = paymentsSlice.actions;
export default paymentsSlice.reducer;

