import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

const routes: Array<RouteRecordRaw> = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('../views/Dashboard.vue')
  },
  {
    path: '/order/publish',
    name: 'OrderPublish',
    component: () => import('../views/order/OrderPublish.vue')
  },
  {
    path: '/order/list',
    name: 'OrderList',
    component: () => import('../views/order/OrderList.vue')
  },
  {
    path: '/driver/hall',
    name: 'OrderHall',
    component: () => import('../views/driver/OrderHall.vue')
  },
  {
    path: '/driver/orders',
    name: 'DriverOrders',
    component: () => import('../views/order/OrderList.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
