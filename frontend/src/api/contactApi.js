import axiosInstance from './axiosInstance'

const contactApi = {
  getAll: (params) => {
    return axiosInstance.get('/contacts', { params })
  },
  
  getById: (id) => {
    return axiosInstance.get(`/contacts/${id}`)
  },
  
  create: (data) => {
    return axiosInstance.post('/contacts', data)
  },
  
  update: (id, data) => {
    return axiosInstance.put(`/contacts/${id}`, data)
  },
  
  delete: (id) => {
    return axiosInstance.delete(`/contacts/${id}`)
  },
  
  assign: (id, userId) => {
    return axiosInstance.put(`/contacts/${id}/assign`, null, { params: { userId } })
  }
}

export default contactApi

