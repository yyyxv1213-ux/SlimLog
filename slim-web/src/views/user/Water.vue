<template>
  <div class="page-container">
    <el-row :gutter="16">
      <!-- 进度环 -->
      <el-col :xs="24" :md="10">
        <div class="card-section">
          <div class="head-row">
            <h3 class="section-title" style="margin-bottom:0">今日饮水</h3>
            <el-date-picker v-model="date" type="date" value-format="YYYY-MM-DD" class="date-picker" @change="loadWater" />
          </div>
          <div class="ring-wrap">
            <el-progress type="circle" :percentage="day.percent" :width="190" :stroke-width="14" :color="ringColor">
              <div class="ring-text">
                <div class="ring-num num">{{ day.totalMl }}</div>
                <div class="ring-sub">/ {{ day.goalMl }} ml</div>
              </div>
            </el-progress>
          </div>
          <div class="quick-add">
            <el-button v-for="m in quickAmounts" :key="m" round @click="addQuick(m)">+{{ m }}ml</el-button>
          </div>
          <div class="custom-add">
            <el-input-number v-model="customMl" :min="10" :max="2000" :step="50" />
            <el-button type="primary" @click="addQuick(customMl)">添加</el-button>
          </div>
        </div>
      </el-col>

      <!-- 记录列表 + 设置 -->
      <el-col :xs="24" :md="14">
        <div class="card-section">
          <h3 class="section-title">今日记录（{{ day.records.length }} 条）</h3>
          <el-empty v-if="!day.records.length" :image-size="50" description="还没喝水，来一杯吧" />
          <div v-else class="rec-list">
            <div v-for="r in day.records" :key="r.id" class="rec-item">
              <span class="rec-time">{{ r.recordTime }}</span>
              <span class="rec-amount num">+{{ r.amountMl }} ml</span>
              <el-button type="danger" link @click="onDelete(r.id)">删除</el-button>
            </div>
          </div>
        </div>

        <div class="card-section">
          <h3 class="section-title">饮水目标与提醒</h3>
          <el-form label-width="110px">
            <el-form-item label="每日目标">
              <el-input-number v-model="remindForm.waterGoalMl" :min="500" :max="6000" :step="100" />
              <span class="unit">ml</span>
            </el-form-item>
            <el-form-item label="喝水提醒">
              <el-switch v-model="remindForm.remindEnabled" :active-value="1" :inactive-value="0" />
              <span class="tip">{{ remindForm.remindEnabled ? '已开启' : '已关闭' }}（仅本页面打开时生效）</span>
            </el-form-item>
            <el-form-item label="提醒间隔">
              <el-select v-model="remindForm.remindIntervalMin" class="interval-select" :disabled="!remindForm.remindEnabled">
                <el-option v-for="i in intervals" :key="i" :label="`${i} 分钟`" :value="i" />
              </el-select>
              <el-button size="small" class="test-btn" @click="testNotify" :disabled="!remindForm.remindEnabled">测试提醒</el-button>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="saveSettings">保存设置</el-button>
            </el-form-item>
          </el-form>
          <p class="hint">开启后浏览器会按间隔推送喝水通知，需允许通知权限。</p>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getWaterTodayApi, addWaterApi, deleteWaterApi } from '@/api/water'
import { getProfileApi, saveProfileApi } from '@/api/profile'
import type { WaterDayVO, ProfileRequest, ProfileVO } from '@/types'

const today = new Date().toISOString().slice(0, 10)
const date = ref(today)
const day = ref<WaterDayVO>({ date: today, totalMl: 0, goalMl: 1800, percent: 0, records: [] })
const customMl = ref(250)
const saving = ref(false)
const profile = ref<ProfileVO | null>(null)

const quickAmounts = [100, 250, 500]
const intervals = [15, 30, 45, 60, 90, 120]

const remindForm = reactive({
  waterGoalMl: 1800,
  remindEnabled: 0,
  remindIntervalMin: 60
})

const ringColor = computed(() => (day.value.percent >= 100 ? '#2ead6a' : '#0e9f8b'))

let timer: number | null = null

function setupReminder() {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
  if (!remindForm.remindEnabled) return
  if (!('Notification' in window)) return
  if (Notification.permission === 'default') {
    Notification.requestPermission().catch(() => {})
  }
  const min = Math.max(15, remindForm.remindIntervalMin)
  timer = window.setInterval(() => {
    if (Notification.permission === 'granted') {
      try {
        new Notification('该喝水啦', { body: `今天目标 ${remindForm.waterGoalMl}ml，记得补充水分。` })
      } catch {
        // 忽略通知失败
      }
    }
  }, min * 60 * 1000)
}

function testNotify() {
  if (!('Notification' in window)) {
    ElMessage.warning('当前浏览器不支持通知')
    return
  }
  if (Notification.permission !== 'granted') {
    Notification.requestPermission()
  }
  if (Notification.permission === 'granted') {
    new Notification('该喝水啦', { body: `今天目标 ${remindForm.waterGoalMl}ml，记得补充水分。` })
  } else {
    ElMessage.warning('请先允许通知权限')
  }
}

async function loadWater() {
  try {
    day.value = await getWaterTodayApi(date.value)
  } catch {
    // ignore
  }
}

async function loadProfile() {
  try {
    const p = await getProfileApi()
    profile.value = p
    remindForm.waterGoalMl = p.waterGoalMl || 1800
    remindForm.remindEnabled = p.remindEnabled || 0
    remindForm.remindIntervalMin = p.remindIntervalMin || 60
    setupReminder()
  } catch {
    // ignore
  }
}

async function addQuick(ml: number) {
  if (!ml || ml <= 0) return
  await addWaterApi({ amountMl: ml, recordDate: date.value })
  ElMessage.success(`已记录 ${ml}ml`)
  await loadWater()
}

async function onDelete(id: number) {
  await deleteWaterApi(id)
  ElMessage.success('已删除')
  await loadWater()
}

async function saveSettings() {
  if (!profile.value || !profile.value.completed) {
    ElMessage.warning('请先到个人中心完善基础信息')
    return
  }
  saving.value = true
  try {
    const p = profile.value
    const payload: ProfileRequest = {
      gender: p.gender!,
      birthday: p.birthday!,
      heightCm: p.heightCm!,
      activityLevel: p.activityLevel!,
      goalType: p.goalType || undefined,
      targetWeight: p.targetWeight || undefined,
      targetDeadline: p.targetDeadline || undefined,
      waterGoalMl: remindForm.waterGoalMl,
      remindEnabled: remindForm.remindEnabled,
      remindIntervalMin: remindForm.remindIntervalMin
    }
    await saveProfileApi(payload)
    ElMessage.success('设置已保存')
    await loadWater()
    await loadProfile()
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  await Promise.all([loadWater(), loadProfile()])
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped lang="scss">
.head-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}
.date-picker {
  width: 150px;
}
.unit {
  margin-left: 8px;
  color: var(--c-text-muted);
}
.tip {
  margin-left: 10px;
  color: var(--c-text-sub);
  font-size: 13px;
}
.hint {
  font-size: 12px;
  color: var(--c-text-muted);
  margin: 0;
}
.ring-wrap {
  display: flex;
  justify-content: center;
  padding: 16px 0;
}
.ring-text {
  text-align: center;
}
.ring-num {
  font-size: 34px;
  font-weight: 700;
  color: var(--c-text);
}
.ring-sub {
  font-size: 13px;
  color: var(--c-text-sub);
}
.quick-add {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin: 12px 0;
  flex-wrap: wrap;
}
.custom-add {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}
.interval-select {
  width: 140px;
}
.test-btn {
  margin-left: 10px;
}
.rec-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.rec-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  background: var(--c-bg);
  border: 1px solid var(--c-border-soft);
  border-radius: var(--r-md);
  transition: background 0.2s ease;
}
.rec-item:hover {
  background: var(--c-primary-soft);
}
.rec-time {
  color: var(--c-text-sub);
  font-size: 13px;
  min-width: 50px;
}
.rec-amount {
  font-weight: 600;
  color: var(--c-primary);
  flex: 1;
}
</style>
