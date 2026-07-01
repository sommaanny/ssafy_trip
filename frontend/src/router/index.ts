import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../views/LoginView.vue'
import StartView from '../views/StartView.vue'
import TripSetupView from '../views/TripSetupView.vue'
import PlannerView from '../views/PlannerView.vue'
import SavedTripsView from '../views/SavedTripsView.vue'
import AdminBatchView from '../views/AdminBatchView.vue'
import { useAuthStore } from '../stores/auth'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'login', component: LoginView },
    { path: '/start', name: 'start', component: StartView, meta: { requiresAuth: true } },
    { path: '/setup', name: 'setup', component: TripSetupView, meta: { requiresAuth: true } },
    { path: '/planner', name: 'planner', component: PlannerView, meta: { requiresAuth: true } },
    { path: '/trips', name: 'trips', component: SavedTripsView, meta: { requiresAuth: true } },
    { path: '/admin/batch', name: 'admin-batch', component: AdminBatchView, meta: { requiresAuth: true, requiresAdmin: true } },
  ],
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  const hasToken = Boolean(auth.token)

  if (to.meta.requiresAuth && !hasToken) {
    return { name: 'login' }
  }

  if (hasToken && !auth.user) {
    try {
      await auth.loadMe()
    } catch (error) {
      auth.logout()
      return { name: 'login' }
    }
  }

  if (to.meta.requiresAdmin && auth.user?.role !== 'ADMIN') {
    return { name: 'start' }
  }

  if (to.name === 'login' && hasToken) {
    return { name: 'start' }
  }

  return true
})

export default router
