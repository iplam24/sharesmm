import { ref } from 'vue'
import apiClient from '../services/apiClient'
import type { PagedOrders } from '../types/api'

const defaultOrders: PagedOrders = {
  content: [],
  number: 0,
  totalPages: 0
}

export function useOrders() {
  const orders = ref<PagedOrders>(defaultOrders)
  const loading = ref(false)
  const error = ref('')
  const pageSize = ref(20)

  const fetchHistory = async (page = 0, size = pageSize.value, category?: string) => {
    loading.value = true
    error.value = ''
    try {
      pageSize.value = size
      let url = `/user/orders?page=${page}&size=${size}`
      if (category) {
        url += `&category=${encodeURIComponent(category)}`
      }
      const res = await apiClient.get<PagedOrders>(url)
      orders.value = res.data
    } catch (err: any) {
      error.value = err.response?.data?.error || 'Lỗi khi tải lịch sử đơn hàng.'
      orders.value = defaultOrders
    } finally {
      loading.value = false
    }
  }

  const cancelOrder = async (orderId: number) => {
    const res = await apiClient.post<{ success: boolean; refunded: number }>(`/user/orders/${orderId}/cancel`)
    return res.data
  }

  return {
    orders,
    loading,
    error,
    pageSize,
    fetchHistory,
    cancelOrder
  }
}
