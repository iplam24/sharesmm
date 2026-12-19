<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useAuth } from '../composables/useAuth'
import apiClient from '../services/apiClient'
import Swal from 'sweetalert2'

const { getMe } = useAuth()
const user = ref<any>(null)
const loading = ref(true)
const generatingKey = ref(false)
const apiKeyRevealed = ref(false)
const revealedApiKey = ref('')
const fetchingKey = ref(false)

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const emailForm = ref({
  email: ''
})

const updatingPassword = ref(false)
const updatingEmail = ref(false)
const activeTab = ref<'curl' | 'node' | 'python'>('curl')

const loadUser = async () => {
  loading.value = true
  try {
    user.value = await getMe()
    if (user.value?.email) {
      emailForm.value.email = user.value.email
    }
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}

const updateEmail = async () => {
  updatingEmail.value = true
  try {
    const res = await apiClient.post('/user/profile/change-email', { email: emailForm.value.email })
    await Swal.fire('Thành công', res.data.message, 'success')
  } catch (err: any) {
    await Swal.fire('Thất bại', err.response?.data?.error || 'Không thể cập nhật email', 'error')
  } finally {
    updatingEmail.value = false
  }
}

const updatePassword = async () => {
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    return Swal.fire('Lỗi', 'Mật khẩu mới không khớp!', 'error')
  }
  
  updatingPassword.value = true
  try {
    const res = await apiClient.post('/user/profile/change-password', {
      oldPassword: passwordForm.value.oldPassword,
      newPassword: passwordForm.value.newPassword
    })
    await Swal.fire('Thành công', res.data.message, 'success')
    passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
  } catch (err: any) {
    await Swal.fire('Thất bại', err.response?.data?.error || 'Không thể đổi mật khẩu', 'error')
  } finally {
    updatingPassword.value = false
  }
}

const toggleRevealApiKey = async () => {
  if (apiKeyRevealed.value) {
    apiKeyRevealed.value = false
    return
  }
  
  if (!revealedApiKey.value) {
    fetchingKey.value = true
    try {
      const res = await apiClient.get('/user/profile/apikey')
      revealedApiKey.value = res.data.apiKey
    } catch (err: any) {
      Swal.fire('Lỗi', 'Không thể lấy API Key', 'error')
      return
    } finally {
      fetchingKey.value = false
    }
  }
  
  apiKeyRevealed.value = true
}

const generateApiKey = async () => {
  const result = await Swal.fire({
    title: 'Tạo mới API Key?',
    text: 'API Key cũ của bạn sẽ bị vô hiệu hóa ngay lập tức. Đảm bảo bạn đã cập nhật mã mới vào hệ thống của mình.',
    icon: 'warning',
    showCancelButton: true,
    confirmButtonColor: '#3b82f6',
    cancelButtonColor: '#64748b',
    confirmButtonText: 'Đồng ý tạo mới',
    cancelButtonText: 'Đóng'
  })

  if (!result.isConfirmed) return

  generatingKey.value = true
  try {
    const res = await apiClient.post('/user/profile/generate-apikey')
    revealedApiKey.value = res.data.apiKey
    apiKeyRevealed.value = true
    if (user.value) {
      user.value.hasApiKey = true
    }
    await Swal.fire('Thành công', 'Đã tạo API Key mới!', 'success')
  } catch (err: any) {
    await Swal.fire('Thất bại', err.response?.data?.error || 'Không thể tạo API Key', 'error')
  } finally {
    generatingKey.value = false
  }
}

const copyApiKey = async () => {
  let keyToCopy = revealedApiKey.value
  if (!keyToCopy) {
    try {
      const res = await apiClient.get('/user/profile/apikey')
      revealedApiKey.value = res.data.apiKey
      keyToCopy = res.data.apiKey
    } catch (err: any) {
      await Swal.fire('Lỗi', 'Không thể lấy API Key để sao chép', 'error')
      return
    }
  }

  try {
    await navigator.clipboard.writeText(keyToCopy)
    await Swal.fire({
      icon: 'success',
      title: 'Đã sao chép!',
      text: 'API Key đã được copy vào clipboard.',
      timer: 1500,
      showConfirmButton: false
    })
  } catch (err) {
    console.error('Failed to copy', err)
  }
}

const snippetCode = computed(() => {
  const key = revealedApiKey.value || 'YOUR_API_KEY'
  const base = typeof window !== 'undefined' ? window.location.origin + '/api' : 'https://subvippro.com/api'
  
  if (activeTab.value === 'curl') {
    return `curl -X POST "${base}/order/create" \\
  -H "Authorization: Bearer ${key}" \\
  -H "Content-Type: application/json" \\
  -d '{
    "service": 123,
    "link": "https://facebook.com/username",
    "quantity": 1000
  }'`
  }
  if (activeTab.value === 'node') {
    return `const axios = require('axios');

axios.post('${base}/order/create', {
  service: 123,
  link: 'https://facebook.com/username',
  quantity: 1000
}, {
  headers: {
    'Authorization': 'Bearer ${key}'
  }
})
.then(res => console.log(res.data))
.catch(err => console.error(err));`
  }
  return `import requests

url = "${base}/order/create"
headers = {
    "Authorization": "Bearer ${key}"
}
data = {
    "service": 123,
    "link": "https://facebook.com/username",
    "quantity": 1000
}

response = requests.post(url, json=data, headers=headers)
print(response.json())`
})

onMounted(() => {
  loadUser()
})
</script>

<template>
  <div class="space-y-6 pb-12">
    <!-- Premium Header Banner -->
    <div class="rounded-3xl bg-gradient-to-r from-slate-950 via-slate-900 to-indigo-950 border border-slate-700/40 p-8 text-white shadow-xl relative overflow-hidden flex flex-col md:flex-row items-center justify-between gap-6">
      <div class="absolute inset-0 tech-grid-bg opacity-10 pointer-events-none"></div>
      <div class="absolute top-0 right-0 w-64 h-64 bg-indigo-500/10 rounded-full blur-3xl pointer-events-none"></div>
      
      <div class="relative z-10 space-y-2">
        <span class="px-3 py-1 bg-indigo-500/20 text-indigo-300 border border-indigo-500/30 rounded-full text-xs font-bold uppercase tracking-wider animate-pulse">My Profile</span>
        <h2 class="text-3xl font-black tracking-tight bg-gradient-to-r from-white to-slate-300 bg-clip-text text-transparent">Cấu Hình Tài Khoản</h2>
        <p class="text-slate-400 font-medium text-sm">Quản lý bảo mật thông tin tài khoản và kết nối giao thức API nhà phân phối.</p>
      </div>

      <div v-if="user" class="relative z-10 flex items-center gap-4 bg-slate-900/60 border border-slate-700/40 px-6 py-4 rounded-2xl backdrop-blur-md">
        <div class="w-14 h-14 rounded-full bg-gradient-to-tr from-blue-500 via-indigo-500 to-purple-600 p-0.5 shadow-lg shadow-indigo-500/10">
          <div class="w-full h-full rounded-full bg-slate-900 flex items-center justify-center font-black text-xl text-white">
            {{ user.username.charAt(0).toUpperCase() }}
          </div>
        </div>
        <div>
          <div class="text-xs text-slate-400 uppercase tracking-widest font-bold">Thành viên</div>
          <div class="text-lg font-bold text-white">{{ user.username }}</div>
        </div>
      </div>
    </div>

    <div v-if="loading" class="py-16 flex justify-center">
      <div class="h-12 w-12 animate-spin rounded-full border-4 border-slate-200 border-t-indigo-600"></div>
    </div>

    <div v-else-if="user" class="space-y-6">
      
      <!-- Primary Profile & Password Forms Grid -->
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
        
        <!-- Account Info Card -->
        <div class="bg-white dark:bg-slate-900 rounded-3xl p-6 shadow-sm border border-slate-200 dark:border-slate-800 space-y-6 hover:shadow-lg transition-all duration-300 relative overflow-hidden group">
          <div class="absolute top-0 left-0 w-full h-[3px] bg-gradient-to-r from-blue-500 to-indigo-500 opacity-60"></div>
          
          <h3 class="text-lg font-bold text-slate-800 dark:text-white flex items-center gap-2">
            <svg class="w-5 h-5 text-indigo-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"></path></svg>
            Thông Tin Tài Khoản
          </h3>
          
          <div class="space-y-4">
            <div class="flex items-center justify-between p-4 bg-slate-50 dark:bg-slate-800/40 rounded-2xl border border-slate-100 dark:border-slate-800">
              <span class="text-xs font-bold text-slate-400 uppercase tracking-wider">Tên đăng nhập</span>
              <span class="font-bold text-slate-800 dark:text-slate-200 font-mono">{{ user.username }}</span>
            </div>
            
            <div class="flex flex-col p-4 bg-slate-50 dark:bg-slate-800/40 rounded-2xl border border-slate-100 dark:border-slate-800 gap-3">
              <span class="text-xs font-bold text-slate-400 uppercase tracking-wider">Địa chỉ Email</span>
              <div class="flex gap-2">
                <input type="email" v-model="emailForm.email" placeholder="Nhập email liên hệ..." 
                       class="flex-1 bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-700 rounded-xl px-4 py-2.5 font-medium text-sm text-slate-700 dark:text-slate-200 outline-none focus:border-indigo-500 focus:ring-1 focus:ring-indigo-500/30" />
                <button @click="updateEmail" :disabled="updatingEmail" 
                        class="px-5 py-2.5 bg-gradient-to-r from-blue-600 to-indigo-650 hover:from-blue-700 hover:to-indigo-700 text-white font-bold rounded-xl transition-all disabled:opacity-50 text-xs shadow-md shadow-blue-500/10 active:scale-95">
                  {{ updatingEmail ? 'Lưu...' : 'Cập nhật' }}
                </button>
              </div>
            </div>
            
            <div class="flex items-center justify-between p-4 bg-slate-50 dark:bg-slate-800/40 rounded-2xl border border-slate-100 dark:border-slate-800">
              <span class="text-xs font-bold text-slate-400 uppercase tracking-wider">Cấp bậc hệ thống</span>
              <span class="font-bold text-indigo-600 dark:text-indigo-400 px-3.5 py-1 bg-indigo-500/10 dark:bg-indigo-500/20 border border-indigo-500/25 rounded-lg text-xs uppercase tracking-wide">
                {{ user.rank?.name || 'Member' }}
              </span>
            </div>
            
            <div class="flex items-center justify-between p-4 bg-slate-50 dark:bg-slate-800/40 rounded-2xl border border-slate-100 dark:border-slate-800">
              <span class="text-xs font-bold text-slate-400 uppercase tracking-wider">Số dư ví hiện tại</span>
              <span class="font-bold text-emerald-600 dark:text-emerald-450 text-xl font-mono">
                {{ Number(user.balance || 0).toLocaleString() }}đ
              </span>
            </div>
          </div>
        </div>

        <!-- Change Password Card -->
        <div class="bg-white dark:bg-slate-900 rounded-3xl p-6 shadow-sm border border-slate-200 dark:border-slate-800 space-y-6 hover:shadow-lg transition-all duration-300 relative overflow-hidden group">
          <div class="absolute top-0 left-0 w-full h-[3px] bg-gradient-to-r from-indigo-500 to-purple-500 opacity-60"></div>
          
          <h3 class="text-lg font-bold text-slate-800 dark:text-white flex items-center gap-2">
            <svg class="w-5 h-5 text-purple-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z"></path></svg>
            Đổi Mật Khẩu Bảo Mật
          </h3>
          
          <div class="space-y-4">
            <div>
              <label class="block text-xs font-bold text-slate-400 dark:text-slate-500 uppercase tracking-wider mb-1">Mật khẩu cũ</label>
              <input type="password" v-model="passwordForm.oldPassword" 
                     class="w-full bg-slate-50 dark:bg-slate-800/40 border border-slate-200 dark:border-slate-700 rounded-2xl px-4 py-3 font-medium text-sm text-slate-700 dark:text-slate-200 outline-none focus:border-indigo-500 focus:ring-1 focus:ring-indigo-500/30" placeholder="Nhập mật khẩu hiện tại" />
            </div>
            <div>
              <label class="block text-xs font-bold text-slate-400 dark:text-slate-500 uppercase tracking-wider mb-1">Mật khẩu mới</label>
              <input type="password" v-model="passwordForm.newPassword" 
                     class="w-full bg-slate-50 dark:bg-slate-800/40 border border-slate-200 dark:border-slate-700 rounded-2xl px-4 py-3 font-medium text-sm text-slate-700 dark:text-slate-200 outline-none focus:border-indigo-500 focus:ring-1 focus:ring-indigo-500/30" placeholder="Mật khẩu tối thiểu 6 ký tự" />
            </div>
            <div>
              <label class="block text-xs font-bold text-slate-400 dark:text-slate-500 uppercase tracking-wider mb-1">Xác nhận mật khẩu mới</label>
              <input type="password" v-model="passwordForm.confirmPassword" 
                     class="w-full bg-slate-50 dark:bg-slate-800/40 border border-slate-200 dark:border-slate-700 rounded-2xl px-4 py-3 font-medium text-sm text-slate-700 dark:text-slate-200 outline-none focus:border-indigo-500 focus:ring-1 focus:ring-indigo-500/30" placeholder="Nhập lại mật khẩu mới" />
            </div>
            <button 
              @click="updatePassword"
              :disabled="updatingPassword || !passwordForm.oldPassword || !passwordForm.newPassword"
              class="w-full py-3.5 bg-gradient-to-r from-indigo-600 to-purple-650 hover:from-indigo-700 hover:to-purple-700 text-white font-bold rounded-2xl transition-all shadow-lg shadow-indigo-500/10 disabled:opacity-50 mt-2 active:scale-98"
            >
              {{ updatingPassword ? 'Đang cập nhật mật khẩu...' : 'Lưu Thay Đổi Mật Khẩu' }}
            </button>
          </div>
        </div>

      </div>

      <!-- API Key & Code Developer Integration Terminal -->
      <div class="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-3xl p-6 shadow-sm space-y-6 hover:shadow-lg transition-all duration-300">
        <div class="flex flex-col lg:flex-row justify-between items-start lg:items-center gap-4 border-b border-slate-100 dark:border-slate-800 pb-4">
          <div class="space-y-1">
            <h3 class="text-lg font-bold text-slate-800 dark:text-white flex items-center gap-2">
              <svg class="w-5 h-5 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 7a2 2 0 012 2m4 0a6 6 0 01-7.743 5.743L11 17H9v2H7v2H4a1 1 0 01-1-1v-2.586a1 1 0 01.293-.707l5.964-5.964A6 6 0 1121 9z"></path></svg>
              Kết Nối Hệ Thống API (Developer Mode)
            </h3>
            <p class="text-xs text-slate-400">Sử dụng API Key bảo mật này để tự động tích hợp gửi đơn hàng dịch vụ từ site của bạn lên đại lý.</p>
          </div>
          <div>
            <button 
              @click="generateApiKey"
              :disabled="generatingKey"
              class="px-5 py-2.5 bg-slate-950 hover:bg-slate-900 dark:bg-blue-600 dark:hover:bg-blue-700 text-white font-bold rounded-xl text-xs transition-all disabled:opacity-50 shadow-md active:scale-95"
            >
              {{ generatingKey ? 'Đang tạo...' : (user.hasApiKey || revealedApiKey ? 'Tạo Lại API Key Mới' : 'Tạo API Key Kết Nối') }}
            </button>
          </div>
        </div>

        <div class="grid grid-cols-1 lg:grid-cols-12 gap-6 items-stretch">
          <!-- API Token Input -->
          <div class="lg:col-span-5 flex flex-col justify-center space-y-4">
            <div class="space-y-2">
              <label class="block text-xs font-bold text-slate-400 dark:text-slate-500 uppercase tracking-wider">API Authentication Token</label>
              <div class="relative group/key">
                <input 
                  :type="apiKeyRevealed ? 'text' : 'password'"
                  :value="apiKeyRevealed ? revealedApiKey : (user.hasApiKey ? '••••••••••••••••••••••••••••••••' : 'CHƯA CÓ API KEY KẾT NỐI')"
                  readonly
                  class="w-full bg-slate-50 dark:bg-slate-800/40 border border-slate-200 dark:border-slate-700 rounded-2xl py-4 pl-4 pr-24 font-mono text-xs text-slate-700 dark:text-slate-350 outline-none focus:border-blue-500 select-all"
                />
                <div class="absolute right-3 top-1/2 -translate-y-1/2 flex items-center gap-1.5">
                  <button 
                    v-if="user.hasApiKey || revealedApiKey"
                    @click="toggleRevealApiKey"
                    :disabled="fetchingKey"
                    class="p-2.5 bg-white dark:bg-slate-800 text-slate-400 hover:text-blue-500 border border-slate-100 dark:border-slate-700 rounded-xl transition-all shadow-sm active:scale-90"
                    :title="apiKeyRevealed ? 'Ẩn API Key' : 'Hiển thị API Key'"
                  >
                    <!-- Eye Open / Close SVG -->
                    <svg v-if="apiKeyRevealed" class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13.875 18.825A10.05 10.05 0 0112 19c-4.478 0-8.268-2.943-9.543-7a9.97 9.97 0 011.563-3.029m5.858.908a3 3 0 114.243 4.243M9.878 9.878l4.242 4.242M9.88 9.88l-3.29-3.29m7.532 7.532l3.29 3.29M3 3l3.59 3.59m0 0A9.953 9.953 0 0112 5c4.478 0 8.268 2.943 9.543 7a10.025 10.025 0 01-4.132 5.411m0 0L21 21"></path></svg>
                    <svg v-else class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"></path><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542 7z"></path></svg>
                  </button>
                  <button 
                    v-if="user.hasApiKey || revealedApiKey"
                    @click="copyApiKey"
                    class="p-2.5 bg-white dark:bg-slate-800 text-slate-400 hover:text-blue-500 border border-slate-100 dark:border-slate-700 rounded-xl transition-all shadow-sm active:scale-90"
                    title="Sao chép"
                  >
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z"></path></svg>
                  </button>
                </div>
              </div>
            </div>
            
            <div class="p-4 bg-blue-550/5 dark:bg-blue-500/5 rounded-2xl border border-blue-500/10 text-xs text-blue-600 dark:text-blue-400 leading-relaxed">
              <span class="font-bold block mb-1">Lưu ý quan trọng:</span>
              Mã API Key có quyền hạn đặt đơn hàng trực tiếp và trừ tiền từ số dư của bạn. Vui lòng bảo mật tuyệt đối, tuyệt đối không chia sẻ mã này cho bất kỳ ai.
            </div>
          </div>

          <!-- Code Integration Terminal -->
          <div class="lg:col-span-7 bg-slate-950 text-slate-200 rounded-2xl border border-slate-800 p-5 shadow-2xl relative overflow-hidden flex flex-col justify-between hologram-scanlines min-h-[260px]">
            <!-- Terminal Header -->
            <div class="flex items-center justify-between pb-3 border-b border-slate-800/80 mb-4">
              <div class="flex items-center gap-2">
                <span class="w-3.5 h-3.5 rounded-full bg-red-500/85"></span>
                <span class="w-3.5 h-3.5 rounded-full bg-amber-500/85"></span>
                <span class="w-3.5 h-3.5 rounded-full bg-emerald-500/85"></span>
                <span class="text-xs text-slate-500 font-mono ml-2">api_client_example.sh</span>
              </div>
              <div class="flex bg-slate-900 border border-slate-800/60 p-0.5 rounded-lg text-[10px] font-bold font-mono">
                <button @click="activeTab = 'curl'" :class="activeTab === 'curl' ? 'bg-blue-600 text-white' : 'text-slate-400 hover:text-slate-200'" class="px-2.5 py-1 rounded-md transition-colors">cURL</button>
                <button @click="activeTab = 'node'" :class="activeTab === 'node' ? 'bg-blue-600 text-white' : 'text-slate-400 hover:text-slate-200'" class="px-2.5 py-1 rounded-md transition-colors ml-0.5">NodeJS</button>
                <button @click="activeTab = 'python'" :class="activeTab === 'python' ? 'bg-blue-600 text-white' : 'text-slate-400 hover:text-slate-200'" class="px-2.5 py-1 rounded-md transition-colors ml-0.5">Python</button>
              </div>
            </div>
            
            <!-- Terminal Body -->
            <div class="flex-1 overflow-x-auto text-[11px] font-mono text-cyan-400/90 leading-relaxed selection:bg-cyan-500/35 select-all custom-scrollbar whitespace-pre">
              {{ snippetCode }}
            </div>
            
            <!-- Terminal Footer -->
            <div class="pt-3 border-t border-slate-800/80 flex items-center justify-between text-[10px] text-slate-500 font-mono mt-4">
              <span>Status: READY (200 OK)</span>
              <span class="animate-pulse text-emerald-500">● LIVE RUNNING</span>
            </div>
          </div>
        </div>
      </div>
      
    </div>
  </div>
</template>

<style scoped>
/* Scoped styles */
</style>
