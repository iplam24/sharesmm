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
    const res = await apiClient.get('/public/notifications') // Admin API client có thể gọi API public không? Có, backend không cấm. Nhưng tốt nhất ta vẫn dùng đường dẫn tuyệt đối cho public API nếu cần. Ở backend, public là public. 
    notifications.value = res.data
    
    const lastSeenId = localStorage.getItem('admin_last_seen_notification_id')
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

const clearNotifications = async () => {
  if (confirm('Bạn có chắc chắn muốn xóa toàn bộ thông báo hệ thống không?')) {
    try {
      await apiClient.delete('/admin/system/notifications/clear')
      notifications.value = []
      unreadCount.value = 0
      alert('Đã xóa toàn bộ thông báo thành công!')
    } catch (error) {
      alert('Lỗi xóa thông báo: ' + (error as any).response?.data?.error || 'Unknown error')
    }
  }
}

const toggleDropdown = () => {
  isOpen.value = !isOpen.value
  if (isOpen.value && notifications.value.length > 0) {
    unreadCount.value = 0
    const firstId = notifications.value[0]?.id
    if (firstId !== undefined) {
      localStorage.setItem('admin_last_seen_notification_id', firstId.toString())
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
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>

<template>
  <div class="relative" ref="dropdownRef">
    <button 
      @click.stop="toggleDropdown"
      class="p-2.5 rounded-xl bg-white/5 hover:bg-white/10 text-slate-400 hover:text-white border border-white/10 transition-all relative focus:outline-none"
    >
      <span v-if="unreadCount > 0" class="absolute top-1.5 right-1.5 w-2.5 h-2.5 bg-rose-500 rounded-full border-2 border-[#0b1120] animate-pulse"></span>
      <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9" />
      </svg>
    </button>

    <transition
      enter-active-class="transition ease-out duration-200"
      enter-from-class="opacity-0 scale-95 translate-y-[-10px]"
      enter-to-class="opacity-100 scale-100 translate-y-0"
      leave-active-class="transition ease-in duration-150"
      leave-from-class="opacity-100 scale-100 translate-y-0"
      leave-to-class="opacity-0 scale-95 translate-y-[-10px]"
    >
      <div 
        v-if="isOpen" 
        class="absolute right-0 mt-3 w-80 sm:w-96 bg-[#0f172a] rounded-2xl shadow-[0_10px_40px_rgba(0,0,0,0.8)] border border-slate-700 z-50 overflow-hidden"
      >
        <div class="px-4 py-3 border-b border-slate-700/50 flex justify-between items-center bg-slate-800/50">
          <h3 class="text-sm font-bold text-white">Thông báo hệ thống</h3>
          <div class="flex gap-3">
            <span class="text-xs text-indigo-400 cursor-pointer hover:text-indigo-300 transition-colors" @click="fetchNotifications">Làm mới</span>
            <span class="text-xs text-rose-400 cursor-pointer hover:text-rose-300 transition-colors" @click="clearNotifications">Xóa tất cả</span>
          </div>
        </div>
        
        <div class="max-h-96 overflow-y-auto custom-scrollbar">
          <div v-if="notifications.length === 0" class="p-6 text-center text-slate-500 text-sm">
            Không có thông báo nào.
          </div>
          
          <div 
            v-else
            v-for="notify in notifications" 
            :key="notify.id"
            class="p-4 border-b border-slate-700/30 hover:bg-slate-800/80 transition-colors cursor-pointer"
          >
            <div class="flex items-start gap-3">
              <div class="w-8 h-8 rounded-full flex-shrink-0 flex items-center justify-center bg-indigo-500/20 text-indigo-400">
                <svg v-if="notify.type === 'SERVICE_UPDATE'" class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path></svg>
                <svg v-else class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
              </div>
              
              <div class="flex-1 min-w-0">
                <p class="text-sm font-semibold text-slate-200 truncate">
                  {{ notify.title }}
                </p>
                <div class="text-xs text-slate-400 mt-1 whitespace-pre-line leading-relaxed">
                  {{ notify.content }}
                </div>
                <p class="text-[11px] text-slate-500 mt-2 font-medium">
                  {{ timeAgo(notify.createdAt) }}
                </p>
              </div>
            </div>
          </div>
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
  background: #475569;
  border-radius: 4px;
}
</style>
