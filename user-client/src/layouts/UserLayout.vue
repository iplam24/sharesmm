<script setup lang="ts">
import { useAuth } from '../composables/useAuth'
import { useSmmApi } from '../composables/useSmmApi'
import { usePublicConfigs } from '../composables/usePublicConfigs'
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import FloatingContact from '../components/FloatingContact.vue'
import PremiumCursor from '../components/PremiumCursor.vue'
// import DynamicIsland from '../components/DynamicIsland.vue'
import ParticlesBackground from '../components/ParticlesBackground.vue'
import ContextMenu from '../components/ContextMenu.vue'
import AnimatedNumber from '../components/AnimatedNumber.vue'
import NotificationBell from '../components/NotificationBell.vue'
import { sound, triggerHaptic } from '../utils/sound'

const { logout, getUsername, getMe } = useAuth()
const { balance, currency, getBalance, getServices, services } = useSmmApi()

const username = ref(getUsername())
const { globalConfigs, fetchConfigs } = usePublicConfigs()
const route = useRoute()
const router = useRouter()

const showPopup = ref(false)
const drawerOpen = ref(false)
const isDarkMode = ref(false)

const expandedNetwork = ref<string>('⭐ DỊCH VỤ YÊU THÍCH')
const favoriteServices = ref<number[]>([])

const pageTitle = computed(() => {
  if (route.name === 'home') return 'Trang Chủ'
  if (route.name === 'new-order') return 'Tạo Đơn Mới'
  if (route.name === 'orders') return 'Lịch Sử Đơn Hàng'
  if (route.name === 'topup') return 'Nạp Tiền'
  if (route.name === 'transactions') return 'Biến Động Số Dư'
  if (route.name === 'api-docs') return 'Tài Liệu API'
  if (route.name === 'profile') return 'Hồ Sơ & Cài Đặt'
  if (route.name === 'premium') return 'Nâng Cấp Premium'
  if (route.name === 'vps-deploy') return 'VPS Deploy'
  return 'User Panel'
})

const closeDrawer = () => {
  drawerOpen.value = false
}

const toggleTheme = () => {
  isDarkMode.value = !isDarkMode.value
  if (isDarkMode.value) {
    document.documentElement.classList.add('dark')
    localStorage.setItem('theme', 'dark')
  } else {
    document.documentElement.classList.remove('dark')
    localStorage.setItem('theme', 'light')
  }
}

const groupedCategories = computed(() => {
  const groups = new Map<string, { image: string, sort: number, categories: Array<{ name: string; sort: number }> }>()
  
  // Luôn hiển thị mục Dịch vụ yêu thích trên cùng
  groups.set('⭐ DỊCH VỤ YÊU THÍCH', { image: '', sort: -999, categories: [{ name: '⭐ Danh sách yêu thích', sort: 0 }] })

  services.value.forEach(service => {
    const parts = service.category.split(' | ')
    const network = parts[0] || 'Khác'
    const catName = service.category
    
    if (!groups.has(network)) {
      groups.set(network, { image: service.networkImage || '', sort: service.networkSort || 0, categories: [] })
    }
    
    const networkData = groups.get(network)!
    if (!networkData.categories.find(c => c.name === catName)) {
      networkData.categories.push({ name: catName, sort: service.categorySort || 0 })
    }
  })

  const result = Array.from(groups.entries()).map(([name, data]) => {
    data.categories.sort((a, b) => a.sort - b.sort)
    return { name, image: data.image, sort: data.sort, categories: data.categories }
  })
  
  result.sort((a, b) => a.sort - b.sort)
  return result
})

const toggleNetwork = (network: string) => {
  expandedNetwork.value = expandedNetwork.value === network ? '' : network
}

const selectCategory = (network: string, category: string) => {
  router.push({ name: 'new-order', query: { network, category } })
  closeDrawer()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const isCategoryActive = (network: string, category: string) => {
  return route.name === 'new-order' && route.query.network === network && route.query.category === category
}



onMounted(async () => {
  const savedTheme = localStorage.getItem('theme')
  if (savedTheme === 'dark' || (!savedTheme && window.matchMedia('(prefers-color-scheme: dark)').matches)) {
    isDarkMode.value = true
    document.documentElement.classList.add('dark')
  }

  await fetchConfigs()
  const me = await getMe()
  if (me?.username) {
    username.value = me.username
  }
  if (me?.favoriteServices) {
    favoriteServices.value = me.favoriteServices
  }
  if (typeof me?.balance === 'number') {
    balance.value = String(me.balance)
  } else {
    await getBalance()
  }
  
  await getServices()
  
  if (globalConfigs.value?.POPUP_CONTENT && !sessionStorage.getItem('popup_seen')) {
    showPopup.value = true
    sessionStorage.setItem('popup_seen', 'true')
  }

  window.addEventListener('favorite-updated', (e: any) => {
    favoriteServices.value = e.detail
  })
})

onUnmounted(() => {
  // cleanup
})
</script>

<template>
  <div class="user-shell min-h-screen flex text-slate-800 dark:text-slate-100 font-sans transition-colors duration-300 bg-transparent">
    <PremiumCursor />
    <!-- <DynamicIsland /> -->
    <ParticlesBackground />
    <ContextMenu />
    
    <!-- Popup Modal -->
    <transition
      enter-active-class="transition-all duration-500 ease-out"
      enter-from-class="opacity-0 scale-95 blur-sm"
      enter-to-class="opacity-100 scale-100 blur-0"
      leave-active-class="transition-all duration-300 ease-in"
      leave-from-class="opacity-100 scale-100 blur-0"
      leave-to-class="opacity-0 scale-95 blur-sm"
    >
      <div v-if="showPopup" class="fixed inset-0 z-[100] flex items-center justify-center p-4 sm:p-6">
        <!-- Backdrop with dynamic blur -->
        <div class="absolute inset-0 bg-[#030712]/60 backdrop-blur-xl" @click="showPopup = false"></div>
        
        <!-- Glowing orb behind modal -->
        <div class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[500px] h-[500px] bg-indigo-500/20 rounded-full blur-[100px] pointer-events-none mix-blend-screen"></div>

        <!-- Modal Content -->
        <div class="w-full max-w-2xl bg-white/90 dark:bg-[#0f172a]/80 backdrop-blur-3xl rounded-[32px] shadow-[0_0_80px_rgba(0,0,0,0.5)] dark:shadow-[0_0_80px_rgba(99,102,241,0.15)] border border-white/50 dark:border-white/10 relative z-10 overflow-hidden ring-1 ring-black/5">
          
          <!-- Decorative top edge light -->
          <div class="absolute top-0 inset-x-0 h-[1px] bg-gradient-to-r from-transparent via-white/80 dark:via-indigo-400/50 to-transparent"></div>

          <!-- Header -->
          <div class="px-8 py-6 flex items-start justify-between relative">
            <div class="absolute top-0 left-0 w-32 h-32 bg-indigo-500/10 rounded-full blur-2xl -translate-x-1/2 -translate-y-1/2"></div>
            <div class="flex gap-4 items-center relative z-10">
              <div class="w-12 h-12 rounded-2xl bg-gradient-to-br from-indigo-500 to-purple-600 flex items-center justify-center shadow-[0_10px_20px_-10px_rgba(99,102,241,0.8)]">
                <svg class="w-6 h-6 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5.882V19.24a1.76 1.76 0 01-3.417.592l-2.147-6.15M18 13a3 3 0 100-6M5.436 13.683A4.001 4.001 0 017 6h1.832c4.1 0 7.625-1.234 9.168-3v14c-1.543-1.766-5.067-3-9.168-3H7a3.988 3.988 0 01-1.564-.317z"></path></svg>
              </div>
              <div>
                <h3 class="text-xl sm:text-2xl font-black text-slate-800 dark:text-white tracking-tight">Thông báo quan trọng</h3>
                <p class="text-sm text-slate-500 dark:text-slate-400 mt-0.5">Cập nhật mới từ hệ thống</p>
              </div>
            </div>
            <button @click="showPopup = false" class="w-10 h-10 flex items-center justify-center rounded-full bg-slate-100 dark:bg-white/5 hover:bg-slate-200 dark:hover:bg-white/10 text-slate-500 dark:text-slate-400 transition-colors relative z-10 focus:outline-none focus:ring-2 focus:ring-indigo-500/50">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path></svg>
            </button>
          </div>

          <!-- Body -->
          <div class="px-8 py-2 max-h-[60vh] overflow-y-auto custom-scrollbar relative z-10">
            <div class="prose prose-slate dark:prose-invert max-w-none text-[15px] leading-relaxed text-slate-700 dark:text-slate-300" v-html="globalConfigs.POPUP_CONTENT"></div>
          </div>

          <!-- Footer -->
          <div class="p-6 sm:px-8 sm:py-6 mt-4 border-t border-slate-200/50 dark:border-white/5 bg-slate-50/50 dark:bg-black/20 flex justify-end relative z-10">
            <button @click="showPopup = false" class="w-full sm:w-auto px-8 py-3.5 bg-gradient-to-r from-indigo-600 to-purple-600 hover:from-indigo-500 hover:to-purple-500 text-white font-bold rounded-[14px] transition-all duration-300 shadow-[0_10px_25px_-5px_rgba(99,102,241,0.5)] active:scale-[0.98] focus:outline-none focus:ring-2 focus:ring-indigo-500/50 focus:ring-offset-2 dark:focus:ring-offset-[#0f172a]">
              TÔI ĐÃ HIỂU
            </button>
          </div>
        </div>
      </div>
    </transition>

    <!-- Mobile Top Bar -->
    <header class="lg:hidden fixed top-0 inset-x-0 z-50 h-16 bg-white/90 dark:bg-slate-900/90 backdrop-blur-md border-b border-slate-200 dark:border-slate-800 px-4 flex items-center justify-between transition-colors">
      <button @click="drawerOpen = true" class="h-10 w-10 rounded-xl border border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-800 flex items-center justify-center">
        <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 12h16M4 18h16"></path></svg>
      </button>
      <div class="font-bold tracking-wide truncate max-w-[50vw] bg-clip-text text-transparent bg-gradient-to-r from-blue-600 to-indigo-600 dark:from-blue-400 dark:to-indigo-400">{{ globalConfigs.SITE_NAME || 'SMM Panel' }}</div>
      <div class="flex items-center gap-1">
        <NotificationBell />
        <button @click="toggleTheme" class="h-10 w-10 rounded-xl bg-slate-100 dark:bg-slate-800 flex items-center justify-center">
        <svg v-if="!isDarkMode" class="w-5 h-5 text-slate-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M20.354 15.354A9 9 0 018.646 3.646 9.003 9.003 0 0012 21a9.003 9.003 0 008.354-5.646z"></path></svg>
        <svg v-else class="w-5 h-5 text-amber-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 3v1m0 16v1m9-9h-1M4 12H3m15.364 6.364l-.707-.707M6.343 6.343l-.707-.707m12.728 0l-.707.707M6.343 17.657l-.707.707M16 12a4 4 0 11-8 0 4 4 0 018 0z"></path></svg>
        </button>
      </div>
    </header>

    <!-- Sidebar / Drawer -->
    <div v-if="drawerOpen" class="lg:hidden fixed inset-0 z-40 bg-slate-900/40 backdrop-blur-sm transition-opacity" @click="closeDrawer"></div>
    <aside class="fixed lg:sticky top-0 left-0 z-50 lg:z-20 w-[280px] h-screen transition-all duration-300 border-r border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 flex flex-col shadow-[4px_0_24px_rgba(0,0,0,0.02)] dark:shadow-[4px_0_24px_rgba(0,0,0,0.2)]"
      :class="drawerOpen ? 'translate-x-0' : '-translate-x-full lg:translate-x-0'">
      
      <!-- Brand -->
      <div class="h-20 px-6 border-b border-white/20 dark:border-white/5 flex items-center justify-between relative overflow-hidden group">
        <!-- Sweeping light effect behind logo -->
        <div class="absolute inset-0 bg-gradient-to-r from-transparent via-white/20 to-transparent -translate-x-full group-hover:animate-[shimmer_1.5s_infinite] skew-x-12"></div>
        
        <router-link :to="{name: 'home'}" class="flex items-center justify-center w-full relative z-10">
          <!-- Logo container with fixed aspect ratio -->
          <div v-if="globalConfigs.SITE_LOGO" class="w-full max-w-[210px] aspect-[4/1] flex items-center justify-center overflow-hidden">
            <img :src="globalConfigs.SITE_LOGO" class="w-full h-full object-contain hover:scale-105 transition-transform duration-300" alt="Logo" />
          </div>
          <div v-else class="relative w-full text-center">
            <h1 class="text-xl font-black italic tracking-wide uppercase relative z-10 
                       bg-gradient-to-r from-blue-600 via-purple-500 to-cyan-500 text-transparent bg-clip-text
                       animate-gradient-text drop-shadow-[0_0_8px_rgba(59,130,246,0.35)]">
              {{ globalConfigs.SITE_NAME || 'SMM PRO' }}
            </h1>
            <!-- Glowing orb behind text -->
            <div class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[120%] h-[150%] bg-blue-500/20 blur-xl rounded-[100%] mix-blend-screen animate-pulse pointer-events-none"></div>
          </div>
        </router-link>
        <button @click="closeDrawer" class="lg:hidden absolute right-4 w-8 h-8 rounded-lg hover:bg-slate-100 dark:hover:bg-slate-800 flex items-center justify-center z-20">✕</button>
      </div>

      <!-- Navigation -->
      <nav class="flex-1 min-h-0 px-4 py-6 space-y-1.5 overflow-y-auto custom-scrollbar">
        <div class="text-xs font-bold text-slate-400 dark:text-slate-500 uppercase tracking-wider mb-3 px-3">Main Menu</div>
        
        <router-link :to="{ name: 'home' }" @click="closeDrawer" class="nav-link group" exact-active-class="nav-link-active">
          <div class="nav-icon bg-blue-50 text-blue-500 group-hover:bg-blue-500 group-hover:text-white dark:bg-blue-500/10 dark:text-blue-400">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6"></path></svg>
          </div>
          <span class="font-semibold">Trang Chủ</span>
        </router-link>

        <router-link :to="{ name: 'profile' }" @click="closeDrawer" class="nav-link group" exact-active-class="nav-link-active">
          <div class="nav-icon bg-emerald-50 text-emerald-500 group-hover:bg-emerald-500 group-hover:text-white dark:bg-emerald-500/10 dark:text-emerald-400">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"></path></svg>
          </div>
          <span class="font-semibold">Thông Tin Tài Khoản</span>
        </router-link>

        <router-link :to="{ name: 'premium' }" @click="closeDrawer" class="nav-link group" exact-active-class="nav-link-active">
          <div class="nav-icon bg-fuchsia-50 text-fuchsia-500 group-hover:bg-fuchsia-500 group-hover:text-white dark:bg-fuchsia-500/10 dark:text-fuchsia-400">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 10V3L4 14h7v7l9-11h-7z"></path></svg>
          </div>
          <span class="font-semibold">Nâng Cấp Premium</span>
        </router-link>

        <router-link :to="{ name: 'vps-deploy' }" @click="closeDrawer" class="nav-link group" exact-active-class="nav-link-active">
          <div class="nav-icon bg-indigo-50 text-indigo-500 group-hover:bg-indigo-500 group-hover:text-white dark:bg-indigo-500/10 dark:text-indigo-400">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 12h14M12 5l7 7-7 7"></path></svg>
          </div>
          <span class="font-semibold">VPS Deploy</span>
        </router-link>

        <router-link :to="{ name: 'tools' }" @click="closeDrawer" class="nav-link group" exact-active-class="nav-link-active">
          <div class="nav-icon bg-fuchsia-50 text-fuchsia-500 group-hover:bg-fuchsia-500 group-hover:text-white dark:bg-fuchsia-500/10 dark:text-fuchsia-400">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6V4m0 2a2 2 0 100 4m0-4a2 2 0 110 4m-6 8a2 2 0 100-4m0 4a2 2 0 110-4m0 4v2m0-6V4m6 6v10m6-2a2 2 0 100-4m0 4a2 2 0 110-4m0 4v2m0-6V4"></path></svg>
          </div>
          <span class="font-semibold">Software & Tools</span>
        </router-link>

        <router-link :to="{ name: 'orders' }" @click="closeDrawer" class="nav-link group" exact-active-class="nav-link-active">
          <div class="nav-icon bg-purple-50 text-purple-500 group-hover:bg-purple-500 group-hover:text-white dark:bg-purple-500/10 dark:text-purple-400">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2m-6 9l2 2 4-4"></path></svg>
          </div>
          <span class="font-semibold">Lịch Sử Đơn</span>
        </router-link>

        <router-link :to="{ name: 'services' }" @click="closeDrawer" class="nav-link group" exact-active-class="nav-link-active">
          <div class="nav-icon bg-cyan-50 text-cyan-500 group-hover:bg-cyan-500 group-hover:text-white dark:bg-cyan-500/10 dark:text-cyan-400">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 10h16M4 14h16M4 18h16"></path></svg>
          </div>
          <span class="font-semibold">Bảng Giá Dịch Vụ</span>
        </router-link>

        <router-link :to="{ name: 'topup' }" @click="closeDrawer" class="nav-link group" exact-active-class="nav-link-active">
          <div class="nav-icon bg-amber-50 text-amber-500 group-hover:bg-amber-500 group-hover:text-white dark:bg-amber-500/10 dark:text-amber-400">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
          </div>
          <span class="font-semibold">Nạp Tiền</span>
        </router-link>

        <router-link :to="{ name: 'transactions' }" @click="closeDrawer" class="nav-link group" exact-active-class="nav-link-active">
          <div class="nav-icon bg-indigo-50 text-indigo-500 group-hover:bg-indigo-500 group-hover:text-white dark:bg-indigo-500/10 dark:text-indigo-400">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2m-6 9l2 2 4-4"></path></svg>
          </div>
          <span class="font-semibold">Biến Động Số Dư</span>
        </router-link>

        <div class="text-xs font-bold text-slate-400 dark:text-slate-500 uppercase tracking-wider mt-6 mb-3 px-3">NỀN TẢNG</div>
        
        <div v-for="network in groupedCategories" :key="network.name" class="mb-1.5">
          <button @click="toggleNetwork(network.name); sound.playMechanicalClick(); triggerHaptic()" class="w-full flex justify-between items-center bg-white/40 dark:bg-slate-800/40 backdrop-blur-md transition-all duration-300 py-2.5 px-2 hover:bg-white/80 dark:hover:bg-slate-800/80 rounded-xl hover:shadow-sm hover:-translate-y-0.5 neon-border-sweep" 
          :class="[
            expandedNetwork === network.name ? 'bg-white/80 dark:bg-slate-800/80 shadow-sm' : '',
            network.name.toLowerCase().includes('facebook') ? 'brand-facebook' : '',
            network.name.toLowerCase().includes('tiktok') ? 'brand-tiktok' : '',
            network.name.toLowerCase().includes('instagram') ? 'brand-instagram' : '',
            network.name.toLowerCase().includes('youtube') ? 'brand-youtube' : ''
          ]">
            <div class="flex items-center gap-4">
              <div class="w-10 h-10 rounded-[12px] border border-slate-200 dark:border-slate-700 flex items-center justify-center font-bold text-lg shadow-sm bg-white dark:bg-slate-800 text-blue-600 dark:text-blue-400 overflow-hidden">
                <img v-if="network.image" :src="network.image" class="w-full h-full object-cover" alt="" />
                <span v-else-if="network.name.includes('YÊU THÍCH')">⭐</span>
                <span v-else-if="network.name.toLowerCase().includes('facebook')">f</span>
                <span v-else-if="network.name.toLowerCase().includes('instagram')">IG</span>
                <span v-else-if="network.name.toLowerCase().includes('tiktok')">T</span>
                <span v-else-if="network.name.toLowerCase().includes('youtube')">Y</span>
                <span v-else>🔥</span>
              </div>
              <span class="font-bold text-[14px] text-slate-700 dark:text-slate-200">{{ network.name }}</span>
            </div>
            <svg class="w-4 h-4 text-slate-400 transition-transform duration-300" :class="{'rotate-180': expandedNetwork === network.name}" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7"></path></svg>
          </button>
          
          <transition name="slide-fade">
            <div v-if="expandedNetwork === network.name" class="mt-1 ml-[20px] border-l-2 border-slate-100 dark:border-slate-800 pl-4 space-y-1 relative origin-top">
              <button 
                v-for="cat in network.categories" 
                :key="cat.name" 
                @click="selectCategory(network.name, cat.name)" 
                class="w-full text-left p-2.5 rounded-xl font-medium text-[13px] transition-all relative flex items-center gap-3 hover:translate-x-1"
                :class="isCategoryActive(network.name, cat.name) ? 'bg-emerald-50 dark:bg-emerald-900/20 text-emerald-700 dark:text-emerald-400 font-bold' : 'text-slate-500 dark:text-slate-400 hover:bg-slate-50 dark:hover:bg-slate-800'"
              >
                <div class="w-1.5 h-1.5 rounded-full flex-shrink-0" :class="isCategoryActive(network.name, cat.name) ? 'bg-emerald-500' : 'bg-slate-300 dark:bg-slate-600'"></div>
                {{ cat.name.replace(network.name + ' | ', '') }}
              </button>
            </div>
          </transition>
        </div>
        
        <div class="text-xs font-bold text-slate-400 dark:text-slate-500 uppercase tracking-wider mt-6 mb-3 px-3">Cá Nhân & Đối Tác</div>
        
        <router-link :to="{ name: 'rank' }" @click="closeDrawer" class="nav-link group" exact-active-class="nav-link-active">
          <div class="nav-icon bg-amber-50 text-amber-500 group-hover:bg-amber-500 group-hover:text-white dark:bg-amber-500/10 dark:text-amber-400">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 3v4M3 5h4M6 17v4m-2-2h4m5-16l2.286 6.857L21 12l-5.714 2.143L13 21l-2.286-6.857L5 12l5.714-2.143L13 3z"></path></svg>
          </div>
          <span class="font-semibold">Cấp Bậc VIP</span>
        </router-link>
        
        <router-link :to="{ name: 'affiliate' }" @click="closeDrawer" class="nav-link group" exact-active-class="nav-link-active">
          <div class="nav-icon bg-emerald-50 text-emerald-500 group-hover:bg-emerald-500 group-hover:text-white dark:bg-emerald-500/10 dark:text-emerald-400">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"></path><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 9l-5-5-5 5m10 6l-5 5-5-5"></path></svg>
          </div>
          <span class="font-semibold">Kiếm Tiền (Affiliate)</span>
        </router-link>

        <div class="text-xs font-bold text-slate-400 dark:text-slate-500 uppercase tracking-wider mt-6 mb-3 px-3">Dev Tools</div>
        
        <router-link :to="{ name: 'api-docs' }" @click="closeDrawer" class="nav-link group" exact-active-class="nav-link-active">
          <div class="nav-icon bg-pink-50 text-pink-500 group-hover:bg-pink-500 group-hover:text-white dark:bg-pink-500/10 dark:text-pink-400">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 20l4-16m4 4l4 4-4 4M6 16l-4-4 4-4"></path></svg>
          </div>
          <span class="font-semibold">Tài Liệu API</span>
        </router-link>

        <!-- User Widget (Scrollable at bottom) -->
        <div class="pt-6 mt-6 border-t border-slate-200 dark:border-slate-800">
          <div class="rounded-2xl bg-white dark:bg-slate-800 p-4 border border-slate-200 dark:border-slate-700 hover:border-blue-300 dark:hover:border-blue-500/50 transition-all duration-300 hover:shadow-lg hover:shadow-blue-500/10 group relative cursor-pointer" @click="$router.push({name: 'profile'})" v-magnetic="0.2">
            <div class="flex items-center gap-3 bg-slate-50 dark:bg-slate-900 p-2 rounded-xl">
              <div class="avatar-halo-wrapper w-10 h-10 flex items-center justify-center font-bold shadow-md relative">
                <div class="w-full h-full rounded-full bg-slate-900 text-white flex items-center justify-center z-10">{{ username.charAt(0) }}</div>
                <span class="absolute top-0 right-0 flex h-3 w-3 -mt-1 -mr-1 z-20">
                  <span class="animate-ping absolute inline-flex h-full w-full rounded-full bg-red-400 opacity-75"></span>
                  <span class="relative inline-flex rounded-full h-3 w-3 bg-red-500 border-2 border-white dark:border-slate-800"></span>
                </span>
              </div>
              <div class="flex-1 min-w-0">
                <div class="text-sm font-bold text-slate-800 dark:text-white truncate">{{ username }}</div>
                <div class="text-xs font-medium text-emerald-500 truncate"><AnimatedNumber :value="Number(balance)" /> {{ currency }}</div>
              </div>
              <svg class="w-5 h-5 text-slate-400 group-hover:text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7"></path></svg>
            </div>
          </div>
          <button @click="logout" class="mt-3 w-full h-11 rounded-xl bg-slate-100 dark:bg-slate-800 text-slate-600 dark:text-slate-300 hover:bg-red-50 hover:text-red-600 dark:hover:bg-red-500/10 dark:hover:text-red-400 font-semibold flex items-center justify-center gap-2 transition-colors overflow-hidden">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1"></path></svg>
            Đăng xuất
          </button>
        </div>
      </nav>
    </aside>

    <FloatingContact />

    <!-- Main Content -->
    <main class="flex-1 min-w-0 flex flex-col min-h-screen">
      <!-- Desktop Header -->
      <header class="hidden lg:flex h-20 px-6 items-center justify-between border-b border-white/20 dark:border-white/5 bg-white/40 dark:bg-slate-900/40 backdrop-blur-2xl sticky top-0 z-40 transition-colors">
        <h2 class="text-2xl font-black text-slate-800 dark:text-white tracking-tight drop-shadow-sm">{{ pageTitle }}</h2>
        <div class="flex items-center gap-4">
          <NotificationBell />
          <!-- Refresh Balance -->
          <button v-ripple @click="getBalance" class="flex items-center gap-2 px-4 py-2 rounded-full bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-200 font-semibold hover:bg-slate-200 dark:hover:bg-slate-700 transition-colors relative">
            <svg class="w-4 h-4 text-emerald-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path></svg>
            <span class="text-emerald-600 dark:text-emerald-400"><AnimatedNumber :value="Number(balance)" />đ</span>
          </button>

          <!-- Theme Toggle -->
          <button @click="toggleTheme" class="w-10 h-10 rounded-full bg-slate-100 dark:bg-slate-800 flex items-center justify-center text-slate-500 dark:text-slate-400 hover:bg-slate-200 dark:hover:bg-slate-700 transition-colors">
            <svg v-if="!isDarkMode" class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M20.354 15.354A9 9 0 018.646 3.646 9.003 9.003 0 0012 21a9.003 9.003 0 008.354-5.646z"></path></svg>
            <svg v-else class="w-5 h-5 text-amber-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 3v1m0 16v1m9-9h-1M4 12H3m15.364 6.364l-.707-.707M6.343 6.343l-.707-.707m12.728 0l-.707.707M6.343 17.657l-.707.707M16 12a4 4 0 11-8 0 4 4 0 018 0z"></path></svg>
          </button>
        </div>
      </header>

      <div class="flex-1 px-4 py-6 md:px-6 md:py-6 mt-16 lg:mt-0 w-full">
        
        <router-view v-slot="{ Component }">
          <transition name="page-fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
      
      <!-- Footer -->
      <footer class="mt-auto border-t border-slate-200 dark:border-slate-800 bg-white/50 dark:bg-slate-900/50 backdrop-blur-sm transition-colors">
        <div class="w-full px-6 py-6 flex flex-col md:flex-row items-center justify-between gap-4 text-[13px] font-medium text-slate-500 dark:text-slate-400">
          <div>
            &copy; {{ new Date().getFullYear() }} <span class="font-bold text-slate-700 dark:text-slate-200">{{ globalConfigs.SITE_NAME || 'SMM PRO' }}</span>. All rights reserved.
          </div>
          <div class="flex items-center gap-6">
            <router-link :to="{name: 'api-docs'}" class="hover:text-blue-600 transition-colors">Tài liệu API</router-link>
            <a href="#" class="hover:text-blue-600 transition-colors">Điều khoản dịch vụ</a>
            <a href="#" class="hover:text-blue-600 transition-colors">Chính sách bảo mật</a>
          </div>
        </div>
      </footer>
      


    </main>
  </div>
</template>

<style scoped>
.nav-link {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  height: 3.2rem;
  border-radius: 1rem;
  padding: 0 1rem;
  color: #64748b;
  transition: all 0.2s cubic-bezier(0.16, 1, 0.3, 1);
  position: relative;
}

.dark .nav-link {
  color: #94a3b8;
}

.nav-link:hover {
  background: #f8fafc;
  color: #0f172a;
  transform: translateX(3px);
}

.nav-link:active {
  transform: scale(0.97) translateX(3px);
}

.dark .nav-link:hover {
  background: rgba(30, 41, 59, 0.5);
  color: #f1f5f9;
}

.nav-link:hover .nav-icon {
  transform: scale(1.1) rotate(5deg);
}

.nav-link-active {
  background: #f1f5f9;
  color: #3b82f6;
  font-weight: 700;
  box-shadow: inset 0 0 0 1px rgba(59, 130, 246, 0.1), 0 0 15px rgba(59, 130, 246, 0.1);
}

.nav-link-active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 15%;
  height: 70%;
  width: 4px;
  background: #3b82f6;
  border-radius: 0 4px 4px 0;
  box-shadow: 0 0 15px 3px rgba(59, 130, 246, 0.8);
}

.dark .nav-link-active {
  background: rgba(139, 92, 246, 0.1);
  color: #a5b4fc;
  box-shadow: inset 0 0 0 1px rgba(139, 92, 246, 0.2), 0 0 20px rgba(139, 92, 246, 0.15);
}

.dark .nav-link-active::before {
  background: #8b5cf6;
  box-shadow: 0 0 15px 3px rgba(139, 92, 246, 0.8);
}

.nav-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 2rem;
  height: 2rem;
  border-radius: 0.6rem;
  transition: all 0.2s ease;
}

.nav-link-active .nav-icon {
  background: #3b82f6 !important;
  color: #fff !important;
  box-shadow: 0 4px 12px -3px rgba(59, 130, 246, 0.5);
}

.dark .nav-link-active .nav-icon {
  background: #8b5cf6 !important;
  box-shadow: 0 4px 12px -3px rgba(139, 92, 246, 0.5);
}

.page-fade-enter-active,
.page-fade-leave-active {
  transition: opacity 0.4s cubic-bezier(0.4, 0, 0.2, 1), transform 0.4s cubic-bezier(0.4, 0, 0.2, 1), filter 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.page-fade-enter-from {
  opacity: 0;
  transform: scale(1.02) translateY(10px);
  filter: blur(4px);
}

.page-fade-leave-to {
  opacity: 0;
  transform: scale(0.98) translateY(-10px);
  filter: blur(4px);
}

.animate-fade-in-up {
  animation: fadeInUp 0.4s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(24px) scale(0.95); }
  to { opacity: 1; transform: translateY(0) scale(1); }
}

/* Custom Scrollbar for sidebar */
.custom-scrollbar::-webkit-scrollbar {
  width: 4px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 4px;
}
.dark .custom-scrollbar::-webkit-scrollbar-thumb {
  background: #334155;
}
.custom-scrollbar:hover::-webkit-scrollbar-thumb {
  background: #94a3b8;
}
</style>

