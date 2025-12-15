import axiosInstance from './axiosInstance'

const aiApi = {
  chat: async (message, conversationHistory = []) => {
    try {
      const response = await axiosInstance.post('/ai/chat', {
        message,
        conversationHistory
      })
      return response
    } catch (error) {
      console.error('AI Chat API Error:', error)
      throw error
    }
  }
}

export default aiApi

