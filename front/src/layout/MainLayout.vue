<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside width="220px" class="aside">
      <div class="logo">
        <span>🏥 慧医医疗系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
      >
        <el-menu-item index="/home">
          <el-icon><HomeFilled /></el-icon>
          <span>主页数据面板</span>
        </el-menu-item>
        <el-menu-item index="/doctor">
          <el-icon><User /></el-icon>
          <span>医师管理</span>
        </el-menu-item>
        <el-menu-item index="/drugCompany">
          <el-icon><OfficeBuilding /></el-icon>
          <span>医药公司管理</span>
        </el-menu-item>
        <el-menu-item index="/material">
          <el-icon><Box /></el-icon>
          <span>必备材料管理</span>
        </el-menu-item>
        <el-menu-item index="/city">
          <el-icon><MapLocation /></el-icon>
          <span>城市信息管理</span>
        </el-menu-item>
        <el-menu-item index="/sale">
          <el-icon><Shop /></el-icon>
          <span>销售地点管理</span>
        </el-menu-item>
        <el-menu-item index="/drug">
          <el-icon><FirstAidKit /></el-icon>
          <span>药品信息管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 右侧主体 -->
    <el-container>
      <el-header class="header">
        <div class="header-right">
          <span class="username">{{ userInfo?.realname || '管理员' }}</span>
          <el-button type="danger" size="small" @click="handleLogout">退出登录</el-button>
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

const activeMenu = computed(() => route.path)

onMounted(async () => {
  try {
    const res = await userStore.getUserInfo()
    userInfo.value = res.data
  } catch (e) {
    // ignore
  }
})

const handleLogout = async () => {
  await userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}
.aside {
  background-color: #304156;
  overflow-y: auto;
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid rgba(255,255,255,0.1);
}
.header {
  background: #fff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding: 0 20px;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 15px;
}
.username {
  color: #333;
  font-size: 14px;
}
.main {
  background: #f0f2f5;
  padding: 20px;
}
</style>
