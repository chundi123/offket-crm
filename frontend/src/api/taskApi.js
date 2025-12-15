import axiosInstance from './axiosInstance'

const taskApi = {
  getAll: (params) => {
    return axiosInstance.get('/tasks', { params })
  },
  
  getById: (id) => {
    return axiosInstance.get(`/tasks/${id}`)
  },
  
  create: (data) => {
    return axiosInstance.post('/tasks', data)
  },
  
  update: (id, data) => {
    return axiosInstance.put(`/tasks/${id}`, data)
  },
  
  delete: (id) => {
    return axiosInstance.delete(`/tasks/${id}`)
  },
  
  complete: (id) => {
    return axiosInstance.put(`/tasks/${id}/complete`)
  }
}

export default taskApi

