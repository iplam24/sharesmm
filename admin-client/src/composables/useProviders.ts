import { ref } from 'vue'
import { adminService } from '../services/adminService'

export function useProviders() {
  const providers = ref<any>({ content: [], number: 0, totalPages: 0 })
  const loading = ref(false)
  const error = ref('')

  const fetchProviders = async (page = 0, size = 20) => {
    loading.value = true
    try {
      const res = await adminService.getProviders(page, size)
      providers.value = res.data
    } catch (err: any) {
      error.value = 'Lỗi khi tải danh sách Nguồn SMM'
    } finally {
      loading.value = false
    }
  }

  const addProvider = async (data: any) => {
    loading.value = true
    try {
      await adminService.addProvider(data)
      await fetchProviders()
    } catch (err: any) {
      error.value = 'Có lỗi xảy ra khi thêm nguồn.'
      throw err
    } finally {
      loading.value = false
    }
  }

  const deleteProvider = async (id: number) => {
    if (!confirm('Bạn có chắc chắn muốn xoá nguồn này?')) return
    loading.value = true
    try {
      await adminService.deleteProvider(id)
      await fetchProviders()
    } catch (err: any) {
      error.value = 'Có lỗi xảy ra khi xoá nguồn.'
      throw err
    } finally {
      loading.value = false
    }
  }

  const toggleProviderStatus = async (provider: any) => {
    loading.value = true
    try {
      const updatedData = { ...provider, active: !provider.active }
      await adminService.updateProvider(provider.id, updatedData)
      await fetchProviders()
    } catch (err: any) {
      error.value = 'Có lỗi xảy ra khi thay đổi trạng thái nguồn.'
      throw err
    } finally {
      loading.value = false
    }
  }

  const checkBalance = async (id: number) => {
    loading.value = true
    try {
      const res = await adminService.checkProviderBalance(id)
      return res.data // {balance: '...', currency: '...'}
    } catch (err: any) {
      if (err.response && err.response.data && err.response.data.error) {
        throw new Error(err.response.data.error)
      }
      throw new Error('Lỗi không xác định khi kiểm tra số dư')
    } finally {
      loading.value = false
    }
  }

  return {
    providers,
    loading,
    error,
    fetchProviders,
    addProvider,
    deleteProvider,
    toggleProviderStatus,
    checkBalance
  }
}
