<template>
  <div v-if="store.showNginxModal" class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/50 animate-fade-in">
    <div class="bg-white dark:bg-[#111111] border border-slate-200 dark:border-slate-800 w-full max-w-2xl rounded-2xl shadow-xl flex flex-col max-h-[90vh] overflow-hidden relative">
      <!-- Header -->
      <div class="px-6 py-5 border-b border-slate-200 dark:border-slate-800 flex items-center justify-between bg-slate-50 dark:bg-[#0A0A0A]">
        <h2 class="text-xl font-bold text-slate-900 dark:text-white flex items-center gap-2">
          <div class="w-10 h-10 rounded-xl bg-blue-600 text-white flex items-center justify-center shadow-sm">
            <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"></path><polyline points="3.27 6.96 12 12.01 20.73 6.96"></polyline><line x1="12" y1="22.08" x2="12" y2="12"></line></svg>
          </div>
          Tạo Cấu hình Nginx
        </h2>
        <button @click="store.showNginxModal = false" class="w-8 h-8 flex items-center justify-center rounded-full bg-white dark:bg-[#111111] border border-slate-200 dark:border-slate-800 text-slate-500 hover:text-slate-900 dark:text-slate-400 dark:hover:text-white transition-all">
          <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>
        </button>
      </div>

      <!-- Wizard Steps -->
      <div class="flex items-center px-6 py-4 border-b border-slate-200 dark:border-slate-800 bg-white dark:bg-[#0A0A0A]">
        <div class="flex items-center space-x-4 w-full">
          <div :class="store.nginxWizardStep >= 1 ? 'text-blue-600 dark:text-blue-400 font-bold' : 'text-slate-400 font-medium'" class="flex items-center gap-2 text-sm transition-all">
            <div :class="store.nginxWizardStep >= 1 ? 'bg-blue-600 text-white' : 'bg-slate-200 dark:bg-slate-800 text-slate-500'" class="w-7 h-7 rounded-full flex items-center justify-center text-xs font-bold transition-all duration-300">1</div>
            Máy chủ
          </div>
          <div class="flex-1 h-1 rounded-full" :class="store.nginxWizardStep >= 2 ? 'bg-blue-600' : 'bg-slate-200 dark:bg-slate-800'"></div>
          <div :class="store.nginxWizardStep >= 2 ? 'text-blue-600 dark:text-blue-400 font-bold' : 'text-slate-400 font-medium'" class="flex items-center gap-2 text-sm transition-all">
            <div :class="store.nginxWizardStep >= 2 ? 'bg-blue-600 text-white' : 'bg-slate-200 dark:bg-slate-800 text-slate-500'" class="w-7 h-7 rounded-full flex items-center justify-center text-xs font-bold transition-all duration-300">2</div>
            Domain & Route
          </div>
          <div class="flex-1 h-1 rounded-full" :class="store.nginxWizardStep >= 3 ? 'bg-blue-600' : 'bg-slate-200 dark:bg-slate-800'"></div>
          <div :class="store.nginxWizardStep >= 3 ? 'text-blue-600 dark:text-blue-400 font-bold' : 'text-slate-400 font-medium'" class="flex items-center gap-2 text-sm transition-all">
            <div :class="store.nginxWizardStep >= 3 ? 'bg-blue-600 text-white' : 'bg-slate-200 dark:bg-slate-800 text-slate-500'" class="w-7 h-7 rounded-full flex items-center justify-center text-xs font-bold transition-all duration-300">3</div>
            Thực thi
          </div>
        </div>
      </div>

      <!-- Content -->
      <div class="p-6 overflow-y-auto custom-scrollbar flex-1 bg-slate-50 dark:bg-[#050505]">
        <!-- Step 1: VPS -->
        <div v-if="store.nginxWizardStep === 1" class="space-y-5 animate-fade-in">
          <div>
            <label class="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Chọn nhanh máy chủ đã lưu / Dự án đã Deploy</label>
            <select @change="selectNginxProject($event)" class="w-full px-4 py-3 bg-white dark:bg-[#111] border border-slate-200 dark:border-slate-800 rounded-xl text-sm text-slate-900 dark:text-white focus:ring-2 focus:ring-blue-500 transition-shadow">
              <option value="">-- Hoặc nhập tay bên dưới --</option>
              <optgroup label="Máy chủ đã lưu" v-if="store.savedServers && store.savedServers.length > 0">
                <option v-for="(server, index) in store.savedServers" :key="'saved-'+index" :value="'saved-'+index">
                  {{ server.name ? server.name + ' (' + server.user + '@' + server.ip + ')' : server.user + '@' + server.ip }}
                </option>
              </optgroup>
              <optgroup label="Dự án đã Deploy" v-if="store.deployedProjects && store.deployedProjects.length > 0">
                <option v-for="proj in store.deployedProjects" :key="'deploy-'+proj.id" :value="'deploy-'+proj.id">
                  {{ proj.repoFullName }} (IP: {{ proj.vpsIp }} - Port ứng dụng: {{ proj.appPort || 'N/A' }})
                </option>
              </optgroup>
            </select>
          </div>
          
          <div class="h-px bg-slate-200 dark:bg-slate-800 my-4"></div>

          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1">IP máy chủ VPS</label>
              <input v-model="store.nginxVpsIp" type="text" placeholder="159.223.x.x" class="w-full px-4 py-2.5 bg-white dark:bg-[#111] border border-slate-200 dark:border-slate-800 rounded-xl text-sm text-slate-900 dark:text-white focus:ring-2 focus:ring-blue-500">
            </div>
            <div>
              <label class="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1">User VPS</label>
              <input v-model="store.nginxVpsUser" type="text" placeholder="root" class="w-full px-4 py-2.5 bg-white dark:bg-[#111] border border-slate-200 dark:border-slate-800 rounded-xl text-sm text-slate-900 dark:text-white focus:ring-2 focus:ring-blue-500">
            </div>
          </div>
          <div>
            <label class="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1">Mật khẩu VPS</label>
            <input v-model="store.nginxVpsPassword" type="password" placeholder="Nhập mật khẩu SSH" class="w-full px-4 py-2.5 bg-white dark:bg-[#111] border border-slate-200 dark:border-slate-800 rounded-xl text-sm text-slate-900 dark:text-white focus:ring-2 focus:ring-blue-500">
          </div>
        </div>

        <!-- Step 2: Domain & Routes -->
        <div v-if="store.nginxWizardStep === 2" class="space-y-6 animate-fade-in">
          <div class="bg-white dark:bg-[#111] p-5 rounded-xl border border-slate-200 dark:border-slate-800 shadow-sm">
            <label class="block text-sm font-semibold text-slate-900 dark:text-white mb-2">Tên miền chính (Domain/Subdomain)</label>
            <input v-model="store.nginxDomain" type="text" placeholder="Ví dụ: api.onthi.com" class="w-full px-4 py-3 bg-slate-50 dark:bg-[#0A0A0A] border border-slate-200 dark:border-slate-700 rounded-lg text-lg text-slate-900 dark:text-white font-medium focus:ring-2 focus:ring-blue-500">
            <p class="text-xs text-slate-500 mt-2">Lưu ý: Phải đảm bảo tên miền này đã được cấu hình bản ghi A trỏ về IP: <span class="font-bold">{{ store.nginxVpsIp || 'VPS của bạn' }}</span></p>
          </div>

          <div>
            <div class="flex items-center justify-between mb-3">
              <label class="block text-sm font-semibold text-slate-900 dark:text-white">Cấu hình Đường dẫn (Routes)</label>
              <button @click="addNginxRoute" class="text-xs flex items-center gap-1 px-3 py-1.5 bg-blue-50 dark:bg-blue-900/20 text-blue-600 dark:text-blue-400 font-medium rounded-lg hover:bg-blue-100 dark:hover:bg-blue-900/40 transition-colors">
                <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="12" y1="5" x2="12" y2="19"></line><line x1="5" y1="12" x2="19" y2="12"></line></svg>
                Thêm Route
              </button>
            </div>

            <div class="space-y-3">
              <div v-for="(route, idx) in store.nginxRoutes" :key="idx" class="flex items-center gap-3 bg-white dark:bg-[#111] p-3 rounded-xl border border-slate-200 dark:border-slate-800 shadow-sm">
                <div class="w-8 h-8 rounded-full bg-slate-100 dark:bg-slate-800 flex items-center justify-center text-slate-500 font-medium text-xs">
                  #{{ idx + 1 }}
                </div>
                <div class="flex-1 space-y-3">
                  <div class="flex items-center gap-3">
                    <input v-model="route.path" type="text" placeholder="Đường dẫn (VD: / hoặc /api)" class="w-full px-3 py-2 bg-slate-50 dark:bg-[#0A0A0A] border border-slate-200 dark:border-slate-700 rounded-lg text-sm text-slate-900 dark:text-white focus:ring-2 focus:ring-blue-500 font-mono">
                    <div class="text-slate-400 shrink-0">
                      <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="5" y1="12" x2="19" y2="12"></line><polyline points="12 5 19 12 12 19"></polyline></svg>
                    </div>
                    <input v-model="route.port" type="text" placeholder="Port ứng dụng (VD: 3000)" class="w-full px-3 py-2 bg-slate-50 dark:bg-[#0A0A0A] border border-slate-200 dark:border-slate-700 rounded-lg text-sm text-slate-900 dark:text-white focus:ring-2 focus:ring-blue-500 font-mono">
                  </div>
                  <div class="flex items-center gap-4 px-1">
                    <label class="flex items-center gap-2 cursor-pointer">
                      <input v-model="route.isSocket" type="checkbox" class="w-4 h-4 rounded border-slate-300 text-blue-600 focus:ring-blue-500">
                      <span class="text-xs text-slate-600 dark:text-slate-400 font-medium">WebSocket</span>
                    </label>
                    <label class="flex items-center gap-2 cursor-pointer" title="Cho phép gọi API từ tên miền khác (Fix lỗi CORS)">
                      <input v-model="route.isCors" type="checkbox" class="w-4 h-4 rounded border-slate-300 text-blue-600 focus:ring-blue-500">
                      <span class="text-xs text-slate-600 dark:text-slate-400 font-medium">Bật CORS</span>
                    </label>
                  </div>
                </div>
                <button @click="removeNginxRoute(idx)" :disabled="store.nginxRoutes.length === 1" class="p-2 text-slate-400 hover:text-red-500 hover:bg-red-50 dark:hover:bg-red-900/20 rounded-lg transition-colors disabled:opacity-30 disabled:hover:bg-transparent self-start mt-1">
                  <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M3 6h18"></path><path d="M19 6v14c0 1-1 2-2 2H7c-1 0-2-1-2-2V6"></path><path d="M8 6V4c0-1 1-2 2-2h4c1 0 2 1 2 2v2"></path></svg>
                </button>
              </div>
            </div>
          </div>

          <!-- SSL Toggle -->
          <div class="bg-emerald-50 dark:bg-emerald-900/10 p-4 rounded-xl border border-emerald-200 dark:border-emerald-900/30 shadow-sm mt-4">
            <label class="flex items-start gap-3 cursor-pointer">
              <input v-model="store.nginxEnableSsl" type="checkbox" class="w-5 h-5 mt-0.5 rounded border-slate-300 text-emerald-600 focus:ring-emerald-500">
              <div class="flex-1">
                <span class="block text-sm font-semibold text-emerald-800 dark:text-emerald-400">Tự động cài đặt SSL (HTTPS) bằng Certbot</span>
                <span class="block text-xs text-emerald-600 dark:text-emerald-500 mt-1">Hệ thống sẽ tự cài Certbot và lấy chứng chỉ SSL miễn phí từ Let's Encrypt cho tên miền của bạn.</span>
              </div>
            </label>
          </div>

        </div>

        <!-- Step 3: Terminal Logs -->
        <div v-if="store.nginxWizardStep === 3" class="animate-fade-in h-full flex flex-col">
          <div class="flex-1 bg-[#0A0A0A] rounded-xl border border-slate-800 overflow-hidden shadow-inner flex flex-col">
            <div class="bg-[#111] border-b border-slate-800 px-4 py-2 flex items-center justify-between">
              <div class="flex items-center gap-2">
                <div class="w-3 h-3 rounded-full bg-red-500"></div>
                <div class="w-3 h-3 rounded-full bg-amber-500"></div>
                <div class="w-3 h-3 rounded-full bg-emerald-500"></div>
                <span class="text-slate-400 text-xs font-mono ml-2">nginx-deploy-terminal</span>
              </div>
            </div>
            <div class="p-5 text-sm font-mono leading-relaxed flex-1 overflow-y-auto custom-scrollbar text-emerald-400 min-h-[250px]">
              <div v-for="(log, idx) in store.nginxLogs" :key="idx" class="mb-1 whitespace-pre-line" :class="{'text-blue-400': log.includes('Bắt đầu'), 'text-red-400': log.includes('[LỖI]'), 'text-white': log.includes('Đang')}">
                <span class="text-slate-500 mr-2">></span>{{ log }}
              </div>
              <div v-if="store.isNginxLoading" class="animate-pulse flex gap-1 mt-2">
                <div class="w-2 h-4 bg-emerald-400"></div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Footer Actions -->
      <div class="px-6 py-4 border-t border-slate-100 dark:border-slate-800 bg-white dark:bg-[#111] flex justify-between items-center">
        <button v-if="store.nginxWizardStep > 1 && store.nginxWizardStep < 3" @click="store.nginxWizardStep--" class="px-5 py-2.5 text-slate-600 dark:text-slate-300 font-medium hover:bg-slate-100 dark:hover:bg-slate-800 rounded-lg transition-colors">
          Quay lại
        </button>
        <div v-else></div>

        <button v-if="store.nginxWizardStep === 1" @click="store.nginxWizardStep++" :disabled="!store.nginxVpsIp || !store.nginxVpsPassword" class="px-6 py-2.5 bg-black dark:bg-white text-white dark:text-black font-medium rounded-lg hover:bg-slate-800 dark:hover:bg-slate-200 transition-colors disabled:opacity-50">
          Tiếp tục
        </button>
        
        <button v-if="store.nginxWizardStep === 2" @click="addNginxConfig" class="px-6 py-2.5 bg-blue-600 hover:bg-blue-500 text-white font-medium rounded-lg transition-colors flex items-center gap-2">
          <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12h14"></path><path d="M12 5l7 7-7 7"></path></svg>
          Bắt đầu Cấu hình Nginx
        </button>

        <button v-if="store.nginxWizardStep === 3" @click="store.showNginxModal = false" :disabled="store.isNginxLoading" class="px-6 py-2.5 bg-black dark:bg-white text-white dark:text-black font-medium rounded-lg hover:bg-slate-800 dark:hover:bg-slate-200 transition-colors disabled:opacity-50">
          Hoàn tất & Đóng
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useDashboardStore } from '../../stores/useDashboardStore'
import { API_CONFIG } from '../../config/api.config.js'

const store = useDashboardStore()

const selectNginxProject = (event) => {
  const value = event.target.value
  if (!value) return
  
  if (value.startsWith('saved-')) {
    const index = parseInt(value.split('-')[1])
    const server = store.savedServers[index]
    if (server) {
      store.nginxVpsIp = server.ip
      store.nginxVpsUser = server.user
      store.nginxVpsPassword = server.password
    }
  } else if (value.startsWith('proj-') || value.startsWith('deploy-')) {
    const projId = value.split('-')[1]
    const proj = store.deployedProjects.find(p => p.id == projId)
    if (proj) {
      store.nginxVpsIp = proj.vpsIp
      store.nginxVpsUser = proj.vpsUser
      if (store.nginxRoutes.length > 0) {
        store.nginxRoutes[0].port = proj.appPort || ''
      }
    }
  } else {
    // Fallback for legacy
    const projId = value
    const proj = store.deployedProjects.find(p => p.id == projId)
    if (proj) {
      store.nginxVpsIp = proj.vpsIp
      store.nginxVpsUser = proj.vpsUser
      if (store.nginxRoutes.length > 0) {
        store.nginxRoutes[0].port = proj.appPort || ''
      }
    }
  }
}

const addNginxRoute = () => {
  store.nginxRoutes.push({ path: '', port: '', isSocket: false, isCors: false })
}

const removeNginxRoute = (idx) => {
  if (store.nginxRoutes.length > 1) {
    store.nginxRoutes.splice(idx, 1)
  }
}

const addNginxConfig = async () => {
  // Validate
  const validRoutes = store.nginxRoutes.filter(r => r.path && r.port)
  if (!store.nginxVpsIp || !store.nginxVpsPassword || !store.nginxDomain || validRoutes.length === 0) {
    alert('Vui lòng nhập đầy đủ thông tin VPS, Tên miền và ít nhất 1 Route hợp lệ')
    return
  }
  
  // Save server info
  await store.saveServer(store.nginxVpsIp, store.nginxVpsUser, store.nginxVpsPassword)

  store.nginxWizardStep = 3 // Terminal step
  store.nginxLogs = [
    `Bắt đầu tiến trình cấu hình Nginx cho tên miền ${store.nginxDomain}`,
    `Đang kết nối SSH tới VPS ${store.nginxVpsIp}...`,
    `Đang kiểm tra và cài đặt Nginx (Quá trình này có thể mất vài phút nếu VPS chưa có Nginx)...`
  ]
  if (store.nginxEnableSsl) {
    store.nginxLogs.push(`Hệ thống sẽ tự động cài đặt chứng chỉ SSL bằng Certbot cho tên miền này.`)
  }
  store.isNginxLoading = true
  
  try {
    const res = await fetch(`${API_CONFIG.baseURL}/nginx/add`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${localStorage.getItem('authToken')}` },
      body: JSON.stringify({ 
        vpsIp: store.nginxVpsIp, vpsUser: store.nginxVpsUser, vpsPassword: store.nginxVpsPassword,
        domain: store.nginxDomain, routes: validRoutes, enableSsl: store.nginxEnableSsl
      })
    })
    const data = await res.json()
    if (res.ok) {
      store.nginxLogs.push(`[THÀNH CÔNG] Đã tạo file cấu hình Reverse Proxy tại /etc/nginx/sites-enabled/${store.nginxDomain}`)
      store.nginxLogs.push(`[THÀNH CÔNG] Đã Reload Nginx.`)
      validRoutes.forEach(r => {
        store.nginxLogs.push(`\nHệ thống đã trỏ đường dẫn ${r.path} tới Port ${r.port}.`)
      })
    } else {
      store.nginxLogs.push(`[LỖI] ${data.error}`)
    }
  } catch (e) {
    store.nginxLogs.push(`[LỖI] Không thể kết nối hoặc cấu hình thất bại: ${e.message}`)
  }
  store.isNginxLoading = false
}
</script>
