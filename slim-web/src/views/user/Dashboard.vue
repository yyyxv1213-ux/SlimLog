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
      class="profile-alert"
    >
      <template #title>先完善个人信息，才能计算营养目标和 BMR</template>
      <el-button size="small" type="warning" @click="$router.push('/user/profile')">去完善</el-button>
    </el-alert>

    <!-- 核心指标 -->
    <div class="card-row">
      <div class="mini-card">
        <div class="m-lbl">当前体重</div>
        <div class="m-val num">{{ summary?.latestWeight ?? '--' }}<span>kg</span></div>
      </div>
      <div class="mini-card">
        <div class="m-lbl">目标体重</div>
        <div class="m-val num">{{ summary?.targetWeight ?? '--' }}<span>kg</span></div>
      </div>
      <div class="mini-card">
        <div class="m-lbl">较上次</div>
        <div class="m-val num" :class="deltaClass">
          {{ summary?.weightDelta != null ? (summary.weightDelta > 0 ? '+' : '') + summary.weightDelta : '--' }}<span>kg</span>
        </div>
      </div>
      <div class="mini-card">
        <div class="m-lbl">基础代谢</div>
        <div class="m-val num">{{ summary?.bmr ?? '--' }}<span>kcal</span></div>
      </div>
    </div>

    <el-row :gutter="16">
      <!-- 摄入 vs 目标 -->
      <el-col :xs="24" :md="14">
        <div class="card-section">
          <h3 class="section-title">今日摄入</h3>
          <div class="cal-row">
            <div class="cal-big">
              <span class="cal-num num">{{ calPercent }}</span>
              <span class="cal-unit">%</span>
            </div>
            <div class="cal-detail">
              <div>已摄入 <b class="num">{{ summary?.intake?.calories ?? 0 }}</b> kcal</div>
              <div>目标 <b class="num">{{ summary?.target?.calories ?? '--' }}</b> kcal</div>
              <div>剩余 <b class="num" :class="remainClass">{{ remainCal }}</b> kcal</div>
            </div>
          </div>
          <el-progress :percentage="calPercent" :color="calColor" :stroke-width="12" class="cal-bar" />
          <div class="macro">
            <div v-for="m in macros" :key="m.key" class="macro-item">
              <span class="macro-name">{{ m.name }}</span>
              <el-progress :percentage="m.percent" :color="m.color" :stroke-width="8" :show-text="false" />
              <span class="macro-num num">{{ m.cur }}/{{ m.goal }}g</span>
            </div>
          </div>
        </div>
      </el-col>

      <!-- 饮水 + 运动 -->
      <el-col :xs="24" :md="10">
        <div class="card-section">
          <h3 class="section-title">饮水</h3>
          <div class="water-row">
            <el-progress type="circle" :percentage="waterPercent" :width="116" :stroke-width="12" :color="waterColor">
              <div class="water-inner">
                <div class="w-num num">{{ summary?.waterDrunk ?? 0 }}</div>
                <div class="w-sub">/ {{ summary?.waterGoal ?? 0 }} ml</div>
              </div>
            </el-progress>
          </div>
        </div>
        <div class="card-section exercise-card">
          <h3 class="section-title">运动</h3>
          <div class="exercise-big num">{{ summary?.exerciseBurned ?? 0 }}<span>kcal</span></div>
          <p class="hint">今天已消耗的热量</p>
        </div>
      </el-col>
    </el-row>

    <!-- 快捷入口：emoji 换成线性图标，更专业 -->
    <div class="card-section">
      <h3 class="section-title">快捷记录</h3>
      <div class="quick-grid">
        <div class="quick" @click="$router.push('/user/metric')">
          <el-icon class="q-ico"><Odometer /></el-icon><span>记体重</span>
        </div>
        <div class="quick" @click="$router.push('/user/diet')">
          <el-icon class="q-ico"><Food /></el-icon><span>记饮食</span>
        </div>
        <div class="quick" @click="$router.push('/user/exercise')">
          <el-icon class="q-ico"><Bicycle /></el-icon><span>记运动</span>
        </div>
        <div class="quick" @click="$router.push('/user/water')">
          <el-icon class="q-ico"><Coffee /></el-icon><span>记饮水</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { Odometer, Food, Bicycle, Coffee } from '@element-plus/icons-vue'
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
// 颜色换成主题语义色：超了红、接近黄、正常绿
const calColor = computed(() => (calPercent.value >= 100 ? '#e0584b' : calPercent.value >= 80 ? '#e8a33d' : '#2ead6a'))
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
  // 蛋白青绿、脂肪橙、碳水蓝
  return [make('protein', '蛋白质', '#0e9f8b'), make('fat', '脂肪', '#e8a33d'), make('carb', '碳水', '#3b82f6')]
})

const waterPercent = computed(() => {
  const g = summary.value?.waterGoal
  const d = summary.value?.waterDrunk ?? 0
  if (!g) return 0
  return Math.min(100, Math.round((d / g) * 100))
})
const waterColor = computed(() => (waterPercent.value >= 100 ? '#2ead6a' : '#3b82f6'))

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
.welcome {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
}
.welcome h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
}
.sub {
  margin: 6px 0 0;
  color: var(--c-text-sub);
  font-size: 13px;
}
.profile-alert {
  margin-bottom: 14px;
  border-radius: var(--r-md);
}

/* 指标卡：响应式，窄屏自动换列 */
.card-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(170px, 1fr));
  gap: 14px;
  margin-bottom: 16px;
}
.mini-card {
  background: var(--c-surface);
  border: 1px solid var(--c-border-soft);
  border-radius: var(--r-lg);
  padding: 18px;
  box-shadow: var(--s-card);
  transition: box-shadow 0.25s ease, transform 0.25s ease;
}
.mini-card:hover {
  box-shadow: var(--s-hover);
  transform: translateY(-2px);
}
.m-lbl {
  font-size: 13px;
  color: var(--c-text-sub);
}
.m-val {
  font-size: 28px;
  font-weight: 700;
  margin-top: 8px;
  color: var(--c-text);
}
.m-val span {
  font-size: 13px;
  color: var(--c-text-muted);
  margin-left: 3px;
  font-weight: normal;
}
.m-val.down {
  color: var(--c-success);
}
.m-val.up {
  color: var(--c-danger);
}

.cal-row {
  display: flex;
  align-items: center;
  gap: 24px;
  flex-wrap: wrap;
}
.cal-big {
  text-align: center;
  min-width: 120px;
}
.cal-num {
  font-size: 42px;
  font-weight: 700;
  color: var(--c-primary);
  line-height: 1;
}
.cal-unit {
  font-size: 16px;
  color: var(--c-text-muted);
}
.cal-detail {
  font-size: 13px;
  color: var(--c-text-sub);
  line-height: 2;
}
.cal-detail b {
  color: var(--c-text);
  font-size: 16px;
}
.cal-detail .up {
  color: var(--c-danger);
}
.cal-bar {
  margin-top: 12px;
}
.macro {
  margin-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.macro-item {
  display: grid;
  grid-template-columns: 60px 1fr 96px;
  align-items: center;
  gap: 10px;
}
.macro-name {
  font-size: 13px;
  color: var(--c-text-sub);
}
.macro-num {
  font-size: 12px;
  color: var(--c-text-sub);
  text-align: right;
}

.water-row {
  display: flex;
  justify-content: center;
  padding: 6px 0;
}
.water-inner {
  text-align: center;
}
.w-num {
  font-size: 22px;
  font-weight: 700;
  color: var(--c-text);
}
.w-sub {
  font-size: 11px;
  color: var(--c-text-muted);
}
.exercise-card {
  margin-top: 16px;
}
.exercise-big {
  font-size: 36px;
  font-weight: 700;
  color: var(--c-success);
  line-height: 1.2;
}
.exercise-big span {
  font-size: 14px;
  color: var(--c-text-muted);
  margin-left: 4px;
  font-weight: normal;
}
.hint {
  color: var(--c-text-muted);
  font-size: 12px;
  margin: 4px 0 0;
}

/* 快捷入口：图标 + 文字，hover 微抬升 + 主色描边 */
.quick-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  gap: 12px;
}
.quick {
  background: var(--c-bg);
  border: 1px solid var(--c-border-soft);
  border-radius: var(--r-md);
  padding: 20px 12px;
  text-align: center;
  cursor: pointer;
  transition: all 0.25s ease;
  color: var(--c-text-sub);
}
.quick:hover {
  background: var(--c-primary-soft);
  border-color: var(--c-primary);
  color: var(--c-primary-dark);
  transform: translateY(-3px);
  box-shadow: var(--s-hover);
}
.q-ico {
  font-size: 26px;
  display: block;
  margin-bottom: 8px;
}
.quick span {
  display: block;
  font-size: 14px;
  font-weight: 500;
}
</style>
