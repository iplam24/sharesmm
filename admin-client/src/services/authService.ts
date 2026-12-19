import apiClient from './apiClient'

export const authService = {
  login(credentials: any) {
    return apiClient.post('/auth/login', credentials)
  }
}
