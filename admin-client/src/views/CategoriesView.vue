<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import apiClient from '../services/apiClient'
import Swal from 'sweetalert2'

const categories = ref<any>({ content: [], number: 0, totalPages: 0 })
const loading = ref(false)
const savingId = ref<number | null>(null)

const networks = ref<any[]>([])
const selectedNetwork = ref('')

const fetchNetworks = async () => {
  try {
    const res = await apiClient.get('/admin/services/networks')
    networks.value = res.data
  } catch (err: any) {
    console.error('Không thể tải danh sách mạng xã hội', err)
  }
}

const fetchCategories = async (page = 0, size = 20) => {
  loading.value = true
  try {
    let url = `/admin/categories?page=${page}&size=${size}`
    if (selectedNetwork.value) {
      url += `&network=${encodeURIComponent(selectedNetwork.value)}`
    }
    const res = await apiClient.get(url)
    categories.value = res.data
    if (categories.value.content) {
      categories.value.content.sort((a: any, b: any) => {
        if (a.networkName === b.networkName) {
          return a.sortOrder - b.sortOrder
        }
        return a.networkName.localeCompare(b.networkName)
      })
    }
  } catch (err: any) {
    Swal.fire('Lỗi', 'Không thể tải danh sách đề mục', 'error')
  } finally {
    loading.value = false
  }
}

const saveCategory = async (cat: any) => {
  savingId.value = cat.id
  try {
    await apiClient.put(`/admin/categories/${cat.id}`, {
      sortOrder: cat.sortOrder,
      active: cat.active
    })
    Swal.fire({
      title: 'Đã lưu thành công!',
      icon: 'success',
      toast: true,
      position: 'top-end',
      showConfirmButton: false,
      timer: 1500,
      customClass: { popup: 'colored-toast' }
    })
  } catch (err: any) {
    Swal.fire('Lỗi', 'Không thể lưu. Vui lòng thử lại!', 'error')
  } finally {
    savingId.value = null
  }
}

watch(selectedNetwork, () => {
  fetchCategories(0, 20)
})

onMounted(async () => {
  await fetchNetworks()
  fetchCategories()
})
</script>

<template>
  <div class="space-y-6">
    <!-- Header Section -->
    <div class="bg-white/[0.02] backdrop-blur-xl p-6 rounded-2xl shadow-none border border-white/5 flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 relative overflow-hidden">
      <div class="absolute top-0 right-0 w-32 h-32 bg-purple-50 rounded-full blur-3xl -translate-y-1/2 translate-x-1/2"></div>
      <div>
        <h3 class="text-xl font-bold text-white flex items-center gap-2">
          <span class="text-purple-500">📁</span> Quản Lý Đề Mục
        </h3>
        <p class="text-sm text-slate-500 mt-1">Sắp xếp thứ tự và ẩn/hiện các chuyên mục dịch vụ.</p>
      </div>
      <div class="w-full sm:w-auto flex flex-col sm:flex-row gap-3 items-center">
        <div class="relative w-full sm:w-auto">
          <select v-model="selectedNetwork" class="w-full appearance-none pl-4 pr-10 py-2.5 bg-white/5 border border-white/10 hover:border-purple-300 rounded-xl outline-none focus:ring-2 focus:ring-purple-500 transition-all font-medium text-white min-w-[200px]">
            <option value="" class="bg-[#0b1120] text-white">Tất cả MXH</option>
            <option v-for="net in networks" :key="net" :value="net" class="bg-[#0b1120] text-white">{{ net }}</option>
          </select>
          <div class="absolute inset-y-0 right-0 flex items-center pr-3 pointer-events-none text-slate-500">
            <svg class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M5.293 7.293a1 1 0 011.414 0L10 10.586l3.293-3.293a1 1 0 111.414 1.414l-4 4a1 1 0 01-1.414 0l-4-4a1 1 0 010-1.414z" clip-rule="evenodd" /></svg>
          </div>
        </div>
      </div>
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
              <th class="p-4 font-bold uppercase tracking-wider text-xs w-16 text-center">ID</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs min-w-[200px]">Tên Đề Mục</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs w-48">Thuộc MXH</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs w-32">Thứ Tự</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs w-32 text-center">Trạng Thái</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs w-32 text-right">Hành Động</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="categories?.content?.length === 0 && !loading">
              <td colspan="6" class="p-12 text-center text-slate-500">Không tìm thấy đề mục nào</td>
            </tr>
            <tr v-for="cat in categories?.content" :key="cat.id" :class="['border-b border-slate-50 hover:bg-white/5 transition-colors group', !cat.active ? 'opacity-60 bg-black/20' : '']">
              <td class="p-4 text-center font-bold text-slate-500 font-mono text-xs">#{{ cat.id }}</td>
              <td class="p-4">
                <div class="font-bold text-white line-clamp-2">{{ cat.name }}</div>
              </td>
              <td class="p-4">
                <span class="px-2.5 py-1 bg-purple-50 text-purple-700 border border-purple-100 rounded-lg text-xs font-bold uppercase tracking-wider">{{ cat.networkName }}</span>
              </td>
              <td class="p-4">
                <input type="number" v-model="cat.sortOrder" class="w-full p-2 border-2 border-white/10 rounded-xl outline-none focus:border-indigo-500 focus:bg-white/[0.05] bg-white/5 transition-colors text-center font-bold text-white">
              </td>
              <td class="p-4 text-center">
                <button @click="cat.active = !cat.active; saveCategory(cat)" :class="['px-3 py-1.5 rounded-xl text-[10px] uppercase tracking-wider font-bold transition-all border shadow-none w-full', cat.active ? 'bg-emerald-500/20 text-emerald-700 border-emerald-200 hover:bg-emerald-100' : 'bg-white/10 text-slate-500 border-white/10 hover:bg-white/20']">
                  {{ cat.active ? 'Đang hiện' : 'Đang ẩn' }}
                </button>
              </td>
              <td class="p-4 text-right">
                <button @click="saveCategory(cat)" :disabled="savingId === cat.id" class="px-5 py-2.5 bg-gradient-to-r from-purple-500 to-indigo-500 hover:from-purple-600 hover:to-indigo-600 text-white font-bold rounded-xl transition-all shadow-md shadow-purple-500/20 disabled:opacity-70 flex items-center justify-center gap-2 ml-auto">
                  <svg v-if="savingId === cat.id" class="animate-spin h-4 w-4 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>
                  <span>{{ savingId === cat.id ? 'Đang lưu...' : 'Lưu' }}</span>
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Phân trang -->
      <div class="p-4 border-t border-white/5 flex flex-col sm:flex-row justify-between items-center gap-4 bg-black/20">
        <span class="text-sm text-slate-500 font-medium">Trang <span class="text-white font-bold">{{ (categories?.number || 0) + 1 }}</span> / {{ categories?.totalPages || 1 }}</span>
        <div class="flex gap-2 w-full sm:w-auto">
          <button @click="fetchCategories(categories.number - 1)" :disabled="!categories || categories.number === 0 || loading" class="flex-1 sm:flex-none px-4 py-2 border border-white/10 rounded-xl bg-white/[0.02] backdrop-blur-xl hover:bg-white/5 disabled:opacity-50 text-sm font-bold text-slate-300 transition-colors shadow-none">« Trước</button>
          <button @click="fetchCategories(categories.number + 1)" :disabled="!categories || categories.number >= (categories.totalPages - 1) || categories.totalPages === 0 || loading" class="flex-1 sm:flex-none px-4 py-2 border border-white/10 rounded-xl bg-white/[0.02] backdrop-blur-xl hover:bg-white/5 disabled:opacity-50 text-sm font-bold text-slate-300 transition-colors shadow-none">Sau »</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style>
.colored-toast.swal2-icon-success {
  background-color: #f0fdf4 !important;
  color: #166534 !important;
}
</style>
