import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { isTokenExpired } from '@/utils/token'

const SITE_NAME = '轻记·体重健康管理系统'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/user',
    component: () => import('@/layouts/UserLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      { path: '', redirect: '/user/dashboard' },
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/user/Dashboard.vue'), meta: { title: '首页' } },
      { path: 'metric', name: 'Metric', component: () => import('@/views/user/Metric.vue'), meta: { title: '身体指标' } },
      { path: 'diet', name: 'Diet', component: () => import('@/views/user/Diet.vue'), meta: { title: '饮食记录' } },
      { path: 'nutrition', name: 'Nutrition', component: () => import('@/views/user/Nutrition.vue'), meta: { title: '营养目标' } },
      { path: 'goal', name: 'Goal', component: () => import('@/views/user/Goal.vue'), meta: { title: '体重目标' } },
      { path: 'exercise', name: 'Exercise', component: () => import('@/views/user/Exercise.vue'), meta: { title: '运动' } },
      { path: 'water', name: 'Water', component: () => import('@/views/user/Water.vue'), meta: { title: '饮水' } },
      { path: 'report', name: 'Report', component: () => import('@/views/user/Report.vue'), meta: { title: '健康报告' } },
      { path: 'profile', name: 'Profile', component: () => import('@/views/user/Profile.vue'), meta: { title: '个人中心' } }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, roles: ['ADMIN'] },
    children: [
      { path: '', redirect: '/admin/foods' },
      { path: 'foods', name: 'FoodManage', component: () => import('@/views/admin/FoodManage.vue'), meta: { title: '食物库管理' } },
      { path: 'users', name: 'UserManage', component: () => import('@/views/admin/UserManage.vue'), meta: { title: '用户管理' } }
    ]
  },
  { path: '/', redirect: '/user' },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const userStore = useUserStore()
  const isLogin = userStore.isLogin

  if (isLogin && isTokenExpired(userStore.accessToken)) {
    userStore.sessionExpired()
    return '/login'
  }

  if (!isLogin && to.path !== '/login' && to.path !== '/register') {
    return '/login'
  }
  if (isLogin && (to.path === '/login' || to.path === '/register')) {
    return userStore.isAdmin ? '/admin' : '/user'
  }
  const needRoles = (to.meta.roles as string[] | undefined) ?? []
  if (needRoles.includes('ADMIN') && !userStore.isAdmin) {
    ElMessage.warning('无权限访问管理后台')
    return '/user'
  }
  if (to.meta.title) {
    document.title = `${to.meta.title} - ${SITE_NAME}`
  }
  return true
})

export default router
