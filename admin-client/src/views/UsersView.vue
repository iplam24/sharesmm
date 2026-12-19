<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useUsers } from '../composables/useUsers'

const { users, error, fetchUsers, deleteUser, toggleBan, modifyBalance, updateBonus, getUserOrders, getUserApiKey, generateUserApiKey } = useUsers()

// Balance Modal
const showBalanceModal = ref(false)
const selectedUser = ref<any>(null)
const balanceForm = ref({ amount: 0, type: 'ADD', isDeposit: true, description: '' })

// Deep Profile Modal
const showDeepProfile = ref(false)
const activeProfile = ref<any>(null)
const profileOrders = ref<any>(null)
const loadingProfile = ref(false)

// User API Key admin state
const adminRevealedApiKey = ref('')
const adminApiKeyRevealed = ref(false)
const fetchingApiKey = ref(false)
const generatingApiKey = ref(false)

const toggleRevealUserApiKey = async () => {
  if (adminApiKeyRevealed.value) {
    adminApiKeyRevealed.value = false
    return
  }
  if (!adminRevealedApiKey.value && activeProfile.value) {
    fetchingApiKey.value = true
    try {
      const apiKey = await getUserApiKey(activeProfile.value.id)
      adminRevealedApiKey.value = apiKey
    } catch (e) {
      alert('Không thể tải API Key của người dùng')
      return
    } finally {
      fetchingApiKey.value = false
    }
  }
  adminApiKeyRevealed.value = true
}

const handleGenerateUserApiKey = async () => {
  if (!activeProfile.value) return
  if (!confirm('Bạn có chắc chắn muốn cấp lại API Key mới? API Key cũ sẽ bị vô hiệu hóa lập tức!')) return
  generatingApiKey.value = true
  try {
    const newKey = await generateUserApiKey(activeProfile.value.id)
    adminRevealedApiKey.value = newKey
    adminApiKeyRevealed.value = true
    alert('Đã tạo API Key mới thành công!')
  } catch (e) {
    alert('Lỗi khi tạo API Key')
  } finally {
    generatingApiKey.value = false
  }
}

const openBalanceModal = (user: any) => {
  selectedUser.value = user
  balanceForm.value = { amount: 0, type: 'ADD', isDeposit: true, description: '' }
  showBalanceModal.value = true
}

const submitBalance = async () => {
  if (selectedUser.value && balanceForm.value.amount > 0) {
    try {
      await modifyBalance(selectedUser.value.id, balanceForm.value.amount, balanceForm.value.type as any, balanceForm.value.isDeposit, balanceForm.value.description)
      showBalanceModal.value = false
    } catch (e) {
      // error handled
    }
  }
}

const openDeepProfile = async (user: any) => {
  activeProfile.value = user
  adminRevealedApiKey.value = ''
  adminApiKeyRevealed.value = false
  showDeepProfile.value = true
  loadingProfile.value = true
  try {
    const orders = await getUserOrders(user.id, 0, 5) // Fetch top 5 recent orders
    profileOrders.value = orders.content
  } catch (e) {
    profileOrders.value = []
  } finally {
    loadingProfile.value = false
  }
}

onMounted(() => {
  fetchUsers()
})
</script>

<template>
  <div class="space-y-6">
    <!-- Header Section V2 -->
    <div class="bg-white/[0.02] backdrop-blur-2xl p-6 rounded-3xl border border-white/5 flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 relative overflow-hidden shadow-[0_8px_30px_rgba(0,0,0,0.12)]">
      <div class="absolute top-0 right-0 w-64 h-64 bg-indigo-500/10 rounded-full blur-[100px] pointer-events-none -translate-y-1/2 translate-x-1/2"></div>
      
      <div>
        <h3 class="text-2xl font-black text-white flex items-center gap-3 tracking-tight">
          <span class="p-2.5 bg-indigo-500/20 text-indigo-400 rounded-xl border border-indigo-500/30">👥</span> 
          Hồ Sơ Người Dùng
        </h3>
        <p class="text-sm text-slate-400 mt-2 font-medium">Quản lý chuyên sâu tài khoản, số dư, và phân tích hoạt động (Deep Profiling).</p>
      </div>
      
      <div class="flex gap-3 w-full sm:w-auto">
        <button @click="fetchUsers(0)" class="w-full sm:w-auto px-6 py-3 bg-white/[0.02] hover:bg-white/10 text-white font-bold rounded-xl border border-white/10 transition-all flex items-center justify-center gap-2 group">
          <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 group-hover:rotate-180 transition-transform duration-500" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" /></svg>
          Làm mới
        </button>
      </div>
    </div>

    <div v-if="error" class="p-4 bg-rose-500/10 border border-rose-500/20 rounded-2xl text-rose-400 text-sm font-bold flex items-center gap-3">
      <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" /></svg>
      {{ error }}
    </div>

    <!-- Data Table V2 -->
    <div class="bg-white/[0.02] backdrop-blur-2xl rounded-3xl border border-white/5 overflow-hidden shadow-[0_8px_30px_rgba(0,0,0,0.12)]">
      <div class="overflow-x-auto custom-scrollbar">
        <table class="w-full text-left border-collapse whitespace-nowrap md:whitespace-normal">
          <thead>
            <tr class="bg-white/[0.02] text-slate-400 text-xs border-b border-white/5">
              <th class="p-5 font-black uppercase tracking-widest w-16">ID</th>
              <th class="p-5 font-black uppercase tracking-widest">Định Danh</th>
              <th class="p-5 font-black uppercase tracking-widest">Tài Chính & Bonus</th>
              <th class="p-5 font-black uppercase tracking-widest text-center">Trạng Thái</th>
              <th class="p-5 font-black uppercase tracking-widest text-right">Quản Trị Tối Cao</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="users?.content?.length === 0">
              <td colspan="5" class="p-16 text-center text-slate-500">
                <div class="flex flex-col items-center justify-center">
                  <div class="w-20 h-20 bg-white/5 rounded-full flex items-center justify-center mb-4">
                    <span class="text-4xl opacity-50">👻</span>
                  </div>
                  <p class="font-bold text-lg text-slate-400">Không tìm thấy dữ liệu</p>
                </div>
              </td>
            </tr>
            <tr v-for="user in users?.content" :key="user.id" class="border-b border-white/[0.02] hover:bg-white/[0.04] transition-colors group">
              <td class="p-5 text-indigo-400 font-mono text-sm font-bold">#{{ user.id }}</td>
              <td class="p-5">
                <div class="flex items-center gap-4">
                  <div class="w-12 h-12 rounded-2xl bg-gradient-to-br from-indigo-500/20 to-purple-500/20 border border-indigo-500/30 flex items-center justify-center text-indigo-300 font-black text-lg shadow-[0_0_15px_rgba(99,102,241,0.1)] group-hover:scale-110 transition-transform">
                    {{ user.username?.charAt(0).toUpperCase() || 'U' }}
                  </div>
                  <div>
                    <div class="font-black text-white text-base cursor-pointer hover:text-indigo-400 transition-colors" @click="openDeepProfile(user)">{{ user.username }}</div>
                    <div v-if="user.rank" class="text-[10px] font-black text-fuchsia-400 mt-1.5 bg-fuchsia-500/10 border border-fuchsia-500/20 inline-block px-2.5 py-0.5 rounded-md uppercase tracking-widest">{{ user.rank.name }}</div>
                    <div v-else class="text-[10px] font-black text-slate-400 mt-1.5 bg-white/5 border border-white/10 inline-block px-2.5 py-0.5 rounded-md uppercase tracking-widest">MEMBER</div>
                  </div>
                </div>
              </td>
              <td class="p-5">
                <div class="font-black text-emerald-400 text-base drop-shadow-[0_0_8px_rgba(52,211,153,0.3)]">Dư: {{ Number(user.wallet?.balance || 0).toLocaleString() }} ₫</div>
                <div class="text-xs text-slate-400 mt-1 font-bold">Nạp: {{ Number(user.wallet?.totalDeposit || 0).toLocaleString() }} ₫</div>
                
                <div class="flex items-center gap-2 mt-3 p-2 bg-black/20 rounded-xl border border-white/5 w-max">
                  <span class="text-[10px] font-black text-indigo-400 uppercase tracking-widest">Bonus:</span>
                  <input type="number" v-model="user.depositBonusPercent" class="w-12 p-1 text-xs bg-white/5 border border-white/10 rounded-lg focus:border-indigo-500 outline-none text-white text-center font-bold">
                  <span class="text-xs text-slate-500 font-bold">%</span>
                  <button @click="updateBonus(user.id, user.depositBonusPercent)" class="px-2.5 py-1 bg-indigo-500/20 text-indigo-300 text-[10px] font-black rounded-lg border border-indigo-500/30 hover:bg-indigo-500/40 transition-colors">LƯU</button>
                </div>
              </td>
              <td class="p-5 text-center">
                <button @click="toggleBan(user.id)" :class="['px-4 py-1.5 rounded-xl text-xs font-black transition-all border uppercase tracking-wider', user.active ? 'bg-emerald-500/10 text-emerald-400 border-emerald-500/20 hover:bg-emerald-500/20' : 'bg-rose-500/10 text-rose-400 border-rose-500/20 hover:bg-rose-500/20']">
                  {{ user.active ? 'Bình thường' : 'Bị Khóa' }}
                </button>
              </td>
              <td class="p-5 text-right">
                <div class="flex gap-2 justify-end opacity-100 lg:opacity-0 group-hover:opacity-100 transition-opacity">
                  <button @click="openDeepProfile(user)" class="p-2.5 text-indigo-400 bg-indigo-500/10 hover:bg-indigo-500/20 rounded-xl transition-colors border border-indigo-500/20" title="Deep Profile">
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" /><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" /></svg>
                  </button>
                  <button @click="openBalanceModal(user)" class="p-2.5 text-emerald-400 bg-emerald-500/10 hover:bg-emerald-500/20 rounded-xl transition-colors border border-emerald-500/20" title="Cộng/Trừ Tiền">
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6" /></svg>
                  </button>
                  <button @click="deleteUser(user.id)" class="p-2.5 text-rose-400 bg-rose-500/10 hover:bg-rose-500/20 rounded-xl transition-colors border border-rose-500/20" title="Xóa">
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" /></svg>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Phân trang V2 -->
    <div class="p-4 border border-white/5 rounded-2xl flex flex-col sm:flex-row justify-between items-center gap-4 bg-white/[0.02] backdrop-blur-2xl">
      <span class="text-sm text-slate-400 font-bold tracking-wide">Trang <span class="text-white bg-white/10 px-2 py-0.5 rounded-md mx-1">{{ (users?.number || 0) + 1 }}</span> / {{ users?.totalPages || 1 }}</span>
      <div class="flex gap-2 w-full sm:w-auto">
        <button @click="fetchUsers(users.number - 1)" :disabled="!users || users.number === 0" class="flex-1 sm:flex-none px-5 py-2.5 border border-white/10 rounded-xl bg-white/5 hover:bg-white/10 disabled:opacity-30 disabled:cursor-not-allowed text-sm font-black text-slate-300 transition-all uppercase tracking-wider">« Trước</button>
        <button @click="fetchUsers(users.number + 1)" :disabled="!users || users.number >= (users.totalPages - 1) || users.totalPages === 0" class="flex-1 sm:flex-none px-5 py-2.5 border border-white/10 rounded-xl bg-white/5 hover:bg-white/10 disabled:opacity-30 disabled:cursor-not-allowed text-sm font-black text-slate-300 transition-all uppercase tracking-wider">Sau »</button>
      </div>
    </div>

    <!-- Deep Profile Modal (V2 PROMAX) -->
    <transition name="modal">
      <div v-if="showDeepProfile" class="fixed inset-0 z-[110] flex items-center justify-center p-4">
        <div class="absolute inset-0 bg-black/60 backdrop-blur-md transition-opacity" @click="showDeepProfile = false"></div>
        
        <div class="modal-content bg-[#0b1120]/90 backdrop-blur-2xl border border-white/10 rounded-[2rem] w-full max-w-4xl max-h-[90vh] shadow-[0_0_50px_rgba(0,0,0,0.5)] overflow-hidden relative z-10 flex flex-col">
          
          <div class="p-8 border-b border-white/5 bg-gradient-to-r from-indigo-500/10 to-purple-500/10 flex justify-between items-center relative">
            <div class="absolute top-0 right-0 w-32 h-32 bg-indigo-500/20 rounded-full blur-[50px]"></div>
            <div class="flex items-center gap-5 relative z-10">
              <div class="w-16 h-16 rounded-2xl bg-indigo-500 flex items-center justify-center text-white font-black text-3xl shadow-[0_0_20px_rgba(99,102,241,0.5)]">
                {{ activeProfile?.username?.charAt(0).toUpperCase() }}
              </div>
              <div>
                <h3 class="text-3xl font-black text-white tracking-tight">{{ activeProfile?.username }}</h3>
                <div class="flex items-center gap-3 mt-2">
                  <span class="text-xs font-bold text-slate-400 bg-black/30 px-3 py-1 rounded-lg">ID: #{{ activeProfile?.id }}</span>
                  <span v-if="activeProfile?.rank" class="text-xs font-black text-fuchsia-400 bg-fuchsia-500/10 px-3 py-1 rounded-lg uppercase tracking-widest border border-fuchsia-500/20">{{ activeProfile?.rank.name }}</span>
                </div>
              </div>
            </div>
            <button @click="showDeepProfile = false" class="text-slate-400 hover:text-white p-2 rounded-xl hover:bg-white/10 transition-colors relative z-10">
              <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" /></svg>
            </button>
          </div>
          
          <div class="p-8 overflow-y-auto custom-scrollbar flex-1 space-y-8">
            <!-- Grid 1: Tài chính & Bảo mật -->
            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              
              <div class="bg-white/5 border border-white/5 rounded-2xl p-6 relative overflow-hidden">
                <div class="absolute top-2 right-2 text-4xl opacity-5">💰</div>
                <h4 class="text-sm font-black text-slate-400 uppercase tracking-widest mb-4">Tài Chính</h4>
                <div class="space-y-4">
                  <div>
                    <div class="text-xs text-slate-500 font-bold mb-1">Số dư hiện tại</div>
                    <div class="text-2xl font-black text-emerald-400 drop-shadow-[0_0_8px_rgba(52,211,153,0.3)]">{{ Number(activeProfile?.wallet?.balance || 0).toLocaleString() }} ₫</div>
                  </div>
                  <div>
                    <div class="text-xs text-slate-500 font-bold mb-1">Tổng tiền đã nạp</div>
                    <div class="text-lg font-bold text-white">{{ Number(activeProfile?.wallet?.totalDeposit || 0).toLocaleString() }} ₫</div>
                  </div>
                  <button @click="openBalanceModal(activeProfile)" class="w-full py-2.5 mt-2 bg-indigo-500/20 hover:bg-indigo-500/30 text-indigo-400 font-bold rounded-xl border border-indigo-500/30 transition-colors text-sm">
                    Cộng/Trừ Tiền Nhanh
                  </button>
                </div>
              </div>

              <div class="bg-white/5 border border-white/5 rounded-2xl p-6 relative overflow-hidden">
                <div class="absolute top-2 right-2 text-4xl opacity-5">🔐</div>
                <h4 class="text-sm font-black text-slate-400 uppercase tracking-widest mb-4">Bảo Mật & API</h4>
                <div class="space-y-4">
                  <div>
                    <div class="text-xs text-slate-500 font-bold mb-1">Trạng thái tài khoản</div>
                    <div :class="['inline-block px-3 py-1 text-xs font-black rounded-lg border uppercase tracking-wider', activeProfile?.active ? 'bg-emerald-500/10 text-emerald-400 border-emerald-500/20' : 'bg-rose-500/10 text-rose-400 border-rose-500/20']">
                      {{ activeProfile?.active ? 'Hoạt động' : 'Đang bị khóa' }}
                    </div>
                  </div>
                  <div>
                    <div class="text-xs text-slate-500 font-bold mb-1">API Key</div>
                    <div class="flex items-center gap-2">
                      <div class="relative flex-1">
                        <input :type="adminApiKeyRevealed ? 'text' : 'password'" readonly :value="adminRevealedApiKey || '••••••••••••••••••••••••••••••••'" class="w-full bg-black/30 border border-white/5 rounded-lg p-2 pr-10 text-xs font-mono text-slate-400 outline-none">
                        <button @click="toggleRevealUserApiKey" class="absolute right-2 top-1/2 -translate-y-1/2 text-slate-400 hover:text-white transition-colors" :title="adminApiKeyRevealed ? 'Ẩn API Key' : 'Hiện API Key'">
                          <span v-if="fetchingApiKey" class="animate-spin inline-block w-4 h-4 border-2 border-slate-400 border-t-transparent rounded-full"></span>
                          <span v-else-if="adminApiKeyRevealed">👁️</span>
                          <span v-else>👁️</span>
                        </button>
                      </div>
                      <button @click="handleGenerateUserApiKey" class="p-2 bg-fuchsia-500/20 text-fuchsia-400 border border-fuchsia-500/30 rounded-lg hover:bg-fuchsia-500/30 transition-colors" title="Cấp mới API Key" :disabled="generatingApiKey">
                        <span v-if="generatingApiKey" class="animate-spin inline-block w-4 h-4 border-2 border-fuchsia-400 border-t-transparent rounded-full"></span>
                        <svg v-else xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" /></svg>
                      </button>
                    </div>
                  </div>
                </div>
              </div>

            </div>

            <!-- Grid 2: Lịch sử đơn hàng gần đây -->
            <div>
              <h4 class="text-sm font-black text-slate-400 uppercase tracking-widest mb-4 flex items-center gap-2">
                <span class="text-indigo-400">🛒</span> Đơn Hàng Gần Đây
              </h4>
              <div class="bg-white/5 border border-white/5 rounded-2xl overflow-hidden">
                <div v-if="loadingProfile" class="p-8 text-center text-indigo-400">
                  <span class="animate-spin inline-block w-8 h-8 border-4 border-indigo-400 border-t-transparent rounded-full"></span>
                </div>
                <div v-else-if="!profileOrders || profileOrders.length === 0" class="p-8 text-center text-slate-500 font-bold">
                  Khách hàng này chưa có đơn hàng nào.
                </div>
                <table v-else class="w-full text-left text-sm">
                  <thead>
                    <tr class="bg-black/20 text-slate-500 border-b border-white/5">
                      <th class="p-4 font-black uppercase tracking-wider text-xs">Mã Đơn</th>
                      <th class="p-4 font-black uppercase tracking-wider text-xs">Dịch Vụ</th>
                      <th class="p-4 font-black uppercase tracking-wider text-xs text-right">Chi phí</th>
                      <th class="p-4 font-black uppercase tracking-wider text-xs text-center">Trạng Thái</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="order in profileOrders" :key="order.id" class="border-b border-white/5 hover:bg-white/5 transition-colors">
                      <td class="p-4 font-mono text-xs text-slate-400">#{{ order.id }}</td>
                      <td class="p-4">
                        <div class="font-bold text-white max-w-[200px] truncate" :title="order.service?.name">{{ order.service?.name || 'N/A' }}</div>
                        <div class="text-xs text-slate-500 mt-1">SL: <span class="font-bold text-slate-300">{{ order.quantity }}</span></div>
                      </td>
                      <td class="p-4 text-right font-black text-emerald-400">{{ Number(order.charge).toLocaleString() }} ₫</td>
                      <td class="p-4 text-center">
                        <span :class="['px-2.5 py-1 text-[10px] font-black rounded-md uppercase tracking-wider', 
                          order.status === 'Completed' ? 'bg-emerald-500/20 text-emerald-400' : 
                          order.status === 'Pending' ? 'bg-amber-500/20 text-amber-400' : 
                          'bg-slate-500/20 text-slate-400'
                        ]">
                          {{ order.status }}
                        </span>
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        </div>
      </div>
    </transition>

    <!-- Balance Modal V2 (Giữ nguyên logic, update UI) -->
    <transition name="modal">
      <div v-if="showBalanceModal" class="fixed inset-0 z-[120] flex items-center justify-center p-4">
        <div class="absolute inset-0 bg-black/60 backdrop-blur-md transition-opacity" @click="showBalanceModal = false"></div>
        
        <div class="modal-content bg-[#0b1120] border border-white/10 rounded-[2rem] w-full max-w-md shadow-2xl relative z-10 overflow-hidden">
          <div class="p-6 border-b border-white/5 bg-gradient-to-r from-emerald-500/10 to-teal-500/10">
            <h3 class="text-xl font-black text-white flex items-center gap-3 tracking-tight">
              <span class="p-2 bg-emerald-500/20 text-emerald-400 rounded-xl border border-emerald-500/30">💳</span>
              Cộng/Trừ Số Dư
            </h3>
            <p class="text-sm text-slate-400 mt-2 ml-14 font-medium">User: <span class="font-bold text-emerald-400">{{ selectedUser?.username }}</span></p>
          </div>
          
          <div class="p-6 space-y-6">
            <div>
              <label class="block text-xs font-black text-slate-400 uppercase tracking-widest mb-3">Loại giao dịch</label>
              <div class="flex gap-4">
                <label class="flex-1 flex flex-col items-center justify-center gap-2 p-4 border-2 rounded-2xl cursor-pointer transition-all" :class="balanceForm.type === 'ADD' ? 'border-emerald-500 bg-emerald-500/10 text-emerald-400 shadow-[0_0_15px_rgba(52,211,153,0.2)]' : 'border-white/5 bg-white/5 text-slate-500 hover:border-white/20'">
                  <input type="radio" v-model="balanceForm.type" value="ADD" class="hidden">
                  <span class="text-2xl mb-1">➕</span>
                  <span class="font-black text-sm uppercase tracking-wider">Cộng tiền</span>
                </label>
                <label class="flex-1 flex flex-col items-center justify-center gap-2 p-4 border-2 rounded-2xl cursor-pointer transition-all" :class="balanceForm.type === 'DEDUCT' ? 'border-rose-500 bg-rose-500/10 text-rose-400 shadow-[0_0_15px_rgba(244,63,94,0.2)]' : 'border-white/5 bg-white/5 text-slate-500 hover:border-white/20'">
                  <input type="radio" v-model="balanceForm.type" value="DEDUCT" class="hidden">
                  <span class="text-2xl mb-1">➖</span>
                  <span class="font-black text-sm uppercase tracking-wider">Trừ tiền</span>
                </label>
              </div>
            </div>
            
            <div>
              <label class="block text-xs font-black text-slate-400 uppercase tracking-widest mb-3">Số tiền (VNĐ)</label>
              <div class="relative">
                <span class="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400 font-bold">₫</span>
                <input type="number" v-model="balanceForm.amount" class="w-full pl-10 p-4 bg-black/40 border border-white/10 rounded-2xl focus:border-indigo-500 outline-none transition-all font-black text-xl text-white shadow-inner">
              </div>
            </div>

            <div v-if="balanceForm.type === 'ADD'" class="bg-indigo-500/10 p-5 rounded-2xl border border-indigo-500/20">
              <label class="flex items-start gap-4 cursor-pointer">
                <div class="mt-0.5">
                  <input type="checkbox" v-model="balanceForm.isDeposit" class="w-5 h-5 rounded border-white/10 bg-black/40 text-indigo-500 focus:ring-0 focus:ring-offset-0">
                </div>
                <div>
                  <span class="block text-sm font-black text-indigo-400">Tính vào Tổng Nạp (Lên Cấp)</span>
                  <span class="block text-xs text-slate-400 mt-1 font-medium leading-relaxed">Nếu check, số tiền này sẽ cộng vào tổng nạp giúp người dùng có thể đạt mốc VIP mới.</span>
                </div>
              </label>
            </div>

            <div>
              <label class="block text-xs font-black text-slate-400 uppercase tracking-widest mb-3">Ghi chú</label>
              <input type="text" v-model="balanceForm.description" class="w-full p-4 bg-black/40 border border-white/10 rounded-2xl focus:border-indigo-500 outline-none transition-all text-sm text-white font-medium shadow-inner" placeholder="VD: Nạp qua Momo, đền bù lỗi...">
            </div>
          </div>

          <div class="p-6 border-t border-white/5 flex justify-end gap-4 bg-black/20">
            <button @click="showBalanceModal = false" class="px-6 py-3 font-bold text-slate-400 bg-white/5 hover:bg-white/10 rounded-xl transition-colors">Hủy</button>
            <button @click="submitBalance" class="px-8 py-3 font-black text-white bg-indigo-600 hover:bg-indigo-500 rounded-xl transition-all shadow-[0_0_20px_rgba(79,70,229,0.4)]">XÁC NHẬN</button>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<style scoped>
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
  transition: transform 0.4s cubic-bezier(0.16, 1, 0.3, 1), opacity 0.4s ease;
}
.modal-enter-from .modal-content,
.modal-leave-to .modal-content {
  transform: scale(0.95) translateY(20px);
  opacity: 0;
}

.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 10px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.2);
}
</style>
