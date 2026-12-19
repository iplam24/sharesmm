import { computed, onMounted, onUnmounted, ref } from 'vue'

type PerformanceMode = 'auto' | 'full' | 'reduced'

const STORAGE_KEY = 'ui_performance_mode'
const performanceMode = ref<PerformanceMode>('auto')
const isReducedMotion = ref(false)
const isDesktop = ref(true)
const isDocumentVisible = ref(true)
let initialized = false
let mountCount = 0
let cleanupListeners: (() => void) | null = null

const getStoredMode = (): PerformanceMode => {
  const stored = localStorage.getItem(STORAGE_KEY)
  return stored === 'full' || stored === 'reduced' || stored === 'auto' ? stored : 'auto'
}

const updateEnvironment = () => {
  isDesktop.value = window.matchMedia('(min-width: 1024px)').matches
  isReducedMotion.value = window.matchMedia('(prefers-reduced-motion: reduce)').matches
  isDocumentVisible.value = document.visibilityState !== 'hidden'
}

const ensureInitialized = () => {
  if (initialized) return
  performanceMode.value = getStoredMode()
  updateEnvironment()
  document.documentElement.dataset.uiPerformance = performanceMode.value
  initialized = true
}

const attachListeners = () => {
  if (cleanupListeners) return
  const reducedQuery = window.matchMedia('(prefers-reduced-motion: reduce)')
  const desktopQuery = window.matchMedia('(min-width: 1024px)')
  const onMediaChange = () => updateEnvironment()
  const onVisibilityChange = () => updateEnvironment()

  reducedQuery.addEventListener('change', onMediaChange)
  desktopQuery.addEventListener('change', onMediaChange)
  document.addEventListener('visibilitychange', onVisibilityChange)

  cleanupListeners = () => {
    reducedQuery.removeEventListener('change', onMediaChange)
    desktopQuery.removeEventListener('change', onMediaChange)
    document.removeEventListener('visibilitychange', onVisibilityChange)
    cleanupListeners = null
  }
}

export const useUiPerformance = () => {
  const shouldReduceMotion = computed(() => performanceMode.value === 'reduced' || (performanceMode.value === 'auto' && isReducedMotion.value))
  const shouldRenderHeavyEffects = computed(() => {
    if (!isDocumentVisible.value) return false
    if (performanceMode.value === 'full') return isDesktop.value
    if (performanceMode.value === 'reduced') return false
    return isDesktop.value && !isReducedMotion.value
  })
  const shouldRenderMediumEffects = computed(() => {
    if (!isDocumentVisible.value) return false
    return performanceMode.value !== 'reduced' && !isReducedMotion.value
  })

  const setPerformanceMode = (mode: PerformanceMode) => {
    performanceMode.value = mode
    localStorage.setItem(STORAGE_KEY, mode)
    document.documentElement.dataset.uiPerformance = mode
  }

  const togglePerformanceMode = () => {
    setPerformanceMode(performanceMode.value === 'reduced' ? 'full' : 'reduced')
  }

  onMounted(() => {
    ensureInitialized()
    mountCount += 1
    attachListeners()
  })

  onUnmounted(() => {
    mountCount = Math.max(0, mountCount - 1)
    if (mountCount === 0 && cleanupListeners) cleanupListeners()
  })

  return {
    performanceMode,
    isReducedMotion,
    isDesktop,
    isDocumentVisible,
    shouldReduceMotion,
    shouldRenderHeavyEffects,
    shouldRenderMediumEffects,
    setPerformanceMode,
    togglePerformanceMode
  }
}
