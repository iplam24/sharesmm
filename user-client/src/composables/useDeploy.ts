import { ref } from 'vue'
import apiClient from '../services/apiClient'

export function useDeploy() {
  const servers = ref<any[]>([])
  const projects = ref<any[]>([])
  const logs = ref<Record<number, string[]>>({})
  const history = ref<any[]>([])
  const loading = ref(false)
  const error = ref('')

  const fetchServers = async () => {
    try {
      const res = await apiClient.get('/servers')
      servers.value = res.data
    } catch (e: any) {
      error.value = e?.response?.data?.error || 'Lỗi tải VPS'
    }
  }

  const addServer = async (payload: { name?: string; ip: string; user: string; password: string }) => {
    try {
      const res = await apiClient.post('/servers', { ...payload, username: payload.user })
      await fetchServers()
      return res.data
    } catch (e: any) {
      error.value = e?.response?.data?.error || 'Lỗi thêm VPS'
      throw e
    }
  }

  const deleteServer = async (id: number) => {
    try {
      await apiClient.delete(`/servers/${id}`)
      await fetchServers()
    } catch (e: any) {
      error.value = e?.response?.data?.error || 'Lỗi xoá VPS'
      throw e
    }
  }

  const fetchProjects = async () => {
    loading.value = true
    try {
      const res = await apiClient.get('/deploy/list')
      projects.value = res.data
    } catch (e: any) {
      error.value = e?.response?.data?.error || 'Lỗi tải dự án'
    } finally {
      loading.value = false
    }
  }

  const startProject = async (config: any) => {
    loading.value = true
    try {
      const res = await apiClient.post('/deploy/start', config)
      await fetchProjects()
      return res.data
    } catch (e: any) {
      error.value = e?.response?.data?.error || 'Lỗi khởi động deploy'
      throw e
    } finally {
      loading.value = false
    }
  }

  const redeployProject = async (id: number) => {
    try {
      const res = await apiClient.post(`/deploy/${id}/redeploy`)
      await fetchProjects()
      return res.data
    } catch (e: any) {
      error.value = e?.response?.data?.error || 'Lỗi redeploy'
      throw e
    }
  }

  const stopProject = async (id: number) => {
    try {
      const res = await apiClient.post(`/deploy/${id}/stop`)
      return res.data
    } catch (e: any) {
      error.value = e?.response?.data?.error || 'Lỗi stop'
      throw e
    }
  }

  const updateProject = async (id: number, payload: any) => {
    try {
      const res = await apiClient.put(`/deploy/${id}`, payload)
      await fetchProjects()
      return res.data
    } catch (e: any) {
      error.value = e?.response?.data?.error || 'Lỗi cập nhật dự án'
      throw e
    }
  }

  const fetchLogs = async (id: number) => {
    try {
      const res = await apiClient.get(`/deploy/logs/${id}`)
      logs.value[id] = res.data.logs || []
    } catch (e) {
      // ignore
    }
  }

  const fetchHistory = async () => {
    try {
      const res = await apiClient.get('/deploy/history')
      history.value = res.data
    } catch (e: any) {
      error.value = e?.response?.data?.error || 'Lỗi tải lịch sử'
    }
  }

  const rollbackProject = async (id: number, commitSha: string) => {
    try {
      const res = await apiClient.post(`/deploy/${id}/rollback`, { commitSha })
      return res.data
    } catch (e: any) {
      error.value = e?.response?.data?.error || 'Lỗi rollback'
      throw e
    }
  }

  const registerWebhook = async (repoFullName: string, events?: string[]) => {
    try {
      const res = await apiClient.post('/deploy/webhook/register', { repoFullName, events })
      return res.data
    } catch (e: any) {
      error.value = e?.response?.data?.error || 'Lỗi đăng ký webhook'
      throw e
    }
  }

  return {
    servers,
    projects,
    logs,
    history,
    loading,
    error,
    fetchServers,
    addServer,
    deleteServer,
    fetchProjects,
    startProject,
    redeployProject,
    stopProject,
    updateProject,
    fetchLogs,
    fetchHistory,
    rollbackProject,
    registerWebhook
  }
}
