<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useSmmApi } from '../composables/useSmmApi'
import { useRouter } from 'vue-router'

const { loading, getServices, services } = useSmmApi()
const router = useRouter()

const searchQuery = ref('')
const selectedNetwork = ref('All')

// Elastic and Ripple states
const rowTransforms = ref<Record<number, string>>({})
const activeRipples = ref<{ id: number; x: number; y: number; serviceId: number }[]>([])
let rippleCount = 0

const selectedServiceForDrawer = ref<any | null>(null)
const isDrawerOpen = ref(false)

const handleRowMouseMove = (e: MouseEvent, serviceId: number) => {
  const row = e.currentTarget as HTMLElement
  if (!row) return
  const rect = row.getBoundingClientRect()
  const y = e.clientY - rect.top
  const centerY = rect.height / 2
  const offset = (y - centerY) / centerY // [-1, 1]
  
  // Physically elastic stretch skew and scale
  const skew = offset * 1.2
  const scale = 1.015 - Math.abs(offset) * 0.01
  rowTransforms.value[serviceId] = `perspective(500px) skewY(${skew}deg) scale(${scale})`
}

const handleRowMouseLeave = (serviceId: number) => {
  rowTransforms.value[serviceId] = 'perspective(500px) skewY(0deg) scale(1)'
}

const handleRowClick = (e: MouseEvent, service: any) => {
  const row = e.currentTarget as HTMLElement
  if (!row) return
  const rect = row.getBoundingClientRect()
  const x = e.clientX - rect.left
  const y = e.clientY - rect.top
  
  const id = rippleCount++
  activeRipples.value.push({
    id,
    x,
    y,
    serviceId: Number(service.service)
  })
  
  setTimeout(() => {
    activeRipples.value = activeRipples.value.filter(r => r.id !== id)
  }, 800)
  
  // Show detailed drawer
  selectedServiceForDrawer.value = service
  isDrawerOpen.value = true
}

const closeDrawer = () => {
  isDrawerOpen.value = false
}

onMounted(async () => {
  if (services.value.length === 0) {
    await getServices()
  }
})

const networks = computed(() => {
  const set = new Set<string>()
  services.value.forEach(s => {
    const net = s.category.split(' | ')[0] || 'Khác'
    set.add(net)
  })
  return ['All', ...Array.from(set)]
})

const filteredServices = computed(() => {
  return services.value.filter(s => {
    const net = s.category.split(' | ')[0] || 'Khác'
    const matchesNetwork = selectedNetwork.value === 'All' || net === selectedNetwork.value
    const matchesSearch = s.name.toLowerCase().includes(searchQuery.value.toLowerCase()) || String(s.service) === searchQuery.value
    return matchesNetwork && matchesSearch
  })
})

const groupedServices = computed(() => {
  const groups = new Map<string, typeof services.value>()
  filteredServices.value.forEach(s => {
    if (!groups.has(s.category)) {
      groups.set(s.category, [])
    }
    groups.get(s.category)!.push(s)
  })
  return groups
})

const orderNow = (service: any) => {
  const net = service.category.split(' | ')[0] || 'Khác'
  router.push({ name: 'new-order', query: { network: net, category: service.category, service: service.service } })
}
</script>

<template>
  <div class="space-y-6">
    <div class="rounded-3xl bg-gradient-to-r from-blue-600 to-indigo-600 dark:from-slate-800 dark:to-slate-900 p-8 text-white shadow-xl flex flex-col md:flex-row items-center justify-between gap-6 relative overflow-hidden">
      <div class="absolute top-0 right-0 w-64 h-64 bg-white/10 rounded-full blur-3xl -translate-y-1/2 translate-x-1/2"></div>
      <div class="relative z-10">
        <h2 class="text-3xl font-black tracking-tight mb-2">Bảng Giá Dịch Vụ</h2>
        <p class="text-blue-100 dark:text-slate-300 font-medium">Danh sách toàn bộ các dịch vụ và mức giá được cập nhật theo thời gian thực.</p>
      </div>
    </div>

    <!-- Filters -->
    <div class="bg-white dark:bg-slate-900 rounded-2xl p-4 shadow-sm border border-slate-200 dark:border-slate-800 flex flex-col md:flex-row gap-4">
      <div class="flex-1 relative">
        <div class="absolute inset-y-0 left-0 pl-4 flex items-center pointer-events-none">
          <svg class="w-5 h-5 text-slate-400" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"></path></svg>
        </div>
        <input v-model="searchQuery" type="text" class="w-full pl-11 pr-4 py-3 bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 text-slate-800 dark:text-slate-100 rounded-xl focus:ring-2 focus:ring-blue-500 outline-none transition-all" placeholder="Tìm kiếm dịch vụ theo tên hoặc ID...">
      </div>
      <div class="w-full md:w-64">
        <select v-model="selectedNetwork" class="w-full px-4 py-3 bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 text-slate-800 dark:text-slate-100 rounded-xl focus:ring-2 focus:ring-blue-500 outline-none appearance-none transition-all">
          <option v-for="net in networks" :key="net" :value="net">{{ net === 'All' ? 'Tất cả nền tảng' : net }}</option>
        </select>
      </div>
    </div>

    <!-- Loading -->
    <div v-if="loading" class="space-y-4">
      <div v-for="i in 3" :key="i" class="bg-white dark:bg-slate-900 rounded-2xl shadow-sm border border-slate-200 dark:border-slate-800 overflow-hidden">
        <div class="px-6 py-4 bg-slate-50 dark:bg-slate-800 border-b border-slate-200 dark:border-slate-700 flex items-center gap-3">
          <div class="w-8 h-8 rounded-lg skeleton-shimmer"></div>
          <div class="h-5 w-48 rounded-md skeleton-shimmer"></div>
        </div>
        <div class="p-6 space-y-4">
          <div v-for="j in 2" :key="j" class="flex gap-4">
            <div class="h-4 w-12 rounded-sm skeleton-shimmer"></div>
            <div class="flex-1 space-y-2">
              <div class="h-4 w-3/4 rounded-sm skeleton-shimmer"></div>
              <div class="h-3 w-1/2 rounded-sm skeleton-shimmer"></div>
            </div>
            <div class="h-4 w-20 rounded-sm skeleton-shimmer"></div>
            <div class="h-8 w-24 rounded-lg skeleton-shimmer"></div>
          </div>
        </div>
      </div>
    </div>

    <!-- Service List -->
    <div v-else-if="groupedServices.size > 0" class="space-y-8">
      <div v-for="([category, catServices], idx) in groupedServices" :key="category" 
           :style="{ animationDelay: `${idx * 100}ms` }"
           class="bg-white dark:bg-slate-900 rounded-2xl shadow-sm border border-slate-200 dark:border-slate-800 overflow-hidden stagger-item">
        <div class="px-6 py-4 bg-slate-50 dark:bg-slate-800 border-b border-slate-200 dark:border-slate-700 flex items-center gap-3">
          <div class="w-8 h-8 rounded-lg bg-blue-100 text-blue-600 dark:bg-blue-500/20 dark:text-blue-400 flex items-center justify-center font-bold">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 11H5m14 0a2 2 0 012 2v6a2 2 0 01-2 2H5a2 2 0 01-2-2v-6a2 2 0 012-2m14 0V9a2 2 0 00-2-2M5 11V9a2 2 0 012-2m0 0V5a2 2 0 012-2h6a2 2 0 012 2v2M7 7h10"></path></svg>
          </div>
          <h3 class="font-bold text-slate-800 dark:text-slate-100">{{ category }}</h3>
        </div>
        
        <div class="overflow-x-auto">
          <table class="w-full text-left text-sm whitespace-nowrap">
            <thead>
              <tr class="bg-white dark:bg-slate-900 border-b border-slate-100 dark:border-slate-800 text-slate-500 dark:text-slate-400">
                <th class="px-6 py-4 font-semibold w-16">ID</th>
                <th class="px-6 py-4 font-semibold min-w-[300px]">Tên Dịch Vụ</th>
                <th class="px-6 py-4 font-semibold w-32 text-right">Giá / 1000 (đ)</th>
                <th class="px-6 py-4 font-semibold w-32 text-center">Min / Max</th>
                <th class="px-6 py-4 font-semibold w-24 text-center">Bảo Hành</th>
                <th class="px-6 py-4 font-semibold w-24 text-center">Thao Tác</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-slate-50 dark:divide-slate-800">
              <tr v-for="service in catServices" :key="service.service" 
                  class="relative overflow-hidden cursor-pointer hover:bg-slate-50 dark:hover:bg-slate-800/50 transition-colors"
                  :style="{ transform: rowTransforms[service.service] || 'perspective(500px) skewY(0deg) scale(1)', transition: 'transform 0.15s cubic-bezier(0.25, 0.8, 0.25, 1)' }"
                  @mousemove="handleRowMouseMove($event, service.service)"
                  @mouseleave="handleRowMouseLeave(service.service)"
                  @click="handleRowClick($event, service)">
                
                <td class="px-6 py-4 text-slate-500 dark:text-slate-400 font-mono">
                  {{ service.service }}
                  <div v-for="ripple in activeRipples.filter(r => r.serviceId === Number(service.service))" :key="ripple.id"
                       class="absolute rounded-full bg-gradient-to-r from-blue-500/20 to-indigo-500/20 -translate-x-1/2 -translate-y-1/2 pointer-events-none ripple-effect"
                       :style="{ left: ripple.x + 'px', top: ripple.y + 'px', width: '200px', height: '200px' }">
                  </div>
                </td>
                <td class="px-6 py-4 relative z-10">
                  <div class="font-semibold text-slate-800 dark:text-slate-200 break-words whitespace-normal leading-relaxed">{{ service.name }}</div>
                  <div class="text-xs text-slate-500 dark:text-slate-400 mt-1" v-if="service.description" v-html="service.description.substring(0, 100) + '...'"></div>
                </td>
                <td class="px-6 py-4 font-bold text-emerald-600 dark:text-emerald-400 text-right relative z-10">{{ Number(service.rate).toLocaleString() }}đ<span class="text-xs text-slate-400 font-normal ml-1">/1k</span></td>
                <td class="px-6 py-4 text-slate-500 dark:text-slate-400 text-center font-mono text-xs relative z-10">
                  {{ Number(service.min).toLocaleString() }} / {{ Number(service.max).toLocaleString() }}
                </td>
                <td class="px-6 py-4 text-center relative z-10">
                  <span v-if="service.refill" class="px-2.5 py-1 bg-blue-100 text-blue-700 dark:bg-blue-500/20 dark:text-blue-400 rounded-full text-xs font-bold">Có</span>
                  <span v-else class="px-2.5 py-1 bg-slate-100 text-slate-600 dark:bg-slate-800 dark:text-slate-400 rounded-full text-xs font-bold">Không</span>
                </td>
                <td class="px-6 py-4 text-center relative z-10">
                  <button v-magnetic="0.3" @click.stop="orderNow(service)" class="px-4 py-2 bg-slate-900 text-white dark:bg-blue-600 hover:bg-slate-800 dark:hover:bg-blue-700 rounded-lg text-xs font-bold transition-all shadow-sm">
                    Mua Ngay
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
    
    <div v-else class="text-center py-20 bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800">
      <svg class="w-16 h-16 mx-auto text-slate-300 dark:text-slate-600 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9.172 16.172a4 4 0 015.656 0M9 10h.01M15 10h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
      <h3 class="text-xl font-bold text-slate-700 dark:text-slate-300 mb-2">Không tìm thấy dịch vụ</h3>
      <p class="text-slate-500">Thử thay đổi từ khóa tìm kiếm hoặc chọn nền tảng khác.</p>
    </div>

    <!-- Details Slide-over Drawer -->
    <div v-if="isDrawerOpen" class="fixed inset-0 z-50 overflow-hidden" aria-labelledby="slide-over-title" role="dialog" aria-modal="true">
      <div class="absolute inset-0 overflow-hidden">
        <!-- Backdrop -->
        <div class="absolute inset-0 bg-slate-950/60 backdrop-blur-sm transition-opacity duration-300" @click="closeDrawer"></div>
        
        <div class="pointer-events-none fixed inset-y-0 right-0 flex max-w-full pl-10">
          <div class="pointer-events-auto w-screen max-w-md transform transition-all duration-300 ease-in-out">
            <div class="flex h-full flex-col overflow-y-scroll bg-white dark:bg-slate-900 shadow-2xl border-l border-slate-200 dark:border-slate-850">
              
              <!-- Drawer Header -->
              <div class="px-6 py-6 bg-gradient-to-r from-blue-600 to-indigo-650 text-white relative overflow-hidden">
                <div class="absolute top-0 right-0 w-32 h-32 bg-white/10 rounded-full blur-2xl -translate-y-1/2 translate-x-1/2"></div>
                <div class="flex items-start justify-between relative z-10">
                  <h2 class="text-xl font-bold" id="slide-over-title">
                    Chi Tiết Dịch Vụ
                  </h2>
                  <div class="ml-3 flex h-7 items-center">
                    <button type="button" @click="closeDrawer" class="rounded-md text-white hover:text-blue-100 outline-none focus:ring-2 focus:ring-white">
                      <span class="sr-only">Đóng</span>
                      <svg class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" /></svg>
                    </button>
                  </div>
                </div>
                <div class="mt-4 relative z-10">
                  <span class="px-2.5 py-1 bg-white/20 rounded-md text-xs font-mono font-bold">ID: #{{ selectedServiceForDrawer?.service }}</span>
                  <p class="mt-2 text-sm text-blue-100 font-medium leading-relaxed">{{ selectedServiceForDrawer?.name }}</p>
                </div>
              </div>

              <!-- Drawer Body -->
              <div class="relative flex-1 px-6 py-6 space-y-6">
                <!-- Price & Refill Info -->
                <div class="grid grid-cols-2 gap-4">
                  <div class="p-4 bg-slate-50 dark:bg-slate-800/50 rounded-xl border border-slate-100 dark:border-slate-800">
                    <div class="text-xs text-slate-400 font-medium">Đơn giá / 1k</div>
                    <div class="text-lg font-bold text-emerald-600 dark:text-emerald-400 mt-1">
                      {{ Number(selectedServiceForDrawer?.rate).toLocaleString() }}đ
                    </div>
                  </div>
                  <div class="p-4 bg-slate-50 dark:bg-slate-800/50 rounded-xl border border-slate-100 dark:border-slate-800">
                    <div class="text-xs text-slate-400 font-medium">Bảo hành</div>
                    <div class="mt-2">
                      <span v-if="selectedServiceForDrawer?.refill" class="px-2.5 py-1 bg-blue-100 text-blue-700 dark:bg-blue-500/20 dark:text-blue-400 rounded-full text-xs font-bold">Có</span>
                      <span v-else class="px-2.5 py-1 bg-slate-100 text-slate-600 dark:bg-slate-800 dark:text-slate-400 rounded-full text-xs font-bold">Không</span>
                    </div>
                  </div>
                </div>

                <!-- Min/Max Info -->
                <div class="p-4 bg-slate-50 dark:bg-slate-800/50 rounded-xl border border-slate-100 dark:border-slate-800 space-y-3">
                  <div class="flex justify-between items-center text-sm">
                    <span class="text-slate-400 font-medium">Tối thiểu (Min)</span>
                    <span class="font-bold text-slate-700 dark:text-slate-200 font-mono">{{ Number(selectedServiceForDrawer?.min).toLocaleString() }}</span>
                  </div>
                  <div class="h-px bg-slate-200 dark:bg-slate-750"></div>
                  <div class="flex justify-between items-center text-sm">
                    <span class="text-slate-400 font-medium">Tối đa (Max)</span>
                    <span class="font-bold text-slate-700 dark:text-slate-200 font-mono">{{ Number(selectedServiceForDrawer?.max).toLocaleString() }}</span>
                  </div>
                </div>

                <!-- Description -->
                <div class="space-y-2">
                  <h4 class="font-bold text-slate-700 dark:text-slate-200 text-sm">Mô tả chi tiết</h4>
                  <div class="p-4 bg-slate-50 dark:bg-slate-800/50 rounded-xl border border-slate-100 dark:border-slate-800 text-slate-600 dark:text-slate-350 text-sm leading-relaxed whitespace-pre-line overflow-y-auto max-h-60" 
                       v-html="selectedServiceForDrawer?.description || 'Không có mô tả chi tiết cho dịch vụ này.'">
                  </div>
                </div>
              </div>

              <!-- Drawer Footer -->
              <div class="border-t border-slate-200 dark:border-slate-800 p-6 bg-slate-50 dark:bg-slate-800/50 flex gap-4">
                <button @click="closeDrawer" class="flex-1 px-4 py-3 border border-slate-200 dark:border-slate-700 text-slate-700 dark:text-slate-300 rounded-xl hover:bg-slate-100 dark:hover:bg-slate-800 font-semibold text-sm transition-all">
                  Đóng
                </button>
                <button @click="orderNow(selectedServiceForDrawer)" class="flex-1 px-4 py-3 bg-gradient-to-r from-blue-600 to-indigo-600 text-white rounded-xl hover:from-blue-700 hover:to-indigo-700 font-semibold text-sm transition-all shadow-md shadow-blue-500/20">
                  Đặt Đơn
                </button>
              </div>

            </div>
          </div>
        </div>
      </div>
    </div>

  </div>
</template>

<style scoped>
.ripple-effect {
  animation: ripple-expand 0.8s cubic-bezier(0.1, 0.8, 0.3, 1) forwards;
}

@keyframes ripple-expand {
  0% {
    transform: translate(-50%, -50%) scale(0);
    opacity: 1;
  }
  100% {
    transform: translate(-50%, -50%) scale(6);
    opacity: 0;
  }
}
</style>
