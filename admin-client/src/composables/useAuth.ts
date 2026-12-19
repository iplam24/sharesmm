import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { authService } from '../services/authService'
import Cookies from 'js-cookie'

export function useAuth() {
  const router = useRouter()
  const loading = ref(false)
  const error = ref('')

  const login = async (credentials: any) => {
    loading.value = true
    error.value = ''
    try {
      const res = await authService.login(credentials)
      Cookies.set('admin_token', res.data.token, { expires: 7 })
      router.push({ name: 'dashboard' })
    } catch (err: any) {
      error.value = 'Đăng nhập thất bại! Kiểm tra lại tài khoản hoặc mật khẩu.'
    } finally {
      loading.value = false
    }
  }

  const logout = () => {
    Cookies.remove('admin_token')
    router.push({ name: 'login' })
  }

  return {
    loading,
    error,
    login,
    logout
  }
}
