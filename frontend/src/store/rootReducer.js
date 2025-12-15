import { combineReducers } from '@reduxjs/toolkit';
import authReducer from './slices/authSlice';
import dashboardReducer from './slices/dashboardSlice';
import dealReducer from './slices/dealSlice';
import leadReducer from './slices/leadSlice';
import usersReducer from './slices/usersSlice';
import ticketsReducer from './slices/ticketsSlice';
import tasksReducer from './slices/tasksSlice';
import notificationsReducer from './slices/notificationsSlice';
import paymentsReducer from './slices/paymentsSlice';
import whatsappReducer from './slices/whatsappSlice';

const rootReducer = combineReducers({
  auth: authReducer,
  dashboard: dashboardReducer,
  deals: dealReducer,
  leads: leadReducer,
  users: usersReducer,
  tickets: ticketsReducer,
  tasks: tasksReducer,
  notifications: notificationsReducer,
  payments: paymentsReducer,
  whatsapp: whatsappReducer,
});

export default rootReducer;