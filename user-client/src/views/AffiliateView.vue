<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed } from 'vue'
import apiClient from '../services/apiClient'
import Swal from 'sweetalert2'

const siteOrigin = typeof window !== 'undefined' ? window.location.origin : 'https://domain.com'

const loading = ref(true)
const affiliateData = ref({
  referralCode: '',
  totalCommission: 0,
  pendingCommission: 0,
  totalInvites: 0,
  bankName: '',
  bankAccountNumber: '',
  bankAccountName: '',
  recentCommissions: [] as any[]
})

// Bank Config Modal
const showBankModal = ref(false)
const bankForm = ref({
  bankName: '',
  bankAccountNumber: '',
  bankAccountName: ''
})
const isSavingBank = ref(false)

const openBankModal = () => {
  bankForm.value = {
    bankName: affiliateData.value.bankName || '',
    bankAccountNumber: affiliateData.value.bankAccountNumber || '',
    bankAccountName: affiliateData.value.bankAccountName || ''
  }
  showBankModal.value = true
}

const saveBankInfo = async () => {
  if (!bankForm.value.bankName || !bankForm.value.bankAccountNumber || !bankForm.value.bankAccountName) {
    return Swal.fire('Lỗi', 'Vui lòng nhập đầy đủ thông tin', 'error')
  }
  isSavingBank.value = true
  try {
    const res = await apiClient.post('/user/affiliate/bank', bankForm.value)
    affiliateData.value.bankName = bankForm.value.bankName
    affiliateData.value.bankAccountNumber = bankForm.value.bankAccountNumber
    affiliateData.value.bankAccountName = bankForm.value.bankAccountName
    showBankModal.value = false
    Swal.fire('Thành công', res.data.message, 'success')
  } catch (err: any) {
    Swal.fire('Thất bại', err.response?.data?.error || 'Có lỗi xảy ra', 'error')
  } finally {
    isSavingBank.value = false
  }
}

// Withdraw Request
const withdrawAmount = ref<number | ''>('')
const isWithdrawing = ref(false)
const withdrawHistory = ref([] as any[])

const submitWithdraw = async () => {
  if (!withdrawAmount.value || Number(withdrawAmount.value) <= 0) {
    return Swal.fire('Lỗi', 'Vui lòng nhập số tiền hợp lệ', 'error')
  }
  isWithdrawing.value = true
  try {
    const res = await apiClient.post('/user/affiliate/withdraw', { amount: withdrawAmount.value.toString() })
    Swal.fire('Thành công', res.data.message, 'success')
    withdrawAmount.value = ''
    fetchAffiliateData()
    fetchWithdrawHistory()
  } catch (err: any) {
    Swal.fire('Thất bại', err.response?.data?.error || 'Có lỗi xảy ra', 'error')
  } finally {
    isWithdrawing.value = false
  }
}

const fetchWithdrawHistory = async () => {
  try {
    const res = await apiClient.get('/user/affiliate/withdrawals')
    withdrawHistory.value = res.data
  } catch (err) {
    console.error(err)
  }
}

const fetchAffiliateData = async () => {
  try {
    const res = await apiClient.get('/user/affiliate')
    affiliateData.value = res.data
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}

const copyToClipboard = (text: string) => {
  navigator.clipboard.writeText(text)
  Swal.fire({
    toast: true,
    position: 'top-end',
    showConfirmButton: false,
    timer: 2000,
    icon: 'success',
    title: 'Đã copy link giới thiệu!'
  })
}



// 2D Network Canvas implementation
const networkCanvasRef = ref<HTMLCanvasElement | null>(null)
let animationFrameId = 0
let cleanupCanvas = () => {}

const initNetworkCanvas = () => {
  const canvas = networkCanvasRef.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  if (!ctx) return

  let width = canvas.width = canvas.parentElement?.clientWidth || 320
  let height = canvas.height = canvas.parentElement?.clientHeight || 200

  const dpr = window.devicePixelRatio || 1
  canvas.width = width * dpr
  canvas.height = height * dpr
  ctx.scale(dpr, dpr)

  const handleResize = () => {
    if (!canvas) return
    width = canvas.parentElement?.clientWidth || 320
    height = canvas.parentElement?.clientHeight || 200
    canvas.width = width * dpr
    canvas.height = height * dpr
    ctx.scale(dpr, dpr)
  }
  window.addEventListener('resize', handleResize)

  interface NetNode {
    x: number
    y: number
    vx: number
    vy: number
    radius: number
    color: string
    pulse: number
    pulseSpeed: number
  }

  const nodes: NetNode[] = []
  const maxNodes = 16

  // Center node ("You")
  nodes.push({
    x: width / 2,
    y: height / 2,
    vx: 0,
    vy: 0,
    radius: 7,
    color: '#60a5fa', // Blue 400
    pulse: 0,
    pulseSpeed: 0.05
  })

  // Branch nodes
  for (let i = 1; i < maxNodes; i++) {
    const angle = (i / (maxNodes - 1)) * Math.PI * 2
    const dist = 35 + Math.random() * 45
    nodes.push({
      x: width / 2 + Math.cos(angle) * dist,
      y: height / 2 + Math.sin(angle) * dist,
      vx: (Math.random() - 0.5) * 0.4,
      vy: (Math.random() - 0.5) * 0.4,
      radius: 2.5 + Math.random() * 2.5,
      color: i % 2 === 0 ? '#34d399' : '#a78bfa', // Emerald or purple
      pulse: Math.random() * Math.PI,
      pulseSpeed: 0.02 + Math.random() * 0.03
    })
  }

  let mouse = { x: -1000, y: -1000 }
  const handleMouseMove = (e: MouseEvent) => {
    const rect = canvas.getBoundingClientRect()
    mouse.x = e.clientX - rect.left
    mouse.y = e.clientY - rect.top
  }
  const handleMouseLeave = () => {
    mouse.x = -1000
    mouse.y = -1000
  }

  canvas.addEventListener('mousemove', handleMouseMove)
  canvas.addEventListener('mouseleave', handleMouseLeave)

  const draw = () => {
    ctx.clearRect(0, 0, width, height)

    // Keep center node drift minimum
    nodes[0].x += (width / 2 - nodes[0].x) * 0.05
    nodes[0].y += (height / 2 - nodes[0].y) * 0.05

    // Update nodes
    for (let i = 1; i < nodes.length; i++) {
      const node = nodes[i]
      node.x += node.vx
      node.y += node.vy

      // Keep bound within boundaries from center
      const dxCenter = node.x - nodes[0].x
      const dyCenter = node.y - nodes[0].y
      const distCenter = Math.sqrt(dxCenter * dxCenter + dyCenter * dyCenter)
      
      if (distCenter > 90) {
        node.vx -= dxCenter * 0.001
        node.vy -= dyCenter * 0.001
      }

      // Mouse repulsion
      if (mouse.x > 0) {
        const dxMouse = node.x - mouse.x
        const dyMouse = node.y - mouse.y
        const distMouse = Math.sqrt(dxMouse * dxMouse + dyMouse * dyMouse)
        if (distMouse < 60) {
          const force = (60 - distMouse) / 60
          node.vx += (dxMouse / distMouse) * force * 0.6
          node.vy += (dyMouse / distMouse) * force * 0.6
        }
      }

      // Friction
      node.vx *= 0.96
      node.vy *= 0.96

      // Draw connection from center to child
      ctx.beginPath()
      ctx.moveTo(nodes[0].x, nodes[0].y)
      ctx.lineTo(node.x, node.y)
      const grad = ctx.createLinearGradient(nodes[0].x, nodes[0].y, node.x, node.y)
      grad.addColorStop(0, 'rgba(96, 165, 250, 0.4)')
      grad.addColorStop(1, i % 2 === 0 ? 'rgba(52, 211, 153, 0.15)' : 'rgba(167, 139, 250, 0.15)')
      ctx.strokeStyle = grad
      ctx.lineWidth = 1
      ctx.stroke()

      // Inter-connections
      for (let j = i + 1; j < nodes.length; j++) {
        const other = nodes[j]
        const dx = node.x - other.x
        const dy = node.y - other.y
        const dist = Math.sqrt(dx * dx + dy * dy)
        if (dist < 40) {
          ctx.beginPath()
          ctx.moveTo(node.x, node.y)
          ctx.lineTo(other.x, other.y)
          ctx.strokeStyle = `rgba(148, 163, 184, ${0.1 * (1 - dist / 40)})`
          ctx.lineWidth = 0.5
          ctx.stroke()
        }
      }
    }

    // Draw nodes
    nodes.forEach((node, idx) => {
      node.pulse += node.pulseSpeed
      const r = node.radius + Math.sin(node.pulse) * (idx === 0 ? 1.2 : 0.4)

      // Ring glow
      ctx.beginPath()
      ctx.arc(node.x, node.y, r * 1.8, 0, Math.PI * 2)
      ctx.fillStyle = idx === 0 ? 'rgba(96, 165, 250, 0.2)' : (idx % 2 === 0 ? 'rgba(52, 211, 153, 0.12)' : 'rgba(167, 139, 250, 0.12)')
      ctx.fill()

      // Center
      ctx.beginPath()
      ctx.arc(node.x, node.y, r, 0, Math.PI * 2)
      ctx.fillStyle = node.color
      ctx.fill()

      if (idx === 0) {
        ctx.beginPath()
        ctx.arc(node.x, node.y, 2, 0, Math.PI * 2)
        ctx.fillStyle = '#ffffff'
        ctx.fill()
      }
    })

    animationFrameId = requestAnimationFrame(draw)
  }

  draw()

  cleanupCanvas = () => {
    cancelAnimationFrame(animationFrameId)
    window.removeEventListener('resize', handleResize)
    canvas.removeEventListener('mousemove', handleMouseMove)
    canvas.removeEventListener('mouseleave', handleMouseLeave)
  }
}

onMounted(() => {
  fetchAffiliateData()
  fetchWithdrawHistory()
  setTimeout(initNetworkCanvas, 100)
})

onUnmounted(() => {
  cleanupCanvas()
})

const currentReferralLevel = computed(() => {
  const invites = affiliateData.value.totalInvites
  if (invites >= 100) return { name: 'Đại sứ tối cao VIP', comm: '10%', next: 'Max Level', progress: 100, minInv: 100 }
  if (invites >= 25) return { name: 'Đối tác chuyên nghiệp', comm: '7%', next: '100 bạn (Đại sứ)', progress: ((invites - 25) / (100 - 25)) * 100, minInv: 25 }
  if (invites >= 5) return { name: 'Thành viên liên kết', comm: '5%', next: '25 bạn (Chuyên nghiệp)', progress: ((invites - 5) / (25 - 5)) * 100, minInv: 5 }
  return { name: 'Thành viên mới', comm: '0%', next: '5 bạn (Liên kết)', progress: (invites / 5) * 100, minInv: 0 }
})

</script>

<template>
  <div class="space-y-6 pb-12">
    <div v-if="loading" class="py-20 flex justify-center">
      <div class="h-10 w-10 animate-spin rounded-full border-4 border-slate-200 border-t-blue-600"></div>
    </div>
    <div v-else class="space-y-6">
      
      <!-- Premium Animated Banner -->
      <div class="bg-gradient-to-r from-slate-900 via-slate-800 to-indigo-950 border border-slate-700/40 rounded-3xl p-8 text-white shadow-xl relative overflow-hidden flex flex-col md:flex-row items-center justify-between gap-6 min-h-[220px]">
        <!-- Tech grid overlay -->
        <div class="absolute inset-0 tech-grid-bg opacity-15 pointer-events-none"></div>
        <div class="absolute -top-16 -left-16 w-48 h-48 bg-blue-500/10 rounded-full blur-3xl pointer-events-none"></div>
        <div class="absolute -bottom-16 -right-16 w-64 h-64 bg-indigo-500/10 rounded-full blur-3xl pointer-events-none"></div>

        <div class="relative z-10 flex-1 max-w-xl space-y-3">
          <span class="px-3 py-1 bg-blue-500/20 text-blue-300 border border-blue-500/30 rounded-full text-xs font-bold uppercase tracking-wider animate-pulse">Affiliate Program</span>
          <h2 class="text-3xl font-black mb-2 tracking-tight bg-gradient-to-r from-white via-slate-100 to-blue-200 bg-clip-text text-transparent">Chương Trình Tiếp Thị Liên Kết 🚀</h2>
          <p class="text-slate-300 font-medium text-sm leading-relaxed">
            Giới thiệu bạn bè tham gia và nhận hoa hồng lên đến <span class="text-emerald-400 font-bold">10% vĩnh viễn</span> trên mọi đơn hàng thanh toán. Thu nhập sẽ cộng thẳng vào ví tiêu dùng của bạn!
          </p>
        </div>

        <!-- Interactive 2D Network Canvas container -->
        <div class="w-full md:w-80 h-40 relative border border-slate-700/50 bg-slate-950/40 backdrop-blur-md rounded-2xl overflow-hidden self-stretch flex items-center justify-center">
          <canvas ref="networkCanvasRef" class="absolute inset-0 w-full h-full"></canvas>
          <div class="absolute bottom-2 left-1/2 -translate-x-1/2 bg-slate-900/80 border border-slate-700/40 px-3 py-1 rounded-full text-[10px] text-slate-400 pointer-events-none uppercase font-bold tracking-widest whitespace-nowrap">
            Interactive Network
          </div>
        </div>
      </div>

      <!-- Level & Milestone Progress Tracker -->
      <div class="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-3xl p-6 shadow-sm space-y-6">
        <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-4 border-b border-slate-100 dark:border-slate-800 pb-4">
          <div>
            <h3 class="font-bold text-slate-800 dark:text-white flex items-center gap-2">
              <span class="flex h-2.5 w-2.5 rounded-full bg-indigo-500"></span>
              Cấp Độ Liên Kết Hiện Tại
            </h3>
            <p class="text-xs text-slate-400 mt-1">Gia tăng lượt mời để nâng cấp mức nhận hoa hồng chiết khấu</p>
          </div>
          <div class="flex items-center gap-3">
            <span class="px-4 py-1.5 bg-gradient-to-r from-indigo-500/10 to-blue-500/10 dark:from-indigo-500/20 dark:to-blue-500/20 border border-indigo-500/30 text-indigo-600 dark:text-indigo-400 rounded-xl font-black text-sm uppercase">
              {{ currentReferralLevel.name }}
            </span>
            <span class="px-3 py-1.5 bg-emerald-500/10 border border-emerald-500/30 text-emerald-600 dark:text-emerald-400 rounded-xl font-bold text-sm">
              Hoa Hồng: {{ currentReferralLevel.comm }}
            </span>
          </div>
        </div>

        <!-- Milestone Progress Timeline -->
        <div class="space-y-4">
          <div class="flex justify-between items-center text-xs font-semibold text-slate-500 dark:text-slate-400">
            <span>Tiến trình lên mức tiếp theo: <span class="text-indigo-500 dark:text-indigo-400 font-bold">{{ currentReferralLevel.next }}</span></span>
            <span class="font-mono text-slate-700 dark:text-slate-200">{{ affiliateData.totalInvites }} bạn</span>
          </div>
          
          <div class="h-3 w-full bg-slate-100 dark:bg-slate-800 rounded-full overflow-hidden relative">
            <div class="h-full bg-gradient-to-r from-blue-500 via-indigo-500 to-purple-600 rounded-full transition-all duration-1000 ease-out" 
                 :style="{ width: `${currentReferralLevel.progress}%` }">
            </div>
            <!-- Glow dot edge -->
            <div v-if="currentReferralLevel.progress > 0 && currentReferralLevel.progress < 100" 
                 class="absolute top-0 w-3 h-3 bg-white border border-indigo-500 rounded-full shadow-lg shadow-indigo-500/80 -ml-1.5 transition-all duration-1000 ease-out"
                 :style="{ left: `${currentReferralLevel.progress}%` }"></div>
          </div>

          <div class="grid grid-cols-4 pt-2 text-center text-[10px] text-slate-400 font-bold uppercase tracking-wider relative">
            <div class="flex flex-col items-center">
              <div class="w-2.5 h-2.5 rounded-full border-2 border-slate-300 dark:border-slate-750 mb-1 bg-white dark:bg-slate-900" :class="{'border-blue-500 bg-blue-500/20': affiliateData.totalInvites >= 0}"></div>
              <span>Khởi đầu</span>
              <span class="font-mono mt-0.5 text-slate-500 text-[9px]">0 bạn</span>
            </div>
            <div class="flex flex-col items-center">
              <div class="w-2.5 h-2.5 rounded-full border-2 border-slate-300 dark:border-slate-750 mb-1 bg-white dark:bg-slate-900" :class="{'border-indigo-500 bg-indigo-500/20': affiliateData.totalInvites >= 5}"></div>
              <span>Liên kết</span>
              <span class="font-mono mt-0.5 text-slate-500 text-[9px]">5 bạn (5%)</span>
            </div>
            <div class="flex flex-col items-center">
              <div class="w-2.5 h-2.5 rounded-full border-2 border-slate-300 dark:border-slate-750 mb-1 bg-white dark:bg-slate-900" :class="{'border-indigo-500 bg-indigo-500/20': affiliateData.totalInvites >= 25}"></div>
              <span>Chuyên nghiệp</span>
              <span class="font-mono mt-0.5 text-slate-500 text-[9px]">25 bạn (7%)</span>
            </div>
            <div class="flex flex-col items-center">
              <div class="w-2.5 h-2.5 rounded-full border-2 border-slate-300 dark:border-slate-750 mb-1 bg-white dark:bg-slate-900" :class="{'border-purple-500 bg-purple-500/20': affiliateData.totalInvites >= 100}"></div>
              <span>Đại sứ</span>
              <span class="font-mono mt-0.5 text-slate-500 text-[9px]">100 bạn (10%)</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Stats Grid -->
      <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div class="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-3xl p-6 shadow-sm hover:border-emerald-500/35 transition-all duration-300 flex items-center justify-between group cursor-pointer relative overflow-hidden">
          <div class="absolute -right-6 -bottom-6 w-24 h-24 bg-emerald-500/5 rounded-full blur-2xl group-hover:bg-emerald-500/10 transition-colors"></div>
          <div>
            <div class="text-xs font-bold text-slate-400 dark:text-slate-500 mb-1 uppercase tracking-wider">Tổng hoa hồng tích lũy</div>
            <div class="text-2xl font-black text-emerald-600 dark:text-emerald-400 group-hover:scale-102 transition-transform origin-left font-mono">
              {{ Number(affiliateData.totalCommission).toLocaleString() }}đ
            </div>
          </div>
          <div class="w-12 h-12 bg-emerald-500/10 text-emerald-600 dark:bg-emerald-500/20 dark:text-emerald-400 rounded-2xl flex items-center justify-center group-hover:rotate-6 transition-all shadow-sm">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
          </div>
        </div>

        <div class="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-3xl p-6 shadow-sm hover:border-amber-500/35 transition-all duration-300 flex items-center justify-between group cursor-pointer relative overflow-hidden">
          <div class="absolute -right-6 -bottom-6 w-24 h-24 bg-amber-500/5 rounded-full blur-2xl group-hover:bg-amber-500/10 transition-colors"></div>
          <div>
            <div class="text-xs font-bold text-slate-400 dark:text-slate-500 mb-1 uppercase tracking-wider">Hoa hồng chờ duyệt</div>
            <div class="text-2xl font-black text-amber-500 dark:text-amber-400 group-hover:scale-102 transition-transform origin-left font-mono">
              {{ Number(affiliateData.pendingCommission || 0).toLocaleString() }}đ
            </div>
          </div>
          <div class="w-12 h-12 bg-amber-500/10 text-amber-600 dark:bg-amber-500/20 dark:text-amber-400 rounded-2xl flex items-center justify-center group-hover:rotate-6 transition-all shadow-sm">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
          </div>
        </div>

        <div class="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-3xl p-6 shadow-sm hover:border-blue-500/35 transition-all duration-300 flex items-center justify-between group cursor-pointer relative overflow-hidden">
          <div class="absolute -right-6 -bottom-6 w-24 h-24 bg-blue-500/5 rounded-full blur-2xl group-hover:bg-blue-500/10 transition-colors"></div>
          <div>
            <div class="text-xs font-bold text-slate-400 dark:text-slate-500 mb-1 uppercase tracking-wider">Số thành viên đã mời</div>
            <div class="text-2xl font-black text-blue-600 dark:text-blue-400 group-hover:scale-102 transition-transform origin-left font-mono">
              {{ affiliateData.totalInvites }} <span class="text-sm font-bold text-slate-400">bạn</span>
            </div>
          </div>
          <div class="w-12 h-12 bg-blue-500/10 text-blue-600 dark:bg-blue-500/20 dark:text-blue-400 rounded-2xl flex items-center justify-center group-hover:-rotate-6 transition-all shadow-sm">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z"></path></svg>
          </div>
        </div>
      </div>

      <!-- Links & Code -->
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <!-- Referral URL -->
        <div class="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-3xl p-6 shadow-sm flex flex-col justify-between space-y-4 hover:shadow-lg hover:shadow-indigo-500/5 transition-all duration-300 relative overflow-hidden group">
          <div class="absolute top-0 right-0 w-2 h-full bg-gradient-to-b from-indigo-500 to-blue-500 opacity-60"></div>
          <div>
            <label class="block text-sm font-bold text-slate-700 dark:text-slate-250 mb-2">Đường liên kết giới thiệu</label>
            <p class="text-xs text-slate-400 leading-relaxed">Sử dụng liên kết này để chia sẻ đến người dùng khác qua nhóm chat, mạng xã hội để họ đăng ký.</p>
          </div>
          <div class="flex gap-2 relative z-10">
            <input type="text" readonly :value="`${siteOrigin}/dang-ky?ref=${affiliateData.referralCode}`" 
                   class="flex-1 h-12 px-4 rounded-2xl bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 outline-none text-xs font-mono font-medium text-slate-600 dark:text-slate-300 select-all focus:border-indigo-500">
            <button @click="copyToClipboard(`${siteOrigin}/dang-ky?ref=${affiliateData.referralCode}`)" 
                    class="h-10 px-5 bg-gradient-to-r from-emerald-600 to-teal-650 hover:from-emerald-700 hover:to-teal-700 text-white font-bold rounded-xl transition-all text-xs shadow-md shadow-emerald-500/10 flex items-center gap-1.5 whitespace-nowrap group-hover:scale-105 active:scale-95">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 5H6a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2v-1M8 5a2 2 0 002 2h2a2 2 0 002-2M8 5a2 2 0 012-2h2a2 2 0 012 2m0 0h2a2 2 0 012 2v3m2 4H10m0 0l3-3m-3 3l3 3"></path></svg>
              Copy Link
            </button>
          </div>
        </div>

        <!-- Withdraw Request -->
        <div class="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-3xl p-6 shadow-sm hover:shadow-lg hover:shadow-amber-500/5 transition-all duration-300 relative overflow-hidden group flex flex-col justify-between">
          <div class="absolute top-0 right-0 w-2 h-full bg-gradient-to-b from-amber-500 to-orange-500 opacity-60"></div>
          <div>
            <div class="flex justify-between items-center mb-2">
              <label class="block text-sm font-bold text-slate-700 dark:text-slate-250">Yêu cầu rút tiền</label>
              <button @click="openBankModal" class="text-xs font-bold text-indigo-500 hover:text-indigo-400">Cấu hình ngân hàng</button>
            </div>
            <div v-if="!affiliateData.bankName" class="text-xs text-amber-500 bg-amber-500/10 p-2 rounded-lg mb-3">
              Vui lòng cấu hình ngân hàng trước khi rút tiền!
            </div>
            <div v-else class="text-xs text-slate-500 bg-slate-100 dark:bg-slate-800 p-2 rounded-lg mb-3 flex flex-col gap-1">
              <span class="font-bold text-slate-700 dark:text-slate-300">{{ affiliateData.bankName }} - {{ affiliateData.bankAccountNumber }}</span>
              <span>{{ affiliateData.bankAccountName }}</span>
            </div>
          </div>
          <div class="flex gap-2 relative z-10">
            <input type="number" v-model="withdrawAmount" placeholder="Nhập số tiền..." 
                   class="flex-1 h-10 px-4 rounded-xl bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 outline-none text-sm font-medium text-slate-600 dark:text-slate-300 focus:border-amber-500">
            <button @click="submitWithdraw" :disabled="!affiliateData.bankName || isWithdrawing"
                    class="h-10 px-5 bg-gradient-to-r from-amber-500 to-orange-500 hover:from-amber-600 hover:to-orange-600 disabled:opacity-50 disabled:cursor-not-allowed text-white font-bold rounded-xl transition-all text-sm shadow-md shadow-amber-500/10 flex items-center gap-1.5 whitespace-nowrap active:scale-95">
              Rút Tiền
            </button>
          </div>
        </div>
      </div>
      <!-- Guide Section -->
      <div class="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-3xl p-6 shadow-sm mb-6">
        <h3 class="font-bold text-slate-800 dark:text-white flex items-center gap-2 mb-6">
          <span class="flex h-5 w-1 bg-gradient-to-b from-purple-500 to-indigo-500 rounded-full"></span>
          Hướng dẫn sử dụng chương trình Affiliate
        </h3>
        
        <div class="grid grid-cols-1 md:grid-cols-3 gap-8">
          <!-- Column 1 -->
          <div class="space-y-4">
            <h4 class="font-bold text-sm text-indigo-600 dark:text-indigo-400 flex items-center gap-2">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
              Cách kiếm hoa hồng
            </h4>
            <ul class="space-y-2 text-sm text-slate-600 dark:text-slate-400 list-none">
              <li class="flex items-start gap-2">
                <span class="text-indigo-500 mt-1">•</span> Sao chép mã giới thiệu hoặc link của bạn ở tab Tổng quan.
              </li>
              <li class="flex items-start gap-2">
                <span class="text-indigo-500 mt-1">•</span> Chia sẻ với bạn bè qua mạng xã hội, diễn đàn, group.
              </li>
              <li class="flex items-start gap-2">
                <span class="text-indigo-500 mt-1">•</span> Khi họ đăng ký bằng mã/link của bạn.
              </li>
              <li class="flex items-start gap-2">
                <span class="text-indigo-500 mt-1">•</span> Mỗi lần họ Nạp Tiền ≥ 10,000 đ, bạn nhận <span class="font-bold text-emerald-500">2% Hoa hồng</span>.
              </li>
              <li class="flex items-start gap-2">
                <span class="text-indigo-500 mt-1">•</span> Hoa hồng sẽ chờ admin duyệt.
              </li>
            </ul>
          </div>

          <!-- Column 2 -->
          <div class="space-y-4">
            <h4 class="font-bold text-sm text-blue-600 dark:text-blue-400 flex items-center gap-2">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 10h18M7 15h1m4 0h1m-7 4h12a3 3 0 003-3V8a3 3 0 00-3-3H6a3 3 0 00-3 3v8a3 3 0 003 3z"></path></svg>
              Cách rút hoa hồng
            </h4>
            <ul class="space-y-2 text-sm text-slate-600 dark:text-slate-400 list-none">
              <li class="flex items-start gap-2">
                <span class="text-blue-500 mt-1">•</span> Đảm bảo số dư hoa hồng ≥ 0 đ.
              </li>
              <li class="flex items-start gap-2">
                <span class="text-blue-500 mt-1">•</span> Chọn phương thức rút.
              </li>
              <li class="flex items-start gap-2">
                <span class="text-blue-500 mt-1">•</span> Nếu rút về ngân hàng: nhập đầy đủ thông tin.
              </li>
              <li class="flex items-start gap-2">
                <span class="text-blue-500 mt-1">•</span> Phí rút: <span class="font-bold text-slate-800 dark:text-slate-200">0%</span>.
              </li>
              <li class="flex items-start gap-2">
                <span class="text-blue-500 mt-1">•</span> Chờ admin duyệt.
              </li>
            </ul>
          </div>

          <!-- Column 3 -->
          <div class="space-y-4">
            <h4 class="font-bold text-sm text-rose-500 dark:text-rose-450 flex items-center gap-2">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
              Lưu ý quan trọng
            </h4>
            <ul class="space-y-2 text-sm text-slate-600 dark:text-slate-400 list-none">
              <li class="flex items-start gap-2">
                <span class="text-rose-500 mt-1">•</span> Chỉ tính hoa hồng cho người được giới thiệu trực tiếp.
              </li>
              <li class="flex items-start gap-2">
                <span class="text-rose-500 mt-1">•</span> Hoa hồng sẽ chờ admin duyệt.
              </li>
              <li class="flex items-start gap-2">
                <span class="text-rose-500 mt-1">•</span> Đảm bảo nhập chính xác thông tin ngân hàng.
              </li>
              <li class="flex items-start gap-2">
                <span class="text-rose-500 mt-1">•</span> Liên hệ admin nếu có thắc mắc về hoa hồng hoặc yêu cầu rút tiền.
              </li>
            </ul>
          </div>
        </div>
      </div>

      <!-- History Table with Glitch Scanner Effect -->
      <div class="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-3xl shadow-sm overflow-hidden mb-6">
        <div class="px-6 py-5 border-b border-slate-100 dark:border-slate-800 flex items-center justify-between">
          <h3 class="font-bold text-slate-800 dark:text-white flex items-center gap-2">
            <span class="flex h-5 w-1 bg-gradient-to-b from-blue-600 to-indigo-650 rounded-full"></span>
            Lịch Sử Nhận Hoa Hồng Gần Đây
          </h3>
          <span class="px-3 py-1 bg-slate-100 dark:bg-slate-800 text-slate-500 dark:text-slate-400 text-xs font-semibold rounded-lg font-mono">
            {{ affiliateData.recentCommissions.length }} giao dịch
          </span>
        </div>
        
        <div v-if="affiliateData.recentCommissions.length === 0" class="p-12 text-center text-slate-400 font-medium text-sm">
          <svg class="w-12 h-12 mx-auto text-slate-250 dark:text-slate-700 mb-3" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
          Chưa ghi nhận hoa hồng giới thiệu gần đây.
        </div>
        
        <div v-else class="overflow-x-auto">
          <table class="w-full text-sm text-left whitespace-nowrap">
            <thead>
              <tr class="bg-slate-50/70 dark:bg-slate-800/30 text-slate-400 border-b border-slate-100 dark:border-slate-800 font-semibold uppercase tracking-wider text-[11px]">
                <th class="px-6 py-4">Thời gian</th>
                <th class="px-6 py-4">Chi tiết giới thiệu</th>
                <th class="px-6 py-4 text-right">Mức hoa hồng</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-slate-50 dark:divide-slate-800">
              <tr v-for="tx in affiliateData.recentCommissions" :key="tx.id" 
                  class="hover:bg-slate-50/50 dark:hover:bg-slate-800/20 transition-all duration-150">
                <td class="px-6 py-4 text-slate-500 dark:text-slate-450 font-mono text-xs">
                  {{ new Date(tx.createdAt).toLocaleString() }}
                </td>
                <td class="px-6 py-4 text-slate-700 dark:text-slate-300 font-semibold">
                  {{ tx.description }}
                </td>
                <td class="px-6 py-4 text-emerald-600 dark:text-emerald-450 font-bold text-right text-base font-mono">
                  +{{ Number(tx.amount).toLocaleString() }}đ
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- Withdraw History Table -->
      <div class="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-3xl shadow-sm overflow-hidden">
        <div class="px-6 py-5 border-b border-slate-100 dark:border-slate-800 flex items-center justify-between">
          <h3 class="font-bold text-slate-800 dark:text-white flex items-center gap-2">
            <span class="flex h-5 w-1 bg-gradient-to-b from-amber-500 to-orange-500 rounded-full"></span>
            Lịch Sử Yêu Cầu Rút Tiền
          </h3>
          <span class="px-3 py-1 bg-slate-100 dark:bg-slate-800 text-slate-500 dark:text-slate-400 text-xs font-semibold rounded-lg font-mono">
            {{ withdrawHistory.length }} yêu cầu
          </span>
        </div>
        
        <div v-if="withdrawHistory.length === 0" class="p-12 text-center text-slate-400 font-medium text-sm">
          <svg class="w-12 h-12 mx-auto text-slate-250 dark:text-slate-700 mb-3" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 9V7a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2m2 4h10a2 2 0 002-2v-6a2 2 0 00-2-2H9a2 2 0 00-2 2v6a2 2 0 002 2zm7-5a2 2 0 11-4 0 2 2 0 014 0z"></path></svg>
          Chưa có yêu cầu rút tiền nào.
        </div>
        
        <div v-else class="overflow-x-auto">
          <table class="w-full text-sm text-left whitespace-nowrap">
            <thead>
              <tr class="bg-slate-50/70 dark:bg-slate-800/30 text-slate-400 border-b border-slate-100 dark:border-slate-800 font-semibold uppercase tracking-wider text-[11px]">
                <th class="px-6 py-4">Mã</th>
                <th class="px-6 py-4">Thời gian</th>
                <th class="px-6 py-4">Số tiền</th>
                <th class="px-6 py-4">Trạng thái</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-slate-50 dark:divide-slate-800">
              <tr v-for="req in withdrawHistory" :key="req.id" 
                  class="hover:bg-slate-50/50 dark:hover:bg-slate-800/20 transition-all duration-150">
                <td class="px-6 py-4 text-slate-500 font-mono text-xs">#{{ req.id }}</td>
                <td class="px-6 py-4 text-slate-500 font-mono text-xs">
                  {{ new Date(req.createdAt).toLocaleString() }}
                </td>
                <td class="px-6 py-4 text-slate-700 dark:text-slate-300 font-bold font-mono text-base">
                  {{ Number(req.amount).toLocaleString() }}đ
                </td>
                <td class="px-6 py-4">
                  <span v-if="req.status === 'PENDING'" class="px-2 py-1 bg-amber-500/10 text-amber-600 rounded-lg text-xs font-bold">CHỜ DUYỆT</span>
                  <span v-else-if="req.status === 'APPROVED'" class="px-2 py-1 bg-emerald-500/10 text-emerald-600 rounded-lg text-xs font-bold">ĐÃ DUYỆT</span>
                  <span v-else-if="req.status === 'REJECTED'" class="px-2 py-1 bg-rose-500/10 text-rose-600 rounded-lg text-xs font-bold">TỪ CHỐI</span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

    </div>
  </div>


  <!-- Bank Config Modal -->
  <div v-if="showBankModal" class="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 backdrop-blur-sm p-4">
    <div class="bg-white dark:bg-slate-900 rounded-3xl shadow-xl w-full max-w-md overflow-hidden animate-in fade-in zoom-in-95 duration-200">
      <div class="px-6 py-5 border-b border-slate-100 dark:border-slate-800 flex justify-between items-center">
        <h3 class="font-bold text-slate-800 dark:text-white">Cấu hình Ngân hàng</h3>
        <button @click="showBankModal = false" class="text-slate-400 hover:text-slate-600 dark:hover:text-slate-300 transition-colors">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path></svg>
        </button>
      </div>
      <div class="p-6 space-y-4">
        <div>
          <label class="block text-xs font-bold text-slate-500 mb-1">Ngân hàng (Bank BIN)</label>
          <select v-model="bankForm.bankName" class="w-full h-11 px-4 rounded-xl bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 outline-none text-sm font-medium focus:border-indigo-500">
            <option value="">-- Chọn ngân hàng --</option>
            <option value="MB">MBBank (Ngân hàng Quân Đội)</option>
            <option value="VCB">Vietcombank</option>
            <option value="TCB">Techcombank</option>
            <option value="VPB">VPBank</option>
            <option value="ACB">ACB (Ngân hàng Á Châu)</option>
            <option value="BIDV">BIDV</option>
            <option value="VTB">VietinBank</option>
            <option value="TPB">TPBank</option>
            <option value="STB">Sacombank</option>
            <option value="VIB">VIB</option>
            <option value="ABB">ABBank</option>
            <option value="HDB">HDBank</option>
          </select>
        </div>
        <div>
          <label class="block text-xs font-bold text-slate-500 mb-1">Số tài khoản</label>
          <input type="text" v-model="bankForm.bankAccountNumber" class="w-full h-11 px-4 rounded-xl bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 outline-none text-sm font-medium focus:border-indigo-500">
        </div>
        <div>
          <label class="block text-xs font-bold text-slate-500 mb-1">Tên chủ tài khoản (Viết Hoa KHÔNG Dấu)</label>
          <input type="text" v-model="bankForm.bankAccountName" @input="bankForm.bankAccountName = bankForm.bankAccountName.toUpperCase()" class="w-full h-11 px-4 rounded-xl bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 outline-none text-sm font-medium focus:border-indigo-500 uppercase">
        </div>
      </div>
      <div class="px-6 py-4 bg-slate-50 dark:bg-slate-800/50 border-t border-slate-100 dark:border-slate-800 flex justify-end gap-3">
        <button @click="showBankModal = false" class="px-4 py-2 font-semibold text-sm text-slate-500 hover:text-slate-700 transition-colors">Hủy</button>
        <button @click="saveBankInfo" :disabled="isSavingBank" class="px-5 py-2 font-bold text-sm text-white bg-indigo-600 hover:bg-indigo-700 rounded-xl transition-colors disabled:opacity-50">
          {{ isSavingBank ? 'Đang lưu...' : 'Lưu cấu hình' }}
        </button>
      </div>
    </div>
  </div>

</template>

<style scoped>
/* Scoped custom styling overrides */
</style>
