<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import Swal from 'sweetalert2'
import { useTools } from '../composables/useTools'

const { tools, myKeys, loading, fetchTools, fetchMyKeys } = useTools()
const activeTab = ref<'shop' | 'my-keys'>('shop')

const filterToolId = ref<string>('')
const sortTime = ref<'desc' | 'asc' | 'exp_asc'>('desc')

const filteredAndSortedKeys = computed(() => {
  let result = [...myKeys.value]
  
  if (filterToolId.value) {
    result = result.filter(k => k.tool?.id.toString() === filterToolId.value)
  }
  
  result.sort((a: any, b: any) => {
    if (sortTime.value === 'desc') {
      // sort by id desc if createdAt is missing, or compare createdAt
      const timeA = a.createdAt ? new Date(a.createdAt).getTime() : a.id
      const timeB = b.createdAt ? new Date(b.createdAt).getTime() : b.id
      return timeB - timeA
    } else if (sortTime.value === 'asc') {
      const timeA = a.createdAt ? new Date(a.createdAt).getTime() : a.id
      const timeB = b.createdAt ? new Date(b.createdAt).getTime() : b.id
      return timeA - timeB
    } else if (sortTime.value === 'exp_asc') {
      const timeA = a.expiresAt ? new Date(a.expiresAt).getTime() : 0
      const timeB = b.expiresAt ? new Date(b.expiresAt).getTime() : 0
      return timeA - timeB
    }
    return 0
  })
  
  return result
})

onMounted(() => {
  fetchTools()
})

const switchTab = (tab: 'shop' | 'my-keys') => {
  activeTab.value = tab
  if (tab === 'shop') fetchTools()
  else fetchMyKeys()
}

const copyToClipboard = async (text: string) => {
  try {
    await navigator.clipboard.writeText(text)
    Swal.fire({
      toast: true,
      position: 'top-end',
      icon: 'success',
      title: 'Đã sao chép Key',
      showConfirmButton: false,
      timer: 2000,
      timerProgressBar: true
    })
  } catch (err) {
    console.error('Failed to copy', err)
  }
}

const formatDate = (dateStr: string | undefined) => {
  if (!dateStr) return '-'
  const d = new Date(dateStr)
  return d.toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' }) + ' ' + d.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' })
}

// --- CLIENT SIMULATOR STATE ---
const showSimulator = ref(false)
const selectedKeyForSimulation = ref<any>(null)
const simulationVersion = ref('1.0.0')
const simulationHwid = ref('')
const simulationLogs = ref<string[]>([])
const simulationResult = ref<any>(null)
const runningSimulation = ref(false)
const simulatedRegisteredHwids = ref<string[]>([])

const generateRandomHwid = () => {
  const randomHex = () => Math.floor((1 + Math.random()) * 0x10000).toString(16).substring(1).toUpperCase()
  return `HWID-${randomHex()}-${randomHex()}-${randomHex()}-${randomHex()}`
}

const regenerateHwid = () => {
  simulationHwid.value = generateRandomHwid()
  addLog(`New hardware ID generated: ${simulationHwid.value}`)
}

const openSimulator = (keyObj: any) => {
  selectedKeyForSimulation.value = keyObj
  simulationVersion.value = '1.0.0'
  simulationHwid.value = generateRandomHwid()
  simulationLogs.value = []
  simulationResult.value = null
  simulatedRegisteredHwids.value = []
  showSimulator.value = true
  addLog('Client tool initialized successfully.')
  addLog(`Device HWID generated: ${simulationHwid.value}`)
  addLog('Ready to simulate request to backend (DB is protected, will not consume key limits).')
}

const addLog = (msg: string) => {
  const time = new Date().toLocaleTimeString('vi-VN', { hour12: false })
  simulationLogs.value.push(`[${time}] ${msg}`)
}

const calculateSignature = async (key: string, hwid: string, timestamp: string) => {
  const secret = "YOUR_SUPER_SECRET_HMAC_KEY_HERE"
  const payloadStr = key + hwid + timestamp
  
  const encoder = new TextEncoder()
  const keyData = encoder.encode(secret)
  const msgData = encoder.encode(payloadStr)
  
  const cryptoKey = await window.crypto.subtle.importKey(
    "raw",
    keyData,
    { name: "HMAC", hash: { name: "SHA-256" } },
    false,
    ["sign"]
  )
  
  const signatureBuffer = await window.crypto.subtle.sign(
    "HMAC",
    cryptoKey,
    msgData
  )
  
  return Array.from(new Uint8Array(signatureBuffer))
    .map(b => b.toString(16).padStart(2, "0"))
    .join("")
}

const runSimulation = async () => {
  if (!selectedKeyForSimulation.value) return
  runningSimulation.value = true
  simulationResult.value = null
  
  const keyStr = selectedKeyForSimulation.value.keyString
  const hwid = simulationHwid.value
  const timestamp = String(Date.now())
  
  addLog(`Starting key verification...`)
  addLog(`Key string: ${keyStr}`)
  addLog(`Hwid: ${hwid}`)
  addLog(`Client Version: ${simulationVersion.value}`)
  addLog(`Simulated registered machines in current session: [${simulatedRegisteredHwids.value.join(', ')}]`)
  
  try {
    addLog('Calculating HMAC signature...')
    const signature = await calculateSignature(keyStr, hwid, timestamp)
    addLog(`Signature: ${signature}`)
    
    addLog('Sending signature, version, and simulation payloads to verify-key endpoint...')
    const resolvedBaseUrl = import.meta.env.VITE_API_URL || `${window.location.origin.replace(':5174', ':8080')}/api`
    
    const response = await fetch(`${resolvedBaseUrl}/client/tool/verify-key`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        key: keyStr,
        hwid: hwid,
        timestamp: timestamp,
        signature: signature,
        version: simulationVersion.value,
        isSimulation: true,
        simulatedHwids: simulatedRegisteredHwids.value
      })
    })
    
    const data = await response.json()
    addLog(`Server responded with HTTP status ${response.status}`)
    simulationResult.value = {
      status: response.status,
      data: data
    }
    
    if (response.ok && data.success) {
      addLog('Result: Key is valid!')
      // Success: locally register this HWID for the session
      if (!simulatedRegisteredHwids.value.includes(hwid)) {
        simulatedRegisteredHwids.value.push(hwid)
        addLog(`Registered HWID locally: ${hwid} (Total simulated: ${simulatedRegisteredHwids.value.length})`)
      }
      
      if (data.hasUpdate) {
        addLog(`🔔 [UPDATE]: Version v${data.latestVersion} is available!`)
        addLog(`Notification: "${data.updateMessage || 'Không có ghi chú'}"`)
        addLog(`Download link: ${data.downloadUrl || 'Không có link'}`)
      } else {
        addLog('Result: Client is running the latest version.')
      }
    } else {
      addLog(`❌ Error: ${data.error || 'Xác thực không thành công'}`)
    }
  } catch (err: any) {
    addLog(`❌ Error: ${err.message}`)
    simulationResult.value = {
      status: 500,
      data: { error: err.message }
    }
  } finally {
    runningSimulation.value = false
  }
}
</script>

<template>
  <div class="space-y-8 relative pb-20 overflow-hidden">
    <!-- Ambient Background Effects -->
    <div class="absolute top-0 left-1/4 w-96 h-96 bg-indigo-500/5 dark:bg-indigo-500/10 rounded-full mix-blend-screen filter blur-[100px] pointer-events-none animate-float-orb"></div>
    <div class="absolute bottom-0 right-1/4 w-96 h-96 bg-fuchsia-500/5 dark:bg-fuchsia-500/10 rounded-full mix-blend-screen filter blur-[100px] pointer-events-none animate-float-orb-reverse"></div>

    <div class="flex flex-col md:flex-row justify-between items-start md:items-end gap-6 relative z-10">
      <div>
        <h1 class="text-3xl md:text-4xl font-extrabold text-slate-800 dark:text-white tracking-tight">
          Software & Tools
        </h1>
        <p class="text-slate-500 dark:text-slate-400 mt-2 text-sm md:text-base font-medium">Mua bản quyền phần mềm hỗ trợ Auto SMM Panel</p>
      </div>

      <!-- TABS -->
      <div class="w-full md:w-auto flex p-1 bg-slate-100 dark:bg-slate-900/60 border border-slate-200/60 dark:border-slate-800 rounded-2xl shadow-sm">
        <button 
          @click="switchTab('shop')"
          :class="activeTab === 'shop' ? 'bg-white dark:bg-slate-800 text-blue-600 dark:text-white shadow-sm' : 'text-slate-500 dark:text-slate-400 hover:text-slate-800 dark:hover:text-slate-200'"
          class="flex-1 md:flex-none px-6 py-2.5 rounded-xl font-bold text-sm transition-all duration-300"
        >
          <span class="flex items-center justify-center gap-2">
            <svg class="w-4.5 h-4.5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z"></path></svg> Cửa Hàng
          </span>
        </button>
        <button 
          @click="switchTab('my-keys')"
          :class="activeTab === 'my-keys' ? 'bg-white dark:bg-slate-800 text-blue-600 dark:text-white shadow-sm' : 'text-slate-500 dark:text-slate-400 hover:text-slate-800 dark:hover:text-slate-200'"
          class="flex-1 md:flex-none px-6 py-2.5 rounded-xl font-bold text-sm transition-all duration-300"
        >
          <span class="flex items-center justify-center gap-2">
            <svg class="w-4.5 h-4.5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 7a2 2 0 012 2m4 0a6 6 0 01-7.743 5.743L11 17H9v2H7v2H4a1 1 0 01-1-1v-2.586a1 1 0 01.293-.707l5.964-5.964A6 6 0 1121 9z"></path></svg> Key Của Tôi
          </span>
        </button>
      </div>
    </div>

    <!-- SHOP TAB -->
    <transition name="fade" mode="out-in">
      <div v-if="activeTab === 'shop'" class="relative z-10" key="shop">
        <div v-if="loading" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6 md:gap-8">
          <div v-for="i in 3" :key="i" class="bg-white/80 dark:bg-slate-900/60 border border-slate-200 dark:border-slate-800 rounded-2xl p-5 flex flex-col justify-between">
            <div class="w-full aspect-[16/10] skeleton-shimmer rounded-xl mb-4"></div>
            <div class="space-y-3 mb-6">
              <div class="h-5 w-2/3 skeleton-shimmer rounded-md"></div>
              <div class="h-3 w-full skeleton-shimmer rounded-sm"></div>
              <div class="h-3 w-4/5 skeleton-shimmer rounded-sm"></div>
            </div>
            <div class="pt-4 border-t border-slate-100 dark:border-slate-800 flex justify-between items-center">
              <div class="h-6 w-20 skeleton-shimmer rounded-md"></div>
              <div class="h-8 w-24 skeleton-shimmer rounded-xl"></div>
            </div>
          </div>
        </div>
        
        <div v-else-if="tools.length === 0" class="bg-white/85 dark:bg-slate-900/40 backdrop-blur-md border border-slate-200 dark:border-slate-800 rounded-2xl p-12 text-center shadow-sm">
          <svg class="w-16 h-16 mx-auto text-slate-400 dark:text-slate-600 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4"></path></svg>
          <h3 class="text-lg font-bold text-slate-800 dark:text-white mb-2">Chưa có phần mềm nào được mở bán</h3>
          <p class="text-slate-500 dark:text-slate-400 text-sm">Vui lòng quay lại sau, chúng tôi đang cập nhật thêm các công cụ mới.</p>
        </div>
        
        <div v-else class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6 md:gap-8">
          <!-- Tool Card -->
          <div v-for="t in tools" :key="t.id" v-tilt="{max: 12, scale: 1.02, glare: true, maxGlare: 0.2}" class="group bg-white/80 dark:bg-slate-900/60 backdrop-blur-md border border-slate-200 dark:border-slate-800 rounded-2xl p-5 hover:shadow-xl hover:border-blue-500/50 dark:hover:border-indigo-500/50 transition-all duration-300 flex flex-col justify-between relative overflow-hidden">
            <!-- Product Image / Banner -->
            <div class="relative w-full aspect-[16/10] bg-slate-100 dark:bg-slate-950 rounded-xl overflow-hidden border border-slate-200/50 dark:border-slate-800 mb-4 flex items-center justify-center shrink-0">
              <img v-if="t.imageUrl" :src="t.imageUrl" :alt="t.name" class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500" />
              <div v-else class="w-full h-full bg-gradient-to-br from-blue-500/10 to-indigo-500/15 dark:from-blue-500/5 dark:to-indigo-500/10 flex items-center justify-center relative">
                <div class="absolute inset-0 opacity-10 bg-[radial-gradient(#8b5cf6_1px,transparent_1px)] [background-size:16px_16px]"></div>
                <!-- Dynamic Emoji based on name fallback -->
                <div v-if="t.name" class="w-14 h-14 rounded-2xl bg-white/80 dark:bg-slate-900 border border-slate-200 dark:border-slate-800 flex items-center justify-center text-3xl shadow-sm group-hover:scale-110 transition-transform duration-300">
                  <span v-if="t.name.toLowerCase().includes('facebook')">📘</span>
                  <span v-else-if="t.name.toLowerCase().includes('tiktok')">🎵</span>
                  <span v-else-if="t.name.toLowerCase().includes('instagram')">📸</span>
                  <span v-else-if="t.name.toLowerCase().includes('youtube')">▶️</span>
                  <span v-else>🚀</span>
                </div>
              </div>

              <!-- Active Status Badge Overlay -->
              <div class="absolute top-3 right-3 px-2.5 py-0.5 bg-emerald-500/10 dark:bg-emerald-500/20 backdrop-blur-md border border-emerald-500/30 text-emerald-600 dark:text-emerald-400 text-[10px] font-bold rounded-full uppercase tracking-wider flex items-center gap-1.5">
                <span class="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-pulse"></span> Hoạt Động
              </div>
            </div>

            <!-- Card Body Info -->
            <div class="flex-grow flex flex-col justify-between mb-4">
              <div>
                <h3 class="text-lg font-black text-slate-800 dark:text-white group-hover:text-blue-600 dark:group-hover:text-indigo-400 transition-colors leading-tight">{{ t.name }}</h3>
                <p class="text-slate-500 dark:text-slate-400 text-xs md:text-sm line-clamp-2 leading-relaxed mt-2">{{ t.description }}</p>
              </div>

              <!-- Specs / Attributes -->
              <div class="flex flex-wrap gap-2 mt-4">
                <div class="flex items-center gap-1.5 px-2.5 py-1 bg-slate-100 dark:bg-slate-800/60 rounded-lg text-xs border border-slate-200/40 dark:border-slate-800 text-slate-600 dark:text-slate-300">
                  <span>⏱️</span> 
                  <span class="font-semibold">{{ t.defaultDurationDays }} ngày</span>
                </div>
                <div class="flex items-center gap-1.5 px-2.5 py-1 bg-slate-100 dark:bg-slate-800/60 rounded-lg text-xs border border-slate-200/40 dark:border-slate-800 text-slate-600 dark:text-slate-300">
                  <span>💻</span> 
                  <span class="font-semibold">{{ t.defaultMaxMachines }} thiết bị</span>
                </div>
              </div>
            </div>

            <!-- Action / Checkout Bar -->
            <div class="pt-4 border-t border-slate-100 dark:border-slate-800 flex items-center justify-between gap-4 mt-auto">
              <div>
                <span class="block text-[10px] font-bold text-slate-400 dark:text-slate-500 uppercase tracking-wider mb-0.5">Giá bản quyền</span>
                <div class="flex items-baseline gap-0.5">
                  <span class="text-2xl font-black text-emerald-600 dark:text-emerald-400">
                    {{ Number(t.price).toLocaleString('vi-VN') }}
                  </span>
                  <span class="text-emerald-600 dark:text-emerald-400 font-bold text-sm">đ</span>
                </div>
              </div>
              
              <router-link 
                :to="{ name: 'tool-detail', params: { slug: t.slug || t.id } }" 
                class="px-4 py-2.5 bg-gradient-to-r from-blue-600 to-indigo-600 hover:from-blue-500 hover:to-indigo-500 text-white rounded-xl text-xs font-bold shadow-md shadow-blue-500/10 hover:shadow-lg transition-all flex items-center gap-1.5 hover:scale-[1.03]"
              >
                Chi tiết
                <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M9 5l7 7-7 7"></path></svg>
              </router-link>
            </div>
          </div>
        </div>
        
      </div>
    </transition>

    <!-- MY KEYS TAB -->
    <transition name="fade" mode="out-in">
      <div v-if="activeTab === 'my-keys'" class="relative z-10" key="my-keys">
        <div class="bg-white/80 dark:bg-slate-900/60 backdrop-blur-md border border-slate-200 dark:border-slate-800 rounded-2xl overflow-hidden shadow-md">
          <div class="p-5 border-b border-slate-100 dark:border-slate-800 bg-slate-50/50 dark:bg-slate-800/10 flex flex-col md:flex-row items-start md:items-center justify-between gap-4">
            <h3 class="text-base font-bold text-slate-800 dark:text-white flex items-center gap-2">
              <svg class="w-5 h-5 text-indigo-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 7a2 2 0 012 2m4 0a6 6 0 01-7.743 5.743L11 17H9v2H7v2H4a1 1 0 01-1-1v-2.586a1 1 0 01.293-.707l5.964-5.964A6 6 0 1121 9z"></path></svg>
              Danh Sách Mã Bản Quyền
            </h3>
            <div class="flex flex-wrap items-center gap-3 w-full md:w-auto">
              <select v-model="filterToolId" class="flex-1 md:flex-none px-3 py-2 bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-700 rounded-xl text-sm font-medium text-slate-600 dark:text-slate-300 focus:outline-none focus:ring-2 focus:ring-indigo-500/50">
                <option value="">Tất cả phần mềm</option>
                <option v-for="t in tools" :key="t.id" :value="t.id.toString()">{{ t.name }}</option>
              </select>
              
              <select v-model="sortTime" class="flex-1 md:flex-none px-3 py-2 bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-700 rounded-xl text-sm font-medium text-slate-600 dark:text-slate-300 focus:outline-none focus:ring-2 focus:ring-indigo-500/50">
                <option value="desc">Mới nhất</option>
                <option value="asc">Cũ nhất</option>
                <option value="exp_asc">Sắp hết hạn</option>
              </select>

              <button @click="fetchMyKeys" class="p-2 bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-700 hover:bg-slate-100 dark:hover:bg-slate-800 rounded-xl transition-colors text-slate-500 dark:text-slate-400 shrink-0" title="Làm mới">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" :class="{'animate-spin': loading}"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path></svg>
              </button>
            </div>
          </div>

          <div class="p-5">
            <div v-if="loading" class="py-12 flex justify-center">
              <div class="animate-spin rounded-full h-8 w-8 border-t-2 border-b-2 border-indigo-500"></div>
            </div>
            <div v-else-if="myKeys.length === 0" class="py-16 text-center text-slate-500 dark:text-slate-400">
              <p class="text-base">Bạn chưa sở hữu Key bản quyền nào.</p>
              <button @click="switchTab('shop')" class="mt-4 text-indigo-500 hover:text-indigo-400 font-bold underline underline-offset-4">Đến cửa hàng ngay</button>
            </div>
            
            <div v-else class="grid grid-cols-1 xl:grid-cols-2 gap-6">
              <div v-if="filteredAndSortedKeys.length === 0" class="col-span-1 xl:col-span-2 py-10 text-center text-slate-500">
                Không tìm thấy key nào phù hợp với bộ lọc.
              </div>
              <div v-for="k in filteredAndSortedKeys" :key="k.id" class="bg-slate-50/50 dark:bg-slate-950/20 border border-slate-200/60 dark:border-slate-800/80 rounded-2xl p-5 relative overflow-hidden group hover:border-slate-300 dark:hover:border-slate-700 transition-colors flex flex-col justify-between">
                
                <!-- Card Header -->
                <div class="flex justify-between items-start gap-4 mb-4">
                  <div>
                    <h4 class="text-lg font-black text-slate-800 dark:text-white leading-tight">{{ k.tool ? k.tool.name : 'Unknown Tool' }}</h4>
                    <p class="text-xs text-slate-500 dark:text-slate-400 mt-1">Hỗ trợ tối đa: <span class="text-slate-800 dark:text-white font-bold">{{ k.maxMachines }}</span> thiết bị</p>
                  </div>
                  
                  <div class="shrink-0">
                    <span v-if="k.expiresAt && new Date(k.expiresAt) < new Date()" class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-bold bg-rose-500/10 text-rose-500 border border-rose-500/20">
                      Hết Hạn
                    </span>
                    <span v-else class="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-xs font-bold bg-emerald-500/10 text-emerald-600 dark:text-emerald-400 border border-emerald-500/20">
                      <span class="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-pulse"></span> Hoạt Động
                    </span>
                  </div>
                </div>

                <!-- Download Link Box -->
                <div class="mb-4 p-3 rounded-xl border border-emerald-500/20 dark:border-emerald-500/10 bg-emerald-50/40 dark:bg-emerald-950/10 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-3">
                  <div class="flex items-center gap-2.5">
                    <div class="w-8 h-8 bg-emerald-100 dark:bg-emerald-950 text-emerald-600 dark:text-emerald-400 rounded-lg flex items-center justify-center shrink-0">
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4"></path></svg>
                    </div>
                    <div>
                      <div class="text-xs font-bold text-emerald-700 dark:text-emerald-400">File Cài Đặt (App)</div>
                      <div class="text-[10px] text-slate-400 dark:text-slate-500">Tải bản cài đặt phần mềm mới nhất</div>
                    </div>
                  </div>
                  <a v-if="k.tool && k.tool.downloadUrl" :href="k.tool.downloadUrl" target="_blank" class="w-full sm:w-auto px-4 py-2 bg-emerald-500 hover:bg-emerald-400 text-white rounded-lg text-xs font-bold shadow-md shadow-emerald-500/10 flex items-center justify-center gap-1.5 shrink-0">
                    Tải Xuống Ngay
                  </a>
                  <button v-else disabled class="w-full sm:w-auto px-4 py-2 bg-slate-100 dark:bg-slate-900 text-slate-400 dark:text-slate-600 border border-slate-200/50 dark:border-slate-800 rounded-lg text-xs font-bold flex items-center justify-center gap-1.5 shrink-0 cursor-not-allowed">
                    Chưa cập nhật link
                  </button>
                </div>

                <!-- License Key block -->
                <div class="mb-4">
                  <label class="block text-[10px] font-bold text-slate-400 dark:text-slate-500 uppercase tracking-wider mb-1.5">Mã Kích Hoạt (License Key)</label>
                  <div class="flex flex-col sm:flex-row gap-2">
                    <code class="flex-1 block w-full px-3 py-2 bg-slate-100 dark:bg-slate-950 text-slate-700 dark:text-indigo-300 font-mono text-xs md:text-sm rounded-xl border border-slate-200 dark:border-slate-800/80 overflow-x-auto break-all select-all whitespace-pre-wrap">{{ k.keyString }}</code>
                    <button @click="copyToClipboard(k.keyString)" class="h-10 px-4 bg-indigo-600 hover:bg-indigo-500 text-white rounded-xl text-xs font-bold transition-all shadow-md shadow-indigo-500/10 flex items-center justify-center gap-1 shrink-0">
                      Copy
                    </button>
                  </div>
                </div>

                <!-- Footer Info -->
                <div class="flex items-center justify-between pt-3 border-t border-slate-100 dark:border-slate-800 mt-2">
                  <div>
                    <span class="block text-[10px] text-slate-400 dark:text-slate-500 uppercase font-semibold">Hết hạn lúc</span>
                    <span class="text-xs font-semibold text-slate-600 dark:text-slate-300">{{ formatDate(k.expiresAt) }}</span>
                  </div>
                  <button @click="openSimulator(k)" class="px-3.5 py-1.5 bg-blue-50 dark:bg-blue-500/10 hover:bg-blue-100 dark:hover:bg-blue-500/20 text-blue-600 dark:text-blue-400 border border-blue-200/50 dark:border-blue-500/20 rounded-xl text-xs font-bold transition-all flex items-center gap-1.5 hover:scale-[1.02]">
                    ⚡ Giả Lập Client
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </transition>

    <!-- CLIENT TOOL SIMULATOR MODAL -->
    <div v-if="showSimulator" class="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/60 backdrop-blur-sm p-4">
      <div class="bg-slate-950 text-slate-100 border border-slate-800 rounded-2xl w-full max-w-2xl shadow-2xl flex flex-col overflow-hidden font-sans">
        <!-- Titlebar -->
        <div class="flex items-center justify-between bg-slate-900 border-b border-slate-800 px-4 py-3 shrink-0">
          <div class="flex gap-2">
            <span class="w-3 h-3 rounded-full bg-rose-500"></span>
            <span class="w-3 h-3 rounded-full bg-amber-500"></span>
            <span class="w-3 h-3 rounded-full bg-emerald-500"></span>
          </div>
          <div class="text-xs font-bold text-slate-400 tracking-wide select-none">
            {{ selectedKeyForSimulation?.tool?.name || 'Tool' }} - Client Simulator
          </div>
          <button @click="showSimulator = false" class="text-slate-500 hover:text-slate-200 transition-colors text-sm font-bold">
            ✕
          </button>
        </div>

        <!-- Body -->
        <div class="p-6 overflow-y-auto space-y-6">
          
          <!-- SIMULATED APP INTERFACE (Matches the user's activation UI screenshot) -->
          <div class="bg-[#0b1329] border border-slate-800 rounded-2xl p-6 text-center space-y-6 shadow-inner relative overflow-hidden">
            <!-- Background glow -->
            <div class="absolute -top-10 left-1/2 -translate-x-1/2 w-40 h-40 bg-indigo-500/10 rounded-full blur-2xl pointer-events-none"></div>
            
            <!-- App Header -->
            <div class="space-y-2 relative z-10">
              <h4 class="text-xl font-extrabold text-white flex items-center justify-center gap-2">
                <span class="text-blue-400">💎</span> {{ selectedKeyForSimulation?.tool?.name || 'VNUA Register Pro' }}
              </h4>
              <p class="text-[11px] text-slate-400 font-medium">
                <span class="text-rose-500">❤️</span> Vui lòng nhập mã kích hoạt để sử dụng phần mềm. Yêu cầu có kết nối Internet.
              </p>
            </div>

            <!-- Key Input Section -->
            <div class="space-y-2 text-left relative z-10">
              <label class="block text-[11px] font-extrabold text-slate-400 uppercase tracking-wider flex items-center gap-1.5">
                <span>🔑</span> MÃ KÍCH HOẠT (KEY):
              </label>
              <input 
                :value="selectedKeyForSimulation?.keyString"
                disabled
                type="text" 
                class="w-full bg-[#121b33] border border-slate-800 rounded-xl px-4 py-3 text-sm font-mono text-white text-center font-bold tracking-wider opacity-90 select-all"
              />
            </div>

            <!-- HWID & Version settings (Simulated Client Environment inputs) -->
            <div class="grid grid-cols-2 gap-4 text-left bg-[#0e172e] p-4 rounded-xl border border-slate-800/60 relative z-10">
              <div>
                <label class="block text-[10px] font-bold text-slate-400 uppercase tracking-wider mb-1.5 flex items-center justify-between">
                  <span>Mã Máy (HWID)</span>
                  <button @click="regenerateHwid" class="text-indigo-400 hover:text-indigo-300 font-bold transition-colors" title="Đổi mã máy ngẫu nhiên">
                    🔄 Ngẫu nhiên
                  </button>
                </label>
                <input 
                  v-model="simulationHwid" 
                  type="text" 
                  class="w-full bg-[#070d1d] border border-slate-800 rounded-lg px-2.5 py-1.5 text-xs text-indigo-300 font-mono focus:outline-none focus:border-indigo-500"
                />
              </div>
              <div>
                <label class="block text-[10px] font-bold text-slate-400 uppercase tracking-wider mb-1.5">Phiên Bản Chạy</label>
                <input 
                  v-model="simulationVersion" 
                  type="text" 
                  class="w-full bg-[#070d1d] border border-slate-800 rounded-lg px-2.5 py-1.5 text-xs text-slate-300 font-mono focus:outline-none focus:border-indigo-500"
                />
              </div>
            </div>

            <!-- Activation Button -->
            <div class="space-y-4 relative z-10">
              <button 
                @click="runSimulation" 
                :disabled="runningSimulation"
                class="w-full py-3.5 bg-gradient-to-r from-violet-600 to-indigo-600 hover:from-violet-500 hover:to-indigo-500 active:scale-[0.98] text-white rounded-xl text-sm font-extrabold shadow-lg shadow-indigo-600/20 transition-all flex items-center justify-center gap-2 cursor-pointer disabled:opacity-50"
              >
                <svg v-if="runningSimulation" class="animate-spin h-4 w-4 text-white" fill="none" viewBox="0 0 24 24">
                  <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                  <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                </svg>
                <span v-else>🚀 KÍCH HOẠT NGAY</span>
              </button>

              <!-- Simulated Status Message (Matches user screenshot error message block) -->
              <div v-if="simulationResult" class="text-xs font-bold animate-fade-in py-1">
                <!-- Limit Error -->
                <p v-if="simulationResult.data?.error && (simulationResult.data.error.includes('giới hạn') || simulationResult.data.error.includes('máy'))" class="text-rose-500">
                  {{ simulationResult.data.error }}
                </p>
                <!-- Other Error -->
                <p v-else-if="!simulationResult.data?.success" class="text-rose-500">
                  Lỗi: {{ simulationResult.data?.error || 'Xác minh thất bại' }}
                </p>
                <!-- Success Up to date -->
                <p v-else-if="simulationResult.data?.success && !simulationResult.data?.hasUpdate" class="text-emerald-500">
                  ✅ Kích hoạt thành công! Phần mềm đang ở phiên bản mới nhất v{{ simulationVersion }}.
                </p>
                <!-- Success but has Update -->
                <p v-else-if="simulationResult.data?.success && simulationResult.data?.hasUpdate" class="text-amber-500">
                  ⚠️ Kích hoạt thành công! Có bản cập nhật mới v{{ simulationResult.data?.latestVersion }}!
                </p>
              </div>
            </div>
          </div>

          <!-- Logs -->
          <div>
            <label class="block text-xs font-bold text-slate-400 uppercase tracking-wider mb-2">Thông tin kết nối (Developer Logs)</label>
            <div class="bg-black border border-slate-800/80 rounded-xl p-4 h-36 overflow-y-auto font-mono text-xs text-emerald-400 space-y-1 scrollbar-thin scrollbar-thumb-slate-800 select-text">
              <div v-for="(log, idx) in simulationLogs" :key="idx" class="whitespace-pre-wrap leading-relaxed">
                {{ log }}
              </div>
            </div>
          </div>

          <!-- Client Update Alert notice (when update available) -->
          <div v-if="simulationResult?.data?.success && simulationResult.data?.hasUpdate" class="bg-amber-950/40 border border-amber-500/30 rounded-xl p-4 space-y-3">
            <div class="flex items-start gap-2.5">
              <div class="w-8 h-8 rounded-lg bg-amber-500/10 border border-amber-500/20 flex items-center justify-center shrink-0 text-amber-500 text-sm">
                🔔
              </div>
              <div class="space-y-1 text-left">
                <h5 class="text-xs font-bold text-amber-400">Chi tiết bản cập nhật mới (v{{ simulationResult.data?.latestVersion }})</h5>
                <p class="text-[11px] text-amber-300 leading-relaxed">
                  {{ simulationResult.data?.updateMessage || 'Ghi chú cập nhật từ Admin' }}
                </p>
              </div>
            </div>
            <div class="flex justify-end pt-1">
              <a 
                v-if="simulationResult.data?.downloadUrl"
                :href="simulationResult.data?.downloadUrl" 
                target="_blank" 
                class="px-3.5 py-1.5 bg-amber-500 hover:bg-amber-400 text-slate-950 rounded-lg text-xs font-bold transition-all shadow-md shadow-amber-500/10 inline-flex items-center gap-1"
              >
                📥 Tải Bản Mới
              </a>
            </div>
          </div>

        </div>

        <!-- Footer -->
        <div class="bg-slate-900 border-t border-slate-800 px-6 py-3 flex justify-end shrink-0">
          <button @click="showSimulator = false" class="px-4 py-2 bg-slate-800 hover:bg-slate-700 text-white rounded-xl text-xs font-bold transition-all">
            Đóng Trình Giả Lập
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease, transform 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(10px);
}
</style>
