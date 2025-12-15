import React from 'react';
import ReactDOM from 'react-dom/client';
import { Provider } from 'react-redux';
import { RouterProvider } from 'react-router-dom';
import { store } from './store/store';
import router from './routes/router';
import './index.css';

// Initialize theme on app load - MUST run before React renders
const initializeTheme = () => {
  try {
    const savedTheme = localStorage.getItem('theme');
    const systemPreference = window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
    const theme = savedTheme || systemPreference;
    
    const html = document.querySelector('html') || document.documentElement;
    
    // Remove both classes first to avoid conflicts
    html.classList.remove('dark', 'light');
    
    if (theme === 'dark') {
      html.classList.add('dark');
    } else {
      html.classList.remove('dark');
    }
    
    // Force a reflow to ensure styles are applied
    void html.offsetHeight;
    
    // Store the theme if it wasn't saved
    if (!savedTheme) {
      localStorage.setItem('theme', theme);
    }
  } catch (error) {
    // Silently handle theme initialization errors
    // Fallback to light mode
    const html = document.querySelector('html') || document.documentElement;
    html.classList.remove('dark');
  }
};

// Initialize theme BEFORE React renders to prevent flash
initializeTheme();

ReactDOM.createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <Provider store={store}>
      <RouterProvider router={router} />
    </Provider>
  </React.StrictMode>
);