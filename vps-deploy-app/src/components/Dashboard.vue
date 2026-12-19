<template>
  <div class="flex-1 flex flex-col overflow-y-auto custom-scrollbar relative z-10 w-full h-full bg-[#F7F9FC] dark:bg-[#0A0A0A]">

    <!-- Toast Notifications -->
    <Toast />

    <div class="max-w-5xl mx-auto w-full p-8 pb-24 animate-fade-in-up">

      <!-- Minimal Header -->
      <div class="flex justify-between items-center mb-8 bg-white dark:bg-[#111111] p-5 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm">
        <div class="flex items-center gap-4">
          <div class="w-14 h-14 rounded-2xl bg-slate-900 dark:bg-white text-white dark:text-black flex items-center justify-center text-2xl font-bold shadow-sm">
            {{ username.charAt(0).toUpperCase() }}
          </div>
          <div>
            <h1 class="text-2xl font-bold text-slate-900 dark:text-white tracking-tight">
              Xin chào, {{ username }} 👋
            </h1>
            <div class="flex items-center gap-2 mt-1">
              <span :class="tierBadgeClass" class="px-2 py-0.5 rounded-full text-[10px] uppercase font-bold tracking-wide">
                {{ tierLabel }}
              </span>
              <p class="text-sm font-medium text-slate-500">Hệ thống Quản lý Triển khai Tự động</p>
            </div>
          </div>
        </div>

        <div class="flex items-center gap-3">
          <button v-if="store.activeMainTab === 'premium'" @click="store.activeMainTab = 'github'" class="px-4 py-2 text-sm font-medium text-blue-600 dark:text-blue-400 hover:text-blue-700 dark:hover:text-blue-300 transition-colors border border-blue-200 dark:border-blue-800 rounded-xl hover:bg-blue-50 dark:hover:bg-blue-900/20">
            ← Quay lại
          </button>
          <button @click="handleLogout" class="px-5 py-2.5 text-sm font-semibold text-slate-600 hover:text-slate-900 dark:text-slate-400 dark:hover:text-white transition-colors border border-slate-200 dark:border-slate-800 rounded-xl hover:bg-slate-50 dark:hover:bg-[#1A1A1A]">
            Đăng xuất
          </button>
        </div>
      </div>

      <!-- Usage Banner (hidden on premium tab) -->
      <UsageBanner v-if="store.activeMainTab !== 'premium'" />

      <!-- Quick Stats -->
      <div v-if="store.userInfo && store.activeMainTab !== 'premium'" class="grid grid-cols-2 md:grid-cols-4 gap-4 mb-8">
        <div class="p-5 bg-white dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-2xl shadow-sm hover:shadow-md transition-shadow">
          <div class="flex items-center gap-2 text-xs font-bold text-slate-500 uppercase tracking-wider mb-2">
            <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="5" width="18" height="14" rx="2" ry="2"></rect><polyline points="3 7 12 13 21 7"></polyline></svg>
            Email
          </div>
          <div class="text-slate-900 dark:text-white font-bold truncate">{{ store.userInfo.email || 'N/A' }}</div>
        </div>
        <div class="p-5 bg-white dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-2xl shadow-sm hover:shadow-md transition-shadow">
          <div class="flex items-center gap-2 text-xs font-bold text-slate-500 uppercase tracking-wider mb-2">
            <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="12" y1="1" x2="12" y2="23"></line><path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"></path></svg>
            Số dư
          </div>
          <div class="flex items-center justify-between gap-3">
            <div class="text-slate-900 dark:text-white font-bold text-lg">{{ formatMoney(store.userInfo.balance) }}</div>
            <button @click="openDeposit" class="px-2.5 py-1 text-xs font-semibold rounded-lg bg-emerald-600 hover:bg-emerald-500 text-white transition-colors">
              Nạp tiền
            </button>
          </div>
        </div>
        <div class="p-5 bg-white dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-2xl shadow-sm hover:shadow-md transition-shadow">
          <div class="flex items-center gap-2 text-xs font-bold text-slate-500 uppercase tracking-wider mb-2">
            <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"></polygon></svg>
            Cấp bậc
          </div>
          <div class="text-slate-900 dark:text-white font-bold flex items-center gap-2">
            <span>{{ store.userInfo.rank }}</span>
          </div>
        </div>
        <div class="p-5 bg-white dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-2xl shadow-sm hover:shadow-md transition-shadow">
          <div class="flex items-center gap-2 text-xs font-bold text-slate-500 uppercase tracking-wider mb-2">
            <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path><polyline points="22 4 12 14.01 9 11.01"></polyline></svg>
            Tổng nạp
          </div>
          <div class="text-slate-900 dark:text-white font-bold">{{ formatMoney(store.userInfo.totalDeposit) }}</div>
        </div>
      </div>

      <!-- Main Content Tabs -->
      <div class="mb-6 border-b border-slate-200 dark:border-slate-800 flex justify-between items-end pb-2">
        <div class="flex gap-2 bg-slate-100 dark:bg-[#1A1A1A] p-1 rounded-xl">
          <button
            v-if="store.activeMainTab !== 'premium'"
            @click="store.activeMainTab = 'github'"
            :class="store.activeMainTab === 'github' ? 'bg-white dark:bg-slate-700 text-slate-900 dark:text-white shadow-sm' : 'text-slate-600 hover:text-slate-900 dark:text-slate-400 dark:hover:text-slate-200'"
            class="px-4 py-2 rounded-lg font-semibold text-sm transition-all duration-300 flex items-center gap-2"
          >
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 19c-5 1.5-5-2.5-7-3m14 6v-3.87a3.37 3.37 0 0 0-.94-2.61c3.14-.35 6.44-1.54 6.44-7A5.44 5.44 0 0 0 20 4.77 5.07 5.07 0 0 0 19.91 1S18.73.65 16 2.48a13.38 13.38 0 0 0-7 0C6.27.65 5.09 1 5.09 1A5.07 5.07 0 0 0 5 4.77a5.44 5.44 0 0 0-1.5 3.78c0 5.42 3.3 6.61 6.44 7A3.37 3.37 0 0 0 9 18.13V22"></path></svg>
            Kho GitHub
          </button>
          <button
            v-if="store.activeMainTab !== 'premium'"
            @click="fetchDeployedProjects"
            :class="store.activeMainTab === 'deployed' ? 'bg-white dark:bg-slate-700 text-slate-900 dark:text-white shadow-sm' : 'text-slate-600 hover:text-slate-900 dark:text-slate-400 dark:hover:text-slate-200'"
            class="px-4 py-2 rounded-lg font-semibold text-sm transition-all duration-300 flex items-center gap-2"
          >
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"></polygon></svg>
            Đã triển khai
          </button>
          <button
            v-if="store.activeMainTab !== 'premium'"
            @click="store.activeMainTab = 'history'"
            :class="store.activeMainTab === 'history' ? 'bg-white dark:bg-slate-700 text-slate-900 dark:text-white shadow-sm' : 'text-slate-600 hover:text-slate-900 dark:text-slate-400 dark:hover:text-slate-200'"
            class="px-4 py-2 rounded-lg font-semibold text-sm transition-all duration-300 flex items-center gap-2"
          >
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"></circle><polyline points="12 6 12 12 16 14"></polyline></svg>
            Lịch sử
          </button>
          <button
            v-if="store.activeMainTab !== 'premium'"
            @click="store.activeMainTab = 'nginx'"
            :class="store.activeMainTab === 'nginx' ? 'bg-white dark:bg-slate-700 text-slate-900 dark:text-white shadow-sm' : 'text-slate-600 hover:text-slate-900 dark:text-slate-400 dark:hover:text-slate-200'"
            class="px-4 py-2 rounded-lg font-semibold text-sm transition-all duration-300 flex items-center gap-2"
          >
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="3"></circle><path d="M19.07 4.93a10 10 0 0 1 0 14.14M4.93 4.93a10 10 0 0 0 0 14.14"></path></svg>
            Nginx
          </button>
          <button
            v-if="store.activeMainTab !== 'premium'"
            @click="store.activeMainTab = 'servers'"
            :class="store.activeMainTab === 'servers' ? 'bg-white dark:bg-slate-700 text-slate-900 dark:text-white shadow-sm' : 'text-slate-600 hover:text-slate-900 dark:text-slate-400 dark:hover:text-slate-200'"
            class="px-4 py-2 rounded-lg font-semibold text-sm transition-all duration-300 flex items-center gap-2"
          >
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="2" y="2" width="20" height="8" rx="2" ry="2"></rect><rect x="2" y="14" width="20" height="8" rx="2" ry="2"></rect><line x1="6" y1="6" x2="6.01" y2="6"></line><line x1="6" y1="18" x2="6.01" y2="18"></line></svg>
            VPS
          </button>
        </div>

        <div class="flex items-center gap-2">
          <button v-if="store.isLinked && store.activeMainTab === 'github'" @click="loadData" class="flex items-center gap-2 text-sm font-semibold text-blue-600 dark:text-blue-400 hover:text-blue-700 dark:hover:text-blue-300 transition-colors px-3 py-2 rounded-lg hover:bg-blue-50 dark:hover:bg-blue-900/20">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 2v6h-6"></path><path d="M3 12a9 9 0 0 1 15-6.7L21 8"></path><path d="M3 22v-6h6"></path><path d="M21 12a9 9 0 0 1-15 6.7L3 16"></path></svg>
            Làm mới
          </button>
          <button v-if="store.activeMainTab === 'deployed'" @click="fetchDeployedProjects" class="flex items-center gap-2 text-sm font-semibold text-blue-600 dark:text-blue-400 hover:text-blue-700 dark:hover:text-blue-300 transition-colors px-3 py-2 rounded-lg hover:bg-blue-50 dark:hover:bg-blue-900/20">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 2v6h-6"></path><path d="M3 12a9 9 0 0 1 15-6.7L21 8"></path><path d="M3 22v-6h6"></path><path d="M21 12a9 9 0 0 1-15 6.7L3 16"></path></svg>
            Làm mới
          </button>
          <button v-if="store.activeMainTab !== 'premium'" @click="store.activeMainTab = 'premium'" class="flex items-center gap-2 text-sm font-semibold text-purple-600 dark:text-purple-400 hover:text-purple-700 dark:hover:text-purple-300 transition-colors px-3 py-2 rounded-lg hover:bg-purple-50 dark:hover:bg-purple-900/20">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"></polygon></svg>
            Nâng cấp Premium
          </button>
        </div>
      </div>

      <!-- Tab Contents -->
      <GithubTab v-if="store.activeMainTab === 'github'" @openConfig="openConfig" />
      <DeployedTab v-else-if="store.activeMainTab === 'deployed'" @editConfig="editConfig" @stopProject="stopProject" @triggerRedeploy="triggerRedeploy" />
      <DeployHistoryTab v-else-if="store.activeMainTab === 'history'" @rollback="handleRollback" />
      <NginxTab v-else-if="store.activeMainTab === 'nginx'" />
      <ServerTab v-else-if="store.activeMainTab === 'servers'" />
      <PremiumTab v-else-if="store.activeMainTab === 'premium'" />

    </div>

    <!-- Modals -->
    <DeployConfigModal
      @closeConfig="closeConfig"
      @selectBranch="selectBranch"
      @navigateUp="navigateUp"
      @navigateToDir="navigateToDir"
      @nextStep="nextStep"
      @prevStep="prevStep"
      @startDeploy="startDeploy"
    />
    <NginxConfigModal />
    <ServerMetricsModal v-if="showServerMetrics" :server="selectedServerForMetrics" @close="showServerMetrics = false" />

  </div>
</template>

<script setup>
import { ref, computed, onMounted, provide } from 'vue'
import { useDashboardStore } from '../stores/useDashboardStore'
import GithubTab from './tabs/GithubTab.vue'
import DeployedTab from './tabs/DeployedTab.vue'
import NginxTab from './tabs/NginxTab.vue'
import ServerTab from './tabs/ServerTab.vue'
import DeployHistoryTab from './tabs/DeployHistoryTab.vue'
import PremiumTab from './tabs/PremiumTab.vue'
import DeployConfigModal from './modals/DeployConfigModal.vue'
import NginxConfigModal from './modals/NginxConfigModal.vue'
import ServerMetricsModal from './modals/ServerMetricsModal.vue'
import UsageBanner from './UsageBanner.vue'
import Toast from './Toast.vue'
import { API_CONFIG } from '../config/api.config.js'

const username = ref(localStorage.getItem('username') || 'Admin')

const emit = defineEmits(['logout'])
const store = useDashboardStore()

const getWebUrl = (path) => {
  const origin = API_CONFIG.baseURL.replace(/\/api\/?$/, '')
  return `${origin}${path}`
}

const openExternal = (url) => {
  if (window.electronAPI?.openExternal) {
    window.electronAPI.openExternal(url).catch(() => window.open(url, '_blank'))
  } else {
    window.open(url, '_blank')
  }
}

const openDeposit = () => {
  openExternal(getWebUrl('/nap-tien'))
}

// Server metrics modal state
const showServerMetrics = ref(false)
const selectedServerForMetrics = ref(null)

// Expose for child components via provide
provide('openServerMetrics', (server) => {
  selectedServerForMetrics.value = server
  showServerMetrics.value = true
})

const tierLabel = computed(() => {
  if (store.tier === 'enterprise') return 'Enterprise'
  if (store.tier === 'pro') return 'Pro'
  return 'Free'
})

const tierBadgeClass = computed(() => {
  if (store.tier === 'enterprise') return 'bg-purple-100 text-purple-700 dark:bg-purple-500/20 dark:text-purple-300'
  if (store.tier === 'pro') return 'bg-emerald-100 text-emerald-700 dark:bg-emerald-500/20 dark:text-emerald-300'
  return 'bg-slate-100 text-slate-700 dark:bg-slate-800 dark:text-slate-300'
})

const handleLogout = () => {
  emit('logout')
}

const formatMoney = (amount) => {
  if (!amount) return '0 ₫'
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(amount)
}

const fetchMe = async () => {
  const token = localStorage.getItem('authToken')
  try {
    const response = await fetch(`${API_CONFIG.baseURL}/auth/me`, {
      headers: { 'Authorization': `Bearer ${token}` }
    })
    const data = await response.json()
    return data
  } catch (err) {
    console.error(err)
    return null
  }
}

const fetchRepos = async () => {
  try {
    store.loading = true
    store.error = null
    const response = await fetch(`${API_CONFIG.baseURL}/git/repos`, {
      headers: { 'Authorization': `Bearer ${localStorage.getItem('authToken')}` }
    })
    const data = await response.json()
    if (response.ok) {
      store.repos = data
      return { success: true }
    } else {
      store.error = data.error || 'Vui lòng kết nối GitHub'
      return { success: false }
    }
  } catch (err) {
    store.error = 'Không thể kết nối máy chủ'
    return { success: false }
  } finally {
    store.loading = false
  }
}

const fetchBranches = async (owner, repo) => {
  try {
    const response = await fetch(`${API_CONFIG.baseURL}/git/repos/${owner}/${repo}/branches`, {
      headers: { 'Authorization': `Bearer ${localStorage.getItem('authToken')}` }
    })
    return { success: response.ok, data: await response.json() }
  } catch (err) {
    return { success: false, data: [] }
  }
}

const fetchContents = async (owner, repo, path, branch) => {
  try {
    const url = `${API_CONFIG.baseURL}/git/repos/${owner}/${repo}/contents?path=${path}&ref=${branch}`
    const response = await fetch(url, {
      headers: { 'Authorization': `Bearer ${localStorage.getItem('authToken')}` }
    })
    return { success: response.ok, data: await response.json() }
  } catch (err) {
    return { success: false, data: [] }
  }
}

const loadData = async () => {
  store.userInfo = await fetchMe()
  const result = await fetchRepos()
  store.isLinked = result.success
  await store.fetchSavedServers()
}

const fetchDeployedProjects = async () => {
  store.activeMainTab = 'deployed'
  try {
    const res = await fetch(`${API_CONFIG.baseURL}/deploy/list`, {
      headers: { 'Authorization': `Bearer ${localStorage.getItem('authToken')}` }
    })
    if (res.ok) {
      store.deployedProjects = await res.json()
    }
  } catch(e) {
    console.error(e)
  }
}

const openConfig = async (repo) => {
  store.selectedRepo = repo
  store.showConfigModal = true
  store.wizardStep = 1
  store.configLoading = true
  store.vpsIp = ''
  store.vpsPassword = ''
  store.dbName = ''
  store.dbPassword = ''
  store.isEditing = false
  store.activeConfigId = null
  store.deployLogs = []
  store.autoCi = false
  store.autoNginx = false

  const [owner, name] = repo.full_name.split('/')
  const branchRes = await fetchBranches(owner, name)
  if (branchRes.success) {
    store.branches = branchRes.data
    store.selectedBranch = repo.default_branch || 'main'
  }
  await loadPath(owner, name, '', store.selectedBranch)
  store.configLoading = false
}

const loadPath = async (owner, repo, path, branch) => {
  store.configLoading = true
  const contentRes = await fetchContents(owner, repo, path, branch)
  if (contentRes.success) {
    if (Array.isArray(contentRes.data)) {
      store.directories = contentRes.data.sort((a, b) => {
        if (a.type === 'dir' && b.type !== 'dir') return -1;
        if (a.type !== 'dir' && b.type === 'dir') return 1;
        return a.name.localeCompare(b.name);
      })
    } else {
      store.directories = []
    }
    store.currentPath = path
  }
  store.configLoading = false
}

const navigateToDir = async (dirName) => {
  const [owner, name] = store.selectedRepo.full_name.split('/')
  const newPath = store.currentPath ? `${store.currentPath}/${dirName}` : dirName
  store.pathHistory.push(store.currentPath)
  await loadPath(owner, name, newPath, store.selectedBranch)
}

const navigateUp = async () => {
  if (store.pathHistory.length === 0) return
  const [owner, name] = store.selectedRepo.full_name.split('/')
  const previousPath = store.pathHistory.pop()
  await loadPath(owner, name, previousPath, store.selectedBranch)
}

const selectBranch = async (branchName) => {
  store.selectedBranch = branchName
  store.pathHistory = []
  const [owner, name] = store.selectedRepo.full_name.split('/')
  await loadPath(owner, name, '', branchName)
}

const closeConfig = () => {
  store.showConfigModal = false
  store.selectedRepo = null
  store.currentPath = ''
  store.pathHistory = []
  store.wizardStep = 1
  store.isEditing = false
  store.activeConfigId = null
  if (store.logPollingInterval) clearInterval(store.logPollingInterval)
}

const editConfig = (config) => {
  store.isEditing = true
  store.activeConfigId = config.id
  store.selectedRepo = { name: config.repoFullName.split('/')[1], full_name: config.repoFullName }
  store.selectedBranch = config.repoBranch || 'main'
  store.currentPath = config.repoPath || ''
  store.platform = config.platform || 'Node.js'
  store.platformVersion = config.platformVersion || ''
  store.appPort = config.appPort || ''
  store.vpsIp = config.vpsIp || ''
  store.vpsUser = config.vpsUser || 'root'
  store.vpsPassword = ''
  store.dbType = config.dbType || 'None'
  store.dbName = config.dbName || ''
  store.dbUsername = config.dbUsername || ''
  store.dbPassword = ''
  store.dbPublicAccess = config.dbPublicAccess || false
  store.deployKeyTitle = config.deployKeyTitle || ''
  store.autoCi = store.isPremium && (config.autoCi || false)
  store.autoNginx = store.isPremium && (config.autoNginx || false)

  store.showConfigModal = true
  store.wizardStep = 3
}

const fetchLogs = async () => {
  if (!store.activeConfigId) return
  try {
    const response = await fetch(`${API_CONFIG.baseURL}/deploy/logs/${store.activeConfigId}`, {
      headers: { 'Authorization': `Bearer ${localStorage.getItem('authToken')}` }
    })
    const data = await response.json()
    if (data.logs) {
      store.deployLogs = data.logs
      setTimeout(() => {
        const terminal = document.getElementById('terminal-view')
        if (terminal) terminal.scrollTop = terminal.scrollHeight
      }, 50)
      const lastLog = data.logs[data.logs.length - 1] || ''
      if (lastLog.includes('[DONE]') || lastLog.includes('[ERROR]')) {
        clearInterval(store.logPollingInterval)
      }
    }
  } catch (e) {
    console.error("Lỗi khi lấy log:", e)
  }
}

const triggerRedeploy = async (config) => {
  if (store.tier === 'free' && store.isDailyLimitReached) {
    store.showToast('Bạn đã dùng hết lượt deploy thủ công hôm nay. Vui lòng nâng cấp để tiếp tục.', 'error')
    return
  }

  store.activeConfigId = config.id
  store.selectedRepo = { name: config.repoFullName.split('/')[1], full_name: config.repoFullName }
  store.wizardStep = 6
  store.showConfigModal = true
  store.deployLogs = ['Khởi tạo tiến trình Redeploy...']

  try {
    const response = await fetch(`${API_CONFIG.baseURL}/deploy/${config.id}/redeploy`, {
      method: 'POST',
      headers: { 'Authorization': `Bearer ${localStorage.getItem('authToken')}` }
    })
    const data = await response.json().catch(() => ({}))
    if (response.ok) {
      await store.syncManualDeployUsage()
      store.logPollingInterval = setInterval(fetchLogs, 1000)
    } else {
      store.deployLogs = [`[ERROR] ${data.error || data.message || 'Redeploy thất bại'}`]
      store.showToast(data.error || data.message || 'Redeploy thất bại', 'error')
      await store.syncManualDeployUsage()
    }
  } catch(e) {
    store.deployLogs = ['[ERROR] Không thể gửi yêu cầu redeploy']
    store.showToast('Không thể gửi yêu cầu redeploy', 'error')
    console.error(e)
  }
}

const stopProject = async (config) => {
  if (!confirm('Bạn có chắc chắn muốn dừng tiến trình của dự án này trên VPS không?')) return;
  store.activeConfigId = config.id
  store.selectedRepo = { name: config.repoFullName.split('/')[1], full_name: config.repoFullName }
  store.wizardStep = 6
  store.showConfigModal = true
  store.deployLogs = ['Khởi tạo lệnh Dừng ứng dụng (Stop)...']
  store.logPollingInterval = setInterval(fetchLogs, 1000)

  try {
    await fetch(`${API_CONFIG.baseURL}/deploy/${config.id}/stop`, {
      method: 'POST',
      headers: { 'Authorization': `Bearer ${localStorage.getItem('authToken')}` }
    })
  } catch(e) {
    console.error(e)
  }
}

const nextStep = async () => {
  if (store.wizardStep === 1) {
    store.wizardStep = 2
  } else if (store.wizardStep === 2) {
    store.wizardStep = 3
  } else if (store.wizardStep === 3) {
    if (!store.vpsIp || !store.vpsPassword) {
      store.showToast('Vui lòng nhập IP và Password VPS', 'error')
      return
    }
    await store.saveServer(store.vpsIp, store.vpsUser, store.vpsPassword)
    store.wizardStep = 4
  } else if (store.wizardStep === 4) {
    store.wizardStep = 5
  }
}

const prevStep = () => {
  if (store.wizardStep > 1) store.wizardStep--
}

const startDeploy = async () => {
  try {
    store.configLoading = true
    const token = localStorage.getItem('authToken')
    const payload = {
      repoFullName: store.selectedRepo.full_name,
      repoBranch: store.selectedBranch,
      repoPath: store.currentPath,
      platform: store.platform,
      platformVersion: store.platformVersion,
      appPort: store.appPort ? parseInt(store.appPort) : null,
      vpsIp: store.vpsIp,
      vpsUser: store.vpsUser,
      vpsPassword: store.vpsPassword,
      dbType: store.dbType,
      dbName: store.dbName,
      dbUsername: store.dbUsername,
      dbPassword: store.dbPassword,
      dbPublicAccess: store.dbPublicAccess,
      deployKeyTitle: store.deployKeyTitle,
      autoCi: store.isPremium && store.autoCi,
      autoNginx: store.isPremium && store.autoNginx
    }

    if (store.isEditing) {
      const response = await fetch(`${API_CONFIG.baseURL}/deploy/${store.activeConfigId}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${token}` },
        body: JSON.stringify(payload)
      })
      store.configLoading = false
      if (response.ok) {
        store.showToast('Lưu cấu hình thành công!', 'success')
        closeConfig()
        fetchDeployedProjects()
      } else {
        const data = await response.json().catch(() => ({}))
        store.showToast(data.error || 'Lỗi khi lưu cấu hình!', 'error')
      }
      return
    }

    if (store.tier === 'free' && store.isDailyLimitReached) {
      store.showToast('Bạn đã dùng hết lượt deploy thủ công hôm nay. Vui lòng nâng cấp để tiếp tục.', 'error')
      store.configLoading = false
      return
    }

    const response = await fetch(`${API_CONFIG.baseURL}/deploy/start`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${token}` },
      body: JSON.stringify(payload)
    })

    const data = await response.json().catch(() => ({}))
    store.configLoading = false

    if (response.ok) {
      store.activeConfigId = data.configId
      store.wizardStep = 6
      store.deployLogs = ['Khởi tạo tiến trình Deploy...']
      store.logPollingInterval = setInterval(fetchLogs, 1000)

      await store.syncManualDeployUsage()

      // Register webhook after successful deploy (Pro+ only)
      if (payload.autoCi) {
        try {
          await store.registerWebhook(store.selectedRepo.full_name)
          store.showToast('Webhook CI/CD đã được đăng ký! Auto deploy sẽ chạy khi có push/PR.', 'success')
        } catch (e) {
          store.showToast('Deploy thành công nhưng đăng ký webhook thất bại: ' + e.message, 'error')
        }
      }

      // Apply automatic Nginx config if enabled (Pro+ only).
      if (payload.autoNginx) {
        try {
          await store.applyAutoNginxConfig({
            configId: data.configId,
            repoFullName: store.selectedRepo.full_name,
            branch: store.selectedBranch,
            appPort: payload.appPort,
            vpsIp: store.vpsIp,
            vpsUser: store.vpsUser,
            enableSsl: true
          })
          store.showToast('Đã gửi yêu cầu tự động cấu hình Nginx & SSL.', 'success')
        } catch (e) {
          store.showToast('Deploy thành công nhưng auto Nginx thất bại: ' + e.message, 'error')
        }
      }
    } else {
      await store.syncManualDeployUsage()
      store.showToast('Lỗi: ' + (data.error || data.message || 'Deploy thất bại'), 'error')
    }
  } catch (error) {
    store.configLoading = false
    store.showToast('Đã xảy ra lỗi khi deploy!', 'error')
    console.error(error)
  }
}

const handleRollback = async (deploy) => {
  if (!store.isPremium) {
    store.showToast('Rollback chỉ khả dụng cho gói Pro/Enterprise. Nâng cấp để sử dụng!', 'error')
    return
  }
  if (!confirm(`Rollback về lần deploy ${deploy.id} (${new Date(deploy.timestamp).toLocaleString('vi-VN')})?`)) return
  try {
    await store.rollbackDeploy(deploy.id)
    store.showToast('Rollback thành công!', 'success')
    await store.fetchDeployHistory()
  } catch (e) {
    store.showToast('Rollback thất bại: ' + e.message, 'error')
  }
}

onMounted(async () => {
  await loadData()
  await store.fetchPremiumStatus()
})
</script>
