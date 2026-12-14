<template>
  <div class="page-container">
    <!-- 能量天平 -->
    <div class="card-section">
      <div class="head-row">
        <h3 class="section-title" style="margin:0">今日能量天平</h3>
        <el-date-picker v-model="date" type="date" value-format="YYYY-MM-DD" class="date-picker" @change="loadAll" />
      </div>
      <div class="balance-grid" v-if="balance">
        <div class="b-item"><div class="b-lbl">饮食摄入</div><div class="b-val num">{{ balance.intakeCalories }}<span>kcal</span></div></div>
        <div class="b-item"><div class="b-lbl">运动消耗</div><div class="b-val green num">-{{ balance.burnedCalories }}<span>kcal</span></div></div>
        <div class="b-item"><div class="b-lbl">净摄入</div><div class="b-val num">{{ balance.netCalories }}<span>kcal</span></div></div>
        <div class="b-item">
          <div class="b-lbl">目标剩余</div>
          <div class="b-val num" :class="remainingClass">{{ balance.remaining ?? '--' }}<span>kcal</span></div>
        </div>
      </div>
      <el-progress
        v-if="balance && balance.targetCalories"
        :percentage="balancePercent"
        :color="balanceColor"
        :stroke-width="14"
        class="balance-progress"
      />
      <p v-if="balance && balance.targetCalories" class="balance-tip">
        目标 {{ balance.targetCalories }} kcal · {{ balance.remaining != null && balance.remaining >= 0 ? '还可以摄入' : '已超出目标' }}
      </p>
    </div>

    <el-row :gutter="16">
      <!-- 添加运动 -->
      <el-col :xs="24" :md="10">
        <div class="card-section">
          <h3 class="section-title">记录运动</h3>
          <el-form label-width="80px">
            <el-form-item label="分类">
              <el-radio-group v-model="category" size="small">
                <el-radio-button value="">全部</el-radio-button>
                <el-radio-button v-for="c in categories" :key="c" :value="c">{{ c }}</el-radio-button>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="运动">
              <el-select v-model="form.exerciseTypeId" filterable placeholder="选择运动" style="width: 100%">
                <el-option
                  v-for="t in filteredTypes"
                  :key="t.id"
                  :label="`${t.name}（MET ${t.met}）`"
                  :value="t.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="时长">
              <el-input-number v-model="form.durationMin" :min="1" :max="600" style="width: 140px" />
              <span class="unit">分钟</span>
              <span class="estimate" v-if="estimateKcal > 0">约消耗 {{ estimateKcal }} kcal</span>
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model="form.note" maxlength="50" show-word-limit placeholder="选填" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="adding" @click="onAdd">添加</el-button>
            </el-form-item>
          </el-form>
          <p class="hint">消耗按 MET × 体重 × 时长计算，体重取你最近一次记录。</p>
        </div>
      </el-col>

      <!-- 当日记录 -->
      <el-col :xs="24" :md="14">
        <div class="card-section">
          <h3 class="section-title">当日运动（共 {{ records.length }} 条）</h3>
          <el-empty v-if="!records.length" :image-size="60" description="今天还没运动，动起来吧" />
          <div v-else class="rec-list">
            <div v-for="r in records" :key="r.id" class="rec-item">
              <div class="rec-main">
                <span class="rec-name">{{ r.exerciseTypeName }}</span>
                <span class="rec-meta">{{ r.durationMin }} 分钟</span>
                <span v-if="r.note" class="rec-note">{{ r.note }}</span>
              </div>
              <div class="rec-right">
                <span class="rec-kcal num">{{ r.caloriesBurned }} kcal</span>
                <el-button type="danger" link @click="onDelete(r.id!)">删除</el-button>
              </div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getExerciseTypesApi,
  getExerciseRecordsApi,
  addExerciseRecordApi,
  deleteExerciseRecordApi,
  getEnergyBalanceApi
} from '@/api/exercise'
import type { ExerciseType, ExerciseRecordVO, EnergyBalanceVO } from '@/types'

const today = new Date().toISOString().slice(0, 10)
const date = ref(today)
const types = ref<ExerciseType[]>([])
const records = ref<ExerciseRecordVO[]>([])
const balance = ref<EnergyBalanceVO | null>(null)
const adding = ref(false)
const category = ref('')

const form = reactive<{ exerciseTypeId: number | null; durationMin: number; note: string }>({
  exerciseTypeId: null,
  durationMin: 30,
  note: ''
})

const categories = computed(() => Array.from(new Set(types.value.map((t) => t.category))))
const filteredTypes = computed(() =>
  category.value ? types.value.filter((t) => t.category === category.value) : types.value
)
const selectedType = computed(() => types.value.find((t) => t.id === form.exerciseTypeId))
// 简单按 60kg 估算一下，给个参考值，准确的以后端为准
const estimateKcal = computed(() =>
  selectedType.value && form.durationMin > 0
    ? Math.round(selectedType.value.met * form.durationMin)
    : 0
)

const remainingClass = computed(() => {
  if (balance.value?.remaining == null) return ''
  return balance.value.remaining >= 0 ? 'green' : 'red'
})
const balancePercent = computed(() => {
  if (!balance.value?.targetCalories) return 0
  const p = Math.min(100, Math.round((balance.value.netCalories / balance.value.targetCalories) * 100))
  return p
})
const balanceColor = computed(() => {
  if (balancePercent.value >= 100) return '#e0584b'
  if (balancePercent.value >= 80) return '#e8a33d'
  return '#2ead6a'
})

async function loadAll() {
  try {
    const [t, r, b] = await Promise.all([
      getExerciseTypesApi(),
      getExerciseRecordsApi(date.value),
      getEnergyBalanceApi(date.value)
    ])
    types.value = t
    records.value = r
    balance.value = b
  } catch (e) {
    // 拦截器会提示
  }
}

async function onAdd() {
  if (!form.exerciseTypeId) {
    ElMessage.warning('请选择运动')
    return
  }
  if (!form.durationMin || form.durationMin <= 0) {
    ElMessage.warning('请填写时长')
    return
  }
  adding.value = true
  try {
    await addExerciseRecordApi({
      exerciseTypeId: form.exerciseTypeId,
      durationMin: form.durationMin,
      note: form.note || undefined,
      recordDate: date.value
    })
    ElMessage.success('已记录')
    form.note = ''
    await loadAll()
  } finally {
    adding.value = false
  }
}

async function onDelete(id: number) {
  try {
    await ElMessageBox.confirm('确定删除这条运动记录？', '提示', { type: 'warning' })
  } catch {
    return
  }
  await deleteExerciseRecordApi(id)
  ElMessage.success('已删除')
  await loadAll()
}

onMounted(loadAll)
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
.date-picker {
  width: 160px;
}
.unit {
  margin-left: 8px;
  color: var(--c-text-muted);
}
.estimate {
  margin-left: 12px;
  color: var(--c-success);
  font-size: 13px;
}
.hint {
  font-size: 12px;
  color: var(--c-text-muted);
  margin: 0;
}
.balance-grid {
  display: flex;
  gap: 12px;
  margin: 10px 0;
  flex-wrap: wrap;
}
.b-item {
  flex: 1;
  min-width: 110px;
  background: var(--c-bg);
  border: 1px solid var(--c-border-soft);
  border-radius: var(--r-md);
  padding: 16px;
  text-align: center;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.b-item:hover {
  transform: translateY(-2px);
  box-shadow: var(--s-hover);
}
.b-lbl {
  font-size: 12px;
  color: var(--c-text-sub);
}
.b-val {
  font-size: 22px;
  font-weight: 600;
  margin-top: 6px;
  color: var(--c-text);
}
.b-val span {
  font-size: 12px;
  color: var(--c-text-muted);
  margin-left: 3px;
  font-weight: normal;
}
.b-val.green {
  color: var(--c-success);
}
.b-val.red {
  color: var(--c-danger);
}
.balance-progress {
  margin-top: 12px;
}
.balance-tip {
  font-size: 12px;
  color: var(--c-text-sub);
  margin: 6px 0 0;
  text-align: center;
}
.rec-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.rec-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 14px;
  background: var(--c-bg);
  border: 1px solid var(--c-border-soft);
  border-radius: var(--r-md);
  transition: background 0.2s ease;
}
.rec-item:hover {
  background: var(--c-primary-soft);
}
.rec-main {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}
.rec-name {
  font-weight: 600;
  color: var(--c-text);
}
.rec-meta {
  color: var(--c-text-sub);
  font-size: 13px;
}
.rec-note {
  color: var(--c-text-muted);
  font-size: 12px;
}
.rec-right {
  display: flex;
  align-items: center;
  gap: 10px;
}
.rec-kcal {
  color: var(--c-success);
  font-weight: 600;
}
</style>
