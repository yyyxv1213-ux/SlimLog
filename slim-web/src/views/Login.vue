<template>
  <div class="login-wrap">
    <div class="login-box">
      <div class="brand">
        <div class="brand-name">轻记</div>
        <div class="brand-sub">体重健康管理系统</div>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="onSubmit">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" size="large" clearable />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large" show-password />
        </el-form-item>
        <el-button type="primary" size="large" class="submit" :loading="loading" @click="onSubmit">登录</el-button>
      </el-form>
      <div class="footer">
        还没有账号？<el-link type="primary" @click="$router.push('/register')">去注册</el-link>
      </div>
      <div class="tip">内置管理员：admin / admin123</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { loginApi } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({ username: '', password: '' })
const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function onSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await loginApi(form)
      userStore.setLogin(res)
      ElMessage.success('登录成功')
      router.push(userStore.isAdmin ? '/admin' : '/user')
    } catch {
      // 错误提示已由 http 拦截器统一弹
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped lang="scss">
.login-wrap {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.login-box {
  width: 400px;
  padding: 40px 36px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.15);
}
.brand { text-align: center; margin-bottom: 30px; }
.brand-name { font-size: 32px; font-weight: 700; color: #333; letter-spacing: 4px; }
.brand-sub { font-size: 15px; color: #888; margin-top: 6px; }
.submit { width: 100%; margin-top: 8px; }
.footer { text-align: center; margin-top: 18px; font-size: 14px; color: #666; }
.tip { text-align: center; margin-top: 12px; font-size: 12px; color: #aaa; }
</style>
