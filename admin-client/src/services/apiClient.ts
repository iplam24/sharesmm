import axios from 'axios'
import Cookies from 'js-cookie'

const apiClient = axios.create({
  //baseURL: 'http://168.144.32.239:8080/api',
   baseURL: 'https://tutienlo2d.app/api',
  // baseURL: 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json'
  }
})

// Interceptor to attach token to requests
apiClient.interceptors.request.use(config => {
  const token = Cookies.get('admin_token')
  if (config.headers) {
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    config.headers['X-Domain'] = window.location.hostname
  }
  return config
})

export default apiClient
