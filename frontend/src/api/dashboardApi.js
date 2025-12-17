import axiosInstance from './axiosInstance'

const dashboardApi = {
  getDashboard: () => {
    return axiosInstance.get('/dashboard')
  },
  
  getAdmin: () => {
    return axiosInstance.get('/dashboard/admin')
  },
  
  getSales: () => {
    return axiosInstance.get('/dashboard/sales')
  },
  
  getSupport: () => {
    return axiosInstance.get('/dashboard/support')
  },
  
  getSuperAdmin: () => {
    return axiosInstance.get('/dashboard/super-admin')
  }
}

export default dashboardApi