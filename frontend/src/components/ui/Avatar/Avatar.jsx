import React from 'react';

/**
 * Avatar Component
 * User avatar with fallback to initials
 */
const Avatar = ({
  src,
  name = 'User',
  size = 'md',
  className = '',
  onClick,
  online = false,
  showBadge = false,
  badgeContent,
}) => {
  const getInitials = (name) => {
    if (!name) return 'U';
    const parts = name.trim().split(' ');
    if (parts.length === 1) return parts[0].charAt(0).toUpperCase();
    return (parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
  };

  const sizeClasses = {
    xs: 'w-6 h-6 text-xs',
    sm: 'w-8 h-8 text-sm',
    md: 'w-10 h-10 text-base',
    lg: 'w-12 h-12 text-lg',
    xl: 'w-16 h-16 text-xl',
    '2xl': 'w-20 h-20 text-2xl',
  };

  const badgeSizeClasses = {
    xs: 'w-2 h-2',
    sm: 'w-2.5 h-2.5',
    md: 'w-3 h-3',
    lg: 'w-3.5 h-3.5',
    xl: 'w-4 h-4',
    '2xl': 'w-5 h-5',
  };

  const badgePositionClasses = {
    xs: 'bottom-0 right-0',
    sm: 'bottom-0 right-0',
    md: 'bottom-0 right-0',
    lg: 'bottom-0.5 right-0.5',
    xl: 'bottom-1 right-1',
    '2xl': 'bottom-1 right-1',
  };

  return (
    <div
      className={`relative inline-block ${className}`}
      onClick={onClick}
      role={onClick ? 'button' : undefined}
      tabIndex={onClick ? 0 : undefined}
      onKeyDown={onClick ? (e) => e.key === 'Enter' && onClick() : undefined}
    >
      {src ? (
        <img
          src={src}
          alt={name}
          className={`
            ${sizeClasses[size]}
            rounded-full object-cover
            ${onClick ? 'cursor-pointer hover:ring-2 hover:ring-blue-500 transition-all' : ''}
          `}
          onError={(e) => {
            e.target.style.display = 'none';
            e.target.nextSibling.style.display = 'flex';
          }}
        />
      ) : null}
      <div
        className={`
          ${sizeClasses[size]}
          ${src ? 'hidden' : 'flex'}
          rounded-full bg-blue-600 text-white
          items-center justify-center font-semibold
          ${onClick ? 'cursor-pointer hover:ring-2 hover:ring-blue-500 transition-all' : ''}
        `}
        style={{ display: src ? 'none' : 'flex' }}
      >
        {getInitials(name)}
      </div>

      {/* Online Status Indicator */}
      {online && (
        <span
          className={`
            absolute ${badgePositionClasses[size]}
            ${badgeSizeClasses[size]}
            bg-green-500 border-2 border-white dark:border-gray-800 rounded-full
          `}
          aria-label="Online"
        />
      )}

      {/* Badge */}
      {showBadge && badgeContent !== undefined && (
        <span
          className={`
            absolute ${badgePositionClasses[size]}
            ${size === 'xs' || size === 'sm' ? 'w-4 h-4 text-xs' : 'w-5 h-5 text-xs'}
            bg-red-500 text-white rounded-full
            flex items-center justify-center font-bold
            border-2 border-white dark:border-gray-800
          `}
        >
          {badgeContent > 9 ? '9+' : badgeContent}
        </span>
      )}
    </div>
  );
};

export default Avatar;

