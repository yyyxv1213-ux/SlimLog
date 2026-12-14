<template>
  <div class="login-wrap">
    <div class="blob blob-1"></div>
    <div class="blob blob-2"></div>
    <div class="login-box">
      <div class="brand">
        <div class="brand-mark">
          <svg viewBox="0 0 24 24" width="30" height="30" fill="none">
            <path d="M12 3c4 3 7 6.5 7 11a7 7 0 1 1-14 0c0-4.5 3-8 7-11z" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"/>
            <path d="M12 8v8M9 12h6" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/>
          </svg>
        </div>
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
        <el-button type="primary" size="large" class="submit" :loading="loading" @click="onSubmit">登 录</el-button>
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
/* 背景：浅青灰底 + 两个柔和光斑，替掉原来的模板紫渐变 */
.login-wrap {
  position: relative;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #eaf6f3 0%, #f3f7f8 55%, #eef3f8 100%);
  overflow: hidden;
}
.blob {
  position: absolute;
  border-radius: 50%;
  filter: blur(70px);
  opacity: 0.55;
  z-index: 0;
}
.blob-1 {
  width: 460px;
  height: 460px;
  background: #6fd6c3;
  top: -140px;
  left: -120px;
}
.blob-2 {
  width: 520px;
  height: 520px;
  background: #9dc3f0;
  bottom: -180px;
  right: -140px;
}

.login-box {
  position: relative;
  z-index: 1;
  width: 410px;
  padding: 40px 38px 30px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.8);
  border-radius: var(--r-xl);
  box-shadow: var(--s-pop);
}

.brand {
  text-align: center;
  margin-bottom: 28px;
}
.brand-mark {
  width: 58px;
  height: 58px;
  margin: 0 auto 12px;
  display: grid;
  place-items: center;
  border-radius: 16px;
  background: linear-gradient(135deg, var(--c-primary) 0%, var(--c-primary-dark) 100%);
  color: #fff;
  box-shadow: 0 8px 20px rgba(14, 159, 139, 0.3);
}
.brand-name {
  font-size: 30px;
  font-weight: 700;
  color: var(--c-text);
  letter-spacing: 6px;
}
.brand-sub {
  font-size: 14px;
  color: var(--c-text-sub);
  margin-top: 6px;
  letter-spacing: 1px;
}
.submit {
  width: 100%;
  margin-top: 8px;
  letter-spacing: 4px;
}
.footer {
  text-align: center;
  margin-top: 18px;
  font-size: 14px;
  color: var(--c-text-sub);
}
.tip {
  text-align: center;
  margin-top: 10px;
  font-size: 12px;
  color: var(--c-text-muted);
}
</style>
