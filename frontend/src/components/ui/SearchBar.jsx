import React, { useState } from 'react'
import { MagnifyingGlassIcon, XCircleIcon } from '@heroicons/react/24/outline'

const SearchBar = ({ 
  value, 
  onChange, 
  placeholder = 'Search...', 
  onSearch,
  onClear,
  className = '',
  debounceMs = 300,
  showClearButton = true
}) => {
  const [localValue, setLocalValue] = useState(value || '')
  
  // Debounce timer ref
  const debounceTimer = React.useRef(null)

  // Update local value when prop changes
  React.useEffect(() => {
    setLocalValue(value || '')
  }, [value])

  const handleChange = (newValue) => {
    setLocalValue(newValue)
    
    // Clear previous timer
    if (debounceTimer.current) {
      clearTimeout(debounceTimer.current)
    }
    
    // Set new timer
    debounceTimer.current = setTimeout(() => {
      onChange(newValue)
      
      // If onSearch is provided, call it
      if (onSearch) {
        onSearch(newValue)
      }
    }, debounceMs)
  }

  const handleSubmit = (e) => {
    e.preventDefault()
    if (onSearch) {
      onSearch(localValue)
    }
  }

  const handleClear = () => {
    setLocalValue('')
    onChange('')
    
    if (onSearch) {
      onSearch('')
    }
    
    if (onClear) {
      onClear()
    }
  }

  return (
    <form onSubmit={handleSubmit} className={`relative ${className}`}>
      <div className="absolute inset-y-0 left-0 flex items-center pl-3 pointer-events-none">
        <MagnifyingGlassIcon className="h-5 w-5 text-gray-400 dark:text-gray-500" />
      </div>
      <input
        type="text"
        value={localValue}
        onChange={(e) => handleChange(e.target.value)}
        placeholder={placeholder}
        className="block w-full rounded-md border-0 py-1.5 pl-10 pr-10 text-gray-900 dark:text-white dark:bg-gray-700 ring-1 ring-inset ring-gray-300 dark:ring-gray-600 placeholder:text-gray-400 dark:placeholder:text-gray-500 focus:ring-2 focus:ring-inset focus:ring-blue-600 dark:focus:ring-blue-500 sm:text-sm sm:leading-6"
      />
      {showClearButton && localValue && (
        <div className="absolute inset-y-0 right-0 flex items-center pr-3">
          <button
            type="button"
            onClick={handleClear}
            className="text-gray-400 hover:text-gray-500 dark:text-gray-500 dark:hover:text-gray-400 focus:outline-none"
            aria-label="Clear search"
          >
            <XCircleIcon className="h-5 w-5" />
          </button>
        </div>
      )}
      <button
        type="submit"
        className="hidden"
        aria-label="Submit search"
      >
        <span className="sr-only">Search</span>
      </button>
    </form>
  )
}

export default SearchBar