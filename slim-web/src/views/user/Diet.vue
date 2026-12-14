<template>
  <div class="page-container">
    <!-- 顶部：日期 + 当日汇总 -->
    <div class="card-section">
      <div class="top-bar">
        <el-date-picker v-model="date" type="date" value-format="YYYY-MM-DD" @change="loadAll" />
        <div class="summary">
          <div class="sum-item"><span class="num">{{ summary.calories }}</span><span class="lbl">热量(kcal)</span></div>
          <div class="sum-item"><span class="num">{{ summary.protein }}</span><span class="lbl">蛋白(g)</span></div>
          <div class="sum-item"><span class="num">{{ summary.fat }}</span><span class="lbl">脂肪(g)</span></div>
          <div class="sum-item"><span class="num">{{ summary.carb }}</span><span class="lbl">碳水(g)</span></div>
        </div>
      </div>
    </div>

    <!-- 今日饮食建议 -->
    <div class="card-section" v-if="suggestions.length">
      <div class="sug-head">
        <h3 class="section-title" style="margin:0">今日饮食建议</h3>
        <el-button size="small" text @click="loadSuggestion(true)">刷新建议</el-button>
      </div>
      <div class="sug-list">
        <el-alert
          v-for="(s, i) in suggestions"
          :key="i"
          :title="s.title"
          :type="alertType(s.type)"
          :closable="false"
          show-icon
          class="sug-alert"
        >
          <template #default>
            <div>{{ s.detail }}</div>
            <div v-if="s.foods && s.foods.length" class="sug-foods">
              <el-tag v-for="f in s.foods" :key="f.id" size="small" effect="plain" class="food-tag">{{ f.name }}</el-tag>
            </div>
          </template>
        </el-alert>
      </div>
    </div>

    <!-- 四餐 -->
    <el-row :gutter="12">
      <el-col :xs="24" :sm="12" v-for="meal in mealViews" :key="meal.key">
        <div class="card-section meal-card">
          <div class="meal-head">
            <span class="meal-title">{{ meal.label }}</span>
            <span class="meal-cal num">{{ mealCal(meal.key) }} kcal</span>
          </div>
          <el-empty v-if="!meal.record.items.length" :image-size="60" description="还没记录" />
          <div v-else class="food-list">
            <div class="food-row" v-for="item in meal.record.items" :key="item.id">
              <div class="food-info">
                <div class="food-name">{{ item.foodName }}</div>
                <div class="food-sub">{{ item.quantityG }}g · {{ item.calories }} kcal</div>
              </div>
              <el-button type="danger" link size="small" @click="removeItem(meal.key, item.id!)">删除</el-button>
            </div>
          </div>
          <div class="meal-actions">
            <el-button type="primary" plain size="small" @click="openAddFood(meal.key)">添加食物</el-button>
            <el-button v-if="meal.record.items.length" link size="small" type="info" @click="clearMeal(meal)">清空</el-button>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 添加食物对话框 -->
    <el-dialog v-model="dialogVisible" title="添加食物" width="640px">
      <div class="search-bar">
        <el-input v-model="searchKeyword" placeholder="搜索食物名称或拼音" clearable @keyup.enter="doSearch" class="search-input" />
        <el-select v-model="selectedCategory" placeholder="全部分类" clearable class="category-select" @change="doSearch">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-button type="primary" @click="doSearch">搜索</el-button>
      </div>
      <div class="common-tags" v-if="commonFoods.length">
        <span class="tag-label">常吃：</span>
        <el-tag v-for="f in commonFoods" :key="f.id" class="food-tag" effect="plain" @click="addFood(f)">{{ f.name }}</el-tag>
      </div>
      <el-table :data="foodList" size="small" max-height="360" class="food-table">
        <el-table-column prop="name" label="食物" width="140" />
        <el-table-column label="热量" width="90">
          <template #default="{ row }">{{ row.calories }} kcal</template>
        </el-table-column>
        <el-table-column label="参考量" width="110">
          <template #default="{ row }">{{ row.unitDesc }} ({{ row.unitGrams }}g)</template>
        </el-table-column>
        <el-table-column prop="namePinyin" label="拼音" show-overflow-tooltip />
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="addFood(row)">添加</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getFoodCategoriesApi, getCommonFoodApi, searchFoodApi } from '@/api/food'
import { getDietApi, getDietSummaryApi, saveDietApi, deleteDietApi } from '@/api/diet'
import { getSuggestionApi, regenerateSuggestionApi } from '@/api/suggestion'
import type { DietRecord, DietRecordItem, DietSummaryVO, FoodCategory, FoodItem, SuggestionItem } from '@/types'

const MEALS = [
  { key: 'breakfast', label: '早餐' },
  { key: 'lunch', label: '午餐' },
  { key: 'dinner', label: '晚餐' },
  { key: 'snack', label: '加餐' }
]

const today = () => {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

const date = ref(today())
const records = ref<DietRecord[]>([])
const summary = reactive<DietSummaryVO>({ calories: 0, protein: 0, fat: 0, carb: 0, fiber: 0, sodium: 0, meals: [] })

const dialogVisible = ref(false)
const currentMeal = ref('')
const searchKeyword = ref('')
const selectedCategory = ref<number | undefined>(undefined)
const foodList = ref<FoodItem[]>([])
const commonFoods = ref<FoodItem[]>([])
const categories = ref<FoodCategory[]>([])
const suggestions = ref<SuggestionItem[]>([])

/** 把当天缺的餐次补上空记录，方便统一渲染 */
const mealViews = computed(() => {
  return MEALS.map((m) => {
    const found = records.value.find((r) => r.mealType === m.key)
    return { key: m.key, label: m.label, record: found ?? { recordDate: date.value, mealType: m.key, items: [] } }
  })
})

function mealCal(key: string): number {
  const r = records.value.find((x) => x.mealType === key)
  if (!r) return 0
  return r.items.reduce((s, it) => s + Number(it.calories || 0), 0)
}

async function loadDiet() {
  const list = await getDietApi(date.value)
  records.value = list
}
async function loadSummary() {
  const s = await getDietSummaryApi(date.value)
  Object.assign(summary, s)
}
async function loadAll(forceSug = false) {
  await Promise.all([loadDiet(), loadSummary()])
  await loadSuggestion(forceSug)
}

async function loadSuggestion(force: boolean) {
  try {
    suggestions.value = force ? await regenerateSuggestionApi() : await getSuggestionApi(date.value)
  } catch {
    suggestions.value = []
  }
}

function alertType(t: string): 'success' | 'info' | 'warning' | 'error' {
  if (t === 'good') return 'success'
  if (t === 'warn') return 'warning'
  return 'info'
}

async function openAddFood(meal: string) {
  currentMeal.value = meal
  dialogVisible.value = true
  searchKeyword.value = ''
  selectedCategory.value = undefined
  if (!categories.value.length) categories.value = await getFoodCategoriesApi()
  if (!commonFoods.value.length) commonFoods.value = await getCommonFoodApi()
  foodList.value = commonFoods.value
}

async function doSearch() {
  const res = await searchFoodApi(searchKeyword.value, selectedCategory.value)
  foodList.value = res.records
}

/** 添加一个食物到当前餐：弹框输入克数，然后整餐覆盖保存 */
async function addFood(food: FoodItem) {
  const defaultG = food.unitGrams && food.unitGrams > 0 ? String(food.unitGrams) : '100'
  try {
    const { value } = await ElMessageBox.prompt(`输入「${food.name}」的摄入量（克）`, '添加食物', {
      inputValue: defaultG,
      inputPattern: /^\d+(\.\d+)?$/,
      inputErrorMessage: '请输入正数',
      confirmButtonText: '加入'
    })
    const qty = Number(value)
    const view = mealViews.value.find((m) => m.key === currentMeal.value)!
    const items: { foodItemId: number; quantityG: number; unit?: string }[] = view.record.items.map((it) => ({
      foodItemId: it.foodItemId!,
      quantityG: Number(it.quantityG),
      unit: it.unit
    }))
    items.push({ foodItemId: food.id, quantityG: qty, unit: food.unitDesc || undefined })
    await saveDietApi({ recordDate: date.value, mealType: currentMeal.value, items })
    ElMessage.success('已添加')
    await loadAll(true)
  } catch {
    // 用户取消
  }
}

/** 从当前餐移除一条，整餐覆盖保存 */
async function removeItem(mealKey: string, itemId: number) {
  const r = records.value.find((x) => x.mealType === mealKey)
  if (!r) return
  const left = r.items.filter((it) => it.id !== itemId)
  if (left.length) {
    const items = left.map((it) => ({ foodItemId: it.foodItemId!, quantityG: Number(it.quantityG), unit: it.unit }))
    await saveDietApi({ recordDate: date.value, mealType: mealKey, items })
  } else {
    // 删空了，直接删整餐
    await deleteDietApi(r.id!)
  }
  ElMessage.success('已删除')
  await loadAll(true)
}

async function clearMeal(meal: { key: string; record: DietRecord }) {
  await ElMessageBox.confirm(`确定清空${MEALS.find((m) => m.key === meal.key)?.label}吗？`, '提示', { type: 'warning' })
  if (meal.record.id) {
    await deleteDietApi(meal.record.id)
  }
  await loadAll(true)
}

onMounted(loadAll)
</script>

<style scoped lang="scss">
.top-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 16px;
}
.summary {
  display: flex;
  gap: 28px;
  flex-wrap: wrap;
}
.sum-item {
  display: flex;
  flex-direction: column;
  text-align: center;
}
.sum-item .num {
  font-size: 26px;
  font-weight: 600;
  color: var(--c-primary);
}
.sum-item .lbl {
  font-size: 12px;
  color: var(--c-text-sub);
  margin-top: 2px;
}
.meal-card {
  min-height: 180px;
}
.meal-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}
.meal-title {
  font-size: 17px;
  font-weight: 600;
  color: var(--c-text);
}
.meal-cal {
  color: var(--c-warning);
  font-weight: 600;
}
.food-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.food-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  background: var(--c-bg);
  border: 1px solid var(--c-border-soft);
  border-radius: var(--r-md);
  transition: background 0.2s ease;
}
.food-row:hover {
  background: var(--c-primary-soft);
}
.food-name {
  font-size: 15px;
  color: var(--c-text);
}
.food-sub {
  font-size: 12px;
  color: var(--c-text-sub);
}
.meal-actions {
  margin-top: 12px;
  display: flex;
  gap: 8px;
}
.search-bar {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}
.search-input {
  width: 240px;
}
.category-select {
  width: 140px;
}
.common-tags {
  margin-top: 12px;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 6px;
}
.tag-label {
  font-size: 13px;
  color: var(--c-text-sub);
}
.food-tag {
  cursor: pointer;
}
.food-table {
  margin-top: 10px;
}
.sug-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}
.sug-list {
  display: flex;
  flex-direction: column;
}
.sug-alert {
  margin-bottom: 8px;
  border-radius: var(--r-md);
}
.sug-foods {
  margin-top: 6px;
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}
</style>
