import React from 'react';

const ComponentStories = () => {
  return (
    <div className="max-w-4xl mx-auto p-6">
      <h1 className="text-3xl font-bold text-gray-900 dark:text-white mb-6">UI Component Stories</h1>
      
      <div className="space-y-8">
        <section>
          <h2 className="text-2xl font-semibold text-gray-800 dark:text-gray-200 mb-4">Overview</h2>
          <p className="text-gray-600 dark:text-gray-400 mb-4">
            This library provides a collection of reusable UI components designed for the CRM application. 
            All components are built with React and Tailwind CSS, featuring dark mode support and accessibility.
          </p>
        </section>

        <section>
          <h2 className="text-2xl font-semibold text-gray-800 dark:text-gray-200 mb-4">Design Principles</h2>
          <ul className="list-disc list-inside space-y-2 text-gray-600 dark:text-gray-400">
            <li>Consistent design language across all components</li>
            <li>Dark mode support with seamless transition</li>
            <li>Accessibility-first approach with proper ARIA attributes</li>
            <li>Responsive design for all screen sizes</li>
            <li>TypeScript support for better developer experience</li>
            <li>Minimal dependencies for lightweight bundle</li>
          </ul>
        </section>

        <section>
          <h2 className="text-2xl font-semibold text-gray-800 dark:text-gray-200 mb-4">Component Guidelines</h2>
          
          <div className="space-y-6">
            <div className="border border-gray-200 dark:border-gray-700 rounded-lg p-4">
              <h3 className="text-xl font-medium text-gray-800 dark:text-gray-200 mb-2">Colors</h3>
              <p className="text-gray-600 dark:text-gray-400 mb-3">
                Components use a consistent color palette that adapts to both light and dark modes:
              </p>
              <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                <div className="flex items-center space-x-2">
                  <div className="w-4 h-4 rounded-full bg-blue-600"></div>
                  <span className="text-sm text-gray-600 dark:text-gray-400">Primary (Blue)</span>
                </div>
                <div className="flex items-center space-x-2">
                  <div className="w-4 h-4 rounded-full bg-green-600"></div>
                  <span className="text-sm text-gray-600 dark:text-gray-400">Success (Green)</span>
                </div>
                <div className="flex items-center space-x-2">
                  <div className="w-4 h-4 rounded-full bg-red-600"></div>
                  <span className="text-sm text-gray-600 dark:text-gray-400">Danger (Red)</span>
                </div>
                <div className="flex items-center space-x-2">
                  <div className="w-4 h-4 rounded-full bg-yellow-500"></div>
                  <span className="text-sm text-gray-600 dark:text-gray-400">Warning (Yellow)</span>
                </div>
              </div>
            </div>

            <div className="border border-gray-200 dark:border-gray-700 rounded-lg p-4">
              <h3 className="text-xl font-medium text-gray-800 dark:text-gray-200 mb-2">Spacing</h3>
              <p className="text-gray-600 dark:text-gray-400 mb-3">
                Components follow a consistent spacing system based on 4px increments:
              </p>
              <div className="flex items-center space-x-4">
                <div className="text-center">
                  <div className="w-4 h-4 bg-gray-300 dark:bg-gray-600 mx-auto"></div>
                  <span className="text-xs text-gray-500 mt-1">4px</span>
                </div>
                <div className="text-center">
                  <div className="w-8 h-4 bg-gray-300 dark:bg-gray-600 mx-auto"></div>
                  <span className="text-xs text-gray-500 mt-1">8px</span>
                </div>
                <div className="text-center">
                  <div className="w-12 h-4 bg-gray-300 dark:bg-gray-600 mx-auto"></div>
                  <span className="text-xs text-gray-500 mt-1">12px</span>
                </div>
                <div className="text-center">
                  <div className="w-16 h-4 bg-gray-300 dark:bg-gray-600 mx-auto"></div>
                  <span className="text-xs text-gray-500 mt-1">16px</span>
                </div>
              </div>
            </div>

            <div className="border border-gray-200 dark:border-gray-700 rounded-lg p-4">
              <h3 className="text-xl font-medium text-gray-800 dark:text-gray-200 mb-2">Typography</h3>
              <p className="text-gray-600 dark:text-gray-400 mb-3">
                Components use a consistent typography scale:
              </p>
              <div className="space-y-2">
                <div className="flex items-baseline">
                  <span className="w-20 text-sm text-gray-500">Heading 1</span>
                  <span className="text-3xl font-bold">Example</span>
                </div>
                <div className="flex items-baseline">
                  <span className="w-20 text-sm text-gray-500">Heading 2</span>
                  <span className="text-2xl font-semibold">Example</span>
                </div>
                <div className="flex items-baseline">
                  <span className="w-20 text-sm text-gray-500">Body</span>
                  <span className="text-base">Example</span>
                </div>
                <div className="flex items-baseline">
                  <span className="w-20 text-sm text-gray-500">Small</span>
                  <span className="text-sm">Example</span>
                </div>
              </div>
            </div>
          </div>
        </section>

        <section>
          <h2 className="text-2xl font-semibold text-gray-800 dark:text-gray-200 mb-4">Usage Examples</h2>
          <pre className="bg-gray-100 dark:bg-gray-800 p-4 rounded-lg overflow-x-auto text-sm">
            {`// Import individual components
import Button from './components/ui/Button';
import Modal from './components/ui/Modal';

// Or import all at once
import { Button, Modal } from './components/ui';`}
          </pre>
        </section>

        <section>
          <h2 className="text-2xl font-semibold text-gray-800 dark:text-gray-200 mb-4">Best Practices</h2>
          <ul className="list-disc list-inside space-y-2 text-gray-600 dark:text-gray-400">
            <li>Always provide meaningful labels for accessibility</li>
            <li>Use appropriate semantic HTML elements</li>
            <li>Test components in both light and dark modes</li>
            <li>Ensure proper keyboard navigation support</li>
            <li>Follow consistent naming conventions</li>
            <li>Document component props and usage</li>
          </ul>
        </section>
      </div>
    </div>
  );
};

export default ComponentStories;