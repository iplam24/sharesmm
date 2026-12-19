<template>
  <div class="max-w-4xl mx-auto space-y-6 animate-fade-in-up">
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-2xl font-bold text-slate-900 dark:text-white">Quản lý Nginx & SSL</h2>
      <button @click="openNginxModal" class="px-5 py-2.5 bg-gradient-to-r from-blue-600 to-indigo-600 hover:from-blue-500 hover:to-indigo-500 text-white font-medium rounded-xl transition-all shadow-lg shadow-blue-500/30 hover:shadow-blue-500/50 transform hover:scale-[1.02] flex items-center gap-2">
        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="12" y1="5" x2="12" y2="19"></line><line x1="5" y1="12" x2="19" y2="12"></line></svg>
        Tạo Cấu hình Mới
      </button>
    </div>

    <!-- Danh sách cấu hình từ Database -->
    <div class="bg-white dark:bg-[#111111] p-6 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm mb-6">
      <div class="flex items-center justify-between mb-4">
        <h3 class="text-lg font-bold text-slate-900 dark:text-white flex items-center gap-2">
          <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-blue-500"><path d="M12 2v20M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"></path></svg>
          Cấu hình đã lưu
        </h3>
        <button @click="fetchNginxConfigs" :disabled="isFetchingConfigs" class="p-2 text-slate-500 hover:text-blue-600 hover:bg-blue-50 dark:hover:bg-blue-900/20 rounded-xl transition-colors" title="Làm mới">
          <svg :class="{'animate-spin': isFetchingConfigs}" xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 2v6h-6"></path><path d="M3 12a9 9 0 0 1 15-6.7L21 8"></path><path d="M3 22v-6h6"></path><path d="M21 12a9 9 0 0 1-15 6.7L3 16"></path></svg>
        </button>
      </div>
      
      <div v-if="fetchError" class="text-sm text-red-500 mb-4 p-3 bg-red-50 dark:bg-red-500/10 border border-red-200 dark:border-red-500/20 rounded-xl">{{ fetchError }}</div>

      <div class="overflow-x-auto rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-[#111111]">
        <table class="w-full text-left border-collapse">
          <thead>
            <tr class="bg-slate-50 dark:bg-[#0A0A0A] border-b border-slate-200 dark:border-slate-800">
              <th class="py-3.5 px-4 text-xs font-bold text-slate-500 uppercase tracking-wider">Tên miền</th>
              <th class="py-3.5 px-4 text-xs font-bold text-slate-500 uppercase tracking-wider">Máy chủ (IP)</th>
              <th class="py-3.5 px-4 text-xs font-bold text-slate-500 uppercase tracking-wider">Trạng thái SSL</th>
              <th class="py-3.5 px-4 text-xs font-bold text-slate-500 uppercase tracking-wider text-right">Thao tác</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-slate-200/60 dark:divide-white/10">
            <tr v-if="nginxConfigsList.length === 0 && !isFetchingConfigs">
              <td colspan="4" class="py-12 text-center text-slate-500 dark:text-slate-400 font-medium">
                Chưa có cấu hình Nginx nào được lưu.
              </td>
            </tr>
            <tr v-for="(conf, idx) in nginxConfigsList" :key="idx" class="hover:bg-slate-50/50 dark:hover:bg-white/5 transition-colors group">
              <td class="py-4 px-4 font-bold text-slate-900 dark:text-white">
                <a :href="'http://' + conf.domain" target="_blank" class="hover:text-blue-500 transition-colors flex items-center gap-2">
                  {{ conf.domain }}
                  <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="opacity-0 group-hover:opacity-100 transition-opacity text-blue-500"><path d="M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6"></path><polyline points="15 3 21 3 21 9"></polyline><line x1="10" y1="14" x2="21" y2="3"></line></svg>
                </a>
              </td>
              <td class="py-4 px-4 text-sm font-mono text-slate-600 dark:text-slate-300">
                <span class="px-2 py-1 bg-slate-100 dark:bg-black/30 rounded-md">{{ conf.vpsIp }}</span>
              </td>
              <td class="py-4 px-4">
                <span v-if="conf.sslEnabled" class="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-bold bg-emerald-100 dark:bg-emerald-500/20 text-emerald-700 dark:text-emerald-400 border border-emerald-200 dark:border-emerald-500/30">
                  <span class="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-pulse"></span>
                  Đã cài SSL
                </span>
                <span v-else class="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-bold bg-slate-100 dark:bg-slate-800 text-slate-600 dark:text-slate-400 border border-slate-200 dark:border-slate-700">
                  HTTP (Port 80)
                </span>
              </td>
              <td class="py-4 px-4 text-right flex justify-end gap-2">
                <button @click="editConfig(conf)" class="text-blue-600 hover:bg-blue-50 dark:text-blue-400 dark:hover:bg-blue-500/10 px-3 py-1.5 rounded-lg transition-colors text-sm font-bold border border-transparent hover:border-blue-200 dark:hover:border-blue-500/30">Sửa</button>
                <button @click="deleteConfig(conf)" class="text-rose-500 hover:bg-rose-50 dark:hover:bg-rose-500/10 px-3 py-1.5 rounded-lg transition-colors text-sm font-bold border border-transparent hover:border-rose-200 dark:hover:border-rose-500/30">Xoá</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useDashboardStore } from '../../stores/useDashboardStore'
import { API_CONFIG } from '../../config/api.config.js'

const store = useDashboardStore()
const isFetchingConfigs = ref(false)
const nginxConfigsList = ref([])
const fetchError = ref('')

const openNginxModal = () => {
  store.nginxVpsIp = ''
  store.nginxVpsUser = 'root'
  store.nginxVpsPassword = ''
  store.nginxDomain = ''
  store.nginxRoutes = [{ path: '/', port: '', isSocket: false, isCors: false }]
  store.nginxLogs = []
  store.nginxEnableSsl = false
  store.nginxWizardStep = 1
  store.showNginxModal = true
}

const editConfig = (conf) => {
  store.nginxVpsIp = conf.vpsIp
  store.nginxVpsUser = conf.vpsUser || 'root'
  store.nginxVpsPassword = conf.vpsPassword || ''
  store.nginxDomain = conf.domain
  try {
    store.nginxRoutes = JSON.parse(conf.routes)
  } catch(e) {
    store.nginxRoutes = [{ path: '/', port: '', isSocket: false, isCors: false }]
  }
  store.nginxEnableSsl = conf.sslEnabled
  store.nginxWizardStep = 1
  store.showNginxModal = true
}

const fetchNginxConfigs = async () => {
  isFetchingConfigs.value = true
  fetchError.value = ''
  
  try {
    const res = await fetch(`${API_CONFIG.baseURL}/nginx/saved-configs`, {
      method: 'GET',
      headers: { 'Authorization': `Bearer ${localStorage.getItem('authToken')}` }
    })
    
    const data = await res.json()
    if (res.ok) {
      nginxConfigsList.value = data
    } else {
      fetchError.value = data.error || 'Lỗi khi lấy danh sách cấu hình'
    }
  } catch (e) {
    fetchError.value = 'Lỗi kết nối: ' + e.message
  }
  
  isFetchingConfigs.value = false
}

const deleteConfig = async (conf) => {
  if (!confirm(`Bạn có chắc chắn muốn xoá cấu hình Nginx của tên miền ${conf.domain} trên máy chủ ${conf.vpsIp} không?`)) return
  
  try {
    const res = await fetch(`${API_CONFIG.baseURL}/nginx/delete`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${localStorage.getItem('authToken')}` },
      body: JSON.stringify({
        vpsIp: conf.vpsIp,
        vpsUser: conf.vpsUser,
        vpsPassword: conf.vpsPassword,
        domain: conf.domain
      })
    })
    
    const data = await res.json()
    if (res.ok) {
      alert('Đã xoá cấu hình thành công')
      fetchNginxConfigs() // Reload list
    } else {
      alert('Lỗi: ' + data.error)
    }
  } catch (e) {
    alert('Lỗi kết nối: ' + e.message)
  }
}

onMounted(() => {
  fetchNginxConfigs()
})
</script>
