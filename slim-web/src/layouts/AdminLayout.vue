<template>
  <el-container class="layout">
    <el-aside width="200px" class="aside">
      <div class="logo">轻记·管理</div>
      <el-menu :default-active="$route.path" router background-color="#001529" text-color="#cfd8dc" active-text-color="#ffffff">
        <el-menu-item index="/admin/foods">食物库管理</el-menu-item>
        <el-menu-item index="/admin/users">用户管理</el-menu-item>
        <el-menu-item index="/user">返回前台</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">管理后台</el-header>
      <el-main><router-view /></el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts"></script>

<style scoped lang="scss">
.layout { height: 100vh; }
.aside { background: #001529; }
.logo { height: 60px; line-height: 60px; text-align: center; color: #fff; font-size: 18px; font-weight: 600; }
.header { background: #fff; border-bottom: 1px solid #eee; line-height: 60px; font-size: 18px; font-weight: 600; }
</style>
