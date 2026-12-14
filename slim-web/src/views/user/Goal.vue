<template>
  <div class="page-container">
    <el-row :gutter="16">
      <!-- 目标设定 -->
      <el-col :xs="24" :md="10">
        <div class="card-section">
          <h3 class="section-title">设定我的目标</h3>
          <el-form :model="form" label-width="90px">
            <el-form-item label="目标">
              <el-radio-group v-model="form.goalType">
                <el-radio value="lose">减重</el-radio>
                <el-radio value="maintain">维持</el-radio>
                <el-radio value="gain">增重</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="目标体重">
              <el-input-number v-model="form.targetWeight" :min="30" :max="300" :precision="1" :step="0.5" style="width: 100%" />
              <span class="unit">kg</span>
            </el-form-item>
            <el-form-item label="目标日期">
              <el-date-picker v-model="form.targetDeadline" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="onSaveGoal">保存目标</el-button>
            </el-form-item>
          </el-form>
          <p class="hint">保存后会按新目标重新计算每日热量目标。</p>
        </div>
      </el-col>

      <!-- 进度分析 -->
      <el-col :xs="24" :md="14">
        <div class="card-section">
          <div class="prog-head">
            <h3 class="section-title" style="margin-bottom:0">进度分析</h3>
            <el-tag v-if="progress" :type="progress.onTrack ? 'success' : 'warning'" effect="light" round>
              {{ progress.onTrack ? '按计划进行中' : '需要加把劲' }}
            </el-tag>
          </div>
          <el-empty v-if="!progress" :image-size="60" description="还没分析数据" />
          <template v-else>
            <el-row :gutter="10" class="stat-row">
              <div class="stat"><div class="lbl">起始</div><div class="val num">{{ progress.startWeight ?? '--' }}</div></div>
              <div class="stat"><div class="lbl">当前</div><div class="val primary num">{{ progress.currentWeight ?? '--' }}</div></div>
              <div class="stat"><div class="lbl">目标</div><div class="val green num">{{ progress.targetWeight ?? '--' }}</div></div>
              <div class="stat"><div class="lbl">已减/增</div><div class="val num">{{ progress.weightLost ?? '--' }}</div></div>
              <div class="stat"><div class="lbl">距目标</div><div class="val num">{{ progress.weightRemaining ?? '--' }}</div></div>
              <div class="stat"><div class="lbl">剩余天数</div><div class="val num">{{ progress.daysLeft ?? '--' }}</div></div>
            </el-row>
            <div class="prog-info">
              <span>日均变化：<b class="num">{{ progress.avgDailyChange ?? '--' }} kg</b></span>
              <span v-if="progress.predictedReachDate">预计达成：<b>{{ progress.predictedReachDate }}</b></span>
              <span v-if="progress.suggestedDailyDeficit">建议每日再多消耗：<b class="warn">{{ progress.suggestedDailyDeficit }} kcal</b></span>
            </div>
            <el-alert :title="progress.suggestion || ''" :type="progress.onTrack ? 'success' : 'warning'" :closable="false" show-icon class="suggest-alert" />
          </template>
        </div>
      </el-col>
    </el-row>

    <!-- 趋势图 -->
    <div class="card-section" v-if="progress && progress.history && progress.history.length">
      <h3 class="section-title">体重趋势与预测</h3>
      <VChart :option="chartOption" autoresize style="height: 360px; width: 100%" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import VChart from 'vue-echarts'
import { getProfileApi, saveProfileApi } from '@/api/profile'
import { regenerateNutritionApi } from '@/api/nutrition'
import { getGoalProgressApi } from '@/api/goal'
import type { GoalProgressVO, ProfileRequest } from '@/types'

const router = useRouter()
void echarts

const saving = ref(false)
const progress = ref<GoalProgressVO | null>(null)
const form = reactive<{ goalType: string; targetWeight: number; targetDeadline: string | null }>({
  goalType: 'lose',
  targetWeight: 60,
  targetDeadline: null
})

async function loadProgress() {
  try {
    progress.value = await getGoalProgressApi()
  } catch {
    progress.value = null
  }
}

async function loadProfile() {
  try {
    const p = await getProfileApi()
    if (p.goalType) form.goalType = p.goalType
    if (p.targetWeight) form.targetWeight = p.targetWeight
    if (p.targetDeadline) form.targetDeadline = p.targetDeadline
  } catch {
    // 没填过就用默认
  }
}

async function onSaveGoal() {
  const prof = await getProfileApi()
  if (!prof.completed) {
    ElMessage.warning('请先完善性别、生日、身高、活动水平')
    router.push('/user/profile')
    return
  }
  if (!form.targetWeight) {
    ElMessage.warning('请填写目标体重')
    return
  }
  saving.value = true
  try {
    const payload: ProfileRequest = {
      gender: prof.gender!,
      birthday: prof.birthday!,
      heightCm: prof.heightCm!,
      activityLevel: prof.activityLevel!,
      goalType: form.goalType,
      targetWeight: form.targetWeight,
      targetDeadline: form.targetDeadline || undefined,
      waterGoalMl: prof.waterGoalMl
    }
    await saveProfileApi(payload)
    await regenerateNutritionApi()
    ElMessage.success('目标已保存，营养目标已重新计算')
    await loadProgress()
  } finally {
    saving.value = false
  }
}

const chartOption = computed(() => {
  const p = progress.value
  if (!p || !p.history || !p.history.length) return {}
  const hist = p.history.map((h) => [h.date, h.weight])
  const target = p.targetWeight
  const last = p.history[p.history.length - 1]
  const series: Record<string, unknown>[] = [
    {
      name: '体重',
      type: 'line',
      data: hist,
      smooth: true,
      symbol: 'circle',
      itemStyle: { color: '#0e9f8b' },
      lineStyle: { width: 3, color: '#0e9f8b' },
      areaStyle: { color: 'rgba(14,159,139,0.12)' }
    }
  ]
  if (target != null) {
    const endDate = p.predictedReachDate || last.date
    series.push({
      name: '目标线',
      type: 'line',
      data: [[p.history[0].date, target], [endDate, target]],
      lineStyle: { type: 'dashed', color: '#2ead6a', width: 2 },
      symbol: 'none'
    })
  }
  if (p.predictedReachDate && target != null) {
    series.push({
      name: '预测趋势',
      type: 'line',
      data: [[last.date, last.weight], [p.predictedReachDate, target]],
      lineStyle: { type: 'dashed', color: '#e8a33d', width: 2 },
      symbol: 'none'
    })
  }
  return {
    tooltip: { trigger: 'axis' },
    legend: { data: series.map((s) => s.name), top: 0 },
    grid: { left: 50, right: 30, top: 40, bottom: 40 },
    xAxis: { type: 'time', axisLine: { lineStyle: { color: '#e6eaee' } }, axisLabel: { color: '#7b8794' } },
    yAxis: { type: 'value', name: 'kg', scale: true, axisLine: { lineStyle: { color: '#e6eaee' } }, axisLabel: { color: '#7b8794' }, splitLine: { lineStyle: { color: '#eef1f4' } } },
    series
  }
})

onMounted(async () => {
  await Promise.all([loadProfile(), loadProgress()])
})
</script>

<style scoped lang="scss">
.unit {
  margin-left: 8px;
  color: var(--c-text-muted);
}
.hint {
  font-size: 12px;
  color: var(--c-text-muted);
  margin: 0;
}
.prog-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.stat-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin: 12px 0;
}
.stat {
  flex: 1;
  min-width: 84px;
  background: var(--c-bg);
  border-radius: var(--r-md);
  padding: 12px 10px;
  text-align: center;
  transition: background 0.2s ease;
}
.stat:hover {
  background: var(--c-primary-soft);
}
.stat .lbl {
  font-size: 12px;
  color: var(--c-text-sub);
}
.stat .val {
  font-size: 22px;
  font-weight: 600;
  margin-top: 6px;
  color: var(--c-text);
}
.stat .val.primary {
  color: var(--c-primary);
}
.stat .val.green {
  color: var(--c-success);
}
.prog-info {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-top: 10px;
  font-size: 14px;
  color: var(--c-text-sub);
}
.prog-info b {
  color: var(--c-text);
}
.prog-info .warn {
  color: var(--c-warning);
}
.suggest-alert {
  margin-top: 12px;
  border-radius: var(--r-md);
}
</style>
