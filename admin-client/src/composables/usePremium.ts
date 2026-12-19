import { ref } from 'vue'
import { adminService } from '../services/adminService'

export function usePremium() {
  const premiumUsers = ref<any[]>([])
  const transactions = ref<any[]>([])
  const stats = ref<any>({})
  const pricing = ref<{ proPrice: string; enterprisePrice: string }>({ proPrice: '69000', enterprisePrice: '199000' })
  const loading = ref(false)
  const error = ref('')

  const fetchPricing = async () => {
    try {
      const res = await adminService.getPremiumPricing()
      pricing.value = res.data
    } catch (err: any) {
      error.value = 'Không thể tải giá premium'
    }
  }

  const savePricing = async (data: { proPrice: string; enterprisePrice: string }) => {
    loading.value = true
    try {
      await adminService.updatePremiumPricing(data)
      pricing.value = data
    } catch (err: any) {
      error.value = 'Lỗi khi lưu giá'
      throw err
    } finally {
      loading.value = false
    }
  }

  const fetchPremiumUsers = async () => {
    loading.value = true
    try {
      const res = await adminService.getPremiumUsers()
      premiumUsers.value = res.data
    } catch (err: any) {
      error.value = 'Không thể tải danh sách người dùng premium'
    } finally {
      loading.value = false
    }
  }

  const setUserTier = async (userId: number, tier: 'free' | 'pro' | 'enterprise', days = 30) => {
    loading.value = true
    try {
      await adminService.setUserTier(userId, tier, days)
      await fetchPremiumUsers()
      await fetchStats()
    } catch (err: any) {
      error.value = 'Lỗi khi cập nhật tier'
      throw err
    } finally {
      loading.value = false
    }
  }

  const fetchTransactions = async () => {
    loading.value = true
    try {
      const res = await adminService.getPremiumTransactions()
      transactions.value = res.data
    } catch (err: any) {
      error.value = 'Không thể tải giao dịch premium'
    } finally {
      loading.value = false
    }
  }

  const approveTransaction = async (id: number, days = 30) => {
    loading.value = true
    try {
      await adminService.approvePremiumTransaction(id, days)
      await fetchTransactions()
      await fetchStats()
    } catch (err: any) {
      error.value = 'Lỗi khi duyệt giao dịch'
      throw err
    } finally {
      loading.value = false
    }
  }

  const rejectTransaction = async (id: number, note = '') => {
    loading.value = true
    try {
      await adminService.rejectPremiumTransaction(id, note)
      await fetchTransactions()
    } catch (err: any) {
      error.value = 'Lỗi khi từ chối giao dịch'
      throw err
    } finally {
      loading.value = false
    }
  }

  const fetchStats = async () => {
    try {
      const res = await adminService.getPremiumStats()
      stats.value = res.data
    } catch (err: any) {
      // non-critical
    }
  }

  return {
    premiumUsers,
    transactions,
    stats,
    pricing,
    loading,
    error,
    fetchPricing,
    savePricing,
    fetchPremiumUsers,
    setUserTier,
    fetchTransactions,
    approveTransaction,
    rejectTransaction,
    fetchStats
  }
}
