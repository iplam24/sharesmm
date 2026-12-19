import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { API_CONFIG } from '../config/api.config.js'

export const useDashboardStore = defineStore('dashboard', () => {
  // Shared state
  const activeMainTab = ref('github')
  const userInfo = ref({ balance: 0, totalDeposit: 0, rank: 'Member', isVerified: false })
  const isLinked = ref(false)
  const deployedProjects = ref([])

  // GitHub Repos State
  const repos = ref([])
  const loading = ref(true)
  const error = ref<string | null>(null)

  // Config Wizard Modal State
  const showConfigModal = ref(false)
  const wizardStep = ref(1)
  const configLoading = ref(false)
  const selectedRepo = ref<any>(null)

  // Repo selection details
  const branches = ref([])
  const selectedBranch = ref('main')
  const directories = ref([])
  const currentPath = ref('')
  const pathHistory = ref<string[]>([])

  // VPS Settings
  const vpsIp = ref('')
  const vpsUser = ref('root')
  const vpsPassword = ref('')
  const savedServers = ref<{id?: number, name?: string, ip: string, user: string, password?: string}[]>([])

  const fetchSavedServers = async () => {
    try {
      const response = await fetch(`${API_CONFIG.baseURL}/servers`, {
        headers: { 'Authorization': `Bearer ${localStorage.getItem('authToken')}` }
      })
      if (response.ok) {
        const data = await response.json()
        savedServers.value = data.map((s: any) => ({
          ...s,
          user: s.username
        }))
      }
    } catch (e) {
      console.error(e)
    }
  }

  const saveServer = async (ip: string, user: string, password?: string, name?: string) => {
    try {
      const response = await fetch(`${API_CONFIG.baseURL}/servers`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${localStorage.getItem('authToken')}`
        },
        body: JSON.stringify({ ip, user, password, name })
      })
      if (response.ok) {
        await fetchSavedServers()
      }
    } catch (e) {
      console.error(e)
    }
  }

  // App Settings
  const platform = ref('Node.js')
  const platformVersion = ref('')
  const appPort = ref('')

  // DB Settings
  const dbType = ref('None')
  const dbName = ref('')
  const dbUsername = ref('')
  const dbPassword = ref('')
  const dbPublicAccess = ref(false)

  // CI/CD & Auto-Nginx (premium)
  const autoCi = ref(false)
  const autoNginx = ref(false)

  // Deploy State
  const deployKeyTitle = ref('')
  const deployLogs = ref<string[]>([])
  const activeConfigId = ref<number | null>(null)
  const isEditing = ref(false)
  const logPollingInterval = ref<any>(null)

  // Nginx State
  const nginxVpsIp = ref('')
  const nginxVpsUser = ref('root')
  const nginxVpsPassword = ref('')
  const nginxConfigs = ref([])
  const isNginxLoading = ref(false)
  const nginxDomain = ref('')
  const nginxRoutes = ref([{ path: '/', port: '', isSocket: false, isCors: false }])
  const nginxLogs = ref<string[]>([])
  const showNginxModal = ref(false)
  const nginxWizardStep = ref(1)
  const nginxEnableSsl = ref(false)

  // Premium / Usage State
  type Tier = 'free' | 'pro' | 'enterprise'
  const tier = ref<Tier>('free')
  const dailyAutoDeployUsed = ref(0)
  const dailyAutoDeployLimit = ref(5)
  const nextBillingDate = ref<string | null>(null)
  const premiumStatusLoading = ref(false)
  const upgradeInProgress = ref(false)
  const paymentInfo = ref<{
    walletBalance?: number,
    proPrice?: number,
    enterprisePrice?: number,
    prices?: { pro?: number, enterprise?: number }
  } | null>(null)
  const deployHistory = ref<any[]>([])

  const isPremium = computed(() => tier.value !== 'free')
  const isDailyLimitReached = computed(
    () => tier.value === 'free' && dailyAutoDeployUsed.value >= dailyAutoDeployLimit.value
  )
  const remainingAutoDeploys = computed(() =>
    tier.value === 'free' ? Math.max(0, dailyAutoDeployLimit.value - dailyAutoDeployUsed.value) : Infinity
  )
  const walletBalance = computed(() => paymentInfo.value?.walletBalance ?? userInfo.value?.balance ?? 0)
  const getTierPrice = (newTier: Tier) => {
    if (newTier === 'pro') return paymentInfo.value?.proPrice ?? paymentInfo.value?.prices?.pro ?? 69000
    if (newTier === 'enterprise') return paymentInfo.value?.enterprisePrice ?? paymentInfo.value?.prices?.enterprise ?? 199000
    return 0
  }

  // Toast notifications
  const toasts = ref<{ id: number, type: 'success' | 'error' | 'info', message: string }[]>([])
  let toastSeq = 0
  const showToast = (message: string, type: 'success' | 'error' | 'info' = 'info', durationMs = 3500) => {
    const id = ++toastSeq
    toasts.value.push({ id, type, message })
    if (durationMs > 0) {
      setTimeout(() => removeToast(id), durationMs)
    }
    return id
  }
  const removeToast = (id: number) => {
    toasts.value = toasts.value.filter(t => t.id !== id)
  }

  // Premium actions
  const fetchPremiumStatus = async () => {
    premiumStatusLoading.value = true
    try {
      const response = await fetch(`${API_CONFIG.baseURL}/premium/status`, {
        headers: { 'Authorization': `Bearer ${localStorage.getItem('authToken')}` }
      })
      if (response.ok) {
        const data = await response.json()
        tier.value = (data.tier || 'free') as Tier
        dailyAutoDeployUsed.value = data.dailyDeployUsed ?? data.dailyAutoDeployUsed ?? 0
        dailyAutoDeployLimit.value = data.dailyDeployLimit ?? data.dailyAutoDeployLimit ?? 5
        nextBillingDate.value = data.nextBillingDate || data.premiumExpiresAt || null
        paymentInfo.value = {
          ...(data.paymentInfo || {}),
          walletBalance: data.walletBalance ?? data.balance ?? data.paymentInfo?.walletBalance,
          proPrice: data.proPrice ?? data.prices?.pro ?? data.paymentInfo?.proPrice ?? data.paymentInfo?.prices?.pro,
          enterprisePrice: data.enterprisePrice ?? data.prices?.enterprise ?? data.paymentInfo?.enterprisePrice ?? data.paymentInfo?.prices?.enterprise,
          prices: data.prices ?? data.paymentInfo?.prices
        }
        if (typeof paymentInfo.value.walletBalance === 'number') {
          userInfo.value = { ...userInfo.value, balance: paymentInfo.value.walletBalance }
        }
      }
    } catch (e) {
      console.error('fetchPremiumStatus failed', e)
    } finally {
      premiumStatusLoading.value = false
    }
  }

  const upgradeTier = async (newTier: Tier) => {
    upgradeInProgress.value = true
    try {
      const amount = getTierPrice(newTier)
      const response = await fetch(`${API_CONFIG.baseURL}/premium/upgrade`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${localStorage.getItem('authToken')}`
        },
        body: JSON.stringify({ tier: newTier, amount })
      })
      const data = await response.json().catch(() => ({}))
      if (response.ok) {
        if (typeof data.walletBalance === 'number') {
          paymentInfo.value = { ...(paymentInfo.value || {}), walletBalance: data.walletBalance }
          userInfo.value = { ...userInfo.value, balance: data.walletBalance }
        }
        await fetchPremiumStatus()
        showToast(`Nâng cấp lên ${newTier === 'pro' ? 'Pro' : 'Enterprise'} thành công!`, 'success')
        return { success: true, data }
      }
      showToast(data.error || data.message || 'Nâng cấp thất bại', 'error')
      return { success: false, error: data.error || data.message }
    } catch (e: any) {
      showToast('Lỗi kết nối: ' + e.message, 'error')
      return { success: false, error: e.message }
    } finally {
      upgradeInProgress.value = false
    }
  }

  const syncManualDeployUsage = async () => {
    try {
      await fetchPremiumStatus()
    } catch (e) {
      console.error('syncManualDeployUsage failed', e)
    }
  }

  const registerWebhook = async (repoFullName: string, events: string[] = ['push']) => {
    const response = await fetch(`${API_CONFIG.baseURL}/deploy/webhook/register`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${localStorage.getItem('authToken')}`
      },
      body: JSON.stringify({ repoFullName, events })
    })
    if (!response.ok) {
      const data = await response.json().catch(() => ({}))
      throw new Error(data.error || 'Webhook registration failed')
    }
    return await response.json()
  }

  const fetchDeployHistory = async () => {
    try {
      const response = await fetch(`${API_CONFIG.baseURL}/deploy/history`, {
        headers: { 'Authorization': `Bearer ${localStorage.getItem('authToken')}` }
      })
      if (response.ok) {
        deployHistory.value = await response.json()
      }
    } catch (e) {
      console.error('fetchDeployHistory failed', e)
    }
  }

  const rollbackDeploy = async (deployId: number, commitSha?: string) => {
    const response = await fetch(`${API_CONFIG.baseURL}/deploy/${deployId}/rollback`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${localStorage.getItem('authToken')}`
      },
      body: JSON.stringify({ commitSha })
    })
    if (!response.ok) {
      const data = await response.json().catch(() => ({}))
      throw new Error(data.error || 'Rollback failed')
    }
    return await response.json()
  }

  type MetricSource = Record<string, any>
  type ServerMetrics = { cpu: number, ram: number, disk: number, uptime: number }

  const asMetricSource = (value: any): MetricSource | null => {
    return value && typeof value === 'object' && !Array.isArray(value) ? value : null
  }

  const hasMetricKeys = (source: MetricSource) => {
    const metricKeys = [
      'cpu', 'cpuUsage', 'cpu_usage',
      'ram', 'memory', 'memoryUsage', 'memory_usage',
      'disk', 'diskUsage', 'disk_usage',
      'uptime', 'uptimeSeconds', 'uptime_seconds'
    ]
    return metricKeys.some(key => source[key] !== undefined)
  }

  const pickMetricsSource = (payload: any): MetricSource | null => {
    const root = asMetricSource(payload)
    if (!root) return null

    const data = asMetricSource(root.data)
    const result = asMetricSource(root.result)
    const candidates = [
      asMetricSource(root.metrics),
      data ? asMetricSource(data.metrics) : null,
      data,
      result ? asMetricSource(result.metrics) : null,
      result,
      root
    ]

    return candidates.find((source): source is MetricSource => !!source && hasMetricKeys(source)) || null
  }

  const pickValue = (source: MetricSource, keys: string[]) => {
    for (const key of keys) {
      const value = source[key]
      if (value !== undefined && value !== null && value !== '') return value
    }
    return null
  }

  const toMetricNumber = (value: any) => {
    const normalized = typeof value === 'string' ? value.replace('%', '').trim() : value
    const numberValue = Number(normalized)
    return Number.isFinite(numberValue) ? numberValue : null
  }

  const clampPercent = (value: number) => Math.max(0, Math.min(100, Math.round(value * 10) / 10))

  const normalizeServerMetrics = (payload: any): ServerMetrics => {
    const source = pickMetricsSource(payload)
    if (!source) throw new Error('Backend chưa trả dữ liệu metrics')

    const cpu = toMetricNumber(pickValue(source, ['cpu', 'cpuUsage', 'cpu_usage']))
    const ram = toMetricNumber(pickValue(source, ['ram', 'memory', 'memoryUsage', 'memory_usage']))
    const disk = toMetricNumber(pickValue(source, ['disk', 'diskUsage', 'disk_usage']))
    const uptime = toMetricNumber(pickValue(source, ['uptime', 'uptimeSeconds', 'uptime_seconds']))

    if (cpu === null || ram === null || disk === null || uptime === null) {
      throw new Error('Backend chưa trả đủ dữ liệu metrics')
    }

    return {
      cpu: clampPercent(cpu),
      ram: clampPercent(ram),
      disk: clampPercent(disk),
      uptime: Math.max(0, Math.floor(uptime))
    }
  }

  const fetchServerMetrics = async (serverId: number) => {
    const response = await fetch(`${API_CONFIG.baseURL}/servers/${serverId}/metrics`, {
      headers: { 'Authorization': `Bearer ${localStorage.getItem('authToken')}` }
    })
    const data = await response.json().catch(() => null)
    if (!response.ok) {
      const source = asMetricSource(data)
      throw new Error(source?.error || source?.message || `Không thể tải metrics (${response.status})`)
    }
    return normalizeServerMetrics(data)
  }

  const applyAutoNginxConfig = async (params: {
    configId?: number | null,
    repoFullName: string,
    branch: string,
    appPort?: number | null,
    vpsIp: string,
    vpsUser?: string,
    enableSsl?: boolean,
    domain?: string
  }) => {
    try {
      const response = await fetch(`${API_CONFIG.baseURL}/nginx-auto/auto-config`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${localStorage.getItem('authToken')}`
        },
        body: JSON.stringify(params)
      })
      if (!response.ok) {
        const data = await response.json().catch(() => ({}))
        throw new Error(data.error || 'Auto Nginx config failed')
      }
      return await response.json()
    } catch (e) {
      console.error('applyAutoNginxConfig failed', e)
      throw e
    }
  }

  return {
    activeMainTab,
    userInfo,
    isLinked,
    deployedProjects,
    repos,
    loading,
    error,
    showConfigModal,
    wizardStep,
    configLoading,
    selectedRepo,
    branches,
    selectedBranch,
    directories,
    currentPath,
    pathHistory,
    vpsIp,
    vpsUser,
    vpsPassword,
    savedServers,
    fetchSavedServers,
    saveServer,
    platform,
    platformVersion,
    appPort,
    dbType,
    dbName,
    dbUsername,
    dbPassword,
    dbPublicAccess,
    autoCi,
    autoNginx,
    deployKeyTitle,
    deployLogs,
    activeConfigId,
    isEditing,
    logPollingInterval,
    nginxVpsIp,
    nginxVpsUser,
    nginxVpsPassword,
    nginxConfigs,
    isNginxLoading,
    nginxDomain,
    nginxRoutes,
    nginxLogs,
    showNginxModal,
    nginxWizardStep,
    nginxEnableSsl,
    tier,
    dailyAutoDeployUsed,
    dailyAutoDeployLimit,
    nextBillingDate,
    premiumStatusLoading,
    upgradeInProgress,
    paymentInfo,
    deployHistory,
    isPremium,
    isDailyLimitReached,
    remainingAutoDeploys,
    walletBalance,
    getTierPrice,
    toasts,
    showToast,
    removeToast,
    fetchPremiumStatus,
    upgradeTier,
    syncManualDeployUsage,
    registerWebhook,
    fetchDeployHistory,
    rollbackDeploy,
    fetchServerMetrics,
    applyAutoNginxConfig
  }
})
