import axiosInstance from './axiosInstance'

const userApi = {
  getAll: (params) => {
    return axiosInstance.get('/users', { params })
  },
  
  getById: (id) => {
    return axiosInstance.get(`/users/${id}`)
  },
  
  create: (data) => {
    return axiosInstance.post('/users', data)
  },
  
  update: (id, data) => {
    return axiosInstance.put(`/users/${id}`, data)
  },
  
  delete: (id) => {
    return axiosInstance.delete(`/users/${id}`)
  },
  
  search: (params) => {
    return axiosInstance.get('/users/search', { params })
  },
  
  getByAdminId: (adminId) => {
    return axiosInstance.get(`/users/by-admin/${adminId}`)
  }
}

export default userApi

