import axios from 'axios'
import { API_CONFIG } from '../config/api.config.js'

const getAuthHeaders = () => ({
  Authorization: `Bearer ${localStorage.getItem('authToken')}`
})

export function usePremium() {
  const fetchStatus = async () => {
    const response = await axios.get(`${API_CONFIG.baseURL}/premium/status`, {
      headers: getAuthHeaders()
    })
    return response.data
  }

  const upgradeTier = async ({ tier, amount }) => {
    const response = await axios.post(`${API_CONFIG.baseURL}/premium/upgrade`, {
      tier,
      amount
    }, {
      headers: getAuthHeaders()
    })
    return response.data
  }

  return {
    fetchStatus,
    upgradeTier
  }
}
