<script setup lang="ts">
import { ref, onMounted, watch, computed } from 'vue'
import { useServices } from '../composables/useServices'

const { services, networks, categories, loading, fetchNetworks, fetchCategories, fetchServices, syncServices, updateService, bulkUpdate } = useServices()
const search = ref('')
const selectedNetwork = ref('')
const selectedCategory = ref('')
const currentPage = ref(0)
const editingId = ref<number | null>(null)
const editForm = ref({ name: '', category: '', sellRate: 0, active: true })

const selectedIds = ref<number[]>([])

const isAllSelected = computed(() => {
  return services.value?.content?.length > 0 && selectedIds.value.length === services.value.content.length
})

const loadData = () => {
  selectedIds.value = [] // Reset selection on page change
  fetchServices(currentPage.value, selectedNetwork.value, selectedCategory.value, search.value)
}

watch(selectedNetwork, async (newVal) => {
  selectedCategory.value = ''
  currentPage.value = 0
  if (newVal) {
    await fetchCategories(newVal)
  } else {
    categories.value = []
  }
  loadData()
})

watch([selectedCategory, search], () => {
  currentPage.value = 0
  loadData()
})

const handleSync = async () => {
  await syncServices()
  await fetchNetworks()
  if (selectedNetwork.value) {
    await fetchCategories(selectedNetwork.value)
  }
  loadData()
}

const startEdit = (service: any) => {
  editingId.value = service.id
  editForm.value = { 
    name: service.name, 
    category: service.category, 
    sellRate: service.sellRate,
    active: service.active
  }
}

const saveEdit = async () => {
  if (editingId.value) {
    await updateService(editingId.value, editForm.value)
    editingId.value = null
    loadData()
  }
}

const toggleSelectAll = (e: any) => {
  if (e.target.checked && services.value?.content) {
    selectedIds.value = services.value.content.map((s: any) => s.id)
  } else {
    selectedIds.value = []
  }
}

const handleBulkUpdate = async (action: 'ENABLE' | 'DISABLE') => {
  if (selectedIds.value.length === 0) return
  if (!confirm(`Bạn có chắc muốn ${action === 'ENABLE' ? 'BẬT' : 'TẮT'} ${selectedIds.value.length} dịch vụ đã chọn?`)) return
  await bulkUpdate(selectedIds.value, action)
  selectedIds.value = []
}

onMounted(async () => {
  await fetchNetworks()
  loadData()
})
</script>

<template>
  <div class="space-y-6">
    <!-- Header Section V2 PROMAX -->
    <div class="bg-white/[0.02] backdrop-blur-2xl p-6 rounded-3xl border border-white/5 flex flex-col md:flex-row justify-between items-start md:items-center gap-6 relative overflow-hidden shadow-[0_8px_30px_rgba(0,0,0,0.12)]">
      <div class="absolute top-0 right-0 w-64 h-64 bg-emerald-500/10 rounded-full blur-[100px] pointer-events-none -translate-y-1/2 translate-x-1/2"></div>
      
      <div>
        <h3 class="text-2xl font-black text-white flex items-center gap-3 tracking-tight">
          <span class="p-2.5 bg-emerald-500/20 text-emerald-400 rounded-xl border border-emerald-500/30">📦</span> 
          Trung Tâm Dịch Vụ
        </h3>
        <p class="text-sm text-slate-400 mt-2 font-medium">Quản lý chuyên sâu, đồng bộ tự động và điều chỉnh hàng loạt hệ thống dịch vụ.</p>
      </div>

      <div class="flex gap-3 w-full md:w-auto">
        <button @click="handleSync" :disabled="loading" class="w-full md:w-auto px-6 py-3 bg-gradient-to-r from-emerald-500 to-teal-500 hover:from-emerald-600 hover:to-teal-600 text-white font-black rounded-xl transition-all shadow-[0_0_30px_rgba(16,185,129,0.3)] flex items-center justify-center gap-3 hover:-translate-y-0.5 disabled:opacity-50 disabled:hover:translate-y-0 uppercase tracking-widest text-sm">
          <svg v-if="loading" class="animate-spin h-5 w-5 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>
          <svg v-else xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M4 2a1 1 0 011 1v2.101a7.002 7.002 0 0111.601 2.566 1 1 0 11-1.885.666A5.002 5.002 0 005.999 7H9a1 1 0 010 2H4a1 1 0 01-1-1V3a1 1 0 011-1zm.008 9.057a1 1 0 011.276.61A5.002 5.002 0 0014.001 13H11a1 1 0 110-2h5a1 1 0 011 1v5a1 1 0 11-2 0v-2.101a7.002 7.002 0 01-11.601-2.566 1 1 0 01.61-1.276z" clip-rule="evenodd" /></svg>
          {{ loading ? 'Đang Xử Lý...' : 'Đồng Bộ Tự Động' }}
        </button>
      </div>
    </div>

    <!-- Filters V2 -->
    <div class="bg-white/[0.02] backdrop-blur-2xl p-6 rounded-3xl border border-white/5 space-y-6 relative overflow-hidden shadow-[0_8px_30px_rgba(0,0,0,0.12)]">
      <!-- Bước 1: Mạng Xã Hội -->
      <div>
        <h4 class="text-[10px] font-black text-emerald-500 mb-3 uppercase tracking-widest flex items-center gap-2">
          <span class="w-5 h-5 rounded-full bg-emerald-500/20 border border-emerald-500/30 flex items-center justify-center text-emerald-400">1</span> Mạng Xã Hội Đích
        </h4>
        <div class="flex flex-wrap gap-2">
          <button 
            @click="selectedNetwork = ''" 
            :class="['px-6 py-2.5 rounded-xl font-black transition-all border text-sm uppercase tracking-wider', selectedNetwork === '' ? 'bg-indigo-600 text-white border-indigo-500 shadow-[0_0_20px_rgba(79,70,229,0.4)]' : 'bg-white/5 text-slate-400 border-white/10 hover:border-indigo-500/50 hover:bg-white/10 hover:text-white']"
          >
            ALL NETWORKS
          </button>
          <button 
            v-for="net in networks" :key="net"
            @click="selectedNetwork = net"
            :class="['px-6 py-2.5 rounded-xl font-black transition-all border text-sm uppercase tracking-wider', selectedNetwork === net ? 'bg-indigo-600 text-white border-indigo-500 shadow-[0_0_20px_rgba(79,70,229,0.4)]' : 'bg-white/5 text-slate-400 border-white/10 hover:border-indigo-500/50 hover:bg-white/10 hover:text-white']"
          >
            {{ net }}
          </button>
        </div>
      </div>

      <!-- Bước 2: Chuyên Mục -->
      <transition name="fade">
        <div v-if="selectedNetwork" class="pt-6 border-t border-white/5">
          <h4 class="text-[10px] font-black text-indigo-400 mb-3 uppercase tracking-widest flex items-center gap-2">
            <span class="w-5 h-5 rounded-full bg-indigo-500/20 border border-indigo-500/30 flex items-center justify-center text-indigo-400">2</span> Chuyên Mục Thuộc {{ selectedNetwork }}
          </h4>
          <div class="flex flex-wrap gap-2">
            <button 
              @click="selectedCategory = ''" 
              :class="['px-5 py-2 rounded-xl text-xs font-black transition-all border uppercase tracking-wider', selectedCategory === '' ? 'bg-indigo-500/20 text-indigo-300 border-indigo-500/50' : 'bg-transparent text-slate-400 border-white/10 hover:bg-white/5 hover:text-white']"
            >
              ALL CATEGORIES
            </button>
            <button 
              v-for="cat in categories" :key="cat"
              @click="selectedCategory = cat"
              :class="['px-5 py-2 rounded-xl text-xs font-black transition-all border uppercase tracking-wider', selectedCategory === cat ? 'bg-indigo-500/20 text-indigo-300 border-indigo-500/50' : 'bg-transparent text-slate-400 border-white/10 hover:bg-white/5 hover:text-white']"
            >
              {{ cat }}
            </button>
          </div>
        </div>
      </transition>

      <!-- Tìm kiếm -->
      <div class="pt-6 border-t border-white/5 relative">
        <div class="absolute inset-y-0 left-0 pt-6 pl-4 flex items-center pointer-events-none">
          <svg class="h-5 w-5 text-indigo-400" viewBox="0 0 20 20" fill="currentColor">
            <path fill-rule="evenodd" d="M8 4a4 4 0 100 8 4 4 0 000-8zM2 8a6 6 0 1110.89 3.476l4.817 4.817a1 1 0 01-1.414 1.414l-4.816-4.816A6 6 0 012 8z" clip-rule="evenodd" />
          </svg>
        </div>
        <input v-model="search" type="text" placeholder="Tìm kiếm nhanh dịch vụ theo từ khóa..." class="w-full pl-12 p-4 bg-black/40 border border-white/10 rounded-2xl focus:border-indigo-500 focus:bg-black/60 outline-none transition-all text-sm font-bold text-white placeholder-slate-500 shadow-inner">
      </div>
    </div>

    <!-- Bulk Actions Bar -->
    <transition name="fade">
      <div v-if="selectedIds.length > 0" class="bg-indigo-600 border border-indigo-500 p-4 rounded-2xl flex flex-wrap items-center justify-between gap-4 shadow-[0_10px_30px_rgba(79,70,229,0.3)] sticky top-24 z-20">
        <div class="flex items-center gap-3 text-white font-black">
          <div class="w-8 h-8 rounded-lg bg-white/20 flex items-center justify-center">{{ selectedIds.length }}</div>
          <span>DỊCH VỤ ĐƯỢC CHỌN</span>
        </div>
        <div class="flex items-center gap-3 w-full sm:w-auto">
          <button @click="handleBulkUpdate('ENABLE')" class="flex-1 sm:flex-none px-6 py-2.5 bg-emerald-500 hover:bg-emerald-400 text-white font-black text-xs uppercase tracking-widest rounded-xl transition-all shadow-lg border border-emerald-400">
            Bật Đồng Loạt
          </button>
          <button @click="handleBulkUpdate('DISABLE')" class="flex-1 sm:flex-none px-6 py-2.5 bg-rose-500 hover:bg-rose-400 text-white font-black text-xs uppercase tracking-widest rounded-xl transition-all shadow-lg border border-rose-400">
            Tắt Đồng Loạt
          </button>
        </div>
      </div>
    </transition>

    <!-- Data Table V2 -->
    <div class="bg-white/[0.02] backdrop-blur-2xl rounded-3xl border border-white/5 overflow-hidden shadow-[0_8px_30px_rgba(0,0,0,0.12)]">
      <div class="overflow-x-auto custom-scrollbar">
        <table class="w-full text-left border-collapse whitespace-nowrap md:whitespace-normal">
          <thead>
            <tr class="bg-white/[0.02] text-slate-400 text-xs border-b border-white/5">
              <th class="p-5 w-12 text-center">
                <input type="checkbox" :checked="isAllSelected" @change="toggleSelectAll" class="w-5 h-5 rounded-md border-white/10 bg-black/40 text-indigo-500 focus:ring-0 focus:ring-offset-0 cursor-pointer">
              </th>
              <th class="p-5 font-black uppercase tracking-widest w-16">ID</th>
              <th class="p-5 font-black uppercase tracking-widest min-w-[300px]">Service Data</th>
              <th class="p-5 font-black uppercase tracking-widest">Pricing Model</th>
              <th class="p-5 font-black uppercase tracking-widest text-center">Status</th>
              <th class="p-5 font-black uppercase tracking-widest text-right">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="services?.content?.length === 0">
              <td colspan="6" class="p-16 text-center text-slate-500">
                <div class="flex flex-col items-center justify-center">
                  <div class="w-20 h-20 bg-white/5 rounded-full flex items-center justify-center mb-4">
                    <span class="text-4xl opacity-50">🔍</span>
                  </div>
                  <p class="font-bold text-lg text-slate-400">KHÔNG CÓ DỮ LIỆU</p>
                </div>
              </td>
            </tr>
            <tr v-for="s in services?.content" :key="s.id" :class="['border-b border-white/[0.02] hover:bg-white/[0.04] transition-colors group', selectedIds.includes(s.id) ? 'bg-indigo-500/5' : '']">
              <td class="p-5 text-center">
                <input type="checkbox" :value="s.id" v-model="selectedIds" class="w-5 h-5 rounded-md border-white/10 bg-black/40 text-indigo-500 focus:ring-0 focus:ring-offset-0 cursor-pointer">
              </td>
              <td class="p-5 text-indigo-400 font-mono text-sm font-bold">#{{ s.id }}</td>
              
              <!-- Tên & Category -->
              <td class="p-5">
                <div v-if="editingId === s.id" class="space-y-3">
                  <input v-model="editForm.name" class="w-full p-3 bg-black/40 border border-indigo-500/50 focus:border-indigo-400 rounded-xl text-sm font-bold text-white outline-none" />
                  <input v-model="editForm.category" class="w-full p-3 bg-black/40 border border-indigo-500/50 focus:border-indigo-400 rounded-xl text-sm font-bold text-white outline-none" placeholder="Category" />
                </div>
                <div v-else>
                  <div class="font-black text-white text-sm leading-relaxed" :title="s.originalName">{{ s.name }}</div>
                  <div class="flex items-center gap-3 mt-2">
                    <span class="px-2.5 py-1 bg-white/5 text-slate-400 text-[10px] font-black uppercase tracking-widest rounded-lg border border-white/5" :title="s.category">{{ s.category }}</span>
                    <span v-if="s.name !== s.originalName" class="text-[10px] text-slate-500 font-bold bg-black/20 px-2.5 py-1 rounded-lg">Nguyên gốc có thay đổi</span>
                  </div>
                </div>
              </td>

              <!-- Pricing -->
              <td class="p-5">
                <div class="space-y-2">
                  <div class="flex justify-between items-center bg-white/5 p-2 rounded-lg border border-white/5">
                    <span class="text-[10px] font-black text-slate-500 uppercase tracking-widest">Base</span>
                    <span class="font-mono text-sm font-bold text-slate-300">${{ s.originalRate }}</span>
                  </div>
                  <div v-if="editingId === s.id" class="flex justify-between items-center bg-emerald-500/10 p-1.5 rounded-lg border border-emerald-500/30">
                    <span class="text-[10px] font-black text-emerald-500 uppercase tracking-widest ml-2">Sale</span>
                    <input v-model="editForm.sellRate" type="number" class="w-24 p-1.5 bg-black/40 border border-emerald-500/50 focus:border-emerald-400 rounded-md text-sm font-black text-emerald-400 text-right outline-none" />
                  </div>
                  <div v-else class="flex justify-between items-center bg-emerald-500/10 p-2 rounded-lg border border-emerald-500/20">
                    <span class="text-[10px] font-black text-emerald-500 uppercase tracking-widest">Sale</span>
                    <span class="font-black text-sm text-emerald-400 drop-shadow-[0_0_8px_rgba(52,211,153,0.3)]">{{ s.sellRate?.toLocaleString() }} ₫</span>
                  </div>
                </div>
              </td>

              <!-- Status -->
              <td class="p-5 text-center">
                <div v-if="editingId === s.id" class="flex justify-center">
                  <select v-model="editForm.active" class="p-2.5 bg-black/40 border border-indigo-500/50 rounded-xl text-xs font-black outline-none text-white cursor-pointer uppercase tracking-widest">
                    <option :value="true" class="bg-[#0b1120]">BẬT</option>
                    <option :value="false" class="bg-[#0b1120]">TẮT</option>
                  </select>
                </div>
                <div v-else>
                  <span v-if="s.active" class="inline-flex items-center justify-center px-3 py-1.5 bg-emerald-500/10 text-emerald-400 border border-emerald-500/20 rounded-lg text-[10px] font-black uppercase tracking-widest">
                    ON ACTIVE
                  </span>
                  <span v-else class="inline-flex items-center justify-center px-3 py-1.5 bg-rose-500/10 text-rose-400 border border-rose-500/20 rounded-lg text-[10px] font-black uppercase tracking-widest">
                    DISABLED
                  </span>
                </div>
              </td>

              <!-- Actions -->
              <td class="p-5 text-right">
                <div v-if="editingId === s.id" class="flex justify-end gap-2">
                  <button @click="saveEdit" class="px-4 py-2 bg-indigo-600 text-white rounded-xl text-[10px] uppercase tracking-widest font-black shadow-[0_0_15px_rgba(79,70,229,0.4)] hover:bg-indigo-500 transition-colors">SAVE</button>
                  <button @click="editingId = null" class="px-4 py-2 bg-white/5 text-slate-300 rounded-xl text-[10px] uppercase tracking-widest font-black hover:bg-white/10 transition-colors">X</button>
                </div>
                <div v-else class="flex justify-end opacity-100 lg:opacity-0 group-hover:opacity-100 transition-opacity">
                  <button @click="startEdit(s)" class="p-3 text-indigo-400 bg-indigo-500/10 hover:bg-indigo-500/20 rounded-xl transition-colors border border-indigo-500/20 shadow-none">
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor"><path d="M13.586 3.586a2 2 0 112.828 2.828l-.793.793-2.828-2.828.793-.793zM11.379 5.793L3 14.172V17h2.828l8.38-8.379-2.83-2.828z" /></svg>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Phân trang V2 -->
    <div class="p-4 border border-white/5 rounded-3xl flex flex-col sm:flex-row justify-between items-center gap-4 bg-white/[0.02] backdrop-blur-2xl">
      <span class="text-sm text-slate-400 font-bold tracking-wide">Trang <span class="text-white bg-white/10 px-2 py-0.5 rounded-md mx-1">{{ (services?.number || 0) + 1 }}</span> / {{ services?.totalPages || 1 }}</span>
      <div class="flex gap-2 w-full sm:w-auto">
        <button @click="currentPage--; loadData()" :disabled="currentPage === 0" class="flex-1 sm:flex-none px-5 py-2.5 border border-white/10 rounded-xl bg-white/5 hover:bg-white/10 disabled:opacity-30 disabled:cursor-not-allowed text-sm font-black text-slate-300 transition-all uppercase tracking-wider">« P</button>
        <button @click="currentPage++; loadData()" :disabled="!services || currentPage >= (services?.totalPages - 1) || services?.totalPages === 0" class="flex-1 sm:flex-none px-5 py-2.5 border border-white/10 rounded-xl bg-white/5 hover:bg-white/10 disabled:opacity-30 disabled:cursor-not-allowed text-sm font-black text-slate-300 transition-all uppercase tracking-wider">N »</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease, transform 0.3s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 10px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.2);
}
</style>
