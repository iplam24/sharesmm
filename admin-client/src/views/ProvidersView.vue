<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useProviders } from '../composables/useProviders'

const { providers, loading, error, fetchProviders, addProvider, deleteProvider, toggleProviderStatus, checkBalance } = useProviders()

const newProvider = ref({ name: '', apiUrl: '', apiKey: '', active: true })
const showAddForm = ref(false)

const editingId = ref<number | null>(null)
const editForm = ref({ name: '', apiUrl: '', apiKey: '', active: true })
const balances = ref<Record<number, string>>({})
const balanceLoading = ref<Record<number, boolean>>({})
const balanceError = ref<Record<number, string>>({})

const handleCheckBalance = async (id: number) => {
  balanceLoading.value[id] = true
  balanceError.value[id] = ''
  try {
    const data = await checkBalance(id)
    balances.value[id] = `${data.balance} ${data.currency}`
  } catch (e: any) {
    balanceError.value[id] = e.message
  } finally {
    balanceLoading.value[id] = false
  }
}

const startEdit = (p: any) => {
  editingId.value = p.id
  editForm.value = { ...p, apiKey: '••••••••••••••••' }
}

const saveEdit = async () => {
  if (editingId.value) {
    loading.value = true
    try {
      await import('../services/adminService').then(m => m.adminService.updateProvider(editingId.value!, editForm.value))
      editingId.value = null
      fetchProviders()
    } finally {
      loading.value = false
    }
  }
}

const handleAdd = async () => {
  try {
    await addProvider(newProvider.value)
    newProvider.value = { name: '', apiUrl: '', apiKey: '', active: true }
    showAddForm.value = false
  } catch (e) {
    // Error handled by composable
  }
}

onMounted(() => {
  fetchProviders()
})
</script>

<template>
  <div class="space-y-6">
    <!-- Header Section -->
    <div class="bg-white/[0.02] backdrop-blur-xl p-6 rounded-2xl shadow-none border border-white/5 flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 relative overflow-hidden">
      <div class="absolute top-0 right-0 w-32 h-32 bg-indigo-500/20 rounded-full blur-3xl -translate-y-1/2 translate-x-1/2"></div>
      <div>
        <h3 class="text-xl font-bold text-white flex items-center gap-2">
          <span class="text-indigo-600">🔗</span> Quản lý Nguồn SMM
        </h3>
        <p class="text-sm text-slate-500 mt-1">Kết nối và quản lý các API từ nhà cung cấp SMM bên thứ ba.</p>
      </div>
      <button @click="showAddForm = !showAddForm" class="w-full sm:w-auto px-5 py-2.5 bg-gradient-to-r from-indigo-600 to-purple-600 hover:from-indigo-700 hover:to-purple-700 text-white font-semibold rounded-xl transition-all shadow-[0_0_20px_rgba(0,0,0,0.5)] shadow-indigo-500/30 flex items-center justify-center gap-2">
        <svg v-if="!showAddForm" xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M10 3a1 1 0 011 1v5h5a1 1 0 110 2h-5v5a1 1 0 11-2 0v-5H4a1 1 0 110-2h5V4a1 1 0 011-1z" clip-rule="evenodd" /></svg>
        <svg v-else xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z" clip-rule="evenodd" /></svg>
        {{ showAddForm ? 'Đóng form' : 'Thêm Nguồn Mới' }}
      </button>
    </div>

    <div v-if="error" class="p-4 bg-red-500/20 border border-red-200 rounded-2xl text-red-600 text-sm font-medium flex items-center gap-2">
      <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clip-rule="evenodd" /></svg>
      {{ error }}
    </div>

    <!-- Form Thêm Nguồn -->
    <div v-if="showAddForm" class="bg-white/[0.02] backdrop-blur-xl p-6 md:p-8 rounded-2xl shadow-[0_0_20px_rgba(0,0,0,0.5)] shadow-indigo-100/50 border border-white/5 animate-fade-in relative overflow-hidden">
      <div class="absolute -top-10 -right-10 w-32 h-32 bg-indigo-500/20 rounded-full blur-2xl"></div>
      <h4 class="text-lg font-bold text-white mb-6 relative z-10">Thêm Nguồn SMM Mới</h4>
      <form @submit.prevent="handleAdd" class="grid grid-cols-1 md:grid-cols-2 gap-6 relative z-10">
        <div class="space-y-1.5">
          <label class="block text-sm font-semibold text-white">Tên nguồn</label>
          <input v-model="newProvider.name" type="text" placeholder="VD: SMMFollows" class="w-full p-3 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 outline-none transition-all" required>
        </div>
        <div class="space-y-1.5">
          <label class="block text-sm font-semibold text-white">API URL</label>
          <input v-model="newProvider.apiUrl" type="url" placeholder="https://..." class="w-full p-3 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 outline-none transition-all" required>
        </div>
        <div class="space-y-1.5 md:col-span-2">
          <label class="block text-sm font-semibold text-white">API Key</label>
          <input v-model="newProvider.apiKey" type="password" placeholder="Nhập API Key của tài khoản" class="w-full p-3 bg-black/20 border border-white/10 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 outline-none transition-all font-mono" required>
        </div>
        <div class="md:col-span-2 flex justify-end">
          <button type="submit" class="px-8 py-3 bg-slate-800 hover:bg-slate-900 text-white font-bold rounded-xl shadow-[0_0_20px_rgba(0,0,0,0.5)] transition-all hover:-translate-y-0.5">Lưu Lại Nguồn</button>
        </div>
      </form>
    </div>

    <!-- Danh sách -->
    <div class="bg-white/[0.02] backdrop-blur-xl rounded-2xl shadow-none border border-white/5 overflow-hidden">
      <div class="overflow-x-auto">
        <table class="w-full text-left border-collapse whitespace-nowrap md:whitespace-normal">
          <thead>
            <tr class="bg-white/5 text-slate-500 text-sm border-b border-white/5">
              <th class="p-4 font-bold uppercase tracking-wider text-xs">Tên Nguồn</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs">API URL & Thông Tin</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs">Trạng Thái</th>
              <th class="p-4 font-bold uppercase tracking-wider text-xs text-right">Hành động</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="providers?.content?.length === 0">
              <td colspan="4" class="p-12 text-center">
                <div class="flex flex-col items-center justify-center text-slate-500">
                  <span class="text-4xl mb-3">📭</span>
                  <p class="font-medium">Chưa có nguồn SMM nào</p>
                </div>
              </td>
            </tr>
            <tr v-for="provider in providers?.content" :key="provider.id" class="border-b border-slate-50 hover:bg-white/5 transition-colors group">
              <!-- Tên -->
              <td class="p-4 font-bold text-white">
                <input v-if="editingId === provider.id" v-model="editForm.name" class="w-full p-2 border-2 border-indigo-200 focus:border-indigo-500 rounded-lg text-sm transition-colors outline-none" />
                <span v-else class="flex items-center gap-2">
                  <div class="w-8 h-8 rounded-lg bg-indigo-500/20 text-indigo-600 flex items-center justify-center text-xs">API</div>
                  {{ provider.name }}
                </span>
              </td>
              <!-- API URL và Key -->
              <td class="p-4 text-slate-500 text-sm">
                <div v-if="editingId === provider.id" class="flex flex-col gap-3 min-w-[250px]">
                  <input v-model="editForm.apiUrl" class="w-full p-2 border-2 border-indigo-200 focus:border-indigo-500 rounded-lg text-sm font-mono transition-colors outline-none" placeholder="API URL" />
                  <input v-model="editForm.apiKey" class="w-full p-2 border-2 border-indigo-200 focus:border-indigo-500 rounded-lg text-sm font-mono transition-colors outline-none" placeholder="API Key" />
                </div>
                <div v-else class="flex flex-col gap-2 items-start">
                  <span class="font-mono bg-white/10 border border-white/10 px-2 py-1 rounded-md text-xs text-slate-300 truncate max-w-[200px] md:max-w-xs" :title="provider.apiUrl">{{ provider.apiUrl }}</span>
                  <div class="flex items-center gap-2 mt-1">
                    <button @click="handleCheckBalance(provider.id)" class="px-2.5 py-1.5 bg-white/[0.02] backdrop-blur-xl hover:bg-indigo-500/20 text-indigo-600 text-xs font-bold rounded-lg transition-colors border border-indigo-500/30 flex items-center gap-1.5 shadow-none">
                      <span v-if="balanceLoading[provider.id]" class="animate-spin inline-block w-3.5 h-3.5 border-2 border-indigo-500 border-t-transparent rounded-full"></span>
                      <span>💰 Xem Số Dư</span>
                    </button>
                    <span v-if="balances[provider.id]" class="font-bold text-emerald-700 bg-emerald-500/20 border border-emerald-500/30 px-2.5 py-1.5 rounded-lg text-xs shadow-none">{{ balances[provider.id] }}</span>
                    <span v-if="balanceError[provider.id]" class="font-bold text-red-600 bg-red-500/20 border border-red-500/30 px-2.5 py-1.5 rounded-lg text-xs shadow-none truncate max-w-[150px]">{{ balanceError[provider.id] }}</span>
                  </div>
                </div>
              </td>
              <!-- Trạng thái -->
              <td class="p-4">
                <div v-if="provider.active" class="inline-flex items-center gap-1.5 px-3 py-1 bg-emerald-500/20 border border-emerald-500/30 text-emerald-700 rounded-full text-xs font-bold shadow-none">
                  <span class="w-1.5 h-1.5 rounded-full bg-emerald-500/200"></span> Hoạt động
                </div>
                <div v-else class="inline-flex items-center gap-1.5 px-3 py-1 bg-white/10 border border-white/10 text-slate-500 rounded-full text-xs font-bold shadow-none">
                  <span class="w-1.5 h-1.5 rounded-full bg-slate-400"></span> Đã Ẩn
                </div>
              </td>
              <!-- Hành động -->
              <td class="p-4 text-right flex justify-end gap-2 items-center h-full">
                <div v-if="editingId === provider.id" class="flex gap-2">
                  <button @click="saveEdit" class="px-4 py-2 bg-indigo-600 text-white rounded-xl text-sm font-bold shadow-md shadow-indigo-200 hover:bg-indigo-700 transition-colors">Lưu</button>
                  <button @click="editingId = null" class="px-4 py-2 bg-slate-200 text-white rounded-xl text-sm font-bold hover:bg-slate-300 transition-colors">Hủy</button>
                </div>
                <div v-else class="flex gap-2 items-center opacity-100 sm:opacity-0 group-hover:opacity-100 transition-opacity">
                  <button @click="startEdit(provider)" class="w-8 h-8 flex items-center justify-center text-slate-500 hover:text-indigo-600 hover:bg-indigo-500/20 rounded-lg transition-colors" title="Sửa">
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor"><path d="M13.586 3.586a2 2 0 112.828 2.828l-.793.793-2.828-2.828.793-.793zM11.379 5.793L3 14.172V17h2.828l8.38-8.379-2.83-2.828z" /></svg>
                  </button>
                  <button @click="toggleProviderStatus(provider)" :class="['w-8 h-8 flex items-center justify-center rounded-lg transition-colors', provider.active ? 'text-slate-500 hover:text-amber-600 hover:bg-amber-500/20' : 'text-slate-500 hover:text-emerald-600 hover:bg-emerald-500/20']" :title="provider.active ? 'Tạm Ẩn' : 'Kích Hoạt'">
                    <svg v-if="provider.active" xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8 7a1 1 0 00-1 1v4a1 1 0 001 1h4a1 1 0 001-1V8a1 1 0 00-1-1H8z" clip-rule="evenodd" /></svg>
                    <svg v-else xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM9.555 7.168A1 1 0 008 8v4a1 1 0 001.555.832l3-2a1 1 0 000-1.664l-3-2z" clip-rule="evenodd" /></svg>
                  </button>
                  <button @click="deleteProvider(provider.id)" class="w-8 h-8 flex items-center justify-center text-slate-500 hover:text-red-600 hover:bg-red-500/20 rounded-lg transition-colors" title="Xóa">
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M9 2a1 1 0 00-.894.553L7.382 4H4a1 1 0 000 2v10a2 2 0 002 2h8a2 2 0 002-2V6a1 1 0 100-2h-3.382l-.724-1.447A1 1 0 0011 2H9zM7 8a1 1 0 012 0v6a1 1 0 11-2 0V8zm5-1a1 1 0 00-1 1v6a1 1 0 102 0V8a1 1 0 00-1-1z" clip-rule="evenodd" /></svg>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Phân trang -->
    <div class="p-4 border border-white/5 rounded-2xl flex flex-col sm:flex-row justify-between items-center gap-4 bg-white/[0.02] backdrop-blur-xl shadow-none">
      <span class="text-sm text-slate-500 font-medium">Trang <span class="text-white font-bold">{{ (providers?.number || 0) + 1 }}</span> / {{ providers?.totalPages || 1 }}</span>
      <div class="flex gap-2 w-full sm:w-auto">
        <button @click="fetchProviders(providers.number - 1)" :disabled="!providers || providers.number === 0" class="flex-1 sm:flex-none px-4 py-2 border border-white/10 rounded-xl bg-white/[0.02] backdrop-blur-xl hover:bg-white/5 disabled:opacity-50 text-sm font-bold text-slate-300 transition-colors shadow-none">« Trang trước</button>
        <button @click="fetchProviders(providers.number + 1)" :disabled="!providers || providers.number >= (providers.totalPages - 1) || providers.totalPages === 0" class="flex-1 sm:flex-none px-4 py-2 border border-white/10 rounded-xl bg-white/[0.02] backdrop-blur-xl hover:bg-white/5 disabled:opacity-50 text-sm font-bold text-slate-300 transition-colors shadow-none">Trang sau »</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.animate-fade-in { animation: fadeIn 0.4s cubic-bezier(0.16, 1, 0.3, 1); }
@keyframes fadeIn { 
  from { opacity: 0; transform: translateY(-20px); } 
  to { opacity: 1; transform: translateY(0); } 
}
</style>
