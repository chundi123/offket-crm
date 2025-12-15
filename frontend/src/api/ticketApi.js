import axiosInstance from './axiosInstance'

const ticketApi = {
  getAll: (params) => {
    return axiosInstance.get('/tickets', { params })
  },
  
  getById: (id) => {
    return axiosInstance.get(`/tickets/${id}`)
  },
  
  create: (data) => {
    return axiosInstance.post('/tickets', data)
  },
  
  update: (id, data) => {
    return axiosInstance.put(`/tickets/${id}`, data)
  },
  
  delete: (id) => {
    return axiosInstance.delete(`/tickets/${id}`)
  },
  
  assign: (id, userId) => {
    return axiosInstance.put(`/tickets/${id}/assign/${userId}`)
  },
  
  updateStatus: (id, status) => {
    return axiosInstance.put(`/tickets/${id}/status/${status}`)
  },
  
  updatePriority: (id, priority) => {
    return axiosInstance.put(`/tickets/${id}/priority/${priority}`)
  },
  
  reply: (id, data) => {
    return axiosInstance.post(`/tickets/${id}/reply`, data)
  },
  
  close: (id) => {
    return axiosInstance.put(`/tickets/${id}/close`)
  },
  
  escalate: (id) => {
    return axiosInstance.put(`/tickets/${id}/escalate`)
  }
}

export default ticketApi

