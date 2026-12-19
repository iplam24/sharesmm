import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../views/LoginView.vue'
import AdminLayout from '../layouts/AdminLayout.vue'
import DashboardView from '../views/DashboardView.vue'
import ProvidersView from '../views/ProvidersView.vue'
import UsersView from '../views/UsersView.vue'
import PremiumView from '../views/PremiumView.vue'
import ServicesView from '../views/ServicesView.vue'
import SettingsView from '../views/SettingsView.vue'
import Cookies from 'js-cookie'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/dang-nhap',
      name: 'login',
      component: LoginView
    },
    {
      path: '/',
      component: AdminLayout,
      meta: { requiresAuth: true },
      children: [
        {
          path: '',
          name: 'dashboard',
          component: DashboardView
        },
        {
          path: 'nguon-dich-vu',
          name: 'providers',
          component: ProvidersView
        },
        {
          path: 'quan-ly-dich-vu',
          name: 'services',
          component: ServicesView
        },
        {
          path: 'quan-ly-nguoi-dung',
          name: 'users',
          component: UsersView
        },
        {
          path: 'quan-ly-goi-nang-cap',
          name: 'premium',
          component: PremiumView,
          meta: { title: 'Quản Lý Premium' }
        },
        {
          path: 'cai-dat',
          name: 'settings',
          component: SettingsView
        },
        {
          path: 'mang-xa-hoi',
          name: 'networks',
          component: () => import('../views/NetworksView.vue')
        },
        {
          path: 'chuyen-muc',
          name: 'categories',
          component: () => import('../views/CategoriesView.vue')
        },
        {
          path: 'huong-dan-api',
          name: 'api-docs',
          component: () => import('../views/ApiDocsView.vue')
        },
        {
          path: 'rut-tien',
          name: 'withdrawals',
          component: () => import('../views/WithdrawalsView.vue')
        },
        {
          path: 'quan-ly-cap-bac',
          name: 'ranks',
          component: () => import('../views/RanksView.vue'),
          meta: { title: 'Cấp Bậc VIP' }
        },
        {
          path: 'nhat-ky-he-thong',
          name: 'logs',
          component: () => import('../views/ActivityLogsView.vue'),
          meta: { title: 'System Logs' }
        },
        {
          path: 'quan-ly-affiliate',
          name: 'affiliates',
          component: () => import('../views/AffiliatesView.vue')
        },
        {
          path: 'quan-ly-don-hang',
          name: 'orders',
          component: () => import('../views/AdminOrdersView.vue')
        },
        {
          path: 'quan-ly-cong-cu',
          name: 'tools',
          component: () => import('../views/AdminToolsView.vue')
        }
      ]
    }
  ]
})

router.beforeEach((to, _from) => {
  const token = Cookies.get('admin_token')
  if (to.meta.requiresAuth && !token) {
    return { name: 'login' }
  }
  if (to.name === 'login' && token) {
    return { name: 'dashboard' }
  }
  // Allow navigation
  return true
})

export default router
