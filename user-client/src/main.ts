import { createApp } from 'vue'
import './style.css'
import App from './App.vue'
import router from './router'
import { usePublicConfigs } from './composables/usePublicConfigs'

const { fetchConfigs } = usePublicConfigs()

import VueApexCharts from 'vue3-apexcharts'

import { magnetic } from './directives/v-magnetic'
import { tilt } from './directives/v-tilt'
import { rippleDirective } from './directives/v-ripple'

fetchConfigs().then(() => {
  const app = createApp(App)
  app.directive('magnetic', magnetic)
  app.directive('tilt', tilt)
  app.directive('ripple', rippleDirective)

  
  app.use(router)
  app.use(VueApexCharts)
  app.mount('#app')
})
