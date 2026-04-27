import axios from 'axios'
import router from '../router'

const api = axios.create({
  baseURL: '/api',
  headers: {
    'Content-Type': 'application/json'
  }
})

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status
    
    if (status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      router.push({ 
        path: '/login', 
        query: { redirect: router.currentRoute.value.fullPath, message: error.response?.data?.message || '登录已过期，请重新登录' }
      })
    } else if (status === 403) {
      const message = error.response?.data?.message || '没有权限执行此操作，请先登录'
      if (message.includes('登录') || message.includes('权限')) {
        localStorage.removeItem('token')
        localStorage.removeItem('user')
        router.push({ 
          path: '/login', 
          query: { redirect: router.currentRoute.value.fullPath, message }
        })
      }
    }
    
    return Promise.reject(error)
  }
)

export default api
