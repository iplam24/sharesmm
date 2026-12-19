import { createRouter, createWebHistory } from 'vue-router'
import Cookies from 'js-cookie'

import AuthLayout from '../layouts/AuthLayout.vue'
import UserLayout from '../layouts/UserLayout.vue'
import AuthLandingView from '../views/AuthLandingView.vue'
import HomeView from '../views/HomeView.vue'
import NewOrderView from '../views/NewOrderView.vue'
import OrderHistoryView from '../views/OrderHistoryView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/dang-nhap',
      redirect: to => ({ name: 'login', query: to.query })
    },
    {
      path: '/dang-ky',
      redirect: to => ({ name: 'register', query: to.query })
    },
    {
      path: '/xac-thuc',
      component: AuthLayout,
      children: [
        { path: 'dang-nhap', name: 'login', component: AuthLandingView },
        { path: 'dang-ky', name: 'register', component: AuthLandingView }
      ]
    },
    {
      path: '/',
      component: UserLayout,
      meta: { requiresAuth: true },
      children: [
        { path: '', name: 'home', component: HomeView },
        { path: 'don-hang-moi', name: 'new-order', component: NewOrderView },
        {
          path: 'lich-su-don-hang',
          name: 'orders',
          component: OrderHistoryView,
        },
        {
          path: 'tiep-thi-lien-ket',
          name: 'affiliate',
          component: () => import('../views/AffiliateView.vue'),
        },
        {
          path: 'nap-tien',
          name: 'topup',
          component: () => import('../views/TopupView.vue'),
          meta: { title: 'Nạp Tiền' }
        },
        {
          path: 'bien-dong-so-du',
          name: 'transactions',
          component: () => import('../views/TransactionsView.vue'),
          meta: { title: 'Lịch Sử Giao Dịch' }
        },
        { path: 'ho-so', name: 'profile', component: () => import('../views/ProfileView.vue') },
        { path: 'nang-cap-premium', name: 'premium', component: () => import('../views/PremiumView.vue') },
        { path: 'vps-deploy', name: 'vps-deploy', component: () => import('../views/VpsDeployView.vue') },
        { path: 'cap-bac', name: 'rank', component: () => import('../views/RankView.vue') },
        { path: 'dich-vu', name: 'services', component: () => import('../views/ServicesView.vue') },
        { path: 'ket-noi-api', name: 'api-docs', component: () => import('../views/ApiDocsView.vue') },
        { path: 'cong-cu', name: 'tools', component: () => import('../views/ToolsShopView.vue') },
        { path: 'cong-cu/:slug', name: 'tool-detail', component: () => import('../views/ToolDetailView.vue') }
      ]
    },
    {
      path: '/bao-tri',
      name: 'maintenance',
      component: () => import('../views/MaintenanceView.vue')
    },
    {
      path: '/git-thanh-cong',
      name: 'git-callback',
      component: () => import('../views/GitCallbackView.vue')
    },
    {
      path: '/:pathMatch(.*)*',
      redirect: '/'
    }
  ]
})

import { globalConfigs } from '../composables/usePublicConfigs'

router.beforeEach((to, _from) => {
  // Check Maintenance Mode
  if (globalConfigs.value.MAINTENANCE_MODE === 'true' && to.name !== 'maintenance') {
    return { name: 'maintenance' }
  }
  if (globalConfigs.value.MAINTENANCE_MODE !== 'true' && to.name === 'maintenance') {
    return { name: 'dashboard' }
  }

  const token = Cookies.get('user_token')
  if (to.meta.requiresAuth && !token) {
    return { name: 'login' }
  }
  if ((to.name === 'login' || to.name === 'register') && token) {
    return { name: 'dashboard' }
  }
  return true
})

export default router
