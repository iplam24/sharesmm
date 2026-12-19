<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'

const isExpanded = ref(false)
const notification = ref<{ title: string; desc: string; icon: string } | null>(null)
let timeoutId: any = null

const fakeNotifications = [
  { title: 'Khách Hàng Ẩn Danh', desc: 'Vừa nạp 5,000,000đ', icon: '💰' },
  { title: 'Đơn Hàng Mới', desc: '10,000 Follow TikTok (VIP)', icon: '🚀' },
  { title: 'Tài Khoản Pro', desc: 'Nguyễn Văn A vừa lên cấp VIP', icon: '👑' },
  { title: 'Hệ Thống', desc: 'Đã cập nhật dịch vụ Facebook mới', icon: '⚡' }
]

const triggerRandomNotification = () => {
  const randomNotif = fakeNotifications[Math.floor(Math.random() * fakeNotifications.length)]
  notification.value = randomNotif
  isExpanded.value = true
  
  if (timeoutId) clearTimeout(timeoutId)
  
  // Play subtle sound (using our sound utility if available, but for standalone we just assume sound.ts exists in utils)
  import('../utils/sound').then(({ sound }) => {
    sound.playSciFiBip()
  }).catch(() => {})

  timeoutId = setTimeout(() => {
    isExpanded.value = false
  }, 4000)
}

let intervalId: any = null

onMounted(() => {
  // Trigger randomly every 15-30 seconds
  const scheduleNext = () => {
    const nextTime = 15000 + Math.random() * 15000
    intervalId = setTimeout(() => {
      triggerRandomNotification()
      scheduleNext()
    }, nextTime)
  }
  scheduleNext()
})

onUnmounted(() => {
  if (timeoutId) clearTimeout(timeoutId)
  if (intervalId) clearTimeout(intervalId)
})
</script>

<template>
  <div class="fixed top-4 left-1/2 -translate-x-1/2 z-[9999] pointer-events-none flex justify-center">
    <div 
      class="bg-black text-white rounded-[32px] transition-all duration-500 ease-spring shadow-[0_10px_40px_rgba(0,0,0,0.8)] overflow-hidden flex items-center relative"
      :class="isExpanded ? 'w-[300px] h-[64px] px-4 opacity-100' : 'w-[120px] h-[32px] px-2 opacity-0 lg:opacity-100'"
      style="will-change: width, height"
    >
      <!-- Camera Hole (Idle state) -->
      <div 
        class="absolute left-1/2 top-1/2 -translate-x-1/2 -translate-y-1/2 w-[80px] h-[20px] bg-black rounded-full flex items-center justify-between px-1 transition-opacity duration-300"
        :class="isExpanded ? 'opacity-0' : 'opacity-100'"
      >
        <div class="w-3 h-3 rounded-full bg-slate-800 border border-slate-700/50"></div>
        <div class="w-2 h-2 rounded-full bg-emerald-500 shadow-[0_0_5px_#10b981]"></div>
      </div>

      <!-- Content (Expanded state) -->
      <div 
        class="flex items-center gap-3 w-full transition-opacity duration-300 delay-100"
        :class="isExpanded ? 'opacity-100' : 'opacity-0 hidden'"
      >
        <div class="w-10 h-10 rounded-full bg-gradient-to-tr from-slate-800 to-slate-700 flex items-center justify-center text-xl shadow-inner border border-slate-600/50">
          {{ notification?.icon }}
        </div>
        <div class="flex-1 min-w-0 flex flex-col justify-center">
          <div class="text-[13px] font-bold text-slate-100 truncate">{{ notification?.title }}</div>
          <div class="text-[11px] text-slate-400 truncate">{{ notification?.desc }}</div>
        </div>
        <!-- Sound wave animation -->
        <div class="flex items-end gap-0.5 h-4">
          <div class="w-0.5 bg-emerald-400 rounded-t animate-[wave_1s_ease-in-out_infinite]" style="animation-delay: 0.1s"></div>
          <div class="w-0.5 bg-emerald-400 rounded-t animate-[wave_1.2s_ease-in-out_infinite]" style="animation-delay: 0.2s"></div>
          <div class="w-0.5 bg-emerald-400 rounded-t animate-[wave_0.9s_ease-in-out_infinite]" style="animation-delay: 0.3s"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.ease-spring {
  transition-timing-function: cubic-bezier(0.175, 0.885, 0.32, 1.275);
}
@keyframes wave {
  0%, 100% { height: 2px; }
  50% { height: 16px; }
}
</style>
