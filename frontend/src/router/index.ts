import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../views/LoginView.vue'
import TripSetupView from '../views/TripSetupView.vue'
import PlannerView from '../views/PlannerView.vue'
import SavedTripsView from '../views/SavedTripsView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'login', component: LoginView },
    { path: '/setup', name: 'setup', component: TripSetupView },
    { path: '/planner', name: 'planner', component: PlannerView },
    { path: '/trips', name: 'trips', component: SavedTripsView },
  ],
})

export default router
