<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { sound } from '../utils/sound'

const router = useRouter()
const isVisible = ref(false)
const x = ref(0)
const y = ref(0)

const showMenu = (e: MouseEvent) => {
  e.preventDefault()
  
  const menuWidth = 220
  const menuHeight = 300
  
  let posX = e.clientX
  let posY = e.clientY
  
  if (posX + menuWidth > window.innerWidth) posX = window.innerWidth - menuWidth - 10
  if (posY + menuHeight > window.innerHeight) posY = window.innerHeight - menuHeight - 10
  
  x.value = posX
  y.value = posY
  isVisible.value = true
  
  sound.playMechanicalClick()
}

const hideMenu = () => {
  if (isVisible.value) {
    isVisible.value = false
  }
}

const handleAction = (action: string) => {
  sound.playSciFiBip()
  hideMenu()
  
  switch(action) {
    case 'home': router.push({name: 'home'}); break;
    case 'topup': router.push({name: 'topup'}); break;
    case 'orders': router.push({name: 'orders'}); break;
    case 'reload': window.location.reload(); break;
    case 'copy': navigator.clipboard.writeText(window.location.href); break;
  }
}

onMounted(() => {
  window.addEventListener('contextmenu', showMenu)
  window.addEventListener('click', hideMenu)
  window.addEventListener('scroll', hideMenu)
})

onUnmounted(() => {
  window.removeEventListener('contextmenu', showMenu)
  window.removeEventListener('click', hideMenu)
  window.removeEventListener('scroll', hideMenu)
})
</script>

<template>
  <transition name="context-menu">
    <div 
      v-if="isVisible" 
      class="fixed z-[10000] w-[230px] bg-white/60 dark:bg-slate-900/60 backdrop-blur-3xl border border-white/50 dark:border-white/10 rounded-2xl shadow-[0_20px_50px_rgba(0,0,0,0.1),inset_0_0_0_1px_rgba(255,255,255,0.2)] dark:shadow-[0_20px_50px_rgba(0,0,0,0.5),inset_0_0_0_1px_rgba(255,255,255,0.05)] overflow-hidden text-sm"
      :style="{ left: x + 'px', top: y + 'px' }"
    >
      <div class="px-4 py-3 border-b border-slate-200/50 dark:border-slate-700/50 bg-gradient-to-r from-blue-600/10 to-purple-600/10 dark:from-blue-600/20 dark:to-purple-600/20">
        <div class="font-bold text-slate-800 dark:text-white flex items-center gap-2">
          <span class="text-lg">👑</span> Promax Menu
        </div>
      </div>
      
      <div class="p-2 flex flex-col gap-1">
        <button @click="handleAction('home')" class="w-full text-left px-3 py-2 rounded-xl text-slate-600 dark:text-slate-300 hover:text-slate-900 dark:hover:text-white hover:bg-slate-900/5 dark:hover:bg-white/10 transition-colors flex items-center gap-3 group">
          <svg class="w-4 h-4 text-slate-400 group-hover:text-blue-500 dark:group-hover:text-blue-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6"></path></svg>
          Trang Chủ
        </button>
        <button @click="handleAction('topup')" class="w-full text-left px-3 py-2 rounded-xl text-slate-600 dark:text-slate-300 hover:text-slate-900 dark:hover:text-white hover:bg-slate-900/5 dark:hover:bg-white/10 transition-colors flex items-center gap-3 group">
          <svg class="w-4 h-4 text-slate-400 group-hover:text-amber-500 dark:group-hover:text-amber-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
          Nạp Tiền Nhanh
        </button>
        <button @click="handleAction('orders')" class="w-full text-left px-3 py-2 rounded-xl text-slate-600 dark:text-slate-300 hover:text-slate-900 dark:hover:text-white hover:bg-slate-900/5 dark:hover:bg-white/10 transition-colors flex items-center gap-3 group">
          <svg class="w-4 h-4 text-slate-400 group-hover:text-emerald-500 dark:group-hover:text-emerald-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2m-6 9l2 2 4-4"></path></svg>
          Lịch Sử Đơn
        </button>
        <div class="h-[1px] bg-slate-200/50 dark:bg-slate-700/50 my-1"></div>
        <button @click="handleAction('copy')" class="w-full text-left px-3 py-2 rounded-xl text-slate-600 dark:text-slate-300 hover:text-slate-900 dark:hover:text-white hover:bg-slate-900/5 dark:hover:bg-white/10 transition-colors flex items-center gap-3 group">
          <svg class="w-4 h-4 text-slate-400 group-hover:text-purple-500 dark:group-hover:text-purple-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z"></path></svg>
          Copy Link Trang Này
        </button>
        <button @click="handleAction('reload')" class="w-full text-left px-3 py-2 rounded-xl text-slate-600 dark:text-slate-300 hover:text-slate-900 dark:hover:text-white hover:bg-slate-900/5 dark:hover:bg-white/10 transition-colors flex items-center gap-3 group">
          <svg class="w-4 h-4 text-slate-400 group-hover:text-blue-500 dark:group-hover:text-blue-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path></svg>
          Tải Lại (Refresh)
        </button>
      </div>
    </div>
  </transition>
</template>

<style scoped>
.context-menu-enter-active,
.context-menu-leave-active {
  transition: opacity 0.2s, transform 0.2s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}
.context-menu-enter-from,
.context-menu-leave-to {
  opacity: 0;
  transform: scale(0.9) translateY(-10px);
}
</style>
