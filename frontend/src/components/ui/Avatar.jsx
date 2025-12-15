import React from 'react'

const Avatar = ({ 
  name, 
  size = 'md', 
  className = '',
  src,
  alt,
  badgeContent,
  badgeColor = 'red',
  shape = 'circle' // circle, square, rounded
}) => {
  const sizeClasses = {
    xs: 'h-6 w-6 text-[10px]',
    sm: 'h-8 w-8 text-xs',
    md: 'h-10 w-10 text-sm',
    lg: 'h-12 w-12 text-base',
    xl: 'h-16 w-16 text-lg'
  }

  const shapeClasses = {
    circle: 'rounded-full',
    square: 'rounded-none',
    rounded: 'rounded-md'
  }

  const badgePositionClasses = {
    xs: '-top-1 -right-1',
    sm: '-top-1 -right-1',
    md: '-top-1 -right-1',
    lg: '-top-2 -right-2',
    xl: '-top-2 -right-2'
  }

  const badgeSizeClasses = {
    xs: 'h-3 w-3',
    sm: 'h-3 w-3',
    md: 'h-4 w-4',
    lg: 'h-5 w-5',
    xl: 'h-5 w-5'
  }

  const badgeColorClasses = {
    red: 'bg-red-500',
    green: 'bg-green-500',
    blue: 'bg-blue-500',
    yellow: 'bg-yellow-500',
    purple: 'bg-purple-500'
  }

  // Get initials from name
  const getInitials = (name) => {
    if (!name) return 'U'
    const names = name.split(' ')
    let initials = names[0].substring(0, 1).toUpperCase()
    
    if (names.length > 1) {
      initials += names[names.length - 1].substring(0, 1).toUpperCase()
    }
    
    return initials
  }

  // Generate a color based on the name
  const stringToColor = (string) => {
    let hash = 0
    for (let i = 0; i < string.length; i++) {
      hash = string.charCodeAt(i) + ((hash << 5) - hash)
    }
    
    const hue = hash % 360
    return `hsl(${hue}, 70%, 45%)`
  }

  const initials = getInitials(name)
  const backgroundColor = stringToColor(name || 'Unknown')

  return (
    <div className={`relative inline-block ${className}`}>
      {src ? (
        <img
          src={src}
          alt={alt || name || 'Avatar'}
          className={`${sizeClasses[size]} ${shapeClasses[shape]} object-cover`}
        />
      ) : (
        <div 
          className={`${sizeClasses[size]} ${shapeClasses[shape]} flex items-center justify-center text-white font-medium`}
          style={{ backgroundColor }}
        >
          {initials}
        </div>
      )}
      
      {badgeContent !== undefined && (
        <span 
          className={`absolute ${badgePositionClasses[size]} flex items-center justify-center ${badgeSizeClasses[size]} ${badgeColorClasses[badgeColor]} rounded-full text-xs text-white border-2 border-white dark:border-gray-800`} 
          title={typeof badgeContent === 'number' ? `${badgeContent} notifications` : undefined}
        >
          {typeof badgeContent === 'number' && badgeContent > 9 ? '9+' : badgeContent}
        </span>
      )}
    </div>
  )
}

export default Avatar