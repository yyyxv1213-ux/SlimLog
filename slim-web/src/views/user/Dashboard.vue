<template>
  <div class="page-container">
    <div class="welcome">
      <div>
        <h2>{{ greeting }}，{{ nickname }}</h2>
        <p class="sub">
          {{ summary?.date }} · 当前体重 {{ summary?.latestWeight ?? '--' }} kg
          <span v-if="summary?.bmi != null">· BMI {{ summary.bmi }} {{ bmiLabel }}</span>
        </p>
      </div>
      <el-button @click="load">刷新</el-button>
    </div>

    <el-alert
      v-if="summary && !summary.profileCompleted"
      type="warning"
      :closable="false"
      show-icon
      style="margin-bottom: 12px"
    >
      <template #title>先完善个人信息，才能计算营养目标和 BMR</template>
      <el-button size="small" type="warning" @click="$router.push('/user/profile')">去完善</el-button>
    </el-alert>

    <!-- 核心指标 -->
    <div class="card-row">
      <div class="mini-card">
        <div class="m-lbl">当前体重</div>
        <div class="m-val">{{ summary?.latestWeight ?? '--' }}<span>kg</span></div>
      </div>
      <div class="mini-card">
        <div class="m-lbl">目标体重</div>
        <div class="m-val">{{ summary?.targetWeight ?? '--' }}<span>kg</span></div>
      </div>
      <div class="mini-card">
        <div class="m-lbl">较上次</div>
        <div class="m-val" :class="deltaClass">
          {{ summary?.weightDelta != null ? (summary.weightDelta > 0 ? '+' : '') + summary.weightDelta : '--' }}<span>kg</span>
        </div>
      </div>
      <div class="mini-card">
        <div class="m-lbl">基础代谢</div>
        <div class="m-val">{{ summary?.bmr ?? '--' }}<span>kcal</span></div>
      </div>
    </div>

    <el-row :gutter="12">
      <!-- 摄入 vs 目标 -->
      <el-col :span="14">
        <div class="card-section">
          <h3>今日摄入</h3>
          <div class="cal-row">
            <div class="cal-big">
              <span class="cal-num">{{ calPercent }}</span>
              <span class="cal-unit">%</span>
            </div>
            <div class="cal-detail">
              <div>已摄入 <b>{{ summary?.intake?.calories ?? 0 }}</b> kcal</div>
              <div>目标 <b>{{ summary?.target?.calories ?? '--' }}</b> kcal</div>
              <div>剩余 <b :class="remainClass">{{ remainCal }}</b> kcal</div>
            </div>
          </div>
          <el-progress :percentage="calPercent" :color="calColor" :stroke-width="12" style="margin-top: 8px" />
          <div class="macro">
            <div v-for="m in macros" :key="m.key" class="macro-item">
              <span class="macro-name">{{ m.name }}</span>
              <el-progress :percentage="m.percent" :color="m.color" :stroke-width="8" :show-text="false" />
              <span class="macro-num">{{ m.cur }}/{{ m.goal }}g</span>
            </div>
          </div>
        </div>
      </el-col>

      <!-- 饮水 + 运动 -->
      <el-col :span="10">
        <div class="card-section">
          <h3>饮水</h3>
          <div class="water-row">
            <el-progress type="circle" :percentage="waterPercent" :width="110" :stroke-width="12" :color="waterColor">
              <div style="text-align:center">
                <div style="font-size:20px;font-weight:700">{{ summary?.waterDrunk ?? 0 }}</div>
                <div style="font-size:11px;color:#909399">/ {{ summary?.waterGoal ?? 0 }} ml</div>
              </div>
            </el-progress>
          </div>
        </div>
        <div class="card-section" style="margin-top: 12px">
          <h3>运动</h3>
          <div class="exercise-big">{{ summary?.exerciseBurned ?? 0 }}<span>kcal</span></div>
          <p class="hint">今天已消耗的热量</p>
        </div>
      </el-col>
    </el-row>

    <!-- 快捷入口 -->
    <div class="card-section">
      <h3>快捷记录</h3>
      <div class="quick-grid">
        <div class="quick" @click="$router.push('/user/metric')">📏<span>记体重</span></div>
        <div class="quick" @click="$router.push('/user/diet')">🍱<span>记饮食</span></div>
        <div class="quick" @click="$router.push('/user/exercise')">🏃<span>记运动</span></div>
        <div class="quick" @click="$router.push('/user/water')">💧<span>记饮水</span></div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { getDashboardApi } from '@/api/dashboard'
import { useUserStore } from '@/stores/user'
import type { DashboardSummary } from '@/types'

const userStore = useUserStore()
const nickname = computed(() => userStore.userInfo?.nickname || userStore.userInfo?.username || '朋友')
const summary = ref<DashboardSummary | null>(null)

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '夜深了'
  if (h < 11) return '早上好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

const bmiLabel = computed(() => {
  const b = summary.value?.bmi
  if (b == null) return ''
  if (b < 18.5) return '（偏瘦）'
  if (b < 24) return '（正常）'
  if (b < 28) return '（超重）'
  return '（肥胖）'
})

const deltaClass = computed(() => {
  const d = summary.value?.weightDelta
  if (d == null) return ''
  return d < 0 ? 'down' : d > 0 ? 'up' : ''
})

const calPercent = computed(() => {
  const t = summary.value?.target?.calories
  const i = summary.value?.intake?.calories ?? 0
  if (!t) return 0
  return Math.min(150, Math.round((i / t) * 100))
})
const calColor = computed(() => (calPercent.value >= 100 ? '#f56c6c' : calPercent.value >= 80 ? '#e6a23c' : '#67c23a'))
const remainCal = computed(() => {
  const t = summary.value?.target?.calories
  const i = summary.value?.intake?.calories ?? 0
  if (!t) return '--'
  return Math.round(t - i)
})
const remainClass = computed(() => ((remainCal.value as number) < 0 ? 'up' : ''))

const macros = computed(() => {
  const i = summary.value?.intake
  const t = summary.value?.target
  const make = (key: 'protein' | 'fat' | 'carb', name: string, color: string) => {
    const cur = i?.[key] ?? 0
    const goal = t?.[key] ?? 0
    const percent = goal ? Math.min(150, Math.round((cur / goal) * 100)) : 0
    return { key, name, color, cur: Math.round(cur), goal: Math.round(goal), percent }
  }
  return [make('protein', '蛋白质', '#409eff'), make('fat', '脂肪', '#e6a23c'), make('carb', '碳水', '#67c23a')]
})

const waterPercent = computed(() => {
  const g = summary.value?.waterGoal
  const d = summary.value?.waterDrunk ?? 0
  if (!g) return 0
  return Math.min(100, Math.round((d / g) * 100))
})
const waterColor = computed(() => (waterPercent.value >= 100 ? '#67c23a' : '#409eff'))

async function load() {
  try {
    summary.value = await getDashboardApi()
  } catch {
    // ignore
  }
}

onMounted(load)
</script>

<style scoped lang="scss">
.welcome { display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 14px; }
.welcome h2 { margin: 0; font-size: 22px; }
.sub { margin: 4px 0 0; color: #909399; font-size: 13px; }
.card-row { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px; margin-bottom: 12px; }
.mini-card { background: #fff; border-radius: 8px; padding: 16px; box-shadow: 0 1px 4px rgba(0,0,0,0.05); }
.m-lbl { font-size: 13px; color: #909399; }
.m-val { font-size: 26px; font-weight: 700; margin-top: 6px; }
.m-val span { font-size: 13px; color: #c0c4cc; margin-left: 3px; font-weight: normal; }
.m-val.down { color: #67c23a; }
.m-val.up { color: #f56c6c; }
.cal-row { display: flex; align-items: center; gap: 20px; }
.cal-big { text-align: center; }
.cal-num { font-size: 40px; font-weight: 700; color: #409eff; }
.cal-unit { font-size: 16px; color: #909399; }
.cal-detail { font-size: 13px; color: #606266; line-height: 1.9; }
.cal-detail b { color: #303133; font-size: 15px; }
.cal-detail .up { color: #f56c6c; }
.macro { margin-top: 14px; display: flex; flex-direction: column; gap: 8px; }
.macro-item { display: grid; grid-template-columns: 60px 1fr 90px; align-items: center; gap: 8px; }
.macro-name { font-size: 12px; color: #909399; }
.macro-num { font-size: 12px; color: #606266; text-align: right; }
.water-row { display: flex; justify-content: center; }
.exercise-big { font-size: 34px; font-weight: 700; color: #67c23a; }
.exercise-big span { font-size: 14px; color: #909399; margin-left: 4px; font-weight: normal; }
.hint { color: #c0c4cc; font-size: 12px; margin: 4px 0 0; }
.quick-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 10px; }
.quick {
  background: #f5f7fa; border-radius: 8px; padding: 18px; text-align: center;
  cursor: pointer; transition: all 0.2s; font-size: 28px;
}
.quick:hover { background: #ecf5ff; transform: translateY(-2px); }
.quick span { display: block; font-size: 14px; color: #606266; margin-top: 6px; }
</style>
