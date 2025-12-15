import axios from 'axios';
import { getConfig } from './config';

const API_BASE_URL = `${getConfig().apiBaseUrl}/api/v1/whatsapp`;

// Create axios instance with default config
const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add a request interceptor to include auth token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Add a response interceptor to handle errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Handle unauthorized access
      localStorage.removeItem('token');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// Chat APIs
export const getChats = () => api.get('/chats');
export const getChatById = (id) => api.get(`/chats/${id}`);
export const createChat = (chatData) => api.post('/chats', chatData);
export const updateChat = (id, chatData) => api.put(`/chats/${id}`, chatData);
export const deleteChat = (id) => api.delete(`/chats/${id}`);

// Message APIs
export const getMessagesByChatId = (chatId) => api.get(`/messages/chat/${chatId}`);
export const sendMessage = (messageData) => api.post('/send/text', messageData);
export const sendTemplateMessage = (templateData) => api.post('/send/template', templateData);
export const sendMediaMessage = (mediaData) => api.post('/send/media', mediaData);
export const getMessageById = (id) => api.get(`/messages/${id}`);
export const updateMessageStatus = (id, status) => api.put(`/messages/${id}/status`, { status });

// Template APIs
export const getTemplates = () => api.get('/templates');
export const getTemplateById = (id) => api.get(`/templates/${id}`);
export const createTemplate = (templateData) => api.post('/templates', templateData);
export const updateTemplate = (id, templateData) => api.put(`/templates/${id}`, templateData);
export const deleteTemplate = (id) => api.delete(`/templates/${id}`);

// Broadcast APIs
export const getBroadcasts = (params) => api.get('/broadcasts', { params });
export const getBroadcastById = (id) => api.get(`/broadcasts/${id}`);
export const createBroadcast = (broadcastData) => api.post('/broadcasts', broadcastData);
export const updateBroadcast = (id, broadcastData) => api.put(`/broadcasts/${id}`, broadcastData);
export const deleteBroadcast = (id) => api.delete(`/broadcasts/${id}`);
export const scheduleBroadcast = (id) => api.post(`/broadcasts/${id}/schedule`);
export const cancelBroadcast = (id) => api.post(`/broadcasts/${id}/cancel`);

// AI APIs
export const generateSmartReply = (requestData) => api.post('/ai/smart-reply', requestData);
export const autoTagMessage = (messageContent) => api.post('/ai/tag-message', null, { params: { messageContent } });
export const qualifyLeadFromChat = (chatContent) => api.post('/ai/qualify-lead', null, { params: { chatContent } });
export const analyzeSentiment = (messageContent) => api.post('/ai/analyze-sentiment', null, { params: { messageContent } });
export const generateChatSummary = (chatContent) => api.post('/ai/summarize-chat', null, { params: { chatContent } });

// Account APIs
export const getAccounts = () => api.get('/accounts');
export const getAccountById = (id) => api.get(`/accounts/${id}`);
export const createAccount = (accountData) => api.post('/accounts', accountData);
export const updateAccount = (id, accountData) => api.put(`/accounts/${id}`, accountData);
export const deleteAccount = (id) => api.delete(`/accounts/${id}`);

export default api;