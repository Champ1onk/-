import { createRouter, createWebHistory } from 'vue-router'
import { isLoggedIn, isAdmin } from '../utils/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/common/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/common/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/admin',
    component: () => import('../views/common/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    redirect: '/admin/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/admin/Dashboard.vue'), meta: { title: '首页看板' } },
      { path: 'devices', name: 'DeviceList', component: () => import('../views/admin/DeviceList.vue'), meta: { title: '设备管理' } },
      { path: 'groups', name: 'GroupList', component: () => import('../views/admin/GroupList.vue'), meta: { title: '设备分组' } },
      { path: 'bindings', name: 'BindingList', component: () => import('../views/admin/BindingList.vue'), meta: { title: '绑定审核' } },
      { path: 'history', name: 'DeviceHistory', component: () => import('../views/admin/DeviceHistory.vue'), meta: { title: '历史数据' } }
    ]
  },
  {
    path: '/user',
    component: () => import('../views/common/UserLayout.vue'),
    meta: { requiresAuth: true },
    redirect: '/user/devices',
    children: [
      { path: 'devices', name: 'UserDevices', component: () => import('../views/user/DeviceList.vue'), meta: { title: '我的设备' } },
      { path: 'device/:id', name: 'DeviceDetail', component: () => import('../views/user/DeviceDetail.vue'), meta: { title: '设备详情' } },
      { path: 'bindings', name: 'UserBindings', component: () => import('../views/user/BindingApply.vue'), meta: { title: '绑定管理' } },
      { path: 'history/:id', name: 'UserHistory', component: () => import('../views/user/DeviceHistory.vue'), meta: { title: '历史数据' } },
      { path: 'profile', name: 'UserProfile', component: () => import('../views/user/Profile.vue'), meta: { title: '个人中心' } }
    ]
  },
  { path: '/', redirect: '/login' },
  { path: '/:pathMatch(.*)*', redirect: '/login' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `物联网设备管理 - ${to.meta.title}` : '物联网设备管理系统'

  if (to.path === '/login' || to.path === '/register') {
    if (isLoggedIn()) {
      return next(isAdmin() ? '/admin/dashboard' : '/user/devices')
    }
    return next()
  }

  if (!isLoggedIn()) {
    return next('/login')
  }

  if (to.meta.requiresAdmin && !isAdmin()) {
    return next('/user/devices')
  }

  next()
})

export default router
