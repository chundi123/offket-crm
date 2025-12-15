import axiosInstance from './axiosInstance'

const dealApi = {
  getAll: (params) => {
    return axiosInstance.get('/deals', { params })
  },
  
  getById: (id) => {
    return axiosInstance.get(`/deals/${id}`)
  },
  
  create: (dealData) => {
    return axiosInstance.post('/deals', dealData)
  },
  
  update: (id, data) => {
    return axiosInstance.put(`/deals/${id}`, data)
  },
  
  delete: (id) => {
    return axiosInstance.delete(`/deals/${id}`)
  }
}

export default dealApi