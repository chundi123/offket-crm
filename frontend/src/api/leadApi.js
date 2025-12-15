import axiosInstance from './axiosInstance'
import tokenService from '../services/tokenService'

const leadApi = {
  getAll: (params) => {
    return axiosInstance.get('/leads', { params })
  },
  
  getById: (id) => {
    return axiosInstance.get(`/leads/${id}`)
  },
  
  create: (data) => {
    return axiosInstance.post('/leads', data)
  },
  
  update: (id, data) => {
    return axiosInstance.put(`/leads/${id}`, data)
  },
  
  delete: (id) => {
    return axiosInstance.delete(`/leads/${id}`)
  },
  
  convert: (id) => {
    return axiosInstance.post(`/leads/${id}/convert`)
  },
  
  convertToDeal: (id, dealData) => {
    // Get user email from token for X-Performed-By header
    const user = tokenService.getUserFromToken()
    const performedBy = user?.email || user?.username || 'system'
    
    // Backend expects X-Performed-By header
    return axiosInstance.post(`/leads/${id}/convert`, null, {
      headers: {
        'X-Performed-By': performedBy
      }
    })
  }
}

export default leadApi