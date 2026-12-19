<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import Swal from 'sweetalert2'
import { useDeploy } from '../composables/useDeploy'
import { usePremium } from '../composables/usePremium'

const {
  servers, projects, logs, history, loading, error,
  fetchServers, addServer, deleteServer,
  fetchProjects, startProject, redeployProject, stopProject, updateProject,
  fetchLogs, fetchHistory, rollbackProject, registerWebhook
} = useDeploy()

const { status: premium } = usePremium()

const activeTab = ref<'servers' | 'projects' | 'history'>('projects')

// ── Servers ──────────────────────────────────────────────
const showServerForm = ref(false)
const serverForm = ref({ name: '', ip: '', user: '', password: '' })
const submittingServer = ref(false)

const submitServer = async () => {
  if (!serverForm.value.ip || !serverForm.value.user) {
    Swal.fire('Lỗi', 'Nhập IP và username VPS', 'warning'); return
  }
  submittingServer.value = true
  try {
    await addServer({ ...serverForm.value, user: serverForm.value.user })
    serverForm.value = { name: '', ip: '', user: '', password: '' }
    showServerForm.value = false
    Swal.fire({ icon: 'success', title: 'Đã thêm VPS', timer: 1500, showConfirmButton: false })
  } catch (e: any) {
    Swal.fire('Lỗi', e?.response?.data?.error || 'Thêm thất bại', 'error')
  } finally {
    submittingServer.value = false
  }
}

const removeServer = async (id: number) => {
  const r = await Swal.fire({ title: 'Xoá VPS này?', icon: 'warning', showCancelButton: true, confirmButtonText: 'Xoá', cancelButtonText: 'Hủy', buttonsStyling: false, customClass: { confirmButton: 'px-4 py-2 bg-rose-600 hover:bg-rose-500 text-white rounded-xl font-bold text-sm mr-3', cancelButton: 'px-4 py-2 bg-slate-600 hover:bg-slate-700 text-white rounded-xl font-bold text-sm' } })
  if (r.isConfirmed) {
    try { await deleteServer(id) } catch (e: any) { Swal.fire('Lỗi', e?.response?.data?.error || 'Xoá thất bại', 'error') }
  }
}

const fillServer = (srv: any) => {
  projectForm.value.vpsIp = srv.ip
  projectForm.value.vpsUser = srv.username
  projectForm.value.vpsPassword = srv.password || ''
  showProjectForm.value = true
}

// ── Projects ──────────────────────────────────────────────
const showProjectForm = ref(false)
const projectForm = ref<any>({
  repoFullName: '',
  repoBranch: 'main',
  repoPath: '',
  platform: 'nodejs',
  platformVersion: '',
  appPort: 3000,
  vpsIp: '',
  vpsUser: '',
  vpsPassword: '',
  dbType: 'none',
  dbName: '',
  dbUsername: '',
  dbPassword: '',
  dbPublicAccess: false,
  deployKeyTitle: '',
  autoCi: false,
  autoNginx: false
})
const submittingProject = ref(false)

const submitProject = async () => {
  if (!projectForm.value.repoFullName || !projectForm.value.vpsIp) {
    Swal.fire('Lỗi', 'Nhập repo và IP VPS', 'warning'); return
  }
  submittingProject.value = true
  try {
    const res = await startProject({ ...projectForm.value })
    showProjectForm.value = false
    projectForm.value = { repoFullName: '', repoBranch: 'main', repoPath: '', platform: 'nodejs', platformVersion: '', appPort: 3000, vpsIp: '', vpsUser: '', vpsPassword: '', dbType: 'none', dbName: '', dbUsername: '', dbPassword: '', dbPublicAccess: false, deployKeyTitle: '', autoCi: false, autoNginx: false }
    Swal.fire({ icon: 'success', title: 'Đã tạo và triển khai', html: `Config ID: ${res.configId}`, timer: 2000, showConfirmButton: false })
  } catch (e: any) {
    Swal.fire('Lỗi', e?.response?.data?.error || 'Tạo thất bại', 'error')
  } finally {
    submittingProject.value = false
  }
}

const doStart = async (id: number) => {
  try { await redeployProject(id) } catch (e: any) { Swal.fire('Lỗi', e?.response?.data?.error || 'Lỗi', 'error') }
}
const doStop = async (id: number) => {
  try { await stopProject(id) } catch (e: any) { Swal.fire('Lỗi', e?.response?.data?.error || 'Lỗi', 'error') }
}

const doRollback = async (project: any) => {
  const { value: sha } = await Swal.fire({
    title: 'Rollback dự án', input: 'text', inputLabel: 'Commit SHA cần rollback',
    showCancelButton: true, confirmButtonText: 'Rollback', cancelButtonText: 'Hủy',
    buttonsStyling: false,
    customClass: { confirmButton: 'px-4 py-2 bg-amber-600 hover:bg-amber-500 text-white rounded-xl font-bold text-sm mr-3', cancelButton: 'px-4 py-2 bg-slate-600 hover:bg-slate-700 text-white rounded-xl font-bold text-sm', input: 'rounded-lg border-slate-300 dark:bg-slate-700 dark:text-white dark:border-slate-600' }
  })
  if (sha) {
    try { await rollbackProject(project.id, sha); Swal.fire({ icon: 'success', title: 'Rollback đã kích hoạt', timer: 1500, showConfirmButton: false }) }
    catch (e: any) { Swal.fire('Lỗi', e?.response?.data?.error || 'Lỗi', 'error') }
  }
}

const doWebhook = async (project: any) => {
  try {
    const res = await registerWebhook(project.repoFullName)
    Swal.fire({ icon: 'success', title: 'Webhook đã đăng ký', html: `URL: <code>${res.url}</code><br/>Secret: <code>${res.secret}</code>`, timer: 6000, showConfirmButton: false })
  } catch (e: any) { Swal.fire('Lỗi', e?.response?.data?.error || 'Lỗi', 'error') }
}

const toggleFlag = async (project: any, field: 'autoCi' | 'autoNginx') => {
  try { await updateProject(project.id, { ...project, [field]: !project[field] }) }
  catch (e: any) { Swal.fire('Lỗi', e?.response?.data?.error || 'Lỗi', 'error') }
}

// ── Logs ─────────────────────────────────────────────────
const showLogsModal = ref(false)
const logsProjectId = ref<number | null>(null)
let logsInterval: any = null

const openLogs = async (id: number) => {
  logsProjectId.value = id
  showLogsModal.value = true
  await fetchLogs(id)
  if (logsInterval) clearInterval(logsInterval)
  logsInterval = setInterval(async () => { await fetchLogs(id) }, 4000)
}

const closeLogs = () => {
  showLogsModal.value = false
  logsProjectId.value = null
  if (logsInterval) { clearInterval(logsInterval); logsInterval = null }
}

// ── Init ─────────────────────────────────────────────────
onMounted(async () => {
  await Promise.all([fetchServers(), fetchProjects()])
})
onUnmounted(() => { if (logsInterval) clearInterval(logsInterval) })

// ── Helpers ──────────────────────────────────────────────
const dailyUsed = computed(() => premium.value?.dailyAutoDeployUsed ?? 0)
const dailyLimit = computed(() => {
  const l = premium.value?.dailyAutoDeployLimit ?? 5
  return l >= 2147483647 ? '∞' : l
})
const dailyPct = computed(() => {
  if (typeof dailyLimit.value === 'string') return 0
  return Math.min(100, Math.round((dailyUsed.value / (dailyLimit.value || 5)) * 100))
})
const formatDate = (s: any) => s ? new Date(s).toLocaleString('vi-VN') : '—'
const logLines = computed(() => logsProjectId.value ? (logs.value[logsProjectId.value] || []) : [])
</script>

<template>
  <div class="space-y-5 pb-12 animate-fade-in">

    <!-- Header -->
    <div class="rounded-2xl bg-gradient-to-r from-slate-900 via-indigo-950 to-fuchsia-950 p-6 text-white shadow-xl relative overflow-hidden">
      <div class="absolute -top-20 -right-20 w-72 h-72 bg-indigo-500/20 rounded-full filter blur-[120px]"></div>
      <div class="absolute -bottom-20 -left-20 w-72 h-72 bg-fuchsia-500/20 rounded-full filter blur-[120px]"></div>
      <div class="relative z-10 flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <h1 class="text-2xl md:text-3xl font-black tracking-tight flex items-center gap-2">
            <span>🚀</span> VPS Deploy
          </h1>
          <p class="text-slate-300 text-xs md:text-sm mt-1">Tự động triển khai CI/CD lên VPS của bạn.</p>
        </div>
        <button @click="fetchProjects()" :disabled="loading"
          class="px-4 py-2 bg-white/10 hover:bg-white/20 border border-white/20 text-white rounded-xl text-xs font-bold transition-all">
          🔄 Làm mới
        </button>
      </div>
    </div>

    <!-- Daily usage banner -->
    <div class="rounded-2xl border border-white/10 bg-white/[0.02] backdrop-blur-xl p-4 flex items-center gap-4">
      <div class="flex-1">
        <div class="text-xs text-slate-400 font-bold mb-1">Lượt manual deploy hôm nay</div>
        <div class="w-full h-2 bg-white/5 rounded-full overflow-hidden border border-white/10">
          <div class="h-full bg-gradient-to-r from-indigo-500 to-fuchsia-500 transition-all" :style="{ width: dailyPct + '%' }"></div>
        </div>
      </div>
      <div class="text-right">
        <div class="text-xl font-black text-white">{{ dailyUsed }} <span class="text-slate-400 text-sm">/ {{ dailyLimit }}</span></div>
        <div v-if="premium && premium.tier !== 'free'" class="text-[10px] text-indigo-300 font-bold">Premium – không giới hạn</div>
        <div v-else class="text-[10px] text-slate-400">Free – giới hạn 5 lượt/ngày</div>
      </div>
    </div>

    <!-- Error -->
    <div v-if="error" class="rounded-xl border border-rose-500/30 bg-rose-500/10 p-3 text-rose-200 text-sm font-bold">{{ error }}</div>

    <!-- Tabs -->
    <div class="flex gap-2 border-b border-white/5">
      <button @click="activeTab = 'projects'" :class="['px-5 py-2.5 rounded-t-xl border-b-2 font-black text-xs uppercase tracking-widest transition-all', activeTab === 'projects' ? 'bg-indigo-500/20 text-indigo-300 border-indigo-500/40' : 'bg-white/5 text-slate-400 border-transparent hover:bg-white/10']">
        🚀 Dự án
      </button>
      <button @click="activeTab = 'servers'; fetchServers()" :class="['px-5 py-2.5 rounded-t-xl border-b-2 font-black text-xs uppercase tracking-widest transition-all', activeTab === 'servers' ? 'bg-emerald-500/20 text-emerald-300 border-emerald-500/40' : 'bg-white/5 text-slate-400 border-transparent hover:bg-white/10']">
        🖥️ VPS
      </button>
      <button @click="activeTab = 'history'; fetchHistory()" :class="['px-5 py-2.5 rounded-t-xl border-b-2 font-black text-xs uppercase tracking-widest transition-all', activeTab === 'history' ? 'bg-fuchsia-500/20 text-fuchsia-300 border-fuchsia-500/40' : 'bg-white/5 text-slate-400 border-transparent hover:bg-white/10']">
        📜 Lịch sử
      </button>
    </div>

    <!-- ════════════════ TAB: DỰ ÁN ════════════════ -->
    <div v-if="activeTab === 'projects'" class="space-y-4">

      <!-- New project button -->
      <div class="flex justify-end">
        <button @click="showProjectForm = !showProjectForm"
          class="px-5 py-2.5 bg-indigo-600 hover:bg-indigo-500 text-white rounded-xl text-xs font-black shadow-[0_0_20px_rgba(79,70,229,0.4)] transition-all">
          {{ showProjectForm ? '✕ Đóng' : '➕ Tạo dự án mới' }}
        </button>
      </div>

      <!-- New project form -->
      <div v-if="showProjectForm" class="rounded-2xl border border-indigo-500/30 bg-white/[0.02] backdrop-blur-xl p-5 space-y-4">
        <h3 class="text-sm font-black text-indigo-200 uppercase tracking-widest">📦 Thông tin Git & VPS</h3>
        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label class="block text-[10px] font-bold text-slate-400 uppercase mb-1">Repo (owner/name)</label>
            <input v-model="projectForm.repoFullName" type="text" class="w-full bg-black/30 border border-white/10 rounded-xl px-4 py-2 text-sm text-white focus:outline-none focus:border-indigo-500" placeholder="owner/repo" />
          </div>
          <div>
            <label class="block text-[10px] font-bold text-slate-400 uppercase mb-1">Branch</label>
            <input v-model="projectForm.repoBranch" type="text" class="w-full bg-black/30 border border-white/10 rounded-xl px-4 py-2 text-sm text-white focus:outline-none focus:border-indigo-500" placeholder="main" />
          </div>
          <div>
            <label class="block text-[10px] font-bold text-slate-400 uppercase mb-1">Platform</label>
            <select v-model="projectForm.platform" class="w-full bg-black/30 border border-white/10 rounded-xl px-4 py-2 text-sm text-white focus:outline-none focus:border-indigo-500">
              <option value="nodejs">Node.js</option>
              <option value="java">Java</option>
              <option value="php">PHP</option>
              <option value="frontend">Frontend</option>
            </select>
          </div>
          <div>
            <label class="block text-[10px] font-bold text-slate-400 uppercase mb-1">App Port</label>
            <input v-model="projectForm.appPort" type="number" class="w-full bg-black/30 border border-white/10 rounded-xl px-4 py-2 text-sm text-white focus:outline-none focus:border-indigo-500" />
          </div>
          <div>
            <label class="block text-[10px] font-bold text-slate-400 uppercase mb-1">IP VPS</label>
            <input v-model="projectForm.vpsIp" type="text" class="w-full bg-black/30 border border-white/10 rounded-xl px-4 py-2 text-sm text-white focus:outline-none focus:border-indigo-500" placeholder="1.2.3.4" />
          </div>
          <div>
            <label class="block text-[10px] font-bold text-slate-400 uppercase mb-1">VPS Username</label>
            <input v-model="projectForm.vpsUser" type="text" class="w-full bg-black/30 border border-white/10 rounded-xl px-4 py-2 text-sm text-white focus:outline-none focus:border-indigo-500" />
          </div>
          <div class="md:col-span-2">
            <label class="block text-[10px] font-bold text-slate-400 uppercase mb-1">VPS Password</label>
            <input v-model="projectForm.vpsPassword" type="password" class="w-full bg-black/30 border border-white/10 rounded-xl px-4 py-2 text-sm text-white focus:outline-none focus:border-indigo-500" />
          </div>
          <div class="md:col-span-2">
            <label class="block text-[10px] font-bold text-slate-400 uppercase mb-1">DB Type</label>
            <select v-model="projectForm.dbType" class="w-full bg-black/30 border border-white/10 rounded-xl px-4 py-2 text-sm text-white focus:outline-none focus:border-indigo-500">
              <option value="none">None</option>
              <option value="mysql">MySQL</option>
            </select>
          </div>
          <template v-if="projectForm.dbType !== 'none'">
            <div>
              <label class="block text-[10px] font-bold text-slate-400 uppercase mb-1">DB Name</label>
              <input v-model="projectForm.dbName" type="text" class="w-full bg-black/30 border border-white/10 rounded-xl px-4 py-2 text-sm text-white focus:outline-none focus:border-indigo-500" />
            </div>
            <div>
              <label class="block text-[10px] font-bold text-slate-400 uppercase mb-1">DB Username</label>
              <input v-model="projectForm.dbUsername" type="text" class="w-full bg-black/30 border border-white/10 rounded-xl px-4 py-2 text-sm text-white focus:outline-none focus:border-indigo-500" />
            </div>
            <div class="md:col-span-2">
              <label class="block text-[10px] font-bold text-slate-400 uppercase mb-1">DB Password</label>
              <input v-model="projectForm.dbPassword" type="password" class="w-full bg-black/30 border border-white/10 rounded-xl px-4 py-2 text-sm text-white focus:outline-none focus:border-indigo-500" />
            </div>
          </template>
        </div>

        <!-- Flags -->
        <div class="flex gap-6">
          <label class="flex items-center gap-2 cursor-pointer">
            <input v-model="projectForm.autoCi" type="checkbox" class="h-4 w-4 rounded border-white/20 bg-black/40 text-indigo-500 focus:ring-0" />
            <span class="text-xs font-bold text-indigo-200">🤖 Auto CI/CD (yêu cầu Premium)</span>
          </label>
          <label class="flex items-center gap-2 cursor-pointer">
            <input v-model="projectForm.autoNginx" type="checkbox" class="h-4 w-4 rounded border-white/20 bg-black/40 text-indigo-500 focus:ring-0" />
            <span class="text-xs font-bold text-indigo-200">🌐 Auto Nginx</span>
          </label>
        </div>

        <div class="flex justify-end gap-3 pt-2 border-t border-white/5">
          <button @click="showProjectForm = false" class="px-5 py-2 bg-white/5 hover:bg-white/10 border border-white/10 text-slate-300 rounded-xl text-xs font-bold transition-all">Hủy</button>
          <button @click="submitProject" :disabled="submittingProject" class="px-6 py-2.5 bg-indigo-600 hover:bg-indigo-500 disabled:opacity-50 text-white rounded-xl text-xs font-black shadow-[0_0_20px_rgba(79,70,229,0.4)] transition-all">
            {{ submittingProject ? 'Đang xử lý...' : '🚀 Tạo & Triển khai' }}
          </button>
        </div>
      </div>

      <!-- Project list -->
      <div class="space-y-3">
        <div v-if="loading && projects.length === 0" class="py-12 text-center">
          <span class="animate-spin inline-block w-8 h-8 border-2 border-indigo-400 border-t-transparent rounded-full"></span>
        </div>
        <div v-else-if="projects.length === 0" class="py-12 text-center text-slate-500 font-bold text-sm">Chưa có dự án nào.</div>
        <div v-for="p in projects" :key="p.id"
          class="rounded-2xl border border-white/10 bg-white/[0.02] backdrop-blur-xl p-5 hover:border-indigo-500/20 transition-all">

          <!-- Header row -->
          <div class="flex flex-wrap items-start justify-between gap-3 mb-3">
            <div>
              <div class="font-black text-white">{{ p.repoFullName }}</div>
              <div class="text-xs text-slate-400 mt-0.5">
                🌿 {{ p.repoBranch }} &nbsp;|&nbsp; 🖥️ {{ p.vpsIp }} &nbsp;|&nbsp; ⚙️ {{ p.platform }}:{{ p.appPort }}
              </div>
            </div>
            <div class="flex gap-2 flex-wrap">
              <span :class="['px-2 py-0.5 text-[10px] font-black rounded-full border uppercase', p.autoCi ? 'bg-indigo-500/15 text-indigo-300 border-indigo-500/30' : 'bg-white/5 text-slate-400 border-white/10']">🤖 CI</span>
              <span :class="['px-2 py-0.5 text-[10px] font-black rounded-full border uppercase', p.autoNginx ? 'bg-emerald-500/15 text-emerald-300 border-emerald-500/30' : 'bg-white/5 text-slate-400 border-white/10']">🌐 Nginx</span>
            </div>
          </div>

          <!-- Actions -->
          <div class="flex flex-wrap gap-2">
            <button @click="doStart(p.id)" class="px-3 py-1.5 bg-emerald-500/15 hover:bg-emerald-500/25 text-emerald-300 border border-emerald-500/30 rounded-lg text-xs font-black transition-all">🚀 Start</button>
            <button @click="doStop(p.id)" class="px-3 py-1.5 bg-rose-500/10 hover:bg-rose-500/20 text-rose-300 border border-rose-500/20 rounded-lg text-xs font-black transition-all">⏹ Stop</button>
            <button @click="openLogs(p.id)" class="px-3 py-1.5 bg-indigo-500/10 hover:bg-indigo-500/20 text-indigo-300 border border-indigo-500/20 rounded-lg text-xs font-black transition-all">📜 Logs</button>
            <button @click="doWebhook(p)" class="px-3 py-1.5 bg-amber-500/10 hover:bg-amber-500/20 text-amber-300 border border-amber-500/20 rounded-lg text-xs font-black transition-all">🪝 Webhook</button>
            <button @click="doRollback(p)" class="px-3 py-1.5 bg-fuchsia-500/10 hover:bg-fuchsia-500/20 text-fuchsia-300 border border-fuchsia-500/20 rounded-lg text-xs font-black transition-all">⏪ Rollback</button>
            <button @click="toggleFlag(p, 'autoCi')" :class="['px-3 py-1.5 rounded-lg text-xs font-black border transition-all', p.autoCi ? 'bg-indigo-500/20 text-indigo-200 border-indigo-500/40' : 'bg-white/5 text-slate-400 border-white/10']">
              {{ p.autoCi ? '🔓 CI: Bật' : '🔒 CI: Tắt' }}
            </button>
            <button @click="toggleFlag(p, 'autoNginx')" :class="['px-3 py-1.5 rounded-lg text-xs font-black border transition-all', p.autoNginx ? 'bg-emerald-500/20 text-emerald-200 border-emerald-500/40' : 'bg-white/5 text-slate-400 border-white/10']">
              {{ p.autoNginx ? '🔓 Nginx: Bật' : '🔒 Nginx: Tắt' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- ════════════════ TAB: VPS ════════════════ -->
    <div v-if="activeTab === 'servers'" class="space-y-4">

      <div class="flex justify-end">
        <button @click="showServerForm = !showServerForm"
          class="px-5 py-2.5 bg-emerald-600 hover:bg-emerald-500 text-white rounded-xl text-xs font-black shadow-[0_0_20px_rgba(16,185,129,0.4)] transition-all">
          {{ showServerForm ? '✕ Đóng' : '➕ Thêm VPS' }}
        </button>
      </div>

      <div v-if="showServerForm" class="rounded-2xl border border-emerald-500/30 bg-white/[0.02] backdrop-blur-xl p-5 space-y-4">
        <h3 class="text-sm font-black text-emerald-200 uppercase tracking-widest">🖥️ Thông tin VPS</h3>
        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label class="block text-[10px] font-bold text-slate-400 uppercase mb-1">Tên (tuỳ chọn)</label>
            <input v-model="serverForm.name" type="text" class="w-full bg-black/30 border border-white/10 rounded-xl px-4 py-2 text-sm text-white focus:outline-none focus:border-emerald-500" />
          </div>
          <div>
            <label class="block text-[10px] font-bold text-slate-400 uppercase mb-1">IP VPS *</label>
            <input v-model="serverForm.ip" type="text" class="w-full bg-black/30 border border-white/10 rounded-xl px-4 py-2 text-sm text-white focus:outline-none focus:border-emerald-500" placeholder="1.2.3.4" />
          </div>
          <div>
            <label class="block text-[10px] font-bold text-slate-400 uppercase mb-1">Username *</label>
            <input v-model="serverForm.user" type="text" class="w-full bg-black/30 border border-white/10 rounded-xl px-4 py-2 text-sm text-white focus:outline-none focus:border-emerald-500" />
          </div>
          <div>
            <label class="block text-[10px] font-bold text-slate-400 uppercase mb-1">Password</label>
            <input v-model="serverForm.password" type="password" class="w-full bg-black/30 border border-white/10 rounded-xl px-4 py-2 text-sm text-white focus:outline-none focus:border-emerald-500" />
          </div>
        </div>
        <div class="flex justify-end gap-3 pt-2 border-t border-white/5">
          <button @click="showServerForm = false" class="px-5 py-2 bg-white/5 hover:bg-white/10 border border-white/10 text-slate-300 rounded-xl text-xs font-bold transition-all">Hủy</button>
          <button @click="submitServer" :disabled="submittingServer" class="px-6 py-2.5 bg-emerald-600 hover:bg-emerald-500 disabled:opacity-50 text-white rounded-xl text-xs font-black shadow-[0_0_20px_rgba(16,185,129,0.4)] transition-all">
            {{ submittingServer ? 'Đang thêm...' : '💾 Lưu VPS' }}
          </button>
        </div>
      </div>

      <!-- Server list -->
      <div v-if="servers.length === 0" class="py-12 text-center text-slate-500 font-bold text-sm">Chưa có VPS nào.</div>
      <div v-for="srv in servers" :key="srv.id"
        class="rounded-2xl border border-white/10 bg-white/[0.02] backdrop-blur-xl p-5 flex flex-wrap items-center justify-between gap-3 hover:border-emerald-500/20 transition-all">
        <div>
          <div class="font-black text-white">{{ srv.name || '—' }}</div>
          <div class="text-xs text-slate-400 mt-0.5">{{ srv.ip }} &nbsp;|&nbsp; 👤 {{ srv.username }}</div>
        </div>
        <div class="flex gap-2">
          <button @click="fillServer(srv)" class="px-3 py-1.5 bg-indigo-500/10 hover:bg-indigo-500/20 text-indigo-300 border border-indigo-500/20 rounded-lg text-xs font-black transition-all">📋 Dùng cho dự án</button>
          <button @click="removeServer(srv.id)" class="px-3 py-1.5 bg-rose-500/10 hover:bg-rose-500/20 text-rose-300 border border-rose-500/20 rounded-lg text-xs font-black transition-all">🗑️ Xoá</button>
        </div>
      </div>
    </div>

    <!-- ════════════════ TAB: LỊCH SỬ ════════════════ -->
    <div v-if="activeTab === 'history'">
      <div v-if="history.length === 0" class="py-12 text-center text-slate-500 font-bold text-sm">Chưa có lịch sử.</div>
      <div class="space-y-3">
        <div v-for="h in history" :key="h.id"
          class="rounded-2xl border border-white/10 bg-white/[0.02] backdrop-blur-xl p-5 flex flex-wrap items-start justify-between gap-3">
          <div>
            <div class="font-black text-white">{{ h.repoFullName }}</div>
            <div class="text-xs text-slate-400 mt-1">
              🌿 {{ h.branch }} &nbsp;|&nbsp; Trigger: <span :class="['font-bold', h.trigger === 'auto' ? 'text-indigo-300' : 'text-slate-300']">{{ h.trigger }}</span>
              &nbsp;|&nbsp; Commit: <span class="font-mono text-indigo-300">{{ h.commitSha?.substring(0, 7) || '—' }}</span>
            </div>
            <div class="text-xs text-slate-500 mt-0.5">{{ formatDate(h.createdAt) }}</div>
          </div>
          <div class="flex items-center gap-2">
            <span :class="['px-3 py-1 text-[10px] font-black rounded-full border uppercase',
              h.status === 'success' ? 'bg-emerald-500/15 text-emerald-300 border-emerald-500/30'
              : h.status === 'in_progress' ? 'bg-amber-500/15 text-amber-300 border-amber-500/30'
              : 'bg-rose-500/15 text-rose-300 border-rose-500/30']">
              {{ h.status }}
            </span>
            <span v-if="h.durationSeconds" class="text-xs text-slate-400">{{ h.durationSeconds }}s</span>
          </div>
        </div>
      </div>
    </div>

    <!-- ── Logs Modal ── -->
    <transition name="fade">
      <div v-if="showLogsModal" class="fixed inset-0 z-[120] flex items-center justify-center p-4">
        <div class="absolute inset-0 bg-black/70 backdrop-blur-md" @click="closeLogs"></div>
        <div class="relative bg-[#0b1120]/95 border border-white/10 rounded-3xl w-full max-w-3xl max-h-[80vh] shadow-2xl flex flex-col overflow-hidden">
          <div class="p-5 border-b border-white/5 flex items-center justify-between">
            <h3 class="text-base font-black text-white">📜 Logs</h3>
            <button @click="closeLogs" class="text-slate-400 hover:text-white p-2 bg-white/5 rounded-xl border border-white/10">✕</button>
          </div>
          <div class="flex-1 overflow-y-auto p-5 custom-scrollbar font-mono text-xs text-slate-300 space-y-0.5">
            <div v-for="(line, idx) in logLines" :key="idx" :class="[
              line.includes('[ERROR') || line.includes('LỖI') ? 'text-rose-300'
              : line.includes('[DONE') || line.includes('THÀNH CÔNG') || line.includes('HOÀN TẤT') ? 'text-emerald-300'
              : line.includes('INFO') || line.includes('INFO') ? 'text-indigo-300'
              : 'text-slate-400'
            ]">{{ line }}</div>
            <div v-if="logLines.length === 0" class="text-slate-500 text-center py-8">Đang tải logs...</div>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<style scoped>
.fade-enter-active, .fade-leave-active { transition: opacity .3s ease, transform .3s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; transform: translateY(10px); }
</style>
