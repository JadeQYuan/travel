import { createRouter, createWebHistory } from 'vue-router'
import Layout from '../views/Layout.vue'
import ItineraryList from '../views/ItineraryList.vue'
import ItineraryView from '../views/ItineraryView.vue'
import ContractList from '../views/ContractList.vue'
import ContractView from '../views/ContractView.vue'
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
      {
        path: 'contracts',
        name: 'ContractList',
        component: ContractList,
      },
    ],
  },
  {
    path: '/t/s/:code',
    name: 'ItineraryView',
    component: ItineraryView,
  },
  {
    path: '/t/c/:code',
    name: 'ContractView',
    component: ContractView,
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  if (to.meta.requiresAuth) {
    const token = localStorage.getItem('token')
    if (token) {
      next()
    } else {
      next('/login')
    }
  } else {
    next()
  }
})

export default router
