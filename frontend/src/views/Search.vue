<template>
  <div class="qh-page search-page">
    <div class="qh-container">
      <div class="search-head">
        <div>
          <span class="page-eyebrow">EXPLORE CAMPUS</span>
          <h1>{{ keyword ? `“${keyword}” 的搜索结果` : '逛逛校园闲置' }}</h1>
          <p>慢慢看，比较成色和价格，找到真正需要的那一件。</p>
        </div>
        <div class="head-search">
          <el-input v-model="form.keyword" placeholder="搜索标题、描述或拼音首字母" clearable @keyup.enter="submitFilters">
            <template #prefix><el-icon><Search /></el-icon></template>
            <template #append><el-button @click="submitFilters">搜索</el-button></template>
          </el-input>
        </div>
      </div>

      <div class="search-layout">
        <aside class="filter-panel qh-panel">
          <div class="filter-title">
            <span>筛选条件</span>
            <button v-if="hasFilter" @click="resetFilters">清空</button>
          </div>

          <div class="filter-group">
            <h4>分类</h4>
            <div class="filter-options">
              <button :class="{ active: !form.categoryId }" @click="chooseCategory('')">全部</button>
              <button
                v-for="cat in categories"
                :key="cat.id"
                :class="{ active: String(form.categoryId) === String(cat.id) }"
                @click="chooseCategory(cat.id)"
              >{{ cat.name }}</button>
            </div>
          </div>

          <div class="filter-group">
            <h4>价格区间</h4>
            <div class="filter-options">
              <button
                v-for="item in priceRanges"
                :key="item.label"
                :class="{ active: form.minPrice === item.min && form.maxPrice === item.max }"
                @click="choosePrice(item)"
              >{{ item.label }}</button>
            </div>
            <div class="price-input">
              <el-input v-model="form.minPrice" placeholder="最低价" />
              <span>—</span>
              <el-input v-model="form.maxPrice" placeholder="最高价" />
            </div>
          </div>

          <div class="filter-group">
            <h4>成色</h4>
            <div class="filter-options">
              <button :class="{ active: !form.conditionLevel }" @click="form.conditionLevel = ''; submitFilters()">不限</button>
              <button
                v-for="item in conditions"
                :key="item"
                :class="{ active: form.conditionLevel === item }"
                @click="form.conditionLevel = item; submitFilters()"
              >{{ item }}</button>
            </div>
          </div>

          <div class="filter-group">
            <h4>发布时间</h4>
            <div class="filter-options">
              <button :class="{ active: !form.days }" @click="form.days = ''; submitFilters()">不限</button>
              <button
                v-for="item in dayRanges"
                :key="item.value"
                :class="{ active: String(form.days) === String(item.value) }"
                @click="form.days = item.value; submitFilters()"
              >{{ item.label }}</button>
            </div>
          </div>

          <div class="filter-tip">
            <el-icon><InfoFilled /></el-icon>
            <p>搜索支持标题、描述和拼音首字母，例如输入“gdsx”也能找到高数教材。</p>
          </div>
        </aside>

        <section class="result-area">
          <div class="result-toolbar">
            <span class="result-count">共 <strong>{{ total }}</strong> 件闲置</span>
            <div class="sort-tabs">
              <button v-for="item in sortOptions" :key="item.value" :class="{ active: form.sort === item.value }" @click="chooseSort(item.value)">
                {{ item.label }}
              </button>
            </div>
          </div>

          <div v-loading="loading" class="result-grid">
            <ProductCard v-for="item in records" :key="item.id" :product="item" />
          </div>
          <div v-if="!loading && !records.length" class="qh-empty">
            <p class="empty-title">暂时没有找到合适的闲置</p>
            <p>换个关键词，或者去掉一两个筛选条件试试。</p>
            <el-button type="primary" plain @click="resetFilters">重置筛选</el-button>
          </div>
          <el-pagination
            v-if="total > pageSize"
            v-model:current-page="page"
            :page-size="pageSize"
            :total="total"
            layout="prev, pager, next"
            background
            @current-change="changePage"
          />
        </section>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { InfoFilled, Search } from '@element-plus/icons-vue'
import ProductCard from '../components/ProductCard.vue'
import { categoryApi, productApi } from '../api'

const route = useRoute()
const router = useRouter()
const categories = ref([])
const records = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = 12
const loading = ref(false)
const conditions = ['全新', '几乎全新', '轻微使用痕迹', '明显使用痕迹']
const dayRanges = [
  { label: '今天', value: 1 },
  { label: '近 3 天', value: 3 },
  { label: '近 7 天', value: 7 },
  { label: '近 30 天', value: 30 }
]
const sortOptions = [
  { label: '综合排序', value: 'comprehensive' },
  { label: '最新发布', value: 'newest' },
  { label: '价格从低到高', value: 'priceAsc' },
  { label: '价格从高到低', value: 'priceDesc' },
  { label: '最多浏览', value: 'hot' }
]
const priceRanges = [
  { label: '0-50', min: '0', max: '50' },
  { label: '50-100', min: '50', max: '100' },
  { label: '100-300', min: '100', max: '300' },
  { label: '300-1000', min: '300', max: '1000' },
  { label: '1000 以上', min: '1000', max: '' }
]
const form = reactive({
  keyword: '',
  categoryId: '',
  minPrice: '',
  maxPrice: '',
  conditionLevel: '',
  days: '',
  sort: 'comprehensive'
})
const keyword = computed(() => route.query.keyword || '')
const hasFilter = computed(() => Boolean(form.categoryId || form.minPrice || form.maxPrice || form.conditionLevel || form.days || form.keyword || (route.query.sort && route.query.sort !== 'comprehensive')))

function syncFromRoute() {
  form.keyword = route.query.keyword || ''
  form.categoryId = route.query.categoryId || ''
  form.minPrice = route.query.minPrice || ''
  form.maxPrice = route.query.maxPrice || ''
  form.conditionLevel = route.query.conditionLevel || ''
  form.days = route.query.days || ''
  form.sort = route.query.sort || 'comprehensive'
  page.value = Number(route.query.page || 1)
}

async function load() {
  loading.value = true
  try {
    const data = await productApi.list({
      keyword: form.keyword || undefined,
      categoryId: form.categoryId || undefined,
      minPrice: form.minPrice || undefined,
      maxPrice: form.maxPrice || undefined,
      conditionLevel: form.conditionLevel || undefined,
      days: form.days || undefined,
      sort: form.sort,
      page: page.value,
      pageSize
    })
    records.value = data.records
    total.value = data.total
  } catch (e) {
    records.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function buildQuery(extra = {}) {
  const query = {}
  if (form.keyword) query.keyword = form.keyword
  if (form.categoryId) query.categoryId = form.categoryId
  if (form.minPrice) query.minPrice = form.minPrice
  if (form.maxPrice) query.maxPrice = form.maxPrice
  if (form.conditionLevel) query.conditionLevel = form.conditionLevel
  if (form.days) query.days = form.days
  if (form.sort && form.sort !== 'comprehensive') query.sort = form.sort
  return { ...query, ...extra }
}

function submitFilters() {
  router.push({ path: '/search', query: buildQuery({ page: 1 }) })
}

function chooseCategory(id) {
  form.categoryId = id
  submitFilters()
}

function choosePrice(item) {
  form.minPrice = item.min
  form.maxPrice = item.max
  submitFilters()
}

function chooseSort(value) {
  form.sort = value
  submitFilters()
}

function resetFilters() {
  form.keyword = ''
  form.categoryId = ''
  form.minPrice = ''
  form.maxPrice = ''
  form.conditionLevel = ''
  form.days = ''
  form.sort = 'comprehensive'
  router.push('/search')
}

function changePage(value) {
  router.push({ path: '/search', query: buildQuery({ page: value }) })
}

watch(
  () => route.query,
  async () => {
    syncFromRoute()
    await load()
  },
  { immediate: true, deep: true }
)

categoryApi.list().then((data) => { categories.value = data }).catch(() => {})
</script>

<style scoped>
.search-page {
  background: #f8f4ec;
}

.search-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 30px;
  padding: 8px 0 28px;
}

.page-eyebrow {
  color: #a18566;
  font-family: Georgia, serif;
  font-size: 9px;
  letter-spacing: 2px;
}

.search-head h1 {
  margin: 10px 0 9px;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 32px;
  font-weight: 700;
  letter-spacing: 0.5px;
}

.search-head p {
  margin: 0;
  color: #7b857e;
  font-size: 12px;
}

.head-search {
  width: 390px;
}

.head-search :deep(.el-input-group__append) {
  border: 0;
  background: var(--qh-green);
  color: #fff;
}

.head-search :deep(.el-input-group__append .el-button) {
  color: #fff;
}

.search-layout {
  display: grid;
  grid-template-columns: 230px minmax(0, 1fr);
  gap: 26px;
  align-items: start;
}

.filter-panel {
  padding: 20px 18px;
  position: sticky;
  top: 94px;
}

.filter-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 13px;
  border-bottom: 1px solid #eee8dd;
  font-size: 13px;
  font-weight: 600;
}

.filter-title button {
  border: 0;
  background: none;
  color: #a07d5d;
  font-size: 11px;
  cursor: pointer;
}

.filter-group {
  padding-top: 16px;
}

.filter-group h4 {
  margin: 0 0 10px;
  font-size: 12px;
  font-weight: 500;
  color: #4d5a52;
}

.filter-options {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.filter-options button {
  padding: 4px 9px;
  border: 1px solid transparent;
  border-radius: 5px;
  background: #f5f1e8;
  color: #707a73;
  font-size: 11px;
  cursor: pointer;
}

.filter-options button:hover {
  color: var(--qh-green);
}

.filter-options button.active {
  border-color: #b7ccbf;
  background: #e9f1ec;
  color: var(--qh-green-dark);
}

.price-input {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-top: 9px;
}

.price-input span {
  color: #a8afa9;
  font-size: 10px;
}

.price-input :deep(.el-input__wrapper) {
  padding: 1px 7px;
}

.price-input :deep(.el-input__inner) {
  height: 27px;
  font-size: 11px;
}

.filter-tip {
  display: flex;
  gap: 7px;
  margin-top: 20px;
  padding: 10px;
  border-radius: 7px;
  background: #f7f1e5;
  color: #8d806c;
}

.filter-tip .el-icon {
  flex-shrink: 0;
  margin-top: 2px;
  color: #b68c5c;
}

.filter-tip p {
  margin: 0;
  font-size: 10px;
  line-height: 1.7;
}

.result-area {
  min-width: 0;
}

.result-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
  padding: 0 2px;
}

.result-count {
  color: #7b857e;
  font-size: 12px;
}

.result-count strong {
  color: var(--qh-green);
  font-family: Georgia, serif;
  font-size: 19px;
  font-weight: 400;
}

.sort-tabs {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-wrap: wrap;
}

.sort-tabs button {
  padding: 5px 10px;
  border: 0;
  border-radius: 5px;
  background: transparent;
  color: #7b857e;
  font-size: 11px;
  cursor: pointer;
}

.sort-tabs button:hover {
  color: var(--qh-green);
}

.sort-tabs button.active {
  background: #fffdf9;
  color: var(--qh-green);
  box-shadow: 0 2px 8px rgba(40, 55, 45, 0.06);
}

.result-grid {
  min-height: 300px;
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.empty-title {
  margin: 0 0 5px;
  color: #5e6b63;
  font-size: 15px;
}

.qh-empty p {
  margin-bottom: 12px;
}

@media (max-width: 1000px) {
  .result-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .search-layout {
    grid-template-columns: 200px minmax(0, 1fr);
  }

  .head-search {
    width: 320px;
  }
}

@media (max-width: 760px) {
  .search-head {
    display: block;
  }

  .head-search {
    width: 100%;
    margin-top: 16px;
  }

  .search-layout {
    grid-template-columns: 1fr;
  }

  .filter-panel {
    position: static;
  }

  .filter-group {
    padding-top: 12px;
  }

  .result-toolbar {
    display: block;
  }

  .sort-tabs {
    margin-top: 10px;
  }
}
</style>
