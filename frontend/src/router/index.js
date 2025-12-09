import { createRouter, createWebHistory } from 'vue-router'
import Layout from '../views/Layout.vue'
import ItineraryList from '../views/ItineraryList.vue'
import ItineraryView from '../views/ItineraryView.vue'
import Empty from '../views/Empty.vue'

const routes = [
  {
    path: '/',
    name: 'empty',
    component: Empty,
  },
  {
    path: '/tr/admin',
    name: 'Layout',
    component: Layout,
    redirect: '/tr/admin/itineraries',
    children: [
      {
        path: 'itineraries',
        name: 'ItineraryList',
        component: ItineraryList,
      },
    ],
  },
  {
    path: '/t/s/:code',
    name: 'ItineraryView',
    component: ItineraryView,
  },
  // 404路由
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 检查页面是否需要认证
  if (to.meta.requiresAuth) {
    // 检查是否有token
    const token = localStorage.getItem('token')
    if (token) {
      next()
    } else {
      // 没有token，重定向到登录页面
      next('/login')
    }
  } else {
    next()
  }
})

export default router

