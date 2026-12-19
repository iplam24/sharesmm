<script setup lang="ts">
import { useAuth } from '../composables/useAuth'
import { ref } from 'vue'
import NotificationBell from '../components/NotificationBell.vue'

const { logout } = useAuth()
const isMobileMenuOpen = ref(false)

const openMenus = ref<Record<string, boolean>>({
  management: true,
  system: false
})

const toggleMenu = (menu: string) => {
  openMenus.value[menu] = !openMenus.value[menu]
}

const toggleMobileMenu = () => {
  isMobileMenuOpen.value = !isMobileMenuOpen.value
}
const closeMobileMenu = () => {
  isMobileMenuOpen.value = false
}

const clearCache = () => {
  // Mock clear cache
  alert('Đã xóa bộ nhớ đệm (Cache) toàn hệ thống!')
}
</script>

<template>
  <div class="min-h-screen bg-[#030712] text-slate-300 font-sans flex overflow-hidden selection:bg-indigo-500/30">
    
    <!-- Mobile Overlay -->
    <transition name="fade">
      <div 
        v-if="isMobileMenuOpen" 
        @click="closeMobileMenu"
        class="fixed inset-0 bg-black/80 backdrop-blur-md z-40 lg:hidden"
      ></div>
    </transition>

    <!-- Sidebar Glassmorphism -->
    <aside 
      :class="[
        'w-[280px] bg-white/[0.02] border-r border-white/5 backdrop-blur-2xl text-slate-300 min-h-screen flex flex-col fixed left-0 top-0 bottom-0 z-50 shadow-[20px_0_50px_rgba(0,0,0,0.5)] transition-transform duration-300 ease-in-out lg:translate-x-0',
        isMobileMenuOpen ? 'translate-x-0' : '-translate-x-full'
      ]"
    >
      <div class="h-20 px-6 flex items-center gap-4 bg-transparent border-b border-white/5">
        <div class="w-10 h-10 bg-gradient-to-br from-indigo-500 to-purple-600 rounded-xl flex items-center justify-center font-bold text-xl text-white shadow-[0_0_20px_rgba(99,102,241,0.5)]">A</div>
        <h1 class="text-2xl font-black text-white tracking-tight">V2 <span class="text-transparent bg-clip-text bg-gradient-to-r from-indigo-400 to-fuchsia-500">PROMAX</span></h1>
        <button @click="closeMobileMenu" class="lg:hidden ml-auto text-slate-400 hover:text-white p-2 bg-white/5 rounded-xl border border-white/10 transition-colors">
          <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>
      </div>
      
      <nav class="flex-1 p-4 space-y-4 overflow-y-auto custom-scrollbar">
        <!-- Dashboard -->
        <router-link @click="closeMobileMenu" :to="{ name: 'dashboard' }" class="flex items-center gap-3 px-4 py-3.5 rounded-2xl transition-all hover:bg-white/5 hover:text-white group" active-class="bg-indigo-500/20 text-indigo-400 font-bold border border-indigo-500/30 shadow-[0_0_20px_rgba(99,102,241,0.15)]">
          <span class="text-xl group-hover:scale-110 transition-transform">📊</span> Tổng Quan
        </router-link>

        <!-- Menu Group: Quản lý -->
        <div>
          <button @click="toggleMenu('management')" class="w-full flex items-center justify-between px-4 py-2 text-xs font-bold text-slate-500 uppercase tracking-wider hover:text-white transition-colors">
            Dữ Liệu Hệ Thống
            <svg xmlns="http://www.w3.org/2000/svg" :class="['h-4 w-4 transition-transform duration-200', openMenus.management ? 'rotate-180' : '']" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" /></svg>
          </button>
          
          <transition name="collapse">
            <div v-show="openMenus.management" class="mt-2 space-y-1.5 overflow-hidden">
              <router-link @click="closeMobileMenu" :to="{ name: 'orders' }" class="flex items-center gap-3 px-4 py-3 rounded-2xl transition-all hover:bg-white/5 hover:text-white group" active-class="bg-indigo-500/20 text-indigo-400 font-bold border border-indigo-500/30">
                <span class="text-lg group-hover:scale-110 transition-transform">🛒</span> Quản lý Đơn Hàng
              </router-link>
              <router-link @click="closeMobileMenu" :to="{ name: 'users' }" class="flex items-center gap-3 px-4 py-3 rounded-2xl transition-all hover:bg-white/5 hover:text-white group" active-class="bg-indigo-500/20 text-indigo-400 font-bold border border-indigo-500/30">
                <span class="text-lg group-hover:scale-110 transition-transform">👥</span> Hồ Sơ Người Dùng
              </router-link>
              <router-link @click="closeMobileMenu" :to="{ name: 'premium' }" class="flex items-center gap-3 px-4 py-3 rounded-2xl transition-all hover:bg-white/5 hover:text-white group" active-class="bg-fuchsia-500/20 text-fuchsia-400 font-bold border border-fuchsia-500/30">
                <span class="text-lg group-hover:scale-110 transition-transform">💎</span> Quản Lý Premium
              </router-link>
              <router-link @click="closeMobileMenu" :to="{ name: 'affiliates' }" class="flex items-center gap-3 px-4 py-3 rounded-2xl transition-all hover:bg-white/5 hover:text-white group" active-class="bg-indigo-500/20 text-indigo-400 font-bold border border-indigo-500/30">
                <span class="text-lg group-hover:scale-110 transition-transform">💎</span> Quản lý Affiliate
              </router-link>
              <router-link @click="closeMobileMenu" :to="{ name: 'services' }" class="flex items-center gap-3 px-4 py-3 rounded-2xl transition-all hover:bg-white/5 hover:text-white group" active-class="bg-indigo-500/20 text-indigo-400 font-bold border border-indigo-500/30">
                <span class="text-lg group-hover:scale-110 transition-transform">📦</span> Dịch Vụ SMM
              </router-link>
              <router-link @click="closeMobileMenu" :to="{ name: 'providers' }" class="flex items-center gap-3 px-4 py-3 rounded-2xl transition-all hover:bg-white/5 hover:text-white group" active-class="bg-indigo-500/20 text-indigo-400 font-bold border border-indigo-500/30">
                <span class="text-lg group-hover:scale-110 transition-transform">🔗</span> Nguồn (Providers)
              </router-link>
              <router-link @click="closeMobileMenu" :to="{ name: 'networks' }" class="flex items-center gap-3 px-4 py-3 rounded-2xl transition-all hover:bg-white/5 hover:text-white group" active-class="bg-indigo-500/20 text-indigo-400 font-bold border border-indigo-500/30">
                <span class="text-lg group-hover:scale-110 transition-transform">🌐</span> Mạng Xã Hội
              </router-link>
              <router-link @click="closeMobileMenu" :to="{ name: 'categories' }" class="flex items-center gap-3 px-4 py-3 rounded-2xl transition-all hover:bg-white/5 hover:text-white group" active-class="bg-indigo-500/20 text-indigo-400 font-bold border border-indigo-500/30">
                <span class="text-lg group-hover:scale-110 transition-transform">📁</span> Chuyên Mục
              </router-link>
              <router-link @click="closeMobileMenu" :to="{ name: 'withdrawals' }" class="flex items-center gap-3 px-4 py-3 rounded-2xl transition-all hover:bg-white/5 hover:text-white group" active-class="bg-indigo-500/20 text-indigo-400 font-bold border border-indigo-500/30">
                <span class="text-lg group-hover:scale-110 transition-transform">💰</span> Yêu cầu Rút Tiền
              </router-link>
            </div>
          </transition>
        </div>

        <!-- Menu Group: Cấu hình -->
        <div>
          <button @click="toggleMenu('system')" class="w-full flex items-center justify-between px-4 py-2 text-xs font-bold text-slate-500 uppercase tracking-wider hover:text-white transition-colors">
            Cấu Hình & Tools
            <svg xmlns="http://www.w3.org/2000/svg" :class="['h-4 w-4 transition-transform duration-200', openMenus.system ? 'rotate-180' : '']" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" /></svg>
          </button>
          
          <transition name="collapse">
            <div v-show="openMenus.system" class="mt-2 space-y-1.5 overflow-hidden">
              <router-link @click="closeMobileMenu" :to="{ name: 'settings' }" class="flex items-center gap-3 px-4 py-3 rounded-2xl transition-all hover:bg-white/5 hover:text-white group" active-class="bg-fuchsia-500/20 text-fuchsia-400 font-bold border border-fuchsia-500/30">
                <span class="text-lg group-hover:rotate-90 transition-transform">⚙️</span> Cài Đặt Hệ Thống
              </router-link>
              <router-link @click="closeMobileMenu" :to="{ name: 'ranks' }" class="flex items-center gap-3 px-4 py-3 rounded-2xl transition-all hover:bg-white/5 hover:text-white group" active-class="bg-fuchsia-500/20 text-fuchsia-400 font-bold border border-fuchsia-500/30">
                <span class="text-lg group-hover:scale-110 transition-transform">🎖️</span> Cấp Bậc VIP
              </router-link>
              <router-link @click="closeMobileMenu" :to="{ name: 'api-docs' }" class="flex items-center gap-3 px-4 py-3 rounded-2xl transition-all hover:bg-white/5 hover:text-white group" active-class="bg-fuchsia-500/20 text-fuchsia-400 font-bold border border-fuchsia-500/30">
                <span class="text-lg group-hover:scale-110 transition-transform">🔌</span> API Docs
              </router-link>
              <router-link @click="closeMobileMenu" :to="{ name: 'logs' }" class="flex items-center gap-3 px-4 py-3 rounded-2xl transition-all hover:bg-white/5 hover:text-white group" active-class="bg-fuchsia-500/20 text-fuchsia-400 font-bold border border-fuchsia-500/30">
                <span class="text-lg group-hover:scale-110 transition-transform">📝</span> System Logs
              </router-link>
              <router-link @click="closeMobileMenu" :to="{ name: 'tools' }" class="flex items-center gap-3 px-4 py-3 rounded-2xl transition-all hover:bg-white/5 hover:text-white group" active-class="bg-fuchsia-500/20 text-fuchsia-400 font-bold border border-fuchsia-500/30">
                <span class="text-lg group-hover:scale-110 transition-transform">🛠️</span> Quản Lý Tools
              </router-link>
            </div>
          </transition>
        </div>
      </nav>

      <div class="p-4 bg-transparent border-t border-white/5">
        <button @click="logout" class="w-full flex items-center justify-center gap-2 px-4 py-3.5 bg-rose-500/10 hover:bg-rose-500/20 border border-rose-500/20 hover:border-rose-500/50 text-rose-400 rounded-2xl transition-all duration-300 font-bold group">
          <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 group-hover:-translate-x-1 transition-transform" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" />
          </svg>
          Đăng xuất
        </button>
      </div>
    </aside>

    <!-- Main Content -->
    <main class="flex-1 lg:ml-[280px] h-screen flex flex-col overflow-y-scroll custom-scrollbar bg-[#030712] relative">
      <!-- Ambient Lights Background -->
      <div class="absolute top-0 right-0 w-[800px] h-[800px] bg-indigo-600/5 rounded-full blur-[150px] pointer-events-none mix-blend-screen fixed"></div>
      
      <!-- Fixed Glass Header -->
      <header class="fixed top-0 right-0 lg:left-[280px] left-0 bg-[#030712]/80 backdrop-blur-3xl h-20 border-b border-white/5 z-30 flex items-center px-4 lg:px-8 shadow-sm">
        <button @click="toggleMobileMenu" class="mr-4 lg:hidden p-2 rounded-xl bg-white/5 border border-white/10 text-slate-400 hover:text-white transition-colors">
          <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 12h16M4 18h16" />
          </svg>
        </button>
        
        <h2 class="text-xl lg:text-2xl font-black text-white tracking-tight capitalize">{{ $route.name }}</h2>
        
        <div class="ml-auto flex items-center gap-3 md:gap-5">
          <!-- Global Search Mock -->
          <div class="hidden md:flex relative group">
            <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
              <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4 text-slate-500 group-focus-within:text-indigo-400 transition-colors" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" /></svg>
            </div>
            <input type="text" placeholder="Tìm kiếm nhanh..." class="w-64 pl-10 pr-4 py-2 bg-white/5 border border-white/10 rounded-xl text-sm text-white focus:outline-none focus:ring-2 focus:ring-indigo-500/50 focus:bg-white/10 transition-all">
            <div class="absolute inset-y-0 right-0 pr-3 flex items-center pointer-events-none">
              <span class="text-[10px] font-bold text-slate-500 border border-slate-700 px-1.5 py-0.5 rounded">Ctrl K</span>
            </div>
          </div>

          <!-- Quick Actions -->
          <button @click="clearCache" class="p-2.5 rounded-xl bg-white/5 hover:bg-indigo-500/20 text-slate-400 hover:text-indigo-400 border border-white/10 hover:border-indigo-500/30 transition-all relative group" title="Xóa bộ nhớ đệm">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 11H5m14 0a2 2 0 012 2v6a2 2 0 01-2 2H5a2 2 0 01-2-2v-6a2 2 0 012-2m14 0V9a2 2 0 00-2-2M5 11V9a2 2 0 012-2m0 0V5a2 2 0 012-2h6a2 2 0 012 2v2M7 7h10" /></svg>
          </button>

          <!-- Notification Bell -->
          <NotificationBell />

          <div class="h-8 w-px bg-white/10 mx-1 hidden sm:block"></div>

          <!-- User Profile -->
          <div class="hidden sm:flex flex-col items-end mr-1">
            <span class="text-sm font-bold text-white leading-tight">Admin PRO</span>
            <span class="text-[10px] text-emerald-400 font-bold tracking-wider uppercase">V2 God Tier</span>
          </div>
          <div class="w-10 h-10 rounded-xl bg-gradient-to-br from-emerald-400 to-teal-500 flex items-center justify-center text-white font-black shadow-[0_0_20px_rgba(52,211,153,0.3)] cursor-pointer hover:scale-105 transition-transform border-2 border-white/20">
            A
          </div>
        </div>
      </header>
      
      <div class="p-4 lg:p-8 pt-24 lg:pt-28 flex-1 relative z-10">
        <div class="max-w-[1400px] mx-auto h-full">
          <router-view v-slot="{ Component }">
            <transition name="page" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </div>
      </div>
    </main>
  </div>
</template>

<style scoped>
.page-enter-active,
.page-leave-active {
  transition: opacity 0.4s cubic-bezier(0.4, 0, 0.2, 1), transform 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}
.page-enter-from {
  opacity: 0;
  transform: translateY(20px) scale(0.98);
}
.page-leave-to {
  opacity: 0;
  transform: translateY(-20px) scale(0.98);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.collapse-enter-active,
.collapse-leave-active {
  transition: all 0.3s ease-in-out;
  max-height: 500px;
}
.collapse-enter-from,
.collapse-leave-to {
  max-height: 0;
  opacity: 0;
}

/* Custom Scrollbar */
.custom-scrollbar::-webkit-scrollbar {
  width: 4px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 10px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.15);
}
</style>
