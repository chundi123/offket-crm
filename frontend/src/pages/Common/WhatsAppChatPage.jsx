import React, { useState, useEffect } from 'react';
import Layout from '../../components/layout/Layout';
import WhatsAppChat from '../../components/whatsapp/WhatsAppChat';
import Loader from '../../components/ui/Loader';
import { ChatBubbleLeftRightIcon, MagnifyingGlassIcon } from '@heroicons/react/24/outline';
import Avatar from '../../components/ui/Avatar';

const WhatsAppChatPage = () => {
  const [chatSessions, setChatSessions] = useState([]);
  const [selectedChat, setSelectedChat] = useState(null);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');

  useEffect(() => {
    loadChatSessions();
  }, []);

  const loadChatSessions = async () => {
    setLoading(true);
    try {
      const response = await fetch('/api/whatsapp/chat-sessions');
      if (response.ok) {
        const data = await response.json();
        setChatSessions(data.content || data);
        if (data.content && data.content.length > 0 && !selectedChat) {
          setSelectedChat(data.content[0]);
        }
      }
    } catch (error) {
      console.error('Error loading chat sessions:', error);
    } finally {
      setLoading(false);
    }
  };

  const filteredSessions = chatSessions.filter(session =>
    session.profileName?.toLowerCase().includes(searchTerm.toLowerCase()) ||
    session.waPhone?.includes(searchTerm)
  );

  const selectedSession = chatSessions.find(s => s.id === selectedChat?.id);

  return (
    <Layout>
      <div className="flex h-[calc(100vh-4rem)]">
        {/* Sidebar - Chat List */}
        <div className="w-80 border-r border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-800 flex flex-col">
          {/* Header */}
          <div className="p-4 border-b border-gray-200 dark:border-gray-700">
            <div className="flex items-center space-x-3 mb-4">
              <ChatBubbleLeftRightIcon className="h-6 w-6 text-blue-500" />
              <h2 className="text-xl font-bold text-gray-900 dark:text-white">WhatsApp</h2>
            </div>
            {/* Search */}
            <div className="relative">
              <MagnifyingGlassIcon className="absolute left-3 top-1/2 transform -translate-y-1/2 h-5 w-5 text-gray-400" />
              <input
                type="text"
                placeholder="Search conversations..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
                className="w-full pl-10 pr-4 py-2 border border-gray-300 dark:border-gray-600 rounded-lg 
                         bg-gray-50 dark:bg-gray-700 text-gray-900 dark:text-white 
                         focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>
          </div>

          {/* Chat List */}
          <div className="flex-1 overflow-y-auto">
            {loading ? (
              <div className="flex justify-center items-center h-full">
                <Loader size="lg" />
              </div>
            ) : filteredSessions.length === 0 ? (
              <div className="p-4 text-center text-gray-500 dark:text-gray-400">
                <p>No conversations found</p>
              </div>
            ) : (
              filteredSessions.map((session) => (
                <div
                  key={session.id}
                  onClick={() => setSelectedChat(session)}
                  className={`p-4 border-b border-gray-200 dark:border-gray-700 cursor-pointer 
                            hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors
                            ${selectedChat?.id === session.id ? 'bg-blue-50 dark:bg-blue-900/20' : ''}`}
                >
                  <div className="flex items-center space-x-3">
                    <Avatar
                      src={null}
                      name={session.profileName || session.waPhone}
                      size="md"
                    />
                    <div className="flex-1 min-w-0">
                      <div className="flex items-center justify-between">
                        <h3 className="font-semibold text-gray-900 dark:text-white truncate">
                          {session.profileName || session.waPhone}
                        </h3>
                        {session.unreadCount > 0 && (
                          <span className="bg-blue-500 text-white text-xs rounded-full px-2 py-0.5">
                            {session.unreadCount}
                          </span>
                        )}
                      </div>
                      <p className="text-sm text-gray-500 dark:text-gray-400 truncate">
                        {session.lastMessage || 'No messages'}
                      </p>
                      {session.lastMessageAt && (
                        <p className="text-xs text-gray-400 dark:text-gray-500 mt-1">
                          {new Date(session.lastMessageAt).toLocaleDateString()}
                        </p>
                      )}
                    </div>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>

        {/* Main Chat Area */}
        <div className="flex-1 flex flex-col">
          {selectedSession ? (
            <WhatsAppChat
              contactId={selectedSession.id}
              contactPhone={selectedSession.waPhone}
              contactName={selectedSession.profileName || selectedSession.waPhone}
              contactAvatar={null}
            />
          ) : (
            <div className="flex-1 flex items-center justify-center bg-gray-50 dark:bg-gray-900">
              <div className="text-center">
                <ChatBubbleLeftRightIcon className="h-16 w-16 text-gray-400 mx-auto mb-4" />
                <p className="text-gray-500 dark:text-gray-400">Select a conversation to start chatting</p>
              </div>
            </div>
          )}
        </div>
      </div>
    </Layout>
  );
};

export default WhatsAppChatPage;

