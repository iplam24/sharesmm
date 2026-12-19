<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useAuth } from '../composables/useAuth'
import apiClient from '../services/apiClient'

const { getMe } = useAuth()
const user = ref<any>(null)
const ranks = ref<any[]>([])

const fetchRanks = async () => {
  try {
    const res = await apiClient.get('/public/ranks')
    ranks.value = res.data
  } catch (e) {
    console.error('Lỗi khi lấy danh sách rank:', e)
  }
}

// 3D Geometry Models
const cubeVertices = [
  {x: -0.8, y: -0.8, z: -0.8}, {x: 0.8, y: -0.8, z: -0.8}, {x: 0.8, y: 0.8, z: -0.8}, {x: -0.8, y: 0.8, z: -0.8},
  {x: -0.8, y: -0.8, z: 0.8}, {x: 0.8, y: -0.8, z: 0.8}, {x: 0.8, y: 0.8, z: 0.8}, {x: -0.8, y: 0.8, z: 0.8}
]
const cubeFaces = [
  [0, 1, 2, 3], [1, 5, 6, 2], [5, 4, 7, 6], [4, 0, 3, 7], [3, 2, 6, 7], [0, 4, 5, 1]
]

const octaVertices = [
  {x: 0, y: -1.2, z: 0},
  {x: 0.8, y: 0, z: -0.8}, {x: 0.8, y: 0, z: 0.8}, {x: -0.8, y: 0, z: 0.8}, {x: -0.8, y: 0, z: -0.8},
  {x: 0, y: 1.2, z: 0}
]
const octaFaces = [
  [0, 1, 2], [0, 2, 3], [0, 3, 4], [0, 4, 1],
  [5, 2, 1], [5, 3, 2], [5, 4, 3], [5, 1, 4]
]

const diamondVertices = [
  {x: 0, y: -1.2, z: 0}, // top tip
  {x: 0.8, y: -0.3, z: 0},
  {x: 0.56, y: -0.3, z: 0.56},
  {x: 0, y: -0.3, z: 0.8},
  {x: -0.56, y: -0.3, z: 0.56},
  {x: -0.8, y: -0.3, z: 0},
  {x: -0.56, y: -0.3, z: -0.56},
  {x: 0, y: -0.3, z: -0.8},
  {x: 0.56, y: -0.3, z: -0.56},
  {x: 0, y: 1.2, z: 0} // bottom tip
]
const diamondFaces = [
  [0, 2, 1], [0, 3, 2], [0, 4, 3], [0, 5, 4],
  [0, 6, 5], [0, 7, 6], [0, 8, 7], [0, 1, 8],
  [9, 1, 2], [9, 2, 3], [9, 3, 4], [9, 4, 5],
  [9, 5, 6], [9, 6, 7], [9, 7, 8], [9, 8, 1]
]

const canvasRefs = ref<HTMLCanvasElement[]>([])
const rotationAngles = ref<{ rx: number; ry: number; rz: number }[]>([])
let rankAnimFrameId: number

const drawShape = (
  ctx: CanvasRenderingContext2D,
  width: number,
  height: number,
  vertices: any[],
  faces: number[][],
  rx: number,
  ry: number,
  rz: number,
  style: string
) => {
  ctx.clearRect(0, 0, width, height)
  
  const cx = width / 2
  const cy = height / 2
  const scale = Math.min(width, height) * 0.28
  
  const cosX = Math.cos(rx), sinX = Math.sin(rx)
  const cosY = Math.cos(ry), sinY = Math.sin(ry)
  const cosZ = Math.cos(rz), sinZ = Math.sin(rz)
  
  const transformed = vertices.map(v => {
    // Y Rotation
    let x1 = v.x * cosY - v.z * sinY
    let z1 = v.x * sinY + v.z * cosY
    
    // X Rotation
    let y2 = v.y * cosX - z1 * sinX
    let z2 = v.y * sinX + z1 * cosX
    
    // Z Rotation
    let x3 = x1 * cosZ - y2 * sinZ
    let y3 = x1 * sinZ + y2 * cosZ
    
    return {
      x: cx + x3 * scale,
      y: cy + y3 * scale,
      z: z2
    }
  })
  
  // Sort faces by depth
  const facesWithDepth = faces.map((face, index) => {
    const avgZ = face.reduce((sum, idx) => sum + transformed[idx].z, 0) / face.length
    return { face, avgZ, index }
  }).sort((a, b) => b.avgZ - a.avgZ)
  
  const isDark = document.documentElement.classList.contains('dark')
  
  facesWithDepth.forEach(({ face }) => {
    // Normal calculation for backface culling
    const p0 = transformed[face[0]]
    const p1 = transformed[face[1]]
    const p2 = transformed[face[2]]
    const ux = p1.x - p0.x
    const uy = p1.y - p0.y
    const vx = p2.x - p0.x
    const vy = p2.y - p0.y
    const normalZ = ux * vy - uy * vx
    
    if (normalZ < 0) return
    
    ctx.beginPath()
    ctx.moveTo(transformed[face[0]].x, transformed[face[0]].y)
    for (let i = 1; i < face.length; i++) {
      ctx.lineTo(transformed[face[i]].x, transformed[face[i]].y)
    }
    ctx.closePath()
    
    const grad = ctx.createLinearGradient(cx - scale, cy - scale, cx + scale, cy + scale)
    if (style === 'bronze') {
      grad.addColorStop(0, '#cd7f32')
      grad.addColorStop(0.5, '#e5a65d')
      grad.addColorStop(1, '#a05c1b')
    } else if (style === 'silver') {
      grad.addColorStop(0, '#b8b8b8')
      grad.addColorStop(0.5, '#f5f5f5')
      grad.addColorStop(1, '#7a7a7a')
    } else if (style === 'gold') {
      grad.addColorStop(0, '#ffd700')
      grad.addColorStop(0.5, '#fffae6')
      grad.addColorStop(1, '#cca300')
    } else if (style === 'diamond') {
      grad.addColorStop(0, '#06b6d4')
      grad.addColorStop(0.5, '#e0f2fe')
      grad.addColorStop(1, '#0369a1')
    } else {
      grad.addColorStop(0, '#ec4899')
      grad.addColorStop(0.5, '#e0e7ff')
      grad.addColorStop(1, '#6366f1')
    }
    
    ctx.fillStyle = grad
    ctx.fill()
    
    ctx.strokeStyle = isDark ? 'rgba(255, 255, 255, 0.25)' : 'rgba(15, 23, 42, 0.12)'
    ctx.lineWidth = 1.2
    ctx.stroke()
  })
}

const getRankStyle = (index: number) => {
  const styles = ['bronze', 'silver', 'gold', 'diamond', 'king']
  return styles[index % styles.length]
}

const runRankAnimation = () => {
  const loop = () => {
    canvasRefs.value.forEach((canvas, idx) => {
      if (!canvas) return
      const ctx = canvas.getContext('2d')
      if (!ctx) return
      
      if (!rotationAngles.value[idx]) {
        rotationAngles.value[idx] = {
          rx: Math.random() * Math.PI,
          ry: Math.random() * Math.PI,
          rz: Math.random() * Math.PI
        }
      }
      
      const rot = rotationAngles.value[idx]
      rot.rx += 0.008
      rot.ry += 0.012
      rot.rz += 0.005
      
      const style = getRankStyle(idx)
      
      let vertices = cubeVertices
      let faces = cubeFaces
      
      if (style === 'bronze') {
        vertices = cubeVertices
        faces = cubeFaces
      } else if (style === 'silver' || style === 'gold') {
        vertices = octaVertices
        faces = octaFaces
      } else {
        vertices = diamondVertices
        faces = diamondFaces
      }
      
      // Handle HiDPI scaling
      const width = canvas.width
      const height = canvas.height
      
      drawShape(ctx, width, height, vertices, faces, rot.rx, rot.ry, rot.rz, style)
    })
    rankAnimFrameId = requestAnimationFrame(loop)
  }
  rankAnimFrameId = requestAnimationFrame(loop)
}

onMounted(async () => {
  user.value = await getMe()
  await fetchRanks()
  
  // Set scaling
  setTimeout(() => {
    canvasRefs.value.forEach(canvas => {
      if (!canvas) return
      canvas.width = 100 * window.devicePixelRatio
      canvas.height = 100 * window.devicePixelRatio
      canvas.style.width = '100px'
      canvas.style.height = '100px'
    })
    runRankAnimation()
  }, 100)
})

import { onUnmounted } from 'vue'
onUnmounted(() => {
  cancelAnimationFrame(rankAnimFrameId)
})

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

const getRankIcon = (index: number) => {
  const icons = ['🥉', '🥈', '🥇', '💎', '👑']
  return icons[index % icons.length]
}
</script>

<template>
  <div class="space-y-6 animate-fade-in-up">
    <!-- Header -->
    <div class="bg-gradient-to-r from-blue-600 via-indigo-600 to-purple-600 rounded-2xl p-8 text-white shadow-lg relative overflow-hidden">
      <div class="relative z-10">
        <h2 class="text-3xl font-black mb-2 drop-shadow-md">Cấp Bậc VIP</h2>
        <p class="text-blue-100 max-w-xl text-sm font-medium">Nạp càng nhiều, cấp bậc càng cao, giảm giá càng sâu. Khám phá đặc quyền dành riêng cho bạn.</p>
      </div>
      <!-- Decorative -->
      <svg class="absolute -bottom-10 -right-10 w-64 h-64 text-white/10 rotate-12" fill="currentColor" viewBox="0 0 24 24"><path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"></path></svg>
      <div class="absolute inset-0 bg-[url('https://www.transparenttextures.com/patterns/cubes.png')] opacity-10"></div>
    </div>

    <!-- User Progress VIP Card -->
    <div class="bg-gradient-to-br from-slate-900 to-slate-800 dark:from-slate-800 dark:to-slate-900 rounded-2xl border border-slate-700 p-6 flex flex-col justify-center relative overflow-hidden shadow-lg vip-glow-card relative z-10">
      <div class="absolute top-0 right-0 w-32 h-32 bg-blue-500/10 rounded-full blur-2xl"></div>
      <div class="absolute bottom-0 left-0 w-24 h-24 bg-purple-500/10 rounded-full blur-2xl"></div>
      
      <div class="flex flex-col md:flex-row items-center gap-6 relative z-10">
        <div class="w-20 h-20 rounded-[20px] bg-gradient-to-br from-amber-400 to-orange-500 flex items-center justify-center text-white text-3xl font-bold shadow-lg animate-float">
          <svg class="w-10 h-10" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4M7.835 4.697a3.42 3.42 0 001.946-.806 3.42 3.42 0 014.438 0 3.42 3.42 0 001.946.806 3.42 3.42 0 013.138 3.138 3.42 3.42 0 00.806 1.946 3.42 3.42 0 010 4.438 3.42 3.42 0 00-.806 1.946 3.42 3.42 0 01-3.138 3.138 3.42 3.42 0 00-1.946.806 3.42 3.42 0 01-4.438 0 3.42 3.42 0 00-1.946-.806 3.42 3.42 0 01-3.138-3.138 3.42 3.42 0 00-.806-1.946 3.42 3.42 0 010-4.438 3.42 3.42 0 00.806-1.946 3.42 3.42 0 013.138-3.138z"></path></svg>
        </div>
        <div class="flex-1 text-center md:text-left w-full md:w-auto">
          <div class="text-[11px] uppercase tracking-widest text-slate-400 font-bold mb-1">Cấp bậc hiện tại</div>
          <div class="text-3xl font-black text-transparent bg-clip-text bg-gradient-to-r from-amber-200 to-yellow-500 drop-shadow-sm mb-4 md:mb-0">{{ user?.rank || 'Thành Viên' }}</div>
        </div>
        
        <div class="flex-1 w-full mt-4 md:mt-0">
          <div class="flex justify-between items-end mb-2">
            <div>
              <div class="text-[11px] uppercase tracking-widest text-slate-400 font-bold mb-0.5">Đã Nạp</div>
              <div class="text-xl font-bold text-white">{{ Number(user?.totalDeposit || 0).toLocaleString() }}đ</div>
            </div>
            <div class="text-right">
              <span v-if="nextRank" class="text-sm font-medium text-slate-300">Cần nạp thêm: <span class="text-white font-bold">{{ Number(nextRank.minDeposit - (user?.totalDeposit || 0)).toLocaleString() }}đ</span></span>
              <span v-else class="text-sm font-bold text-amber-400">Đã đạt MAX VIP</span>
            </div>
          </div>
          
          <div class="w-full h-3 bg-slate-700/50 rounded-full relative shadow-inner border border-slate-600/50">
            <div class="h-full bg-gradient-to-r from-amber-400 via-orange-500 to-red-500 rounded-full relative transition-all duration-1000 ease-out" :style="{width: progressPercent + '%'}">
              <div class="absolute inset-0 bg-[url('https://www.transparenttextures.com/patterns/cubes.png')] opacity-20 rounded-full"></div>
              <!-- Pulsating glow bead -->
              <div v-if="progressPercent > 0" class="absolute right-0 top-1/2 -translate-y-1/2 w-4 h-4 rounded-full bg-amber-400 bead-glow-dot -mr-2 z-20"></div>
            </div>
          </div>
          
          <div class="text-right mt-2 text-[11px] uppercase tracking-wide text-slate-400 font-bold" v-if="nextRank">
            Mốc tiếp theo: <span class="text-amber-400">{{ nextRank.name }}</span> ({{ Number(nextRank.minDeposit).toLocaleString() }}đ)
          </div>
        </div>
      </div>
    </div>

    <!-- Ranks List -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
      <div v-for="(rank, idx) in sortedRanks" :key="rank.id" 
           class="bg-white/60 dark:bg-slate-800/60 backdrop-blur-md rounded-2xl border border-white/40 dark:border-white/10 p-6 flex flex-col items-center text-center transition-all duration-300 relative overflow-hidden group metallic-gold"
           :class="user?.rank === rank.name ? 'shadow-lg border-blue-500 shadow-blue-500/20 dark:border-blue-400 dark:shadow-blue-500/10 scale-[1.02]' : 'hover:-translate-y-1 hover:shadow-md hover:border-blue-400 dark:hover:border-blue-500/30'">
        
        <!-- Current rank badge -->
        <div v-if="user?.rank === rank.name" class="absolute top-3 right-3 bg-gradient-to-r from-blue-500 to-indigo-500 text-white text-[10px] uppercase tracking-wider font-bold px-2 py-1 rounded-lg shadow-sm">Bạn ở đây</div>
        
        <!-- Icon/Badge 3D Gem Canvas -->
        <div class="w-24 h-24 flex items-center justify-center mb-3 relative group-hover:scale-110 transition-transform duration-300">
          <canvas :ref="el => { if (el) canvasRefs[idx] = el as HTMLCanvasElement }" class="w-[100px] h-[100px]"></canvas>
          <div class="absolute inset-0 flex items-center justify-center text-xl pointer-events-none opacity-40 select-none">
            {{ getRankIcon(idx) }}
          </div>
        </div>
        
        <h3 class="text-lg font-black text-slate-800 dark:text-white mb-2">{{ rank.name }}</h3>
        
        <div class="space-y-3 w-full mt-4 bg-slate-50/50 dark:bg-slate-900/30 p-3 rounded-xl border border-slate-100/50 dark:border-slate-700/30">
          <div class="flex justify-between items-center text-[13px]">
            <span class="text-slate-500 dark:text-slate-400 font-medium">Mốc nạp tối thiểu</span>
            <span class="font-black text-slate-800 dark:text-slate-200">{{ Number(rank.minDeposit).toLocaleString() }}đ</span>
          </div>
          <div class="w-full h-px bg-slate-200/50 dark:bg-slate-700/50"></div>
          <div class="flex justify-between items-center text-[13px]">
            <span class="text-slate-500 dark:text-slate-400 font-medium">Giảm giá dịch vụ</span>
            <span class="font-black text-emerald-600 dark:text-emerald-400 bg-emerald-100 dark:bg-emerald-900/30 px-2 py-0.5 rounded text-xs">{{ rank.discountPercent }}%</span>
          </div>
        </div>
        
      </div>
    </div>
  </div>
</template>
