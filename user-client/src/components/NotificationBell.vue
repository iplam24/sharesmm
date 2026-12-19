<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import apiClient from '../services/apiClient'

const timeAgo = (dateStr: string) => {
  const date = new Date(dateStr)
  const now = new Date()
  const seconds = Math.floor((now.getTime() - date.getTime()) / 1000)
  
  if (seconds < 60) return `${seconds} giây trước`
  const minutes = Math.floor(seconds / 60)
  if (minutes < 60) return `${minutes} phút trước`
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return `${hours} giờ trước`
  const days = Math.floor(hours / 24)
  if (days < 30) return `${days} ngày trước`
  const months = Math.floor(days / 30)
  if (months < 12) return `${months} tháng trước`
  const years = Math.floor(days / 365)
  return `${years} năm trước`
}

interface Notification {
  id: number
  title: string
  content: string
  type: string
  createdAt: string
}

const notifications = ref<Notification[]>([])
const isOpen = ref(false)
const unreadCount = ref(0)
const dropdownRef = ref<HTMLElement | null>(null)

const fetchNotifications = async () => {
  try {
    // Gọi API lấy danh sách thông báo
    const res = await apiClient.get('/public/notifications')
    notifications.value = res.data
    
    // Đếm số thông báo mới (đơn giản bằng cách so sánh ID lớn nhất đã xem)
    const lastSeenId = localStorage.getItem('last_seen_notification_id')
    if (notifications.value.length > 0) {
      if (!lastSeenId) {
        unreadCount.value = notifications.value.length
      } else {
        unreadCount.value = notifications.value.filter(n => n.id > parseInt(lastSeenId)).length
      }
    }
  } catch (error) {
    console.error('Failed to fetch notifications:', error)
  }
}

const toggleDropdown = () => {
  isOpen.value = !isOpen.value
  if (isOpen.value && notifications.value.length > 0) {
    // Đánh dấu đã đọc
    unreadCount.value = 0
    const firstId = notifications.value[0]?.id
    if (firstId !== undefined) {
      localStorage.setItem('last_seen_notification_id', firstId.toString())
    }
  }
}

const handleClickOutside = (event: MouseEvent) => {
  if (dropdownRef.value && !dropdownRef.value.contains(event.target as Node)) {
    isOpen.value = false
  }
}

onMounted(() => {
  fetchNotifications()
  // Có thể set interval để gọi lại API mỗi X phút nếu muốn real-time
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>

<template>
  <div class="relative" ref="dropdownRef">
    <!-- Nút chuông thông báo -->
    <button 
      @click.stop="toggleDropdown"
      class="relative p-2.5 text-slate-500 dark:text-slate-400 hover:text-indigo-600 dark:hover:text-indigo-400 hover:bg-slate-100 dark:hover:bg-slate-800 rounded-2xl transition-all duration-300 focus:outline-none group hover:shadow-inner"
    >
      <svg class="w-6 h-6 group-hover:scale-110 transition-transform duration-300 origin-top" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9"></path>
      </svg>
      
      <!-- Chấm đỏ báo số lượng unread -->
      <span 
        v-if="unreadCount > 0" 
        class="absolute top-0 right-0 flex items-center justify-center min-w-[20px] h-[20px] px-1 text-[10px] font-black text-white bg-gradient-to-tr from-rose-600 to-pink-500 rounded-full shadow-[0_0_15px_rgba(244,63,94,0.8)] border-[2px] border-white dark:border-[#0f172a] transform translate-x-1/4 -translate-y-1/4 z-10"
      >
        <span class="animate-pulse">{{ unreadCount > 9 ? '9+' : unreadCount }}</span>
      </span>
    </button>

    <!-- Dropdown danh sách thông báo -->
    <transition
      enter-active-class="transition ease-out duration-300"
      enter-from-class="opacity-0 scale-95 translate-y-2 blur-sm"
      enter-to-class="opacity-100 scale-100 translate-y-0 blur-0"
      leave-active-class="transition ease-in duration-200"
      leave-from-class="opacity-100 scale-100 translate-y-0 blur-0"
      leave-to-class="opacity-0 scale-95 translate-y-2 blur-sm"
    >
      <div 
        v-if="isOpen" 
        class="absolute right-[-60px] sm:right-0 mt-3 w-[calc(100vw-40px)] sm:w-[420px] bg-white/80 dark:bg-[#0b1120]/80 backdrop-blur-[30px] rounded-[24px] shadow-[0_30px_80px_-15px_rgba(0,0,0,0.15)] dark:shadow-[0_30px_80px_-15px_rgba(0,0,0,0.8)] border border-white/50 dark:border-white/10 z-50 overflow-hidden transform origin-top-right ring-1 ring-black/5 dark:ring-white/5"
      >
        <!-- Header -->
        <div class="px-6 py-5 border-b border-slate-200/50 dark:border-white/5 flex justify-between items-center bg-white/40 dark:bg-slate-900/40 relative overflow-hidden">
          <div class="absolute inset-0 bg-gradient-to-r from-indigo-500/10 to-purple-500/10 dark:from-indigo-500/20 dark:to-purple-500/20 pointer-events-none"></div>
          <div class="flex items-center gap-3 relative z-10">
            <div class="w-8 h-8 rounded-full bg-gradient-to-br from-indigo-500 to-purple-600 flex items-center justify-center shadow-[0_0_15px_rgba(99,102,241,0.5)]">
              <svg class="w-4 h-4 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9"></path></svg>
            </div>
            <h3 class="text-[15px] font-bold tracking-wide text-slate-800 dark:text-white">Thông Báo Mới</h3>
          </div>
          <button class="relative z-10 px-3 py-1.5 rounded-full bg-indigo-50 dark:bg-indigo-500/10 text-indigo-600 dark:text-indigo-400 text-xs font-bold hover:bg-indigo-100 dark:hover:bg-indigo-500/20 transition-colors" @click="fetchNotifications">Làm mới</button>
        </div>
        
        <!-- List -->
        <div class="max-h-[420px] overflow-y-auto custom-scrollbar">
          <div v-if="notifications.length === 0" class="p-10 flex flex-col items-center justify-center text-slate-400 dark:text-slate-500">
            <div class="w-16 h-16 mb-4 rounded-full bg-slate-100 dark:bg-slate-800/50 flex items-center justify-center border border-slate-200 dark:border-slate-700/50">
              <svg class="w-8 h-8 opacity-40" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9"></path></svg>
            </div>
            <p class="text-sm font-semibold">Tạm thời chưa có thông báo</p>
          </div>
          
          <div 
            v-else
            v-for="(notify, index) in notifications" 
            :key="notify.id"
            class="group p-5 border-b border-slate-100 dark:border-white/5 hover:bg-slate-50/80 dark:hover:bg-white/[0.02] transition-all duration-300 cursor-pointer relative overflow-hidden"
            :style="{ animationDelay: `${index * 50}ms` }"
          >
            <!-- Highlight bar on hover -->
            <div class="absolute left-0 top-0 bottom-0 w-1 bg-gradient-to-b from-indigo-500 to-purple-500 scale-y-0 group-hover:scale-y-100 transition-transform duration-300 origin-center"></div>
            
            <div class="flex items-start gap-4 relative z-10">
              <!-- Icon tùy theo type -->
              <div class="w-11 h-11 rounded-[14px] flex-shrink-0 flex items-center justify-center shadow-sm group-hover:scale-110 group-hover:rotate-3 transition-transform duration-300"
                   :class="notify.type === 'SERVICE_UPDATE' ? 'bg-gradient-to-br from-indigo-100 to-blue-100 dark:from-indigo-500/20 dark:to-blue-500/20 text-indigo-600 dark:text-indigo-400 border border-indigo-200 dark:border-indigo-500/30' : 'bg-gradient-to-br from-slate-100 to-slate-200 dark:from-slate-800 dark:to-slate-700 text-slate-600 dark:text-slate-300 border border-slate-300 dark:border-slate-600'">
                <svg v-if="notify.type === 'SERVICE_UPDATE'" class="w-5 h-5 drop-shadow-sm" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path></svg>
                <svg v-else class="w-5 h-5 drop-shadow-sm" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
              </div>
              
              <div class="flex-1 min-w-0">
                <div class="flex justify-between items-start mb-1.5">
                  <p class="text-[14px] font-bold text-slate-800 dark:text-slate-100 group-hover:text-indigo-600 dark:group-hover:text-indigo-400 transition-colors leading-tight pr-3">
                    {{ notify.title }}
                  </p>
                  <p class="text-[10px] text-slate-400 dark:text-slate-500 font-bold uppercase tracking-wider flex-shrink-0 mt-0.5 whitespace-nowrap">
                    {{ timeAgo(notify.createdAt) }}
                  </p>
                </div>
                <div class="text-[13px] text-slate-600 dark:text-slate-400 whitespace-pre-line leading-[1.6]">
                  {{ notify.content }}
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- Footer -->
        <div class="p-4 bg-slate-50/80 dark:bg-slate-900/80 text-center border-t border-slate-200/50 dark:border-white/5 backdrop-blur-md">
          <a href="#" class="inline-flex items-center gap-2 text-[12px] uppercase tracking-widest font-black text-slate-500 dark:text-slate-400 hover:text-indigo-600 dark:hover:text-indigo-400 transition-colors group">
            Xem tất cả lịch sử
            <svg class="w-4 h-4 group-hover:translate-x-1 transition-transform" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 8l4 4m0 0l-4 4m4-4H3"></path></svg>
          </a>
        </div>
      </div>
    </transition>
  </div>
</template>

<style scoped>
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
</style>
