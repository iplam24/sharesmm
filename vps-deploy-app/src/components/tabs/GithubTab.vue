<template>
  <div>
    <div v-if="store.error" class="mb-6 p-4 bg-red-50 dark:bg-red-900/10 border border-red-200 dark:border-red-900/30 rounded-lg text-red-600 dark:text-red-400 text-sm">
      {{ store.error }}
    </div>

    <!-- State: Not Linked -->
    <div v-if="!store.isLinked" class="flex flex-col items-center justify-center p-12 border border-dashed border-slate-300 dark:border-slate-700 rounded-xl bg-white/50 dark:bg-[#111111]/50">
      <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" class="text-slate-400 mb-4">
        <path d="M15 22v-4a4.8 4.8 0 0 0-1-3.5c3 0 6-2 6-5.5.08-1.25-.27-2.48-1-3.5.28-1.15.28-2.35 0-3.5 0 0-1 0-3 1.5-2.64-.5-5.36-.5-8 0C6 2 5 2 5 2c-.3 1.15-.3 2.35 0 3.5A5.403 5.403 0 0 0 4 9c0 3.5 3 5.5 6 5.5-.39.49-.68 1.05-.85 1.65-.17.6-.22 1.23-.15 1.85v4"></path>
        <path d="M9 18c-4.51 2-5-2-7-2"></path>
      </svg>
      <h3 class="text-lg font-semibold text-slate-900 dark:text-white mb-2">Chưa kết nối GitHub</h3>
      <p class="text-slate-500 text-center max-w-md mb-6">Kết nối tài khoản GitHub của bạn để cho phép hệ thống tự động tải mã nguồn và cấu hình môi trường.</p>
      <button @click="linkGitHub" class="px-6 py-2.5 bg-black dark:bg-white text-white dark:text-black hover:bg-slate-800 dark:hover:bg-slate-200 font-medium rounded-md transition-colors shadow-sm">
        Kết nối GitHub
      </button>
    </div>

    <!-- State: Loading -->
    <div v-else-if="store.loading" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
      <div v-for="i in 6" :key="i" class="h-36 bg-slate-100 dark:bg-[#111111] animate-pulse rounded-2xl border border-slate-200 dark:border-slate-800"></div>
    </div>

    <!-- State: Repos List -->
    <div v-else>
      <div class="mb-6 relative">
        <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
          <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-slate-400"><circle cx="11" cy="11" r="8"></circle><line x1="21" y1="21" x2="16.65" y2="16.65"></line></svg>
        </div>
        <input 
          v-model="searchQuery" 
          type="text" 
          placeholder="Tìm kiếm repository..." 
          class="block w-full pl-10 pr-3 py-2.5 border border-slate-200 dark:border-slate-800 rounded-xl leading-5 bg-white dark:bg-[#111111] text-slate-900 dark:text-white placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 sm:text-sm transition-colors shadow-sm"
        >
      </div>

      <div v-if="filteredRepos.length === 0" class="text-center py-10 bg-white dark:bg-[#111111] rounded-2xl border border-slate-200 dark:border-slate-800">
        <p class="text-slate-500 dark:text-slate-400">Không tìm thấy repository nào phù hợp.</p>
      </div>

      <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
        <div 
          v-for="repo in filteredRepos" :key="repo.id"
          @click="emit('openConfig', repo)"
          class="group bg-white dark:bg-[#111111] border border-slate-200 dark:border-slate-800 hover:border-slate-300 dark:hover:border-slate-600 p-5 rounded-2xl cursor-pointer transition-all duration-300 shadow-sm hover:shadow-md hover:-translate-y-1 flex flex-col h-full"
        >
          <div class="flex justify-between items-start mb-3">
            <h3 class="font-bold text-slate-900 dark:text-white flex items-center gap-3 truncate group-hover:text-blue-600 dark:group-hover:text-blue-400 transition-colors">
              <div class="w-8 h-8 rounded-full bg-slate-100 dark:bg-[#1A1A1A] flex items-center justify-center">
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-slate-500 dark:text-slate-400"><path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z"></path><path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"></path></svg>
              </div>
              <span class="truncate text-base">{{ repo.name }}</span>
            </h3>
            <span v-if="repo.private" class="px-2.5 py-1 bg-amber-50 dark:bg-amber-500/10 text-amber-700 dark:text-amber-400 text-[10px] uppercase font-bold rounded border border-amber-200 dark:border-amber-500/20 shrink-0">Private</span>
            <span v-else class="px-2.5 py-1 bg-slate-50 dark:bg-slate-800 text-slate-600 dark:text-slate-300 text-[10px] uppercase font-bold rounded border border-slate-200 dark:border-slate-700 shrink-0">Public</span>
          </div>
          
          <p class="text-sm text-slate-500 dark:text-slate-400 line-clamp-2 mb-5 flex-1 font-medium">
            {{ repo.description || 'Không có mô tả.' }}
          </p>

          <div class="flex items-center gap-4 text-xs font-bold text-slate-500 dark:text-slate-400 mt-auto bg-slate-50 dark:bg-[#0A0A0A] p-2.5 rounded-xl border border-slate-100 dark:border-slate-800">
            <span v-if="repo.language" class="flex items-center gap-1.5 px-2 py-1 bg-white dark:bg-[#111] rounded-md shadow-sm border border-slate-100 dark:border-slate-800">
              <span class="w-2.5 h-2.5 rounded-full bg-blue-500"></span>
              {{ repo.language }}
            </span>
            <span class="flex items-center gap-1.5 px-2 py-1 bg-white dark:bg-[#111] rounded-md shadow-sm border border-slate-100 dark:border-slate-800">
              <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-slate-400"><path d="M12 2v20"></path><path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"></path></svg>
              {{ repo.default_branch || 'main' }}
            </span>
            <span v-if="store.isPremium" class="flex items-center gap-1.5 px-2 py-1 bg-blue-50 dark:bg-blue-500/10 text-blue-700 dark:text-blue-300 rounded-md shadow-sm border border-blue-100 dark:border-blue-500/30 ml-auto">
              <svg xmlns="http://www.w3.org/2000/svg" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M13 2 3 14h8l-1 8 11-14h-8l1-6Z"></path></svg>
              Auto CI/CD
            </span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useDashboardStore } from '../../stores/useDashboardStore'
import { API_CONFIG } from '../../config/api.config.js'

const store = useDashboardStore()
const emit = defineEmits(['openConfig'])

const searchQuery = ref('')
const filteredRepos = computed(() => {
  if (!searchQuery.value) return store.repos;
  const lowercaseQuery = searchQuery.value.toLowerCase();
  return store.repos.filter(repo => 
    repo.name.toLowerCase().includes(lowercaseQuery) || 
    (repo.description && repo.description.toLowerCase().includes(lowercaseQuery))
  );
})

const linkGitHub = async () => {
  try {
    const response = await fetch(`${API_CONFIG.baseURL}/git/config`);
    const data = await response.json();
    const clientId = data.clientId;
    
    if (!clientId) {
      alert("Chưa cấu hình GitHub Client ID trong CSDL!");
      return;
    }

    const state = localStorage.getItem('username') || 'unknown'
    const url = `https://github.com/login/oauth/authorize?client_id=${clientId}&scope=repo&state=${state}&redirect_uri=${API_CONFIG.baseURL}/git/callback`
  
    if (window.electronAPI && window.electronAPI.openExternal) {
      window.electronAPI.openExternal(url).catch(err => alert("Electron error: " + err));
    } else {
      window.open(url, '_blank');
    }
  } catch (err) {
    alert("Error fetching config: " + err.message);
  }
}
</script>
