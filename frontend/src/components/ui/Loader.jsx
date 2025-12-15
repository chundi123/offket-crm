/**
 * Loader Component - Re-export from Loader/Loader.jsx
 * This file maintains backward compatibility with existing imports
 * while providing access to all loader variants
 */

import React from 'react';
import { Spinner } from './Loader/Loader';

// Re-export all components from Loader/Loader.jsx
export {
  Spinner,
  DotsLoader,
  PulseLoader,
  Skeleton,
  PageLoader,
  TableLoader,
  CardLoader
} from './Loader/Loader';

export { default } from './Loader/Loader';

// Define ButtonLoader directly here - this ensures it's always available and avoids re-export issues
export const ButtonLoader = ({ className = '' }) => {
  return <Spinner size="sm" className={`text-white ${className}`} />;
};