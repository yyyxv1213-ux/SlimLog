<template>
  <div class="page-container">
    <!-- 周报 -->
    <div class="card-section">
      <div class="head-row">
        <h3>健康周报</h3>
        <div class="week-switch">
          <el-button size="small" @click="changeWeek(-1)">上一周</el-button>
          <span class="week-label">{{ offset === 0 ? '本周' : offset === -1 ? '上周' : offset + ' 周前' }}</span>
          <el-button size="small" :disabled="offset >= 0" @click="changeWeek(1)">下一周</el-button>
        </div>
      </div>
      <div class="range" v-if="report">{{ report.weekStart }} ~ {{ report.weekEnd }}</div>

      <div v-loading="loading" class="report-grid">
        <div class="r-card"><div class="r-lbl">平均体重</div><div class="r-val">{{ report?.avgWeight ?? '--' }}<span>kg</span></div></div>
        <div class="r-card">
          <div class="r-lbl">体重变化</div>
          <div class="r-val" :class="deltaClass">{{ report?.weightDelta != null ? (report.weightDelta > 0 ? '+' : '') + report.weightDelta : '--' }}<span>kg</span></div>
        </div>
        <div class="r-card"><div class="r-lbl">营养达标率</div><div class="r-val">{{ report?.nutritionPassRate ?? '--' }}<span>%</span></div></div>
        <div class="r-card"><div class="r-lbl">饮水达标率</div><div class="r-val">{{ report?.waterPassRate ?? '--' }}<span>%</span></div></div>
        <div class="r-card"><div class="r-lbl">运动消耗</div><div class="r-val">{{ report?.exerciseTotal ?? '--' }}<span>kcal</span></div></div>
        <div class="r-card"><div class="r-lbl">打卡天数</div><div class="r-val">{{ report?.checkinDays ?? '--' }}<span>/7</span></div></div>
      </div>

      <div v-if="report" style="margin-top: 12px">
        <VChart v-if="report.dailyWeights && report.dailyWeights.length" :option="chartOption" autoresize style="height: 240px; width: 100%" />
        <el-alert v-else title="本周还没有体重记录，去记录一下吧" type="info" :closable="false" show-icon />
      </div>
      <el-alert v-if="report?.summary" :title="report.summary" type="success" :closable="false" show-icon style="margin-top: 12px" />
    </div>

    <!-- 成就 -->
    <div class="card-section">
      <h3>我的成就（{{ achievedCount }}/{{ achievements.length }}）</h3>
      <div class="badge-grid">
        <div v-for="a in achievements" :key="a.code" class="badge" :class="{ on: a.achieved }">
          <div class="badge-icon">{{ a.icon }}</div>
          <div class="badge-name">{{ a.name }}</div>
          <div class="badge-desc">{{ a.desc }}</div>
          <div class="badge-date">{{ a.achieved ? a.achievedDate : '未达成' }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import VChart from 'vue-echarts'
import { getWeeklyReportApi } from '@/api/report'
import { getAchievementsApi } from '@/api/achievement'
import type { WeeklyReportVO, AchievementVO } from '@/types'

void echarts

const offset = ref(0)
const report = ref<WeeklyReportVO | null>(null)
const achievements = ref<AchievementVO[]>([])
const loading = ref(false)

const achievedCount = computed(() => achievements.value.filter((a) => a.achieved).length)
const deltaClass = computed(() => {
  const d = report.value?.weightDelta
  if (d == null) return ''
  return d < 0 ? 'green' : d > 0 ? 'red' : ''
})

const chartOption = computed(() => {
  if (!report.value || !report.value.dailyWeights?.length) return {}
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 30, top: 20, bottom: 40 },
    xAxis: { type: 'time' },
    yAxis: { type: 'value', name: 'kg', scale: true },
    series: [
      {
        name: '体重',
        type: 'line',
        smooth: true,
        data: report.value.dailyWeights.map((d) => [d.date, d.weight]),
        itemStyle: { color: '#409eff' },
        areaStyle: { opacity: 0.1 }
      }
    ]
  }
})

async function loadReport() {
  loading.value = true
  try {
    report.value = await getWeeklyReportApi(offset.value)
  } finally {
    loading.value = false
  }
}

async function loadAchievements() {
  try {
    achievements.value = await getAchievementsApi()
  } catch {
    // ignore
  }
}

function changeWeek(delta: number) {
  const next = offset.value + delta
  if (next > 0) return
  offset.value = next
  loadReport()
}

onMounted(() => {
  loadReport()
  loadAchievements()
})
</script>

<style scoped lang="scss">
.head-row { display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 10px; }
.week-switch { display: flex; align-items: center; gap: 10px; }
.week-label { font-weight: 600; min-width: 50px; text-align: center; }
.range { color: #909399; font-size: 13px; margin: 6px 0 12px; }
.report-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 10px; }
.r-card { background: #f5f7fa; border-radius: 8px; padding: 14px; text-align: center; }
.r-lbl { font-size: 12px; color: #909399; }
.r-val { font-size: 22px; font-weight: 600; margin-top: 6px; }
.r-val span { font-size: 12px; color: #c0c4cc; margin-left: 3px; font-weight: normal; }
.r-val.green { color: #67c23a; }
.r-val.red { color: #f56c6c; }
.badge-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(130px, 1fr)); gap: 10px; margin-top: 10px; }
.badge {
  border: 1px solid #ebeef5; border-radius: 8px; padding: 14px 8px;
  text-align: center; background: #fafafa; opacity: 0.5; filter: grayscale(0.6);
}
.badge.on { background: #fff; border-color: #67c23a; opacity: 1; filter: none; box-shadow: 0 2px 8px rgba(103,194,58,0.15); }
.badge-icon { font-size: 32px; }
.badge-name { font-weight: 600; margin-top: 6px; }
.badge-desc { font-size: 12px; color: #909399; margin-top: 3px; }
.badge-date { font-size: 11px; color: #c0c4cc; margin-top: 6px; }
.badge.on .badge-date { color: #67c23a; }
</style>
