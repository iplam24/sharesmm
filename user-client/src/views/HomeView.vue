<script setup lang="ts">
import { ref, onMounted, computed, onUnmounted } from 'vue'
import { useAuth } from '../composables/useAuth'
import { usePublicConfigs } from '../composables/usePublicConfigs'
import { usePublicTopDeposits } from '../composables/usePublicTopDeposits'
import apiClient from '../services/apiClient'

const { getMe } = useAuth()
const { globalConfigs, fetchConfigs } = usePublicConfigs()
const { topDeposits, loading: topDepositsLoading, fetchTopDeposits } = usePublicTopDeposits()

const user = ref<any>(null)
const loading = ref(true)

// (old onMounted removed)
const currentMonth = new Date().getMonth() + 1

const chartOptions = {
  chart: {
    type: 'area',
    height: 350,
    fontFamily: 'Inter, sans-serif',
    toolbar: { show: false },
    background: 'transparent',
    zoom: { enabled: false }
  },
  colors: ['#8b5cf6'], // Tím cyberpunk
  fill: {
    type: 'gradient',
    gradient: {
      shadeIntensity: 1,
      opacityFrom: 0.45,
      opacityTo: 0.05,
      stops: [50, 100]
    }
  },
  dataLabels: { enabled: false },
  stroke: { curve: 'smooth', width: 3 },
  xaxis: {
    categories: ['01/06', '02/06', '03/06', '04/06', '05/06', '06/06', '07/06'],
    axisBorder: { show: false },
    axisTicks: { show: false },
    labels: { style: { colors: '#64748b' } }
  },
  yaxis: {
    labels: { style: { colors: '#64748b' }, formatter: (value: number) => (value / 1000) + 'k' }
  },
  grid: {
    borderColor: 'rgba(148, 163, 184, 0.1)',
    strokeDashArray: 4,
    xaxis: { lines: { show: true } },
    yaxis: { lines: { show: true } }
  }
}

const chartSeries = [{
  name: 'Tiền đã tiêu (VNĐ)',
  data: [150000, 220000, 80000, 310000, 180000, 420000, 290000]
}]

const ranks = ref<any[]>([])
const fetchRanks = async () => {
  try {
    const res = await apiClient.get('/public/ranks')
    ranks.value = res.data
  } catch (e) {
    console.error('Lỗi khi lấy danh sách rank:', e)
  }
}

const sortedRanks = computed(() => {
  return [...ranks.value].sort((a, b) => a.minDeposit - b.minDeposit)
})

const currentRankIndex = computed(() => {
  if (!user.value || !user.value.rank) return -1
  return sortedRanks.value.findIndex(r => r.name === user.value.rank)
})

const nextRank = computed(() => {
  const cIndex = currentRankIndex.value
  if (cIndex === -1) return sortedRanks.value[0]
  if (cIndex < sortedRanks.value.length - 1) {
    return sortedRanks.value[cIndex + 1]
  }
  return null
})

const progressPercent = computed(() => {
  if (!nextRank.value) return 100
  const currentTotal = user.value?.totalDeposit || 0
  const cIndex = currentRankIndex.value
  const currentMin = cIndex >= 0 ? sortedRanks.value[cIndex].minDeposit : 0
  const nextMin = nextRank.value.minDeposit
  
  if (currentTotal >= nextMin) return 100
  if (nextMin === currentMin) return 0
  
  const p = ((currentTotal - currentMin) / (nextMin - currentMin)) * 100
  return Math.min(100, Math.max(0, p))
})

const displayBalance = ref(0)
const displayMonthDeposit = ref(0)
const displayTotalDeposit = ref(0)

const vipCardRef = ref<HTMLElement | null>(null)
const cardTiltStyle = ref({ 
  transform: 'perspective(1000px) rotateX(0deg) rotateY(0deg) scale(1)',
  '--glare-x': '50%',
  '--glare-y': '50%',
  '--glare-opacity': '0'
} as any)

// Sparkles system for VIP Card
interface SparkleParticle {
  id: number
  x: number
  y: number
  vx: number
  vy: number
  size: number
  color: string
  alpha: number
  decay: number
}
const sparkles = ref<SparkleParticle[]>([])
let sparkleId = 0

const handleCardMouseMove = (e: MouseEvent) => {
  const card = vipCardRef.value
  if (!card) return
  
  // 1. Perspective tilt
  const rect = card.getBoundingClientRect()
  const x = e.clientX - rect.left
  const y = e.clientY - rect.top
  const centerX = rect.width / 2
  const centerY = rect.height / 2
  const rotateX = -(y - centerY) / 12
  const rotateY = (x - centerX) / 18
  cardTiltStyle.value = {
    transform: `perspective(1000px) rotateX(${rotateX}deg) rotateY(${rotateY}deg) scale(1.02)`,
    '--glare-x': `${(x / rect.width) * 100}%`,
    '--glare-y': `${(y / rect.height) * 100}%`,
    '--glare-opacity': '0.45'
  }

  // 2. Spawn gold/white sparkles
  for (let i = 0; i < 2; i++) {
    const angle = Math.random() * Math.PI * 2
    const speed = 0.4 + Math.random() * 1.2
    const colors = ['#f59e0b', '#fbbf24', '#fcd34d', '#ffffff', '#eab308']
    const color = colors[Math.floor(Math.random() * colors.length)]
    
    sparkles.value.push({
      id: sparkleId++,
      x,
      y,
      vx: Math.cos(angle) * speed,
      vy: Math.sin(angle) * speed - 0.3, // Drift up slightly
      size: 1.5 + Math.random() * 3,
      color,
      alpha: 1.0,
      decay: 0.012 + Math.random() * 0.018
    })
  }
}

const resetCardTilt = () => {
  cardTiltStyle.value = {
    transform: 'perspective(1000px) rotateX(0deg) rotateY(0deg) scale(1)',
    '--glare-x': '50%',
    '--glare-y': '50%',
    '--glare-opacity': '0'
  }
}

// 3D Globe Canvas implementation
const globeCanvasRef = ref<HTMLCanvasElement | null>(null)
const points: { x: number; y: number; z: number }[] = []
const numPoints = 130

// Generate points on a sphere
for (let i = 0; i < numPoints; i++) {
  const phi = Math.acos(-1 + (2 * i) / numPoints)
  const theta = Math.sqrt(numPoints * Math.PI) * phi
  points.push({
    x: Math.sin(phi) * Math.cos(theta),
    y: Math.sin(phi) * Math.sin(theta),
    z: Math.cos(phi)
  })
}

let angleX = 0
let angleY = 0
let targetSpeedX = 0.002
let targetSpeedY = 0.003
let speedX = 0.002
let speedY = 0.003

const initGlobe = () => {
  const canvas = globeCanvasRef.value
  if (!canvas) return
  const rect = canvas.parentElement?.getBoundingClientRect()
  const width = rect?.width || 400
  const height = rect?.height || 400
  canvas.width = width * window.devicePixelRatio
  canvas.height = height * window.devicePixelRatio
  canvas.style.width = `${width}px`
  canvas.style.height = `${height}px`
}

const updateGlobe = () => {
  const canvas = globeCanvasRef.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  if (!ctx) return
  
  const width = canvas.width
  const height = canvas.height
  ctx.clearRect(0, 0, width, height)
  
  const isDark = document.documentElement.classList.contains('dark')
  
  // Smoothly transition speed based on mouse movement
  speedX += (targetSpeedX - speedX) * 0.04
  speedY += (targetSpeedY - speedY) * 0.04
  angleX += speedX
  angleY += speedY
  
  const radius = Math.min(width, height) * 0.42
  const cx = width / 2
  const cy = height / 2
  
  const cosY = Math.cos(angleY)
  const sinY = Math.sin(angleY)
  const cosX = Math.cos(angleX)
  const sinX = Math.sin(angleX)
  
  const projected: { x: number; y: number; z: number; px: number; py: number }[] = []
  
  for (const p of points) {
    // Y Rotation
    const x1 = p.x * cosY - p.z * sinY
    const z1 = p.x * sinY + p.z * cosY
    
    // X Rotation
    const y2 = p.y * cosX - z1 * sinX
    const z2 = p.y * sinX + z1 * cosX
    
    // Perspective projection
    const distance = 2.3
    const depth = 1 / (distance - z2)
    const px = cx + x1 * radius * depth
    const py = cy + y2 * radius * depth
    
    projected.push({ x: x1, y: y2, z: z2, px, py })
  }
  
  // Draw lines
  ctx.strokeStyle = isDark ? 'rgba(124, 58, 237, 0.07)' : 'rgba(59, 130, 246, 0.08)'
  for (let i = 0; i < projected.length; i++) {
    const p1 = projected[i]
    for (let j = i + 1; j < projected.length; j++) {
      const p2 = projected[j]
      const dx = p1.px - p2.px
      const dy = p1.py - p2.py
      const dist = Math.sqrt(dx * dx + dy * dy)
      
      if (dist < radius * 0.48) {
        ctx.beginPath()
        ctx.moveTo(p1.px, p1.py)
        ctx.lineTo(p2.px, p2.py)
        ctx.lineWidth = (1 - dist / (radius * 0.48)) * 0.9 * (p1.z + 1.2) / 2
        ctx.stroke()
      }
    }
  }
  
  // Draw nodes
  for (const p of projected) {
    const nodeRadius = (p.z + 1.2) * 2.2
    ctx.fillStyle = isDark 
      ? `rgba(139, 92, 246, ${0.35 + 0.65 * (p.z + 1) / 2})` 
      : `rgba(59, 130, 246, ${0.3 + 0.7 * (p.z + 1) / 2})`
    
    ctx.beginPath()
    ctx.arc(p.px, p.py, nodeRadius, 0, Math.PI * 2)
    ctx.fill()
    
    if (p.z > 0.6) {
      ctx.fillStyle = '#ffffff'
      ctx.beginPath()
      ctx.arc(p.px, p.py, nodeRadius * 0.35, 0, Math.PI * 2)
      ctx.fill()
    }
  }
}

const handleMouseMoveGlobe = (e: MouseEvent) => {
  const x = (e.clientX / window.innerWidth) - 0.5
  const y = (e.clientY / window.innerHeight) - 0.5
  // Adjust speed multiplier
  targetSpeedX = y * 0.025
  targetSpeedY = x * 0.025
}

const handleMouseLeaveGlobe = () => {
  targetSpeedX = 0.002
  targetSpeedY = 0.003
}

// Sparkles lifecycle
const updateSparkles = () => {
  for (let i = sparkles.value.length - 1; i >= 0; i--) {
    const p = sparkles.value[i]
    p.x += p.vx
    p.y += p.vy
    p.alpha -= p.decay
    if (p.alpha <= 0) {
      sparkles.value.splice(i, 1)
    }
  }
}

let animationFrameId: number

const runTick = () => {
  updateGlobe()
  updateSparkles()
  animationFrameId = requestAnimationFrame(runTick)
}

const animateCount = (target: number, callback: (val: number) => void) => {
  if (!target || target <= 0) {
    callback(0)
    return
  }
  const duration = 1200
  const startTime = performance.now()
  const step = (currentTime: number) => {
    const elapsed = currentTime - startTime
    const progress = Math.min(elapsed / duration, 1)
    const easeProgress = progress * (2 - progress) // easeOutQuad
    callback(Math.floor(easeProgress * target))
    if (progress < 1) {
      requestAnimationFrame(step)
    } else {
      callback(target)
    }
  }
  requestAnimationFrame(step)
}

const handleSpotlight = (e: MouseEvent) => {
  const cards = document.querySelectorAll('.premium-card-glow')
  cards.forEach((card: any) => {
    const rect = card.getBoundingClientRect()
    const x = e.clientX - rect.left
    const y = e.clientY - rect.top
    card.style.setProperty('--mouse-x', `${x}px`)
    card.style.setProperty('--mouse-y', `${y}px`)
  })
}

onMounted(async () => {
  window.addEventListener('mousemove', handleSpotlight)
  window.addEventListener('mousemove', handleMouseMoveGlobe)
  window.addEventListener('mouseleave', handleMouseLeaveGlobe)
  window.addEventListener('resize', initGlobe)
  
  initGlobe()
  runTick()
  
  loading.value = true
  try {
    await fetchConfigs()
    await fetchTopDeposits(8)
    user.value = await getMe()
    await fetchRanks()
    
    // Start counting up
    animateCount(user.value?.balance || 0, (val) => displayBalance.value = val)
    animateCount(user.value?.monthDeposit || 0, (val) => displayMonthDeposit.value = val)
    animateCount(user.value?.totalDeposit || 0, (val) => displayTotalDeposit.value = val)
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
})

onUnmounted(() => {
  window.removeEventListener('mousemove', handleSpotlight)
  window.removeEventListener('mousemove', handleMouseMoveGlobe)
  window.removeEventListener('mouseleave', handleMouseLeaveGlobe)
  window.removeEventListener('resize', initGlobe)
  cancelAnimationFrame(animationFrameId)
})
</script>

<template>
  <div class="space-y-6 relative">
    <!-- 3D Network Globe Background (Corner) -->
    <div class="absolute right-0 top-0 w-72 h-72 md:w-[420px] md:h-[420px] pointer-events-none z-0 overflow-hidden opacity-35 dark:opacity-55">
      <canvas ref="globeCanvasRef" class="w-full h-full"></canvas>
    </div>

    <!-- Marquee -->
    <div v-if="globalConfigs?.MARQUEE_TEXT" class="rounded-2xl border border-blue-100 dark:border-blue-500/20 bg-blue-50 dark:bg-blue-500/10 flex items-center shadow-sm relative z-10">
      <div class="px-4 py-3 bg-blue-600 text-white font-bold text-sm shrink-0 flex items-center gap-2 relative z-10 shadow-lg">
        <svg class="w-4 h-4 animate-pulse" fill="currentColor" viewBox="0 0 20 20"><path d="M10 2a6 6 0 00-6 6v3.586l-.707.707A1 1 0 004 14h12a1 1 0 00.707-1.707L16 11.586V8a6 6 0 00-6-6zM10 18a3 3 0 01-3-3h6a3 3 0 01-3 3z"></path></svg>
        Tin tức
      </div>
      <div class="flex-1 min-w-0 overflow-hidden">
        <div class="marquee-track text-sm text-blue-900 dark:text-blue-200">
          {{ globalConfigs.MARQUEE_TEXT }} · {{ globalConfigs.MARQUEE_TEXT }} · {{ globalConfigs.MARQUEE_TEXT }}
        </div>
      </div>
    </div>
    <!-- Top Cards -->
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 relative z-10">
      
      <!-- Số dư hiện tại -->
      <div class="bg-white/60 dark:bg-slate-800/60 backdrop-blur-md rounded-xl border border-white/40 dark:border-white/10 p-5 flex items-center gap-4 shadow-sm hover:shadow-md hover:-translate-y-1 transition-all duration-300 vip-glow-card premium-card-glow">
        <div class="w-12 h-12 rounded-lg bg-blue-50 dark:bg-blue-900/30 text-blue-500 dark:text-blue-400 flex items-center justify-center text-xl font-bold bg-white dark:bg-slate-800 z-10 relative shadow-sm border border-slate-100 dark:border-slate-700">
          <svg class="w-6 h-6 animate-pulse" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
        </div>
        <div class="bg-white/60 dark:bg-slate-800/0 p-2 rounded-lg z-10">
          <div class="text-xl font-bold text-slate-800 dark:text-white">
            <span v-if="loading" class="w-16 h-6 bg-slate-200 dark:bg-slate-700 rounded animate-pulse inline-block"></span>
            <span v-else>{{ displayBalance.toLocaleString() }}đ</span>
          </div>
          <div class="text-sm text-slate-500 dark:text-slate-400 mt-0.5">Số dư hiện tại</div>
        </div>
      </div>

      <!-- Tổng nạp tháng -->
      <div class="bg-white/60 dark:bg-slate-800/60 backdrop-blur-md rounded-xl border border-white/40 dark:border-white/10 p-5 flex items-center gap-4 shadow-sm hover:shadow-md hover:-translate-y-1 transition-all duration-300 premium-card-glow">
        <div class="w-12 h-12 rounded-lg bg-orange-50 dark:bg-orange-900/30 text-orange-500 dark:text-orange-400 flex items-center justify-center text-xl font-bold bg-white dark:bg-slate-800 z-10 relative shadow-sm border border-slate-100 dark:border-slate-700">
          <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z"></path></svg>
        </div>
        <div class="bg-white/60 dark:bg-slate-800/0 p-2 rounded-lg z-10">
          <div class="text-xl font-bold text-slate-800 dark:text-white">
            <span v-if="loading" class="w-16 h-6 bg-slate-200 dark:bg-slate-700 rounded animate-pulse inline-block"></span>
            <span v-else>{{ displayMonthDeposit.toLocaleString() }}đ</span>
          </div>
          <div class="text-sm text-slate-500 dark:text-slate-400 mt-0.5">Tổng nạp tháng {{ currentMonth }}</div>
        </div>
      </div>

      <!-- VIP Progress Card (Spans 2 columns on lg screens) -->
      <div class="lg:col-span-2 bg-gradient-to-br from-slate-900 to-slate-800 dark:from-slate-800 dark:to-slate-900 rounded-xl border border-slate-700 p-5 flex flex-col justify-center relative overflow-hidden shadow-premium-gold vip-glow-card group cursor-pointer transition-all duration-300 metallic-gold hologram-card" 
        @click="$router.push({name: 'rank'})"
        v-magnetic="0.1"
        @mousemove="handleCardMouseMove" 
        @mouseleave="resetCardTilt" 
        ref="vipCardRef" 
        :style="cardTiltStyle"
      >
        <!-- Lớp phản quang Specular Glare -->
        <div class="absolute inset-0 bg-glare rounded-xl z-30 pointer-events-none"></div>

        <!-- Sparkle particles -->
        <div v-for="p in sparkles" :key="p.id" 
             class="absolute pointer-events-none rounded-full z-20" 
             :style="{
               left: p.x + 'px',
               top: p.y + 'px',
               width: p.size + 'px',
               height: p.size + 'px',
               backgroundColor: p.color,
               opacity: p.alpha,
               transform: 'translate(-50%, -50%)',
               boxShadow: `0 0 ${p.size * 2}px ${p.color}`
             }">
        </div>

        <!-- Glow effects -->
        <div class="absolute top-0 right-0 w-32 h-32 bg-blue-500/10 rounded-full blur-2xl group-hover:bg-blue-500/20 transition-all"></div>
        <div class="absolute bottom-0 left-0 w-24 h-24 bg-purple-500/10 rounded-full blur-2xl group-hover:bg-purple-500/20 transition-all"></div>
        
        <div class="flex items-center justify-between mb-3 relative z-10">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-lg bg-gradient-to-br from-amber-400 to-orange-500 text-white flex items-center justify-center font-bold shadow-md">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 3v4M3 5h4M6 17v4m-2-2h4m5-16l2.286 6.857L21 12l-5.714 2.143L13 21l-2.286-6.857L5 12l5.714-2.143L13 3z"></path></svg>
            </div>
            <div>
              <div class="text-[11px] uppercase tracking-widest text-slate-400 font-bold mb-0.5">Cấp bậc hiện tại</div>
              <div class="text-xl font-black text-transparent bg-clip-text bg-gradient-to-r from-amber-200 to-yellow-500 drop-shadow-sm">
                <span v-if="loading" class="w-20 h-6 bg-slate-700 rounded animate-pulse inline-block"></span>
                <span v-else>{{ user?.rank || 'Thành Viên' }}</span>
              </div>
            </div>
          </div>
          <div class="text-right">
            <div class="text-[11px] uppercase tracking-widest text-slate-400 font-bold mb-0.5">Đã Nạp</div>
            <div class="text-lg font-bold text-white">
              <span v-if="loading" class="w-16 h-5 bg-slate-700 rounded animate-pulse inline-block"></span>
              <span v-else>{{ displayTotalDeposit.toLocaleString() }}đ</span>
            </div>
          </div>
        </div>

        <div class="relative z-10 mt-1">
          <div class="flex justify-between text-xs font-medium text-slate-300 mb-1.5">
            <span v-if="nextRank">Mốc tiếp theo: <span class="font-bold text-amber-400">{{ nextRank.name }}</span></span>
            <span v-else class="text-amber-400 font-bold">Đã đạt mức tối đa (MAX VIP)</span>
            
            <span v-if="nextRank">Cần nạp thêm: <span class="text-white font-bold">{{ Number(nextRank.minDeposit - (user?.totalDeposit || 0)).toLocaleString() }}đ</span></span>
          </div>
          <div class="w-full h-2.5 bg-slate-700/50 rounded-full relative shadow-inner border border-slate-600/50">
            <div class="h-full bg-gradient-to-r from-amber-400 via-orange-500 to-red-500 rounded-full relative transition-all duration-1000 ease-out" :style="{width: progressPercent + '%'}">
              <div class="absolute inset-0 bg-[url('https://www.transparenttextures.com/patterns/cubes.png')] opacity-20 rounded-full"></div>
              <!-- Pulsating glow dot -->
              <div v-if="progressPercent > 0" class="absolute right-0 top-1/2 -translate-y-1/2 w-4 h-4 rounded-full bg-amber-400 bead-glow-dot -mr-2 z-20"></div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="bg-white/60 dark:bg-slate-800/60 backdrop-blur-md rounded-2xl border border-white/40 dark:border-white/10 p-5 shadow-sm premium-card-glow">
      <div class="flex items-center justify-between mb-4 gap-3">
        <h3 class="font-bold text-slate-800 dark:text-white text-[16px]">Bảng xếp hạng nạp tháng này</h3>
        <p v-if="topDeposits" class="text-xs font-semibold text-slate-500 dark:text-slate-400 text-right">
          Tổng nạp: {{ Number(topDeposits.monthTotalDeposit).toLocaleString('vi-VN') }} VND
        </p>
      </div>

      <div v-if="topDepositsLoading" class="text-sm text-slate-500 dark:text-slate-400">Đang tải bảng xếp hạng...</div>
      <div v-else-if="!topDeposits || topDeposits.items.length === 0" class="text-sm text-slate-500 dark:text-slate-400">
        Chưa có dữ liệu nạp tháng này. Hãy là người dẫn đầu!
      </div>
      <div v-else class="grid grid-cols-1 md:grid-cols-2 gap-3">
        <div
          v-for="item in topDeposits.items"
          :key="`${item.rank}-${item.username}`"
          class="flex items-center justify-between rounded-xl bg-white/70 dark:bg-slate-900/40 border border-white/30 dark:border-white/10 px-4 py-3 hover:shadow-md hover:-translate-y-0.5 hover:border-emerald-300 dark:hover:border-emerald-500/50 transition-all duration-300 group/item cursor-pointer"
        >
          <div class="flex items-center gap-3 min-w-0">
            <span 
              class="inline-flex h-8 w-8 shrink-0 items-center justify-center rounded-full text-xs font-black shadow-sm transition-transform duration-300 group-hover/item:scale-110"
              :class="{
                'bg-gradient-to-r from-amber-400 to-yellow-500 text-white animate-pulse border border-yellow-300': item.rank === 1,
                'bg-slate-300 text-slate-800 border border-slate-200': item.rank === 2,
                'bg-orange-400 text-white border border-orange-300': item.rank === 3,
                'bg-emerald-100 dark:bg-emerald-900/40 text-emerald-700 dark:text-emerald-400': item.rank > 3
              }"
            >
              <span v-if="item.rank === 1">👑</span>
              <span v-else>#{{ item.rank }}</span>
            </span>
            <div class="min-w-0">
              <p class="font-bold text-slate-800 dark:text-white truncate group-hover/item:text-emerald-500 transition-colors">{{ item.username }}</p>
              <p class="text-xs text-slate-500 dark:text-slate-400">{{ item.transactionCount }} lần nạp</p>
            </div>
          </div>
          <p class="font-black text-emerald-600 dark:text-emerald-400 ml-3 transition-transform duration-300 group-hover/item:scale-105">{{ Number(item.totalAmount).toLocaleString('vi-VN') }} đ</p>
        </div>
      </div>
    </div>

    <!-- Biểu đồ & Top Dịch Vụ -->
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      
      <!-- Chart -->
      <div class="lg:col-span-2 bg-white/50 dark:bg-slate-800/50 backdrop-blur-md rounded-2xl border border-white/40 dark:border-white/10 p-5 shadow-sm premium-card-glow">
        <div class="flex items-center justify-between mb-4">
          <div>
            <h3 class="font-bold text-slate-800 dark:text-white text-[16px]">Thống kê chi tiêu</h3>
            <p class="text-sm text-slate-500 dark:text-slate-400">7 ngày gần nhất (Dữ liệu mẫu)</p>
          </div>
        </div>
        <apexchart type="area" height="350" :options="chartOptions" :series="chartSeries"></apexchart>
      </div>

      <!-- Top Dịch Vụ -->
      <div class="bg-white/50 dark:bg-slate-800/50 backdrop-blur-md rounded-2xl border border-white/40 dark:border-white/10 p-5 shadow-sm flex flex-col relative overflow-hidden premium-card-glow">
        <!-- Glow orb behind -->
        <div class="absolute -top-10 -right-10 w-32 h-32 bg-blue-500/20 rounded-full blur-3xl pointer-events-none"></div>
        <h3 class="font-bold text-slate-800 dark:text-white text-[16px] mb-4 animate-gradient-text bg-gradient-to-r from-blue-500 to-purple-500 text-transparent bg-clip-text">🔥 Top Dịch Vụ Mua Nhiều</h3>
        
        <div class="space-y-3 flex-1">
          <!-- Item 1 -->
          <div class="flex items-center gap-3 p-3 rounded-xl bg-white/60 dark:bg-slate-900/40 border border-white/20 dark:border-white/5 hover:border-blue-300 dark:hover:border-blue-500/50 transition-colors cursor-pointer">
            <div class="w-10 h-10 rounded-lg bg-blue-50 dark:bg-blue-900/30 text-blue-500 flex items-center justify-center font-bold">f</div>
            <div class="flex-1 min-w-0">
              <div class="text-sm font-bold text-slate-800 dark:text-white truncate">Tăng Like Bài Viết</div>
              <div class="text-xs text-slate-500 mt-0.5">2,450 đơn tuần này</div>
            </div>
          </div>
          <!-- Item 2 -->
          <div class="flex items-center gap-3 p-3 rounded-xl bg-white/60 dark:bg-slate-900/40 border border-white/20 dark:border-white/5 hover:border-pink-300 dark:hover:border-pink-500/50 transition-colors cursor-pointer">
            <div class="w-10 h-10 rounded-lg bg-pink-50 dark:bg-pink-900/30 text-pink-500 flex items-center justify-center font-bold">IG</div>
            <div class="flex-1 min-w-0">
              <div class="text-sm font-bold text-slate-800 dark:text-white truncate">Instagram Followers</div>
              <div class="text-xs text-slate-500 mt-0.5">1,820 đơn tuần này</div>
            </div>
          </div>
          <!-- Item 3 -->
          <div class="flex items-center gap-3 p-3 rounded-xl bg-white/60 dark:bg-slate-900/40 border border-white/20 dark:border-white/5 hover:border-black/30 dark:hover:border-white/30 transition-colors cursor-pointer">
            <div class="w-10 h-10 rounded-lg bg-slate-100 dark:bg-slate-700 text-slate-800 dark:text-white flex items-center justify-center font-bold">T</div>
            <div class="flex-1 min-w-0">
              <div class="text-sm font-bold text-slate-800 dark:text-white truncate">TikTok Views Xu Hướng</div>
              <div class="text-xs text-slate-500 mt-0.5">1,205 đơn tuần này</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Notices Columns -->
    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
      
      <!-- Thông báo GHIM -->
      <div class="bg-white rounded-xl border border-slate-200 overflow-hidden shadow-sm flex flex-col h-full min-h-[400px]">
        <div class="px-5 py-4 border-b border-slate-100 flex items-center gap-2">
          <svg class="w-5 h-5 text-amber-500" fill="currentColor" viewBox="0 0 20 20"><path d="M5 4a2 2 0 012-2h6a2 2 0 012 2v14l-5-2.5L5 18V4z"></path></svg>
          <h3 class="font-bold text-slate-800 text-[15px]">Thông báo GHIM</h3>
        </div>
        <div class="p-5 flex-1 relative bg-[radial-gradient(ellipse_at_bottom_right,_var(--tw-gradient-stops))] from-pink-50/50 via-white to-white">
          <div v-if="globalConfigs?.HOME_NOTICE_PINNED" class="space-y-6 text-sm text-slate-700 font-medium leading-relaxed z-10 relative" v-html="globalConfigs.HOME_NOTICE_PINNED"></div>
          <div v-else class="space-y-6 text-sm text-slate-700 font-medium leading-relaxed z-10 relative">
            <div class="flex items-start gap-2">
              <span class="text-slate-400 mt-1">◆</span>
              <p>HỆ THỐNG HOẠT ĐỘNG TỰ ĐỘNG HÓA 100% - AUTO NẠP TIỀN - AUTO CHẠY ĐƠN</p>
            </div>
            
            <div class="flex items-start gap-2">
              <span class="text-slate-400 mt-1">◆</span>
              <p>Khuyến Mãi Toàn Bộ Các Ngày Trong Tháng Cho Tay To Nạp Nhiều : <a href="#" class="text-emerald-600 font-bold hover:underline">Tại Đây</a></p>
            </div>
            
            <div class="flex items-start gap-2">
              <span class="text-slate-400 mt-1">➤</span>
              <p>Mọi Thắc Mắc Cần Hỗ Trợ Vui Lòng Liên Hệ Zalo : <a href="https://zalo.me/0917507231" target="_blank" class="text-emerald-600 font-bold hover:underline">0917507231</a></p>
            </div>
          </div>
          
          <!-- Decorative blurred dots -->
          <div class="absolute bottom-10 right-10 w-8 h-8 bg-pink-300 rounded-full blur-xl opacity-60"></div>
          <div class="absolute bottom-24 right-32 w-6 h-6 bg-pink-300 rounded-full blur-xl opacity-40"></div>
        </div>
      </div>

      <!-- Thông báo gần đây -->
      <div class="bg-white rounded-xl border border-slate-200 overflow-hidden shadow-sm flex flex-col h-full min-h-[400px]">
        <div class="px-5 py-4 border-b border-slate-100 flex items-center gap-2">
          <svg class="w-5 h-5 text-emerald-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9"></path></svg>
          <h3 class="font-bold text-slate-800 text-[15px]">Thông báo gần đây</h3>
        </div>
        <div class="p-5 flex-1 relative bg-[radial-gradient(ellipse_at_bottom_right,_var(--tw-gradient-stops))] from-pink-50/50 via-white to-white">
          <div class="space-y-4 relative z-10" v-if="globalConfigs?.HOME_NOTICE_RECENT" v-html="globalConfigs.HOME_NOTICE_RECENT"></div>
          <div v-else class="space-y-4 relative z-10">
            <!-- Notification Item -->
            <div class="flex gap-4">
              <div class="flex-shrink-0 mt-1">
                <div class="w-10 h-10 rounded-full bg-emerald-50 flex items-center justify-center text-emerald-600">
                  <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9"></path></svg>
                </div>
              </div>
              <div>
                <h4 class="text-sm font-bold text-slate-800">Thông Báo Hệ Thống</h4>
                <p class="text-sm text-slate-600 mt-1 leading-relaxed">
                  ◆ HỆ THỐNG HOẠT ĐỘNG TỰ ĐỘNG HÓA 100% - AUTO NẠP TIỀN - AUTO CHẠY ĐƠN ◆<br>
                  ...
                </p>
                <div class="flex items-center gap-1.5 mt-2 text-xs font-medium text-slate-400">
                  <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
                  <span>16:23:55 21/12/2025</span>
                </div>
              </div>
            </div>
            
            <div class="w-full border-t border-slate-100 my-4"></div>
            
            <!-- Empty state filler -->
            <div class="text-center py-6">
              <p class="text-sm text-slate-400 italic">Chưa có thông báo nào khác</p>
            </div>
          </div>

          <!-- Decorative blurred dots -->
          <div class="absolute bottom-12 right-20 w-8 h-8 bg-pink-300 rounded-full blur-xl opacity-60"></div>
          <div class="absolute top-1/2 left-20 w-10 h-10 bg-pink-200 rounded-full blur-xl opacity-40"></div>
        </div>
      </div>
      
    </div>
  </div>
</template>

<style scoped>
.marquee-track {
  white-space: nowrap;
  display: inline-block;
  padding: 0 1rem;
  animation: marquee 25s linear infinite;
  font-weight: 600;
}

@keyframes marquee {
  from { transform: translateX(0); }
  to { transform: translateX(-50%); }
}
</style>
