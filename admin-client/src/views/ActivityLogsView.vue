<script setup lang="ts">
import { onMounted } from 'vue'
import { useLogs } from '../composables/useLogs'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/vi'

dayjs.extend(relativeTime)
dayjs.locale('vi')

const { logs, loading, error, fetchLogs } = useLogs()

const getActionColor = (action: string) => {
  if (action.includes('ADD') || action.includes('ENABLE') || action.includes('CREATE')) return 'text-emerald-400 bg-emerald-500/10 border-emerald-500/20'
  if (action.includes('DEDUCT') || action.includes('DISABLE') || action.includes('DELETE')) return 'text-rose-400 bg-rose-500/10 border-rose-500/20'
  if (action.includes('UPDATE') || action.includes('EDIT')) return 'text-indigo-400 bg-indigo-500/10 border-indigo-500/20'
  return 'text-slate-400 bg-white/5 border-white/10'
}

onMounted(() => {
  fetchLogs()
})
</script>

<template>
  <div class="space-y-6">
    <!-- Header Section -->
    <div class="bg-white/[0.02] backdrop-blur-2xl p-6 rounded-3xl border border-white/5 flex flex-col md:flex-row justify-between items-start md:items-center gap-6 relative overflow-hidden shadow-[0_8px_30px_rgba(0,0,0,0.12)]">
      <div class="absolute top-0 right-0 w-64 h-64 bg-fuchsia-500/10 rounded-full blur-[100px] pointer-events-none -translate-y-1/2 translate-x-1/2"></div>
      
      <div>
        <h3 class="text-2xl font-black text-white flex items-center gap-3 tracking-tight">
          <span class="p-2.5 bg-fuchsia-500/20 text-fuchsia-400 rounded-xl border border-fuchsia-500/30">📝</span> 
          System Logs
        </h3>
        <p class="text-sm text-slate-400 mt-2 font-medium">Giám sát toàn bộ hoạt động của Admin và Hệ thống.</p>
      </div>

      <button @click="fetchLogs(0)" :disabled="loading" class="px-6 py-3 bg-white/[0.02] hover:bg-white/10 text-white font-bold rounded-xl border border-white/10 transition-all flex items-center justify-center gap-2 group">
        <svg xmlns="http://www.w3.org/2000/svg" :class="['h-5 w-5 transition-transform duration-500', loading ? 'animate-spin' : 'group-hover:rotate-180']" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" /></svg>
        {{ loading ? 'Đang tải...' : 'Làm mới' }}
      </button>
    </div>

    <!-- Error -->
    <div v-if="error" class="p-4 bg-rose-500/10 border border-rose-500/20 rounded-2xl text-rose-400 text-sm font-bold">
      {{ error }}
    </div>

    <!-- Timeline / Data Table -->
    <div class="bg-white/[0.02] backdrop-blur-2xl rounded-3xl border border-white/5 overflow-hidden shadow-[0_8px_30px_rgba(0,0,0,0.12)]">
      <div class="overflow-x-auto custom-scrollbar p-6">
        <div v-if="logs?.content?.length === 0" class="p-16 text-center text-slate-500">
          <div class="flex flex-col items-center justify-center">
            <span class="text-4xl opacity-50 mb-4">📭</span>
            <p class="font-bold text-lg text-slate-400">CHƯA CÓ LỊCH SỬ NÀO</p>
          </div>
        </div>
        
        <div class="space-y-6 relative before:absolute before:inset-0 before:ml-5 before:-translate-x-px md:before:mx-auto md:before:translate-x-0 before:h-full before:w-0.5 before:bg-gradient-to-b before:from-transparent before:via-white/10 before:to-transparent">
          
          <div v-for="log in logs?.content" :key="log.id" class="relative flex items-center justify-between md:justify-normal md:odd:flex-row-reverse group is-active">
            <!-- Icon -->
            <div class="flex items-center justify-center w-10 h-10 rounded-full border-4 border-[#0b1120] bg-fuchsia-500/20 text-fuchsia-400 shrink-0 md:order-1 md:group-odd:-translate-x-1/2 md:group-even:translate-x-1/2 shadow-[0_0_15px_rgba(217,70,239,0.2)] z-10">
              <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 10V3L4 14h7v7l9-11h-7z" /></svg>
            </div>
            
            <!-- Card -->
            <div class="w-[calc(100%-4rem)] md:w-[calc(50%-3rem)] p-4 rounded-2xl bg-white/[0.02] border border-white/5 hover:bg-white/[0.04] transition-colors shadow-sm relative">
              <div class="flex items-center justify-between mb-2">
                <span class="text-xs font-black text-white bg-white/10 px-2 py-0.5 rounded-md">{{ log.username }}</span>
                <span class="text-[10px] font-bold text-slate-500">{{ dayjs(log.createdAt).fromNow() }}</span>
              </div>
              <div :class="['inline-block mb-3 px-2.5 py-1 text-[10px] font-black uppercase tracking-widest rounded-lg border', getActionColor(log.action)]">
                {{ log.action }}
              </div>
              <div class="text-sm font-medium text-slate-300 leading-relaxed">
                {{ log.details }}
              </div>
              <div class="mt-2 text-[10px] text-slate-500 font-mono">
                {{ dayjs(log.createdAt).format('DD/MM/YYYY HH:mm:ss') }}
              </div>
            </div>
          </div>

        </div>
      </div>
    </div>

    <!-- Phân trang -->
    <div class="p-4 border border-white/5 rounded-3xl flex flex-col sm:flex-row justify-between items-center gap-4 bg-white/[0.02] backdrop-blur-2xl">
      <span class="text-sm text-slate-400 font-bold tracking-wide">Trang <span class="text-white bg-white/10 px-2 py-0.5 rounded-md mx-1">{{ (logs?.number || 0) + 1 }}</span> / {{ logs?.totalPages || 1 }}</span>
      <div class="flex gap-2 w-full sm:w-auto">
        <button @click="fetchLogs(logs.number - 1)" :disabled="!logs || logs.number === 0" class="flex-1 sm:flex-none px-5 py-2.5 border border-white/10 rounded-xl bg-white/5 hover:bg-white/10 disabled:opacity-30 disabled:cursor-not-allowed text-sm font-black text-slate-300 transition-all uppercase tracking-wider">« P</button>
        <button @click="fetchLogs(logs.number + 1)" :disabled="!logs || logs.number >= (logs.totalPages - 1) || logs.totalPages === 0" class="flex-1 sm:flex-none px-5 py-2.5 border border-white/10 rounded-xl bg-white/5 hover:bg-white/10 disabled:opacity-30 disabled:cursor-not-allowed text-sm font-black text-slate-300 transition-all uppercase tracking-wider">N »</button>
      </div>
    </div>
  </div>
</template>
