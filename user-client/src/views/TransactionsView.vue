<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed, watch, nextTick } from 'vue'
import apiClient from '../services/apiClient'
import dayjs from 'dayjs'

const transactions = ref<any[]>([])
const loadingTx = ref(false)
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)

const fetchTransactions = async (page = 0) => {
  loadingTx.value = true
  try {
    const res = await apiClient.get(`/user/profile/transactions?page=${page}&size=10`)
    if (Array.isArray(res.data)) {
      // Old backend fallback
      const start = page * 10
      transactions.value = res.data.slice(start, start + 10)
      currentPage.value = page
      totalElements.value = res.data.length
      totalPages.value = Math.ceil(res.data.length / 10)
    } else {
      // New backend format
      transactions.value = res.data.content || []
      currentPage.value = res.data.number || 0
      totalPages.value = res.data.totalPages || 0
      totalElements.value = res.data.totalElements || 0
    }
  } catch (err) {
    console.error('Lỗi lấy lịch sử giao dịch', err)
  } finally {
    loadingTx.value = false
  }
}

const nextPage = () => {
  if (currentPage.value < totalPages.value - 1) fetchTransactions(currentPage.value + 1)
}

const prevPage = () => {
  if (currentPage.value > 0) fetchTransactions(currentPage.value - 1)
}

const formatCurrency = (val: number) => new Intl.NumberFormat('vi-VN').format(val) + ' đ'
const isPositive = (type: string) => ['DEPOSIT', 'REFUND', 'BONUS', 'ADMIN_DEPOSIT', 'AFFILIATE_COMMISSION'].includes(type)

// Trend Spline Math Reconstructor
const trendPoints = computed(() => {
  if (transactions.value.length === 0) return []
  // Reverse to show chronological order from left to right
  const sorted = [...transactions.value].reverse()
  let balance = 500000 // base arbitrary starting point
  return sorted.map((tx, idx) => {
    const amount = Number(tx.amount)
    const isAdd = isPositive(tx.type)
    balance = isAdd ? balance + amount : balance - amount
    return {
      index: idx,
      balance,
      date: dayjs(tx.createdAt).format('DD/MM HH:mm'),
      amount: tx.amount,
      type: tx.type,
      desc: tx.description
    }
  })
})

const trendCanvasRef = ref<HTMLCanvasElement | null>(null)
const hoverIndex = ref<number | null>(null)
const mousePos = ref({ x: 0, y: 0 })

// Canvas trend line drawing
const drawTrendChart = () => {
  const canvas = trendCanvasRef.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  if (!ctx) return

  const parent = canvas.parentElement
  if (!parent) return

  const width = parent.clientWidth
  const height = 150
  const dpr = window.devicePixelRatio || 1

  canvas.width = width * dpr
  canvas.height = height * dpr
  canvas.style.width = `${width}px`
  canvas.style.height = `${height}px`
  ctx.scale(dpr, dpr)

  const pts = trendPoints.value
  if (pts.length < 2) {
    // Draw empty grid
    ctx.strokeStyle = 'rgba(148, 163, 184, 0.1)'
    ctx.lineWidth = 1
    ctx.beginPath()
    for (let i = 0; i < 5; i++) {
      const y = (height / 4) * i
      ctx.moveTo(0, y)
      ctx.lineTo(width, y)
    }
    ctx.stroke()
    return
  }

  // Find boundaries
  const balances = pts.map(p => p.balance)
  const minBal = Math.min(...balances)
  const maxBal = Math.max(...balances)
  const balRange = maxBal - minBal === 0 ? 100000 : maxBal - minBal

  // Margin spacing
  const paddingY = 25
  const paddingX = 15

  // Map coordinates
  const points = pts.map(p => {
    const x = paddingX + ((width - paddingX * 2) / (pts.length - 1)) * p.index
    const ratio = (p.balance - minBal) / balRange
    const y = height - paddingY - (height - paddingY * 2) * ratio
    return { ...p, x, y }
  })

  ctx.clearRect(0, 0, width, height)

  // Draw horizontal grids
  ctx.beginPath()
  ctx.strokeStyle = 'rgba(148, 163, 184, 0.08)'
  ctx.lineWidth = 1
  for (let i = 0; i < 4; i++) {
    const y = paddingY + ((height - paddingY * 2) / 3) * i
    ctx.moveTo(0, y)
    ctx.lineTo(width, y)
  }
  ctx.stroke()

  // Draw area gradient under spline
  ctx.beginPath()
  ctx.moveTo(points[0].x, height)
  ctx.lineTo(points[0].x, points[0].y)
  
  // Render curve using bezier spline
  for (let i = 0; i < points.length - 1; i++) {
    const p1 = points[i]
    const p2 = points[i + 1]
    const xc = (p1.x + p2.x) / 2
    const yc = (p1.y + p2.y) / 2
    ctx.quadraticCurveTo(p1.x, p1.y, xc, yc)
  }
  ctx.lineTo(points[points.length - 1].x, points[points.length - 1].y)
  ctx.lineTo(points[points.length - 1].x, height)
  ctx.closePath()

  const areaGrad = ctx.createLinearGradient(0, 0, 0, height)
  areaGrad.addColorStop(0, 'rgba(99, 102, 241, 0.15)')
  areaGrad.addColorStop(1, 'rgba(99, 102, 241, 0)')
  ctx.fillStyle = areaGrad
  ctx.fill()

  // Draw Spline Line
  ctx.beginPath()
  ctx.moveTo(points[0].x, points[0].y)
  for (let i = 0; i < points.length - 1; i++) {
    const p1 = points[i]
    const p2 = points[i + 1]
    const xc = (p1.x + p2.x) / 2
    const yc = (p1.y + p2.y) / 2
    ctx.quadraticCurveTo(p1.x, p1.y, xc, yc)
  }
  ctx.lineTo(points[points.length - 1].x, points[points.length - 1].y)
  ctx.strokeStyle = '#6366f1' // Indigo 500
  ctx.lineWidth = 3.5
  ctx.shadowColor = 'rgba(99, 102, 241, 0.5)'
  ctx.shadowBlur = 6
  ctx.stroke()
  ctx.shadowBlur = 0 // Reset shadow

  // Draw points circles
  points.forEach((p, idx) => {
    ctx.beginPath()
    ctx.arc(p.x, p.y, idx === hoverIndex.value ? 6 : 3.5, 0, Math.PI * 2)
    ctx.fillStyle = idx === hoverIndex.value ? '#34d399' : '#8b5cf6'
    ctx.strokeStyle = '#ffffff'
    ctx.lineWidth = 2
    ctx.fill()
    ctx.stroke()
  })

  // Draw vertical crosshair line for hover
  if (hoverIndex.value !== null && hoverIndex.value >= 0 && hoverIndex.value < points.length) {
    const activePt = points[hoverIndex.value]
    ctx.beginPath()
    ctx.setLineDash([4, 4])
    ctx.strokeStyle = 'rgba(52, 211, 153, 0.6)' // Emerald 400
    ctx.moveTo(activePt.x, 0)
    ctx.lineTo(activePt.x, height)
    ctx.stroke()
    ctx.setLineDash([]) // Reset dash
  }
}

const handleCanvasMouseMove = (e: MouseEvent) => {
  const canvas = trendCanvasRef.value
  if (!canvas) return
  const rect = canvas.getBoundingClientRect()
  const x = e.clientX - rect.left
  const y = e.clientY - rect.top
  mousePos.value = { x, y }

  const pts = trendPoints.value
  if (pts.length < 2) return

  // Find closest point by X coordinate
  const step = rect.width / (pts.length - 1)
  const idx = Math.round(x / step)
  if (idx >= 0 && idx < pts.length) {
    hoverIndex.value = idx
  } else {
    hoverIndex.value = null
  }
}

const handleCanvasMouseLeave = () => {
  hoverIndex.value = null
}

// Background Financial Particles Flow Canvas
const flowCanvasRef = ref<HTMLCanvasElement | null>(null)
let flowAnimationId = 0

const initFlowParticles = () => {
  const canvas = flowCanvasRef.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  if (!ctx) return

  let width = canvas.width = canvas.parentElement?.clientWidth || 500
  let height = canvas.height = canvas.parentElement?.clientHeight || 400

  const dpr = window.devicePixelRatio || 1
  canvas.width = width * dpr
  canvas.height = height * dpr
  ctx.scale(dpr, dpr)

  const handleResize = () => {
    if (!canvas) return
    width = canvas.parentElement?.clientWidth || 500
    height = canvas.parentElement?.clientHeight || 400
    canvas.width = width * dpr
    canvas.height = height * dpr
    ctx.scale(dpr, dpr)
  }
  window.addEventListener('resize', handleResize)

  interface FinancialParticle {
    x: number
    y: number
    vy: number
    size: number
    alpha: number
    color: string
  }

  const particles: FinancialParticle[] = []
  const maxParticles = 30

  for (let i = 0; i < maxParticles; i++) {
    const isAdd = Math.random() > 0.5
    particles.push({
      x: Math.random() * width,
      y: Math.random() * height,
      vy: (0.3 + Math.random() * 0.7) * (isAdd ? -1 : 1), // drift up or down
      size: 1 + Math.random() * 3,
      alpha: 0.1 + Math.random() * 0.4,
      color: isAdd ? '#10b981' : '#f43f5e' // emerald or rose
    })
  }

  const drawFlow = () => {
    ctx.clearRect(0, 0, width, height)

    particles.forEach(p => {
      p.y += p.vy
      // Reset position when hitting borders
      if (p.y < 0) {
        p.y = height
        p.x = Math.random() * width
      } else if (p.y > height) {
        p.y = 0
        p.x = Math.random() * width
      }

      ctx.beginPath()
      ctx.arc(p.x, p.y, p.size, 0, Math.PI * 2)
      ctx.fillStyle = p.color
      ctx.globalAlpha = p.alpha
      ctx.fill()
    })
    ctx.globalAlpha = 1 // Reset alpha

    flowAnimationId = requestAnimationFrame(drawFlow)
  }

  drawFlow()

  return () => {
    cancelAnimationFrame(flowAnimationId)
    window.removeEventListener('resize', handleResize)
  }
}

let cleanupResizeListener = () => {}

onMounted(async () => {
  await fetchTransactions(0)
  nextTick(() => {
    drawTrendChart()
    cleanupResizeListener = initFlowParticles() || (() => {})
  })

  // Resize listener for trend chart
  const handleTrendResize = () => {
    drawTrendChart()
  }
  window.addEventListener('resize', handleTrendResize)

  onUnmounted(() => {
    window.removeEventListener('resize', handleTrendResize)
    cleanupResizeListener()
  })
})

watch(transactions, () => {
  nextTick(() => {
    drawTrendChart()
  })
}, { deep: true })

// Pages list to show (Pagination System)
const pagesToShow = computed(() => {
  const current = currentPage.value
  const total = totalPages.value
  if (total <= 5) {
    return Array.from({ length: total }, (_, i) => i)
  }
  const pages: number[] = []
  pages.push(0)
  if (current > 2) pages.push(-1) // Ellipsis
  
  const start = Math.max(1, current - 1)
  const end = Math.min(total - 2, current + 1)
  for (let i = start; i <= end; i++) {
    pages.push(i)
  }
  if (current < total - 3) pages.push(-1) // Ellipsis
  pages.push(total - 1)
  return pages
})

const activeHoverTx = computed(() => {
  if (hoverIndex.value === null || hoverIndex.value < 0) return null
  const pts = trendPoints.value
  return pts[hoverIndex.value] || null
})

</script>

<template>
  <div class="space-y-6 pb-12 animate-fade-in relative">
    
    <!-- Flow Canvas in Background -->
    <div class="absolute inset-0 pointer-events-none overflow-hidden z-0 rounded-3xl opacity-50">
      <canvas ref="flowCanvasRef" class="w-full h-full"></canvas>
    </div>

    <!-- Header Banner -->
    <div class="rounded-3xl bg-gradient-to-r from-slate-900 via-indigo-950 to-slate-900 border border-slate-700/40 p-8 text-white shadow-xl relative overflow-hidden group z-10">
      <div class="absolute inset-0 tech-grid-bg opacity-15 pointer-events-none"></div>
      <div class="absolute -top-16 -left-16 w-48 h-48 bg-indigo-500/10 rounded-full blur-3xl pointer-events-none"></div>
      
      <div class="relative z-10 flex flex-col md:flex-row items-center justify-between gap-6">
        <div class="space-y-2">
          <span class="px-3 py-1 bg-indigo-500/20 text-indigo-300 border border-indigo-500/30 rounded-full text-xs font-bold uppercase tracking-wider animate-pulse">Audit logs</span>
          <h2 class="text-3xl font-black tracking-tight bg-gradient-to-r from-white to-slate-350 bg-clip-text text-transparent">Lịch Sử Biến Động Số Dư</h2>
          <p class="text-slate-300 font-medium text-xs">Theo dõi dòng tiền nạp và thanh toán dịch vụ minh bạch thời gian thực.</p>
        </div>
        <button @click="() => fetchTransactions(0)" :disabled="loadingTx" 
                class="w-12 h-12 rounded-2xl bg-white/10 dark:bg-slate-800/80 backdrop-blur-md border border-white/20 dark:border-slate-700 flex items-center justify-center hover:bg-white/20 dark:hover:bg-slate-700 transition-all shrink-0 active:scale-95 shadow-md">
          <svg :class="['w-6 h-6 text-white', loadingTx && 'animate-spin']" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path></svg>
        </button>
      </div>
    </div>

    <!-- Trend Spline Chart Card -->
    <div v-if="transactions.length > 0" 
         class="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-3xl p-6 shadow-sm relative z-10 hover:shadow-lg transition-all duration-300 group/chart">
      <div class="flex justify-between items-center mb-4">
        <div class="space-y-1">
          <h3 class="font-bold text-slate-800 dark:text-white text-sm flex items-center gap-2">
            <span class="w-2 h-2 rounded-full bg-indigo-500 animate-ping"></span>
            Biểu Đồ Xu Hướng Ví Tiêu Dùng
          </h3>
          <p class="text-xs text-slate-400">Rê chuột trên đồ thị để xem chi tiết giao dịch</p>
        </div>
        
        <!-- Interactive Tooltip Overlay -->
        <transition name="fade">
          <div v-if="activeHoverTx" class="px-3.5 py-1.5 bg-slate-950/90 dark:bg-slate-800/90 text-white rounded-xl text-[10px] font-mono border border-slate-700/50 shadow-md flex items-center gap-3 max-w-[calc(100vw-60px)] sm:max-w-none overflow-hidden">
            <span class="text-slate-400">{{ activeHoverTx.date }}</span>
            <span class="font-bold" :class="isPositive(activeHoverTx.type) ? 'text-emerald-450' : 'text-rose-450'">
              {{ isPositive(activeHoverTx.type) ? '+' : '-' }}{{ formatCurrency(Math.abs(activeHoverTx.amount)) }}
            </span>
            <span class="text-slate-300 max-w-[120px] truncate">{{ activeHoverTx.desc }}</span>
          </div>
        </transition>
      </div>

      <!-- Trend Canvas -->
      <div class="relative w-full overflow-hidden bg-slate-50/50 dark:bg-slate-950/40 border border-slate-100 dark:border-slate-850 rounded-2xl p-2 cursor-crosshair">
        <canvas ref="trendCanvasRef" 
                @mousemove="handleCanvasMouseMove" 
                @mouseleave="handleCanvasMouseLeave"></canvas>
      </div>
    </div>

    <!-- Transactions Main List Card (Glassmorphic) -->
    <div class="bg-white dark:bg-slate-900 rounded-3xl shadow-sm border border-slate-200 dark:border-slate-800 flex flex-col overflow-hidden min-h-[500px] relative z-10 transition-colors">
      <div class="p-6 flex-1 bg-slate-50/30 dark:bg-slate-950/20">
        
        <!-- Loading spinner -->
        <div v-if="loadingTx" class="flex flex-col justify-center items-center py-32 space-y-4">
          <div class="w-12 h-12 border-4 border-indigo-200 border-t-indigo-650 rounded-full animate-spin"></div>
          <span class="text-xs font-semibold text-slate-400 tracking-wider uppercase">Đang tải sao kê...</span>
        </div>
        
        <!-- Empty State -->
        <div v-else-if="transactions.length === 0" class="text-center py-32 space-y-4">
          <div class="w-20 h-20 bg-slate-100 dark:bg-slate-800 rounded-2xl flex items-center justify-center mx-auto mb-4 border border-slate-200/50 dark:border-slate-700/50 shadow-inner">
            <svg class="w-10 h-10 text-slate-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M20 12H4"></path></svg>
          </div>
          <p class="text-slate-500 dark:text-slate-400 font-bold text-sm">Không tìm thấy biến động số dư nào</p>
          <p class="text-xs text-slate-400 max-w-xs mx-auto">Vui lòng nạp tiền vào ví hoặc thực hiện đặt các dịch vụ để cập nhật lịch sử.</p>
        </div>

        <!-- Bank Statement Table -->
        <div v-else class="overflow-x-auto">
          <table class="w-full text-left border-collapse">
            <thead>
              <tr class="border-b border-slate-200 dark:border-slate-800 text-slate-500 dark:text-slate-400 text-xs uppercase tracking-wider">
                <th class="pb-3 font-semibold pl-4">Giao dịch</th>
                <th class="pb-3 font-semibold">Thời gian</th>
                <th class="pb-3 font-semibold min-w-[200px]">Nội dung chi tiết</th>
                <th class="pb-3 font-semibold text-right pr-4">Số tiền biến động</th>
                <th class="pb-3 font-semibold text-right pr-4">Số dư (Lũy kế)</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-slate-100 dark:divide-slate-800/60">
              <tr v-for="tx in transactions" :key="tx.id" class="group hover:bg-slate-50 dark:hover:bg-slate-800/30 transition-colors">
                <td class="py-4 pl-4 whitespace-nowrap">
                  <div class="flex items-center gap-3">
                    <div :class="[
                      'w-10 h-10 rounded-full flex items-center justify-center shrink-0 shadow-sm transition-transform group-hover:scale-110 duration-300',
                      isPositive(tx.type) ? 'bg-emerald-100 text-emerald-600 dark:bg-emerald-500/20 dark:text-emerald-400' : 'bg-rose-100 text-rose-600 dark:bg-rose-500/20 dark:text-rose-450'
                    ]">
                      <svg v-if="isPositive(tx.type)" class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M12 4v16m8-8H4"></path></svg>
                      <svg v-else class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M20 12H4"></path></svg>
                    </div>
                    <div>
                      <div class="font-bold text-slate-800 dark:text-slate-200 text-sm">
                        {{ isPositive(tx.type) ? 'Tiền vào' : 'Tiền ra' }}
                      </div>
                      <div class="text-[10px] font-bold text-slate-400 dark:text-slate-500 uppercase mt-0.5 font-mono tracking-widest">
                        {{ tx.type }}
                      </div>
                    </div>
                  </div>
                </td>
                <td class="py-4 whitespace-nowrap text-sm text-slate-500 dark:text-slate-400 font-medium">
                  {{ dayjs(tx.createdAt).format('DD/MM/YYYY HH:mm:ss') }}
                </td>
                <td class="py-4 text-sm text-slate-600 dark:text-slate-300 pr-4 leading-relaxed max-w-md">
                  {{ tx.description }}
                </td>
                <td class="py-4 pr-4 whitespace-nowrap text-right">
                  <div :class="['font-black text-base font-mono tracking-tight', isPositive(tx.type) ? 'text-emerald-600 dark:text-emerald-400' : 'text-rose-600 dark:text-rose-450']">
                    {{ isPositive(tx.type) ? '+' : '-' }}{{ formatCurrency(Math.abs(tx.amount)) }}
                  </div>
                </td>
                <td class="py-4 pr-4 whitespace-nowrap text-right">
                  <div class="font-black text-base font-mono tracking-tight text-slate-700 dark:text-slate-300">
                    {{ tx.balanceAfter != null ? formatCurrency(tx.balanceAfter) : '-' }}
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- Numeric/Advanced Pagination Control -->
        <div class="mt-6 pt-6 border-t border-slate-100 dark:border-slate-800 flex flex-col sm:flex-row items-center justify-between gap-4">
          
          <!-- Quick Start/Prev Buttons -->
          <div class="flex gap-1.5">
            <button @click="fetchTransactions(0)" :disabled="currentPage === 0" 
                    class="w-10 h-10 rounded-xl text-xs font-bold transition-all disabled:opacity-40 border border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-slate-800 text-slate-650 dark:text-slate-300 flex items-center justify-center active:scale-95">
              «
            </button>
            <button @click="prevPage" :disabled="currentPage === 0" 
                    class="px-3.5 h-10 rounded-xl text-xs font-bold transition-all disabled:opacity-40 border border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-slate-800 text-slate-650 dark:text-slate-300 flex items-center justify-center active:scale-95">
              Trước
            </button>
          </div>

          <!-- Page Numbers List -->
          <div class="flex items-center gap-1.5">
            <span v-if="totalPages === 0" class="text-sm font-medium text-slate-400">Trang 1 / 1</span>
            <template v-for="(page, idx) in pagesToShow" :key="idx">
              <span v-if="page === -1" class="text-slate-400 font-bold px-1.5">...</span>
              <button v-else @click="fetchTransactions(page)" 
                      :class="[
                        'w-10 h-10 rounded-xl text-xs font-bold transition-all flex items-center justify-center active:scale-90',
                        page === currentPage 
                          ? 'bg-gradient-to-r from-blue-600 to-indigo-650 text-white shadow-md shadow-blue-500/20 scale-105 border-0' 
                          : 'border border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-slate-800 text-slate-600 dark:text-slate-350'
                      ]">
                {{ page + 1 }}
              </button>
            </template>
          </div>

          <!-- Quick Next/End Buttons -->
          <div class="flex gap-1.5">
            <button @click="nextPage" :disabled="currentPage >= Math.max(0, totalPages - 1)" 
                    class="px-3.5 h-10 rounded-xl text-xs font-bold transition-all disabled:opacity-40 border border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-slate-800 text-slate-650 dark:text-slate-300 flex items-center justify-center active:scale-95">
              Sau
            </button>
            <button @click="fetchTransactions(Math.max(0, totalPages - 1))" :disabled="currentPage >= Math.max(0, totalPages - 1)" 
                    class="w-10 h-10 rounded-xl text-xs font-bold transition-all disabled:opacity-40 border border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-slate-800 text-slate-650 dark:text-slate-300 flex items-center justify-center active:scale-95">
              »
            </button>
          </div>
          
        </div>
        
      </div>
    </div>
  </div>
</template>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.4s ease-out;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.fade-enter-active, .fade-leave-active {
  transition: opacity 0.2s ease;
}
.fade-enter-from, .fade-leave-to {
  opacity: 0;
}
</style>
