<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import Swal from 'sweetalert2'
import { usePremium } from '../composables/usePremium'

const {
  premiumUsers,
  transactions,
  stats,
  pricing,
  loading,
  error,
  fetchPricing,
  savePricing,
  fetchPremiumUsers,
  setUserTier,
  fetchTransactions,
  approveTransaction,
  rejectTransaction,
  fetchStats
} = usePremium()

const activeTab = ref<'users' | 'transactions'>('users')
const search = ref('')
const tierFilter = ref<'all' | 'free' | 'pro' | 'enterprise'>('all')

const pricingForm = ref({ proPrice: '69000', enterprisePrice: '199000' })

const filteredUsers = computed(() => {
  const q = search.value.trim().toLowerCase()
  return premiumUsers.value.filter(u => {
    const matchSearch = !q
      || (u.username || '').toLowerCase().includes(q)
      || (u.email || '').toLowerCase().includes(q)
    const matchTier = tierFilter.value === 'all' || (u.tier || 'free') === tierFilter.value
    return matchSearch && matchTier
  })
})

const pendingTransactions = computed(() => transactions.value.filter(t => t.status === 'pending'))
const paidTransactions = computed(() => transactions.value.filter(t => t.status === 'paid'))

const tierClass = (tier: string) => {
  switch ((tier || 'free').toLowerCase()) {
    case 'pro':
      return 'bg-indigo-500/10 text-indigo-300 border-indigo-500/30'
    case 'enterprise':
      return 'bg-fuchsia-500/10 text-fuchsia-300 border-fuchsia-500/30'
    default:
      return 'bg-slate-500/10 text-slate-300 border-white/10'
  }
}

const formatMoney = (v: any) => Number(v || 0).toLocaleString('vi-VN') + ' ₫'
const formatDate = (s: any) => (s ? new Date(s).toLocaleString('vi-VN') : '—')

const loadAll = async () => {
  await Promise.all([fetchPricing(), fetchPremiumUsers(), fetchTransactions(), fetchStats()])
  pricingForm.value = {
    proPrice: pricing.value.proPrice || '69000',
    enterprisePrice: pricing.value.enterprisePrice || '199000'
  }
}

onMounted(loadAll)

const handleSavePricing = async () => {
  try {
    await savePricing({ ...pricingForm.value })
    Swal.fire({ icon: 'success', title: 'Đã lưu giá gói premium', timer: 1500, showConfirmButton: false })
  } catch (e: any) {
    Swal.fire({ icon: 'error', title: 'Lỗi', text: e?.message || 'Không thể lưu giá' })
  }
}

const changeTier = async (user: any) => {
  const currentTier = (user.tier || 'free').toLowerCase()
  const { value: tier } = await Swal.fire({
    title: `Đổi gói cho ${user.username}`,
    input: 'select',
    inputOptions: {
      free: 'Free',
      pro: 'Pro',
      enterprise: 'Enterprise'
    },
    inputValue: currentTier,
    showCancelButton: true,
    confirmButtonText: 'Tiếp tục',
    cancelButtonText: 'Hủy',
    buttonsStyling: false,
    customClass: {
      confirmButton: 'px-4 py-2 bg-indigo-600 hover:bg-indigo-500 text-white rounded-xl font-bold text-sm mr-3',
      cancelButton: 'px-4 py-2 bg-slate-600 hover:bg-slate-700 text-white rounded-xl font-bold text-sm'
    }
  })
  if (!tier) return

  let days = 30
  if (tier !== 'free') {
    const { value: d } = await Swal.fire({
      title: 'Số ngày hiệu lực',
      input: 'number',
      inputValue: 30,
      inputAttributes: { min: '1', max: '3650' },
      showCancelButton: true,
      confirmButtonText: 'Lưu',
      cancelButtonText: 'Hủy',
      buttonsStyling: false,
      customClass: {
        confirmButton: 'px-4 py-2 bg-emerald-600 hover:bg-emerald-500 text-white rounded-xl font-bold text-sm mr-3',
        cancelButton: 'px-4 py-2 bg-slate-600 hover:bg-slate-700 text-white rounded-xl font-bold text-sm',
        input: 'rounded-lg border-slate-300 dark:bg-slate-700 dark:text-white dark:border-slate-600'
      }
    })
    if (!d) return
    days = Number(d) || 30
  }

  try {
    await setUserTier(user.id, tier, days)
    Swal.fire({ icon: 'success', title: 'Đã cập nhật tier', timer: 1500, showConfirmButton: false })
  } catch (e: any) {
    Swal.fire({ icon: 'error', title: 'Lỗi', text: e?.response?.data?.error || 'Không thể cập nhật' })
  }
}

const approveTx = async (tx: any) => {
  const { value: d } = await Swal.fire({
    title: 'Duyệt giao dịch',
    html: `<div class="text-left text-sm space-y-2">
            <div><b>User:</b> ${tx.user?.username || tx.user?.id}</div>
            <div><b>Gói:</b> ${tx.tier?.toUpperCase()}</div>
            <div><b>Số tiền:</b> ${formatMoney(tx.amount)}</div>
           </div>`,
    input: 'number',
    inputLabel: 'Số ngày premium',
    inputValue: 30,
    showCancelButton: true,
    confirmButtonText: 'Duyệt',
    cancelButtonText: 'Hủy',
    buttonsStyling: false,
    customClass: {
      confirmButton: 'px-4 py-2 bg-emerald-600 hover:bg-emerald-500 text-white rounded-xl font-bold text-sm mr-3',
      cancelButton: 'px-4 py-2 bg-slate-600 hover:bg-slate-700 text-white rounded-xl font-bold text-sm',
      input: 'rounded-lg border-slate-300 dark:bg-slate-700 dark:text-white dark:border-slate-600'
    }
  })
  if (!d) return
  try {
    await approveTransaction(tx.id, Number(d) || 30)
    Swal.fire({ icon: 'success', title: 'Đã duyệt', timer: 1500, showConfirmButton: false })
  } catch (e: any) {
    Swal.fire({ icon: 'error', title: 'Lỗi', text: e?.response?.data?.error || 'Không thể duyệt' })
  }
}

const rejectTx = async (tx: any) => {
  const { value: note } = await Swal.fire({
    title: 'Từ chối giao dịch',
    input: 'text',
    inputLabel: 'Lý do',
    inputPlaceholder: 'Nhập lý do từ chối (không bắt buộc)',
    showCancelButton: true,
    confirmButtonText: 'Từ chối',
    cancelButtonText: 'Hủy',
    buttonsStyling: false,
    customClass: {
      confirmButton: 'px-4 py-2 bg-rose-600 hover:bg-rose-500 text-white rounded-xl font-bold text-sm mr-3',
      cancelButton: 'px-4 py-2 bg-slate-600 hover:bg-slate-700 text-white rounded-xl font-bold text-sm',
      input: 'rounded-lg border-slate-300 dark:bg-slate-700 dark:text-white dark:border-slate-600'
    }
  })
  if (note === null) return
  try {
    await rejectTransaction(tx.id, String(note || ''))
    Swal.fire({ icon: 'success', title: 'Đã từ chối', timer: 1500, showConfirmButton: false })
  } catch (e: any) {
    Swal.fire({ icon: 'error', title: 'Lỗi', text: e?.response?.data?.error || 'Không thể từ chối' })
  }
}
</script>

<template>
  <div class="space-y-6">
    <!-- Header -->
    <div class="bg-white/[0.02] backdrop-blur-2xl p-6 rounded-3xl border border-white/5 flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 relative overflow-hidden shadow-[0_8px_30px_rgba(0,0,0,0.12)]">
      <div class="absolute top-0 right-0 w-64 h-64 bg-fuchsia-500/10 rounded-full blur-[100px] pointer-events-none -translate-y-1/2 translate-x-1/2"></div>
      <div>
        <h3 class="text-2xl font-black text-white flex items-center gap-3 tracking-tight">
          <span class="p-2.5 bg-fuchsia-500/20 text-fuchsia-400 rounded-xl border border-fuchsia-500/30">💎</span>
          Quản Lý Gói Nâng Cấp
        </h3>
        <p class="text-sm text-slate-400 mt-2 font-medium">Cấu hình giá, theo dõi doanh thu, duyệt giao dịch và phân quyền tier cho người dùng.</p>
      </div>
      <button @click="loadAll" class="px-5 py-3 bg-white/5 hover:bg-white/10 text-white font-bold rounded-xl border border-white/10 transition-all flex items-center gap-2">
        <span class="group-hover:rotate-180 transition-transform duration-500">🔄</span> Làm mới
      </button>
    </div>

    <!-- Error banner -->
    <div v-if="error" class="p-4 bg-rose-500/10 border border-rose-500/20 rounded-2xl text-rose-400 text-sm font-bold flex items-center gap-3">
      <span>⚠️</span> {{ error }}
    </div>

    <!-- Stats Grid -->
    <div class="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-4 gap-5">
      <div class="bg-white/[0.02] backdrop-blur-2xl p-5 rounded-3xl border border-white/5 relative overflow-hidden">
        <div class="absolute -top-4 -right-4 w-32 h-32 bg-emerald-500/10 rounded-full blur-[60px]"></div>
        <div class="text-[10px] font-black text-slate-400 uppercase tracking-widest">Doanh thu</div>
        <div class="mt-2 text-2xl font-black text-emerald-400">{{ formatMoney(stats.revenue) }}</div>
        <div class="text-xs text-slate-500 mt-1">{{ stats.paidTransactions || 0 }} giao dịch đã thanh toán</div>
      </div>
      <div class="bg-white/[0.02] backdrop-blur-2xl p-5 rounded-3xl border border-white/5 relative overflow-hidden">
        <div class="absolute -top-4 -right-4 w-32 h-32 bg-amber-500/10 rounded-full blur-[60px]"></div>
        <div class="text-[10px] font-black text-slate-400 uppercase tracking-widest">Chờ duyệt</div>
        <div class="mt-2 text-2xl font-black text-amber-400">{{ stats.pendingTransactions || pendingTransactions.length }}</div>
        <div class="text-xs text-slate-500 mt-1">Giao dịch pending</div>
      </div>
      <div class="bg-white/[0.02] backdrop-blur-2xl p-5 rounded-3xl border border-white/5 relative overflow-hidden">
        <div class="absolute -top-4 -right-4 w-32 h-32 bg-indigo-500/10 rounded-full blur-[60px]"></div>
        <div class="text-[10px] font-black text-slate-400 uppercase tracking-widest">Pro</div>
        <div class="mt-2 text-2xl font-black text-indigo-400">{{ stats.proUsers || 0 }}</div>
        <div class="text-xs text-slate-500 mt-1">Đang dùng gói Pro</div>
      </div>
      <div class="bg-white/[0.02] backdrop-blur-2xl p-5 rounded-3xl border border-white/5 relative overflow-hidden">
        <div class="absolute -top-4 -right-4 w-32 h-32 bg-fuchsia-500/10 rounded-full blur-[60px]"></div>
        <div class="text-[10px] font-black text-slate-400 uppercase tracking-widest">Enterprise</div>
        <div class="mt-2 text-2xl font-black text-fuchsia-400">{{ stats.enterpriseUsers || 0 }}</div>
        <div class="text-xs text-slate-500 mt-1">Đang dùng gói Enterprise</div>
      </div>
    </div>

    <!-- Pricing Card -->
    <div class="bg-white/[0.02] backdrop-blur-2xl rounded-3xl border border-white/5 p-6 shadow-[0_8px_30px_rgba(0,0,0,0.12)]">
      <div class="flex flex-col md:flex-row md:items-end justify-between gap-6">
        <div>
          <h4 class="text-lg font-black text-white tracking-tight">⚙️ Cấu hình giá gói</h4>
          <p class="text-xs text-slate-400 mt-1">Giá hiện đang hiển thị cho người dùng khi nâng cấp.</p>
        </div>
        <div class="flex flex-col sm:flex-row gap-4 w-full md:w-auto">
          <div>
            <label class="block text-[10px] font-black text-slate-400 uppercase tracking-widest mb-2">Giá Pro (VNĐ)</label>
            <input v-model="pricingForm.proPrice" type="number" class="w-full sm:w-44 bg-black/30 border border-white/10 rounded-xl px-4 py-2.5 text-sm text-white focus:outline-none focus:border-indigo-500" />
          </div>
          <div>
            <label class="block text-[10px] font-black text-slate-400 uppercase tracking-widest mb-2">Giá Enterprise (VNĐ)</label>
            <input v-model="pricingForm.enterprisePrice" type="number" class="w-full sm:w-44 bg-black/30 border border-white/10 rounded-xl px-4 py-2.5 text-sm text-white focus:outline-none focus:border-fuchsia-500" />
          </div>
          <button @click="handleSavePricing" :disabled="loading" class="self-end px-6 py-2.5 bg-indigo-600 hover:bg-indigo-500 disabled:opacity-50 text-white font-black rounded-xl transition-all shadow-[0_0_20px_rgba(79,70,229,0.4)]">
            💾 Lưu giá
          </button>
        </div>
      </div>
    </div>

    <!-- Tabs -->
    <div class="flex gap-2 border-b border-white/5">
      <button @click="activeTab = 'users'" :class="activeTab === 'users' ? 'bg-indigo-500/20 text-indigo-400 border-indigo-500/30' : 'bg-white/5 text-slate-400 border-white/10 hover:bg-white/10'" class="px-5 py-2.5 rounded-t-2xl border-b-2 font-black text-xs uppercase tracking-widest transition-all">
        👥 Người dùng ({{ premiumUsers.length }})
      </button>
      <button @click="activeTab = 'transactions'" :class="activeTab === 'transactions' ? 'bg-fuchsia-500/20 text-fuchsia-400 border-fuchsia-500/30' : 'bg-white/5 text-slate-400 border-white/10 hover:bg-white/10'" class="px-5 py-2.5 rounded-t-2xl border-b-2 font-black text-xs uppercase tracking-widest transition-all">
        💳 Giao dịch ({{ transactions.length }})
      </button>
    </div>

    <!-- USERS TAB -->
    <div v-if="activeTab === 'users'" class="space-y-4">
      <div class="bg-white/[0.02] backdrop-blur-2xl rounded-3xl border border-white/5 p-5 flex flex-col md:flex-row gap-3">
        <div class="relative flex-1">
          <input v-model="search" type="text" placeholder="Tìm theo username / email..." class="w-full bg-black/30 border border-white/10 rounded-xl pl-10 pr-4 py-2.5 text-sm text-white placeholder:text-slate-500 focus:outline-none focus:border-indigo-500" />
          <span class="absolute left-3 top-1/2 -translate-y-1/2 text-slate-500">🔍</span>
        </div>
        <select v-model="tierFilter" class="bg-black/30 border border-white/10 rounded-xl px-4 py-2.5 text-sm text-white focus:outline-none focus:border-indigo-500">
          <option value="all">Tất cả tier</option>
          <option value="free">Free</option>
          <option value="pro">Pro</option>
          <option value="enterprise">Enterprise</option>
        </select>
      </div>

      <div class="bg-white/[0.02] backdrop-blur-2xl rounded-3xl border border-white/5 overflow-hidden shadow-[0_8px_30px_rgba(0,0,0,0.12)]">
        <div class="overflow-x-auto custom-scrollbar">
          <table class="w-full text-left whitespace-nowrap md:whitespace-normal">
            <thead>
              <tr class="bg-white/[0.02] text-slate-400 text-xs border-b border-white/5">
                <th class="p-5 font-black uppercase tracking-widest">User</th>
                <th class="p-5 font-black uppercase tracking-widest">Tier</th>
                <th class="p-5 font-black uppercase tracking-widest">Hết hạn</th>
                <th class="p-5 font-black uppercase tracking-widest text-center">Đã dùng / Giới hạn</th>
                <th class="p-5 font-black uppercase tracking-widest text-right">Số dư ví</th>
                <th class="p-5 font-black uppercase tracking-widest text-right">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="filteredUsers.length === 0">
                <td colspan="6" class="p-16 text-center text-slate-500 font-bold">Không có dữ liệu</td>
              </tr>
              <tr v-for="u in filteredUsers" :key="u.id" class="border-b border-white/[0.02] hover:bg-white/[0.04] transition-colors">
                <td class="p-5">
                  <div class="flex items-center gap-3">
                    <div class="w-10 h-10 rounded-xl bg-gradient-to-br from-indigo-500/30 to-fuchsia-500/30 border border-white/10 flex items-center justify-center font-black text-white">
                      {{ (u.username || 'U').charAt(0).toUpperCase() }}
                    </div>
                    <div>
                      <div class="font-black text-white">{{ u.username }}</div>
                      <div class="text-xs text-slate-400">{{ u.email || '—' }}</div>
                    </div>
                  </div>
                </td>
                <td class="p-5">
                  <span :class="['px-3 py-1 text-xs font-black rounded-xl border uppercase tracking-widest', tierClass(u.tier)]">
                    {{ (u.tier || 'free').toUpperCase() }}
                  </span>
                </td>
                <td class="p-5 text-xs text-slate-300 font-mono">{{ formatDate(u.premiumExpiresAt) }}</td>
                <td class="p-5 text-center text-sm">
                  <span class="text-slate-300 font-bold">{{ u.dailyDeployUsed ?? 0 }}</span>
                  <span class="text-slate-500"> / </span>
                  <span class="text-indigo-300 font-bold">{{ (u.dailyDeployLimit >= 2147483647) ? '∞' : u.dailyDeployLimit }}</span>
                </td>
                <td class="p-5 text-right text-emerald-400 font-black">{{ formatMoney(u.walletBalance) }}</td>
                <td class="p-5 text-right">
                  <button @click="changeTier(u)" class="px-3 py-1.5 bg-fuchsia-500/10 hover:bg-fuchsia-500/20 text-fuchsia-300 border border-fuchsia-500/30 rounded-lg text-xs font-black transition-all">
                    🎚️ Đổi tier
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <!-- TRANSACTIONS TAB -->
    <div v-if="activeTab === 'transactions'" class="space-y-4">
      <div v-if="pendingTransactions.length > 0" class="space-y-3">
        <h4 class="text-sm font-black text-amber-300 uppercase tracking-widest">⏳ Đang chờ duyệt ({{ pendingTransactions.length }})</h4>
        <div class="bg-white/[0.02] backdrop-blur-2xl rounded-3xl border border-amber-500/20 overflow-hidden">
          <div class="overflow-x-auto custom-scrollbar">
            <table class="w-full text-left whitespace-nowrap md:whitespace-normal">
              <thead>
                <tr class="bg-amber-500/5 text-amber-200 text-xs border-b border-amber-500/10">
                  <th class="p-5 font-black uppercase tracking-widest">#</th>
                  <th class="p-5 font-black uppercase tracking-widest">User</th>
                  <th class="p-5 font-black uppercase tracking-widest">Gói</th>
                  <th class="p-5 font-black uppercase tracking-widest">Số tiền</th>
                  <th class="p-5 font-black uppercase tracking-widest">Mã GD</th>
                  <th class="p-5 font-black uppercase tracking-widest">Ngày tạo</th>
                  <th class="p-5 font-black uppercase tracking-widest text-right">Thao tác</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="tx in pendingTransactions" :key="tx.id" class="border-b border-white/[0.02] hover:bg-white/[0.04] transition-colors">
                  <td class="p-5 font-mono text-xs text-slate-400">#{{ tx.id }}</td>
                  <td class="p-5 text-white font-bold">{{ tx.user?.username || tx.user?.id }}</td>
                  <td class="p-5">
                    <span :class="['px-3 py-1 text-xs font-black rounded-xl border uppercase tracking-widest', tierClass(tx.tier)]">{{ (tx.tier || '').toUpperCase() }}</span>
                  </td>
                  <td class="p-5 text-emerald-400 font-black">{{ formatMoney(tx.amount) }}</td>
                  <td class="p-5 font-mono text-xs text-slate-400">{{ tx.transactionId }}</td>
                  <td class="p-5 text-xs text-slate-400 font-mono">{{ formatDate(tx.createdAt) }}</td>
                  <td class="p-5 text-right">
                    <div class="flex justify-end gap-2">
                      <button @click="approveTx(tx)" class="px-3 py-1.5 bg-emerald-500/15 hover:bg-emerald-500/30 text-emerald-300 border border-emerald-500/30 rounded-lg text-xs font-black transition-all">✅ Duyệt</button>
                      <button @click="rejectTx(tx)" class="px-3 py-1.5 bg-rose-500/10 hover:bg-rose-500/20 text-rose-300 border border-rose-500/30 rounded-lg text-xs font-black transition-all">❌ Từ chối</button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <h4 class="text-sm font-black text-slate-400 uppercase tracking-widest mt-4">📜 Lịch sử giao dịch ({{ paidTransactions.length }})</h4>
      <div class="bg-white/[0.02] backdrop-blur-2xl rounded-3xl border border-white/5 overflow-hidden">
        <div class="overflow-x-auto custom-scrollbar">
          <table class="w-full text-left whitespace-nowrap md:whitespace-normal">
            <thead>
              <tr class="bg-white/[0.02] text-slate-400 text-xs border-b border-white/5">
                <th class="p-5 font-black uppercase tracking-widest">#</th>
                <th class="p-5 font-black uppercase tracking-widest">User</th>
                <th class="p-5 font-black uppercase tracking-widest">Gói</th>
                <th class="p-5 font-black uppercase tracking-widest">Số tiền</th>
                <th class="p-5 font-black uppercase tracking-widest">Mã GD</th>
                <th class="p-5 font-black uppercase tracking-widest">Trạng thái</th>
                <th class="p-5 font-black uppercase tracking-widest">Ngày</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="transactions.length === 0">
                <td colspan="7" class="p-16 text-center text-slate-500 font-bold">Chưa có giao dịch</td>
              </tr>
              <tr v-for="tx in transactions" :key="tx.id" class="border-b border-white/[0.02] hover:bg-white/[0.04] transition-colors">
                <td class="p-5 font-mono text-xs text-slate-400">#{{ tx.id }}</td>
                <td class="p-5 text-white font-bold">{{ tx.user?.username || tx.user?.id }}</td>
                <td class="p-5">
                  <span :class="['px-3 py-1 text-xs font-black rounded-xl border uppercase tracking-widest', tierClass(tx.tier)]">{{ (tx.tier || '').toUpperCase() }}</span>
                </td>
                <td class="p-5 text-emerald-400 font-black">{{ formatMoney(tx.amount) }}</td>
                <td class="p-5 font-mono text-xs text-slate-400">{{ tx.transactionId }}</td>
                <td class="p-5">
                  <span :class="['px-3 py-1 text-xs font-black rounded-xl border uppercase tracking-widest',
                    tx.status === 'paid' ? 'bg-emerald-500/10 text-emerald-300 border-emerald-500/30'
                    : tx.status === 'rejected' ? 'bg-rose-500/10 text-rose-300 border-rose-500/30'
                    : 'bg-amber-500/10 text-amber-300 border-amber-500/30']">
                    {{ tx.status }}
                  </span>
                </td>
                <td class="p-5 text-xs text-slate-400 font-mono">{{ formatDate(tx.createdAt) }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>
