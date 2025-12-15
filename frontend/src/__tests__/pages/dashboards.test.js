import React from 'react';
import { render, screen } from '@testing-library/react';
import { Provider } from 'react-redux';
import { BrowserRouter } from 'react-router-dom';
import configureStore from 'redux-mock-store';
import SuperAdminDashboard from '../../pages/admin/SuperAdminDashboard';
import ManagerDashboard from '../../pages/admin/ManagerDashboard';
import PersonalDashboard from '../../pages/Common/PersonalDashboard';

// Create mock store
const mockStore = configureStore([]);
const initialState = {
  dashboard: {
    data: {},
    loading: false,
    error: null
  },
  auth: {
    user: {
      username: 'testuser'
    }
  }
};

// Mock react-redux hooks
jest.mock('react-redux', () => ({
  ...jest.requireActual('react-redux'),
  useDispatch: () => jest.fn(),
  useSelector: jest.fn()
}));

describe('Dashboard Pages', () => {
  let store;

  beforeEach(() => {
    store = mockStore(initialState);
    useSelector.mockImplementation(callback => callback(initialState));
  });

  test('renders Super Admin Dashboard', () => {
    render(
      <Provider store={store}>
        <BrowserRouter>
          <SuperAdminDashboard />
        </BrowserRouter>
      </Provider>
    );
    
    expect(screen.getByText('Super Admin Dashboard')).toBeInTheDocument();
    expect(screen.getByText('Overview of the entire system performance and metrics')).toBeInTheDocument();
  });

  test('renders Manager Dashboard', () => {
    render(
      <Provider store={store}>
        <BrowserRouter>
          <ManagerDashboard />
        </BrowserRouter>
      </Provider>
    );
    
    expect(screen.getByText('Manager Dashboard')).toBeInTheDocument();
    expect(screen.getByText('Overview of team performance and project metrics')).toBeInTheDocument();
  });

  test('renders Personal Dashboard', () => {
    render(
      <Provider store={store}>
        <BrowserRouter>
          <PersonalDashboard />
        </BrowserRouter>
      </Provider>
    );
    
    expect(screen.getByText('Personal Dashboard')).toBeInTheDocument();
    expect(screen.getByText(/Welcome back, testuser!/)).toBeInTheDocument();
  });
});