import { ref } from 'vue'
import apiClient from '../services/apiClient'
import qs from 'qs'
import type { ApiServiceItem, CreateOrderResponse, OrderStatusResponse } from '../types/api'

// Global shared state
const balance = ref('0.00')
const currency = ref('VND')
const services = ref<ApiServiceItem[]>([])

export function useSmmApi() {
  const loading = ref(false)
  const error = ref('')

  const getBalance = async () => {
    try {
      // POST with form-urlencoded
      const res = await apiClient.post<{ balance: string; currency: string }>(
        '/v2',
        qs.stringify({ action: 'balance' }),
        {
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
        }
      )
      balance.value = res.data.balance
      currency.value = res.data.currency
    } catch (err: any) {
      error.value = err.response?.data?.error || 'Lỗi lấy số dư.'
    }
  }

  const getServices = async () => {
    loading.value = true
    try {
      const res = await apiClient.post<ApiServiceItem[]>('/v2', qs.stringify({ action: 'services' }), {
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
      })
      services.value = res.data
    } catch (err: any) {
      error.value = err.response?.data?.error || 'Lỗi tải danh sách dịch vụ.'
      services.value = []
    } finally {
      loading.value = false
    }
  }

  const addOrder = async (serviceId: number, link: string, quantity: number, comments?: string, reaction?: string) => {
    loading.value = true
    error.value = ''
    try {
      const payload: any = {
        action: 'add',
        service: serviceId,
        link: link,
        quantity: quantity
      }
      if (comments) payload.comments = comments
      if (reaction) payload.reaction = reaction

      const res = await apiClient.post('/v2', qs.stringify(payload), {
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
      })
      
      // Update balance right after order success
      await getBalance()
      return res.data as CreateOrderResponse
    } catch (err: any) {
      const errorMsg = err.response?.data?.error || 'Lỗi khi tạo đơn hàng'
      error.value = errorMsg
      throw new Error(errorMsg)
    } finally {
      loading.value = false
    }
  }

  const checkOrderStatus = async (orderId: number) => {
    loading.value = true
    error.value = ''
    try {
      const res = await apiClient.post<OrderStatusResponse>(
        '/v2',
        qs.stringify({ action: 'status', order: orderId }),
        { headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
      )
      return res.data
    } catch (err: any) {
      const errorMsg = err.response?.data?.error || 'Không thể kiểm tra trạng thái đơn.'
      error.value = errorMsg
      throw new Error(errorMsg)
    } finally {
      loading.value = false
    }
  }

  const convertFacebookUid = async (link: string) => {
    const res = await apiClient.get<{ uid: string }>(`/v2/tools/uid?link=${encodeURIComponent(link)}`)
    return res.data.uid
  }

  return {
    loading,
    error,
    balance,
    currency,
    services,
    getBalance,
    getServices,
    addOrder,
    checkOrderStatus,
    convertFacebookUid
  }
}
