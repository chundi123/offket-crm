import React from 'react';
import Modal from '../ui/Modal';
import { XMarkIcon, DocumentTextIcon } from '@heroicons/react/24/outline';

const TermsAndConditionsModal = ({ isOpen, onClose }) => {
  return (
    <Modal
      isOpen={isOpen}
      onClose={onClose}
      title=""
      size="lg"
    >
      <div className="max-h-[70vh] overflow-y-auto">
        {/* Header */}
        <div className="flex items-center justify-between mb-6 pb-4 border-b border-gray-200 dark:border-gray-700">
          <div className="flex items-center space-x-3">
            <div className="w-10 h-10 bg-blue-100 dark:bg-blue-900/30 rounded-lg flex items-center justify-center">
              <DocumentTextIcon className="w-6 h-6 text-blue-600 dark:text-blue-400" />
            </div>
            <div>
              <h2 className="text-xl font-bold text-gray-900 dark:text-white">
                Terms and Conditions
              </h2>
              <p className="text-sm text-gray-500 dark:text-gray-400">
                Last updated: {new Date().toLocaleDateString('en-US', { year: 'numeric', month: 'long', day: 'numeric' })}
              </p>
            </div>
          </div>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-gray-600 dark:hover:text-gray-300"
          >
            <XMarkIcon className="w-6 h-6" />
          </button>
        </div>

        {/* Content */}
        <div className="prose prose-sm dark:prose-invert max-w-none">
          <section className="mb-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-3">
              1. Acceptance of Terms
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed">
              By accessing and using Offket CRM ("the Service"), you accept and agree to be bound by the terms and provision of this agreement. 
              If you do not agree to abide by the above, please do not use this service.
            </p>
          </section>

          <section className="mb-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-3">
              2. Use License
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed mb-2">
              Permission is granted to temporarily use Offket CRM for personal or commercial business purposes. This is the grant of a license, not a transfer of title, and under this license you may not:
            </p>
            <ul className="list-disc list-inside text-gray-700 dark:text-gray-300 space-y-1 ml-4">
              <li>Modify or copy the materials</li>
              <li>Use the materials for any commercial purpose or for any public display</li>
              <li>Attempt to reverse engineer any software contained in the Service</li>
              <li>Remove any copyright or other proprietary notations from the materials</li>
              <li>Transfer the materials to another person or "mirror" the materials on any other server</li>
            </ul>
          </section>

          <section className="mb-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-3">
              3. Account Registration and Security
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed mb-2">
              To use certain features of the Service, you must register for an account. You agree to:
            </p>
            <ul className="list-disc list-inside text-gray-700 dark:text-gray-300 space-y-1 ml-4">
              <li>Provide accurate, current, and complete information during registration</li>
              <li>Maintain and promptly update your account information</li>
              <li>Maintain the security of your password and identification</li>
              <li>Accept all responsibility for activities that occur under your account</li>
              <li>Notify us immediately of any unauthorized use of your account</li>
            </ul>
          </section>

          <section className="mb-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-3">
              4. User Responsibilities
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed mb-2">
              You are responsible for:
            </p>
            <ul className="list-disc list-inside text-gray-700 dark:text-gray-300 space-y-1 ml-4">
              <li>All content and data you upload or store in the Service</li>
              <li>Ensuring compliance with all applicable laws and regulations</li>
              <li>Not using the Service for any illegal or unauthorized purpose</li>
              <li>Not interfering with or disrupting the Service or servers</li>
              <li>Not transmitting any viruses, worms, or malicious code</li>
            </ul>
          </section>

          <section className="mb-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-3">
              5. Data Privacy and Protection
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed">
              We are committed to protecting your privacy. Your use of the Service is also governed by our Privacy Policy. 
              We implement industry-standard security measures to protect your data, but you acknowledge that no method of 
              transmission over the Internet is 100% secure.
            </p>
          </section>

          <section className="mb-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-3">
              6. Intellectual Property
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed">
              The Service and its original content, features, and functionality are owned by Offket CRM and are protected by 
              international copyright, trademark, patent, trade secret, and other intellectual property laws. You may not use 
              our trademarks, logos, or other proprietary information without our prior written consent.
            </p>
          </section>

          <section className="mb-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-3">
              7. Service Availability
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed">
              We strive to provide continuous access to the Service, but we do not guarantee uninterrupted or error-free operation. 
              We reserve the right to modify, suspend, or discontinue any part of the Service at any time with or without notice. 
              We are not liable for any loss or damage resulting from such actions.
            </p>
          </section>

          <section className="mb-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-3">
              8. Limitation of Liability
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed">
              In no event shall Offket CRM, its directors, employees, partners, agents, suppliers, or affiliates be liable for 
              any indirect, incidental, special, consequential, or punitive damages, including without limitation, loss of profits, 
              data, use, goodwill, or other intangible losses, resulting from your use of the Service.
            </p>
          </section>

          <section className="mb-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-3">
              9. Termination
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed">
              We may terminate or suspend your account and access to the Service immediately, without prior notice or liability, 
              for any reason, including if you breach the Terms. Upon termination, your right to use the Service will immediately cease.
            </p>
          </section>

          <section className="mb-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-3">
              10. Changes to Terms
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed">
              We reserve the right to modify or replace these Terms at any time. If a revision is material, we will provide at least 
              30 days notice prior to any new terms taking effect. What constitutes a material change will be determined at our sole discretion.
            </p>
          </section>

          <section className="mb-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-3">
              11. Contact Information
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed">
              If you have any questions about these Terms, please contact us at:
            </p>
            <div className="mt-2 p-3 bg-gray-50 dark:bg-gray-800 rounded-lg">
              <p className="text-gray-700 dark:text-gray-300">
                <strong>Email:</strong> legal@offket.com<br />
                <strong>Support:</strong> support@offket.com
              </p>
            </div>
          </section>

          <div className="mt-8 pt-6 border-t border-gray-200 dark:border-gray-700">
            <p className="text-sm text-gray-500 dark:text-gray-400 text-center">
              By using Offket CRM, you acknowledge that you have read, understood, and agree to be bound by these Terms and Conditions.
            </p>
          </div>
        </div>

        {/* Footer */}
        <div className="mt-6 pt-4 border-t border-gray-200 dark:border-gray-700 flex justify-end">
          <button
            onClick={onClose}
            className="px-6 py-2.5 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors font-medium"
          >
            I Understand
          </button>
        </div>
      </div>
    </Modal>
  );
};

export default TermsAndConditionsModal;

