<script setup lang="ts">
import { ref, onMounted } from 'vue'
import apiClient from '../services/apiClient'
import VueApexCharts from 'vue3-apexcharts'

const stats = ref({
  totalUsers: 0,
  totalOrders: 0,
  activeServices: 0,
  totalRevenue: 0,
  chartLabels: [],
  chartData: []
})
const loading = ref(true)

const fetchStats = async () => {
  try {
    const res = await apiClient.get('/admin/dashboard/stats')
    stats.value = res.data
    
    chartSeries.value = [{
      name: 'Doanh thu (VNĐ)',
      data: res.data.chartData
    }]
    chartOptions.value = {
      ...chartOptions.value,
      xaxis: { ...chartOptions.value.xaxis, categories: res.data.chartLabels }
    }
  } catch (error) {
    console.error('Failed to load dashboard stats', error)
  } finally {
    loading.value = false
  }
}

const chartSeries = ref([{
  name: 'Doanh thu',
  data: []
}])

const chartOptions = ref<any>({
  chart: {
    type: 'area' as const,
    fontFamily: "'Plus Jakarta Sans', 'Inter', sans-serif",
    toolbar: { show: false },
    background: 'transparent',
    animations: {
      enabled: true,
      easing: 'easeinout',
      speed: 1000,
      dynamicAnimation: { enabled: true, speed: 500 }
    },
    dropShadow: {
      enabled: true,
      top: 15,
      left: 0,
      blur: 15,
      color: '#38bdf8', // Light blue shadow
      opacity: 0.2
    }
  },
  colors: ['#0ea5e9'], // Sky 500
  fill: {
    type: 'gradient',
    gradient: {
      shadeIntensity: 1,
      opacityFrom: 0.4,
      opacityTo: 0.0,
      stops: [0, 100]
    }
  },
  dataLabels: { enabled: false },
  stroke: { curve: 'smooth', width: 4 },
  xaxis: {
    categories: [],
    axisBorder: { show: false },
    axisTicks: { show: false },
    labels: { style: { colors: '#64748b', fontSize: '12px', fontWeight: 600 } },
    crosshairs: {
      show: true,
      position: 'back',
      stroke: { color: '#334155', width: 1, dashArray: 3 }
    }
  },
  yaxis: {
    labels: {
      style: { colors: '#64748b', fontSize: '12px', fontWeight: 600 },
      formatter: (value: number) => {
        if (value >= 1000000) return (value / 1000000).toFixed(1) + 'M'
        if (value >= 1000) return (value / 1000).toFixed(1) + 'K'
        return value
      }
    }
  },
  grid: {
    borderColor: 'rgba(255, 255, 255, 0.03)',
    strokeDashArray: 5,
    yaxis: { lines: { show: true } },
    xaxis: { lines: { show: false } },
    padding: { top: 0, right: 0, bottom: 0, left: 10 }
  },
  theme: { mode: 'dark' },
  tooltip: {
    theme: 'dark',
    y: { formatter: (val: number) => val.toLocaleString() + ' VNĐ' }
  }
})

onMounted(() => {
  fetchStats()
})
</script>

<template>
  <div class="bg-[#030712] text-slate-300 min-h-[calc(100vh-8rem)] rounded-[2rem] md:rounded-[3rem] p-4 md:p-8 lg:p-12 shadow-[0_0_50px_rgba(0,0,0,0.5)] relative overflow-hidden -mt-2 lg:-mt-4 border border-white/5">
    
    <!-- Ultimate Ambient Light System -->
    <div class="absolute top-0 left-1/4 w-[600px] h-[600px] bg-sky-500/10 rounded-full blur-[150px] pointer-events-none mix-blend-screen"></div>
    <div class="absolute bottom-1/4 right-0 w-[500px] h-[500px] bg-fuchsia-600/10 rounded-full blur-[150px] pointer-events-none mix-blend-screen"></div>
    <div class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-full h-full bg-[radial-gradient(ellipse_at_center,_var(--tw-gradient-stops))] from-transparent via-[#030712]/80 to-[#030712] pointer-events-none z-0"></div>

    <div v-if="loading" class="absolute inset-0 z-50 bg-[#030712]/90 backdrop-blur-md flex flex-col items-center justify-center gap-4">
      <div class="relative w-20 h-20">
        <div class="absolute inset-0 border-4 border-sky-500/20 rounded-full"></div>
        <div class="absolute inset-0 border-4 border-sky-500 border-t-transparent rounded-full animate-spin"></div>
        <div class="absolute inset-0 bg-sky-500/10 rounded-full blur-xl animate-pulse"></div>
      </div>
      <p class="text-sky-400 font-medium tracking-widest text-sm uppercase">Initializing Core...</p>
    </div>

    <div class="relative z-10 w-full max-w-[1600px] mx-auto">
      
      <!-- Top Navigation / Header -->
      <header class="flex flex-col md:flex-row justify-between items-start md:items-center gap-6 mb-12">
        <div>
          <div class="inline-flex items-center gap-2 px-4 py-1.5 rounded-full bg-white/5 border border-white/5 backdrop-blur-xl mb-6 hover:bg-white/10 transition-colors cursor-default">
            <span class="relative flex h-2.5 w-2.5">
              <span class="animate-ping absolute inline-flex h-full w-full rounded-full bg-sky-400 opacity-75"></span>
              <span class="relative inline-flex rounded-full h-2.5 w-2.5 bg-sky-500"></span>
            </span>
            <span class="text-xs font-bold text-sky-100 tracking-widest uppercase">System Operational</span>
          </div>
          <h1 class="text-4xl md:text-5xl lg:text-6xl font-black text-white tracking-tighter mb-4 leading-tight">
            TỔNG QUAN <br /> <span class="text-transparent bg-clip-text bg-gradient-to-r from-sky-400 via-indigo-400 to-fuchsia-400">HỆ THỐNG</span>
          </h1>
        </div>
        
        <button @click="fetchStats" class="group relative px-6 py-3 bg-white/5 backdrop-blur-xl border border-white/10 rounded-2xl overflow-hidden shadow-lg transition-all hover:scale-105 active:scale-95">
          <div class="absolute inset-0 bg-gradient-to-r from-sky-500/20 to-fuchsia-500/20 opacity-0 group-hover:opacity-100 transition-opacity duration-500"></div>
          <div class="relative flex items-center gap-2 text-white font-medium">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 group-hover:rotate-180 transition-transform duration-700" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" /></svg>
            Làm mới dữ liệu
          </div>
        </button>
      </header>

      <!-- Bento Grid Layout -->
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-6">
        
        <!-- Doanh Thu (Large Card) -->
        <div class="lg:col-span-2 bg-gradient-to-br from-white/[0.05] to-transparent p-[1px] rounded-[2rem] overflow-hidden group">
          <div class="bg-[#0f172a]/80 backdrop-blur-2xl w-full h-full rounded-[2rem] p-8 flex flex-col justify-between relative overflow-hidden">
            <div class="absolute inset-0 bg-gradient-to-br from-emerald-500/10 to-transparent opacity-0 group-hover:opacity-100 transition-duration-700"></div>
            
            <div class="relative z-10 flex justify-between items-start">
              <div>
                <p class="text-slate-400 font-semibold tracking-wider text-sm uppercase mb-2">Tổng Doanh Thu</p>
                <div class="flex items-baseline gap-2">
                  <h3 class="text-4xl md:text-5xl font-black text-white tracking-tight">{{ Number(stats.totalRevenue).toLocaleString() }}</h3>
                  <span class="text-2xl text-emerald-400 font-bold">VNĐ</span>
                </div>
              </div>
              <div class="w-14 h-14 rounded-2xl bg-gradient-to-br from-emerald-400/20 to-emerald-600/20 border border-emerald-500/20 flex items-center justify-center text-emerald-400 shadow-[0_0_30px_rgba(16,185,129,0.2)]">
                <svg xmlns="http://www.w3.org/2000/svg" class="h-7 w-7" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>
              </div>
            </div>
            
            <div class="relative z-10 mt-8">
              <div class="w-full bg-slate-800/50 rounded-full h-2 mb-2 overflow-hidden">
                <div class="bg-gradient-to-r from-emerald-400 to-teal-400 h-2 rounded-full w-[85%] shadow-[0_0_10px_rgba(52,211,153,0.5)]"></div>
              </div>
              <p class="text-xs text-slate-400 font-medium">+15% so với tuần trước</p>
            </div>
          </div>
        </div>

        <!-- Đơn Hàng -->
        <div class="bg-gradient-to-br from-white/[0.05] to-transparent p-[1px] rounded-[2rem] overflow-hidden group">
          <div class="bg-[#0f172a]/80 backdrop-blur-2xl w-full h-full rounded-[2rem] p-8 flex flex-col justify-between relative overflow-hidden">
            <div class="absolute inset-0 bg-gradient-to-br from-fuchsia-500/10 to-transparent opacity-0 group-hover:opacity-100 transition-duration-700"></div>
            <div class="relative z-10">
              <div class="w-12 h-12 rounded-xl bg-gradient-to-br from-fuchsia-400/20 to-fuchsia-600/20 border border-fuchsia-500/20 flex items-center justify-center text-fuchsia-400 mb-6">
                <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z" /></svg>
              </div>
              <p class="text-slate-400 font-semibold tracking-wider text-xs uppercase mb-1">Tổng Đơn Hàng</p>
              <h3 class="text-3xl font-black text-white tracking-tight">{{ stats.totalOrders.toLocaleString() }}</h3>
            </div>
          </div>
        </div>

        <!-- Khách Hàng -->
        <div class="bg-gradient-to-br from-white/[0.05] to-transparent p-[1px] rounded-[2rem] overflow-hidden group">
          <div class="bg-[#0f172a]/80 backdrop-blur-2xl w-full h-full rounded-[2rem] p-8 flex flex-col justify-between relative overflow-hidden">
            <div class="absolute inset-0 bg-gradient-to-br from-sky-500/10 to-transparent opacity-0 group-hover:opacity-100 transition-duration-700"></div>
            <div class="relative z-10">
              <div class="w-12 h-12 rounded-xl bg-gradient-to-br from-sky-400/20 to-sky-600/20 border border-sky-500/20 flex items-center justify-center text-sky-400 mb-6">
                <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z" /></svg>
              </div>
              <p class="text-slate-400 font-semibold tracking-wider text-xs uppercase mb-1">Khách Hàng</p>
              <h3 class="text-3xl font-black text-white tracking-tight">{{ stats.totalUsers.toLocaleString() }}</h3>
            </div>
          </div>
        </div>
      </div>

      <!-- Bottom Grid -->
      <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
        
        <!-- Main Chart -->
        <div class="lg:col-span-2 bg-gradient-to-br from-white/[0.05] to-transparent p-[1px] rounded-[2rem] overflow-hidden group">
          <div class="bg-[#0f172a]/80 backdrop-blur-2xl w-full h-full rounded-[2rem] p-6 md:p-8 flex flex-col relative">
            <div class="flex justify-between items-center mb-8">
              <h3 class="text-xl font-bold text-white flex items-center gap-3">
                <span class="w-2 h-6 bg-gradient-to-b from-sky-400 to-indigo-500 rounded-full"></span>
                Tăng Trưởng Doanh Thu
              </h3>
              <div class="px-4 py-1.5 bg-white/5 rounded-lg border border-white/5 text-sm font-medium text-slate-300">
                7 Ngày Qua
              </div>
            </div>
            
            <div class="w-full h-[350px] md:h-[400px] relative z-10">
              <VueApexCharts v-if="!loading && stats.chartLabels.length > 0" type="area" height="100%" :options="chartOptions" :series="chartSeries" />
              <div v-else class="w-full h-full flex flex-col items-center justify-center text-slate-500 gap-4">
                <div class="w-8 h-8 border-2 border-slate-600 border-t-slate-400 rounded-full animate-spin"></div>
                <p>Đang tải dữ liệu biểu đồ...</p>
              </div>
            </div>
          </div>
        </div>

        <!-- Dịch Vụ Hoạt Động & Mini Stats -->
        <div class="flex flex-col gap-6">
          <div class="flex-1 bg-gradient-to-br from-white/[0.05] to-transparent p-[1px] rounded-[2rem] overflow-hidden group">
            <div class="bg-[#0f172a]/80 backdrop-blur-2xl w-full h-full rounded-[2rem] p-8 flex flex-col items-center justify-center text-center relative overflow-hidden">
              <div class="absolute inset-0 bg-[radial-gradient(circle_at_center,_var(--tw-gradient-stops))] from-amber-500/10 to-transparent opacity-0 group-hover:opacity-100 transition-duration-700"></div>
              
              <div class="relative z-10 w-24 h-24 rounded-[2rem] bg-gradient-to-br from-amber-400/20 to-orange-500/20 border border-amber-500/30 flex items-center justify-center text-amber-400 shadow-[0_0_50px_rgba(245,158,11,0.2)] mb-6 transform group-hover:scale-110 transition-transform duration-500">
                <svg xmlns="http://www.w3.org/2000/svg" class="h-12 w-12" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M13 10V3L4 14h7v7l9-11h-7z" /></svg>
              </div>
              <h3 class="text-5xl font-black text-white tracking-tight mb-2">{{ stats.activeServices.toLocaleString() }}</h3>
              <p class="text-amber-400/80 font-bold tracking-widest text-sm uppercase">Dịch Vụ Hoạt Động</p>
            </div>
          </div>
        </div>

      </div>
    </div>
  </div>
</template>

<style scoped>
/* Ultra Premium Tooltip Overrides */
::v-deep(.apexcharts-tooltip) {
  background: rgba(15, 23, 42, 0.9) !important;
  backdrop-filter: blur(12px) !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  box-shadow: 0 20px 40px -10px rgba(0, 0, 0, 0.5), 0 0 20px rgba(14, 165, 233, 0.2) !important;
  color: #fff;
  border-radius: 1rem;
  overflow: hidden;
}
::v-deep(.apexcharts-tooltip-title) {
  background: rgba(255, 255, 255, 0.05) !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05) !important;
  font-family: 'Plus Jakarta Sans', 'Inter', sans-serif !important;
  font-weight: 800;
  padding: 10px 15px;
  font-size: 13px;
  letter-spacing: 0.5px;
  text-transform: uppercase;
}
::v-deep(.apexcharts-tooltip-text-y-value) {
  font-weight: 900;
  color: #38bdf8;
}
::v-deep(.apexcharts-xaxistooltip) {
  background: rgba(15, 23, 42, 0.9) !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  color: #fff;
}
::v-deep(.apexcharts-xaxistooltip-bottom:before) {
  border-bottom-color: rgba(255, 255, 255, 0.1) !important;
}
::v-deep(.apexcharts-xaxistooltip-bottom:after) {
  border-bottom-color: #0f172a !important;
}
</style>

