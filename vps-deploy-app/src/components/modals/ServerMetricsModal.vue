<template>
  <div class="fixed inset-0 z-[60] flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm animate-fade-in" @click.self="emit('close')">
    <div class="bg-white dark:bg-[#111111] border border-slate-200 dark:border-slate-800 rounded-2xl shadow-2xl w-full max-w-lg overflow-hidden animate-scale-in">
      <div class="px-6 py-4 border-b border-slate-100 dark:border-slate-800 flex justify-between items-center bg-slate-50 dark:bg-[#0A0A0A]">
        <div class="flex items-center gap-3">
          <div class="w-10 h-10 rounded-xl bg-emerald-100 dark:bg-emerald-500/10 flex items-center justify-center">
            <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="text-emerald-600 dark:text-emerald-400"><rect x="4" y="4" width="16" height="16" rx="2" ry="2"></rect><rect x="9" y="9" width="6" height="6"></rect></svg>
          </div>
          <div>
            <h3 class="text-lg font-bold text-slate-900 dark:text-white">{{ server?.name || server?.user + '@' + server?.ip }}</h3>
            <p class="text-xs text-slate-500 font-mono">{{ server?.user }}@{{ server?.ip }}</p>
          </div>
        </div>
        <button @click="emit('close')" class="text-slate-400 hover:text-slate-600 dark:hover:text-slate-200">
          <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>
        </button>
      </div>

      <div class="p-6 space-y-4">
        <div v-if="loading" class="text-center py-12">
          <svg class="animate-spin h-10 w-10 text-blue-600 dark:text-blue-400 mx-auto mb-3" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>
          <p class="text-sm text-slate-500">Đang tải metrics...</p>
        </div>

        <div v-else-if="error" class="p-4 bg-red-50 dark:bg-red-900/10 border border-red-200 dark:border-red-500/30 rounded-xl text-sm text-red-700 dark:text-red-300">
          {{ error }}
        </div>

        <template v-else-if="metrics">
          <div class="grid grid-cols-2 gap-3">
            <!-- CPU -->
            <div class="bg-slate-50 dark:bg-[#0A0A0A] border border-slate-200 dark:border-slate-800 rounded-xl p-4">
              <div class="flex items-center justify-between mb-2">
                <span class="text-xs font-bold text-slate-500 uppercase tracking-wide">CPU</span>
                <span :class="metricTextClass('cpu', 60, 80)" class="text-xl font-bold">
                  {{ formatPercent('cpu') }}
                </span>
              </div>
              <div class="w-full h-2 bg-slate-200 dark:bg-slate-800 rounded-full overflow-hidden">
                <div :class="metricBarClass('cpu', 60, 80)" class="h-full transition-all" :style="{ width: percentWidth('cpu') }"></div>
              </div>
            </div>

            <!-- RAM -->
            <div class="bg-slate-50 dark:bg-[#0A0A0A] border border-slate-200 dark:border-slate-800 rounded-xl p-4">
              <div class="flex items-center justify-between mb-2">
                <span class="text-xs font-bold text-slate-500 uppercase tracking-wide">RAM</span>
                <span :class="metricTextClass('ram', 65, 85)" class="text-xl font-bold">
                  {{ formatPercent('ram') }}
                </span>
              </div>
              <div class="w-full h-2 bg-slate-200 dark:bg-slate-800 rounded-full overflow-hidden">
                <div :class="metricBarClass('ram', 65, 85)" class="h-full transition-all" :style="{ width: percentWidth('ram') }"></div>
              </div>
            </div>

            <!-- Disk -->
            <div class="bg-slate-50 dark:bg-[#0A0A0A] border border-slate-200 dark:border-slate-800 rounded-xl p-4">
              <div class="flex items-center justify-between mb-2">
                <span class="text-xs font-bold text-slate-500 uppercase tracking-wide">Disk</span>
                <span :class="metricTextClass('disk', 75, 90)" class="text-xl font-bold">
                  {{ formatPercent('disk') }}
                </span>
              </div>
              <div class="w-full h-2 bg-slate-200 dark:bg-slate-800 rounded-full overflow-hidden">
                <div :class="metricBarClass('disk', 75, 90)" class="h-full transition-all" :style="{ width: percentWidth('disk') }"></div>
              </div>
            </div>

            <!-- Uptime -->
            <div class="bg-slate-50 dark:bg-[#0A0A0A] border border-slate-200 dark:border-slate-800 rounded-xl p-4">
              <div class="text-xs font-bold text-slate-500 uppercase tracking-wide mb-2">Uptime</div>
              <div class="text-slate-900 dark:text-white font-mono text-lg font-bold">
                {{ formatUptime(metrics.uptime) }}
              </div>
            </div>
          </div>

          <div class="bg-blue-50 dark:bg-blue-900/10 border border-blue-200 dark:border-blue-500/30 rounded-xl p-3 text-xs text-blue-900 dark:text-blue-200">
            <strong>Refresh:</strong> Metrics được cập nhật mỗi lần bạn mở modal.
          </div>

          <div v-if="store.tier !== 'enterprise'" class="bg-amber-50 dark:bg-amber-900/10 border border-amber-200 dark:border-amber-500/30 rounded-xl p-3 text-xs text-amber-800 dark:text-amber-300">
            <strong>Auto-refresh & theo dõi real-time</strong> chỉ khả dụng với gói Enterprise.
          </div>
        </template>

        <div class="flex gap-3 pt-2">
          <button type="button" @click="emit('close')" class="flex-1 px-5 py-2.5 text-sm font-medium text-slate-600 bg-slate-100 hover:bg-slate-200 dark:bg-slate-800 dark:hover:bg-slate-700 dark:text-slate-200 rounded-lg transition-colors">
            Đóng
          </button>
          <button type="button" @click="loadMetrics" class="px-5 py-2.5 bg-blue-600 hover:bg-blue-500 text-white text-sm font-semibold rounded-lg transition-colors">
            <svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="inline mr-1"><path d="M21 12a9 9 0 1 1-9-9c2.52 0 4.93 1 6.74 2.74L21 8"></path><path d="M21 3v5h-5"></path></svg>
            Tải lại
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useDashboardStore } from '../../stores/useDashboardStore'

const props = defineProps({
  server: { type: Object, required: true }
})
const emit = defineEmits(['close'])

const store = useDashboardStore()
const metrics = ref(null)
const loading = ref(false)
const error = ref(null)

const loadMetrics = async () => {
  if (!props.server?.id) {
    metrics.value = null
    error.value = 'Không có ID máy chủ'
    return
  }
  loading.value = true
  error.value = null
  metrics.value = null
  try {
    metrics.value = await store.fetchServerMetrics(props.server.id)
  } catch (e) {
    error.value = e.message || 'Không thể tải metrics'
  } finally {
    loading.value = false
  }
}

const getMetricValue = (key) => {
  const value = Number(metrics.value?.[key])
  return Number.isFinite(value) ? value : null
}

const formatPercent = (key) => {
  const value = getMetricValue(key)
  return value === null ? '—' : `${value}%`
}

const percentWidth = (key) => `${getMetricValue(key) ?? 0}%`

const metricTextClass = (key, warnAt, dangerAt) => {
  const value = getMetricValue(key)
  if (value === null) return 'text-slate-500'
  if (value > dangerAt) return 'text-red-600'
  if (value > warnAt) return 'text-amber-600'
  return 'text-emerald-600'
}

const metricBarClass = (key, warnAt, dangerAt) => {
  const value = getMetricValue(key)
  if (value === null) return 'bg-slate-400'
  if (value > dangerAt) return 'bg-red-500'
  if (value > warnAt) return 'bg-amber-500'
  return 'bg-emerald-500'
}

const formatUptime = (seconds) => {
  const value = Number(seconds)
  if (!Number.isFinite(value)) return '—'
  const days = Math.floor(value / 86400)
  const hours = Math.floor((value % 86400) / 3600)
  const minutes = Math.floor((value % 3600) / 60)
  if (days > 0) return `${days}d ${hours}h ${minutes}m`
  if (hours > 0) return `${hours}h ${minutes}m`
  return `${minutes}m`
}

onMounted(() => {
  loadMetrics()
})
</script>
