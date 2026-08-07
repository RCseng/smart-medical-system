<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '72px' : '220px'" class="aside">
      <div class="logo" @click="isCollapse = !isCollapse">
        <span class="logo-icon">🏥</span>
        <span v-show="!isCollapse" class="logo-text">慧医医疗</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        router
        background-color="transparent"
        text-color="rgba(255,255,255,.65)"
        active-text-color="#fff"
        class="side-menu"
      >
        <template v-for="item in menuRoutes" :key="item.path">
          <el-menu-item :index="'/' + item.path">
            <el-icon><component :is="item.meta.icon" /></el-icon>
            <template #title>{{ item.meta.title }}</template>
          </el-menu-item>
        </template>
      </el-menu>
      <div class="sidebar-footer" v-show="!isCollapse">
        <span class="version">v2.0</span>
      </div>
    </el-aside>

    <!-- 右侧主体 -->
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-button class="collapse-btn" text @click="isCollapse = !isCollapse">
            <el-icon :size="20"><Fold v-if="!isCollapse" /><Expand v-else /></el-icon>
          </el-button>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentTitle">{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-tooltip content="全屏切换" placement="bottom">
            <el-button class="icon-btn" text @click="toggleFullscreen">
              <el-icon :size="18"><FullScreen /></el-icon>
            </el-button>
          </el-tooltip>
          <div class="user-avatar">
            <el-avatar :size="34" :src="null" style="background: linear-gradient(135deg, #6366f1, #8b5cf6)">
              {{ (userInfo?.realname || '管')[0] }}
            </el-avatar>
            <span class="username">{{ userInfo?.realname || '管理员' }}</span>
          </div>
          <el-button class="logout-btn" @click="handleLogout">退出</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const userInfo = ref(null)
const isCollapse = ref(false)

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta?.title || '')

const menuRoutes = computed(() => {
  const root = router.options.routes.find(r => r.path === '/')
  const all = root?.children || []
  // 按权限过滤菜单
  const perms = userStore.permissions
  if (!perms || perms.length === 0) return all
  return all.filter(r => !r.meta?.permission || perms.includes(r.meta.permission))
})

onMounted(async () => {
  try { const res = await userStore.getUserInfo(); userInfo.value = res.data.account } catch (e) {}
})

const toggleFullscreen = () => {
  if (!document.fullscreenElement) document.documentElement.requestFullscreen()
  else document.exitFullscreen()
}

const handleLogout = async () => { await userStore.logout(); router.push('/login') }
</script>

<style scoped>
.layout-container { height: 100vh; }

/* ===== 侧边栏 ===== */
.aside {
  background: linear-gradient(180deg, #1e1b4b 0%, #312e81 50%, #1e1b4b 100%);
  border-right: none;
  display: flex;
  flex-direction: column;
  transition: width 0.3s ease;
  overflow: hidden;
  position: relative;
}
.aside::after {
  content: '';
  position: absolute;
  top: 0; right: 0; bottom: 0;
  width: 1px;
  background: linear-gradient(180deg, transparent, rgba(99,102,241,.4), transparent);
}
.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 0 16px;
  cursor: pointer;
  transition: all 0.3s;
  border-bottom: 1px solid rgba(255,255,255,.06);
}
.logo:hover { background: rgba(255,255,255,.04); }
.logo-icon { font-size: 24px; flex-shrink: 0; }
.logo-text {
  color: #fff;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 1px;
  white-space: nowrap;
}
.side-menu { border-right: none !important; flex: 1; padding-top: 8px; }
.side-menu .el-menu-item {
  margin: 2px 10px;
  border-radius: 10px;
  height: 44px;
  line-height: 44px;
  font-size: 14px;
  transition: all 0.25s;
}
.side-menu .el-menu-item:hover {
  background: rgba(255,255,255,.08) !important;
  color: #fff !important;
}
.side-menu .el-menu-item.is-active {
  background: linear-gradient(135deg, rgba(99,102,241,.45), rgba(139,92,246,.35)) !important;
  color: #fff !important;
  box-shadow: 0 2px 12px rgba(99,102,241,.2);
  font-weight: 600;
}
.side-menu .el-menu-item.is-active::before {
  content: '';
  position: absolute;
  left: 0; top: 50%; transform: translateY(-50%);
  width: 3px; height: 20px;
  background: #818cf8;
  border-radius: 0 3px 3px 0;
}
.sidebar-footer {
  padding: 12px 20px;
  border-top: 1px solid rgba(255,255,255,.06);
}
.version { font-size: 12px; color: rgba(255,255,255,.25); }

/* ===== 顶栏 ===== */
.header {
  background: rgba(255,255,255,.85);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid rgba(0,0,0,.05);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 64px;
  box-shadow: 0 1px 3px rgba(0,0,0,.03);
  z-index: 10;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.collapse-btn {
  color: var(--c-text-secondary);
  padding: 6px;
}
.collapse-btn:hover { color: var(--c-primary); background: rgba(99,102,241,.08); }
.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
.icon-btn { color: var(--c-text-secondary); padding: 6px; }
.icon-btn:hover { color: var(--c-primary); background: rgba(99,102,241,.08); }
.user-avatar {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: default;
}
.username { color: var(--c-text); font-size: 14px; font-weight: 500; }
.logout-btn {
  background: none !important;
  border: 1px solid var(--c-border) !important;
  color: var(--c-text-secondary) !important;
  font-size: 13px;
  padding: 6px 14px;
  border-radius: 8px;
  transition: all 0.25s;
}
.logout-btn:hover {
  border-color: var(--c-danger) !important;
  color: var(--c-danger) !important;
  background: rgba(239,68,68,.04) !important;
}

/* ===== 内容区 ===== */
.main {
  background: linear-gradient(180deg, #f8fafc, #f1f5f9);
  padding: 24px;
  min-height: 0;
  overflow-y: auto;
  position: relative;
  display: flex;
  flex-direction: column;
}
</style>
