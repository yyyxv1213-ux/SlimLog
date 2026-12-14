<template>
  <div class="nf-page">
    <div class="nf-card">
      <div class="nf-code">404</div>
      <h2 class="nf-title">页面走丢了</h2>
      <p class="nf-sub">你访问的页面不存在，或者还没做好。先回首页看看吧。</p>
      <el-button type="primary" size="large" round @click="$router.push('/user/dashboard')">返回首页</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
// 占位页，对应模块开发时替换
</script>

<style scoped lang="scss">
.nf-page {
  min-height: calc(100vh - 120px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}
.nf-card {
  text-align: center;
  background: var(--c-surface);
  border-radius: var(--r-xl);
  padding: 56px 48px;
  box-shadow: var(--s-card);
  max-width: 440px;
  width: 100%;
}
.nf-code {
  font-size: 96px;
  font-weight: 800;
  line-height: 1;
  background: linear-gradient(135deg, var(--c-primary) 0%, var(--c-primary-dark) 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  letter-spacing: -2px;
}
.nf-title {
  font-size: 22px;
  font-weight: 600;
  color: var(--c-text);
  margin: 16px 0 8px;
}
.nf-sub {
  font-size: 14px;
  color: var(--c-text-sub);
  margin: 0 0 24px;
  line-height: 1.6;
}
</style>
