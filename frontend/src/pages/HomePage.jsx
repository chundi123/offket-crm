import React, { useState } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import Modal from '../components/ui/Modal';
import AuthModal from '../components/auth/AuthModal';
import { 
  ChartBarIcon, 
  UserGroupIcon, 
  BriefcaseIcon, 
  CheckCircleIcon,
  ArrowRightIcon,
  Bars3Icon,
  XMarkIcon,
  StarIcon,
  ShieldCheckIcon,
  RocketLaunchIcon,
  BuildingOfficeIcon,
  UsersIcon,
  LightBulbIcon,
  PhoneIcon,
  EnvelopeIcon,
  GlobeAltIcon,
  BoltIcon,
  LockClosedIcon,
  CloudIcon,
  DevicePhoneMobileIcon,
  CpuChipIcon
} from '@heroicons/react/24/outline';

const HomePage = () => {
  const [showAuthModal, setShowAuthModal] = useState(false);
  const [authMode, setAuthMode] = useState('register'); // 'login' or 'register'
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const navigate = useNavigate();
  const location = useLocation();
  
  // Check for OAuth errors in URL params and redirect to login
  React.useEffect(() => {
    const urlParams = new URLSearchParams(window.location.search);
    const error = urlParams.get('error');
    const message = urlParams.get('message');
    
    if (error === 'oauth_error' && message) {
      // Redirect to login page with error message
      navigate(`/login?error=oauth_error&message=${encodeURIComponent(message)}`, { replace: true });
    }
  }, [navigate]);

  const handleGetStarted = () => {
    setAuthMode('register');
    setShowAuthModal(true);
  };

  const handleLogin = () => {
    setAuthMode('login');
    setShowAuthModal(true);
  };

  const handleCloseModal = () => {
    setShowAuthModal(false);
  };

  const features = [
    {
      name: 'Lead Management',
      description: 'Track and manage all your leads in one centralized platform with advanced filtering and sorting capabilities.',
      icon: UserGroupIcon,
      color: 'blue',
    },
    {
      name: 'Deal Pipeline',
      description: 'Visualize your sales pipeline and track deals from prospect to close with customizable stages.',
      icon: BriefcaseIcon,
      color: 'green',
    },
    {
      name: 'Task Automation',
      description: 'Automate repetitive tasks and set reminders to ensure nothing falls through the cracks.',
      icon: CheckCircleIcon,
      color: 'purple',
    },
    {
      name: 'Analytics & Reporting',
      description: 'Gain insights with real-time dashboards and customizable reports to drive data-driven decisions.',
      icon: ChartBarIcon,
      color: 'orange',
    },
    {
      name: 'AI-Powered Insights',
      description: 'Leverage artificial intelligence to predict customer behavior, optimize sales strategies, and automate decision-making.',
      icon: CpuChipIcon,
      color: 'blue',
    },
    {
      name: 'WhatsApp Integration',
      description: 'Connect with customers directly through WhatsApp Business API for seamless communication and support.',
      icon: DevicePhoneMobileIcon,
      color: 'green',
    },
    {
      name: 'Cloud-Based Security',
      description: 'Enterprise-grade security with encrypted data storage, role-based access control, and compliance standards.',
      icon: LockClosedIcon,
      color: 'purple',
    },
    {
      name: 'Real-Time Notifications',
      description: 'Stay updated with instant notifications for leads, deals, tasks, and important updates across all devices.',
      icon: BoltIcon,
      color: 'orange',
    },
  ];

  const benefits = [
    'Increase sales productivity by 30%',
    'Close deals 25% faster',
    'Improve customer satisfaction',
    'Real-time analytics and insights',
    'Mobile-friendly interface',
    '24/7 customer support',
  ];

  return (
    <div className="min-h-screen bg-white">
      {/* Navigation Bar */}
      <nav className="fixed top-0 left-0 right-0 z-50 bg-white/95 backdrop-blur-sm border-b border-gray-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between items-center h-16">
            {/* Logo */}
            <div className="flex items-center">
              <div className="flex-shrink-0 flex items-center">
                <div className="w-10 h-10 bg-gradient-to-br from-blue-600 to-indigo-600 rounded-lg flex items-center justify-center shadow-lg">
                  <span className="text-white font-bold text-xl">O</span>
                </div>
                <span className="ml-3 text-2xl font-bold text-gray-900">OffketCRM</span>
              </div>
            </div>

            {/* Desktop Navigation */}
            <div className="hidden md:flex items-center space-x-8">
              <a href="#features" className="text-gray-700 hover:text-blue-600 transition-colors">Features</a>
              <a href="#pricing" className="text-gray-700 hover:text-blue-600 transition-colors">Pricing</a>
              <a href="#about" className="text-gray-700 hover:text-blue-600 transition-colors">About</a>
              <Link
                to="/login"
                className="text-gray-700 hover:text-blue-600 transition-colors"
              >
                Sign In
              </Link>
              <button
                onClick={handleGetStarted}
                className="bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700 transition-colors font-medium shadow-md hover:shadow-lg transform hover:scale-105 transition-transform"
              >
                Get Started
              </button>
            </div>

            {/* Mobile menu button */}
            <div className="md:hidden">
              <button
                onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
                className="text-gray-700 hover:text-gray-900"
              >
                {mobileMenuOpen ? (
                  <XMarkIcon className="h-6 w-6" />
                ) : (
                  <Bars3Icon className="h-6 w-6" />
                )}
              </button>
            </div>
          </div>

          {/* Mobile menu */}
          {mobileMenuOpen && (
            <div className="md:hidden py-4 space-y-3 border-t border-gray-200">
              <a href="#features" className="block text-gray-700 hover:text-blue-600">Features</a>
              <a href="#pricing" className="block text-gray-700 hover:text-blue-600">Pricing</a>
              <a href="#about" className="block text-gray-700 hover:text-blue-600">About</a>
              <Link
                to="/login"
                onClick={() => setMobileMenuOpen(false)}
                className="block w-full text-left text-gray-700 hover:text-blue-600"
              >
                Sign In
              </Link>
              <button
                onClick={() => {
                  handleGetStarted();
                  setMobileMenuOpen(false);
                }}
                className="block w-full bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 text-center"
              >
                Get Started
              </button>
            </div>
          )}
        </div>
      </nav>

      {/* Hero Section */}
      <section className="pt-32 pb-20 px-4 sm:px-6 lg:px-8 bg-gradient-to-br from-blue-50 via-white to-indigo-50">
        <div className="max-w-7xl mx-auto">
          <div className="text-center">
            <h1 className="text-5xl md:text-6xl lg:text-7xl font-extrabold text-gray-900 leading-tight">
              Transform Your
              <br />
              <span className="text-transparent bg-clip-text bg-gradient-to-r from-blue-600 to-indigo-600">
                Customer Relationships
              </span>
            </h1>
            <p className="mt-6 text-xl md:text-2xl text-gray-600 max-w-3xl mx-auto">
              Powerful CRM solution designed to help businesses of all sizes manage leads, 
              close deals, and delight customers. Streamline your sales process and boost productivity.
            </p>
            <div className="mt-10 flex flex-col sm:flex-row gap-4 justify-center">
              <button
                onClick={handleGetStarted}
                className="inline-flex items-center justify-center px-8 py-4 border border-transparent text-base font-medium rounded-lg text-white bg-blue-600 hover:bg-blue-700 shadow-lg hover:shadow-xl transform hover:scale-105 transition-all duration-200"
              >
                Get Started Free
                <ArrowRightIcon className="ml-2 h-5 w-5" />
              </button>
              <Link
                to="/login"
                className="inline-flex items-center justify-center px-8 py-4 border-2 border-gray-300 text-base font-medium rounded-lg text-gray-700 bg-white hover:bg-gray-50 shadow-md hover:shadow-lg transition-all duration-200"
              >
                Sign In
              </Link>
            </div>
            <p className="mt-4 text-sm text-gray-500">
              No credit card required • 14-day free trial • Setup in 5 minutes
            </p>
          </div>
        </div>
      </section>

      {/* Features Section */}
      <section id="features" className="py-20 bg-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-16">
            <h2 className="text-4xl font-bold text-gray-900">
              Everything you need to grow your business
            </h2>
            <p className="mt-4 text-xl text-gray-600">
              OffketCRM provides all the tools you need to manage your customer relationships effectively.
            </p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-8">
            {features.map((feature, index) => {
              // Map color names to Tailwind classes
              const colorClasses = {
                blue: {
                  bg: 'bg-blue-100',
                  text: 'text-blue-600'
                },
                green: {
                  bg: 'bg-green-100',
                  text: 'text-green-600'
                },
                purple: {
                  bg: 'bg-purple-100',
                  text: 'text-purple-600'
                },
                orange: {
                  bg: 'bg-orange-100',
                  text: 'text-orange-600'
                }
              };
              
              const colors = colorClasses[feature.color] || colorClasses.blue;
              
              return (
              <div
                key={index}
                className="p-6 rounded-xl border border-gray-200 hover:border-blue-300 hover:shadow-lg transition-all duration-200 bg-white"
              >
                  <div className={`w-12 h-12 rounded-lg ${colors.bg} flex items-center justify-center mb-4`}>
                    <feature.icon className={`h-6 w-6 ${colors.text}`} />
                  </div>
                  <h3 className="text-xl font-semibold text-gray-900 mb-2">{feature.name}</h3>
                  <p className="text-gray-600">{feature.description}</p>
                </div>
              );
            })}
          </div>
          
        </div>
      </section>

      {/* Benefits Section */}
      <section className="py-20 bg-gradient-to-br from-gray-50 to-blue-50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-12 items-center">
            <div>
              <h2 className="text-4xl font-bold text-gray-900 mb-6">
                Why Choose OffketCRM?
              </h2>
              <p className="text-xl text-gray-600 mb-8">
                Join thousands of businesses that trust OffketCRM to manage their customer relationships.
              </p>
              <ul className="space-y-4">
                {benefits.map((benefit, index) => (
                  <li key={index} className="flex items-start">
                    <CheckCircleIcon className="h-6 w-6 text-green-500 mr-3 flex-shrink-0 mt-0.5" />
                    <span className="text-lg text-gray-700">{benefit}</span>
                  </li>
                ))}
              </ul>
            </div>
            <div className="bg-white rounded-2xl shadow-2xl p-8 border border-gray-200">
              {/* Dashboard Preview with Mock Elements */}
              <div className="aspect-video bg-gradient-to-br from-blue-50 to-indigo-50 rounded-lg p-6 relative overflow-hidden">
                {/* Mock Dashboard Header */}
                <div className="flex items-center justify-between mb-4">
                  <div className="flex items-center space-x-2">
                    <div className="w-8 h-8 bg-blue-600 rounded-lg"></div>
                    <div className="h-4 bg-gray-300 rounded w-24"></div>
                  </div>
                  <div className="h-4 bg-gray-200 rounded w-16"></div>
                </div>
                
                {/* Mock KPI Cards */}
                <div className="grid grid-cols-3 gap-2 mb-4">
                  <div className="bg-white rounded-lg p-2 shadow-sm">
                    <div className="h-2 bg-gray-200 rounded mb-1"></div>
                    <div className="h-3 bg-blue-600 rounded w-12"></div>
                  </div>
                  <div className="bg-white rounded-lg p-2 shadow-sm">
                    <div className="h-2 bg-gray-200 rounded mb-1"></div>
                    <div className="h-3 bg-green-600 rounded w-12"></div>
                  </div>
                  <div className="bg-white rounded-lg p-2 shadow-sm">
                    <div className="h-2 bg-gray-200 rounded mb-1"></div>
                    <div className="h-3 bg-purple-600 rounded w-12"></div>
                  </div>
                </div>
                
                {/* Mock Chart Area */}
                <div className="bg-white rounded-lg p-3 shadow-sm">
                  <div className="h-2 bg-gray-200 rounded mb-2 w-20"></div>
                  <div className="flex items-end justify-between h-16 space-x-1">
                    <div className="flex-1 bg-blue-400 rounded-t" style={{height: '60%'}}></div>
                    <div className="flex-1 bg-blue-500 rounded-t" style={{height: '80%'}}></div>
                    <div className="flex-1 bg-blue-400 rounded-t" style={{height: '45%'}}></div>
                    <div className="flex-1 bg-blue-600 rounded-t" style={{height: '90%'}}></div>
                    <div className="flex-1 bg-blue-500 rounded-t" style={{height: '70%'}}></div>
                    <div className="flex-1 bg-blue-400 rounded-t" style={{height: '55%'}}></div>
                    <div className="flex-1 bg-blue-600 rounded-t" style={{height: '85%'}}></div>
                  </div>
                </div>
                
                {/* Overlay Text */}
                <div className="absolute inset-0 flex items-center justify-center bg-black/5 rounded-lg">
                  <div className="text-center">
                    <ChartBarIcon className="h-12 w-12 text-blue-600 mx-auto mb-2 opacity-50" />
                    <span className="text-gray-600 text-sm font-medium">Interactive Dashboard</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Pricing Section */}
      <section id="pricing" className="py-20 bg-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-16">
            <h2 className="text-4xl font-bold text-gray-900 mb-4">
              Simple, Transparent Pricing
            </h2>
            <p className="text-xl text-gray-600 max-w-2xl mx-auto">
              Choose the perfect plan for your business. All plans include a 14-day free trial with no credit card required.
            </p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-8 max-w-6xl mx-auto">
            {/* Starter Plan */}
            <div className="bg-white rounded-2xl border-2 border-gray-200 p-8 hover:border-blue-300 hover:shadow-xl transition-all duration-200">
              <div className="text-center">
                <h3 className="text-2xl font-bold text-gray-900 mb-2">Starter</h3>
                <p className="text-gray-600 mb-6">Perfect for small teams</p>
                <div className="mb-6">
                  <span className="text-5xl font-extrabold text-gray-900">$29</span>
                  <span className="text-gray-600">/month</span>
                </div>
                <button
                  onClick={handleGetStarted}
                  className="w-full bg-gray-100 text-gray-900 px-6 py-3 rounded-lg hover:bg-gray-200 transition-colors font-medium mb-8"
                >
                  Start Free Trial
                </button>
                <ul className="space-y-4 text-left">
                  <li className="flex items-start">
                    <CheckCircleIcon className="h-5 w-5 text-green-500 mr-3 flex-shrink-0 mt-0.5" />
                    <span className="text-gray-700">Up to 5 users</span>
                  </li>
                  <li className="flex items-start">
                    <CheckCircleIcon className="h-5 w-5 text-green-500 mr-3 flex-shrink-0 mt-0.5" />
                    <span className="text-gray-700">Lead management</span>
                  </li>
                  <li className="flex items-start">
                    <CheckCircleIcon className="h-5 w-5 text-green-500 mr-3 flex-shrink-0 mt-0.5" />
                    <span className="text-gray-700">Deal pipeline</span>
                  </li>
                  <li className="flex items-start">
                    <CheckCircleIcon className="h-5 w-5 text-green-500 mr-3 flex-shrink-0 mt-0.5" />
                    <span className="text-gray-700">Basic reporting</span>
                  </li>
                  <li className="flex items-start">
                    <CheckCircleIcon className="h-5 w-5 text-green-500 mr-3 flex-shrink-0 mt-0.5" />
                    <span className="text-gray-700">Email support</span>
                  </li>
                </ul>
              </div>
            </div>

            {/* Professional Plan - Featured */}
            <div className="bg-gradient-to-br from-blue-600 to-indigo-700 rounded-2xl border-2 border-blue-600 p-8 hover:shadow-2xl transition-all duration-200 transform scale-105 relative">
              <div className="absolute -top-4 left-1/2 transform -translate-x-1/2">
                <span className="bg-yellow-400 text-yellow-900 px-4 py-1 rounded-full text-sm font-semibold">
                  Most Popular
                </span>
              </div>
              <div className="text-center">
                <h3 className="text-2xl font-bold text-white mb-2">Professional</h3>
                <p className="text-blue-100 mb-6">For growing businesses</p>
                <div className="mb-6">
                  <span className="text-5xl font-extrabold text-white">$79</span>
                  <span className="text-blue-100">/month</span>
                </div>
                <button
                  onClick={handleGetStarted}
                  className="w-full bg-white text-blue-600 px-6 py-3 rounded-lg hover:bg-gray-50 transition-colors font-medium mb-8 shadow-lg"
                >
                  Start Free Trial
                </button>
                <ul className="space-y-4 text-left">
                  <li className="flex items-start">
                    <CheckCircleIcon className="h-5 w-5 text-green-300 mr-3 flex-shrink-0 mt-0.5" />
                    <span className="text-white">Up to 25 users</span>
                  </li>
                  <li className="flex items-start">
                    <CheckCircleIcon className="h-5 w-5 text-green-300 mr-3 flex-shrink-0 mt-0.5" />
                    <span className="text-white">Everything in Starter</span>
                  </li>
                  <li className="flex items-start">
                    <CheckCircleIcon className="h-5 w-5 text-green-300 mr-3 flex-shrink-0 mt-0.5" />
                    <span className="text-white">Advanced analytics</span>
                  </li>
                  <li className="flex items-start">
                    <CheckCircleIcon className="h-5 w-5 text-green-300 mr-3 flex-shrink-0 mt-0.5" />
                    <span className="text-white">Task automation</span>
                  </li>
                  <li className="flex items-start">
                    <CheckCircleIcon className="h-5 w-5 text-green-300 mr-3 flex-shrink-0 mt-0.5" />
                    <span className="text-white">Custom reports</span>
                  </li>
                  <li className="flex items-start">
                    <CheckCircleIcon className="h-5 w-5 text-green-300 mr-3 flex-shrink-0 mt-0.5" />
                    <span className="text-white">Priority support</span>
                  </li>
                </ul>
              </div>
            </div>

            {/* Enterprise Plan */}
            <div className="bg-white rounded-2xl border-2 border-gray-200 p-8 hover:border-blue-300 hover:shadow-xl transition-all duration-200">
              <div className="text-center">
                <h3 className="text-2xl font-bold text-gray-900 mb-2">Enterprise</h3>
                <p className="text-gray-600 mb-6">For large organizations</p>
                <div className="mb-6">
                  <span className="text-5xl font-extrabold text-gray-900">Custom</span>
                </div>
                <button
                  onClick={handleGetStarted}
                  className="w-full bg-gray-100 text-gray-900 px-6 py-3 rounded-lg hover:bg-gray-200 transition-colors font-medium mb-8"
                >
                  Contact Sales
                </button>
                <ul className="space-y-4 text-left">
                  <li className="flex items-start">
                    <CheckCircleIcon className="h-5 w-5 text-green-500 mr-3 flex-shrink-0 mt-0.5" />
                    <span className="text-gray-700">Unlimited users</span>
                  </li>
                  <li className="flex items-start">
                    <CheckCircleIcon className="h-5 w-5 text-green-500 mr-3 flex-shrink-0 mt-0.5" />
                    <span className="text-gray-700">Everything in Professional</span>
                  </li>
                  <li className="flex items-start">
                    <CheckCircleIcon className="h-5 w-5 text-green-500 mr-3 flex-shrink-0 mt-0.5" />
                    <span className="text-gray-700">AI-powered insights</span>
                  </li>
                  <li className="flex items-start">
                    <CheckCircleIcon className="h-5 w-5 text-green-500 mr-3 flex-shrink-0 mt-0.5" />
                    <span className="text-gray-700">Custom integrations</span>
                  </li>
                  <li className="flex items-start">
                    <CheckCircleIcon className="h-5 w-5 text-green-500 mr-3 flex-shrink-0 mt-0.5" />
                    <span className="text-gray-700">Dedicated account manager</span>
                  </li>
                  <li className="flex items-start">
                    <CheckCircleIcon className="h-5 w-5 text-green-500 mr-3 flex-shrink-0 mt-0.5" />
                    <span className="text-gray-700">24/7 phone support</span>
                  </li>
                </ul>
              </div>
            </div>
          </div>

          <div className="mt-12 text-center">
            <p className="text-gray-600">
              All plans include: 14-day free trial • No credit card required • Cancel anytime
            </p>
          </div>
        </div>
      </section>

      {/* About Section */}
      <section id="about" className="py-20 bg-gradient-to-br from-gray-50 to-blue-50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-16">
            <h2 className="text-4xl font-bold text-gray-900 mb-4">
              About OffketCRM
            </h2>
            <p className="text-xl text-gray-600 max-w-3xl mx-auto">
              We're on a mission to help businesses build stronger customer relationships and drive sustainable growth.
            </p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8 mb-16">
            {/* Mission */}
            <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
              <div className="w-12 h-12 rounded-lg bg-blue-100 flex items-center justify-center mb-4">
                <RocketLaunchIcon className="h-6 w-6 text-blue-600" />
              </div>
              <h3 className="text-xl font-semibold text-gray-900 mb-3">Our Mission</h3>
              <p className="text-gray-600">
                To empower businesses of all sizes with powerful, intuitive CRM tools that help them build lasting customer relationships and achieve their growth goals.
              </p>
            </div>

            {/* Vision */}
            <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
              <div className="w-12 h-12 rounded-lg bg-indigo-100 flex items-center justify-center mb-4">
                <LightBulbIcon className="h-6 w-6 text-indigo-600" />
              </div>
              <h3 className="text-xl font-semibold text-gray-900 mb-3">Our Vision</h3>
              <p className="text-gray-600">
                To become the most trusted CRM platform globally, recognized for innovation, reliability, and exceptional customer success.
              </p>
            </div>

            {/* Values */}
            <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
              <div className="w-12 h-12 rounded-lg bg-green-100 flex items-center justify-center mb-4">
                <ShieldCheckIcon className="h-6 w-6 text-green-600" />
              </div>
              <h3 className="text-xl font-semibold text-gray-900 mb-3">Our Values</h3>
              <p className="text-gray-600">
                Customer-first approach, innovation, transparency, and integrity guide everything we do. We believe in building products that truly make a difference.
              </p>
            </div>
          </div>


          {/* Developed By Section */}
          <div className="mt-16 bg-gradient-to-r from-blue-600 to-indigo-700 rounded-2xl p-8 text-white">
            <div className="text-center mb-8">
              <h3 className="text-3xl font-bold mb-4">Developed by Offket IT Solutions</h3>
              <p className="text-lg text-blue-100 max-w-2xl mx-auto mb-6">
                This enterprise-grade CRM solution is crafted by Offket IT Solutions, a leading technology company specializing in digital transformation and innovative software solutions.
              </p>
              <a 
                href="https://www.offkettech.com/" 
                target="_blank" 
                rel="noopener noreferrer"
                className="inline-flex items-center justify-center px-6 py-3 border-2 border-white text-base font-medium rounded-lg text-blue-600 bg-white hover:bg-gray-50 transition-all duration-200 shadow-lg hover:shadow-xl transform hover:scale-105"
              >
                <GlobeAltIcon className="h-5 w-5 mr-2" />
                Visit Offket IT Solutions
                <ArrowRightIcon className="ml-2 h-5 w-5" />
              </a>
            </div>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mt-8">
              <div className="bg-white/10 backdrop-blur-sm rounded-lg p-4 text-center">
                <BuildingOfficeIcon className="h-8 w-8 mx-auto mb-2" />
                <h4 className="font-semibold mb-1">Custom Development</h4>
                <p className="text-sm text-blue-100">Tailored solutions for your business needs</p>
              </div>
              <div className="bg-white/10 backdrop-blur-sm rounded-lg p-4 text-center">
                <CpuChipIcon className="h-8 w-8 mx-auto mb-2" />
                <h4 className="font-semibold mb-1">AI & ML Solutions</h4>
                <p className="text-sm text-blue-100">Intelligent automation and insights</p>
              </div>
              <div className="bg-white/10 backdrop-blur-sm rounded-lg p-4 text-center">
                <CloudIcon className="h-8 w-8 mx-auto mb-2" />
                <h4 className="font-semibold mb-1">Cloud Services</h4>
                <p className="text-sm text-blue-100">Scalable and secure infrastructure</p>
              </div>
            </div>
          </div>

          {/* Team Section */}
          <div className="mt-16">
            <div className="text-center mb-12">
              <h3 className="text-3xl font-bold text-gray-900 mb-4">Built by Experts, For Experts</h3>
              <p className="text-lg text-gray-600 max-w-2xl mx-auto">
                Our team combines decades of experience in CRM, sales automation, and customer success to deliver a platform that truly understands your needs.
              </p>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
              <div className="bg-white rounded-lg p-6 border border-gray-200 text-center">
                <BuildingOfficeIcon className="h-12 w-12 text-blue-600 mx-auto mb-4" />
                <h4 className="font-semibold text-gray-900 mb-2">Enterprise-Grade</h4>
                <p className="text-gray-600 text-sm">
                  Built with security and scalability at its core, trusted by businesses worldwide.
                </p>
              </div>
              <div className="bg-white rounded-lg p-6 border border-gray-200 text-center">
                <UsersIcon className="h-12 w-12 text-blue-600 mx-auto mb-4" />
                <h4 className="font-semibold text-gray-900 mb-2">User-Centric Design</h4>
                <p className="text-gray-600 text-sm">
                  Intuitive interface designed based on feedback from thousands of users.
                </p>
              </div>
              <div className="bg-white rounded-lg p-6 border border-gray-200 text-center">
                <StarIcon className="h-12 w-12 text-blue-600 mx-auto mb-4" />
                <h4 className="font-semibold text-gray-900 mb-2">Continuous Innovation</h4>
                <p className="text-gray-600 text-sm">
                  Regular updates and new features based on industry trends and user needs.
                </p>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Stats Section */}
      <section className="py-16 bg-white border-y border-gray-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="grid grid-cols-2 md:grid-cols-4 gap-8">
            <div className="text-center">
              <div className="text-4xl md:text-5xl font-extrabold text-blue-600 mb-2">10K+</div>
              <div className="text-gray-600 font-medium">Active Users</div>
            </div>
            <div className="text-center">
              <div className="text-4xl md:text-5xl font-extrabold text-green-600 mb-2">500+</div>
              <div className="text-gray-600 font-medium">Companies</div>
            </div>
            <div className="text-center">
              <div className="text-4xl md:text-5xl font-extrabold text-purple-600 mb-2">99.9%</div>
              <div className="text-gray-600 font-medium">Uptime</div>
            </div>
            <div className="text-center">
              <div className="text-4xl md:text-5xl font-extrabold text-orange-600 mb-2">24/7</div>
              <div className="text-gray-600 font-medium">Support</div>
            </div>
          </div>
        </div>
      </section>

      {/* Technology Stack Section */}
      <section className="py-20 bg-gradient-to-br from-gray-50 to-blue-50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-12">
            <h2 className="text-4xl font-bold text-gray-900 mb-4">
              Built with Modern Technology
            </h2>
            <p className="text-xl text-gray-600 max-w-2xl mx-auto">
              Powered by cutting-edge technologies for performance, security, and scalability.
            </p>
          </div>
          
          <div className="grid grid-cols-2 md:grid-cols-4 lg:grid-cols-6 gap-6">
            {[
              { name: 'Spring Boot', icon: RocketLaunchIcon, color: 'green' },
              { name: 'React', icon: BoltIcon, color: 'blue' },
              { name: 'MySQL', icon: BuildingOfficeIcon, color: 'orange' },
              { name: 'Cloud', icon: CloudIcon, color: 'purple' },
              { name: 'AI/ML', icon: CpuChipIcon, color: 'indigo' },
              { name: 'Security', icon: LockClosedIcon, color: 'red' },
            ].map((tech, index) => {
              const colorClasses = {
                green: 'bg-green-100 text-green-600',
                blue: 'bg-blue-100 text-blue-600',
                orange: 'bg-orange-100 text-orange-600',
                purple: 'bg-purple-100 text-purple-600',
                indigo: 'bg-indigo-100 text-indigo-600',
                red: 'bg-red-100 text-red-600',
              };
              
              return (
                <div key={index} className="bg-white rounded-xl p-6 border border-gray-200 hover:shadow-lg transition-all text-center">
                  <div className={`w-12 h-12 rounded-lg ${colorClasses[tech.color]} flex items-center justify-center mx-auto mb-3`}>
                    <tech.icon className="h-6 w-6" />
                  </div>
                  <div className="text-sm font-semibold text-gray-900">{tech.name}</div>
                </div>
              );
            })}
          </div>
        </div>
      </section>

      {/* Testimonials Section */}
      <section className="py-20 bg-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-16">
            <h2 className="text-4xl font-bold text-gray-900 mb-4">
              What Our Customers Say
            </h2>
            <p className="text-xl text-gray-600 max-w-2xl mx-auto">
              Join thousands of satisfied customers who trust OffketCRM to grow their business.
            </p>
          </div>
          
          <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
            {[
              {
                name: 'Sarah Johnson',
                role: 'Sales Director',
                company: 'TechCorp Inc.',
                content: 'OffketCRM has transformed our sales process. We\'ve seen a 40% increase in deal closures since implementing it.',
                rating: 5
              },
              {
                name: 'Michael Chen',
                role: 'CEO',
                company: 'StartupXYZ',
                content: 'The best CRM investment we\'ve made. Intuitive, powerful, and the support team is exceptional.',
                rating: 5
              },
              {
                name: 'Emily Rodriguez',
                role: 'Support Manager',
                company: 'ServicePro',
                content: 'Our customer satisfaction scores improved dramatically. The automation features save us hours every day.',
                rating: 5
              }
            ].map((testimonial, index) => (
              <div key={index} className="bg-gradient-to-br from-gray-50 to-blue-50 rounded-2xl p-6 border border-gray-200 hover:shadow-xl transition-all">
                <div className="flex items-center mb-4">
                  {[...Array(testimonial.rating)].map((_, i) => (
                    <StarIcon key={i} className="h-5 w-5 text-yellow-400 fill-yellow-400" />
                  ))}
                </div>
                <p className="text-gray-700 mb-6 italic">"{testimonial.content}"</p>
                <div className="flex items-center">
                  <div className="w-12 h-12 bg-gradient-to-br from-blue-600 to-indigo-600 rounded-full flex items-center justify-center text-white font-bold">
                    {testimonial.name.charAt(0)}
                  </div>
                  <div className="ml-4">
                    <div className="font-semibold text-gray-900">{testimonial.name}</div>
                    <div className="text-sm text-gray-600">{testimonial.role}, {testimonial.company}</div>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* CTA Section */}
      <section className="py-20 bg-gradient-to-r from-blue-600 to-indigo-700">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 text-center">
          <h2 className="text-4xl font-bold text-white mb-4">
            Ready to get started?
          </h2>
          <p className="text-xl text-blue-100 mb-8">
            Start your free trial today. No credit card required.
          </p>
          <button
            onClick={handleGetStarted}
            className="inline-flex items-center justify-center px-8 py-4 border border-transparent text-base font-medium rounded-lg text-blue-600 bg-white hover:bg-gray-50 shadow-lg hover:shadow-xl transform hover:scale-105 transition-all duration-200"
          >
            Get Started Free
            <ArrowRightIcon className="ml-2 h-5 w-5" />
          </button>
        </div>
      </section>

      {/* Footer */}
      <footer className="bg-gray-900 text-gray-300 py-12">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="grid grid-cols-2 md:grid-cols-4 gap-8">
            <div className="col-span-2">
              <div className="flex items-center mb-4">
                <div className="w-10 h-10 bg-gradient-to-br from-blue-600 to-indigo-600 rounded-lg flex items-center justify-center">
                  <span className="text-white font-bold text-xl">O</span>
                </div>
                <span className="ml-3 text-xl font-bold text-white">OffketCRM</span>
              </div>
              <p className="text-gray-400">
                Powerful CRM solution for businesses of all sizes. Manage leads, close deals, and delight customers.
              </p>
            </div>
            <div>
              <h4 className="text-white font-semibold mb-4">Product</h4>
              <ul className="space-y-2">
                <li><a href="#features" className="hover:text-white">Features</a></li>
                <li><a href="#pricing" className="hover:text-white">Pricing</a></li>
                <li><a href="#" className="hover:text-white">Demo</a></li>
              </ul>
            </div>
            <div>
              <h4 className="text-white font-semibold mb-4">Company</h4>
              <ul className="space-y-2">
                <li><a href="#about" className="hover:text-white">About</a></li>
                <li><a href="#pricing" className="hover:text-white">Pricing</a></li>
                <li><a href="#" className="hover:text-white">Contact</a></li>
                <li><a href="#" className="hover:text-white">Support</a></li>
              </ul>
            </div>
          </div>
          <div className="mt-8 pt-8 border-t border-gray-800">
            <div className="flex flex-col md:flex-row justify-between items-center space-y-4 md:space-y-0">
            <p className="text-gray-400">&copy; 2025 OffketCRM. All rights reserved.</p>
              <div className="flex items-center space-x-2 text-gray-400">
                <span className="text-sm">Developed by</span>
                <a 
                  href="https://www.offkettech.com/" 
                  target="_blank" 
                  rel="noopener noreferrer"
                  className="text-blue-400 hover:text-blue-300 transition-colors font-semibold flex items-center space-x-1"
                >
                  <GlobeAltIcon className="h-4 w-4" />
                  <span>Offket IT Solutions</span>
                </a>
              </div>
            </div>
          </div>
        </div>
      </footer>

      {/* Auth Modal */}
      <Modal
        isOpen={showAuthModal}
        onClose={handleCloseModal}
        title={authMode === 'login' ? 'Sign In to Your Account' : 'Create Your Account - Select Your Role'}
        size="lg"
      >
        <AuthModal
          mode={authMode}
          onClose={handleCloseModal}
          onSwitchMode={() => setAuthMode(authMode === 'login' ? 'register' : 'login')}
        />
      </Modal>
    </div>
  );
};

export default HomePage;
