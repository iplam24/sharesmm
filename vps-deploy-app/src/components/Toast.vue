<template>
  <div class="fixed right-4 bottom-4 z-[200] space-y-3 app-region-no-drag">
    <div
      v-for="toast in store.toasts"
      :key="toast.id"
      :class="toastClass(toast.type)"
      class="min-w-[280px] max-w-sm rounded-xl border px-4 py-3 shadow-2xl backdrop-blur animate-fade-in-up flex items-start gap-3"
    >
      <div :class="iconClass(toast.type)" class="w-8 h-8 rounded-lg flex items-center justify-center shrink-0">
        <svg v-if="toast.type === 'success'" xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path><polyline points="22 4 12 14.01 9 11.01"></polyline></svg>
        <svg v-else-if="toast.type === 'error'" xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"></circle><line x1="15" y1="9" x2="9" y2="15"></line><line x1="9" y1="9" x2="15" y2="15"></line></svg>
        <svg v-else xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"></circle><line x1="12" y1="16" x2="12" y2="12"></line><line x1="12" y1="8" x2="12.01" y2="8"></line></svg>
      </div>
      <div class="flex-1 text-sm font-medium">{{ toast.message }}</div>
      <button @click="store.removeToast(toast.id)" class="text-slate-400 hover:text-slate-700 dark:hover:text-white">
        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>
      </button>
    </div>
  </div>
</template>

<script setup>
import { useDashboardStore } from '../stores/useDashboardStore'

const store = useDashboardStore()

const toastClass = (type) => {
  if (type === 'success') return 'bg-emerald-50/95 dark:bg-emerald-950/95 border-emerald-200 dark:border-emerald-500/30 text-emerald-900 dark:text-emerald-100'
  if (type === 'error') return 'bg-red-50/95 dark:bg-red-950/95 border-red-200 dark:border-red-500/30 text-red-900 dark:text-red-100'
  return 'bg-white/95 dark:bg-[#111111]/95 border-slate-200 dark:border-slate-800 text-slate-900 dark:text-white'
}

const iconClass = (type) => {
  if (type === 'success') return 'bg-emerald-600 text-white'
  if (type === 'error') return 'bg-red-600 text-white'
  return 'bg-blue-600 text-white'
}
</script>
