<template>
  <div class="page-container">
    <div class="card-section">
      <h3>个人基础信息</h3>
      <p class="hint">这些信息用来计算你的基础代谢和每日营养目标，填得越准，建议越靠谱。</p>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px" style="max-width: 520px">
        <el-form-item label="昵称">
          <el-input v-model="nickname" disabled />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio value="male">男</el-radio>
            <el-radio value="female">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="生日" prop="birthday">
          <el-date-picker v-model="form.birthday" type="date" value-format="YYYY-MM-DD" placeholder="选择生日" style="width: 100%" />
        </el-form-item>
        <el-form-item label="身高 (cm)" prop="heightCm">
          <el-input-number v-model="form.heightCm" :min="100" :max="250" :precision="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="活动水平" prop="activityLevel">
          <el-select v-model="form.activityLevel" style="width: 100%" placeholder="请选择">
            <el-option label="久坐（几乎不运动）" value="sedentary" />
            <el-option label="轻度（每周 1-3 次）" value="light" />
            <el-option label="中度（每周 3-5 次）" value="moderate" />
            <el-option label="重度（每周 6-7 次）" value="active" />
            <el-option label="极重度（体力劳动/每天训练）" value="extra" />
          </el-select>
        </el-form-item>
        <el-form-item label="每日饮水目标">
          <el-input-number v-model="form.waterGoalMl" :min="500" :max="6000" :step="100" style="width: 100%" />
          <span class="unit">ml</span>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="onSave">保存</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { getProfileApi, saveProfileApi } from '@/api/profile'
import { useUserStore } from '@/stores/user'
import type { ProfileRequest } from '@/types'

const userStore = useUserStore()
const nickname = ref('')
const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive<ProfileRequest>({
  gender: '',
  birthday: '',
  heightCm: 0,
  activityLevel: '',
  waterGoalMl: 1800
})

const rules: FormRules = {
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  birthday: [{ required: true, message: '请选择生日', trigger: 'change' }],
  heightCm: [{ required: true, message: '请填写身高', trigger: 'blur' }],
  activityLevel: [{ required: true, message: '请选择活动水平', trigger: 'change' }]
}

async function loadProfile() {
  const vo = await getProfileApi()
  nickname.value = userStore.userInfo?.nickname || ''
  form.gender = vo.gender || ''
  form.birthday = vo.birthday || ''
  form.heightCm = vo.heightCm || 0
  form.activityLevel = vo.activityLevel || ''
  form.waterGoalMl = vo.waterGoalMl
}

async function onSave() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await saveProfileApi(form)
      ElMessage.success('保存成功')
    } finally {
      loading.value = false
    }
  })
}

onMounted(loadProfile)
</script>

<style scoped lang="scss">
.hint { color: #909399; font-size: 14px; margin: 0 0 20px; }
.unit { margin-left: 8px; color: #909399; }
</style>
