import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';

// Async thunk for fetching WhatsApp chats
export const fetchChats = createAsyncThunk(
  'whatsapp/fetchChats',
  async (_, { rejectWithValue }) => {
    try {
      // In a real app, this would be an API call
      // const response = await api.get('/whatsapp/chats');
      // return response.data;
      
      // Mock data for demonstration
      return [
        {
          id: 1,
          name: 'John Smith',
          phone: '+1 (555) 123-4567',
          lastMessage: 'Thanks for the update!',
          timestamp: '10:30 AM',
          unread: 2,
          avatar: 'JS',
          status: 'online',
          entityType: 'lead',
          entityId: 101
        },
        {
          id: 2,
          name: 'Acme Corp',
          phone: '+1 (555) 987-6543',
          lastMessage: 'When can we expect the delivery?',
          timestamp: '9:15 AM',
          unread: 0,
          avatar: 'AC',
          status: 'offline',
          entityType: 'deal',
          entityId: 202
        },
        {
          id: 3,
          name: 'Sarah Johnson',
          phone: '+1 (555) 456-7890',
          lastMessage: 'I\'ll get back to you tomorrow',
          timestamp: 'Yesterday',
          unread: 0,
          avatar: 'SJ',
          status: 'away',
          entityType: 'contact',
          entityId: 303
        }
      ];
    } catch (error) {
      return rejectWithValue(error.response.data);
    }
  }
);

// Async thunk for fetching messages for a chat
export const fetchMessages = createAsyncThunk(
  'whatsapp/fetchMessages',
  async (chatId, { rejectWithValue }) => {
    try {
      // In a real app, this would be an API call
      // const response = await api.get(`/whatsapp/chats/${chatId}/messages`);
      // return response.data;
      
      // Mock data for demonstration
      return [
        {
          id: 1,
          content: 'Hi there! I\'m interested in your product. Can you tell me more about it?',
          sender: 'them',
          timestamp: '10:25 AM',
          status: 'read'
        },
        {
          id: 2,
          content: 'Hello John! I\'d be happy to help. Which product are you interested in?',
          sender: 'me',
          timestamp: '10:26 AM',
          status: 'read'
        },
        {
          id: 3,
          content: 'I\'m looking at your premium package. What does it include?',
          sender: 'them',
          timestamp: '10:28 AM',
          status: 'read'
        },
        {
          id: 4,
          content: 'Our premium package includes 24/7 support, advanced analytics, and custom integrations. It\'s perfect for growing businesses.',
          sender: 'me',
          timestamp: '10:30 AM',
          status: 'delivered'
        },
        {
          id: 5,
          content: 'Thanks for the update!',
          sender: 'them',
          timestamp: '10:30 AM',
          status: 'read'
        }
      ];
    } catch (error) {
      return rejectWithValue(error.response.data);
    }
  }
);

// Async thunk for sending a message
export const sendMessage = createAsyncThunk(
  'whatsapp/sendMessage',
  async ({ chatId, content }, { rejectWithValue }) => {
    try {
      // In a real app, this would be an API call
      // const response = await api.post('/whatsapp/messages', { chatId, content });
      // return response.data;
      
      // Mock data for demonstration
      return {
        id: Date.now(),
        content,
        sender: 'me',
        timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
        status: 'sent'
      };
    } catch (error) {
      return rejectWithValue(error.response.data);
    }
  }
);

const whatsappSlice = createSlice({
  name: 'whatsapp',
  initialState: {
    chats: [],
    messages: {},
    activeChat: null,
    loading: false,
    error: null,
    unreadCount: 0
  },
  reducers: {
    setActiveChat: (state, action) => {
      state.activeChat = action.payload;
    },
    clearActiveChat: (state) => {
      state.activeChat = null;
    },
    incrementUnreadCount: (state) => {
      state.unreadCount += 1;
    },
    resetUnreadCount: (state) => {
      state.unreadCount = 0;
    }
  },
  extraReducers: (builder) => {
    builder
      // Fetch chats
      .addCase(fetchChats.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchChats.fulfilled, (state, action) => {
        state.loading = false;
        state.chats = action.payload;
        state.unreadCount = action.payload.reduce((total, chat) => total + chat.unread, 0);
      })
      .addCase(fetchChats.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })
      
      // Fetch messages
      .addCase(fetchMessages.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchMessages.fulfilled, (state, action) => {
        state.loading = false;
        state.messages[state.activeChat] = action.payload;
      })
      .addCase(fetchMessages.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })
      
      // Send message
      .addCase(sendMessage.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(sendMessage.fulfilled, (state, action) => {
        state.loading = false;
        if (state.activeChat && state.messages[state.activeChat]) {
          state.messages[state.activeChat].push(action.payload);
        }
      })
      .addCase(sendMessage.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      });
  }
});

export const { setActiveChat, clearActiveChat, incrementUnreadCount, resetUnreadCount } = whatsappSlice.actions;

export default whatsappSlice.reducer;