<template>
  <el-container class="layout">
    <el-aside :width="collapsed ? '64px' : '224px'" class="aside" :class="{ collapsed }">
      <div class="logo">
        <span class="logo-mark">
          <svg viewBox="0 0 24 24" width="22" height="22" fill="none">
            <path d="M12 3c4 3 7 6.5 7 11a7 7 0 1 1-14 0c0-4.5 3-8 7-11z" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"/>
            <path d="M12 8v8M9 12h6" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/>
          </svg>
        </span>
        <span class="logo-text">轻记</span>
      </div>
      <el-menu class="side-menu" :default-active="activeMenu" router :collapse="collapsed" :collapse-transition="false">
        <el-menu-item index="/user/dashboard">
          <el-icon><DataAnalysis /></el-icon><span>首页</span>
        </el-menu-item>
        <el-menu-item index="/user/metric">
          <el-icon><Odometer /></el-icon><span>身体指标</span>
        </el-menu-item>
        <el-menu-item index="/user/diet">
          <el-icon><Food /></el-icon><span>饮食记录</span>
        </el-menu-item>
        <el-menu-item index="/user/nutrition">
          <el-icon><PieChart /></el-icon><span>营养目标</span>
        </el-menu-item>
        <el-menu-item index="/user/goal">
          <el-icon><Flag /></el-icon><span>体重目标</span>
        </el-menu-item>
        <el-menu-item index="/user/exercise">
          <el-icon><Bicycle /></el-icon><span>运动</span>
        </el-menu-item>
        <el-menu-item index="/user/water">
          <el-icon><Coffee /></el-icon><span>饮水</span>
        </el-menu-item>
        <el-menu-item index="/user/report">
          <el-icon><Document /></el-icon><span>健康报告</span>
        </el-menu-item>
        <el-menu-item index="/user/profile">
          <el-icon><User /></el-icon><span>个人中心</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-button text class="collapse-btn" @click="toggleCollapse" aria-label="折叠菜单">
            <el-icon><Fold v-if="!collapsed" /><Expand v-else /></el-icon>
          </el-button>
          <div class="title">{{ pageTitle }}</div>
        </div>
        <el-dropdown @command="onCommand">
          <span class="user-info">
            <span class="avatar">{{ (userStore.userInfo?.nickname || userStore.userInfo?.username || 'U').charAt(0) }}</span>
            <span class="uname">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item v-if="userStore.isAdmin" command="admin">管理后台</el-dropdown-item>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  DataAnalysis, Odometer, Food, PieChart, Flag, Bicycle, Coffee, Document, User,
  UserFilled, ArrowDown, Fold, Expand
} from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 窄屏自动收起侧边栏，桌面端也能手动折叠，给内容多留点空间
const collapsed = ref(false)
const syncCollapsed = () => { collapsed.value = window.innerWidth < 768 }
const toggleCollapse = () => { collapsed.value = !collapsed.value }
onMounted(() => {
  syncCollapsed()
  window.addEventListener('resize', syncCollapsed)
})
onUnmounted(() => window.removeEventListener('resize', syncCollapsed))

const activeMenu = computed(() => route.path)
const pageTitle = computed(() => (route.meta.title as string) || '')

async function onCommand(cmd: string) {
  if (cmd === 'logout') {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
    await userStore.logout()
    router.push('/login')
  } else if (cmd === 'admin') {
    router.push('/admin')
  }
}
</script>

<style scoped lang="scss">
.layout {
  height: 100vh;
}

/* 侧边栏：深墨绿渐变，跟健康主题搭 */
.aside {
  background: linear-gradient(180deg, #0b3d34 0%, #0a2e28 100%);
  overflow: hidden;
  transition: width 0.25s ease;
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #fff;
}
.logo-mark {
  width: 34px;
  height: 34px;
  display: grid;
  place-items: center;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.12);
  color: #6fd6c3;
}
.logo-text {
  font-size: 22px;
  font-weight: 600;
  letter-spacing: 3px;
}
.aside.collapsed .logo-text {
  display: none;
}

/* 去掉 el-menu 默认白底，文字用半透明白，选中项是主色胶囊 */
:deep(.side-menu) {
  background: transparent;
  border-right: none;
  padding: 8px 10px;
}
:deep(.side-menu .el-menu-item) {
  color: rgba(255, 255, 255, 0.72);
  margin: 4px 0;
  border-radius: 10px;
  height: 46px;
  line-height: 46px;
  transition: background 0.2s ease, color 0.2s ease;
}
:deep(.side-menu .el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.08);
  color: #fff;
}
:deep(.side-menu .el-menu-item.is-active) {
  background: var(--c-primary) !important;
  color: #fff !important;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(14, 159, 139, 0.35);
}
:deep(.side-menu .el-menu-item .el-icon) {
  font-size: 18px;
}

/* 顶栏 */
.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid var(--c-border);
  padding: 0 24px;
  height: 60px;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}
.collapse-btn {
  color: var(--c-text-sub);
}
.title {
  font-size: 19px;
  font-weight: 600;
  color: var(--c-text);
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 15px;
  color: var(--c-text-sub);
  padding: 4px 10px 4px 4px;
  border-radius: 999px;
  transition: background 0.2s ease;
}
.user-info:hover {
  background: var(--c-bg);
}
.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: var(--c-primary-soft);
  color: var(--c-primary-dark);
  display: grid;
  place-items: center;
  font-weight: 600;
  text-transform: uppercase;
}
.uname {
  color: var(--c-text);
}

.main {
  background: var(--c-bg);
  padding: 20px;
}

@media (max-width: 768px) {
  .header {
    padding: 0 12px;
  }
  .title {
    font-size: 16px;
  }
  .uname {
    display: none;
  }
  .main {
    padding: 12px;
  }
}
</style>
