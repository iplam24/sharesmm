<script setup>
import { ref, onMounted } from 'vue'
import { useAuth } from './composables/useAuth'
import Dashboard from './components/Dashboard.vue'
import { API_CONFIG } from './config/api.config'
import axios from 'axios'
import packageJson from '../package.json'

const { login, loading, error, user } = useAuth()

const username = ref('')
const password = ref('')
const isGithubSuccess = ref(window.location.pathname === '/git-thanh-cong')

const showUpdateModal = ref(false)
const updateInfo = ref(null)
const currentVersion = packageJson.version
const appSlug = packageJson.name

const checkUpdate = async () => {
  try {
    console.log(`[VERSION] Đang kiểm tra cập nhật cho slug [${appSlug}]... Phiên bản hiện tại: ${currentVersion}`);
    const response = await axios.get(`${API_CONFIG.baseURL}/client/tool/${appSlug}/check-update`, {
      params: { version: currentVersion },
      timeout: 5000
    });
    
    if (response.data && response.data.success && response.data.hasUpdate) {
      updateInfo.value = response.data;
      showUpdateModal.value = true;
    } else {
      console.log("[VERSION] Không có bản cập nhật mới hoặc lỗi:", response.data);
    }
  } catch (err) {
    console.error(`[VERSION] Lỗi kiểm tra phiên bản: ${err.message}`);
  }
}

const closeWindow = () => {
  window.close()
}

// Check if already logged in
onMounted(() => {
  if (isGithubSuccess.value) {
    // If opened as a popup, tell opener to refresh and close itself
    if (window.opener) {
      setTimeout(() => {
        window.close()
      }, 2000)
    }
    return // Do not load dashboard
  }

  const token = localStorage.getItem('authToken')
  const savedUser = localStorage.getItem('username')
  if (token && savedUser) {
    user.value = { username: savedUser, token }
  }
  
  checkUpdate();
})

const handleLogin = async () => {
  await login(username.value, password.value)
}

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

const openRegister = () => {
  openExternal(getWebUrl('/xac-thuc/dang-ky'))
}

const handleLogout = () => {
  const { logout } = useAuth()
  logout()
  user.value = null
}
</script>

<template>
  <div class="app-region-drag h-8 w-full fixed top-0 left-0 z-50"></div>
  
  <div class="h-screen w-full bg-[#0B0E14] pt-8 flex overflow-hidden">
    
    <!-- GITHUB SUCCESS VIEW -->
    <div v-if="isGithubSuccess" class="flex-1 flex items-center justify-center p-4">
      <div class="bg-emerald-900/20 border border-emerald-500/30 p-8 rounded-2xl w-full max-w-md text-center shadow-2xl">
        <div class="w-16 h-16 bg-emerald-500 rounded-full flex items-center justify-center mx-auto mb-4">
          <svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"></polyline></svg>
        </div>
        <h1 class="text-2xl font-bold text-white mb-2">Liên kết GitHub thành công!</h1>
        <p class="text-slate-300 mb-6">Bạn đã có thể đóng cửa sổ này và quay lại ứng dụng.</p>
        <button @click="closeWindow" class="px-6 py-2 bg-emerald-600 hover:bg-emerald-500 text-white rounded-lg font-medium transition-colors">
          Đóng cửa sổ
        </button>
      </div>
    </div>

    <!-- DASHBOARD VIEW -->
    <Dashboard v-else-if="user" @logout="handleLogout" />

    <!-- LOGIN VIEW -->
    <div v-else class="flex-1 flex items-center justify-center p-4">
      <div class="bg-slate-800/50 backdrop-blur-xl border border-slate-700/50 p-8 rounded-2xl w-full max-w-md shadow-2xl transform transition-all duration-500 hover:shadow-emerald-900/20 app-region-no-drag">
        
        <div class="text-center mb-8">
          <h1 class="text-2xl font-bold text-white mb-2 tracking-tight">Welcome Back</h1>
          <p class="text-slate-400 text-sm">Sign in to configure your automated deployments</p>
        </div>

        <form @submit.prevent="handleLogin" class="space-y-5">
          <div>
            <label class="block text-sm font-medium text-slate-300 mb-2">Username</label>
            <input 
              v-model="username"
              type="text" 
              required
              placeholder="admin" 
              class="w-full bg-slate-900/50 border border-slate-700 rounded-lg px-4 py-2.5 text-slate-200 placeholder-slate-500 focus:outline-none focus:border-emerald-500 focus:ring-1 focus:ring-emerald-500 transition-colors"
            >
          </div>

          <div>
            <label class="block text-sm font-medium text-slate-300 mb-2">Password</label>
            <input 
              v-model="password"
              type="password" 
              required
              placeholder="••••••••" 
              class="w-full bg-slate-900/50 border border-slate-700 rounded-lg px-4 py-2.5 text-slate-200 placeholder-slate-500 focus:outline-none focus:border-emerald-500 focus:ring-1 focus:ring-emerald-500 transition-colors"
            >
          </div>

          <!-- Error Message -->
          <div v-if="error" class="text-red-400 text-sm text-center bg-red-400/10 py-2 rounded-lg border border-red-400/20">
            {{ error }}
          </div>

          <button 
            type="submit" 
            :disabled="loading"
            class="w-full bg-emerald-600 hover:bg-emerald-500 text-white font-medium py-2.5 rounded-lg transition-colors flex items-center justify-center disabled:opacity-70 disabled:cursor-not-allowed"
          >
            <svg v-if="loading" class="animate-spin -ml-1 mr-2 h-4 w-4 text-white" fill="none" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
            </svg>
            {{ loading ? 'Signing in...' : 'Sign In' }}
          </button>
        </form>

        <div class="mt-6 text-center text-sm text-slate-400">
          Chưa có tài khoản?
          <button type="button" @click="openRegister" class="text-emerald-400 hover:text-emerald-300 font-semibold transition-colors">
            Đăng ký trên web
          </button>
        </div>

      </div>
    </div>
  </div>

  <!-- UPDATE MODAL -->
  <div v-if="showUpdateModal" class="fixed inset-0 z-[100] flex items-center justify-center bg-black/60 backdrop-blur-sm app-region-no-drag">
    <div class="bg-white dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-2xl w-full max-w-md shadow-2xl p-6 transform transition-all">
      <div class="flex items-center gap-3 mb-4">
        <div class="w-12 h-12 bg-blue-50 dark:bg-blue-500/10 rounded-full flex items-center justify-center shrink-0">
          <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-blue-500"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path><polyline points="7 10 12 15 17 10"></polyline><line x1="12" y1="15" x2="12" y2="3"></line></svg>
        </div>
        <div>
          <h3 class="text-xl font-bold text-slate-900 dark:text-white">Có bản cập nhật mới!</h3>
          <p class="text-sm text-slate-500 dark:text-slate-400">Phiên bản {{ updateInfo?.latestVersion }} đã sẵn sàng</p>
        </div>
      </div>
      
      <div class="bg-slate-50 dark:bg-[#0A0A0A] p-4 rounded-xl border border-slate-100 dark:border-slate-800 mb-6">
        <p class="text-sm text-slate-700 dark:text-slate-300 whitespace-pre-line">{{ updateInfo?.updateMessage || 'Cập nhật tính năng mới và sửa lỗi. Vui lòng nâng cấp để có trải nghiệm tốt nhất.' }}</p>
      </div>
      
      <div class="flex items-center gap-3">
        <button @click="showUpdateModal = false" class="flex-1 px-4 py-2.5 bg-slate-100 hover:bg-slate-200 dark:bg-[#1A1A1A] dark:hover:bg-slate-800 text-slate-700 dark:text-slate-300 font-semibold rounded-xl transition-colors">
          Để sau
        </button>
        <a :href="updateInfo?.downloadUrl" target="_blank" class="flex-1 px-4 py-2.5 bg-blue-600 hover:bg-blue-500 text-white font-semibold rounded-xl transition-colors flex items-center justify-center gap-2">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path><polyline points="7 10 12 15 17 10"></polyline><line x1="12" y1="15" x2="12" y2="3"></line></svg>
          Tải ngay
        </a>
      </div>
    </div>
  </div>
</template>

<style>
.app-region-drag {
  -webkit-app-region: drag;
}
.app-region-no-drag {
  -webkit-app-region: no-drag;
}
</style>
