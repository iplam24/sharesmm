import { ref } from 'vue'
import axios from 'axios'
import { API_CONFIG } from '../config/api.config.js'

// Khởi tạo instance axios
const apiClient = axios.create({
  baseURL: API_CONFIG.baseURL,
  timeout: API_CONFIG.timeout,
})

export function useAuth() {
  const loading = ref(false)
  const error = ref(null)
  const user = ref(null)

  const login = async (username, password) => {
    loading.value = true
    error.value = null

    try {
      const response = await apiClient.post('/auth/login', {
        username,
        password
      })

      if (response.data && response.data.token) {
        // Lưu token vào localStorage
        localStorage.setItem('authToken', response.data.token)
        localStorage.setItem('username', response.data.username)
        
        user.value = {
          username: response.data.username,
          token: response.data.token
        }
        
        return { success: true, data: user.value }
      } else {
        error.value = response.data.error || 'Đăng nhập thất bại.'
        return { success: false, error: error.value }
      }
    } catch (err) {
      if (err.response && err.response.data && err.response.data.error) {
        error.value = err.response.data.error
      } else {
        error.value = 'Không thể kết nối đến máy chủ. Vui lòng thử lại.'
      }
      return { success: false, error: error.value }
    } finally {
      loading.value = false
    }
  }

  const logout = () => {
    localStorage.removeItem('authToken')
    localStorage.removeItem('username')
    user.value = null
  }

  const fetchMe = async () => {
    try {
      const token = localStorage.getItem('authToken')
      if (!token) return null
      
      const response = await apiClient.get('/auth/me', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      })
      
      return response.data
    } catch (err) {
      console.error('Failed to fetch user info', err)
      return null
    }
  }

  return {
    loading,
    error,
    user,
    login,
    logout,
    fetchMe
  }
}
