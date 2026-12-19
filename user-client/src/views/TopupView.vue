<script setup lang="ts">
import { ref, onUnmounted, onMounted } from 'vue'
import apiClient from '../services/apiClient'
import Swal from 'sweetalert2'
import { useSmmApi } from '../composables/useSmmApi'

// Sửa mức nạp tối thiểu ở đây
const MIN_TOPUP = ref<number>(10000)

const { getBalance } = useSmmApi()

const amount = ref<number>(50000)
const loading = ref(false)

interface PayOsResponse {
  success: boolean
  bin: string
  accountNumber: string
  accountName: string
  amount: number
  description: string
  orderCode: number
  qrCode: string
  expiredAt: number
}

const paymentInfo = ref<PayOsResponse | null>(null)
let pollInterval: any = null
const countdown = ref<string>('15:00')
let countdownInterval: any = null

const startCountdown = (expiredAt: number) => {
  if (countdownInterval) clearInterval(countdownInterval)
  const updateTimer = () => {
    const now = Math.floor(Date.now() / 1000)
    const diff = expiredAt - now
    if (diff <= 0) {
      clearInterval(countdownInterval)
      countdownInterval = null
      countdown.value = '00:00'
      cancelPayment()
      Swal.fire('Hết hạn', 'Mã QR thanh toán này đã hết hạn sau 15 phút. Vui lòng tạo mã mới.', 'info')
    } else {
      const m = Math.floor(diff / 60).toString().padStart(2, '0')
      const s = (diff % 60).toString().padStart(2, '0')
      countdown.value = `${m}:${s}`
    }
  }
  updateTimer()
  countdownInterval = setInterval(updateTimer, 1000)
}

const predefinedAmounts = [
  { value: 20000, label: '20,000 đ' },
  { value: 50000, label: '50,000 đ' },
  { value: 100000, label: '100,000 đ' },
  { value: 200000, label: '200,000 đ' },
  { value: 500000, label: '500,000 đ' },
  { value: 1000000, label: '1,000,000 đ' }
]

onMounted(() => {
  const savedPayment = localStorage.getItem('pending_payment')
  if (savedPayment) {
    try {
      const data = JSON.parse(savedPayment)
      const now = Math.floor(Date.now() / 1000)
      if (data.expiredAt > now) {
        paymentInfo.value = data
        startPolling(data.orderCode)
        startCountdown(data.expiredAt)
      } else {
        localStorage.removeItem('pending_payment')
      }
    } catch (e) {
      localStorage.removeItem('pending_payment')
    }
  }
})

onUnmounted(() => {
  if (pollInterval) clearInterval(pollInterval)
  if (countdownInterval) clearInterval(countdownInterval)
})

const startPolling = (orderCode: number) => {
  if (pollInterval) clearInterval(pollInterval)
  pollInterval = setInterval(async () => {
    try {
      const res = await apiClient.get(`/payment/check-status/${orderCode}`)
      if (res.data.paid) {
        clearInterval(pollInterval)
        pollInterval = null
        paymentInfo.value = null
        localStorage.removeItem('pending_payment')
        if (countdownInterval) clearInterval(countdownInterval)
        
        await getBalance() // Reload balance in Layout
        
        await Swal.fire({
          title: 'NẠP TIỀN THÀNH CÔNG!',
          html: '<div class="text-xl font-bold text-emerald-600 mt-2">Tiền đã được cộng vào ví của bạn</div>',
          icon: 'success',
          confirmButtonText: 'Tuyệt vời',
          background: '#fff',
          backdrop: `
            rgba(0,0,0,0.8)
            url("https://i.gifer.com/7sbn.gif")
            center top
            no-repeat
          `
        })
      }
    } catch (e) {
      console.error('Polling error', e)
    }
  }, 3000)
}

const handleTopup = async () => {
  if (!amount.value || amount.value < MIN_TOPUP.value) {
    await Swal.fire('Cảnh báo', `Số tiền nạp tối thiểu là ${new Intl.NumberFormat('vi-VN').format(MIN_TOPUP.value)} VND`, 'warning')
    return
  }

  loading.value = true
  try {
    const response = await apiClient.post<PayOsResponse>('/payment/create-link', {
      amount: amount.value
    })
    paymentInfo.value = response.data
    localStorage.setItem('pending_payment', JSON.stringify(response.data))
    startPolling(response.data.orderCode)
    startCountdown(response.data.expiredAt)
  } catch (err: any) {
    await Swal.fire('Thất bại', err.response?.data?.error || 'Không thể tạo link thanh toán lúc này.', 'error')
  } finally {
    loading.value = false
  }
}

const copiedStatus = ref<Record<string, boolean>>({
  accountNumber: false,
  amount: false,
  description: false
})

const isFlipped = ref(false)
const card3DRotation = ref('rotateX(0deg) rotateY(0deg)')

const handleCard3DMove = (e: MouseEvent) => {
  const card = e.currentTarget as HTMLElement
  if (!card) return
  const rect = card.getBoundingClientRect()
  const x = e.clientX - rect.left
  const y = e.clientY - rect.top
  const centerX = rect.width / 2
  const centerY = rect.height / 2
  // Maximum tilt of 10 degrees
  const rotateX = -(y - centerY) / 10
  const rotateY = (x - centerX) / 10
  card3DRotation.value = `rotateX(${rotateX}deg) rotateY(${rotateY}deg)`
}

const handleCard3DLeave = () => {
  card3DRotation.value = 'rotateX(0deg) rotateY(0deg)'
}

const copyField = (field: 'accountNumber' | 'amount' | 'description', val: string | number) => {
  navigator.clipboard.writeText(val.toString())
  copiedStatus.value[field] = true
  
  // Auto-flip card based on the location of the field
  if (field === 'description') {
    isFlipped.value = true
  } else {
    isFlipped.value = false
  }

  setTimeout(() => {
    copiedStatus.value[field] = false
  }, 2000)
  
  Swal.fire({
    toast: true,
    position: 'top-end',
    icon: 'success',
    title: 'Đã sao chép!',
    showConfirmButton: false,
    timer: 1000
  })
}

const cancelPayment = () => {
  paymentInfo.value = null
  localStorage.removeItem('pending_payment')
  isFlipped.value = false
  card3DRotation.value = 'rotateX(0deg) rotateY(0deg)'
  if (pollInterval) {
    clearInterval(pollInterval)
    pollInterval = null
  }
  if (countdownInterval) {
    clearInterval(countdownInterval)
    countdownInterval = null
  }
}
</script>

<template>
  <div class="space-y-6 pb-12 animate-fade-in">
    
    <!-- Header Siêu Ngầu -->
    <div class="rounded-3xl bg-slate-900 p-8 text-white shadow-2xl relative overflow-hidden group">
      <!-- Glow Effects -->
      <div class="absolute -top-32 -left-32 w-64 h-64 bg-emerald-500 rounded-full mix-blend-multiply filter blur-[100px] opacity-50 group-hover:opacity-70 transition-opacity duration-1000"></div>
      <div class="absolute -bottom-32 -right-32 w-64 h-64 bg-blue-500 rounded-full mix-blend-multiply filter blur-[100px] opacity-50 group-hover:opacity-70 transition-opacity duration-1000"></div>
      <div class="absolute inset-0 bg-[url('https://www.transparenttextures.com/patterns/carbon-fibre.png')] opacity-30 mix-blend-overlay"></div>
      
      <div class="relative z-10 flex flex-col md:flex-row items-center justify-between gap-6">
        <div>
          <h2 class="text-4xl font-black tracking-tight mb-2 text-transparent bg-clip-text bg-gradient-to-r from-emerald-400 to-cyan-400 dark:from-emerald-300 dark:to-cyan-300">Ngân Hàng Tự Động</h2>
          <p class="text-slate-400 dark:text-slate-300 font-medium text-lg">Hệ thống xử lý giao dịch siêu tốc với AI, cộng tiền 24/7 chỉ trong 3 giây.</p>
        </div>
        <div class="w-16 h-16 rounded-2xl bg-white/10 backdrop-blur-md border border-white/20 flex items-center justify-center animate-pulse-slow shrink-0">
          <svg class="w-8 h-8 text-emerald-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 10V3L4 14h7v7l9-11h-7z"></path></svg>
        </div>
      </div>
    </div>

    <!-- Khối Chọn Mệnh Giá -->
    <div v-if="!paymentInfo" class="bg-white dark:bg-slate-900 rounded-3xl p-6 md:p-8 shadow-xl shadow-slate-200/50 dark:shadow-none border border-slate-100 dark:border-slate-800 relative overflow-hidden transition-all">
      <div class="absolute top-0 left-0 w-full h-1 bg-gradient-to-r from-emerald-400 to-cyan-400"></div>
      
      <div class="space-y-6">
        <div>
          <label class="block text-sm font-bold text-slate-800 dark:text-slate-200 mb-3 flex items-center gap-2">
            <svg class="w-4 h-4 text-emerald-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6"></path></svg>
            Chọn nhanh mệnh giá
          </label>
          <div class="grid grid-cols-2 md:grid-cols-3 gap-3">
            <button
              v-for="item in predefinedAmounts"
              :key="item.value"
              @click="amount = item.value"
              :class="[
                'py-3 rounded-2xl border-2 font-bold transition-all',
                amount === item.value
                  ? 'border-emerald-500 bg-emerald-50 text-emerald-700 dark:bg-emerald-500/20 dark:text-emerald-400 shadow-md transform scale-[1.02]'
                  : 'border-slate-100 bg-white text-slate-600 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-300 hover:border-emerald-200 hover:bg-slate-50 dark:hover:bg-slate-700'
              ]"
            >
              {{ item.label }}
            </button>
          </div>
        </div>

        <div class="space-y-2">
          <label class="block text-sm font-bold text-slate-800 dark:text-slate-200">Hoặc nhập số tiền tùy ý (VND)</label>
          <div class="relative">
            <input
              v-model="amount"
              type="number"
              :min="MIN_TOPUP"
              step="10000"
              class="w-full rounded-2xl border-2 border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 px-5 py-4 outline-none focus:border-emerald-500 focus:ring-4 focus:ring-emerald-500/20 font-black text-slate-800 dark:text-white text-2xl transition-all"
            >
            <div class="absolute right-5 top-1/2 -translate-y-1/2 text-slate-400 dark:text-slate-500 font-bold">VND</div>
          </div>
          <p class="text-xs text-slate-500 dark:text-slate-400 font-medium">* Tối thiểu {{ new Intl.NumberFormat('vi-VN').format(MIN_TOPUP) }} VND</p>
        </div>

        <button
          @click="handleTopup"
          :disabled="loading"
          class="relative w-full h-14 rounded-2xl bg-gradient-to-r from-emerald-500 to-teal-500 hover:from-emerald-600 hover:to-teal-600 text-white font-black text-lg shadow-xl shadow-emerald-500/30 disabled:opacity-50 transition-all hover:-translate-y-1 active:scale-95 flex items-center justify-center gap-2 overflow-hidden group"
        >
          <div class="absolute inset-0 w-full h-full bg-white/20 -translate-x-full group-hover:animate-[shimmer_1.5s_infinite]"></div>
          <span v-if="loading" class="w-6 h-6 border-4 border-white/30 border-t-white rounded-full animate-spin"></span>
          {{ loading ? 'Đang Xử Lý...' : 'TẠO MÃ QR THANH TOÁN' }}
        </button>
      </div>
    </div>

    <!-- Khối Hiển Thị QR Code (Chỉ hiện khi paymentInfo có data) -->
    <div v-if="paymentInfo" class="bg-white dark:bg-slate-900 rounded-3xl p-6 md:p-8 shadow-2xl shadow-emerald-500/20 dark:shadow-none border-2 border-emerald-400 dark:border-emerald-600 animate-fade-in-up relative overflow-hidden transition-all">

      <!-- Radar Scanning Effect on background -->
      <div class="absolute top-0 left-0 w-full h-1 bg-emerald-400 dark:bg-emerald-500 animate-[scan_2s_ease-in-out_infinite_alternate]"></div>

      <div class="text-center mb-6">
        <div class="w-16 h-16 bg-emerald-100 dark:bg-emerald-500/20 rounded-full flex items-center justify-center mx-auto mb-3 animate-pulse-slow">
          <svg class="w-8 h-8 text-emerald-600 dark:text-emerald-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v1m6 11h2m-6 0h-2v4m0-11v3m0 0h.01M12 12h4.01M16 20h4M4 12h4m12 0h.01M5 8h2a1 1 0 001-1V5a1 1 0 00-1-1H5a1 1 0 00-1 1v2a1 1 0 001 1zm14 0h2a1 1 0 001-1V5a1 1 0 00-1-1h-2a1 1 0 00-1 1v2a1 1 0 001 1zM5 20h2a1 1 0 001-1v-2a1 1 0 00-1-1H5a1 1 0 00-1 1v2a1 1 0 001 1z"></path></svg>
        </div>
        <h3 class="text-2xl font-black text-slate-800 dark:text-white mb-1">Mở App Ngân Hàng</h3>
        <p class="text-emerald-600 dark:text-emerald-400 font-bold text-sm animate-pulse">Đang chờ thanh toán...</p>
        <p class="text-rose-500 dark:text-rose-400 font-bold text-xs mt-2 bg-rose-50 dark:bg-rose-500/10 inline-block px-3 py-1 rounded-full border border-rose-100 dark:border-rose-500/20 shadow-sm">
          Mã hết hạn sau: {{ countdown }}
        </p>
      </div>

      <div class="flex flex-col lg:flex-row items-center justify-center gap-8">
        <!-- Mã QR -->
        <div class="shrink-0 p-3 bg-white border-4 border-emerald-100 dark:border-emerald-900 rounded-3xl shadow-lg relative mb-6 lg:mb-0 transition-colors qr-scanner-box">
          <img :src="`https://img.vietqr.io/image/${paymentInfo.bin}-${paymentInfo.accountNumber}-compact2.png?amount=${paymentInfo.amount}&addInfo=${paymentInfo.description}&accountName=${paymentInfo.accountName}`" alt="QR Code" class="w-64 h-64 object-contain rounded-2xl relative z-10" />
        </div>

        <!-- Thông tin chuyển khoản + 3D Card -->
        <div class="w-full max-w-md space-y-5 flex flex-col items-center">
          
          <!-- Interactive 3D Credit Card -->
          <div class="perspective-1000 w-full max-w-[360px] h-[210px] cursor-pointer"
               @mousemove="handleCard3DMove"
               @mouseleave="handleCard3DLeave"
               @click="isFlipped = !isFlipped">
            <div class="relative w-full h-full transition-transform duration-700 transform-style-3d"
                 :style="{ transform: `rotateY(${isFlipped ? 180 : 0}deg) ${card3DRotation}` }">
              
              <!-- Front Side -->
              <div class="absolute inset-0 w-full h-full rounded-2xl p-5 bg-gradient-to-br from-slate-900 via-slate-800 to-slate-950 border border-slate-700/50 shadow-2xl backface-hidden flex flex-col justify-between overflow-hidden">
                <!-- Gloss shine overlay -->
                <div class="absolute inset-0 bg-gradient-to-tr from-transparent via-white/5 to-transparent pointer-events-none"></div>
                
                <div class="flex justify-between items-start">
                  <div class="flex flex-col">
                    <span class="text-[9px] font-mono text-emerald-400 font-bold uppercase tracking-widest">PREMIUM SECURE CARD</span>
                    <span class="text-white font-extrabold text-xs tracking-wide truncate max-w-[180px]">{{ paymentInfo.accountName }}</span>
                  </div>
                  <div class="text-emerald-400 font-black text-xs uppercase tracking-widest">{{ paymentInfo.bin }}</div>
                </div>
                
                <!-- Chip & Contactless Symbol -->
                <div class="flex items-center justify-between">
                  <div class="w-9 h-6.5 rounded bg-amber-400/90 relative overflow-hidden shadow-inner border border-amber-300">
                    <div class="absolute inset-y-0 left-1/3 w-0.5 bg-slate-800/20"></div>
                    <div class="absolute inset-y-0 right-1/3 w-0.5 bg-slate-800/20"></div>
                    <div class="absolute inset-x-0 top-1/2 h-0.5 bg-slate-800/20"></div>
                  </div>
                  <svg class="w-4 h-4 text-white/40" fill="currentColor" viewBox="0 0 20 20"><path d="M10.394 2.08a1 1 0 00-.788 0l-7 3a1 1 0 000 1.84L5.25 8.051a.999.999 0 01.356-.257l4-1.714a1 1 0 11.788 1.838L7.667 9.088l1.94.831a1 1 0 00.787 0l7-3a1 1 0 000-1.838l-7-3zM2.999 12.22l-1.11 1.11a1 1 0 000 1.414l6 6a1 1 0 001.414 0l6-6a1 1 0 000-1.414l-1.11-1.11-2.98 2.98a1 1 0 01-1.414 0l-2.98-2.98z"></path></svg>
                </div>

                <div class="flex flex-col gap-0.5">
                  <span class="text-[8px] font-mono text-slate-500 uppercase tracking-wider">ACCOUNT NUMBER</span>
                  <span class="text-white font-black text-lg tracking-widest font-mono">{{ paymentInfo.accountNumber }}</span>
                </div>
                
                <div class="flex justify-between items-end">
                  <div class="flex flex-col">
                    <span class="text-[8px] font-mono text-slate-500 uppercase">AMOUNT</span>
                    <span class="text-emerald-400 font-black text-base font-mono">{{ new Intl.NumberFormat('vi-VN').format(paymentInfo.amount) }} đ</span>
                  </div>
                  <div class="text-[8px] font-mono text-slate-500 text-right">
                    CLICK TO FLIP
                  </div>
                </div>
              </div>
              
              <!-- Back Side -->
              <div class="absolute inset-0 w-full h-full rounded-2xl bg-gradient-to-br from-slate-900 via-slate-800 to-slate-950 border border-slate-700/50 shadow-2xl backface-hidden rotateY-180 flex flex-col justify-between py-5">
                <!-- Magnetic strip -->
                <div class="w-full h-9 bg-slate-950 mb-2"></div>
                
                <div class="px-5 flex flex-col gap-2">
                  <!-- Signature strip -->
                  <div class="flex items-center">
                    <div class="flex-1 h-7.5 bg-slate-700 rounded-l flex items-center px-3 text-slate-300 font-mono italic text-[11px] tracking-wider overflow-hidden truncate">
                      {{ paymentInfo.description }}
                    </div>
                    <div class="w-10 h-7.5 bg-white text-slate-900 font-black font-mono text-xs flex items-center justify-center rounded-r shadow-inner">
                      CVC
                    </div>
                  </div>
                  
                  <div class="text-[8px] font-mono text-slate-500 leading-normal">
                    * Chuyển khoản chính xác nội dung hiển thị ở dải chữ ký. Tiền tự động vào tài khoản sau 3 giây.
                  </div>
                </div>

                <div class="px-5 flex justify-between items-center text-[9px] font-mono text-slate-400 border-t border-slate-800 pt-1.5">
                  <span>EXPIRES: SESSION</span>
                  <span class="text-emerald-400 font-bold">SECURE TRANSACTIONS</span>
                </div>
              </div>
            </div>
          </div>

          <!-- Copy widgets list -->
          <div class="w-full space-y-3">
            <div class="bg-slate-50 dark:bg-slate-800/50 rounded-2xl p-4 flex items-center justify-between group border border-slate-100 dark:border-slate-800 hover:border-emerald-200 dark:hover:border-emerald-600 transition-colors">
              <div>
                <div class="text-[10px] font-bold text-slate-400 uppercase tracking-wider mb-1">Số Tài Khoản</div>
                <div class="font-bold text-slate-800 dark:text-slate-200">{{ paymentInfo.accountNumber }}</div>
                <div class="text-xs font-semibold text-slate-500 dark:text-slate-400">{{ paymentInfo.accountName }} ({{ paymentInfo.bin }})</div>
              </div>
              <button @click="copyField('accountNumber', paymentInfo.accountNumber)" class="p-2 bg-white dark:bg-slate-800 border border-slate-200 dark:border-slate-700 text-slate-600 dark:text-slate-400 rounded-xl hover:text-emerald-600 dark:hover:text-emerald-400 hover:border-emerald-300 dark:hover:border-emerald-600 transition-all shadow-sm flex items-center justify-center min-w-8">
                <svg v-if="!copiedStatus.accountNumber" class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z"></path></svg>
                <span v-else class="text-xs font-bold text-emerald-500 transition-all scale-110">✓</span>
              </button>
            </div>

            <div class="bg-slate-50 dark:bg-slate-800/50 rounded-2xl p-4 flex items-center justify-between group border border-slate-100 dark:border-slate-800 hover:border-emerald-200 dark:hover:border-emerald-600 transition-colors">
              <div>
                <div class="text-[10px] font-bold text-slate-400 uppercase tracking-wider mb-1">Số Tiền Cần Chuyển</div>
                <div class="font-black text-emerald-600 dark:text-emerald-400 text-xl">{{ new Intl.NumberFormat('vi-VN').format(paymentInfo.amount) }} đ</div>
              </div>
              <button @click="copyField('amount', paymentInfo.amount)" class="p-2 bg-white dark:bg-slate-800 border border-slate-200 dark:border-slate-700 text-slate-600 dark:text-slate-400 rounded-xl hover:text-emerald-600 dark:hover:text-emerald-400 hover:border-emerald-300 dark:hover:border-emerald-600 transition-all shadow-sm flex items-center justify-center min-w-8">
                <svg v-if="!copiedStatus.amount" class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z"></path></svg>
                <span v-else class="text-xs font-bold text-emerald-500 transition-all scale-110">✓</span>
              </button>
            </div>

            <div class="bg-emerald-50 dark:bg-emerald-500/10 rounded-2xl p-4 flex items-center justify-between group border border-emerald-100 dark:border-emerald-500/20 transition-colors">
              <div>
                <div class="text-[10px] font-bold text-emerald-600 dark:text-emerald-400 uppercase tracking-wider mb-1">Nội Dung Bắt Buộc</div>
                <div class="font-black text-slate-800 dark:text-white text-lg">{{ paymentInfo.description }}</div>
              </div>
              <button @click="copyField('description', paymentInfo.description)" class="p-2 bg-emerald-600 dark:bg-emerald-500 text-white rounded-xl hover:bg-emerald-700 dark:hover:bg-emerald-600 transition-all shadow-md flex items-center justify-center min-w-8">
                <svg v-if="!copiedStatus.description" class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z"></path></svg>
                <span v-else class="text-xs font-bold text-white transition-all scale-110">✓</span>
              </button>
            </div>
            
            <button @click="cancelPayment" class="w-full mt-2 py-3 text-sm font-bold text-slate-400 hover:text-slate-700 dark:hover:text-slate-200 transition-all flex justify-center items-center gap-1">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path></svg>
              Hủy giao dịch
            </button>
          </div>
        </div>
      </div>
    </div>

  </div>
</template>

<style scoped>
.perspective-1000 {
  perspective: 1000px;
}
.transform-style-3d {
  transform-style: preserve-3d;
}
.backface-hidden {
  backface-visibility: hidden;
  -webkit-backface-visibility: hidden;
}
.rotateY-180 {
  transform: rotateY(180deg);
}
.animate-fade-in {
  animation: fadeIn 0.5s ease-out;
}
.animate-fade-in-up {
  animation: fadeInUp 0.5s cubic-bezier(0.16, 1, 0.3, 1);
}
.animate-pulse-slow {
  animation: pulse 3s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}
@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
@keyframes scan {
  from { transform: translateY(0); }
  to { transform: translateY(300px); }
}
@keyframes shimmer {
  100% { transform: translateX(100%); }
}
</style>
