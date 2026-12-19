import { ref } from 'vue'
import apiClient from '../services/apiClient'
import type { SoftwareTool, LicenseKey, BuyToolResponse } from '../types/api'

export function useTools() {
  const tools = ref<SoftwareTool[]>([])
  const myKeys = ref<LicenseKey[]>([])
  const loading = ref(false)
  const error = ref<string | null>(null)

  // GET /api/user/tools
  const fetchTools = async () => {
    loading.value = true
    error.value = null
    try {
      const res = await apiClient.get<any>('/user/tools')
      // Xử lý nếu API trả về Page object hoặc Array trực tiếp
      tools.value = Array.isArray(res.data) ? res.data : (res.data?.content || [])
    } catch (err: any) {
      error.value = err.response?.data?.error || 'Không thể tải danh sách công cụ'
    } finally {
      loading.value = false
    }
  }

  // GET /api/user/tools/{slug}
  const fetchToolBySlug = async (slug: string) => {
    loading.value = true
    error.value = null
    try {
      const res = await apiClient.get<SoftwareTool>(`/user/tools/${slug}`)
      return res.data
    } catch (err: any) {
      error.value = err.response?.data?.message || err.response?.data?.error || 'Không tìm thấy thông tin công cụ'
      throw err
    } finally {
      loading.value = false
    }
  }

  // POST /api/user/tools/{toolId}/buy
  const buyTool = async (toolId: number) => {
    loading.value = true
    error.value = null
    try {
      const res = await apiClient.post<BuyToolResponse>(`/user/tools/${toolId}/buy`)
      const data = res.data as any
      // Đảm bảo dữ liệu trả về có chứa key trước khi trả về cho component
      if (data && !data.key && data.keyString) {
         // Backup nếu backend trả về keyString thay vì key
         data.key = data.keyString;
      }
      return res.data
    } catch (err: any) {
      const msg = err.response?.data?.error || 'Mua công cụ thất bại'
      error.value = msg
      throw new Error(msg)
    } finally {
      loading.value = false
    }
  }

  // GET /api/user/tools/my-keys
  const fetchMyKeys = async () => {
    loading.value = true
    error.value = null
    try {
      const res = await apiClient.get<any>('/user/tools/my-keys')
      // Xử lý tương tự cho danh sách key của tôi
      myKeys.value = Array.isArray(res.data) ? res.data : (res.data?.content || [])
    } catch (err: any) {
      error.value = err.response?.data?.error || 'Không thể tải danh sách key của bạn'
    } finally {
      loading.value = false
    }
  }

  return {
    tools,
    myKeys,
    loading,
    error,
    fetchTools,
    fetchToolBySlug,
    buyTool,
    fetchMyKeys
  }
}