import { ref } from 'vue'
import axios from 'axios'
import { API_CONFIG } from '../config/api.config.js'

export function useGit() {
  const loading = ref(false)
  const error = ref(null)
  const repos = ref([])

  const getAxiosConfig = () => {
    const token = localStorage.getItem('authToken')
    return {
      baseURL: API_CONFIG.baseURL,
      headers: {
        Authorization: `Bearer ${token}`
      }
    }
  }

  const fetchRepos = async () => {
    loading.value = true
    error.value = null
    try {
      const response = await axios.get('/git/repos', getAxiosConfig())
      repos.value = response.data
      return { success: true, data: response.data }
    } catch (err) {
      if (err.response && err.response.data && err.response.data.error) {
        error.value = err.response.data.error
      } else {
        error.value = 'Lỗi khi tải danh sách Repository. Vui lòng liên kết lại Git.'
      }
      return { success: false, error: error.value }
    } finally {
      loading.value = false
    }
  }

  const fetchBranches = async (owner, repo) => {
    loading.value = true
    try {
      const response = await axios.get(`/git/repos/${owner}/${repo}/branches`, getAxiosConfig())
      return { success: true, data: response.data }
    } catch (err) {
      return { success: false, error: 'Failed to fetch branches' }
    } finally {
      loading.value = false
    }
  }

  const fetchContents = async (owner, repo, path = '', ref = 'main') => {
    loading.value = true
    try {
      const response = await axios.get(`/git/repos/${owner}/${repo}/contents?path=${encodeURIComponent(path)}&ref=${encodeURIComponent(ref)}`, getAxiosConfig())
      return { success: true, data: response.data }
    } catch (err) {
      return { success: false, error: 'Failed to fetch contents' }
    } finally {
      loading.value = false
    }
  }

  return {
    loading,
    error,
    repos,
    fetchRepos,
    fetchBranches,
    fetchContents
  }
}
