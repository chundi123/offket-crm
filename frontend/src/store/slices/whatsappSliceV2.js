import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import * as whatsappApi from '../../api/whatsapp';

// Async thunk for fetching WhatsApp chats
export const fetchChats = createAsyncThunk(
  'whatsapp/fetchChats',
  async (_, { rejectWithValue }) => {
    try {
      const response = await whatsappApi.getChats();
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message);
    }
  }
);

// Async thunk for fetching messages for a chat
export const fetchMessages = createAsyncThunk(
  'whatsapp/fetchMessages',
  async (chatId, { rejectWithValue }) => {
    try {
      const response = await whatsappApi.getMessagesByChatId(chatId);
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message);
    }
  }
);

// Async thunk for sending a message
export const sendMessage = createAsyncThunk(
  'whatsapp/sendMessage',
  async (messageData, { rejectWithValue }) => {
    try {
      const response = await whatsappApi.sendMessage(messageData);
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message);
    }
  }
);

// Async thunk for sending a template message
export const sendTemplateMessage = createAsyncThunk(
  'whatsapp/sendTemplateMessage',
  async (templateData, { rejectWithValue }) => {
    try {
      const response = await whatsappApi.sendTemplateMessage(templateData);
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message);
    }
  }
);

// Async thunk for fetching templates
export const fetchTemplates = createAsyncThunk(
  'whatsapp/fetchTemplates',
  async (_, { rejectWithValue }) => {
    try {
      const response = await whatsappApi.getTemplates();
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message);
    }
  }
);

// Async thunk for fetching broadcasts
export const fetchBroadcasts = createAsyncThunk(
  'whatsapp/fetchBroadcasts',
  async (params = {}, { rejectWithValue }) => {
    try {
      const response = await whatsappApi.getBroadcasts(params);
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message);
    }
  }
);

// Async thunk for creating a broadcast
export const createBroadcast = createAsyncThunk(
  'whatsapp/createBroadcast',
  async (broadcastData, { rejectWithValue }) => {
    try {
      const response = await whatsappApi.createBroadcast(broadcastData);
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message);
    }
  }
);

// Async thunk for generating smart replies
export const generateSmartReplies = createAsyncThunk(
  'whatsapp/generateSmartReplies',
  async (requestData, { rejectWithValue }) => {
    try {
      const response = await whatsappApi.generateSmartReply(requestData);
      return response.data;
    } catch (error) {
      return rejectWithValue(error.response?.data || error.message);
    }
  }
);

const whatsappSlice = createSlice({
  name: 'whatsapp',
  initialState: {
    chats: [],
    messages: {},
    templates: [],
    broadcasts: [],
    smartReplies: [],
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
    },
    clearSmartReplies: (state) => {
      state.smartReplies = [];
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
        state.unreadCount = action.payload.reduce((total, chat) => total + (chat.unreadCount || 0), 0);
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
      })
      
      // Fetch templates
      .addCase(fetchTemplates.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchTemplates.fulfilled, (state, action) => {
        state.loading = false;
        state.templates = action.payload;
      })
      .addCase(fetchTemplates.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })
      
      // Fetch broadcasts
      .addCase(fetchBroadcasts.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchBroadcasts.fulfilled, (state, action) => {
        state.loading = false;
        state.broadcasts = action.payload.content || action.payload;
      })
      .addCase(fetchBroadcasts.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      })
      
      // Generate smart replies
      .addCase(generateSmartReplies.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(generateSmartReplies.fulfilled, (state, action) => {
        state.loading = false;
        state.smartReplies = action.payload.suggestedReplies || [];
      })
      .addCase(generateSmartReplies.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload;
      });
  }
});

export const { 
  setActiveChat, 
  clearActiveChat, 
  incrementUnreadCount, 
  resetUnreadCount,
  clearSmartReplies
} = whatsappSlice.actions;

export default whatsappSlice.reducer;