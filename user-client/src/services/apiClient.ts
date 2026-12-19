import axios from 'axios'
import Cookies from 'js-cookie'

const resolvedBaseUrl =
  import.meta.env.VITE_API_URL || `${window.location.origin.replace(':5174', ':8080')}/api`

const apiClient = axios.create({
  baseURL: resolvedBaseUrl,
  headers: {
    'Content-Type': 'application/json'
  }
})

// Add a request interceptor to append the JWT token
apiClient.interceptors.request.use(
  (config) => {
    const token = Cookies.get('user_token')
    if (config.headers) {
      if (token) {
        config.headers.Authorization = `Bearer ${token}`
      }
      
      // Lấy tên miền hiện tại
      let domain = window.location.hostname;
      // Cắt bỏ api. hoặc www. để luôn lấy tên miền gốc (VD: api.tutienlo2d.app -> tutienlo2d.app)
      domain = domain.replace(/^api\./i, '').replace(/^www\./i, '');
      
      config.headers['X-Domain'] = domain;
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// Add a response interceptor to handle 401s globally
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && (error.response.status === 401 || error.response.status === 403)) {
      Cookies.remove('user_token')
      Cookies.remove('user_username')
      const isAuthPage = window.location.pathname.startsWith('/auth/')
      if (!isAuthPage) {
        window.location.href = '/auth/login'
      }
    }
    return Promise.reject(error)
  }
)

export default apiClient
