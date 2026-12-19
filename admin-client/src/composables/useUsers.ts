import { ref } from 'vue'
import { adminService } from '../services/adminService'

export function useUsers() {
  const users = ref<any>({ content: [], number: 0, totalPages: 0 })
  const loading = ref(false)
  const error = ref('')

  const fetchUsers = async (page = 0, size = 20) => {
    loading.value = true
    try {
      const res = await adminService.getUsers(page, size)
      users.value = res.data
    } catch (err: any) {
      error.value = 'Lỗi khi tải danh sách User'
    } finally {
      loading.value = false
    }
  }

  const deleteUser = async (id: number) => {
    if (!confirm('Bạn có chắc chắn muốn xoá user này?')) return
    loading.value = true
    try {
      await adminService.deleteUser(id)
      await fetchUsers()
    } catch (err: any) {
      error.value = 'Có lỗi xảy ra khi xoá user.'
      throw err
    } finally {
      loading.value = false
    }
  }

  const toggleBan = async (id: number) => {
    loading.value = true
    try {
      await adminService.toggleBanUser(id)
      await fetchUsers(users.value.number, 20)
    } catch (err: any) {
      error.value = 'Lỗi khi thay đổi trạng thái khoá tài khoản.'
      throw err
    } finally {
      loading.value = false
    }
  }

  const modifyBalance = async (id: number, amount: number, type: 'ADD' | 'DEDUCT', isDeposit: boolean, description: string) => {
    loading.value = true
    try {
      await adminService.modifyBalance(id, amount, type, isDeposit, description)
      await fetchUsers(users.value.number, 20)
    } catch (err: any) {
      error.value = 'Lỗi khi thay đổi số dư.'
      throw err
    } finally {
      loading.value = false
    }
  }

  const updateBonus = async (id: number, percent: number) => {
    loading.value = true
    try {
      await adminService.updateUserBonus(id, percent)
      await fetchUsers(users.value.number, 20)
    } catch (err: any) {
      error.value = 'Lỗi khi cập nhật phần trăm khuyến mãi.'
      throw err
    } finally {
      loading.value = false
    }
  }

  const getUserOrders = async (id: number, page = 0, size = 10) => {
    loading.value = true
    try {
      const res = await adminService.getUserOrders(id, page, size)
      return res.data
    } catch (err: any) {
      error.value = 'Lỗi khi tải đơn hàng của người dùng.'
      throw err
    } finally {
      loading.value = false
    }
  }

  const getUserApiKey = async (id: number) => {
    loading.value = true
    try {
      const res = await adminService.getUserApiKey(id)
      return res.data.apiKey
    } catch (err: any) {
      error.value = 'Lỗi khi tải API Key của người dùng.'
      throw err
    } finally {
      loading.value = false
    }
  }

  const generateUserApiKey = async (id: number) => {
    loading.value = true
    try {
      const res = await adminService.generateUserApiKey(id)
      return res.data.apiKey
    } catch (err: any) {
      error.value = 'Lỗi khi tạo mới API Key cho người dùng.'
      throw err
    } finally {
      loading.value = false
    }
  }

  return {
    users,
    loading,
    error,
    fetchUsers,
    deleteUser,
    toggleBan,
    modifyBalance,
    updateBonus,
    getUserOrders,
    getUserApiKey,
    generateUserApiKey
  }
}
