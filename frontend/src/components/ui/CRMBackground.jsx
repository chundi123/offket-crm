import React, { useEffect } from 'react';
import { 
  ChartBarIcon, 
  UserGroupIcon, 
  BriefcaseIcon,
  CpuChipIcon,
  CloudIcon,
  BoltIcon
} from '@heroicons/react/24/outline';

const CRMBackground = () => {
  useEffect(() => {
    // Add custom keyframes to document
    const style = document.createElement('style');
    style.textContent = `
      @keyframes floatParticle {
        0%, 100% {
          transform: translateY(0px) translateX(0px);
          opacity: 0.4;
        }
        50% {
          transform: translateY(-20px) translateX(10px);
          opacity: 0.8;
        }
      }
      @keyframes floatIcon {
        0%, 100% {
          transform: translate(-50%, -50%) translateY(0px);
        }
        50% {
          transform: translate(-50%, -50%) translateY(-10px);
        }
      }
      .animate-float-particle {
        animation: floatParticle 3s ease-in-out infinite;
      }
      .animate-float-icon {
        animation: floatIcon 4s ease-in-out infinite;
      }
    `;
    document.head.appendChild(style);
    return () => {
      document.head.removeChild(style);
    };
  }, []);
  return (
    <div className="absolute inset-0 overflow-hidden pointer-events-none">
      {/* Animated gradient background */}
      <div className="absolute inset-0 bg-gradient-to-br from-blue-50 via-indigo-50 to-purple-50 opacity-50"></div>
      
      {/* Central glowing CRM hub */}
      <div className="absolute top-1/2 left-1/2 transform -translate-x-1/2 -translate-y-1/2">
        <div className="relative">
          {/* Outer glow rings */}
          <div className="absolute inset-0 w-64 h-64 border-2 border-blue-400/30 rounded-full animate-pulse"></div>
          <div className="absolute inset-0 w-80 h-80 border border-blue-300/20 rounded-full animate-pulse" style={{animationDelay: '1s'}}></div>
          
          {/* Central CRM circle */}
          <div className="relative w-32 h-32 bg-gradient-to-br from-blue-600 to-indigo-600 rounded-full flex items-center justify-center shadow-2xl">
            <span className="text-white font-bold text-3xl">CRM</span>
            {/* Inner glow */}
            <div className="absolute inset-0 bg-blue-400 rounded-full blur-xl opacity-50 animate-pulse"></div>
          </div>
          
          {/* Radiating lines */}
          {[...Array(8)].map((_, i) => {
            const angle = (i * 45) * (Math.PI / 180);
            const length = 120;
            const x = Math.cos(angle) * length;
            const y = Math.sin(angle) * length;
            return (
              <div
                key={i}
                className="absolute top-1/2 left-1/2 w-0.5 h-24 bg-gradient-to-b from-blue-400/50 to-transparent origin-top"
                style={{
                  transform: `translate(-50%, -50%) rotate(${i * 45}deg) translateY(-64px)`,
                  animation: `pulse 2s ease-in-out infinite`,
                  animationDelay: `${i * 0.2}s`
                }}
              ></div>
            );
          })}
        </div>
      </div>
      
      {/* Floating icons around the center */}
      <FloatingIcon 
        icon={ChartBarIcon} 
        position={{top: '20%', left: '15%'}} 
        delay={0}
        color="blue"
      />
      <FloatingIcon 
        icon={UserGroupIcon} 
        position={{top: '20%', right: '15%'}} 
        delay={0.3}
        color="green"
      />
      <FloatingIcon 
        icon={BriefcaseIcon} 
        position={{bottom: '20%', left: '15%'}} 
        delay={0.6}
        color="purple"
      />
      <FloatingIcon 
        icon={CpuChipIcon} 
        position={{bottom: '20%', right: '15%'}} 
        delay={0.9}
        color="orange"
      />
      <FloatingIcon 
        icon={CloudIcon} 
        position={{top: '50%', left: '5%'}} 
        delay={1.2}
        color="indigo"
      />
      <FloatingIcon 
        icon={BoltIcon} 
        position={{top: '50%', right: '5%'}} 
        delay={1.5}
        color="yellow"
      />
      
      {/* Network connection lines */}
      <svg className="absolute inset-0 w-full h-full opacity-20">
        <defs>
          <linearGradient id="lineGradient" x1="0%" y1="0%" x2="100%" y2="100%">
            <stop offset="0%" stopColor="#3b82f6" stopOpacity="0.5" />
            <stop offset="100%" stopColor="#6366f1" stopOpacity="0" />
          </linearGradient>
        </defs>
        <line 
          x1="15%" 
          y1="20%" 
          x2="50%" 
          y2="50%" 
          stroke="url(#lineGradient)" 
          strokeWidth="1"
          className="animate-pulse"
        />
        <line 
          x1="85%" 
          y1="20%" 
          x2="50%" 
          y2="50%" 
          stroke="url(#lineGradient)" 
          strokeWidth="1"
          className="animate-pulse"
          style={{animationDelay: '0.5s'}}
        />
        <line 
          x1="15%" 
          y1="80%" 
          x2="50%" 
          y2="50%" 
          stroke="url(#lineGradient)" 
          strokeWidth="1"
          className="animate-pulse"
          style={{animationDelay: '1s'}}
        />
        <line 
          x1="85%" 
          y1="80%" 
          x2="50%" 
          y2="50%" 
          stroke="url(#lineGradient)" 
          strokeWidth="1"
          className="animate-pulse"
          style={{animationDelay: '1.5s'}}
        />
        <line 
          x1="5%" 
          y1="50%" 
          x2="50%" 
          y2="50%" 
          stroke="url(#lineGradient)" 
          strokeWidth="1"
          className="animate-pulse"
          style={{animationDelay: '0.3s'}}
        />
        <line 
          x1="95%" 
          y1="50%" 
          x2="50%" 
          y2="50%" 
          stroke="url(#lineGradient)" 
          strokeWidth="1"
          className="animate-pulse"
          style={{animationDelay: '0.7s'}}
        />
      </svg>
      
      {/* Floating particles */}
      {[...Array(20)].map((_, i) => {
        const top = Math.random() * 100;
        const left = Math.random() * 100;
        const duration = 3 + Math.random() * 2;
        const delay = Math.random() * 2;
        return (
          <div
            key={i}
            className="absolute w-1 h-1 bg-blue-400 rounded-full opacity-40 animate-float-particle"
            style={{
              top: `${top}%`,
              left: `${left}%`,
              animationDuration: `${duration}s`,
              animationDelay: `${delay}s`
            }}
          ></div>
        );
      })}
    </div>
  );
};

const FloatingIcon = ({ icon: Icon, position, delay, color }) => {
  const colorClasses = {
    blue: 'bg-blue-100 text-blue-600 border-blue-300',
    green: 'bg-green-100 text-green-600 border-green-300',
    purple: 'bg-purple-100 text-purple-600 border-purple-300',
    orange: 'bg-orange-100 text-orange-600 border-orange-300',
    indigo: 'bg-indigo-100 text-indigo-600 border-indigo-300',
    yellow: 'bg-yellow-100 text-yellow-600 border-yellow-300',
  };
  
  return (
    <div
      className={`absolute w-16 h-16 rounded-xl ${colorClasses[color]} border-2 flex items-center justify-center shadow-lg backdrop-blur-sm animate-float-icon`}
      style={{
        ...position,
        animationDuration: '4s',
        animationDelay: `${delay}s`
      }}
    >
      <Icon className="h-8 w-8" />
      <div className={`absolute inset-0 ${colorClasses[color].split(' ')[0]} rounded-xl blur-md opacity-50`}></div>
    </div>
  );
};

export default CRMBackground;

