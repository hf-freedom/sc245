import Vue from 'vue'
import VueRouter from 'vue-router'
import Dashboard from '../views/Dashboard.vue'
import Batches from '../views/Batches.vue'
import Orders from '../views/Orders.vue'
import Plans from '../views/Plans.vue'
import Maturity from '../views/Maturity.vue'
import Shipments from '../views/Shipments.vue'
import Abnormals from '../views/Abnormals.vue'
import Compensations from '../views/Compensations.vue'

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: Dashboard
  },
  {
    path: '/batches',
    name: 'Batches',
    component: Batches
  },
  {
    path: '/orders',
    name: 'Orders',
    component: Orders
  },
  {
    path: '/plans',
    name: 'Plans',
    component: Plans
  },
  {
    path: '/maturity',
    name: 'Maturity',
    component: Maturity
  },
  {
    path: '/shipments',
    name: 'Shipments',
    component: Shipments
  },
  {
    path: '/abnormals',
    name: 'Abnormals',
    component: Abnormals
  },
  {
    path: '/compensations',
    name: 'Compensations',
    component: Compensations
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

export default router
