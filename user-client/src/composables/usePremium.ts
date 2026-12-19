import { ref } from 'vue'
import apiClient from '../services/apiClient'

export interface PremiumStatus {
  tier: string
  dailyAutoDeployUsed: number
  dailyAutoDeployLimit: number
  nextBillingDate: string
  pendingTier: string
  paymentInfo: {
    walletBalance: number | string
    proPrice: string | number
    enterprisePrice: string | number
    [k: string]: any
  }
}

export function usePremium() {
  const status = ref<PremiumStatus | null>(null)
  const loading = ref(false)
  const error = ref('')

  const fetchStatus = async () => {
    loading.value = true
    try {
      const res = await apiClient.get<PremiumStatus>('/premium/status')
      status.value = res.data
    } catch (err: any) {
      error.value = err.response?.data?.error || 'Không thể tải trạng thái Premium'
    } finally {
      loading.value = false
    }
  }

  const requestUpgrade = async (
    tier: 'pro' | 'enterprise',
    transactionId?: string,
    amount?: number
  ) => {
    loading.value = true
    try {
      const res = await apiClient.post('/premium/upgrade', {
        tier,
        transactionId: transactionId || `WALLET-${Date.now()}`,
        amount
      })
      await fetchStatus()
      return res.data
    } catch (err: any) {
      error.value = err.response?.data?.error || 'Nâng cấp thất bại'
      throw err
    } finally {
      loading.value = false
    }
  }

  return {
    status,
    loading,
    error,
    fetchStatus,
    requestUpgrade
  }
}
