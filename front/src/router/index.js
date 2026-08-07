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
        meta: { title: '主页数据面板', icon: 'HomeFilled', permission: '/home' }
      },
      {
        path: 'account',
        name: 'Account',
        component: () => import('@/views/account/index.vue'),
        meta: { title: '用户管理', icon: 'Avatar', permission: '/account' }
      },
      {
        path: 'doctor',
        name: 'Doctor',
        component: () => import('@/views/doctor/index.vue'),
        meta: { title: '医师管理', icon: 'User', permission: '/doctor' }
      },
      {
        path: 'drugCompany',
        name: 'DrugCompany',
        component: () => import('@/views/drugCompany/index.vue'),
        meta: { title: '医药公司管理', icon: 'OfficeBuilding', permission: '/drugCompany' }
      },
      {
        path: 'material',
        name: 'Material',
        component: () => import('@/views/material/index.vue'),
        meta: { title: '必备材料管理', icon: 'Box', permission: '/material' }
      },
      {
        path: 'city',
        name: 'City',
        component: () => import('@/views/city/index.vue'),
        meta: { title: '城市信息管理', icon: 'MapLocation', permission: '/city' }
      },
      {
        path: 'sale',
        name: 'Sale',
        component: () => import('@/views/sale/index.vue'),
        meta: { title: '销售地点管理', icon: 'Shop', permission: '/sale' }
      },
      {
        path: 'saleMap',
        name: 'SaleMap',
        component: () => import('@/views/saleMap/index.vue'),
        meta: { title: '销售地点地图', icon: 'MapLocation', permission: '/saleMap' }
      },
      {
        path: 'patient',
        name: 'Patient',
        component: () => import('@/views/patient/index.vue'),
        meta: { title: '患者管理', icon: 'UserFilled', permission: '/patient' }
      },
      {
        path: 'drug',
        name: 'Drug',
        component: () => import('@/views/drug/index.vue'),
        meta: { title: '药品信息管理', icon: 'FirstAidKit', permission: '/drug' }
      },
      {
        path: 'permission',
        name: 'Permission',
        component: () => import('@/views/permission/index.vue'),
        meta: { title: '权限管理', icon: 'Key', permission: '/permission' }
      },
      {
        path: 'audit',
        name: 'Audit',
        component: () => import('@/views/audit/index.vue'),
        meta: { title: '审计日志', icon: 'Document', permission: '/audit' }
      },
      {
        path: 'chat',
        name: 'Chat',
        component: () => import('@/views/chat/index.vue'),
        meta: { title: '智能问答', icon: 'ChatDotRound', permission: '/chat' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：登录校验 + 权限校验
router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 慧医医疗` : '慧医数字医疗应用系统'

  const token = localStorage.getItem('token')

  // 未登录 → 跳转登录
  if (to.path !== '/login' && !token) {
    next('/login')
    return
  }

  // 已登录 + 需要权限校验的路由
  if (token && to.meta.permission) {
    try {
      const { useUserStore } = await import('@/store/user')
      const userStore = useUserStore()

      // 如果还没有加载用户信息，先加载
      if (!userStore.userInfo) {
        await userStore.getUserInfo()
      }

      // 检查权限
      if (userStore.hasPermission(to.meta.permission)) {
        next()
      } else {
        // 无权限，重定向到首页
        next('/home')
      }
    } catch (e) {
      // info 接口失败（token 过期等），跳转登录
      localStorage.removeItem('token')
      next('/login')
    }
  } else {
    next()
  }
})

export default router
