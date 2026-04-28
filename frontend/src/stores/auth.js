import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '../api'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token'))
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  const isAuthenticated = computed(() => !!token.value)
  
  const isAdmin = computed(() => {
    return user.value?.role === 'ADMIN'
  })

  async function login(username, password) {
    try {
      const response = await api.post('/auth/login', { username, password })
      const data = response.data
      
      token.value = data.token
      user.value = {
        id: data.id,
        username: data.username,
        email: data.email,
        role: data.role
      }

      localStorage.setItem('token', data.token)
      localStorage.setItem('user', JSON.stringify(user.value))
      
      return { success: true }
    } catch (error) {
      return { success: false, message: error.response?.data || '登录失败' }
    }
  }

  async function register(username, password, email) {
    try {
      await api.post('/auth/register', { username, password, email })
      return { success: true }
    } catch (error) {
      return { success: false, message: error.response?.data || '注册失败' }
    }
  }

  async function fetchCurrentUser() {
    if (!token.value) return
    try {
      const response = await api.get('/auth/me')
      const data = response.data
      user.value = {
        id: data.id,
        username: data.username,
        email: data.email,
        role: data.role
      }
      localStorage.setItem('user', JSON.stringify(user.value))
    } catch (error) {
      console.error('Failed to fetch current user:', error)
    }
  }

  function logout() {
    token.value = null
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  return {
    token,
    user,
    isAuthenticated,
    isAdmin,
    login,
    register,
    fetchCurrentUser,
    logout
  }
})
