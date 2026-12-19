import { ref } from 'vue'
import apiClient from '../services/apiClient'

export function useServices() {
  const services = ref<any>({ content: [], totalPages: 0, number: 0 })
  const networks = ref<string[]>([])
  const categories = ref<string[]>([])
  const loading = ref(false)
  const error = ref('')

  const fetchNetworks = async () => {
    const res = await apiClient.get('/admin/services/networks')
    networks.value = res.data
  }

  const fetchCategories = async (network: string) => {
    if (!network) {
      categories.value = []
      return
    }
    const res = await apiClient.get(`/admin/services/categories?network=${encodeURIComponent(network)}`)
    categories.value = res.data
  }

  const fetchServices = async (page = 0, network = '', category = '', search = '') => {
    loading.value = true
    try {
      const params = new URLSearchParams({ page: page.toString() })
      if (network) params.append('network', network)
      if (category) params.append('category', category)
      if (search) params.append('search', search)
      
      const res = await apiClient.get(`/admin/services?${params.toString()}`)
      services.value = res.data
    } finally {
      loading.value = false
    }
  }

  const syncServices = async () => {
    loading.value = true
    try {
      await apiClient.post('/admin/services/sync')
      alert('Bắt đầu đồng bộ ngầm thành công!')
    } finally {
      loading.value = false
    }
  }

  const updateService = async (id: number, payload: any) => {
    await apiClient.put(`/admin/services/${id}`, payload)
  }

  const bulkUpdate = async (ids: number[], action: 'ENABLE' | 'DISABLE') => {
    loading.value = true
    try {
      await apiClient.post('/admin/services/bulk-update', { ids, action })
      await fetchServices(services.value.number)
    } catch (err: any) {
      error.value = 'Lỗi cập nhật hàng loạt.'
      throw err
    } finally {
      loading.value = false
    }
  }

  return { services, networks, categories, loading, error, fetchNetworks, fetchCategories, fetchServices, syncServices, updateService, bulkUpdate }
}
