<template>
  <div class="page-container">
    <!-- 周报 -->
    <div class="card-section">
      <div class="head-row">
        <h3 class="section-title" style="margin-bottom:0">健康周报</h3>
        <div class="week-switch">
          <el-button size="small" @click="changeWeek(-1)">上一周</el-button>
          <span class="week-label">{{ offset === 0 ? '本周' : offset === -1 ? '上周' : offset + ' 周前' }}</span>
          <el-button size="small" :disabled="offset >= 0" @click="changeWeek(1)">下一周</el-button>
        </div>
      </div>
      <div class="range" v-if="report">{{ report.weekStart }} ~ {{ report.weekEnd }}</div>

      <div v-loading="loading" class="report-grid">
        <div class="r-card"><div class="r-lbl">平均体重</div><div class="r-val num">{{ report?.avgWeight ?? '--' }}<span>kg</span></div></div>
        <div class="r-card">
          <div class="r-lbl">体重变化</div>
          <div class="r-val num" :class="deltaClass">{{ report?.weightDelta != null ? (report.weightDelta > 0 ? '+' : '') + report.weightDelta : '--' }}<span>kg</span></div>
        </div>
        <div class="r-card"><div class="r-lbl">营养达标率</div><div class="r-val num">{{ report?.nutritionPassRate ?? '--' }}<span>%</span></div></div>
        <div class="r-card"><div class="r-lbl">饮水达标率</div><div class="r-val num">{{ report?.waterPassRate ?? '--' }}<span>%</span></div></div>
        <div class="r-card"><div class="r-lbl">运动消耗</div><div class="r-val num">{{ report?.exerciseTotal ?? '--' }}<span>kcal</span></div></div>
        <div class="r-card"><div class="r-lbl">打卡天数</div><div class="r-val num">{{ report?.checkinDays ?? '--' }}<span>/7</span></div></div>
      </div>

      <div v-if="report" class="chart-wrap">
        <VChart v-if="report.dailyWeights && report.dailyWeights.length" :option="chartOption" autoresize style="height: 240px; width: 100%" />
        <el-alert v-else title="本周还没有体重记录，去记录一下吧" type="info" :closable="false" show-icon />
      </div>
      <el-alert v-if="report?.summary" :title="report.summary" type="success" :closable="false" show-icon class="summary-alert" />
    </div>

    <!-- 成就 -->
    <div class="card-section">
      <h3 class="section-title">我的成就（{{ achievedCount }}/{{ achievements.length }}）</h3>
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
  return d < 0 ? 'down' : d > 0 ? 'up' : ''
})

const chartOption = computed(() => {
  if (!report.value || !report.value.dailyWeights?.length) return {}
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 30, top: 20, bottom: 40 },
    xAxis: { type: 'time', axisLine: { lineStyle: { color: '#e6eaee' } }, axisLabel: { color: '#7b8794' } },
    yAxis: { type: 'value', name: 'kg', scale: true, axisLine: { lineStyle: { color: '#e6eaee' } }, axisLabel: { color: '#7b8794' }, splitLine: { lineStyle: { color: '#eef1f4' } } },
    series: [
      {
        name: '体重',
        type: 'line',
        smooth: true,
        data: report.value.dailyWeights.map((d) => [d.date, d.weight]),
        itemStyle: { color: '#0e9f8b' },
        lineStyle: { width: 3, color: '#0e9f8b' },
        areaStyle: { color: 'rgba(14,159,139,0.12)' }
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
.head-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 6px;
}
.week-switch {
  display: flex;
  align-items: center;
  gap: 10px;
}
.week-label {
  font-weight: 600;
  min-width: 50px;
  text-align: center;
  color: var(--c-primary-dark);
}
.range {
  color: var(--c-text-sub);
  font-size: 13px;
  margin: 6px 0 14px;
}
.report-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 12px;
}
.r-card {
  background: var(--c-bg);
  border: 1px solid var(--c-border-soft);
  border-radius: var(--r-md);
  padding: 16px;
  text-align: center;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.r-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--s-hover);
}
.r-lbl {
  font-size: 12px;
  color: var(--c-text-sub);
}
.r-val {
  font-size: 24px;
  font-weight: 600;
  margin-top: 6px;
  color: var(--c-text);
}
.r-val span {
  font-size: 12px;
  color: var(--c-text-muted);
  margin-left: 3px;
  font-weight: normal;
}
.r-val.down {
  color: var(--c-success);
}
.r-val.up {
  color: var(--c-danger);
}
.chart-wrap {
  margin-top: 14px;
}
.summary-alert {
  margin-top: 14px;
  border-radius: var(--r-md);
}
.badge-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 12px;
  margin-top: 12px;
}
.badge {
  border: 1px solid var(--c-border-soft);
  border-radius: var(--r-md);
  padding: 16px 10px;
  text-align: center;
  background: var(--c-bg);
  opacity: 0.55;
  filter: grayscale(0.7);
  transition: all 0.25s ease;
}
.badge.on {
  background: var(--c-surface);
  border-color: var(--c-primary);
  opacity: 1;
  filter: none;
  box-shadow: 0 4px 14px rgba(14, 159, 139, 0.18);
}
.badge-icon {
  font-size: 30px;
  line-height: 1;
}
.badge-name {
  font-weight: 600;
  margin-top: 8px;
  color: var(--c-text);
}
.badge-desc {
  font-size: 12px;
  color: var(--c-text-sub);
  margin-top: 4px;
  line-height: 1.4;
}
.badge-date {
  font-size: 11px;
  color: var(--c-text-muted);
  margin-top: 8px;
}
.badge.on .badge-date {
  color: var(--c-primary);
  font-weight: 500;
}
</style>
