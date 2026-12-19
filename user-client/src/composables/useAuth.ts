import { ref } from 'vue'
import Cookies from 'js-cookie'
import apiClient from '../services/apiClient'
import { useRouter } from 'vue-router'
import type { AuthLoginResponse, AuthPayload, CurrentUser } from '../types/api'

export function useAuth() {
  const loading = ref(false)
  const error = ref('')
  const router = useRouter()

  const login = async (credentials: AuthPayload) => {
    loading.value = true
    error.value = ''
    try {
      const res = await apiClient.post<AuthLoginResponse>('/auth/login', credentials)
      Cookies.set('user_token', res.data.token, { expires: 7 })
      Cookies.set('user_username', res.data.username, { expires: 7 })
      router.push({ name: 'home' })
    } catch (err: any) {
      error.value = err.response?.data?.error || 'Đăng nhập thất bại. Kiểm tra lại thông tin.'
      throw err
    } finally {
      loading.value = false
    }
  }

  const register = async (data: AuthPayload) => {
    loading.value = true
    error.value = ''
    try {
      await apiClient.post('/auth/register', data)
      // Auto login after register
      await login({ username: data.username, password: data.password })
    } catch (err: any) {
      error.value = err.response?.data?.error || 'Đăng ký thất bại. Vui lòng thử lại.'
      throw err
    } finally {
      loading.value = false
    }
  }

  const forgotPassword = async (username: string) => {
    loading.value = true
    error.value = ''
    try {
      const res = await apiClient.post<{ message: string }>('/auth/forgot-password', { username })
      return res.data.message
    } catch (err: any) {
      error.value = err.response?.data?.error || 'Không thể gửi yêu cầu quên mật khẩu.'
      throw err
    } finally {
      loading.value = false
    }
  }

  const resetPassword = async (payload: any) => {
    loading.value = true
    error.value = ''
    try {
      const res = await apiClient.post<{ message: string }>('/auth/reset-password', payload)
      return res.data.message
    } catch (err: any) {
      error.value = err.response?.data?.error || 'Không thể đổi mật khẩu.'
      throw err
    } finally {
      loading.value = false
    }
  }

  const getMe = async () => {
    try {
      const res = await apiClient.get<CurrentUser>('/auth/me')
      if (res.data.username) {
        Cookies.set('user_username', res.data.username, { expires: 7 })
      }
      return res.data
    } catch (err) {
      return null
    }
  }

  const logout = () => {
    Cookies.remove('user_token')
    Cookies.remove('user_username')
    router.push({ name: 'login' })
  }

  const isAuthenticated = () => !!Cookies.get('user_token')
  const getUsername = () => Cookies.get('user_username') || 'User'

  return {
    loading,
    error,
    login,
    register,
    forgotPassword,
    resetPassword,
    getMe,
    checkAuth: getMe,
    logout,
    isAuthenticated,
    getUsername
  }
}
