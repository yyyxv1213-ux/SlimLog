<template>
  <div class="page-container">
    <el-row :gutter="16">
      <!-- 左侧：录入 -->
      <el-col :xs="24" :md="10">
        <div class="card-section">
          <h3 class="section-title">记录今日指标</h3>
          <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
            <el-form-item label="日期" prop="recordDate">
              <el-date-picker v-model="form.recordDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
            <el-form-item label="体重 (kg)" prop="weightKg">
              <el-input-number v-model="form.weightKg" :min="20" :max="500" :precision="1" :step="0.1" style="width: 100%" />
            </el-form-item>
            <el-form-item label="体脂率 (%)">
              <el-input-number v-model="form.bodyFatRate" :min="1" :max="80" :precision="1" :step="0.1" style="width: 100%" />
            </el-form-item>
            <el-form-item label="肌肉量 (kg)">
              <el-input-number v-model="form.muscleMass" :min="5" :max="200" :precision="1" :step="0.1" style="width: 100%" />
            </el-form-item>
            <el-form-item label="内脏脂肪">
              <el-input-number v-model="form.visceralFat" :min="1" :max="30" :precision="1" :step="0.5" style="width: 100%" />
            </el-form-item>
            <el-form-item label="腰围 (cm)">
              <el-input-number v-model="form.waistCm" :min="30" :max="300" :precision="1" :step="0.5" style="width: 100%" />
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model="form.note" type="textarea" :rows="2" placeholder="选填" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="onSave">保存记录</el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>

      <!-- 右侧：最新概览 -->
      <el-col :xs="24" :md="14">
        <div class="card-section">
          <h3 class="section-title">最新指标</h3>
          <el-empty v-if="!latest" description="还没有记录，先在左边记一条吧" />
          <template v-else>
            <el-row :gutter="12" class="overview">
              <div class="stat">
                <div class="label">当前体重</div>
                <div class="value num">{{ latest.weightKg }} <span class="unit">kg</span></div>
                <div class="delta" :class="deltaClass">
                  {{ deltaText }}
                </div>
              </div>
              <div class="stat">
                <div class="label">BMI</div>
                <div class="value num">{{ latest.bmi ?? '--' }}</div>
                <el-tag v-if="latest.bmiLevel" :type="bmiTagType(latest.bmiLevel)" effect="light">{{ latest.bmiLevel }}</el-tag>
              </div>
              <div class="stat">
                <div class="label">体脂率</div>
                <div class="value num">{{ latest.bodyFatRate ?? '--' }} <span class="unit">%</span></div>
              </div>
              <div class="stat">
                <div class="label">记录日期</div>
                <div class="value small">{{ latest.recordDate }}</div>
              </div>
            </el-row>
            <div class="tip">提示：BMI 需要先在「个人中心」填写身高才能计算</div>
          </template>
        </div>
      </el-col>
    </el-row>

    <!-- 趋势图 -->
    <div class="card-section">
      <div class="chart-header">
        <h3 class="section-title" style="margin-bottom:0">体重 / 体脂趋势</h3>
        <el-radio-group v-model="rangeDays" size="small" @change="loadList">
          <el-radio-button :value="7">近 7 天</el-radio-button>
          <el-radio-button :value="30">近 30 天</el-radio-button>
          <el-radio-button :value="90">近 90 天</el-radio-button>
        </el-radio-group>
      </div>
      <VChart :option="chartOption" autoresize style="height: 360px; width: 100%" />
    </div>

    <!-- 历史表格 -->
    <div class="card-section">
      <h3 class="section-title">历史记录</h3>
      <el-table :data="list" stripe style="width: 100%">
        <el-table-column prop="recordDate" label="日期" width="130" />
        <el-table-column prop="weightKg" label="体重(kg)" width="100" />
        <el-table-column prop="bodyFatRate" label="体脂率(%)" width="110" />
        <el-table-column label="BMI" width="100">
          <template #default="{ row }">
            <span>{{ row.bmi ?? '--' }}</span>
            <el-tag v-if="row.bmiLevel" size="small" :type="bmiTagType(row.bmiLevel)" effect="plain" class="bmi-tag">{{ row.bmiLevel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="muscleMass" label="肌肉(kg)" width="100" />
        <el-table-column prop="waistCm" label="腰围(cm)" width="100" />
        <el-table-column prop="note" label="备注" show-overflow-tooltip />
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button type="danger" link size="small" @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import * as echarts from 'echarts'
import VChart from 'vue-echarts'
import { saveMetricApi, listMetricApi, latestMetricApi, deleteMetricApi } from '@/api/metric'
import type { MetricRequest, MetricVO } from '@/types'

const formRef = ref<FormInstance>()
const saving = ref(false)
const list = ref<MetricVO[]>([])
const latest = ref<MetricVO | null>(null)
const rangeDays = ref(30)

const today = () => {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}
const daysAgo = (n: number) => {
  const d = new Date()
  d.setDate(d.getDate() - n)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

const form = reactive<MetricRequest>({
  recordDate: today(),
  weightKg: 0,
  bodyFatRate: null,
  muscleMass: null,
  visceralFat: null,
  waistCm: null,
  note: ''
})

const rules: FormRules = {
  recordDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
  weightKg: [{ required: true, message: '请填写体重', trigger: 'blur' }]
}

function bmiTagType(level: string): 'info' | 'success' | 'warning' | 'danger' {
  if (level === '偏瘦') return 'info'
  if (level === '正常') return 'success'
  if (level === '偏胖') return 'warning'
  return 'danger'
}

const deltaText = computed(() => {
  if (list.value.length < 2) return '暂无对比'
  const cur = list.value[list.value.length - 1].weightKg
  const prev = list.value[list.value.length - 2].weightKg
  const d = +(cur - prev).toFixed(1)
  if (d > 0) return `↑ ${d} kg`
  if (d < 0) return `↓ ${Math.abs(d)} kg`
  return '持平'
})
const deltaClass = computed(() => {
  if (list.value.length < 2) return ''
  const cur = list.value[list.value.length - 1].weightKg
  const prev = list.value[list.value.length - 2].weightKg
  return cur < prev ? 'down' : cur > prev ? 'up' : ''
})

const chartOption = computed(() => {
  const dates = list.value.map((i) => i.recordDate)
  const weights = list.value.map((i) => i.weightKg)
  const fats = list.value.map((i) => i.bodyFatRate)
  return {
    tooltip: { trigger: 'axis' },
    legend: { data: ['体重(kg)', '体脂率(%)'] },
    grid: { left: 50, right: 50, top: 40, bottom: 30 },
    xAxis: {
      type: 'category',
      data: dates,
      boundaryGap: false,
      axisLine: { lineStyle: { color: '#e6eaee' } },
      axisLabel: { color: '#7b8794' }
    },
    yAxis: [
      { type: 'value', name: '体重(kg)', position: 'left', axisLine: { lineStyle: { color: '#e6eaee' } }, axisLabel: { color: '#7b8794' }, splitLine: { lineStyle: { color: '#eef1f4' } } },
      { type: 'value', name: '体脂率(%)', position: 'right', axisLine: { lineStyle: { color: '#e6eaee' } }, axisLabel: { color: '#7b8794' }, splitLine: { show: false } }
    ],
    series: [
      {
        name: '体重(kg)',
        type: 'line',
        smooth: true,
        data: weights,
        itemStyle: { color: '#0e9f8b' },
        lineStyle: { width: 3, color: '#0e9f8b' },
        areaStyle: { color: 'rgba(14,159,139,0.12)' }
      },
      {
        name: '体脂率(%)',
        type: 'line',
        smooth: true,
        yAxisIndex: 1,
        data: fats,
        itemStyle: { color: '#e8a33d' },
        lineStyle: { width: 2, color: '#e8a33d' }
      }
    ]
  }
})

async function loadList() {
  list.value = await listMetricApi(daysAgo(rangeDays.value - 1), today())
}
async function loadLatest() {
  latest.value = await latestMetricApi()
}

async function onSave() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      await saveMetricApi({ ...form })
      ElMessage.success('保存成功')
      await Promise.all([loadLatest(), loadList()])
    } finally {
      saving.value = false
    }
  })
}

function resetForm() {
  form.recordDate = today()
  form.weightKg = 0
  form.bodyFatRate = null
  form.muscleMass = null
  form.visceralFat = null
  form.waistCm = null
  form.note = ''
  formRef.value?.clearValidate()
}

async function onDelete(row: MetricVO) {
  await ElMessageBox.confirm(`确定删除 ${row.recordDate} 的记录吗？`, '提示', { type: 'warning' })
  await deleteMetricApi(row.id!)
  ElMessage.success('已删除')
  await Promise.all([loadLatest(), loadList()])
}

// 消除未使用警告（全量注册让 VChart 能渲染所有组件）
void echarts

onMounted(async () => {
  await Promise.all([loadLatest(), loadList()])
})
</script>

<style scoped lang="scss">
.overview {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
}
.stat {
  flex: 1;
  min-width: 120px;
  background: var(--c-bg);
  border: 1px solid var(--c-border-soft);
  border-radius: var(--r-md);
  padding: 16px;
  text-align: center;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.stat:hover {
  transform: translateY(-2px);
  box-shadow: var(--s-hover);
}
.stat .label {
  font-size: 13px;
  color: var(--c-text-sub);
}
.stat .value {
  font-size: 28px;
  font-weight: 600;
  color: var(--c-text);
  margin: 6px 0;
}
.stat .value.small {
  font-size: 16px;
}
.stat .unit {
  font-size: 14px;
  color: var(--c-text-sub);
  font-weight: 400;
}
.stat .delta {
  font-size: 13px;
}
.stat .delta.up {
  color: var(--c-danger);
}
.stat .delta.down {
  color: var(--c-success);
}
.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  flex-wrap: wrap;
  gap: 10px;
}
.tip {
  font-size: 12px;
  color: var(--c-text-muted);
}
.bmi-tag {
  margin-left: 6px;
}
</style>
