import React from 'react';
import Modal from '../ui/Modal';
import { XMarkIcon, ShieldCheckIcon } from '@heroicons/react/24/outline';

const PrivacyPolicyModal = ({ isOpen, onClose }) => {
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
            <div className="w-10 h-10 bg-green-100 dark:bg-green-900/30 rounded-lg flex items-center justify-center">
              <ShieldCheckIcon className="w-6 h-6 text-green-600 dark:text-green-400" />
            </div>
            <div>
              <h2 className="text-xl font-bold text-gray-900 dark:text-white">
                Privacy Policy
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
              1. Information We Collect
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed mb-2">
              We collect information that you provide directly to us, including:
            </p>
            <ul className="list-disc list-inside text-gray-700 dark:text-gray-300 space-y-1 ml-4">
              <li>Account information (name, email, username, password)</li>
              <li>Contact information (phone numbers, addresses)</li>
              <li>Business information (company name, job title)</li>
              <li>Usage data (how you interact with our Service)</li>
              <li>Device information (IP address, browser type, operating system)</li>
            </ul>
          </section>

          <section className="mb-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-3">
              2. How We Use Your Information
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed mb-2">
              We use the information we collect to:
            </p>
            <ul className="list-disc list-inside text-gray-700 dark:text-gray-300 space-y-1 ml-4">
              <li>Provide, maintain, and improve our Service</li>
              <li>Process transactions and send related information</li>
              <li>Send technical notices, updates, and support messages</li>
              <li>Respond to your comments, questions, and requests</li>
              <li>Monitor and analyze trends, usage, and activities</li>
              <li>Detect, prevent, and address technical issues</li>
              <li>Personalize and improve your experience</li>
            </ul>
          </section>

          <section className="mb-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-3">
              3. Information Sharing and Disclosure
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed mb-2">
              We do not sell, trade, or rent your personal information. We may share your information only in the following circumstances:
            </p>
            <ul className="list-disc list-inside text-gray-700 dark:text-gray-300 space-y-1 ml-4">
              <li>With your consent or at your direction</li>
              <li>To comply with legal obligations or respond to legal requests</li>
              <li>To protect our rights, privacy, safety, or property</li>
              <li>In connection with a business transfer or merger</li>
              <li>With service providers who assist us in operating our Service</li>
            </ul>
          </section>

          <section className="mb-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-3">
              4. Data Security
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed">
              We implement appropriate technical and organizational security measures to protect your personal information. 
              However, no method of transmission over the Internet or electronic storage is 100% secure. While we strive to 
              use commercially acceptable means to protect your information, we cannot guarantee absolute security.
            </p>
          </section>

          <section className="mb-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-3">
              5. Data Retention
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed">
              We retain your personal information for as long as necessary to fulfill the purposes outlined in this Privacy Policy, 
              unless a longer retention period is required or permitted by law. When we no longer need your information, we will 
              securely delete or anonymize it.
            </p>
          </section>

          <section className="mb-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-3">
              6. Your Rights and Choices
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed mb-2">
              You have the right to:
            </p>
            <ul className="list-disc list-inside text-gray-700 dark:text-gray-300 space-y-1 ml-4">
              <li>Access and receive a copy of your personal information</li>
              <li>Rectify inaccurate or incomplete information</li>
              <li>Request deletion of your personal information</li>
              <li>Object to processing of your personal information</li>
              <li>Request restriction of processing</li>
              <li>Data portability (receive your data in a structured format)</li>
              <li>Withdraw consent at any time</li>
            </ul>
          </section>

          <section className="mb-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-3">
              7. Cookies and Tracking Technologies
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed">
              We use cookies and similar tracking technologies to track activity on our Service and hold certain information. 
              You can instruct your browser to refuse all cookies or to indicate when a cookie is being sent. However, if you 
              do not accept cookies, you may not be able to use some portions of our Service.
            </p>
          </section>

          <section className="mb-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-3">
              8. Third-Party Services
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed">
              Our Service may contain links to third-party websites or services that are not owned or controlled by us. 
              We have no control over, and assume no responsibility for, the privacy policies or practices of any third-party 
              sites or services. We encourage you to read the privacy policy of every site you visit.
            </p>
          </section>

          <section className="mb-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-3">
              9. Children's Privacy
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed">
              Our Service is not intended for children under the age of 13. We do not knowingly collect personal information 
              from children under 13. If you are a parent or guardian and believe your child has provided us with personal information, 
              please contact us immediately.
            </p>
          </section>

          <section className="mb-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-3">
              10. Changes to This Privacy Policy
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed">
              We may update our Privacy Policy from time to time. We will notify you of any changes by posting the new Privacy Policy 
              on this page and updating the "Last updated" date. You are advised to review this Privacy Policy periodically for any changes.
            </p>
          </section>

          <section className="mb-6">
            <h3 className="text-lg font-semibold text-gray-900 dark:text-white mb-3">
              11. Contact Us
            </h3>
            <p className="text-gray-700 dark:text-gray-300 leading-relaxed">
              If you have any questions about this Privacy Policy, please contact us at:
            </p>
            <div className="mt-2 p-3 bg-gray-50 dark:bg-gray-800 rounded-lg">
              <p className="text-gray-700 dark:text-gray-300">
                <strong>Email:</strong> privacy@offket.com<br />
                <strong>Support:</strong> support@offket.com<br />
                <strong>Address:</strong> [Your Company Address]
              </p>
            </div>
          </section>

          <div className="mt-8 pt-6 border-t border-gray-200 dark:border-gray-700">
            <p className="text-sm text-gray-500 dark:text-gray-400 text-center">
              By using Offket CRM, you acknowledge that you have read and understood this Privacy Policy.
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

export default PrivacyPolicyModal;

