import axiosInstance from './axiosInstance'

const auditApi = {
  getAll: (params) => {
    return axiosInstance.get('/audit-logs', { params })
  },
  
  getById: (id) => {
    return axiosInstance.get(`/audit-logs/${id}`)
  },
  
  getUserActions: (userId, params) => {
    return axiosInstance.get(`/audit-logs/user/${userId}`, { params })
  },
  
  getUserLoginHistory: (userId, params) => {
    return axiosInstance.get(`/audit-logs/user/${userId}/logins`, { params })
  },
  
  getEntityHistory: (entityType, entityId, params) => {
    return axiosInstance.get(`/audit-logs/entity/${entityType}/${entityId}`, { params })
  },
  
  getByAction: (action, params) => {
    return axiosInstance.get(`/audit-logs/actions/${action}`, { params })
  },
  
  getByEntityType: (entityType, params) => {
    return axiosInstance.get(`/audit-logs/entities/${entityType}`, { params })
  },
  
  getByDateRange: (startDate, endDate, params) => {
    return axiosInstance.get('/audit-logs/date-range', {
      params: {
        startDate,
        endDate,
        ...params
      }
    })
  }
}

export default auditApi

