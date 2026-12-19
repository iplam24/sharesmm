import { ref } from 'vue'
import apiClient from '../services/apiClient'
import type { PublicConfigs } from '../types/api'

export const globalConfigs = ref<PublicConfigs>({})

const CUSTOM_SCRIPT_ID = 'runtime-custom-js'

export function usePublicConfigs() {
  const loading = ref(false)

  const fetchConfigs = async () => {
    loading.value = true
    try {
      const res = await apiClient.get<PublicConfigs>('/public/configs')
      globalConfigs.value = res.data
      
      // Inject Theme Color
      if (globalConfigs.value.THEME_COLOR) {
        document.documentElement.style.setProperty('--primary-color', globalConfigs.value.THEME_COLOR)
      }

      // Inject Custom JS
      if (globalConfigs.value.CUSTOM_JS) {
        const previousScript = document.getElementById(CUSTOM_SCRIPT_ID)
        if (previousScript) {
          previousScript.remove()
        }
        const script = document.createElement('script')
        script.id = CUSTOM_SCRIPT_ID
        script.innerHTML = globalConfigs.value.CUSTOM_JS
        document.body.appendChild(script)
      }

      // Update Meta Tags (Title, Description, Favicon)
      if (globalConfigs.value.SEO_TITLE) document.title = globalConfigs.value.SEO_TITLE
      else if (globalConfigs.value.SITE_NAME) document.title = globalConfigs.value.SITE_NAME

      if (globalConfigs.value.SEO_DESCRIPTION) {
        let meta = document.querySelector('meta[name="description"]')
        if (!meta) {
          meta = document.createElement('meta')
          meta.setAttribute('name', 'description')
          document.head.appendChild(meta)
        }
        meta.setAttribute('content', globalConfigs.value.SEO_DESCRIPTION)
      }

      if (globalConfigs.value.SITE_FAVICON) {
        let link = document.querySelector('link[rel="icon"]')
        if (!link) {
          link = document.createElement('link')
          link.setAttribute('rel', 'icon')
          document.head.appendChild(link)
        }
        link.setAttribute('href', globalConfigs.value.SITE_FAVICON)
      }

    } catch (err) {
      console.error('Failed to fetch public configs', err)
    } finally {
      loading.value = false
    }
  }

  return { globalConfigs, loading, fetchConfigs }
}
