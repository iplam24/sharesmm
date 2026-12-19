<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import apiClient from '../services/apiClient'
import Swal from 'sweetalert2'

const tools = ref<any[]>([])
const loading = ref(false)

const toolForm = ref({
  name: '',
  description: '',
  downloadUrl: '',
  version: '1.0.0',
  updateMessage: '',
  price: 0,
  defaultDurationDays: 30,
  defaultMaxMachines: 1,
  active: true,
  imageUrl: ''
})
const editingId = ref<number | null>(null)

const keys = ref<any[]>([])
const loadingKeys = ref(false)
const selectedToolIdForKeys = ref<number | null>(null)
const keySearchQuery = ref('')
const keyStatusFilter = ref<'ALL' | 'AVAILABLE' | 'SOLD' | 'BANNED' | 'EXPIRED'>('ALL')

const selectedToolName = computed(() => {
  if (!selectedToolIdForKeys.value) return ''
  const tool = tools.value.find(t => t.id === selectedToolIdForKeys.value)
  return tool ? tool.name : ''
})

const filteredKeys = computed(() => {
  return keys.value.filter(k => {
    const keyStr = k.keyString || ''
    const matchesSearch = keyStr.toLowerCase().includes(keySearchQuery.value.toLowerCase()) ||
                          (k.user && k.user.username.toLowerCase().includes(keySearchQuery.value.toLowerCase()))
    const matchesStatus = keyStatusFilter.value === 'ALL' || k.status === keyStatusFilter.value
    return matchesSearch && matchesStatus
  })
})

const totalActive = computed(() => tools.value.filter(t => t.active).length)

const fetchTools = async () => {
  loading.value = true
  try {
    const res = await apiClient.get('/admin/tools')
    tools.value = res.data
  } catch (err: any) {
    Swal.fire('Lỗi', err.response?.data?.error || 'Không thể lấy danh sách Tools', 'error')
  } finally {
    loading.value = false
  }
}

onMounted(fetchTools)

const editTool = (tool: any) => {
  editingId.value = tool.id
  toolForm.value = {
    name: tool.name || '',
    description: tool.description || '',
    downloadUrl: tool.downloadUrl || '',
    version: tool.version || '1.0.0',
    updateMessage: tool.updateMessage || '',
    price: tool.price || 0,
    defaultDurationDays: tool.defaultDurationDays || 30,
    defaultMaxMachines: tool.defaultMaxMachines || 1,
    active: tool.active !== undefined ? tool.active : true,
    imageUrl: tool.imageUrl || ''
  }
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const cancelEdit = () => {
  editingId.value = null
  toolForm.value = {
    name: '',
    description: '',
    downloadUrl: '',
    version: '1.0.0',
    updateMessage: '',
    price: 0,
    defaultDurationDays: 30,
    defaultMaxMachines: 1,
    active: true,
    imageUrl: ''
  }
}

const saveTool = async () => {
  if (!toolForm.value.name) {
    Swal.fire('Lỗi', 'Vui lòng nhập tên Tool', 'error')
    return
  }
  try {
    if (editingId.value) {
      await apiClient.put(`/admin/tools/${editingId.value}`, toolForm.value)
      Swal.fire('Thành công', 'Cập nhật thành công', 'success')
    } else {
      await apiClient.post('/admin/tools', toolForm.value)
      Swal.fire('Thành công', 'Thêm mới thành công', 'success')
    }
    cancelEdit()
    fetchTools()
  } catch (err: any) {
    Swal.fire('Lỗi', err.response?.data?.error || 'Đã có lỗi xảy ra', 'error')
  }
}

const deleteTool = async (id: number) => {
  const confirm = await Swal.fire({
    title: 'Xác nhận xóa?',
    text: 'Tất cả các keys thuộc tool này cũng sẽ bị ảnh hưởng!',
    icon: 'warning',
    showCancelButton: true,
    confirmButtonText: 'Xóa',
    cancelButtonText: 'Hủy',
    buttonsStyling: false,
    customClass: {
      confirmButton: 'px-4 py-2 bg-rose-600 hover:bg-rose-500 text-white rounded-xl font-bold text-sm mr-3',
      cancelButton: 'px-4 py-2 bg-slate-600 hover:bg-slate-700 text-white rounded-xl font-bold text-sm'
    }
  })
  if (confirm.isConfirmed) {
    try {
      await apiClient.delete(`/admin/tools/${id}`)
      Swal.fire('Thành công', 'Đã xóa Tool', 'success')
      if (selectedToolIdForKeys.value === id) {
        selectedToolIdForKeys.value = null
      }
      fetchTools()
    } catch (err: any) {
      Swal.fire('Lỗi', err.response?.data?.error || 'Đã có lỗi xảy ra', 'error')
    }
  }
}

const viewKeys = async (toolId: number) => {
  selectedToolIdForKeys.value = toolId
  loadingKeys.value = true
  try {
    const res = await apiClient.get(`/admin/tools/${toolId}/keys?page=0&size=1000`)
    keys.value = res.data.content
  } catch (err: any) {
    Swal.fire('Lỗi', 'Không thể lấy danh sách Keys', 'error')
  } finally {
    loadingKeys.value = false
  }
}

const generateKeys = async () => {
  if (!selectedToolIdForKeys.value) return
  const { value: qty } = await Swal.fire({
    title: 'Tạo Keys Mới',
    input: 'number',
    inputLabel: 'Số lượng Key cần tạo',
    inputValue: 10,
    showCancelButton: true,
    confirmButtonText: 'Tạo',
    cancelButtonText: 'Hủy',
    buttonsStyling: false,
    customClass: {
      confirmButton: 'px-4 py-2 bg-emerald-600 hover:bg-emerald-500 text-white rounded-xl font-bold text-sm mr-3',
      cancelButton: 'px-4 py-2 bg-slate-600 hover:bg-slate-700 text-white rounded-xl font-bold text-sm',
      input: 'rounded-lg border-slate-300 dark:bg-slate-700 dark:text-white dark:border-slate-600'
    }
  })
  if (qty) {
    try {
      const tool = tools.value.find(t => t.id === selectedToolIdForKeys.value)
      const res = await apiClient.post(`/admin/tools/${selectedToolIdForKeys.value}/keys/generate`, {
        quantity: parseInt(qty),
        durationDays: tool?.defaultDurationDays || 30,
        maxMachines: tool?.defaultMaxMachines || 1
      })
      Swal.fire('Thành công', res.data.message, 'success')
      viewKeys(selectedToolIdForKeys.value)
    } catch (err: any) {
      Swal.fire('Lỗi', err.response?.data?.error || 'Tạo Key thất bại', 'error')
    }
  }
}

const resetHwid = async (keyId: number) => {
  const confirm = await Swal.fire({
    title: 'Reset thiết bị?',
    text: 'Xóa lịch sử liên kết máy (HWID) để người dùng có thể kích hoạt trên máy khác.',
    icon: 'question',
    showCancelButton: true,
    confirmButtonText: 'Reset',
    cancelButtonText: 'Hủy',
    buttonsStyling: false,
    customClass: {
      confirmButton: 'px-4 py-2 bg-amber-600 hover:bg-amber-500 text-white rounded-xl font-bold text-sm mr-3',
      cancelButton: 'px-4 py-2 bg-slate-600 hover:bg-slate-700 text-white rounded-xl font-bold text-sm'
    }
  })
  if (confirm.isConfirmed) {
    try {
      const res = await apiClient.post(`/admin/tools/keys/${keyId}/reset-hwid`)
      Swal.fire('Thành công', res.data.message, 'success')
      if (selectedToolIdForKeys.value) {
        viewKeys(selectedToolIdForKeys.value)
      }
    } catch (err: any) {
      Swal.fire('Lỗi', err.response?.data?.error || 'Reset thất bại', 'error')
    }
  }
}

const formatDate = (dateStr: string | undefined) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('vi-VN')
}
</script>

<template>
  <div class="space-y-6">
    <!-- Header -->
    <div class="bg-white/[0.02] backdrop-blur-2xl p-6 rounded-3xl border border-white/5 flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 relative overflow-hidden shadow-[0_8px_30px_rgba(0,0,0,0.12)]">
      <div class="absolute top-0 right-0 w-64 h-64 bg-indigo-500/10 rounded-full blur-[100px] pointer-events-none -translate-y-1/2 translate-x-1/2"></div>
      <div>
        <h3 class="text-2xl font-black text-white flex items-center gap-3 tracking-tight">
          <span class="p-2.5 bg-indigo-500/20 text-indigo-400 rounded-xl border border-indigo-500/30">🛠️</span>
          Quản Lý Tools & Keys
        </h3>
        <p class="text-sm text-slate-400 mt-2 font-medium">Thêm, sửa phần mềm và quản lý mã kích hoạt bản quyền.</p>
      </div>
      <div class="flex gap-2">
        <div class="bg-white/5 border border-white/10 rounded-xl px-4 py-2 text-xs">
          <span class="text-slate-400 font-bold">Tổng Tools:</span>
          <span class="text-white font-black ml-1">{{ tools.length }}</span>
        </div>
        <div class="bg-emerald-500/10 border border-emerald-500/20 rounded-xl px-4 py-2 text-xs">
          <span class="text-slate-400 font-bold">Đang bán:</span>
          <span class="text-emerald-300 font-black ml-1">{{ totalActive }}</span>
        </div>
      </div>
    </div>

    <!-- Main grid -->
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      <!-- LEFT: Tool Cards -->
      <div class="lg:col-span-2 space-y-4">
        <div class="bg-white/[0.02] backdrop-blur-2xl rounded-3xl border border-white/5 p-5">
          <h4 class="text-base font-black text-white mb-4 flex items-center gap-2">
            <span class="text-indigo-400">📦</span> Danh sách phần mềm
          </h4>
          <div v-if="loading" class="py-12 text-center">
            <span class="animate-spin inline-block w-8 h-8 border-2 border-indigo-400 border-t-transparent rounded-full"></span>
          </div>
          <div v-else-if="tools.length === 0" class="py-12 text-center text-slate-500">
            <div class="text-3xl mb-2">📦</div>
            <p class="text-sm font-bold">Chưa có phần mềm nào. Sử dụng biểu mẫu bên phải để tạo mới.</p>
          </div>
          <div v-else class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div v-for="t in tools" :key="t.id"
              :class="editingId === t.id ? 'ring-2 ring-indigo-500/50 border-indigo-500/30' : 'border-white/5 hover:border-indigo-500/30'"
              class="bg-white/[0.03] border rounded-2xl p-5 flex flex-col justify-between transition-all">
              <div>
                <div class="flex justify-between items-start gap-3 mb-3">
                  <h5 class="font-black text-white leading-snug">{{ t.name }}</h5>
                  <span :class="t.active ? 'bg-emerald-500/10 text-emerald-300 border-emerald-500/30' : 'bg-slate-500/10 text-slate-400 border-white/10'" class="px-2 py-0.5 text-[10px] font-black rounded-full border flex items-center gap-1">
                    <span :class="t.active ? 'bg-emerald-400 animate-pulse' : 'bg-slate-500'" class="w-1.5 h-1.5 rounded-full"></span>
                    {{ t.active ? 'Active' : 'Locked' }}
                  </span>
                </div>
                <p class="text-slate-400 text-xs line-clamp-2 leading-relaxed mb-4">
                  {{ t.description || 'Không có mô tả chi tiết.' }}
                </p>
                <div class="grid grid-cols-2 gap-2 text-[11px] bg-black/20 p-3 rounded-xl border border-white/5">
                  <div>
                    <div class="text-slate-500 mb-0.5">Giá bán</div>
                    <div class="font-black text-emerald-300">{{ Number(t.price).toLocaleString('vi-VN') }}đ</div>
                  </div>
                  <div>
                    <div class="text-slate-500 mb-0.5">Phiên bản</div>
                    <div class="font-mono font-bold text-indigo-300">v{{ t.version || '1.0.0' }}</div>
                  </div>
                  <div>
                    <div class="text-slate-500 mb-0.5">Hạn</div>
                    <div class="font-bold text-slate-200">{{ t.defaultDurationDays }} ngày</div>
                  </div>
                  <div>
                    <div class="text-slate-500 mb-0.5">HWID</div>
                    <div class="font-bold text-slate-200">💻 {{ t.defaultMaxMachines }}</div>
                  </div>
                </div>
              </div>
              <div class="pt-3 mt-3 border-t border-white/5 flex justify-between items-center gap-2">
                <button @click="viewKeys(t.id)" class="px-3 py-1.5 bg-indigo-500/10 hover:bg-indigo-500/20 text-indigo-300 border border-indigo-500/20 rounded-lg text-xs font-bold transition-all">
                  🔑 Kho Keys
                </button>
                <div class="flex gap-1">
                  <button @click="editTool(t)" class="p-1.5 text-slate-400 hover:text-indigo-300 hover:bg-white/5 rounded-lg transition-all" title="Chỉnh sửa">✏️</button>
                  <button @click="deleteTool(t.id)" class="p-1.5 text-slate-400 hover:text-rose-300 hover:bg-white/5 rounded-lg transition-all" title="Xóa">🗑️</button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- RIGHT: Sticky Form -->
      <div class="lg:col-span-1">
        <div class="sticky top-6 bg-white/[0.02] backdrop-blur-2xl border border-white/5 rounded-3xl p-5 space-y-4">
          <h4 class="text-base font-black text-white flex items-center gap-2">
            <span class="text-indigo-400">{{ editingId ? '📝' : '✨' }}</span>
            {{ editingId ? 'Cập Nhật Tool' : 'Thêm Tool Mới' }}
          </h4>
          <div class="space-y-3">
            <div>
              <label class="block text-[10px] font-black text-slate-400 uppercase tracking-widest mb-1.5">Tên phần mềm</label>
              <input v-model="toolForm.name" type="text" class="w-full bg-black/30 border border-white/10 rounded-xl px-4 py-2 text-sm text-white focus:outline-none focus:border-indigo-500" placeholder="Ví dụ: FB Auto Bot" />
            </div>
            <div>
              <label class="block text-[10px] font-black text-slate-400 uppercase tracking-widest mb-1.5">Giá bán (VND)</label>
              <input v-model="toolForm.price" type="number" class="w-full bg-black/30 border border-white/10 rounded-xl px-4 py-2 text-sm text-white focus:outline-none focus:border-indigo-500" />
            </div>
            <div class="grid grid-cols-2 gap-3">
              <div>
                <label class="block text-[10px] font-black text-slate-400 uppercase tracking-widest mb-1.5">Link tải</label>
                <input v-model="toolForm.downloadUrl" type="text" class="w-full bg-black/30 border border-white/10 rounded-xl px-3 py-2 text-xs text-white focus:outline-none focus:border-indigo-500" />
              </div>
              <div>
                <label class="block text-[10px] font-black text-slate-400 uppercase tracking-widest mb-1.5">Ảnh banner</label>
                <input v-model="toolForm.imageUrl" type="text" class="w-full bg-black/30 border border-white/10 rounded-xl px-3 py-2 text-xs text-white focus:outline-none focus:border-indigo-500" />
              </div>
            </div>
            <div class="grid grid-cols-3 gap-3">
              <div>
                <label class="block text-[10px] font-black text-slate-400 uppercase tracking-widest mb-1.5">Ver</label>
                <input v-model="toolForm.version" type="text" class="w-full bg-black/30 border border-white/10 rounded-xl px-3 py-2 text-xs text-white focus:outline-none focus:border-indigo-500 font-mono" placeholder="1.0.0" />
              </div>
              <div>
                <label class="block text-[10px] font-black text-slate-400 uppercase tracking-widest mb-1.5">Ngày</label>
                <input v-model="toolForm.defaultDurationDays" type="number" class="w-full bg-black/30 border border-white/10 rounded-xl px-3 py-2 text-xs text-white focus:outline-none focus:border-indigo-500" />
              </div>
              <div>
                <label class="block text-[10px] font-black text-slate-400 uppercase tracking-widest mb-1.5">HWID</label>
                <input v-model="toolForm.defaultMaxMachines" type="number" class="w-full bg-black/30 border border-white/10 rounded-xl px-3 py-2 text-xs text-white focus:outline-none focus:border-indigo-500" />
              </div>
            </div>
            <div>
              <label class="block text-[10px] font-black text-slate-400 uppercase tracking-widest mb-1.5">Thông báo cập nhật</label>
              <textarea v-model="toolForm.updateMessage" rows="2" class="w-full bg-black/30 border border-white/10 rounded-xl px-4 py-2 text-xs text-white focus:outline-none focus:border-indigo-500" placeholder="Viết thông báo cập nhật mới..."></textarea>
            </div>
            <div>
              <label class="block text-[10px] font-black text-slate-400 uppercase tracking-widest mb-1.5">Mô tả sản phẩm</label>
              <textarea v-model="toolForm.description" rows="3" class="w-full bg-black/30 border border-white/10 rounded-xl px-4 py-2 text-xs text-white focus:outline-none focus:border-indigo-500" placeholder="Mô tả công cụ hỗ trợ người mua..."></textarea>
            </div>
            <label class="flex items-center gap-2 pt-2">
              <input v-model="toolForm.active" type="checkbox" class="h-4 w-4 rounded border-white/20 bg-black/40 text-indigo-500 focus:ring-0" />
              <span class="text-xs font-bold text-slate-300">Mở bán (Active)</span>
            </label>
            <div class="flex gap-2 pt-2 border-t border-white/5">
              <button @click="saveTool" class="flex-1 py-2.5 bg-indigo-600 hover:bg-indigo-500 text-white rounded-xl text-xs font-black shadow-[0_0_20px_rgba(79,70,229,0.4)] transition-all">
                {{ editingId ? 'Cập Nhật' : 'Tạo Mới' }}
              </button>
              <button v-if="editingId" @click="cancelEdit" class="px-4 py-2.5 bg-white/5 hover:bg-white/10 text-slate-300 rounded-xl text-xs font-bold transition-all">Hủy</button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- License Keys Table -->
    <transition name="fade">
      <div v-if="selectedToolIdForKeys !== null" class="bg-white/[0.02] backdrop-blur-2xl rounded-3xl border border-white/5 p-6 mt-6">
        <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 pb-5 border-b border-white/5 mb-5">
          <div>
            <h4 class="text-lg font-black text-white flex items-center gap-2">
              <span class="text-amber-300">🗝️</span> Kho Key Bản Quyền
            </h4>
            <p class="text-xs text-slate-400 mt-1">
              Phần mềm: <span class="font-bold text-indigo-300">{{ selectedToolName }}</span> (ID: #{{ selectedToolIdForKeys }})
            </p>
          </div>
          <div class="flex items-center gap-2">
            <button @click="generateKeys" class="px-4 py-2 bg-emerald-600 hover:bg-emerald-500 text-white rounded-xl text-xs font-bold transition-all">➕ Tạo Keys</button>
            <button @click="selectedToolIdForKeys = null" class="px-4 py-2 bg-white/5 hover:bg-white/10 text-slate-300 rounded-xl text-xs font-bold transition-all">Đóng Kho</button>
          </div>
        </div>

        <div class="flex flex-col sm:flex-row gap-3 mb-5">
          <input v-model="keySearchQuery" type="text" placeholder="Tìm key / username..." class="flex-1 bg-black/30 border border-white/10 rounded-xl pl-4 pr-4 py-2.5 text-xs text-white placeholder:text-slate-500 focus:outline-none focus:border-indigo-500" />
          <select v-model="keyStatusFilter" class="bg-black/30 border border-white/10 rounded-xl px-4 py-2.5 text-xs text-white focus:outline-none focus:border-indigo-500">
            <option value="ALL">Tất cả</option>
            <option value="AVAILABLE">AVAILABLE</option>
            <option value="SOLD">SOLD</option>
            <option value="BANNED">BANNED</option>
            <option value="EXPIRED">EXPIRED</option>
          </select>
        </div>

        <div class="overflow-x-auto border border-white/5 rounded-xl">
          <table class="min-w-full">
            <thead class="bg-white/[0.02] text-slate-400 text-xs">
              <tr>
                <th class="p-4 text-left font-black uppercase tracking-wider">Mã Key</th>
                <th class="p-4 text-left font-black uppercase tracking-wider">Trạng thái</th>
                <th class="p-4 text-left font-black uppercase tracking-wider">Người mua</th>
                <th class="p-4 text-left font-black uppercase tracking-wider">Ngày mua</th>
                <th class="p-4 text-left font-black uppercase tracking-wider">Hết hạn</th>
                <th class="p-4 text-right font-black uppercase tracking-wider">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="loadingKeys">
                <td colspan="6" class="p-8 text-center text-indigo-300">
                  <span class="animate-spin inline-block w-8 h-8 border-2 border-indigo-400 border-t-transparent rounded-full"></span>
                </td>
              </tr>
              <tr v-else-if="filteredKeys.length === 0">
                <td colspan="6" class="p-8 text-center text-slate-500">Không có key nào.</td>
              </tr>
              <tr v-else v-for="k in filteredKeys" :key="k.id" class="border-t border-white/5 hover:bg-white/[0.04] transition-colors">
                <td class="p-4 font-mono text-xs text-slate-200">{{ k.keyString }}</td>
                <td class="p-4">
                  <span :class="[
                    k.status === 'AVAILABLE' ? 'bg-emerald-500/10 text-emerald-300 border-emerald-500/30' :
                    k.status === 'SOLD' ? 'bg-blue-500/10 text-blue-300 border-blue-500/30' :
                    k.status === 'EXPIRED' ? 'bg-amber-500/10 text-amber-300 border-amber-500/30' :
                    'bg-rose-500/10 text-rose-300 border-rose-500/30'
                  ]" class="px-2.5 py-0.5 text-[10px] font-black rounded-full border">{{ k.status }}</span>
                </td>
                <td class="p-4 text-xs text-slate-300 font-bold">{{ k.user ? k.user.username : '-' }}</td>
                <td class="p-4 text-xs text-slate-400 font-mono">{{ formatDate(k.purchasedAt) }}</td>
                <td class="p-4 text-xs text-slate-400 font-mono">{{ formatDate(k.expiresAt) }}</td>
                <td class="p-4 text-right">
                  <button v-if="k.status === 'SOLD'" @click="resetHwid(k.id)" class="px-3 py-1 bg-amber-500/10 hover:bg-amber-500/20 text-amber-300 border border-amber-500/30 rounded-lg text-[10px] font-black transition-all">
                    ⚡ Reset
                  </button>
                  <span v-else class="text-slate-500 italic text-[11px]">-</span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </transition>
  </div>
</template>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.35s ease, transform 0.35s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(15px);
}
</style>
