import { ref } from 'vue'
import apiClient from '../services/apiClient'

export function useConfigs() {
  const configs = ref({ 
    USD_TO_VND_RATE: '25500', 
    PROFIT_PERCENTAGE: '20',
    SITE_NAME: '',
    SITE_LOGO: '',
    SITE_FAVICON: '',
    CURRENCY_SYMBOL: '₫',
    CONTACT_EMAIL: '',
    CONTACT_PHONE: '',
    CONTACT_FACEBOOK: '',
    CONTACT_TELEGRAM: '',
    SEO_TITLE: '',
    SEO_DESCRIPTION: '',
    SEO_KEYWORDS: '',
    MAINTENANCE_MODE: 'false',
    ALLOW_REGISTRATION: 'true',
    ENABLE_CAPTCHA: 'false',
    POPUP_CONTENT: '',
    MARQUEE_TEXT: '',
    THEME_COLOR: '#0ea5e9',
    CUSTOM_JS: '',
    GLOBAL_DEPOSIT_BONUS: '0',
    HOME_NOTICE_PINNED: '',
    HOME_NOTICE_RECENT: '',
    CONTACT_ZALO: '',
    PAYOS_CLIENT_ID: '',
    PAYOS_API_KEY: '',
    PAYOS_CHECKSUM_KEY: '',
    SMTP_HOST: '',
    SMTP_PORT: '',
    SMTP_USERNAME: '',
    SMTP_PASSWORD: '',
    TELEGRAM_BOT_TOKEN: '',
    TELEGRAM_CHAT_ID: '',
    AFFILIATE_TIERS: '',
    GITHUB_CLIENT_ID: '',
    GITHUB_CLIENT_SECRET: '',
    GITHUB_SUCCESS_URL: 'http://localhost:5173/git-thanh-cong'
  })
  const loading = ref(false)

  const fetchConfigs = async () => {
    loading.value = true
    try {
      const res = await apiClient.get('/admin/configs')
      if (res.data) {
        configs.value = { ...configs.value, ...res.data }
      }
    } finally {
      loading.value = false
    }
  }

  const updateConfigs = async (payload: any) => {
    loading.value = true
    try {
      await apiClient.put('/admin/configs', payload)
    } finally {
      loading.value = false
    }
  }

  return { configs, loading, fetchConfigs, updateConfigs }
}
