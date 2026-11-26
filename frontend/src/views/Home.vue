<template>
  <div class="home">
    <section class="hero">
      <div class="qh-container hero-grid">
        <div class="hero-copy">
          <div class="eyebrow"><span></span> 青橙校园 · 闲置流转计划</div>
          <h1>把闲置，<br /><em>交给下一位同学。</em></h1>
          <p class="hero-desc">
            教材、数码、宿舍好物，在熟悉的校园里完成一次简单、透明的交易。
            少一点浪费，多一点刚刚好的相遇。
          </p>
          <div class="hero-search">
            <el-input
              v-model="keyword"
              size="large"
              placeholder="今天想找点什么？例如：高数教材、台灯、自行车"
              @keyup.enter="goSearch"
            >
              <template #prefix><el-icon><Search /></el-icon></template>
              <template #append>
                <el-button @click="goSearch">搜一搜</el-button>
              </template>
            </el-input>
          </div>
          <div class="quick-tags">
            <span>大家在找</span>
            <button v-for="tag in hotWords" :key="tag" @click="searchTag(tag)">{{ tag }}</button>
          </div>
          <div class="hero-stats">
            <div><strong>{{ onSaleTotal }}</strong><span>件闲置在售</span></div>
            <div><strong>6</strong><span>位校园同学</span></div>
            <div><strong>当面</strong><span>验货再交易</span></div>
          </div>
        </div>

        <div class="hero-visual">
          <div class="visual-note">今日校园好物</div>
          <div class="photo photo-main">
            <img :src="'/uploads/demo/bike.jpg'" alt="校园自行车" />
            <span class="photo-tag">毕业出 · 可小刀</span>
          </div>
          <div class="photo photo-top">
            <img :src="'/uploads/demo/book-java.jpg'" alt="Java 教材" />
          </div>
          <div class="photo photo-bottom">
            <img :src="'/uploads/demo/lamp.jpg'" alt="宿舍台灯" />
          </div>
          <div class="visual-card">
            <el-icon><Location /></el-icon>
            <div>
              <strong>校内面交</strong>
              <span>图书馆 · 食堂 · 宿舍楼下</span>
            </div>
          </div>
          <div class="visual-stamp">QINGCHENG<br />CAMPUS MARKET</div>
        </div>
      </div>
    </section>

    <main class="qh-container">
      <section class="category-section">
        <div class="category-grid">
          <button
            v-for="cat in categories"
            :key="cat.id"
            class="category-item"
            @click="router.push({ path: '/search', query: { categoryId: cat.id } })"
          >
            <span class="category-icon">
              <el-icon><component :is="iconMap[cat.icon] || Goods" /></el-icon>
            </span>
            <span>{{ cat.name }}</span>
          </button>
        </div>
      </section>

      <section class="qh-section">
        <div class="qh-section-head">
          <div>
            <h2 class="qh-section-title">刚刚上架</h2>
            <p class="qh-section-sub">来自同校同学的最新闲置，先到先得。</p>
          </div>
          <router-link to="/search?sort=newest" class="qh-link">查看全部 <el-icon><ArrowRight /></el-icon></router-link>
        </div>
        <div v-loading="loadingNew" class="qh-grid">
          <ProductCard v-for="item in newest" :key="item.id" :product="item" />
        </div>
        <div v-if="!loadingNew && !newest.length" class="qh-empty">还没有上新的闲置，去发布第一件吧。</div>
      </section>

      <section class="qh-section split-section">
        <div class="new-section">
          <div class="qh-section-head">
            <div>
              <h2 class="qh-section-title">为你推荐</h2>
              <p class="qh-section-sub">根据你最近浏览和收藏的类别挑选。</p>
            </div>
          </div>
          <div class="qh-grid three">
            <ProductCard v-for="item in recommend" :key="item.id" :product="item" />
          </div>
        </div>

        <aside class="rank-panel qh-panel">
          <div class="rank-head">
            <div>
              <span class="rank-kicker">CAMPUS HOT</span>
              <h3>校园热度榜</h3>
            </div>
            <el-icon><TrendCharts /></el-icon>
          </div>
          <div v-for="(item, index) in hot" :key="item.id" class="rank-item" @click="router.push(`/product/${item.id}`)">
            <span class="rank-no" :class="{ top: index < 3 }">{{ String(index + 1).padStart(2, '0') }}</span>
            <img :src="item.cover" :alt="item.title" />
            <div class="rank-info">
              <strong>{{ item.title }}</strong>
              <span>{{ item.viewCount }} 次浏览 · {{ item.favoriteCount }} 人收藏</span>
            </div>
            <span class="rank-price">¥{{ Number(item.price).toFixed(0) }}</span>
          </div>
          <router-link to="/search?sort=hot" class="rank-more">查看完整榜单 <el-icon><ArrowRight /></el-icon></router-link>
        </aside>
      </section>

      <section class="steps-section">
        <div class="steps-copy">
          <span class="eyebrow">HOW IT WORKS</span>
          <h2>三步，完成一次<br />踏实的校园交易</h2>
          <p>不涉及快递和复杂流程，约在熟悉的地点，当面看清商品再决定。</p>
        </div>
        <div class="steps">
          <div class="step">
            <span class="step-num">01</span>
            <h4>发布或找到它</h4>
            <p>如实描述成色与瑕疵，上传清晰图片，让下一位同学少走弯路。</p>
          </div>
          <div class="step">
            <span class="step-num">02</span>
            <h4>线上下单锁定</h4>
            <p>卖家确认接单后商品自动锁定，避免一件物品被重复售出。</p>
          </div>
          <div class="step">
            <span class="step-num">03</span>
            <h4>当面确认，互评留念</h4>
            <p>双方确认交易完成，评价会沉淀为信用分，让靠谱被看见。</p>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  ArrowRight, Basketball, Bicycle, Goods, HomeFilled, Location, MagicStick,
  Monitor, More, OfficeBuilding, Reading, Search, TrendCharts
} from '@element-plus/icons-vue'
import ProductCard from '../components/ProductCard.vue'
import { categoryApi, productApi } from '../api'

const router = useRouter()
const keyword = ref('')
const categories = ref([])
const newest = ref([])
const recommend = ref([])
const hot = ref([])
const loadingNew = ref(false)
const onSaleTotal = ref(0)
const hotWords = ['高数教材', '台灯', '自行车', '降噪耳机']
const iconMap = {
  Reading, Monitor, HomeFilled, Basketball, Bicycle, OfficeBuilding, MagicStick, More, Goods
}

async function load() {
  loadingNew.value = true
  try {
    const [catRes, newRes, hotRes, recRes] = await Promise.all([
      categoryApi.list(),
      productApi.list({ sort: 'newest', page: 1, pageSize: 8 }),
      productApi.hot(5),
      productApi.recommend(6)
    ])
    categories.value = catRes
    newest.value = newRes.records
    onSaleTotal.value = newRes.total
    hot.value = hotRes
    recommend.value = recRes.slice(0, 6)
  } catch (e) {
    // 首页静默失败，保留空状态，避免打断浏览
  } finally {
    loadingNew.value = false
  }
}

function goSearch() {
  router.push({ path: '/search', query: keyword.value ? { keyword: keyword.value } : {} })
}

function searchTag(tag) {
  keyword.value = tag
  goSearch()
}

onMounted(load)
</script>

<style scoped>
.home {
  padding-bottom: 20px;
}

.hero {
  position: relative;
  overflow: hidden;
  padding: 58px 0 44px;
  background:
    radial-gradient(circle at 88% 16%, rgba(227, 154, 91, 0.16), transparent 26%),
    linear-gradient(120deg, #f7f3ea 0%, #efe9dc 100%);
}

.hero::before {
  content: "";
  position: absolute;
  left: -120px;
  bottom: -160px;
  width: 420px;
  height: 420px;
  border: 1px solid rgba(47, 107, 82, 0.14);
  border-radius: 50%;
}

.hero-grid {
  position: relative;
  display: grid;
  grid-template-columns: 1.05fr 0.95fr;
  gap: 54px;
  align-items: center;
}

.eyebrow {
  display: flex;
  align-items: center;
  gap: 9px;
  color: var(--qh-green);
  font-size: 11px;
  letter-spacing: 2.2px;
}

.eyebrow span {
  width: 22px;
  height: 1px;
  background: var(--qh-green);
}

.hero-copy h1 {
  margin: 20px 0 18px;
  font-family: "Noto Serif SC", "Songti SC", "SimSun", serif;
  font-size: clamp(38px, 4.7vw, 64px);
  font-weight: 700;
  line-height: 1.24;
  letter-spacing: 1px;
  color: #1e2d25;
}

.hero-copy h1 em {
  position: relative;
  font-style: normal;
  color: var(--qh-green);
}

.hero-copy h1 em::after {
  content: "";
  position: absolute;
  left: 2px;
  right: 4px;
  bottom: 2px;
  height: 8px;
  background: rgba(227, 154, 91, 0.3);
  z-index: -1;
}

.hero-desc {
  max-width: 510px;
  margin: 0;
  color: #647169;
  font-size: 14px;
  line-height: 2;
}

.hero-search {
  max-width: 570px;
  margin-top: 26px;
}

.hero-search :deep(.el-input__wrapper) {
  height: 52px;
  padding-left: 18px;
  border-radius: 12px 0 0 12px;
  background: #fffdf9;
  box-shadow: 0 5px 20px rgba(47, 61, 52, 0.07);
}

.hero-search :deep(.el-input-group__append) {
  border: 0;
  padding: 0;
  background: var(--qh-green);
  border-radius: 0 12px 12px 0;
  overflow: hidden;
}

.hero-search :deep(.el-input-group__append .el-button) {
  height: 52px;
  padding: 0 24px;
  color: #fff;
  border: 0;
  background: transparent;
}

.quick-tags {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
  color: #8b958e;
  font-size: 11px;
}

.quick-tags button {
  padding: 3px 10px;
  border: 1px solid #ddd4c5;
  border-radius: 999px;
  background: rgba(255, 253, 249, 0.55);
  color: #6b766f;
  font-size: 11px;
  cursor: pointer;
}

.quick-tags button:hover {
  border-color: var(--qh-green);
  color: var(--qh-green);
}

.hero-stats {
  display: flex;
  gap: 38px;
  margin-top: 34px;
  padding-top: 22px;
  border-top: 1px solid rgba(47, 107, 82, 0.14);
}

.hero-stats div {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.hero-stats strong {
  font-family: Georgia, "Times New Roman", serif;
  font-size: 25px;
  font-weight: 400;
  color: var(--qh-green-dark);
}

.hero-stats span {
  color: #8a958d;
  font-size: 11px;
}

.hero-visual {
  position: relative;
  min-height: 480px;
}

.visual-note {
  position: absolute;
  top: 6px;
  right: 40px;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 12px;
  letter-spacing: 3px;
  color: #8b958e;
  writing-mode: vertical-rl;
}

.photo {
  position: absolute;
  overflow: hidden;
  border: 6px solid #fffdf9;
  box-shadow: 0 18px 40px rgba(50, 63, 54, 0.16);
  background: #eee;
}

.photo img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.photo-main {
  width: 78%;
  height: 330px;
  right: 3%;
  top: 46px;
  transform: rotate(3deg);
  border-radius: 6px;
}

.photo-top {
  width: 34%;
  height: 150px;
  left: 2%;
  top: 110px;
  transform: rotate(-6deg);
  border-radius: 4px;
}

.photo-bottom {
  width: 35%;
  height: 150px;
  right: 7%;
  bottom: 18px;
  transform: rotate(-3deg);
  border-radius: 4px;
}

.photo-tag {
  position: absolute;
  left: 12px;
  bottom: 12px;
  padding: 5px 10px;
  border-radius: 5px;
  background: rgba(255, 253, 249, 0.92);
  color: #6b5746;
  font-size: 10px;
}

.visual-card {
  position: absolute;
  left: 2%;
  bottom: 58px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  border: 1px solid rgba(255, 255, 255, 0.7);
  border-radius: 10px;
  background: rgba(255, 253, 249, 0.92);
  box-shadow: 0 10px 24px rgba(38, 54, 44, 0.1);
  backdrop-filter: blur(6px);
}

.visual-card .el-icon {
  color: var(--qh-green);
  font-size: 19px;
}

.visual-card div {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.visual-card strong {
  font-size: 12px;
}

.visual-card span {
  color: #8b958e;
  font-size: 9px;
}

.visual-stamp {
  position: absolute;
  right: -4px;
  bottom: 88px;
  padding: 9px 11px;
  border: 1px solid rgba(47, 107, 82, 0.3);
  color: rgba(47, 107, 82, 0.6);
  font-family: Georgia, serif;
  font-size: 8px;
  line-height: 1.5;
  letter-spacing: 1px;
  transform: rotate(6deg);
}

.category-section {
  padding: 28px 0 2px;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(8, minmax(0, 1fr));
  gap: 10px;
  padding: 16px;
  border: 1px solid var(--qh-line);
  border-radius: 16px;
  background: var(--qh-paper);
}

.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 9px;
  padding: 10px 2px;
  border: 0;
  border-radius: 10px;
  background: transparent;
  color: #5b675f;
  font-size: 12px;
  cursor: pointer;
  transition: 0.2s;
}

.category-item:hover {
  background: var(--qh-green-soft);
  color: var(--qh-green-dark);
}

.category-icon {
  display: grid;
  place-items: center;
  width: 42px;
  height: 42px;
  border-radius: 12px;
  background: #f4efe5;
  color: var(--qh-green);
  font-size: 20px;
}

.category-item:hover .category-icon {
  background: #fff;
}

.qh-grid.three {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.split-section {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 330px;
  gap: 28px;
  align-items: start;
}

.rank-panel {
  padding: 22px 20px 18px;
  position: sticky;
  top: 96px;
}

.rank-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  padding-bottom: 14px;
  border-bottom: 1px solid #eee8dd;
}

.rank-kicker {
  color: #a58d72;
  font-family: Georgia, serif;
  font-size: 9px;
  letter-spacing: 1.6px;
}

.rank-head h3 {
  margin: 7px 0 0;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 20px;
}

.rank-head .el-icon {
  color: var(--qh-green);
  font-size: 22px;
}

.rank-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 13px 0;
  border-bottom: 1px dashed #eee7db;
  cursor: pointer;
}

.rank-no {
  width: 22px;
  color: #b4aa9a;
  font-family: Georgia, serif;
  font-size: 13px;
}

.rank-no.top {
  color: #c0773f;
  font-weight: 700;
}

.rank-item img {
  width: 48px;
  height: 42px;
  border-radius: 6px;
  object-fit: cover;
}

.rank-info {
  min-width: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.rank-info strong {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-size: 12px;
  font-weight: 500;
}

.rank-info span {
  color: #98a19b;
  font-size: 9px;
}

.rank-price {
  color: #b45f2f;
  font-family: Georgia, serif;
  font-size: 13px;
}

.rank-more {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  padding-top: 16px;
  color: var(--qh-green);
  font-size: 11px;
}

.steps-section {
  display: grid;
  grid-template-columns: 0.8fr 1.6fr;
  gap: 60px;
  margin-top: 58px;
  padding: 42px 46px;
  border-radius: 18px;
  background: #243b30;
  color: #f5f1e8;
}

.steps-copy h2 {
  margin: 15px 0 14px;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 29px;
  line-height: 1.45;
  font-weight: 600;
}

.steps-copy p {
  margin: 0;
  color: #a7b8ae;
  font-size: 12px;
  line-height: 1.9;
}

.steps {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 26px;
}

.step {
  padding-top: 6px;
  border-top: 1px solid rgba(255, 255, 255, 0.15);
}

.step-num {
  color: #d9a877;
  font-family: Georgia, serif;
  font-size: 13px;
}

.step h4 {
  margin: 14px 0 10px;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 17px;
  font-weight: 500;
}

.step p {
  margin: 0;
  color: #a7b8ae;
  font-size: 11px;
  line-height: 1.9;
}

@media (max-width: 1020px) {
  .hero-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }

  .hero-visual {
    min-height: 400px;
    max-width: 600px;
    width: 100%;
    margin: 0 auto;
  }

  .category-grid {
    grid-template-columns: repeat(4, 1fr);
  }

  .split-section {
    grid-template-columns: 1fr;
  }

  .rank-panel {
    position: static;
  }

  .steps-section {
    grid-template-columns: 1fr;
    gap: 26px;
  }
}

@media (max-width: 760px) {
  .hero {
    padding: 34px 0 28px;
  }

  .hero-copy h1 {
    font-size: 38px;
  }

  .hero-visual {
    min-height: 330px;
  }

  .photo-main {
    height: 250px;
  }

  .photo-top,
  .photo-bottom {
    height: 110px;
  }

  .hero-stats {
    gap: 24px;
  }

  .category-grid {
    grid-template-columns: repeat(4, 1fr);
    gap: 2px;
    padding: 10px;
  }

  .category-item {
    font-size: 11px;
  }

  .category-icon {
    width: 36px;
    height: 36px;
    font-size: 17px;
  }

  .qh-grid.three {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .steps {
    grid-template-columns: 1fr;
  }

  .steps-section {
    padding: 30px 24px;
  }
}
</style>
