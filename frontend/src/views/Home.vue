<template>
  <div class="market-home">
    <section class="qh-container market-entry" aria-labelledby="market-title">
      <div class="market-hero">
        <div class="market-copy">
          <p class="market-kicker"><el-icon><Location /></el-icon> 校内面交</p>
          <h1 id="market-title">校园闲置集市</h1>
          <p>搜教材、电子配件和宿舍用品，先看成色与价格，再约在校内当面交易。</p>
          <form class="market-search" @submit.prevent="goSearch">
            <label for="market-query">搜索商品</label>
            <div class="market-search-row">
              <el-icon><Search /></el-icon>
              <input id="market-query" v-model="keyword" type="search" placeholder="试试「高数教材」或「台灯」" />
              <button type="submit">搜索</button>
            </div>
          </form>
          <div class="market-queries">
            <span>热门搜索</span>
            <button v-for="tag in hotWords" :key="tag" type="button" @click="searchTag(tag)">{{ tag }}</button>
          </div>
        </div>
        <router-link :to="{ path: '/search', query: { keyword: '自行车' } }" class="market-photo">
          <img :src="listingImage('/demo/bike.svg')" width="960" height="640" fetchpriority="high" alt="校园砖墙前停放的绿色通勤自行车" />
          <span class="market-photo-link">看看校园通勤车 <el-icon><ArrowRight /></el-icon></span>
        </router-link>
      </div>

      <nav v-if="categories.length" class="market-category-grid" aria-label="按分类查找闲置">
        <router-link v-for="cat in categories" :key="cat.id" :to="{ path: '/search', query: { categoryId: cat.id } }" class="market-category">
          <span class="market-category-icon"><el-icon><component :is="iconMap[cat.icon] || Goods" /></el-icon></span>
          <span>{{ cat.name }}</span>
        </router-link>
      </nav>
    </section>

    <div class="qh-container market-list">
      <section class="qh-section" aria-labelledby="market-new-title">
        <div class="qh-section-head">
          <div><h2 id="market-new-title" class="qh-section-title">最新上架</h2><p v-if="onSaleTotal" class="qh-section-sub">{{ onSaleTotal }} 件闲置在售</p></div>
          <router-link to="/search?sort=newest" class="qh-link">全部商品 <el-icon><ArrowRight /></el-icon></router-link>
        </div>
        <div v-loading="loading" class="qh-grid"><ProductCard v-for="item in newest" :key="item.id" :product="item" /></div>
        <div v-if="failure" class="qh-empty" role="alert">暂时无法载入商品。<button type="button" class="retry" @click="load">重试</button></div>
        <div v-else-if="!loading && !newest.length" class="qh-empty">还没有上架商品。<router-link to="/publish" class="qh-link">发布一件闲置</router-link></div>
      </section>

      <section v-if="recommend.length || hot.length" class="qh-section market-discovery">
        <div v-if="recommend.length">
          <div class="qh-section-head"><h2 class="qh-section-title">为你推荐</h2></div>
          <div class="qh-grid three"><ProductCard v-for="item in recommend" :key="item.id" :product="item" /></div>
        </div>
        <aside v-if="hot.length" class="market-rank qh-panel" aria-labelledby="market-rank-title">
          <div class="market-rank-head"><h2 id="market-rank-title">校园热度榜</h2><el-icon><TrendCharts /></el-icon></div>
          <router-link v-for="(item, index) in hot" :key="item.id" :to="`/product/${item.id}`" class="market-rank-item">
            <span>{{ index + 1 }}</span>
            <img :src="listingImage(item.cover)" alt="" loading="lazy" />
            <span class="market-rank-copy"><strong>{{ item.title }}</strong><small>{{ item.viewCount }} 次浏览</small></span>
            <b>¥{{ Number(item.price).toLocaleString('zh-CN', { maximumFractionDigits: 2 }) }}</b>
          </router-link>
          <router-link to="/search?sort=hot" class="qh-link market-rank-more">按热度浏览 <el-icon><ArrowRight /></el-icon></router-link>
        </aside>
      </section>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  ArrowRight, Basketball, Bicycle, Goods, HomeFilled, Location, MagicStick,
  Monitor, More, OfficeBuilding, Reading, Search, TrendCharts,
} from '@element-plus/icons-vue'
import ProductCard from '../components/ProductCard.vue'
import { categoryApi, productApi } from '../api'
import { listingImage } from '../utils/listingImage'

const router = useRouter()
const keyword = ref('')
const categories = ref([])
const newest = ref([])
const recommend = ref([])
const hot = ref([])
const loading = ref(false)
const failure = ref(false)
const onSaleTotal = ref(0)
const hotWords = ['高数教材', '台灯', '自行车']
const iconMap = {
  Reading, Monitor, HomeFilled, Basketball, Bicycle, OfficeBuilding, MagicStick, More, Goods,
}

async function load() {
  loading.value = true
  failure.value = false
  const [categoryResult, listingResult, hotResult, recommendResult] = await Promise.allSettled([
    categoryApi.list(),
    productApi.list({ sort: 'newest', page: 1, pageSize: 8 }),
    productApi.hot(5),
    productApi.recommend(6),
  ])
  if (categoryResult.status === 'fulfilled') categories.value = categoryResult.value
  if (listingResult.status === 'fulfilled') {
    newest.value = listingResult.value.records
    onSaleTotal.value = listingResult.value.total
  } else {
    failure.value = true
  }
  if (hotResult.status === 'fulfilled') hot.value = hotResult.value
  if (recommendResult.status === 'fulfilled') recommend.value = recommendResult.value.slice(0, 6)
  loading.value = false
}

function goSearch() {
  const query = keyword.value.trim()
  router.push({ path: '/search', query: query ? { keyword: query } : {} })
}

function searchTag(tag) {
  keyword.value = tag
  goSearch()
}

onMounted(load)
</script>

<style scoped>
.market-home { padding-block: 22px 44px; }
.market-hero { display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, .92fr); min-height: 352px; overflow: hidden; border-radius: 8px; background: #12372d; color: #fff; }
.market-copy { align-self: center; padding: clamp(26px, 4vw, 55px); }
.market-kicker { margin: 0; display: inline-flex; align-items: center; gap: 6px; color: #bcf4d2; font-weight: 700; font-size: 12px; }
.market-copy h1 { font-size: clamp(34px, 5vw, 65px); line-height: 1.14; letter-spacing: -.065em; margin: 8px 0 10px; }
.market-copy > p:not(.market-kicker) { color: #d7eae1; font-size: 14px; line-height: 1.75; margin: 0; max-width: 32em; }
.market-search { margin-top: 23px; display: grid; gap: 6px; }
.market-search label { font-size: 12px; color: #edf8f1; }
.market-search-row { display: grid; grid-template-columns: auto minmax(0, 1fr) auto; align-items: center; gap: 9px; background: #fff; color: #46645a; padding: 4px 4px 4px 12px; border-radius: 5px; }
.market-search input { width: 100%; min-width: 0; border: 0; background: #fff; color: #183229; font-size: 14px; height: 36px; }
.market-search button { border: 0; border-radius: 4px; background: #ccf58f; color: #173522; font-weight: 750; padding: 9px 16px; cursor: pointer; }
.market-queries { margin-top: 13px; display: flex; align-items: center; flex-wrap: wrap; gap: 5px 8px; color: #ccddd3; font-size: 12px; }
.market-queries button { color: #f1fcf7; background: #2b4d42; border: 1px solid #4b6a60; border-radius: 4px; padding: 4px 8px; cursor: pointer; }
.market-queries button:hover { background: #39705d; }
.market-photo { position: relative; display: block; overflow: hidden; min-width: 0; min-height: 100%; background: #769486; }
.market-photo img { position: absolute; inset: 0; display: block; width: 100%; height: 100%; object-fit: cover; object-position: center; }
.market-photo-link { display: flex; position: absolute; bottom: 16px; left: 16px; right: auto; align-items: center; gap: 16px; background: #fcfff6; color: #204335; font-weight: 750; font-size: 13px; padding: 8px 10px; border-radius: 4px; }
.market-photo:hover .market-photo-link { background: #ccf58f; }
.market-category-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(88px, 1fr)); margin-block: 14px 0; border: 1px solid #dbe4dd; border-radius: 7px; background: #fff; }
.market-category { display: grid; justify-items: center; gap: 5px; padding: 10px 6px; font-size: 12px; color: #2a443a; }
.market-category:hover { background: #eef6f0; }
.market-category-icon { display: grid; place-items: center; width: 28px; height: 28px; border-radius: 6px; background: #edf5ed; color: #265f44; font-size: 16px; }
.market-list .qh-section { margin-top: 27px; }
.market-list .qh-section-title { font-family: inherit; letter-spacing: -.02em; }
.market-discovery { display: grid; gap: 13px; grid-template-columns: minmax(0, 1fr) minmax(265px, .36fr); align-items: start; }
.market-rank { border-radius: 7px; background: #fff; }
.market-rank-head { padding: 13px 14px; display: flex; align-items: center; justify-content: space-between; border-bottom: 1px solid #dfe7df; color: #244538; }
.market-rank h2 { font-size: 16px; margin: 0; }
.market-rank-item { display: grid; grid-template-columns: 15px 44px minmax(0, 1fr) auto; gap: 7px; align-items: center; padding: 8px 10px; border-bottom: 1px solid #e8eee8; font-size: 12px; }
.market-rank-item:hover { background: #f0f6f0; }
.market-rank-item img { width: 44px; height: 38px; object-fit: cover; border-radius: 3px; }
.market-rank-item b { color: #2d6749; }
.market-rank-copy { display: grid; gap: 3px; min-width: 0; }
.market-rank-copy strong { text-overflow: ellipsis; white-space: nowrap; overflow: hidden; }
.market-rank-copy small { color: #5a6d62; }
.market-rank-more { display: inline-flex; align-items: center; gap: 5px; padding: 13px; }
.retry { background: none; border: 0; color: #235d49; text-decoration: underline; cursor: pointer; }
.market-home :is(a, button, input):focus-visible { outline: 2px solid #27815b; outline-offset: 2px; }
@media (max-width: 800px) {
  .market-discovery { grid-template-columns: minmax(0, 1fr); }
}
@media (max-width: 640px) {
  .market-hero { grid-template-columns: minmax(0, 1fr); }
  .market-copy { padding: 21px; }
  .market-search { margin-top: 15px; }
  .market-photo { aspect-ratio: 1.75; min-height: unset; }
  .market-category-grid { grid-template-columns: repeat(4, minmax(0, 1fr)); }
  .market-category { padding: 8px 2px; }
}
</style>
