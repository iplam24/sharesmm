import { ref } from 'vue'
import apiClient from '../services/apiClient'

export function useLogs() {
  const logs = ref<any>({ content: [], totalPages: 0, number: 0 })
  const loading = ref(false)
  const error = ref('')

  const fetchLogs = async (page = 0, size = 20) => {
    loading.value = true
    try {
      const res = await apiClient.get(`/admin/logs?page=${page}&size=${size}`)
      logs.value = res.data
    } catch (err: any) {
      error.value = 'Lỗi tải lịch sử hoạt động.'
    } finally {
      loading.value = false
    }
  }

  return { logs, loading, error, fetchLogs }
}
