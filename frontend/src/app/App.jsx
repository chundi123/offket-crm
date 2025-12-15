import React from 'react';
import { Outlet } from 'react-router-dom';
import useAutoLogout from '../hooks/useAutoLogout';
import useAuthCheck from '../hooks/useAuthCheck';
import './App.css';

function App() {
  // Use auto-logout hook to handle token expiration
  useAutoLogout();
  
  // Use periodic auth check
  useAuthCheck();
  
  return (
    <div className="min-h-screen bg-gray-50">
      <Outlet />
    </div>
  );
}

export default App;