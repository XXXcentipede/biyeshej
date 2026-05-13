/**
 * 路由配置文件
 * 作用：这是分布式停车管理系统前端应用的路由配置文件，负责定义所有页面的路由规则，实现页面间的导航和权限控制。
 * 核心技术：基于Vue Router 4框架，使用createRouter和createWebHistory API创建路由实例，实现路由的定义、导航和守卫功能。
 * 结构设计：采用模块化的路由配置，定义了公共路由（登录、注册、404）和需要授权的私有路由（仪表盘、用户管理、车位管理等）。使用嵌套路由结构，将私有路由作为Layout组件的子路由，实现统一的页面布局。通过meta字段定义路由的标题和是否需要授权，使用路由守卫实现权限控制。
 * 系统作用：作为前端应用的路由管理核心，该文件定义了所有页面的访问路径和组件映射关系，实现了页面间的无缝切换和导航。它还通过路由守卫实现了基于JWT令牌的权限控制，确保只有授权用户才能访问受保护的页面。此外，它还负责动态设置页面标题，提高用户体验。所有前端页面的访问都是通过这个路由配置文件进行管理的。
 */
import { createRouter, createWebHistory } from 'vue-router'

// 路由配置
const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { title: '注册', requiresAuth: false }
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('../components/Layout.vue'),
    meta: { title: '首页', requiresAuth: true },
    children: [
      {
        path: '/dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '仪表盘', requiresAuth: true }
      },
      // 用户管理
      {
        path: '/users',
        name: 'UserList',
        component: () => import('../views/user/UserList.vue'),
        meta: { title: '用户列表', requiresAuth: true }
      },
      // 停车场管理
      {
        path: '/parking-spaces',
        name: 'ParkingSpaceList',
        component: () => import('../views/parking/ParkingSpaceList.vue'),
        meta: { title: '车位列表', requiresAuth: true }
      },
      {
        path: '/parking-reserve',
        name: 'ParkingReserve',
        component: () => import('../views/parking/ParkingReserve.vue'),
        meta: { title: '车位预约', requiresAuth: true }
      },
      // 停车记录
      {
        path: '/parking-records',
        name: 'ParkingRecordList',
        component: () => import('../views/record/ParkingRecordList.vue'),
        meta: { title: '停车记录', requiresAuth: true }
      },
      // 支付管理
      {
        path: '/payments',
        name: 'PaymentList',
        component: () => import('../views/payment/PaymentList.vue'),
        meta: { title: '支付记录', requiresAuth: true }
      },
      {
        path: '/payment/create',
        name: 'PaymentCreate',
        component: () => import('../views/payment/PaymentCreate.vue'),
        meta: { title: '创建支付', requiresAuth: true }
      },
      {
        path: '/ic-cards',
        name: 'ICCardList',
        component: () => import('../views/payment/ICCardList.vue'),
        meta: { title: 'IC卡管理', requiresAuth: true }
      },
      // 统计分析
      {
        path: '/statistics',
        name: 'Statistics',
        component: () => import('../views/statistics/Statistics.vue'),
        meta: { title: '统计分析', requiresAuth: true }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('../views/NotFound.vue'),
    meta: { title: '404', requiresAuth: false }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = `${to.meta.title || '停车场管理系统'} - 智慧停车系统`
  
  // 检查是否需要登录
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  const token = localStorage.getItem('token')
  
  if (requiresAuth && !token) {
    // 需要登录但未登录，跳转到登录页
    next('/login')
  } else if (token && (to.path === '/login' || to.path === '/register')) {
    // 已登录，访问登录或注册页，跳转到首页
    next('/dashboard')
  } else {
    next()
  }
})

export default router
