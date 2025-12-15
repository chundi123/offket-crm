import React, { useEffect, useState } from 'react';
import { SunIcon, MoonIcon } from '@heroicons/react/24/outline';

/**
 * ThemeSwitcher Component
 * Toggle between light and dark themes with system preference detection
 */
const ThemeSwitcher = ({ className = '' }) => {
  const [theme, setTheme] = useState('light');
  const [mounted, setMounted] = useState(false);

  useEffect(() => {
    setMounted(true);
    // Check for saved theme preference or default to system preference
    const savedTheme = localStorage.getItem('theme');
    const systemPreference = window.matchMedia('(prefers-color-scheme: dark)').matches
      ? 'dark'
      : 'light';
    const initialTheme = savedTheme || systemPreference;
    
    setTheme(initialTheme);
    applyTheme(initialTheme);
    
    // Listen for storage changes (sync across tabs)
    const handleStorageChange = (e) => {
      if (e.key === 'theme') {
        const newTheme = e.newValue || systemPreference;
        setTheme(newTheme);
        applyTheme(newTheme);
      }
    };
    
    window.addEventListener('storage', handleStorageChange);
    return () => window.removeEventListener('storage', handleStorageChange);
  }, []);

  useEffect(() => {
    if (!mounted) return;

    // Listen for system theme changes
    const mediaQuery = window.matchMedia('(prefers-color-scheme: dark)');
    const handleChange = (e) => {
      if (!localStorage.getItem('theme')) {
        const newTheme = e.matches ? 'dark' : 'light';
        setTheme(newTheme);
        applyTheme(newTheme);
      }
    };

    mediaQuery.addEventListener('change', handleChange);
    return () => mediaQuery.removeEventListener('change', handleChange);
  }, [mounted]);

  const applyTheme = (newTheme) => {
    const root = document.documentElement;
    const html = document.querySelector('html');
    const target = html || root;
    
    console.log('[ThemeSwitcher] Applying theme:', newTheme);
    console.log('[ThemeSwitcher] Target element:', target);
    
    // Remove both classes first to avoid conflicts
    target.classList.remove('dark', 'light');
    
    if (newTheme === 'dark') {
      target.classList.add('dark');
      console.log('[ThemeSwitcher] Dark theme class added to:', target.tagName);
    } else {
      target.classList.remove('dark');
      console.log('[ThemeSwitcher] Dark theme class removed from:', target.tagName);
    }
    
    // Force a reflow to ensure styles are applied
    void target.offsetHeight;
    
    console.log('[ThemeSwitcher] Final classes:', target.classList.toString());
    console.log('[ThemeSwitcher] Computed background color:', window.getComputedStyle(target).backgroundColor);
  };

  const toggleTheme = () => {
    console.log('Theme toggle clicked, current theme:', theme);
    const newTheme = theme === 'light' ? 'dark' : 'light';
    console.log('Switching to theme:', newTheme);
    setTheme(newTheme);
    localStorage.setItem('theme', newTheme);
    applyTheme(newTheme);
    console.log('Theme applied, document classes:', document.documentElement.classList.toString());
    // Dispatch custom event to sync across components in the same tab
    window.dispatchEvent(new StorageEvent('storage', { key: 'theme', newValue: newTheme }));
  };

  // Prevent hydration mismatch
  if (!mounted) {
    return (
      <div className={`w-10 h-10 rounded-lg ${className}`} />
    );
  }

  return (
    <button
      type="button"
      onClick={(e) => {
        console.log('[ThemeSwitcher] Button clicked');
        toggleTheme(e);
      }}
      className={`
        p-2 rounded-lg transition-colors
        bg-gray-100 dark:bg-gray-800
        text-gray-700 dark:text-gray-300
        hover:bg-gray-200 dark:hover:bg-gray-700
        focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2
        ${className}
      `}
      aria-label={`Switch to ${theme === 'light' ? 'dark' : 'light'} theme`}
    >
      {theme === 'light' ? (
        <MoonIcon className="w-5 h-5" />
      ) : (
        <SunIcon className="w-5 h-5" />
      )}
    </button>
  );
};

export default ThemeSwitcher;