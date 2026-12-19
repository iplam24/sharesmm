<template>
  <div class="space-y-6 animate-fade-in-up">
    <div class="flex justify-between items-center">
      <div>
        <h2 class="text-xl font-semibold text-slate-900 dark:text-white">Quản lý Máy chủ VPS</h2>
        <p class="text-sm text-slate-500 mt-1">Lưu trữ thông tin máy chủ để triển khai dự án nhanh chóng</p>
      </div>
      <button @click="showAddModal = true" class="px-4 py-2 bg-black dark:bg-white text-white dark:text-black font-medium rounded-lg text-sm hover:bg-slate-800 dark:hover:bg-slate-200 transition-colors flex items-center gap-2">
        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="12" y1="5" x2="12" y2="19"></line><line x1="5" y1="12" x2="19" y2="12"></line></svg>
        Thêm máy chủ
      </button>
    </div>

    <!-- Server List -->
    <div v-if="store.savedServers && store.savedServers.length > 0" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
      <div v-for="(server, index) in store.savedServers" :key="index" class="bg-white dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-2xl p-5 hover:border-slate-300 dark:hover:border-slate-600 shadow-sm hover:shadow-md hover:-translate-y-1 transition-all duration-300 flex flex-col group relative overflow-hidden">
        <div class="flex items-start justify-between mb-4 relative z-10">
          <div class="w-12 h-12 rounded-xl bg-slate-100 dark:bg-[#1A1A1A] flex items-center justify-center">
            <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-slate-500 dark:text-slate-400"><rect x="4" y="4" width="16" height="16" rx="2" ry="2"></rect><rect x="9" y="9" width="6" height="6"></rect><line x1="9" y1="1" x2="9" y2="4"></line><line x1="15" y1="1" x2="15" y2="4"></line><line x1="9" y1="20" x2="9" y2="23"></line><line x1="15" y1="20" x2="15" y2="23"></line><line x1="20" y1="9" x2="23" y2="9"></line><line x1="20" y1="14" x2="23" y2="14"></line><line x1="1" y1="9" x2="4" y2="9"></line><line x1="1" y1="14" x2="4" y2="14"></line></svg>
          </div>
          <button @click="deleteServer(server.id)" class="text-slate-400 hover:text-red-500 opacity-0 group-hover:opacity-100 transition-opacity p-2 hover:bg-red-50 dark:hover:bg-red-500/10 rounded-lg">
            <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M3 6h18"></path><path d="M19 6v14c0 1-1 2-2 2H7c-1 0-2-1-2-2V6"></path><path d="M8 6V4c0-1 1-2 2-2h4c1 0 2 1 2 2v2"></path></svg>
          </button>
        </div>
        
        <h3 class="font-bold text-lg text-slate-900 dark:text-white mb-1.5 relative z-10">{{ server.name || 'Server Không tên' }}</h3>
        <p class="text-sm font-mono text-slate-500 dark:text-slate-400 mb-5 relative z-10 bg-slate-50 dark:bg-[#0A0A0A] self-start px-2.5 py-1 rounded-md border border-slate-200 dark:border-slate-800">{{ server.user }}@{{ server.ip }}</p>
        
        <div class="mt-auto pt-4 border-t border-slate-200 dark:border-slate-800 relative z-10 space-y-3">
          <div class="text-xs font-semibold text-slate-500 dark:text-slate-400 flex items-center gap-2">
            <span class="w-2 h-2 rounded-full bg-emerald-500"></span>
            Sẵn sàng kết nối SSH
          </div>
          <button
            @click="openMetrics(server)"
            class="w-full px-3 py-2 bg-slate-900 dark:bg-white text-white dark:text-black hover:bg-slate-800 dark:hover:bg-slate-200 rounded-lg text-sm font-semibold transition-colors flex items-center justify-center gap-2"
          >
            <svg xmlns="http://www.w3.org/2000/svg" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 12h-4l-3 9L9 3l-3 9H2"></path></svg>
            Xem Metrics
          </button>
        </div>
      </div>
    </div>
    
    <div v-else class="bg-white dark:bg-[#111] border border-dashed border-slate-300 dark:border-slate-700 rounded-xl p-12 text-center">
      <div class="w-16 h-16 bg-slate-50 dark:bg-[#1A1A1A] rounded-full flex items-center justify-center mx-auto mb-4">
        <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-slate-400"><rect x="4" y="4" width="16" height="16" rx="2" ry="2"></rect><rect x="9" y="9" width="6" height="6"></rect><line x1="9" y1="1" x2="9" y2="4"></line><line x1="15" y1="1" x2="15" y2="4"></line><line x1="9" y1="20" x2="9" y2="23"></line><line x1="15" y1="20" x2="15" y2="23"></line><line x1="20" y1="9" x2="23" y2="9"></line><line x1="20" y1="14" x2="23" y2="14"></line><line x1="1" y1="9" x2="4" y2="9"></line><line x1="1" y1="14" x2="4" y2="14"></line></svg>
      </div>
      <h3 class="text-lg font-medium text-slate-900 dark:text-white mb-2">Chưa có máy chủ nào</h3>
      <p class="text-slate-500 mb-6 text-sm max-w-md mx-auto">Bạn chưa lưu cấu hình VPS nào. Hãy thêm máy chủ mới để tiết kiệm thời gian khi deploy các dự án sau này.</p>
      <button @click="showAddModal = true" class="px-5 py-2.5 bg-black dark:bg-white text-white dark:text-black font-medium rounded-lg text-sm hover:bg-slate-800 dark:hover:bg-slate-200 transition-colors inline-flex items-center gap-2">
        Thêm máy chủ đầu tiên
      </button>
    </div>

    <!-- Add Server Modal -->
    <div v-if="showAddModal" class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm animate-fade-in">
      <div class="bg-white dark:bg-[#0A0A0A] rounded-2xl shadow-2xl w-full max-w-md overflow-hidden animate-fade-in-up">
        <div class="px-6 py-4 border-b border-slate-100 dark:border-slate-800 flex justify-between items-center">
          <h3 class="text-lg font-semibold text-slate-900 dark:text-white">Thêm máy chủ mới</h3>
          <button @click="showAddModal = false" class="text-slate-400 hover:text-slate-600 dark:hover:text-slate-200">
            <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>
          </button>
        </div>
        
        <form @submit.prevent="handleAddServer" class="p-6 space-y-4">
          <div>
            <label class="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1.5">Tên máy chủ (Tùy chọn)</label>
            <input v-model="newServer.name" type="text" placeholder="Ví dụ: Máy chủ Production" class="w-full px-4 py-2 bg-slate-50 dark:bg-[#111] border border-slate-200 dark:border-slate-800 rounded-lg text-sm focus:ring-2 focus:ring-black dark:focus:ring-white">
          </div>
          <div>
            <label class="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1.5">Địa chỉ IP / Hostname</label>
            <input v-model="newServer.ip" type="text" required placeholder="Ví dụ: 192.168.1.100" class="w-full px-4 py-2 bg-slate-50 dark:bg-[#111] border border-slate-200 dark:border-slate-800 rounded-lg text-sm focus:ring-2 focus:ring-black dark:focus:ring-white">
          </div>
          <div>
            <label class="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1.5">User</label>
            <input v-model="newServer.user" type="text" required placeholder="root" class="w-full px-4 py-2 bg-slate-50 dark:bg-[#111] border border-slate-200 dark:border-slate-800 rounded-lg text-sm focus:ring-2 focus:ring-black dark:focus:ring-white">
          </div>
          <div>
            <label class="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1.5">Password</label>
            <input v-model="newServer.password" type="password" required placeholder="Mật khẩu SSH" class="w-full px-4 py-2 bg-slate-50 dark:bg-[#111] border border-slate-200 dark:border-slate-800 rounded-lg text-sm focus:ring-2 focus:ring-black dark:focus:ring-white">
          </div>
          
          <div class="pt-4 flex justify-end gap-3">
            <button type="button" @click="showAddModal = false" class="px-4 py-2 text-sm font-medium text-slate-600 hover:bg-slate-100 dark:hover:bg-slate-800 rounded-lg transition-colors">
              Hủy
            </button>
            <button type="submit" :disabled="isSubmitting" class="px-5 py-2 bg-blue-600 hover:bg-blue-500 text-white text-sm font-medium rounded-lg transition-colors flex items-center gap-2 disabled:opacity-50">
              <svg v-if="isSubmitting" class="animate-spin h-4 w-4" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>
              Lưu máy chủ
            </button>
          </div>
        </form>
      </div>
    </div>

  </div>
</template>

<script setup>
import { ref, inject } from 'vue'
import { useDashboardStore } from '../../stores/useDashboardStore'
import { API_CONFIG } from '../../config/api.config.js'

const store = useDashboardStore()
const showAddModal = ref(false)
const isSubmitting = ref(false)
const newServer = ref({ name: '', ip: '', user: 'root', password: '' })
const openServerMetrics = inject('openServerMetrics', null)

const openMetrics = (server) => {
  if (store.tier !== 'enterprise') {
    store.showToast('Server Monitoring chỉ khả dụng cho gói Enterprise.', 'error')
    return
  }
  if (openServerMetrics) openServerMetrics(server)
}

const handleAddServer = async () => {
  isSubmitting.value = true
  await store.saveServer(newServer.value.ip, newServer.value.user, newServer.value.password, newServer.value.name)
  isSubmitting.value = false
  showAddModal.value = false
  newServer.value = { name: '', ip: '', user: 'root', password: '' }
}

const deleteServer = async (id) => {
  if (!id) return;
  if (!confirm('Bạn có chắc chắn muốn xóa máy chủ này khỏi danh sách?')) return;
  
  try {
    const res = await fetch(`${API_CONFIG.baseURL}/servers/${id}`, {
      method: 'DELETE',
      headers: { 'Authorization': `Bearer ${localStorage.getItem('authToken')}` }
    })
    if (res.ok) {
      store.fetchSavedServers()
    }
  } catch (e) {
    console.error(e)
  }
}
</script>
