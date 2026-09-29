<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="logo">轻记</div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#001529"
        text-color="#cfd8dc"
        active-text-color="#ffffff"
      >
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
        <div class="title">{{ pageTitle }}</div>
        <el-dropdown @command="onCommand">
          <span class="user-info">
            <el-icon><UserFilled /></el-icon>
            {{ userStore.userInfo?.nickname || userStore.userInfo?.username }}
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
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  DataAnalysis, Odometer, Food, PieChart, Flag, Bicycle, Coffee, Document, User,
  UserFilled, ArrowDown
} from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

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
.layout { height: 100vh; }
.aside {
  background: #001529;
  overflow: hidden;
}
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 22px;
  font-weight: 600;
  letter-spacing: 2px;
}
.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #eee;
}
.title { font-size: 18px; font-weight: 600; }
.user-info {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  font-size: 15px;
}
.main { background: #f5f7fa; }
</style>
