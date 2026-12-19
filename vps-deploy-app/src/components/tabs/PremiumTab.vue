<template>
  <div class="space-y-6 animate-fade-in-up">
    <!-- Current Tier Header -->
    <div class="bg-gradient-to-br from-slate-900 via-slate-800 to-slate-900 rounded-2xl p-8 text-white shadow-2xl relative overflow-hidden">
      <div class="absolute top-0 right-0 w-64 h-64 bg-purple-500/20 rounded-full blur-3xl -translate-y-1/2 translate-x-1/2"></div>
      <div class="absolute bottom-0 left-0 w-64 h-64 bg-emerald-500/20 rounded-full blur-3xl translate-y-1/2 -translate-x-1/2"></div>
      <div class="relative">
        <div class="flex items-center gap-3 mb-3">
          <div class="w-12 h-12 rounded-xl bg-white/10 backdrop-blur flex items-center justify-center">
            <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"></polygon></svg>
          </div>
          <span :class="tierHeaderBadge" class="px-3 py-1 rounded-full text-[11px] uppercase font-bold tracking-wider">
            {{ currentTierLabel }}
          </span>
        </div>
        <h2 class="text-3xl font-bold mb-2">
          <template v-if="store.tier === 'free'">Bạn đang dùng gói Miễn phí</template>
          <template v-else-if="store.tier === 'pro'">Bạn là thành viên Pro</template>
          <template v-else>Bạn là thành viên Enterprise</template>
        </h2>
        <p class="text-slate-300 mb-4">
          <template v-if="store.tier === 'free'">
            Bạn còn <strong>{{ store.remainingAutoDeploys }}/{{ store.dailyAutoDeployLimit }}</strong> lượt deploy thủ công hôm nay. CI/CD chỉ dành cho gói Pro/Enterprise.
          </template>
          <template v-else>
            Cảm ơn bạn đã ủng hộ! Gói sẽ tự động gia hạn vào <strong>{{ billingDate }}</strong>.
          </template>
        </p>
        <div v-if="store.tier !== 'free'" class="flex items-center gap-2 text-sm text-slate-300">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"></circle><polyline points="12 6 12 12 16 14"></polyline></svg>
          Ngày gia hạn tiếp theo: <strong>{{ billingDate }}</strong>
        </div>
      </div>
    </div>

    <!-- Features List -->
    <div class="grid md:grid-cols-2 gap-4">
      <div class="bg-white dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-2xl p-5">
        <div class="flex items-center gap-3 mb-3">
          <div :class="store.isPremium ? 'bg-emerald-100 dark:bg-emerald-500/10 text-emerald-600' : 'bg-slate-100 dark:bg-slate-800 text-slate-500'" class="w-10 h-10 rounded-xl flex items-center justify-center">
            <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="18" r="3"></circle><circle cx="6" cy="6" r="3"></circle><circle cx="18" cy="6" r="3"></circle><path d="M18 9v1a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2V9"></path></svg>
          </div>
          <h3 class="font-semibold text-slate-900 dark:text-white">Auto Deploy CI/CD</h3>
        </div>
        <p class="text-sm text-slate-600 dark:text-slate-400 mb-2">Tự động deploy mỗi khi có push hoặc merge PR trên GitHub.</p>
        <span :class="store.isPremium ? 'text-emerald-600 dark:text-emerald-400' : 'text-slate-500'" class="text-xs font-semibold">{{ store.isPremium ? '✓ Đã kích hoạt' : 'Yêu cầu Pro+' }}</span>
      </div>

      <div class="bg-white dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-2xl p-5">
        <div class="flex items-center gap-3 mb-3">
          <div :class="store.isPremium ? 'bg-emerald-100 dark:bg-emerald-500/10 text-emerald-600' : 'bg-slate-100 dark:bg-slate-800 text-slate-500'" class="w-10 h-10 rounded-xl flex items-center justify-center">
            <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2v20M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"></path></svg>
          </div>
          <h3 class="font-semibold text-slate-900 dark:text-white">Auto Nginx & SSL</h3>
        </div>
        <p class="text-sm text-slate-600 dark:text-slate-400 mb-2">Tự động cấu hình Nginx reverse proxy và cài đặt SSL Let's Encrypt.</p>
        <span :class="store.isPremium ? 'text-emerald-600 dark:text-emerald-400' : 'text-slate-500'" class="text-xs font-semibold">{{ store.isPremium ? '✓ Đã kích hoạt' : 'Yêu cầu Pro+' }}</span>
      </div>

      <div class="bg-white dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-2xl p-5">
        <div class="flex items-center gap-3 mb-3">
          <div :class="store.isPremium ? 'bg-emerald-100 dark:bg-emerald-500/10 text-emerald-600' : 'bg-slate-100 dark:bg-slate-800 text-slate-500'" class="w-10 h-10 rounded-xl flex items-center justify-center">
            <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"></circle><polyline points="12 6 12 12 16 14"></polyline></svg>
          </div>
          <h3 class="font-semibold text-slate-900 dark:text-white">Lịch sử & Rollback</h3>
        </div>
        <p class="text-sm text-slate-600 dark:text-slate-400 mb-2">Xem lịch sử và rollback về bất kỳ phiên bản deploy nào trước đó.</p>
        <span :class="store.isPremium ? 'text-emerald-600 dark:text-emerald-400' : 'text-slate-500'" class="text-xs font-semibold">{{ store.isPremium ? '✓ Đã kích hoạt' : 'Yêu cầu Pro+' }}</span>
      </div>

      <div class="bg-white dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-2xl p-5">
        <div class="flex items-center gap-3 mb-3">
          <div :class="store.tier === 'enterprise' ? 'bg-emerald-100 dark:bg-emerald-500/10 text-emerald-600' : 'bg-slate-100 dark:bg-slate-800 text-slate-500'" class="w-10 h-10 rounded-xl flex items-center justify-center">
            <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 12h-4l-3 9L9 3l-3 9H2"></path></svg>
          </div>
          <h3 class="font-semibold text-slate-900 dark:text-white">Server Monitoring</h3>
        </div>
        <p class="text-sm text-slate-600 dark:text-slate-400 mb-2">Theo dõi CPU, RAM, Disk real-time và restart dịch vụ từ xa.</p>
        <span :class="store.tier === 'enterprise' ? 'text-emerald-600 dark:text-emerald-400' : 'text-slate-500'" class="text-xs font-semibold">{{ store.tier === 'enterprise' ? '✓ Đã kích hoạt' : 'Yêu cầu Enterprise' }}</span>
      </div>
    </div>

    <!-- Pricing Plans (only show if not premium) -->
    <div v-if="!store.isPremium" class="space-y-4">
      <h3 class="text-lg font-bold text-slate-900 dark:text-white">Chọn gói nâng cấp</h3>
      <div class="grid md:grid-cols-2 gap-5">
        <div class="bg-white dark:bg-[#111111] border-2 border-emerald-200 dark:border-emerald-500/30 rounded-2xl p-6 relative hover:shadow-xl transition-shadow">
          <div class="absolute top-0 right-0 px-3 py-1 bg-emerald-600 text-white text-[10px] font-bold rounded-bl-lg rounded-tr-2xl">PHỔ BIẾN</div>
          <h4 class="text-xl font-bold text-slate-900 dark:text-white flex items-center gap-2">
            <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-emerald-600"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"></polygon></svg>
            Pro
          </h4>
          <div class="mt-3 mb-4">
            <span class="text-3xl font-bold text-emerald-600 dark:text-emerald-400">{{ formatPrice(store.getTierPrice('pro')) }}</span>
            <span class="text-slate-500 text-sm">/tháng</span>
          </div>
          <ul class="space-y-2 text-sm text-slate-700 dark:text-slate-300">
            <li class="flex items-center gap-2"><span class="text-emerald-600">✓</span>Auto Deploy CI/CD không giới hạn</li>
            <li class="flex items-center gap-2"><span class="text-emerald-600">✓</span>Auto Nginx & SSL</li>
            <li class="flex items-center gap-2"><span class="text-emerald-600">✓</span>Lịch sử & Rollback</li>
            <li class="flex items-center gap-2"><span class="text-emerald-600">✓</span>Hỗ trợ email trong 24h</li>
          </ul>
          <button @click="prepareUpgrade('pro')" class="mt-6 w-full px-5 py-3 bg-emerald-600 hover:bg-emerald-500 text-white font-semibold rounded-xl transition-colors">
            Nâng cấp Pro
          </button>
        </div>

        <div class="bg-white dark:bg-[#111111] border-2 border-purple-200 dark:border-purple-500/30 rounded-2xl p-6 relative hover:shadow-xl transition-shadow">
          <div class="absolute top-0 right-0 px-3 py-1 bg-purple-600 text-white text-[10px] font-bold rounded-bl-lg rounded-tr-2xl">CAO CẤP</div>
          <h4 class="text-xl font-bold text-slate-900 dark:text-white flex items-center gap-2">
            <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-purple-600"><path d="M6 9H4.5a2.5 2.5 0 0 1 0-5H6"></path><path d="M18 9h1.5a2.5 2.5 0 0 0 0-5H18"></path><path d="M4 22h16"></path><path d="M10 14.66V17c0 .55-.47.98-.97 1.21C7.85 18.75 7 20.24 7 22"></path><path d="M14 14.66V17c0 .55.47.98.97 1.21C16.15 18.75 17 20.24 17 22"></path><path d="M18 2H6v7a6 6 0 0 0 12 0V2Z"></path></svg>
            Enterprise
          </h4>
          <div class="mt-3 mb-4">
            <span class="text-3xl font-bold text-purple-600 dark:text-purple-400">{{ formatPrice(store.getTierPrice('enterprise')) }}</span>
            <span class="text-slate-500 text-sm">/tháng</span>
          </div>
          <ul class="space-y-2 text-sm text-slate-700 dark:text-slate-300">
            <li class="flex items-center gap-2"><span class="text-purple-600">✓</span>Tất cả tính năng Pro</li>
            <li class="flex items-center gap-2"><span class="text-purple-600">✓</span>Server Monitoring (CPU/RAM)</li>
            <li class="flex items-center gap-2"><span class="text-purple-600">✓</span>Multi-server management</li>
            <li class="flex items-center gap-2"><span class="text-purple-600">✓</span>Hỗ trợ ưu tiên 24/7</li>
          </ul>
          <button @click="prepareUpgrade('enterprise')" class="mt-6 w-full px-5 py-3 bg-purple-600 hover:bg-purple-500 text-white font-semibold rounded-xl transition-colors">
            Nâng cấp Enterprise
          </button>
        </div>
      </div>
    </div>

    <!-- Upgrade Modal (Wallet) -->
    <div v-if="showUpgradeModal" class="fixed inset-0 z-[60] flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm animate-fade-in">
      <div class="bg-white dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-2xl shadow-2xl w-full max-w-lg overflow-hidden animate-scale-in">
        <div class="px-6 py-4 border-b border-slate-100 dark:border-slate-800 flex justify-between items-center bg-slate-50 dark:bg-[#0A0A0A]">
          <h3 class="text-lg font-bold text-slate-900 dark:text-white">
            Nâng cấp lên {{ upgradeTier === 'pro' ? 'Pro' : 'Enterprise' }}
          </h3>
          <button @click="showUpgradeModal = false" class="text-slate-400 hover:text-slate-600 dark:hover:text-slate-200">
            <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>
          </button>
        </div>
        <div class="p-6 space-y-5">
          <div class="grid grid-cols-2 gap-3">
            <div class="rounded-xl bg-slate-50 dark:bg-[#0A0A0A] border border-slate-200 dark:border-slate-800 p-4">
              <p class="text-xs uppercase font-bold tracking-wide text-slate-500 mb-1">Giá gói</p>
              <p class="text-xl font-bold text-slate-900 dark:text-white">{{ formatPrice(upgradeAmount) }}</p>
            </div>
            <div class="rounded-xl bg-emerald-50 dark:bg-emerald-900/10 border border-emerald-200 dark:border-emerald-500/30 p-4">
              <p class="text-xs uppercase font-bold tracking-wide text-emerald-700 dark:text-emerald-300 mb-1">Số dư ví</p>
              <p class="text-xl font-bold text-emerald-700 dark:text-emerald-300">{{ formatPrice(store.walletBalance) }}</p>
            </div>
          </div>

          <div class="bg-blue-50 dark:bg-blue-900/10 border border-blue-200 dark:border-blue-500/30 rounded-xl p-4 text-sm text-blue-900 dark:text-blue-200">
            <p class="font-semibold mb-1">Thanh toán bằng số dư ví</p>
            <p class="text-xs">Khi xác nhận, hệ thống sẽ trừ trực tiếp <strong>{{ formatPrice(upgradeAmount) }}</strong> từ ví và kích hoạt gói trong 30 ngày.</p>
          </div>

          <div v-if="!hasEnoughBalance" class="bg-red-50 dark:bg-red-900/10 border border-red-200 dark:border-red-500/30 rounded-xl p-3 text-xs text-red-700 dark:text-red-300 flex items-center justify-between gap-3">
            <span><strong>Số dư không đủ.</strong> Vui lòng nạp thêm {{ formatPrice(upgradeAmount - Number(store.walletBalance || 0)) }} trước khi nâng cấp.</span>
            <button type="button" @click="openDeposit" class="shrink-0 px-3 py-1.5 bg-red-600 hover:bg-red-500 text-white rounded-lg font-semibold transition-colors">
              Nạp tiền
            </button>
          </div>

          <div class="flex gap-3">
            <button type="button" @click="showUpgradeModal = false" class="flex-1 px-5 py-2.5 text-sm font-medium text-slate-600 bg-slate-100 hover:bg-slate-200 dark:bg-slate-800 dark:hover:bg-slate-700 dark:text-slate-200 rounded-lg transition-colors">
              Hủy
            </button>
            <button type="button" @click="confirmUpgrade" :disabled="store.upgradeInProgress || !hasEnoughBalance" class="flex-1 px-5 py-2.5 bg-emerald-600 hover:bg-emerald-500 text-white font-semibold rounded-lg transition-colors disabled:opacity-50 flex items-center justify-center gap-2">
              <svg v-if="store.upgradeInProgress" class="animate-spin h-4 w-4" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>
              Xác nhận trừ ví
            </button>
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

const showUpgradeModal = ref(false)
const upgradeTier = ref('pro')
const upgradeAmount = ref(69000)

const tierHeaderBadge = computed(() => {
  if (store.tier === 'enterprise') return 'bg-purple-500/20 text-purple-300 border border-purple-400/30'
  if (store.tier === 'pro') return 'bg-emerald-500/20 text-emerald-300 border border-emerald-400/30'
  return 'bg-white/10 text-slate-300 border border-white/20'
})

const currentTierLabel = computed(() => {
  if (store.tier === 'enterprise') return 'ENTERPRISE'
  if (store.tier === 'pro') return 'PRO'
  return 'FREE'
})

const billingDate = computed(() => {
  if (!store.nextBillingDate) return '—'
  try {
    return new Date(store.nextBillingDate).toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' })
  } catch {
    return store.nextBillingDate
  }
})

const hasEnoughBalance = computed(() => Number(store.walletBalance || 0) >= Number(upgradeAmount.value || 0))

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

const formatPrice = (n) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(Number(n || 0))

const prepareUpgrade = (tier) => {
  upgradeTier.value = tier
  upgradeAmount.value = store.getTierPrice(tier)
  showUpgradeModal.value = true
}

const confirmUpgrade = async () => {
  if (!hasEnoughBalance.value) {
    store.showToast('Số dư ví không đủ. Vui lòng nạp thêm trước khi nâng cấp.', 'error')
    return
  }
  const result = await store.upgradeTier(upgradeTier.value)
  if (result.success) {
    showUpgradeModal.value = false
  }
}
</script>
