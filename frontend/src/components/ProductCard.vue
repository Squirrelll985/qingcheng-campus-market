<template>
  <article class="product-card">
    <div class="cover-wrap">
      <img :src="listingImage(product.cover) || fallback" :alt="product.title" loading="lazy" />
      <span v-if="statusText" class="status" :class="statusClass">{{ statusText }}</span>
    </div>
    <button class="fav-btn" type="button" :aria-label="product.favorited ? '取消收藏' : '收藏'" :aria-pressed="Boolean(product.favorited)" :class="{ active: product.favorited }" @click="toggleFav">
      <el-icon><StarFilled v-if="product.favorited" /><Star v-else /></el-icon>
    </button>
    <div class="card-body">
      <h3 class="title"><router-link :to="`/product/${product.id}`">{{ product.title }}</router-link></h3>
      <div class="meta-line">
        <span class="condition">{{ product.conditionLevel }}</span>
        <span class="dot">·</span>
        <span class="location">{{ product.tradeLocation }}</span>
      </div>
      <div class="price-line">
        <span class="qh-price"><small>¥</small>{{ formatPrice(product.price) }}</span>
        <span v-if="product.originalPrice" class="original">¥{{ formatPrice(product.originalPrice) }}</span>
        <span class="fav-count"><el-icon><Star /></el-icon>{{ product.favoriteCount || 0 }}</span>
      </div>
      <div class="seller-line">
        <el-avatar :size="20" :src="product.sellerAvatar">{{ product.sellerNickname?.slice(0, 1) }}</el-avatar>
        <span>{{ product.sellerNickname }}</span>
        <span class="credit">信用 {{ product.sellerCredit }}</span>
      </div>
    </div>
  </article>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { productApi } from '../api'
import { listingImage } from '../utils/listingImage'
import { useUserStore } from '../store/user'

const props = defineProps({
  product: { type: Object, required: true }
})
const emit = defineEmits(['favorite-change'])
const router = useRouter()
const { state } = useUserStore()
const fallback = 'data:image/svg+xml;charset=UTF-8,%3Csvg%20width%3D%22600%22%20height%3D%22450%22%20xmlns%3D%22http%3A%2F%2Fwww.w3.org%2F2000%2Fsvg%22%3E%3Crect%20width%3D%22600%22%20height%3D%22450%22%20fill%3D%22%23eee9dd%22%2F%3E%3Ctext%20x%3D%22300%22%20y%3D%22230%22%20text-anchor%3D%22middle%22%20fill%3D%22%23918b7d%22%20font-size%3D%2224%22%20font-family%3D%22Microsoft%20YaHei%22%3E%E6%9A%82%E6%97%A0%E5%9B%BE%E7%89%87%3C%2Ftext%3E%3C%2Fsvg%3E'

const statusMap = {
  LOCKED: { text: '交易中', cls: 'orange' },
  SOLD: { text: '已售出', cls: 'gray' },
  OFF_SHELF: { text: '已下架', cls: 'gray' },
  DELETED: { text: '已删除', cls: 'gray' }
}
const statusText = computed(() => statusMap[props.product.status]?.text || '')
const statusClass = computed(() => statusMap[props.product.status]?.cls || '')

function formatPrice(value) {
  return Number(value || 0).toLocaleString('zh-CN', { minimumFractionDigits: 0, maximumFractionDigits: 2 })
}

async function toggleFav() {
  if (!state.token) {
    router.push({ path: '/login', query: { redirect: router.currentRoute.value.fullPath } })
    return
  }
  try {
    const data = await productApi.favorite(props.product.id)
    props.product.favorited = data.favorited
    props.product.favoriteCount = Math.max(0, (props.product.favoriteCount || 0) + (data.favorited ? 1 : -1))
    emit('favorite-change', { id: props.product.id, favorited: data.favorited })
    ElMessage.success(data.favorited ? '已收藏' : '已取消收藏')
  } catch (e) {
    ElMessage.error(e.message)
  }
}
</script>

<style scoped>
.product-card {
  position: relative;
  overflow: hidden;
  background: var(--qh-paper);
  border: 1px solid var(--qh-line);
  border-radius: 7px;
  transition: transform 0.22s ease, box-shadow 0.22s ease, border-color 0.22s ease;
}

.product-card:hover {
  transform: translateY(-2px);
  border-color: #d6cbb9;
  box-shadow: var(--qh-shadow);
}

.cover-wrap {
  display: block;
  position: relative;
  aspect-ratio: 4 / 3;
  overflow: hidden;
  background: #ece7db;
}

.cover-wrap img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.45s ease;
}

.title a::after { content: ""; position: absolute; inset: 0; }
.product-card:focus-within { outline: 2px solid #277555; outline-offset: 2px; }

.product-card:hover .cover-wrap img {
  transform: scale(1.035);
}

.status {
  position: absolute;
  top: 10px;
  left: 10px;
  padding: 4px 9px;
  border-radius: 6px;
  font-size: 11px;
  color: #fff;
  background: rgba(47, 107, 82, 0.92);
}

.status.orange {
  background: rgba(195, 122, 55, 0.94);
}

.status.gray {
  background: rgba(80, 85, 82, 0.82);
}

.fav-btn {
  position: absolute;
  z-index: 2;
  top: 8px;
  right: 8px;
  width: 30px;
  height: 30px;
  padding: 0;
  display: grid;
  place-items: center;
  border: 0;
  border-radius: 50%;
  color: #4e5a53;
  background: rgba(255, 253, 249, 0.88);
  cursor: pointer;
  transition: 0.2s;
}

.fav-btn:hover {
  background: #fff;
  transform: scale(1.06);
}

.fav-btn.active {
  color: #c4773d;
}

.card-body {
  padding: 12px 13px 14px;
}

.title {
  margin: 0;
  height: 42px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  font-size: 14px;
  font-weight: 500;
  line-height: 1.5;
  color: var(--qh-ink);
}

.meta-line {
  margin-top: 6px;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  color: #8b958e;
  font-size: 11px;
}

.dot {
  margin: 0 4px;
}

.price-line {
  display: flex;
  align-items: baseline;
  gap: 7px;
  margin-top: 9px;
}

.qh-price {
  font-size: 22px;
}

.original {
  color: #a9afa9;
  font-size: 11px;
  text-decoration: line-through;
}

.fav-count {
  margin-left: auto;
  display: inline-flex;
  align-items: center;
  gap: 2px;
  color: #8b958e;
  font-size: 11px;
}

.seller-line {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-top: 11px;
  padding-top: 10px;
  border-top: 1px solid #f0ebe1;
  color: #6f7a73;
  font-size: 11px;
}

.credit {
  margin-left: auto;
  color: var(--qh-green);
}
</style>
