<script setup lang="ts">
import { ref, onMounted } from 'vue'
import apiClient from '../services/apiClient'
import Swal from 'sweetalert2'

const networks = ref<any>({ content: [], number: 0, totalPages: 0 })
const loading = ref(false)
const savingId = ref<number | null>(null)

const fetchNetworks = async (page = 0, size = 20) => {
  loading.value = true
  try {
    const res = await apiClient.get(`/admin/networks?page=${page}&size=${size}`)
    networks.value = res.data
    if (networks.value.content) {
      networks.value.content.sort((a: any, b: any) => a.sortOrder - b.sortOrder)
    }
  } catch (err: any) {
    Swal.fire('Lỗi', 'Không thể tải danh sách mạng xã hội', 'error')
  } finally {
    loading.value = false
  }
}

const saveNetwork = async (net: any) => {
  savingId.value = net.id
  try {
    await apiClient.put(`/admin/networks/${net.id}`, {
      sortOrder: net.sortOrder,
      imageUrl: net.imageUrl
    })
    Swal.fire({
      title: 'Đã lưu thành công!',
      icon: 'success',
      toast: true,
      position: 'top-end',
      showConfirmButton: false,
      timer: 1500,
      customClass: {
        popup: 'colored-toast'
      }
    })
  } catch (err: any) {
    Swal.fire('Lỗi', 'Không thể lưu. Vui lòng thử lại!', 'error')
  } finally {
    savingId.value = null
  }
}

const uploadingId = ref<number | null>(null)

const handleUpload = async (event: Event, net: any) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return

  const formData = new FormData()
  formData.append('file', file)
  
  uploadingId.value = net.id
  try {
    const res = await apiClient.post('/admin/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    
    // Dùng URL tĩnh trả về từ server, kèm domain nếu cần.
    // Nếu front-end và back-end khác port thì lấy VITE_API_URL nối vào:
    const baseUrl = import.meta.env.VITE_API_URL?.replace('/api', '') || 'http://localhost:8080'
    net.imageUrl = baseUrl + res.data.url
    
    Swal.fire({
      title: 'Tải ảnh lên thành công! Nhớ bấm Lưu',
      icon: 'success',
      toast: true,
      position: 'top-end',
      showConfirmButton: false,
      timer: 2000,
      customClass: { popup: 'colored-toast' }
    })
  } catch (err: any) {
    Swal.fire('Lỗi', err.response?.data?.error || 'Không thể tải ảnh lên', 'error')
  } finally {
    uploadingId.value = null
    target.value = ''
  }
}

onMounted(() => {
  fetchNetworks()
})
</script>

<template>
  <div class="space-y-6">
    <!-- Header Section -->
    <div class="bg-white/[0.02] backdrop-blur-xl p-6 rounded-2xl shadow-none border border-white/5 flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 relative overflow-hidden">
      <div class="absolute top-0 right-0 w-32 h-32 bg-pink-50 rounded-full blur-3xl -translate-y-1/2 translate-x-1/2"></div>
      <div>
        <h3 class="text-xl font-bold text-white flex items-center gap-2">
          <span class="text-pink-500">🌐</span> Cấu Hình Mạng Xã Hội
        </h3>
        <p class="text-sm text-slate-500 mt-1">Sắp xếp vị trí và cài đặt icon (GIF/PNG) cho các nền tảng.</p>
      </div>
      <button @click="fetchNetworks(0)" :disabled="loading" class="w-full sm:w-auto px-5 py-2.5 bg-white/[0.02] backdrop-blur-xl hover:bg-white/5 text-white font-semibold rounded-xl border border-white/10 transition-all shadow-none flex items-center justify-center gap-2 disabled:opacity-50">
        <svg v-if="loading" class="animate-spin h-4 w-4" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>
        <svg v-else xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M4 2a1 1 0 011 1v2.101a7.002 7.002 0 0111.601 2.566 1 1 0 11-1.885.666A5.002 5.002 0 005.999 7H9a1 1 0 010 2H4a1 1 0 01-1-1V3a1 1 0 011-1zm.008 9.057a1 1 0 011.276.61A5.002 5.002 0 0014.001 13H11a1 1 0 110-2h5a1 1 0 011 1v5a1 1 0 11-2 0v-2.101a7.002 7.002 0 01-11.601-2.566 1 1 0 01.61-1.276z" clip-rule="evenodd" /></svg>
        Làm mới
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
              <th class="p-4 font-bold uppercase tracking-wider text-xs w-16 text-center">ID</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs">Tên MXH</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs w-32">Thứ Tự</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs">Link Ảnh (URL/GIF)</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs w-32 text-center">Preview</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs w-32 text-right">Hành Động</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="networks?.content?.length === 0 && !loading">
              <td colspan="6" class="p-12 text-center text-slate-500">Không tìm thấy nền tảng nào</td>
            </tr>
            <tr v-for="net in networks?.content" :key="net.id" class="border-b border-slate-50 hover:bg-white/5 transition-colors group">
              <td class="p-4 text-center font-bold text-slate-500 font-mono text-xs">#{{ net.id }}</td>
              <td class="p-4">
                <div class="font-bold text-white">{{ net.name }}</div>
              </td>
              <td class="p-4">
                <input type="number" v-model="net.sortOrder" class="w-full p-2 border-2 border-white/10 rounded-xl outline-none focus:border-indigo-500 focus:bg-white/[0.05] bg-white/5 transition-colors text-center font-bold text-white">
              </td>
              <td class="p-4">
                <div class="flex items-center gap-2">
                  <input type="text" v-model="net.imageUrl" placeholder="https://..." class="flex-1 w-full p-2 border-2 border-white/10 rounded-xl outline-none focus:border-indigo-500 focus:bg-white/[0.05] bg-white/5 transition-colors text-sm font-medium text-slate-300">
                  <input type="file" :id="'upload-' + net.id" class="hidden" accept="image/*" @change="(e) => handleUpload(e, net)">
                  <label :for="'upload-' + net.id" class="cursor-pointer px-3 py-2 bg-white/5 border border-white/10 rounded-xl hover:bg-white/10 flex items-center justify-center text-slate-300 transition-colors" title="Tải ảnh lên">
                    <svg v-if="uploadingId === net.id" class="animate-spin h-4 w-4" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>
                    <svg v-else class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-8l-4-4m0 0L8 8m4-4v12"></path></svg>
                  </label>
                </div>
              </td>
              <td class="p-4 text-center">
                <div class="w-12 h-12 mx-auto rounded-xl border border-white/10 bg-white/[0.02] backdrop-blur-xl shadow-none flex items-center justify-center p-1 overflow-hidden">
                  <img v-if="net.imageUrl" :src="net.imageUrl" class="w-full h-full object-contain" @error="(e) => (e.target as HTMLImageElement).src = 'https://via.placeholder.com/48?text=Lỗi'">
                  <span v-else class="text-[10px] text-slate-500 font-bold uppercase">Trống</span>
                </div>
              </td>
              <td class="p-4 text-right">
                <button @click="saveNetwork(net)" :disabled="savingId === net.id" class="px-5 py-2.5 bg-gradient-to-r from-indigo-500 to-purple-500 hover:from-indigo-600 hover:to-purple-600 text-white font-bold rounded-xl transition-all shadow-md shadow-indigo-500/20 disabled:opacity-70 flex items-center justify-center gap-2 ml-auto">
                  <svg v-if="savingId === net.id" class="animate-spin h-4 w-4 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>
                  <span>{{ savingId === net.id ? 'Đang lưu...' : 'Lưu' }}</span>
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Phân trang -->
      <div class="p-4 border-t border-white/5 flex flex-col sm:flex-row justify-between items-center gap-4 bg-black/20">
        <span class="text-sm text-slate-500 font-medium">Trang <span class="text-white font-bold">{{ (networks?.number || 0) + 1 }}</span> / {{ networks?.totalPages || 1 }}</span>
        <div class="flex gap-2 w-full sm:w-auto">
          <button @click="fetchNetworks(networks.number - 1)" :disabled="!networks || networks.number === 0 || loading" class="flex-1 sm:flex-none px-4 py-2 border border-white/10 rounded-xl bg-white/[0.02] backdrop-blur-xl hover:bg-white/5 disabled:opacity-50 text-sm font-bold text-slate-300 transition-colors shadow-none">« Trước</button>
          <button @click="fetchNetworks(networks.number + 1)" :disabled="!networks || networks.number >= (networks.totalPages - 1) || networks.totalPages === 0 || loading" class="flex-1 sm:flex-none px-4 py-2 border border-white/10 rounded-xl bg-white/[0.02] backdrop-blur-xl hover:bg-white/5 disabled:opacity-50 text-sm font-bold text-slate-300 transition-colors shadow-none">Sau »</button>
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
