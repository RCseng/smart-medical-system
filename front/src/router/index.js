import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layout/MainLayout.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/home/index.vue'),
        meta: { title: '主页数据面板', icon: 'HomeFilled' }
      },
      {
        path: 'account',
        name: 'Account',
        component: () => import('@/views/account/index.vue'),
        meta: { title: '用户管理', icon: 'Avatar' }
      },
      {
        path: 'doctor',
        name: 'Doctor',
        component: () => import('@/views/doctor/index.vue'),
        meta: { title: '医师管理', icon: 'User' }
      },
      {
        path: 'drugCompany',
        name: 'DrugCompany',
        component: () => import('@/views/drugCompany/index.vue'),
        meta: { title: '医药公司管理', icon: 'OfficeBuilding' }
      },
      {
        path: 'material',
        name: 'Material',
        component: () => import('@/views/material/index.vue'),
        meta: { title: '必备材料管理', icon: 'Box' }
      },
      {
        path: 'city',
        name: 'City',
        component: () => import('@/views/city/index.vue'),
        meta: { title: '城市信息管理', icon: 'MapLocation' }
      },
      {
        path: 'sale',
        name: 'Sale',
        component: () => import('@/views/sale/index.vue'),
        meta: { title: '销售地点管理', icon: 'Shop' }
      },
      {
        path: 'drug',
        name: 'Drug',
        component: () => import('@/views/drug/index.vue'),
        meta: { title: '药品信息管理', icon: 'FirstAidKit' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 慧医医疗` : '慧医数字医疗应用系统'
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
