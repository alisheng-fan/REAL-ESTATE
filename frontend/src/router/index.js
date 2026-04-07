import { createRouter, createWebHistory } from 'vue-router'
import realestateRoutes from './modules/realestate'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/home/index.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/system',
    component: () => import('@/views/layout/Layout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: 'menu',
        name: 'Menu',
        component: () => import('@/views/system/menu/index.vue'),
        meta: { title: '菜单管理' }
      },
      {
        path: 'dept',
        name: 'Dept',
        component: () => import('@/views/system/dept/index.vue'),
        meta: { title: '组织管理' }
      },
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'role',
        name: 'Role',
        component: () => import('@/views/system/role/index.vue'),
        meta: { title: '角色管理' }
      }
    ]
  },
  {
    path: '/proj-apply-detail',
    name: 'ProjApplyDetailStandalone',
    component: () => import('@/views/realestate/proj/apply/detail.vue'),
    meta: { title: '建设方案申报详情', requiresAuth: true }
  },
  {
    path: '/cert-apply-detail',
    name: 'CertApplyDetailStandalone',
    component: () => import('@/views/realestate/cert/apply/detail.vue'),
    meta: { title: '资质申请详情', requiresAuth: true }
  },
  ...realestateRoutes,
  {
    path: '/:pathMatch(.*)*',
    redirect: '/login'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login') {
    if (token) {
      next('/home')
    } else {
      next()
    }
  } else if (to.meta.requiresAuth && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
