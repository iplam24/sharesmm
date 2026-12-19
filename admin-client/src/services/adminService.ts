import apiClient from './apiClient'

export const adminService = {
  getProviders(page = 0, size = 20) {
    return apiClient.get(`/admin/providers?page=${page}&size=${size}`)
  },
  addProvider(data: any) {
    return apiClient.post('/admin/providers', data)
  },
  deleteProvider(id: number) {
    return apiClient.delete(`/admin/providers/${id}`)
  },
  updateProvider(id: number, data: any) {
    return apiClient.put(`/admin/providers/${id}`, data)
  },
  checkProviderBalance(id: number) {
    return apiClient.get(`/admin/providers/${id}/balance`)
  },
  
  getUsers(page = 0, size = 20) {
    return apiClient.get(`/admin/users?page=${page}&size=${size}`)
  },
  deleteUser(id: number) {
    return apiClient.delete(`/admin/users/${id}`)
  },
  toggleBanUser(id: number) {
    return apiClient.post(`/admin/users/${id}/toggle-ban`)
  },
  modifyBalance(id: number, amount: number, type: 'ADD' | 'DEDUCT', isDeposit: boolean, description: string) {
    return apiClient.post(`/admin/users/${id}/balance`, { amount, type, isDeposit, description })
  },
  updateUserBonus(id: number, percent: number) {
    return apiClient.post(`/admin/users/${id}/bonus`, { percent })
  },
  getUserOrders(id: number, page = 0, size = 10) {
    return apiClient.get(`/admin/users/${id}/orders?page=${page}&size=${size}`)
  },
  getUserApiKey(id: number) {
    return apiClient.get(`/admin/users/${id}/apikey`)
  },
  generateUserApiKey(id: number) {
    return apiClient.post(`/admin/users/${id}/generate-apikey`)
  },
  bulkUpdateServices(ids: number[], action: 'ENABLE' | 'DISABLE') {
    return apiClient.post('/admin/services/bulk-update', { ids, action })
  },

  // --- PREMIUM MANAGEMENT ---
  getPremiumPricing() {
    return apiClient.get('/admin/premium/pricing')
  },
  updatePremiumPricing(data: { proPrice: string; enterprisePrice: string }) {
    return apiClient.put('/admin/premium/pricing', data)
  },
  getPremiumUsers() {
    return apiClient.get('/admin/premium/users')
  },
  setUserTier(userId: number, tier: 'free' | 'pro' | 'enterprise', days = 30) {
    return apiClient.post(`/admin/premium/users/${userId}/tier`, { tier, days })
  },
  getPremiumTransactions() {
    return apiClient.get('/admin/premium/transactions')
  },
  approvePremiumTransaction(id: number, days = 30) {
    return apiClient.post(`/admin/premium/transactions/${id}/approve`, { days })
  },
  rejectPremiumTransaction(id: number, note = '') {
    return apiClient.post(`/admin/premium/transactions/${id}/reject`, { note })
  },
  getPremiumStats() {
    return apiClient.get('/admin/premium/stats')
  }
}
