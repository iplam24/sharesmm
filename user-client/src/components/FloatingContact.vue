<script setup lang="ts">
import { ref } from 'vue'
import { globalConfigs } from '../composables/usePublicConfigs'

const isOpen = ref(false)
</script>

<template>
  <div class="fixed bottom-6 right-6 z-[99] flex flex-col items-center gap-3">
    <!-- Expandable contact list -->
    <div class="flex flex-col gap-3 transition-all duration-300 transform origin-bottom"
         :class="isOpen ? 'scale-100 opacity-100 translate-y-0' : 'scale-75 opacity-0 translate-y-4 pointer-events-none'">
      
      <!-- Telegram -->
      <a 
        v-if="globalConfigs.CONTACT_TELEGRAM"
        :href="globalConfigs.CONTACT_TELEGRAM" 
        target="_blank"
        class="group relative w-12 h-12 bg-[#229ED9] rounded-full flex items-center justify-center text-white shadow-lg hover:scale-110 hover:shadow-[0_0_15px_rgba(34,158,217,0.8)] transition-all duration-300"
      >
        <svg class="w-6 h-6 relative z-10" fill="currentColor" viewBox="0 0 24 24"><path d="M12 0C5.373 0 0 5.373 0 12s5.373 12 12 12 12-5.373 12-12S18.627 0 12 0zm5.562 8.161c-.18.717-.962 4.084-1.362 5.411-.168.56-.505 1.247-1.111 1.247-.643 0-1.115-.461-1.782-.897-1.042-.68-1.633-1.096-2.646-1.764-1.165-.768-.41-1.192.203-1.826.16-.163 2.953-2.709 3.008-2.94.007-.033.013-.153-.058-.216-.071-.063-.178-.042-.256-.024-.11.026-1.859 1.183-5.253 3.475-.497.342-.947.509-1.352.5-.427-.009-1.25-.241-1.862-.44-.751-.243-1.348-.372-1.295-.785.027-.215.324-.436.892-.662 3.498-1.524 5.83-2.529 6.998-3.014 3.332-1.386 4.025-1.627 4.476-1.635.099-.002.321.023.465.14.12.098.153.234.166.331.015.098.031.318.019.499z"/></svg>
        <span class="absolute right-full mr-4 px-3 py-1.5 bg-slate-900 dark:bg-slate-800 text-white text-xs font-bold rounded-lg shadow-md opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none whitespace-nowrap uppercase tracking-wider">
          Telegram
        </span>
      </a>

      <!-- Zalo -->
      <a 
        v-if="globalConfigs.CONTACT_ZALO"
        :href="globalConfigs.CONTACT_ZALO" 
        target="_blank"
        class="group relative w-12 h-12 bg-white rounded-full flex items-center justify-center shadow-lg hover:scale-110 hover:shadow-[0_0_15px_rgba(255,255,255,0.8)] transition-all duration-300"
      >
        <img src="https://upload.wikimedia.org/wikipedia/commons/thumb/9/91/Icon_of_Zalo.svg/1200px-Icon_of_Zalo.svg.png" class="w-8 h-8 object-contain relative z-10" alt="Zalo" />
        <span class="absolute right-full mr-4 px-3 py-1.5 bg-slate-900 dark:bg-slate-800 text-white text-xs font-bold rounded-lg shadow-md opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none whitespace-nowrap uppercase tracking-wider">
          Zalo
        </span>
      </a>

      <!-- Facebook -->
      <a 
        v-if="globalConfigs.CONTACT_FACEBOOK"
        :href="globalConfigs.CONTACT_FACEBOOK" 
        target="_blank"
        class="group relative w-12 h-12 bg-[#1877F2] rounded-full flex items-center justify-center text-white shadow-lg hover:scale-110 hover:shadow-[0_0_15px_rgba(24,119,242,0.8)] transition-all duration-300"
      >
        <svg class="w-7 h-7 relative z-10" fill="currentColor" viewBox="0 0 24 24"><path d="M24 12.073c0-6.627-5.373-12-12-12s-12 5.373-12 12c0 5.99 4.388 10.954 10.125 11.854v-8.385H7.078v-3.469h3.047V9.43c0-3.007 1.792-4.669 4.533-4.669 1.312 0 2.686.235 2.686.235v2.953H15.83c-1.491 0-1.956.925-1.956 1.874v2.25h3.328l-.532 3.469h-2.796v8.385C19.612 23.027 24 18.062 24 12.073z"/></svg>
        <span class="absolute right-full mr-4 px-3 py-1.5 bg-slate-900 dark:bg-slate-800 text-white text-xs font-bold rounded-lg shadow-md opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none whitespace-nowrap uppercase tracking-wider">
          Facebook
        </span>
      </a>

      <!-- Phone -->
      <a 
        v-if="globalConfigs.CONTACT_PHONE"
        :href="'tel:' + globalConfigs.CONTACT_PHONE" 
        class="group relative w-12 h-12 bg-emerald-500 rounded-full flex items-center justify-center text-white shadow-lg hover:scale-110 hover:shadow-[0_0_15px_rgba(16,185,129,0.8)] transition-all duration-300"
      >
        <svg class="w-6 h-6 relative z-10" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 5a2 2 0 012-2h3.28a1 1 0 01.948.684l1.498 4.493a1 1 0 01-.502 1.21l-2.257 1.13a11.042 11.042 0 005.516 5.516l1.13-2.257a1 1 0 011.21-.502l4.493 1.498a1 1 0 01.684.949V19a2 2 0 01-2 2h-1C9.716 21 3 14.284 3 6V5z"></path></svg>
        <span class="absolute right-full mr-4 px-3 py-1.5 bg-slate-900 dark:bg-slate-800 text-white text-xs font-bold rounded-lg shadow-md opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none whitespace-nowrap uppercase tracking-wider">
          {{ globalConfigs.CONTACT_PHONE }}
        </span>
      </a>
    </div>

    <!-- Main Toggle Button -->
    <button 
      @click="isOpen = !isOpen"
      class="w-14 h-14 bg-gradient-to-r from-blue-600 via-purple-600 to-pink-500 rounded-full flex items-center justify-center text-white shadow-[0_0_20px_rgba(139,92,246,0.6)] hover:shadow-[0_0_25px_rgba(139,92,246,0.9)] hover:scale-105 transition-all duration-300 relative before:absolute before:inset-0 before:rounded-full before:animate-[ping_2.5s_infinite] before:bg-purple-500/40 z-20 outline-none"
      :class="isOpen ? 'rotate-135' : ''"
    >
      <!-- Chat icon (rendered when closed) -->
      <svg v-if="!isOpen" class="w-7 h-7 relative z-10 transition-all duration-300" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z"></path>
      </svg>
      <!-- Close icon (rendered when open) -->
      <span v-else class="text-2xl font-bold transition-all duration-300 select-none relative z-10">✕</span>
    </button>
  </div>
</template>

<style scoped>
.rotate-135 {
  transform: rotate(135deg);
}
</style>
