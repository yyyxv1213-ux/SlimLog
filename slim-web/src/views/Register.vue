<template>
  <div class="register-wrap">
    <div class="blob blob-1"></div>
    <div class="blob blob-2"></div>
    <div class="register-box">
      <div class="brand">
        <div class="brand-mark">
          <svg viewBox="0 0 24 24" width="28" height="28" fill="none">
            <path d="M12 3c4 3 7 6.5 7 11a7 7 0 1 1-14 0c0-4.5 3-8 7-11z" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"/>
            <path d="M12 8v8M9 12h6" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/>
          </svg>
        </div>
        <div class="brand-name">轻记</div>
        <div class="brand-sub">注册新账号</div>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="4-20 位字母、数字或下划线" size="large" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="用于找回密码" size="large" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="选填，不填则用用户名" size="large" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="6-32 位" size="large" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" size="large" show-password />
        </el-form-item>
        <el-button type="primary" size="large" class="submit" :loading="loading" @click="onSubmit">注 册</el-button>
      </el-form>
      <div class="footer">
        已有账号？<el-link type="primary" @click="$router.push('/login')">去登录</el-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { registerApi } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({ username: '', email: '', nickname: '', password: '', confirmPassword: '' })

const validateConfirm = (_rule: unknown, value: string, callback: (e?: Error) => void) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]{4,20}$/, message: '4-20 位字母、数字或下划线', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, max: 32, message: '6-32 位', trigger: 'blur' }],
  confirmPassword: [{ required: true, validator: validateConfirm, trigger: 'blur' }]
}

async function onSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await registerApi(form)
      userStore.setLogin(res)
      ElMessage.success('注册成功')
      router.push('/user')
    } catch {
      // 错误由拦截器统一提示
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped lang="scss">
/* 跟登录页同一套背景，保持品牌一致 */
.register-wrap {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #eaf6f3 0%, #f3f7f8 55%, #eef3f8 100%);
  overflow: hidden;
  padding: 30px 0;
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
.register-box {
  position: relative;
  z-index: 1;
  width: 420px;
  padding: 36px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.8);
  border-radius: var(--r-xl);
  box-shadow: var(--s-pop);
}
.brand {
  text-align: center;
  margin-bottom: 22px;
}
.brand-mark {
  width: 54px;
  height: 54px;
  margin: 0 auto 10px;
  display: grid;
  place-items: center;
  border-radius: 16px;
  background: linear-gradient(135deg, var(--c-primary) 0%, var(--c-primary-dark) 100%);
  color: #fff;
  box-shadow: 0 8px 20px rgba(14, 159, 139, 0.3);
}
.brand-name {
  font-size: 28px;
  font-weight: 700;
  color: var(--c-text);
  letter-spacing: 5px;
}
.brand-sub {
  font-size: 14px;
  color: var(--c-text-sub);
  margin-top: 5px;
}
.submit {
  width: 100%;
  margin-top: 8px;
  letter-spacing: 4px;
}
.footer {
  text-align: center;
  margin-top: 16px;
  font-size: 14px;
  color: var(--c-text-sub);
}
</style>
