<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import Swal from 'sweetalert2'
import { usePremium } from '../composables/usePremium'
import { useSmmApi } from '../composables/useSmmApi'

const { status, loading, error, fetchStatus, requestUpgrade } = usePremium()
const { balance, currency, getBalance } = useSmmApi()

const upgrading = ref<'pro' | 'enterprise' | null>(null)

const currentTier = computed(() => (status.value?.tier || 'free').toLowerCase())
const isPro = computed(() => currentTier.value === 'pro')
const isEnterprise = computed(() => currentTier.value === 'enterprise')
const isFree = computed(() => currentTier.value === 'free')

const dailyUsed = computed(() => status.value?.dailyAutoDeployUsed ?? 0)
const dailyLimit = computed(() => {
  const l = status.value?.dailyAutoDeployLimit ?? 5
  return l >= 2147483647 ? '∞' : l
})
const walletBalance = computed(() => {
  const v = status.value?.paymentInfo?.walletBalance
  return Number(v ?? balance.value ?? 0)
})
const proPrice = computed(() => Number(status.value?.paymentInfo?.proPrice ?? 69000))
const enterprisePrice = computed(() => Number(status.value?.paymentInfo?.enterprisePrice ?? 199000))
const nextBilling = computed(() => status.value?.nextBillingDate || '')

const formatMoney = (n: number) =>
  new Intl.NumberFormat('vi-VN').format(Number(n || 0)) + ' ' + (currency.value || 'đ')

const tierBadgeClass = computed(() => {
  if (isPro.value) return 'bg-indigo-500/15 text-indigo-300 border-indigo-500/30'
  if (isEnterprise.value) return 'bg-fuchsia-500/15 text-fuchsia-300 border-fuchsia-500/30'
  return 'bg-slate-500/10 text-slate-300 border-white/10'
})

const tierIcon = computed(() => {
  if (isPro.value) return '🚀'
  if (isEnterprise.value) return '💎'
  return '🌱'
})

const dailyProgressPct = computed(() => {
  if (typeof dailyLimit.value === 'string') return 0
  if (dailyLimit.value <= 0) return 0
  return Math.min(100, Math.round((dailyUsed.value / dailyLimit.value) * 100))
})

onMounted(async () => {
  await fetchStatus()
  await getBalance()
})

const upgrade = async (tier: 'pro' | 'enterprise') => {
  const price = tier === 'pro' ? proPrice.value : enterprisePrice.value
  if (walletBalance.value < price) {
    Swal.fire({
      icon: 'warning',
      title: 'Số dư ví không đủ',
      html: `Bạn cần <b>${formatMoney(price)}</b> để nâng cấp gói <b>${tier.toUpperCase()}</b>.<br/>Vui lòng nạp thêm trước khi nâng cấp.`,
      confirmButtonText: 'Đã hiểu',
      buttonsStyling: false,
      customClass: { confirmButton: 'px-6 py-2.5 bg-indigo-600 hover:bg-indigo-500 text-white rounded-xl font-bold' }
    })
    return
  }

  const confirmRes = await Swal.fire({
    icon: 'question',
    title: `Xác nhận nâng cấp lên ${tier.toUpperCase()}`,
    html: `
      <div class="text-left text-sm space-y-2 leading-relaxed">
        <div>Số tiền sẽ trừ trong ví: <b>${formatMoney(price)}</b></div>
        <div>Số dư ví sau khi trừ: <b>${formatMoney(walletBalance.value - price)}</b></div>
        <div>Thời hạn: <b>30 ngày</b></div>
      </div>
    `,
    showCancelButton: true,
    confirmButtonText: 'Nâng cấp ngay',
    cancelButtonText: 'Hủy',
    buttonsStyling: false,
    customClass: {
      confirmButton: 'px-5 py-2.5 bg-indigo-600 hover:bg-indigo-500 text-white rounded-xl font-bold text-sm mr-3',
      cancelButton: 'px-5 py-2.5 bg-slate-600 hover:bg-slate-700 text-white rounded-xl font-bold text-sm'
    }
  })
  if (!confirmRes.isConfirmed) return

  upgrading.value = tier
  try {
    const result = await requestUpgrade(tier, undefined, price)
    await getBalance()
    Swal.fire({
      icon: 'success',
      title: 'Nâng cấp thành công!',
      html: `<div class="text-sm">Gói của bạn: <b>${result.newTier?.toUpperCase() || tier.toUpperCase()}</b><br/>Số dư còn lại: <b>${formatMoney(result.walletBalance)}</b></div>`,
      timer: 2500,
      showConfirmButton: false
    })
  } catch (e: any) {
    Swal.fire({
      icon: 'error',
      title: 'Nâng cấp thất bại',
      text: e?.response?.data?.error || 'Có lỗi xảy ra, vui lòng thử lại.'
    })
  } finally {
    upgrading.value = null
  }
}
</script>

<template>
  <div class="space-y-6 pb-12 animate-fade-in">
    <!-- Hero -->
    <div class="rounded-3xl bg-gradient-to-r from-slate-900 via-indigo-950 to-fuchsia-950 p-8 text-white shadow-2xl relative overflow-hidden">
      <div class="absolute -top-32 -left-32 w-72 h-72 bg-indigo-500/30 rounded-full filter blur-[120px]"></div>
      <div class="absolute -bottom-32 -right-32 w-72 h-72 bg-fuchsia-500/30 rounded-full filter blur-[120px]"></div>

      <div class="relative z-10 flex flex-col md:flex-row md:items-center justify-between gap-6">
        <div>
          <div class="flex items-center gap-3 mb-3">
            <span :class="['px-3 py-1 text-xs font-black rounded-xl border uppercase tracking-widest', tierBadgeClass]">
              {{ tierIcon }} {{ currentTier.toUpperCase() }}
            </span>
            <span v-if="isFree" class="text-xs text-slate-300 font-bold">Free 5 lượt manual deploy / ngày</span>
            <span v-else-if="nextBilling" class="text-xs text-slate-300 font-bold">Hết hạn: {{ new Date(nextBilling).toLocaleString('vi-VN') }}</span>
          </div>
          <h1 class="text-3xl md:text-4xl font-black tracking-tight">Nâng cấp Premium</h1>
          <p class="text-slate-300 mt-2 text-sm md:text-base">Mở khoá Auto CI/CD, Auto Nginx, số lượt deploy không giới hạn và nhiều quyền lợi khác.</p>
        </div>
        <div class="text-right">
          <div class="text-[10px] font-black text-slate-400 uppercase tracking-widest">Số dư ví</div>
          <div class="text-3xl md:text-4xl font-black text-emerald-300 drop-shadow-[0_0_10px_rgba(52,211,153,0.4)]">{{ formatMoney(walletBalance) }}</div>
          <router-link :to="{ name: 'topup' }" class="inline-flex mt-2 text-xs font-bold text-indigo-300 hover:text-indigo-200">+ Nạp thêm →</router-link>
        </div>
      </div>
    </div>

    <!-- Daily usage -->
    <div class="rounded-2xl border border-white/10 bg-white/[0.02] backdrop-blur-2xl p-6 shadow-[0_8px_30px_rgba(0,0,0,0.12)]">
      <div class="flex items-center justify-between mb-3">
        <h3 class="text-base font-black text-white tracking-tight">📊 Lượt manual deploy hôm nay</h3>
        <span class="text-xs text-slate-400 font-bold">{{ dailyUsed }} / {{ dailyLimit }}</span>
      </div>
      <div class="w-full h-3 bg-white/5 rounded-full overflow-hidden border border-white/10">
        <div class="h-full bg-gradient-to-r from-indigo-500 to-fuchsia-500" :style="{ width: dailyProgressPct + '%' }"></div>
      </div>
      <p class="text-xs text-slate-400 mt-2">
        <span v-if="isFree">Bạn đang ở gói Free, giới hạn <b>5 lượt/ngày</b> cho deploy thường. CI/CD auto yêu cầu Premium.</span>
        <span v-else>Gói Premium không giới hạn lượt manual deploy.</span>
      </p>
    </div>

    <!-- Pricing Cards -->
    <div class="grid grid-cols-1 md:grid-cols-3 gap-5">
      <!-- Free -->
      <div class="rounded-2xl border border-white/10 bg-white/[0.02] backdrop-blur-2xl p-6 flex flex-col">
        <div class="flex items-center gap-2 mb-2">
          <span class="text-2xl">🌱</span>
          <h3 class="text-lg font-black text-white">Free</h3>
        </div>
        <p class="text-xs text-slate-400 mb-4">Phù hợp trải nghiệm</p>
        <div class="text-3xl font-black text-white">0 <span class="text-sm font-bold text-slate-400">đ</span></div>
        <ul class="mt-4 space-y-2 text-sm text-slate-300 flex-1">
          <li class="flex gap-2"><span class="text-emerald-400">✓</span> 5 lượt manual deploy/ngày</li>
          <li class="flex gap-2"><span class="text-emerald-400">✓</span> Triển khai đầy đủ platform</li>
          <li class="flex gap-2"><span class="text-rose-400">✗</span> Không có Auto CI/CD</li>
          <li class="flex gap-2"><span class="text-rose-400">✗</span> Không có Auto Nginx</li>
        </ul>
        <button disabled class="mt-6 w-full py-2.5 bg-white/5 border border-white/10 text-slate-400 rounded-xl font-bold cursor-not-allowed">Gói hiện tại</button>
      </div>

      <!-- Pro -->
      <div :class="['rounded-2xl border p-6 flex flex-col relative overflow-hidden', isPro ? 'border-indigo-500/50 bg-indigo-500/5' : 'border-white/10 bg-white/[0.02]']">
        <div class="absolute -top-8 -right-8 w-32 h-32 bg-indigo-500/30 rounded-full filter blur-[60px]"></div>
        <div class="flex items-center gap-2 mb-2 relative z-10">
          <span class="text-2xl">🚀</span>
          <h3 class="text-lg font-black text-white">Pro</h3>
          <span v-if="isPro" class="ml-auto text-[10px] font-black px-2 py-0.5 rounded-full border border-indigo-500/40 bg-indigo-500/20 text-indigo-200">ĐANG DÙNG</span>
        </div>
        <p class="text-xs text-slate-400 mb-4 relative z-10">Cho cá nhân / startup</p>
        <div class="text-3xl font-black text-white relative z-10">{{ formatMoney(proPrice) }}</div>
        <ul class="mt-4 space-y-2 text-sm text-slate-300 flex-1 relative z-10">
          <li class="flex gap-2"><span class="text-emerald-400">✓</span> Không giới hạn lượt manual deploy</li>
          <li class="flex gap-2"><span class="text-emerald-400">✓</span> Auto CI/CD với GitHub webhook</li>
          <li class="flex gap-2"><span class="text-emerald-400">✓</span> Auto Nginx reverse proxy</li>
          <li class="flex gap-2"><span class="text-emerald-400">✓</span> 30 ngày hiệu lực</li>
        </ul>
        <button v-if="!isPro" @click="upgrade('pro')" :disabled="upgrading !== null"
          class="mt-6 w-full py-2.5 bg-indigo-600 hover:bg-indigo-500 disabled:opacity-50 text-white rounded-xl font-black transition-all shadow-[0_0_20px_rgba(79,70,229,0.4)] relative z-10">
          {{ upgrading === 'pro' ? 'Đang xử lý...' : 'Nâng cấp Pro' }}
        </button>
        <button v-else disabled class="mt-6 w-full py-2.5 bg-indigo-500/20 text-indigo-200 rounded-xl font-black cursor-not-allowed relative z-10">Gói hiện tại</button>
      </div>

      <!-- Enterprise -->
      <div :class="['rounded-2xl border p-6 flex flex-col relative overflow-hidden', isEnterprise ? 'border-fuchsia-500/50 bg-fuchsia-500/5' : 'border-white/10 bg-white/[0.02]']">
        <div class="absolute -top-8 -right-8 w-32 h-32 bg-fuchsia-500/30 rounded-full filter blur-[60px]"></div>
        <div class="flex items-center gap-2 mb-2 relative z-10">
          <span class="text-2xl">💎</span>
          <h3 class="text-lg font-black text-white">Enterprise</h3>
          <span v-if="isEnterprise" class="ml-auto text-[10px] font-black px-2 py-0.5 rounded-full border border-fuchsia-500/40 bg-fuchsia-500/20 text-fuchsia-200">ĐANG DÙNG</span>
        </div>
        <p class="text-xs text-slate-400 mb-4 relative z-10">Cho doanh nghiệp / team lớn</p>
        <div class="text-3xl font-black text-white relative z-10">{{ formatMoney(enterprisePrice) }}</div>
        <ul class="mt-4 space-y-2 text-sm text-slate-300 flex-1 relative z-10">
          <li class="flex gap-2"><span class="text-emerald-400">✓</span> Toàn bộ quyền lợi của Pro</li>
          <li class="flex gap-2"><span class="text-emerald-400">✓</span> Hỗ trợ ưu tiên 24/7</li>
          <li class="flex gap-2"><span class="text-emerald-400">✓</span> Nhiều máy chủ &amp; dự án không giới hạn</li>
          <li class="flex gap-2"><span class="text-emerald-400">✓</span> 30 ngày hiệu lực</li>
        </ul>
        <button v-if="!isEnterprise" @click="upgrade('enterprise')" :disabled="upgrading !== null"
          class="mt-6 w-full py-2.5 bg-fuchsia-600 hover:bg-fuchsia-500 disabled:opacity-50 text-white rounded-xl font-black transition-all shadow-[0_0_20px_rgba(217,70,239,0.4)] relative z-10">
          {{ upgrading === 'enterprise' ? 'Đang xử lý...' : 'Nâng cấp Enterprise' }}
        </button>
        <button v-else disabled class="mt-6 w-full py-2.5 bg-fuchsia-500/20 text-fuchsia-200 rounded-xl font-black cursor-not-allowed relative z-10">Gói hiện tại</button>
      </div>
    </div>

    <!-- Error -->
    <div v-if="error" class="rounded-2xl border border-rose-500/30 bg-rose-500/10 p-4 text-rose-200 text-sm font-bold">
      ⚠️ {{ error }}
    </div>

    <!-- Refresh -->
    <div class="text-right">
      <button @click="fetchStatus" :disabled="loading"
        class="px-4 py-2 bg-white/5 hover:bg-white/10 border border-white/10 text-slate-200 rounded-xl text-xs font-black transition-all">
        {{ loading ? 'Đang tải...' : '🔄 Làm mới' }}
      </button>
    </div>
  </div>
</template>
