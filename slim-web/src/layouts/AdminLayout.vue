<template>
  <el-container class="layout">
    <el-aside :width="collapsed ? '64px' : '224px'" class="aside" :class="{ collapsed }">
      <div class="logo">
        <span class="logo-mark">
          <svg viewBox="0 0 24 24" width="20" height="20" fill="none">
            <path d="M12 3l8 4v5c0 5-3.5 8-8 9-4.5-1-8-4-8-9V7l8-4z" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"/>
            <path d="M9 12l2 2 4-4" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </span>
        <span class="logo-text">轻记 · 管理</span>
      </div>
      <el-menu class="side-menu" :default-active="$route.path" router :collapse="collapsed" :collapse-transition="false">
        <el-menu-item index="/admin/foods"><el-icon><Goods /></el-icon><span>食物库管理</span></el-menu-item>
        <el-menu-item index="/admin/users"><el-icon><User /></el-icon><span>用户管理</span></el-menu-item>
        <el-menu-item index="/user"><el-icon><Back /></el-icon><span>返回前台</span></el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-button text class="collapse-btn" @click="toggleCollapse" aria-label="折叠菜单">
            <el-icon><Fold v-if="!collapsed" /><Expand v-else /></el-icon>
          </el-button>
          <div class="title">管理后台</div>
        </div>
      </el-header>
      <el-main class="main"><router-view /></el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'
import { Goods, User, Back, Fold, Expand } from '@element-plus/icons-vue'

// 窄屏自动收起，桌面端也能手动折叠
const collapsed = ref(false)
const syncCollapsed = () => { collapsed.value = window.innerWidth < 768 }
const toggleCollapse = () => { collapsed.value = !collapsed.value }
onMounted(() => {
  syncCollapsed()
  window.addEventListener('resize', syncCollapsed)
})
onUnmounted(() => window.removeEventListener('resize', syncCollapsed))
</script>

<style scoped lang="scss">
.layout {
  height: 100vh;
}
.aside {
  background: linear-gradient(180deg, #1a2a35 0%, #12202a 100%);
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
  color: #7fb6e0;
}
.logo-text {
  font-size: 18px;
  font-weight: 600;
  letter-spacing: 1px;
}
.aside.collapsed .logo-text {
  display: none;
}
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
  background: #2f6fb0 !important;
  color: #fff !important;
  font-weight: 600;
}
:deep(.side-menu .el-menu-item .el-icon) {
  font-size: 18px;
}
.header {
  background: #fff;
  border-bottom: 1px solid var(--c-border);
  display: flex;
  align-items: center;
  height: 60px;
  padding: 0 24px;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}
.collapse-btn {
  color: var(--c-text-sub);
}
.title {
  font-size: 19px;
  font-weight: 600;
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
  .main {
    padding: 12px;
  }
}
</style>
