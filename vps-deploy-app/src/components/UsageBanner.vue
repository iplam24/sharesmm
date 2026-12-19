<template>
  <div class="mb-6 rounded-2xl border border-blue-200/70 dark:border-blue-500/20 bg-gradient-to-r from-blue-50 via-white to-emerald-50 dark:from-blue-950/30 dark:via-[#111111] dark:to-emerald-950/20 p-4 shadow-sm">
    <div class="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
      <div class="flex items-start gap-3">
        <div class="w-10 h-10 rounded-xl bg-blue-600 text-white flex items-center justify-center shadow-sm shrink-0">
          <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M13 2 3 14h8l-1 8 11-14h-8l1-6Z"></path></svg>
        </div>
        <div>
          <div class="flex items-center gap-2 flex-wrap">
            <h3 class="text-sm font-bold text-slate-900 dark:text-white">Lượt deploy thủ công</h3>
            <span :class="tierClass" class="px-2 py-0.5 rounded-full text-[10px] uppercase font-bold tracking-wide">
              {{ tierLabel }}
            </span>
          </div>
          <p class="text-sm text-slate-600 dark:text-slate-400 mt-1">
            <template v-if="store.tier === 'free'">
              Gói miễn phí còn <strong class="text-blue-600 dark:text-blue-400">{{ store.remainingAutoDeploys }}</strong>/{{ store.dailyAutoDeployLimit }} lượt deploy thủ công hôm nay. CI/CD chỉ mở cho gói Pro/Enterprise.
            </template>
            <template v-else>
              Bạn đang dùng gói {{ tierLabel }}: deploy thủ công không giới hạn, CI/CD và Auto Nginx đã được mở khóa.
            </template>
          </p>
        </div>
      </div>
      <div class="flex items-center gap-3">
        <div v-if="store.tier === 'free'" class="w-36 h-2 rounded-full bg-slate-200 dark:bg-slate-800 overflow-hidden">
          <div class="h-full bg-blue-600 transition-all" :style="{ width: progress + '%' }"></div>
        </div>
        <button @click="store.activeMainTab = 'premium'" class="px-4 py-2 bg-slate-900 hover:bg-slate-800 dark:bg-white dark:hover:bg-slate-200 text-white dark:text-black rounded-xl text-sm font-semibold transition-colors">
          {{ store.tier === 'free' ? 'Nâng cấp' : 'Quản lý gói' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useDashboardStore } from '../stores/useDashboardStore'

const store = useDashboardStore()

const tierLabel = computed(() => {
  if (store.tier === 'enterprise') return 'Enterprise'
  if (store.tier === 'pro') return 'Pro'
  return 'Free'
})

const tierClass = computed(() => {
  if (store.tier === 'enterprise') return 'bg-purple-100 text-purple-700 dark:bg-purple-500/20 dark:text-purple-300'
  if (store.tier === 'pro') return 'bg-emerald-100 text-emerald-700 dark:bg-emerald-500/20 dark:text-emerald-300'
  return 'bg-slate-100 text-slate-700 dark:bg-slate-800 dark:text-slate-300'
})

const progress = computed(() => {
  if (!store.dailyAutoDeployLimit) return 0
  return Math.min(100, (store.dailyAutoDeployUsed / store.dailyAutoDeployLimit) * 100)
})
</script>
