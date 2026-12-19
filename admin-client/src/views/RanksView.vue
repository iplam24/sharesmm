<script setup lang="ts">
import { ref, onMounted } from 'vue'
import apiClient from '../services/apiClient'
import Swal from 'sweetalert2'

const ranks = ref<any>({ content: [], number: 0, totalPages: 0 })
const loading = ref(false)

const showModal = ref(false)
const form = ref({ id: null, name: '', minDeposit: 0, discountPercent: 0 })
const isEditing = ref(false)

const fetchRanks = async (page = 0, size = 20) => {
  loading.value = true
  try {
    const res = await apiClient.get(`/admin/ranks?page=${page}&size=${size}`)
    ranks.value = res.data
  } catch (err) {
    Swal.fire('Lỗi', 'Không thể tải danh sách cấp bậc', 'error')
  } finally {
    loading.value = false
  }
}

const openAddModal = () => {
  form.value = { id: null, name: '', minDeposit: 0, discountPercent: 0 }
  isEditing.value = false
  showModal.value = true
}

const openEditModal = (rank: any) => {
  form.value = { ...rank }
  isEditing.value = true
  showModal.value = true
}

const saveRank = async () => {
  try {
    if (isEditing.value) {
      await apiClient.put(`/admin/ranks/${form.value.id}`, form.value)
      Swal.fire({ title: 'Thành công', text: 'Đã cập nhật cấp bậc', icon: 'success', toast: true, position: 'top-end', showConfirmButton: false, timer: 1500, customClass: { popup: 'colored-toast' } })
    } else {
      await apiClient.post('/admin/ranks', form.value)
      Swal.fire({ title: 'Thành công', text: 'Đã thêm cấp bậc mới', icon: 'success', toast: true, position: 'top-end', showConfirmButton: false, timer: 1500, customClass: { popup: 'colored-toast' } })
    }
    showModal.value = false
    fetchRanks()
  } catch (err) {
    Swal.fire('Lỗi', 'Có lỗi xảy ra', 'error')
  }
}

const deleteRank = async (id: number) => {
  const result = await Swal.fire({
    title: 'Xóa cấp bậc?',
    text: "Hành động này không thể hoàn tác!",
    icon: 'warning',
    showCancelButton: true,
    confirmButtonColor: '#ef4444',
    cancelButtonColor: '#64748b',
    confirmButtonText: 'Đồng ý xóa',
    cancelButtonText: 'Hủy'
  })

  if (result.isConfirmed) {
    try {
      await apiClient.delete(`/admin/ranks/${id}`)
      fetchRanks()
      Swal.fire({ title: 'Đã xóa!', icon: 'success', toast: true, position: 'top-end', showConfirmButton: false, timer: 1500, customClass: { popup: 'colored-toast' } })
    } catch (err) {
      Swal.fire('Lỗi', 'Không thể xóa cấp bậc', 'error')
    }
  }
}

onMounted(() => {
  fetchRanks()
})
</script>

<template>
  <div class="space-y-6">
    <!-- Header Section -->
    <div class="bg-white/[0.02] backdrop-blur-xl p-6 rounded-2xl shadow-none border border-white/5 flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 relative overflow-hidden">
      <div class="absolute top-0 right-0 w-32 h-32 bg-amber-500/20 rounded-full blur-3xl -translate-y-1/2 translate-x-1/2"></div>
      <div>
        <h3 class="text-xl font-bold text-white flex items-center gap-2">
          <span class="text-amber-500">🏆</span> Cấu hình Cấp Bậc (Milestones)
        </h3>
        <p class="text-sm text-slate-500 mt-1">Quản lý các mốc nạp và ưu đãi cho người dùng VIP.</p>
      </div>
      <button @click="openAddModal" class="w-full sm:w-auto px-6 py-3 bg-gradient-to-r from-amber-500 to-orange-500 hover:from-amber-600 hover:to-orange-600 text-white font-bold rounded-xl transition-all shadow-[0_0_20px_rgba(0,0,0,0.5)] shadow-amber-500/30 flex items-center justify-center gap-2 hover:-translate-y-0.5">
        <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M10 5a1 1 0 011 1v3h3a1 1 0 110 2h-3v3a1 1 0 11-2 0v-3H6a1 1 0 110-2h3V6a1 1 0 011-1z" clip-rule="evenodd" /></svg>
        Thêm Cấp Bậc
      </button>
    </div>

    <!-- Data Table -->
    <div class="bg-white/[0.02] backdrop-blur-xl rounded-2xl shadow-none border border-white/5 overflow-hidden relative">
      <div v-if="loading" class="absolute inset-0 bg-white/5 backdrop-blur-sm z-10 flex items-center justify-center">
        <div class="bg-white/[0.02] backdrop-blur-xl p-4 rounded-xl shadow-[0_0_20px_rgba(0,0,0,0.5)] border border-white/5 flex items-center gap-3">
          <svg class="animate-spin h-6 w-6 text-indigo-600" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>
          <span class="font-bold text-white">Đang tải dữ liệu...</span>
        </div>
      </div>

      <div class="overflow-x-auto">
        <table class="w-full text-left border-collapse whitespace-nowrap md:whitespace-normal">
          <thead>
            <tr class="bg-white/5 text-slate-500 text-sm border-b border-white/5">
              <th class="p-4 font-bold uppercase tracking-wider text-xs">Tên Cấp Bậc</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs">Mốc Nạp Tối Thiểu</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs">Giảm Giá (%)</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs text-right w-48">Hành động</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="ranks?.content?.length === 0 && !loading">
              <td colspan="4" class="p-12 text-center">
                <div class="flex flex-col items-center justify-center text-slate-500">
                  <span class="text-4xl mb-3">🏅</span>
                  <p class="font-medium">Chưa có cấp bậc nào được thiết lập</p>
                </div>
              </td>
            </tr>
            <tr v-for="rank in ranks?.content" :key="rank.id" class="border-b border-slate-50 hover:bg-white/5 transition-colors group">
              <td class="p-4">
                <div class="flex items-center gap-3">
                  <div class="w-10 h-10 rounded-xl bg-gradient-to-br from-amber-100 to-orange-100 border border-amber-200 flex items-center justify-center text-amber-600 font-bold text-lg shadow-none">
                    {{ rank.name.charAt(0).toUpperCase() }}
                  </div>
                  <span class="font-bold text-white text-base">{{ rank.name }}</span>
                </div>
              </td>
              <td class="p-4">
                <span class="font-bold text-white bg-white/10 px-3 py-1.5 rounded-lg border border-white/10 text-sm inline-block shadow-none">
                  {{ Number(rank.minDeposit).toLocaleString() }} <span class="text-slate-500 text-xs font-normal">VNĐ</span>
                </span>
              </td>
              <td class="p-4">
                <span class="font-bold text-emerald-600 bg-emerald-500/20 px-3 py-1.5 rounded-lg border border-emerald-500/30 inline-block shadow-none">
                  - {{ rank.discountPercent }} <span class="text-emerald-500 text-xs">%</span>
                </span>
              </td>
              <td class="p-4 text-right">
                <div class="flex justify-end gap-2 opacity-100 sm:opacity-0 group-hover:opacity-100 transition-opacity">
                  <button @click="openEditModal(rank)" class="px-4 py-2 text-xs font-bold text-indigo-600 bg-indigo-500/20 hover:bg-indigo-100 rounded-lg transition-colors border border-indigo-500/30 flex items-center gap-1 shadow-none">
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-3.5 w-3.5" viewBox="0 0 20 20" fill="currentColor"><path d="M13.586 3.586a2 2 0 112.828 2.828l-.793.793-2.828-2.828.793-.793zM11.379 5.793L3 14.172V17h2.828l8.38-8.379-2.83-2.828z" /></svg>
                    Sửa
                  </button>
                  <button @click="deleteRank(rank.id)" class="px-4 py-2 text-xs font-bold text-red-600 bg-red-500/20 hover:bg-red-100 rounded-lg transition-colors border border-red-500/30 flex items-center gap-1 shadow-none">
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-3.5 w-3.5" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M9 2a1 1 0 00-.894.553L7.382 4H4a1 1 0 000 2v10a2 2 0 002 2h8a2 2 0 002-2V6a1 1 0 100-2h-3.382l-.724-1.447A1 1 0 0011 2H9zM7 8a1 1 0 012 0v6a1 1 0 11-2 0V8zm5-1a1 1 0 00-1 1v6a1 1 0 102 0V8a1 1 0 00-1-1z" clip-rule="evenodd" /></svg>
                    Xóa
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Modal -->
    <transition name="modal">
      <div v-if="showModal" class="fixed inset-0 z-[100] flex items-center justify-center p-4 sm:p-0">
        <div class="absolute inset-0 bg-slate-900/40 backdrop-blur-sm transition-opacity" @click="showModal = false"></div>
        
        <div class="modal-content bg-white/[0.02] backdrop-blur-xl rounded-3xl w-full max-w-md shadow-2xl overflow-hidden relative z-10 transform transition-all">
          <div class="p-6 border-b border-white/5 bg-black/20">
            <h3 class="text-xl font-bold text-white flex items-center gap-2">
              <span class="p-2 bg-indigo-100 text-indigo-600 rounded-lg">{{ isEditing ? '✏️' : '✨' }}</span>
              {{ isEditing ? 'Chỉnh sửa Cấp Bậc' : 'Tạo Cấp Bậc Mới' }}
            </h3>
          </div>
          
          <div class="p-6 space-y-5">
            <div>
              <label class="block text-sm font-bold text-white mb-2">Tên Cấp Bậc</label>
              <input type="text" v-model="form.name" class="w-full p-3 bg-white/5 border-2 border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 focus:bg-white/[0.05] outline-none transition-all" placeholder="Đại lý, Tổng kho, VIP 1...">
            </div>
            
            <div>
              <label class="block text-sm font-bold text-white mb-2">Mốc Nạp Tối Thiểu (VNĐ)</label>
              <div class="relative">
                <span class="absolute left-4 top-1/2 -translate-y-1/2 text-slate-500 font-medium">₫</span>
                <input type="number" v-model="form.minDeposit" class="w-full pl-8 p-3 bg-white/5 border-2 border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 focus:bg-white/[0.05] outline-none transition-all font-bold text-lg text-white" min="0">
              </div>
            </div>

            <div>
              <label class="block text-sm font-bold text-white mb-2">Giảm Giá Cước (%)</label>
              <div class="relative">
                <input type="number" step="0.01" v-model="form.discountPercent" class="w-full pr-8 p-3 bg-white/5 border-2 border-white/10 rounded-xl focus:ring-2 focus:ring-emerald-500 focus:border-emerald-500 focus:bg-white/[0.05] outline-none transition-all font-bold text-lg text-emerald-600" min="0" max="100">
                <span class="absolute right-4 top-1/2 -translate-y-1/2 text-slate-500 font-bold">%</span>
              </div>
              <p class="text-[10px] text-slate-500 mt-1.5 ml-1">Người dùng đạt cấp này sẽ được giảm {{ form.discountPercent || 0 }}% khi mua dịch vụ.</p>
            </div>
          </div>

          <div class="p-6 border-t border-white/5 flex justify-end gap-3 bg-black/20">
            <button @click="showModal = false" class="px-5 py-2.5 font-bold text-slate-300 bg-white/[0.02] backdrop-blur-xl border border-white/10 hover:bg-white/5 rounded-xl transition-colors shadow-none">Hủy bỏ</button>
            <button @click="saveRank" class="px-6 py-2.5 font-bold text-white bg-gradient-to-r from-indigo-500 to-purple-500 hover:from-indigo-600 hover:to-purple-600 rounded-xl transition-all shadow-[0_0_20px_rgba(0,0,0,0.5)] shadow-indigo-500/30 hover:-translate-y-0.5">Xác nhận Lưu</button>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<style>
.modal-enter-active,
.modal-leave-active {
  transition: opacity 0.3s ease;
}

.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}

.modal-enter-active .modal-content,
.modal-leave-active .modal-content {
  transition: transform 0.3s cubic-bezier(0.16, 1, 0.3, 1);
}

.modal-enter-from .modal-content,
.modal-leave-to .modal-content {
  transform: scale(0.95) translateY(10px);
}

.colored-toast.swal2-icon-success {
  background-color: #f0fdf4 !important;
  color: #166534 !important;
}
</style>
