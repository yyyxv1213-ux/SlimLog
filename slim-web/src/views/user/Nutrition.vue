<template>
  <div class="page-container">
    <div v-if="loadError" class="card-section guide">
      <el-result icon="info" title="还不能生成营养目标" sub-title="请先到「个人中心」完善性别、生日、身高、活动水平，再回来自动计算。">
        <template #extra>
          <el-button type="primary" @click="$router.push('/user/profile')">去完善信息</el-button>
        </template>
      </el-result>
    </div>

    <template v-else-if="target">
      <div class="card-section">
        <div class="target-head">
          <div>
            <div class="lbl">今日热量目标</div>
            <div class="cal num">{{ target.calories }} <span class="unit">kcal</span></div>
            <div class="meta">生效日期：{{ target.effectiveDate }} · 来源：{{ target.source === 'calc' ? '自动计算' : '手动' }}</div>
          </div>
          <el-button type="primary" :loading="loading" @click="onRegenerate">重新计算</el-button>
        </div>
        <el-row :gutter="16" class="macro-row">
          <el-col :xs="24" :sm="8">
            <div class="macro-card protein">
              <div class="m-name">蛋白质</div>
              <div class="m-val num">{{ target.protein }} <span>g</span></div>
              <div class="m-sub">{{ target.protein * 4 }} kcal</div>
            </div>
          </el-col>
          <el-col :xs="24" :sm="8">
            <div class="macro-card fat">
              <div class="m-name">脂肪</div>
              <div class="m-val num">{{ target.fat }} <span>g</span></div>
              <div class="m-sub">{{ target.fat * 9 }} kcal</div>
            </div>
          </el-col>
          <el-col :xs="24" :sm="8">
            <div class="macro-card carb">
              <div class="m-name">碳水化合物</div>
              <div class="m-val num">{{ target.carb }} <span>g</span></div>
              <div class="m-sub">{{ target.carb * 4 }} kcal</div>
            </div>
          </el-col>
        </el-row>
      </div>

      <el-row :gutter="16">
        <el-col :xs="24" :md="14">
          <div class="card-section">
            <h3 class="section-title">宏量营养素占比</h3>
            <VChart :option="pieOption" autoresize style="height: 320px; width: 100%" />
          </div>
        </el-col>
        <el-col :xs="24" :md="10">
          <div class="card-section">
            <h3 class="section-title">其他目标</h3>
            <ul class="other-list">
              <li><span>膳食纤维</span><b class="num">{{ target.fiber }} g</b></li>
              <li><span>钠（盐）</span><b class="num">{{ target.sodium }} mg</b></li>
              <li><span>每日饮水</span><b class="num">{{ target.waterMl }} ml</b></li>
            </ul>
            <div class="explain">
              <p>· 热量基于 Mifflin-St Jeor 公式算出基础代谢，再乘活动系数得到每日消耗。</p>
              <p>· 减重目标默认每天少 500 kcal，但不会低于基础代谢，避免掉肌肉。</p>
              <p>· 蛋白质按目标强度 1.6~2.2 g/kg 体重供给，脂肪 0.9 g/kg，剩下给碳水。</p>
            </div>
          </div>
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import VChart from 'vue-echarts'
import { getNutritionTargetApi, regenerateNutritionApi } from '@/api/nutrition'
import type { NutritionTarget } from '@/types'

const target = ref<NutritionTarget | null>(null)
const loading = ref(false)
const loadError = ref(false)

void echarts

async function load() {
  loadError.value = false
  loading.value = true
  try {
    target.value = await getNutritionTargetApi()
  } catch {
    loadError.value = true
  } finally {
    loading.value = false
  }
}

async function onRegenerate() {
  loading.value = true
  try {
    target.value = await regenerateNutritionApi()
    ElMessage.success('已按最新数据重新计算')
  } catch {
    loadError.value = true
  } finally {
    loading.value = false
  }
}

const pieOption = computed(() => {
  const t = target.value
  if (!t) return {}
  return {
    tooltip: { trigger: 'item', formatter: '{b}: {c} kcal ({d}%)' },
    legend: { bottom: 0 },
    color: ['#0e9f8b', '#e8a33d', '#3b82f6'],
    series: [{
      type: 'pie',
      radius: ['45%', '72%'],
      avoidLabelOverlap: false,
      label: { formatter: '{b}\n{d}%' },
      data: [
        { name: '蛋白质', value: t.protein * 4 },
        { name: '脂肪', value: t.fat * 9 },
        { name: '碳水化合物', value: t.carb * 4 }
      ]
    }]
  }
})

onMounted(load)
</script>

<style scoped lang="scss">
.target-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 12px;
}
.target-head .lbl {
  font-size: 14px;
  color: var(--c-text-sub);
}
.target-head .cal {
  font-size: 42px;
  font-weight: 700;
  color: var(--c-primary);
  line-height: 1.2;
}
.target-head .cal .unit {
  font-size: 18px;
  font-weight: 400;
  color: var(--c-text-sub);
}
.target-head .meta {
  font-size: 12px;
  color: var(--c-text-muted);
  margin-top: 4px;
}
.macro-row {
  margin-top: 8px;
}
.macro-card {
  border-radius: var(--r-lg);
  padding: 20px;
  color: #fff;
  box-shadow: var(--s-card);
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}
.macro-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--s-hover);
}
.macro-card.protein {
  background: linear-gradient(135deg, #0e9f8b 0%, #0b6e60 100%);
}
.macro-card.fat {
  background: linear-gradient(135deg, #e8a33d 0%, #c9852a 100%);
}
.macro-card.carb {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
}
.macro-card .m-name {
  font-size: 14px;
  opacity: 0.9;
}
.macro-card .m-val {
  font-size: 32px;
  font-weight: 600;
  margin: 6px 0;
}
.macro-card .m-val span {
  font-size: 14px;
  font-weight: 400;
  opacity: 0.85;
}
.macro-card .m-sub {
  font-size: 12px;
  opacity: 0.85;
}
.other-list {
  list-style: none;
  padding: 0;
  margin: 0 0 16px;
}
.other-list li {
  display: flex;
  justify-content: space-between;
  padding: 12px 0;
  border-bottom: 1px dashed var(--c-border);
  font-size: 15px;
  color: var(--c-text-sub);
}
.other-list b {
  color: var(--c-text);
}
.explain {
  font-size: 12px;
  color: var(--c-text-sub);
  line-height: 1.9;
  background: var(--c-bg);
  border-radius: var(--r-md);
  padding: 12px 14px;
}
.explain p {
  margin: 0;
}
.guide {
  text-align: center;
}
</style>
