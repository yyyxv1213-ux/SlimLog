<template>
  <div class="page-container">
    <div class="card-section">
      <div class="head-row">
        <h3 class="section-title" style="margin:0">食物库管理</h3>
        <div class="search-bar">
          <el-select v-model="query.categoryId" placeholder="全部分类" clearable class="category-select" @change="load">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
          <el-input v-model="query.keyword" placeholder="搜索食物名/拼音" clearable class="keyword-input" @keyup.enter="load" />
          <el-button type="primary" @click="load">搜索</el-button>
          <el-button type="success" @click="onAdd">新增食物</el-button>
        </div>
      </div>

      <el-table :data="list" v-loading="loading" class="data-table">
        <el-table-column prop="name" label="名称" min-width="140" />
        <el-table-column label="分类" width="110">
          <template #default="{ row }">{{ catName(row.categoryId) }}</template>
        </el-table-column>
        <el-table-column prop="calories" label="热量" width="80" />
        <el-table-column prop="protein" label="蛋白" width="80" />
        <el-table-column prop="fat" label="脂肪" width="80" />
        <el-table-column prop="carb" label="碳水" width="80" />
        <el-table-column label="常见" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.isCommon" type="success" size="small" effect="light">常见</el-tag>
            <span v-else class="muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="onEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :current-page="query.page"
          :page-size="query.size"
          @current-change="(p: number) => { query.page = p; load() }"
        />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑食物' : '新增食物'" width="560px">
      <el-form :model="form" label-width="90px">
        <el-row :gutter="12">
          <el-col :xs="24" :sm="12"><el-form-item label="名称"><el-input v-model="form.name" /></el-form-item></el-col>
          <el-col :xs="24" :sm="12"><el-form-item label="拼音"><el-input v-model="form.namePinyin" placeholder="选填" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :xs="24" :sm="12">
            <el-form-item label="分类">
              <el-select v-model="form.categoryId" style="width: 100%">
                <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12"><el-form-item label="热量"><el-input-number v-model="form.calories" :min="0" :precision="1" style="width:100%" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :xs="24" :sm="8"><el-form-item label="蛋白"><el-input-number v-model="form.protein" :min="0" :precision="1" style="width:100%" /></el-form-item></el-col>
          <el-col :xs="24" :sm="8"><el-form-item label="脂肪"><el-input-number v-model="form.fat" :min="0" :precision="1" style="width:100%" /></el-form-item></el-col>
          <el-col :xs="24" :sm="8"><el-form-item label="碳水"><el-input-number v-model="form.carb" :min="0" :precision="1" style="width:100%" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :xs="24" :sm="8"><el-form-item label="膳食纤维"><el-input-number v-model="form.fiber" :min="0" :precision="1" style="width:100%" /></el-form-item></el-col>
          <el-col :xs="24" :sm="8"><el-form-item label="钠(mg)"><el-input-number v-model="form.sodium" :min="0" :precision="1" style="width:100%" /></el-form-item></el-col>
          <el-col :xs="24" :sm="8"><el-form-item label="可食部%"><el-input-number v-model="form.edibleRatio" :min="0" :max="100" :precision="0" style="width:100%" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :xs="24" :sm="10"><el-form-item label="单位描述"><el-input v-model="form.unitDesc" placeholder="如 1碗" /></el-form-item></el-col>
          <el-col :xs="24" :sm="8"><el-form-item label="单位克数"><el-input-number v-model="form.unitGrams" :min="1" :precision="0" style="width:100%" /></el-form-item></el-col>
          <el-col :xs="24" :sm="6"><el-form-item label="设为常见"><el-switch v-model="form.isCommon" :active-value="1" :inactive-value="0" /></el-form-item></el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="onSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getFoodCategoriesApi } from '@/api/food'
import {
  getAdminFoodsApi,
  createFoodApi,
  updateFoodApi,
  deleteFoodApi
} from '@/api/admin'
import type { FoodItem, FoodCategory } from '@/types'

const categories = ref<FoodCategory[]>([])
const list = ref<FoodItem[]>([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 10, keyword: '', categoryId: undefined as number | undefined })

const dialogVisible = ref(false)
const saving = ref(false)
const editingId = ref<number | null>(null)
const form = reactive<Partial<FoodItem>>({})

function catName(id: number) {
  return categories.value.find((c) => c.id === id)?.name || '-'
}

async function load() {
  loading.value = true
  try {
    const res = await getAdminFoodsApi(query.page, query.size, query.keyword, query.categoryId)
    list.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function resetForm() {
  Object.assign(form, {
    name: '',
    namePinyin: '',
    categoryId: categories.value[0]?.id,
    calories: 0,
    protein: 0,
    fat: 0,
    carb: 0,
    fiber: 0,
    sodium: 0,
    edibleRatio: 100,
    unitDesc: '',
    unitGrams: 100,
    isCommon: 0
  })
}

function onAdd() {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

function onEdit(row: FoodItem) {
  editingId.value = row.id
  Object.assign(form, row)
  dialogVisible.value = true
}

async function onSave() {
  if (!form.name) {
    ElMessage.warning('请填写食物名称')
    return
  }
  saving.value = true
  try {
    if (editingId.value) {
      await updateFoodApi(editingId.value, form)
      ElMessage.success('已更新')
    } else {
      await createFoodApi(form)
      ElMessage.success('已新增')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function onDelete(row: FoodItem) {
  try {
    await ElMessageBox.confirm(`确定删除「${row.name}」吗？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  await deleteFoodApi(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => {
  categories.value = await getFoodCategoriesApi()
  load()
})
</script>

<style scoped lang="scss">
.head-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 12px;
}
.search-bar {
  display: flex;
  gap: 8px;
  align-items: center;
  flex-wrap: wrap;
}
.category-select {
  width: 140px;
}
.keyword-input {
  width: 220px;
}
.data-table {
  margin-top: 4px;
}
.muted {
  color: var(--c-text-muted);
}
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
