<template>
  <div class="space-y-6 animate-fade-in-up">
    <div class="bg-white dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-2xl p-6 shadow-sm">
      <div class="flex items-center justify-between mb-4">
        <div>
          <h2 class="text-xl font-semibold text-slate-900 dark:text-white flex items-center gap-2">
            <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-blue-600 dark:text-blue-400"><circle cx="12" cy="12" r="10"></circle><polyline points="12 6 12 12 16 14"></polyline></svg>
            Lịch sử triển khai
          </h2>
          <p class="text-sm text-slate-500 mt-1">Xem lại các lần deploy trước và rollback về phiên bản cũ.</p>
        </div>
        <div class="flex items-center gap-2">
          <span v-if="!store.isPremium" class="px-3 py-1 bg-amber-100 dark:bg-amber-500/20 text-amber-700 dark:text-amber-300 rounded-lg text-xs font-bold">
            <svg xmlns="http://www.w3.org/2000/svg" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="inline mr-1"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect><path d="M7 11V7a5 5 0 0 1 10 0v4"></path></svg>
            Rollback yêu cầu Premium
          </span>
          <button :disabled="isLoading" @click="refresh" class="flex items-center gap-2 text-sm font-semibold text-blue-600 dark:text-blue-400 hover:text-blue-700 dark:hover:text-blue-300 transition-colors px-3 py-2 rounded-lg hover:bg-blue-50 dark:hover:bg-blue-900/20 disabled:opacity-50">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" :class="{'animate-spin': isLoading}"><path d="M21 2v6h-6"></path><path d="M3 12a9 9 0 0 1 15-6.7L21 8"></path><path d="M3 22v-6h6"></path><path d="M21 12a9 9 0 0 1-15 6.7L3 16"></path></svg>
            Làm mới
          </button>
        </div>
      </div>

      <div v-if="store.deployHistory.length === 0 && !isLoading" class="text-center py-12">
        <div class="w-16 h-16 bg-slate-100 dark:bg-[#1A1A1A] rounded-full flex items-center justify-center mx-auto mb-4">
          <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-slate-400"><circle cx="12" cy="12" r="10"></circle><polyline points="12 6 12 12 16 14"></polyline></svg>
        </div>
        <p class="text-slate-500 dark:text-slate-400 font-medium">Chưa có lịch sử deploy.</p>
        <p class="text-xs text-slate-400 dark:text-slate-500 mt-1">Các lần deploy sẽ hiển thị tại đây.</p>
      </div>

      <div v-else class="overflow-x-auto">
        <table class="w-full border-collapse">
          <thead>
            <tr class="border-b border-slate-200 dark:border-slate-800 text-left">
              <th class="py-3 px-4 text-xs font-bold text-slate-500 uppercase tracking-wider">Thời gian</th>
              <th class="py-3 px-4 text-xs font-bold text-slate-500 uppercase tracking-wider">Repository</th>
              <th class="py-3 px-4 text-xs font-bold text-slate-500 uppercase tracking-wider">Branch</th>
              <th class="py-3 px-4 text-xs font-bold text-slate-500 uppercase tracking-wider">Trạng thái</th>
              <th class="py-3 px-4 text-xs font-bold text-slate-500 uppercase tracking-wider">Trigger</th>
              <th class="py-3 px-4 text-xs font-bold text-slate-500 uppercase tracking-wider text-right">Thao tác</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-slate-200 dark:divide-white/5">
            <tr v-for="entry in store.deployHistory" :key="entry.id" class="hover:bg-slate-50 dark:hover:bg-white/5 transition-colors">
              <td class="py-3 px-4 text-sm text-slate-600 dark:text-slate-300 font-mono">{{ formatDate(entry.timestamp) }}</td>
              <td class="py-3 px-4 text-sm text-slate-900 dark:text-white font-semibold">{{ entry.repoFullName }}</td>
              <td class="py-3 px-4">
                <span class="px-2 py-0.5 bg-slate-100 dark:bg-[#1A1A1A] text-slate-700 dark:text-slate-300 rounded text-xs font-mono">{{ entry.branch }}</span>
              </td>
              <td class="py-3 px-4">
                <span :class="statusClass(entry.status)" class="px-2.5 py-1 rounded-full text-xs font-bold inline-flex items-center gap-1.5">
                  <span class="w-1.5 h-1.5 rounded-full" :class="statusDot(entry.status)"></span>
                  {{ statusLabel(entry.status) }}
                </span>
              </td>
              <td class="py-3 px-4">
                <span v-if="entry.trigger === 'webhook'" class="px-2 py-0.5 bg-blue-100 dark:bg-blue-500/20 text-blue-700 dark:text-blue-300 rounded text-xs font-semibold">CI/CD</span>
                <span v-else class="px-2 py-0.5 bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-300 rounded text-xs font-semibold">Manual</span>
              </td>
              <td class="py-3 px-4 text-right">
                <button
                  @click="emit('rollback', entry)"
                  :disabled="!store.isPremium || entry.status === 'in_progress'"
                  class="px-3 py-1.5 text-xs font-semibold rounded-lg transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
                  :class="store.isPremium ? 'bg-emerald-600 hover:bg-emerald-500 text-white' : 'bg-slate-200 dark:bg-slate-800 text-slate-500 dark:text-slate-400'"
                  :title="store.isPremium ? 'Rollback về phiên bản này' : 'Yêu cầu gói Premium'"
                >
                  <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="inline mr-1"><path d="M21 12a9 9 0 1 1-9-9c2.52 0 4.93 1 6.74 2.74L21 8"></path><path d="M21 3v5h-5"></path></svg>
                  Rollback
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useDashboardStore } from '../../stores/useDashboardStore'

const store = useDashboardStore()
const emit = defineEmits(['rollback'])
const isLoading = ref(false)

const refresh = async () => {
  isLoading.value = true
  await store.fetchDeployHistory()
  isLoading.value = false
}

const formatDate = (ts) => {
  try {
    return new Date(ts).toLocaleString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit' })
  } catch {
    return ts
  }
}

const statusLabel = (s) => {
  if (s === 'success') return 'Thành công'
  if (s === 'failed') return 'Thất bại'
  if (s === 'in_progress') return 'Đang chạy'
  return s || '—'
}

const statusClass = (s) => {
  if (s === 'success') return 'bg-emerald-50 dark:bg-emerald-500/10 text-emerald-700 dark:text-emerald-300 border border-emerald-200 dark:border-emerald-500/30'
  if (s === 'failed') return 'bg-red-50 dark:bg-red-500/10 text-red-700 dark:text-red-300 border border-red-200 dark:border-red-500/30'
  if (s === 'in_progress') return 'bg-blue-50 dark:bg-blue-500/10 text-blue-700 dark:text-blue-300 border border-blue-200 dark:border-blue-500/30'
  return 'bg-slate-50 dark:bg-slate-800 text-slate-700 dark:text-slate-300 border border-slate-200 dark:border-slate-700'
}

const statusDot = (s) => {
  if (s === 'success') return 'bg-emerald-500'
  if (s === 'failed') return 'bg-red-500'
  if (s === 'in_progress') return 'bg-blue-500 animate-pulse'
  return 'bg-slate-400'
}

onMounted(() => {
  refresh()
})
</script>
