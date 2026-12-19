import { ref } from 'vue'
import apiClient from '../services/apiClient'
import type { PublicTopDepositsMonthlyResponse } from '../types/api'

export function usePublicTopDeposits() {
  const loading = ref(false)
  const topDeposits = ref<PublicTopDepositsMonthlyResponse | null>(null)

  const fetchTopDeposits = async (limit = 8) => {
    loading.value = true
    try {
      const safeLimit = Math.min(Math.max(limit, 1), 30)
      const res = await apiClient.get<PublicTopDepositsMonthlyResponse>(`/public/top-deposits-monthly?limit=${safeLimit}`)
      topDeposits.value = res.data
    } catch (error) {
      console.error('Không thể tải bảng xếp hạng nạp', error)
      topDeposits.value = null
    } finally {
      loading.value = false
    }
  }

  return {
    loading,
    topDeposits,
    fetchTopDeposits
  }
}

