<template>
  <div v-loading="loading" class="qh-page detail-page">
    <div v-if="product" class="qh-container">
      <div class="breadcrumb">
        <router-link to="/">首页</router-link>
        <el-icon><ArrowRight /></el-icon>
        <router-link :to="{ path: '/search', query: { categoryId: product.categoryId } }">{{ product.categoryName }}</router-link>
        <el-icon><ArrowRight /></el-icon>
        <span>商品详情</span>
      </div>

      <div v-if="product.status !== 'ON_SALE'" class="status-banner" :class="product.status.toLowerCase()">
        <el-icon><InfoFilled /></el-icon>
        <span>{{ statusHint }}</span>
      </div>

      <div class="detail-card qh-panel">
        <div class="gallery">
          <div class="main-image">
            <el-image
              :src="activeImage || fallback"
              :preview-src-list="galleryImages"
              fit="cover"
              preview-teleported
            />
          </div>
          <div v-if="galleryImages.length > 1" class="thumbs">
            <button
              v-for="(img, index) in galleryImages"
              :key="img"
              :class="{ active: activeImage === img }"
              @click="activeImage = img"
            >
              <img :src="img" :alt="`商品图 ${index + 1}`" />
            </button>
          </div>
          <div class="image-note">
            <el-icon><Camera /></el-icon>
            图片由卖家上传，建议面交时再次确认成色
          </div>
        </div>

        <div class="info">
          <div class="info-top">
            <div class="title-row">
              <span class="condition-tag">{{ product.conditionLevel }}</span>
              <h1>{{ product.title }}</h1>
            </div>
            <div class="price-row">
              <span class="qh-price"><small>¥</small>{{ formatPrice(product.price) }}</span>
              <span v-if="product.originalPrice" class="original">原价 ¥{{ formatPrice(product.originalPrice) }}</span>
              <span class="views"><el-icon><View /></el-icon>{{ product.viewCount }} 浏览</span>
            </div>
          </div>

          <div class="facts">
            <div class="fact">
              <span>交易地点</span>
              <strong><el-icon><Location /></el-icon>{{ product.tradeLocation }}</strong>
            </div>
            <div class="fact">
              <span>发布时间</span>
              <strong>{{ formatDate(product.createdAt) }}</strong>
            </div>
            <div class="fact">
              <span>收藏人数</span>
              <strong>{{ product.favoriteCount }} 人</strong>
            </div>
            <div class="fact">
              <span>商品分类</span>
              <strong>{{ product.categoryName }}</strong>
            </div>
          </div>

          <div class="description">
            <h3>卖家描述</h3>
            <p>{{ product.description }}</p>
          </div>

          <div class="seller-card">
            <el-avatar :size="46" :src="product.sellerAvatar">{{ product.sellerNickname?.slice(0, 1) }}</el-avatar>
            <div class="seller-info">
              <div class="seller-name">
                <strong>{{ product.sellerNickname }}</strong>
                <span v-if="product.sellerVerified" class="verified"><el-icon><CircleCheckFilled /></el-icon>学生认证</span>
              </div>
              <span class="seller-meta">信用分 {{ product.sellerCredit }} · 校园卖家</span>
            </div>
            <div class="seller-credit">
              <span>信用</span>
              <strong>{{ creditLabel }}</strong>
            </div>
          </div>

          <div class="actions">
            <template v-if="isOwner">
              <template v-if="['ON_SALE', 'OFF_SHELF'].includes(product.status)">
                <el-button type="primary" plain @click="router.push(`/product/${product.id}/edit`)">编辑商品</el-button>
                <el-button v-if="product.status === 'ON_SALE'" @click="changeStatus('OFF_SHELF')">下架</el-button>
                <el-button v-else @click="changeStatus('ON_SALE')">重新上架</el-button>
                <el-button type="danger" text @click="removeProduct">删除</el-button>
              </template>
              <span v-else class="owner-locked">
                <el-icon><Lock /></el-icon>
                {{ product.status === 'LOCKED' ? '商品正在交易中，完成或取消订单后可继续编辑' : '商品已完成交易，不能再次编辑' }}
              </span>
            </template>
            <template v-else>
              <el-button
                class="order-btn"
                type="primary"
                size="large"
                :disabled="product.status !== 'ON_SALE'"
                @click="openOrder"
              >
                {{ product.status === 'ON_SALE' ? '立即下单' : statusButtonText }}
              </el-button>
              <el-button size="large" class="fav-action" :class="{ active: product.favorited }" @click="toggleFavorite">
                <el-icon><StarFilled v-if="product.favorited" /><Star v-else /></el-icon>
                {{ product.favorited ? '已收藏' : '收藏' }}
              </el-button>
            </template>
          </div>

          <div class="safe-note">
            <el-icon><Lock /></el-icon>
            <span>下单后商品自动锁定，取消订单将自动释放，不必担心一物多卖。</span>
          </div>
        </div>
      </div>

      <div class="lower-grid">
        <section class="message-panel qh-panel">
          <div class="panel-head">
            <div>
              <h2>留言与回复</h2>
              <p>有细节想问，可以直接在站内留言。</p>
            </div>
            <span class="count">{{ messages.length }} 条</span>
          </div>

          <div class="message-editor">
            <el-avatar :size="34" :src="state.user?.avatar">{{ state.user?.nickname?.slice(0, 1) || '客' }}</el-avatar>
            <div class="editor-main">
              <div v-if="replyTarget" class="reply-hint">
                回复 @{{ replyTarget.nickname }}
                <button @click="replyTarget = null">取消</button>
              </div>
              <el-input
                v-model="messageContent"
                type="textarea"
                :rows="3"
                maxlength="300"
                show-word-limit
                :placeholder="state.user ? '想确认一下成色、配件或交易时间？' : '登录后即可留言'"
              />
              <div class="editor-actions">
                <span>请文明交流，同一账号 1 分钟内仅可发送一次留言</span>
                <el-button type="primary" :loading="sending" @click="sendMessage">发送留言</el-button>
              </div>
            </div>
          </div>

          <div v-if="!messages.length" class="message-empty">还没有人留言，来问第一个问题吧。</div>
          <div v-else class="message-list">
            <div v-for="item in rootMessages" :key="item.id" class="message-item">
              <el-avatar :size="32" :src="item.avatar">{{ item.nickname?.slice(0, 1) }}</el-avatar>
              <div class="message-body">
                <div class="message-meta">
                  <strong>{{ item.nickname }}</strong>
                  <span>{{ formatDate(item.createdAt) }}</span>
                  <button @click="startReply(item)">回复</button>
                </div>
                <p>{{ item.content }}</p>
                <div v-for="reply in childrenOf(item.id)" :key="reply.id" class="reply-item">
                  <strong>{{ reply.nickname }}</strong>
                  <span v-if="reply.replyTo"> 回复 {{ reply.replyTo }}</span>
                  <p>{{ reply.content }}</p>
                  <span class="reply-time">{{ formatDate(reply.createdAt) }}</span>
                </div>
              </div>
            </div>
          </div>
        </section>

        <aside class="side-panel">
          <div class="qh-panel review-panel">
            <div class="panel-head compact">
              <div>
                <h2>交易评价</h2>
                <p>来自真实完成交易的同学。</p>
              </div>
            </div>
            <div v-if="!reviews.length" class="review-empty">暂时还没有评价。</div>
            <div v-for="review in reviews.slice(0, 4)" :key="review.id" class="review-item">
              <div class="review-head">
                <el-avatar :size="26" :src="review.reviewerAvatar">{{ review.reviewerNickname?.slice(0, 1) }}</el-avatar>
                <div>
                  <strong>{{ review.reviewerNickname }}</strong>
                  <el-rate :model-value="review.rating" disabled size="small" />
                </div>
                <span>{{ formatDate(review.createdAt) }}</span>
              </div>
              <p>{{ review.content || '这位同学没有填写文字评价。' }}</p>
              <div v-if="review.tags" class="review-tags">
                <span v-for="tag in review.tags.split(',')" :key="tag">{{ tag }}</span>
              </div>
            </div>
          </div>

          <div class="tip-card">
            <h4>面交小提示</h4>
            <p>约在教学楼、食堂或宿舍楼下等公共区域；当面检查外观、配件和功能后再确认交易。</p>
          </div>
        </aside>
      </div>
    </div>

    <el-dialog v-model="orderVisible" title="确认下单" width="480px" destroy-on-close>
      <div v-if="product" class="order-dialog">
        <div class="order-product">
          <img :src="listingImage(product.cover)" :alt="product.title" />
          <div>
            <strong>{{ product.title }}</strong>
            <span>{{ product.conditionLevel }} · {{ product.tradeLocation }}</span>
          </div>
          <span class="qh-price">¥{{ formatPrice(product.price) }}</span>
        </div>
        <el-form label-position="top">
          <el-form-item label="交付方式">
            <el-radio-group v-model="orderForm.deliveryMethod">
              <el-radio-button value="OFFLINE">校内面交</el-radio-button>
              <el-radio-button value="ONLINE">线上交付</el-radio-button>
            </el-radio-group>
          </el-form-item>
          <el-form-item :label="orderForm.deliveryMethod === 'OFFLINE' ? '交易地点' : '交付说明'">
            <el-input v-model="orderForm.tradeLocation" maxlength="60" :placeholder="orderForm.deliveryMethod === 'OFFLINE' ? '例如：图书馆东门' : '例如：网盘链接 / 快递方式，双方自行约定'" />
          </el-form-item>
          <el-form-item label="给卖家留言">
            <el-input
              v-model="orderForm.remark"
              type="textarea"
              :rows="3"
              maxlength="200"
              show-word-limit
              placeholder="方便卖家确认时间，例如：今天下午五点可以吗？"
            />
          </el-form-item>
        </el-form>
        <div class="dialog-note">
          <el-icon><InfoFilled /></el-icon>
          提交后商品将为你锁定，等待卖家确认接单。卖家确认前可取消。
        </div>
      </div>
      <template #footer>
        <el-button @click="orderVisible = false">再想想</el-button>
        <el-button type="primary" :loading="submitting" @click="submitOrder">提交订单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { listingImage } from '../utils/listingImage'
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowRight, Camera, CircleCheckFilled, InfoFilled, Location, Lock, Star, StarFilled, View
} from '@element-plus/icons-vue'
import { messageApi, orderApi, productApi, reviewApi } from '../api'
import { useUserStore } from '../store/user'

const route = useRoute()
const router = useRouter()
const { state } = useUserStore()
const loading = ref(false)
const product = ref(null)
const messages = ref([])
const reviews = ref([])
const activeImage = ref('')
const replyTarget = ref(null)
const messageContent = ref('')
const sending = ref(false)
const orderVisible = ref(false)
const submitting = ref(false)
const orderForm = reactive({ remark: '', tradeLocation: '', deliveryMethod: 'OFFLINE' })
const fallback = 'data:image/svg+xml;charset=UTF-8,%3Csvg%20width%3D%22600%22%20height%3D%22450%22%20xmlns%3D%22http%3A%2F%2Fwww.w3.org%2F2000%2Fsvg%22%3E%3Crect%20width%3D%22600%22%20height%3D%22450%22%20fill%3D%22%23eee9dd%22%2F%3E%3Ctext%20x%3D%22300%22%20y%3D%22230%22%20text-anchor%3D%22middle%22%20fill%3D%22%23918b7d%22%20font-size%3D%2224%22%20font-family%3D%22Microsoft%20YaHei%22%3E%E6%9A%82%E6%97%A0%E5%9B%BE%E7%89%87%3C%2Ftext%3E%3C%2Fsvg%3E'

const galleryImages = computed(() => {
  if (!product.value) return [fallback]
  const list = product.value.images?.length ? product.value.images : [product.value.cover]
  return list.filter(Boolean).map(listingImage)
})
const isOwner = computed(() => state.user?.id === product.value?.sellerId)
const rootMessages = computed(() => messages.value.filter((item) => !item.parentId))
const creditLabel = computed(() => {
  const score = product.value?.sellerCredit || 100
  if (score >= 110) return '优秀'
  if (score >= 100) return '良好'
  if (score >= 90) return '一般'
  return '需留意'
})
const statusMap = {
  LOCKED: { hint: '这件商品正在交易中。若买家取消订单，它会自动重新上架。', button: '交易中' },
  SOLD: { hint: '这件商品已经找到新主人了，可以看看其他相似闲置。', button: '已售出' },
  OFF_SHELF: { hint: '卖家暂时下架了这件商品。', button: '已下架' },
  DELETED: { hint: '该商品已不可查看。', button: '不可购买' }
}
const statusHint = computed(() => statusMap[product.value?.status]?.hint || '')
const statusButtonText = computed(() => statusMap[product.value?.status]?.button || '暂不可购买')

function childrenOf(id) {
  return messages.value.filter((item) => item.parentId === id)
}

function formatPrice(value) {
  return Number(value || 0).toLocaleString('zh-CN', { maximumFractionDigits: 2 })
}

function formatDate(value) {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return String(value).replace('T', ' ').slice(0, 16)
  return `${date.getMonth() + 1}月${date.getDate()}日 ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

async function load() {
  loading.value = true
  try {
    const [detail, msgRes, reviewRes] = await Promise.all([
      productApi.detail(route.params.id),
      messageApi.list(route.params.id),
      reviewApi.byProduct(route.params.id)
    ])
    product.value = detail
    activeImage.value = listingImage(detail.images?.[0] || detail.cover)
    messages.value = msgRes
    reviews.value = reviewRes
    orderForm.tradeLocation = detail.tradeLocation
  } catch (e) {
    ElMessage.error(e.message)
    router.replace('/search')
  } finally {
    loading.value = false
  }
}

function startReply(item) {
  if (!state.user) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  replyTarget.value = item
}

async function sendMessage() {
  if (!state.user) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  if (!messageContent.value.trim()) {
    ElMessage.warning('先写点内容再发送吧')
    return
  }
  sending.value = true
  try {
    await messageApi.create(product.value.id, {
      content: messageContent.value,
      parentId: replyTarget.value?.id || null
    })
    messageContent.value = ''
    replyTarget.value = null
    messages.value = await messageApi.list(product.value.id)
    ElMessage.success('留言已发布')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    sending.value = false
  }
}

async function toggleFavorite() {
  if (!state.user) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  try {
    const data = await productApi.favorite(product.value.id)
    product.value.favorited = data.favorited
    product.value.favoriteCount = Math.max(0, product.value.favoriteCount + (data.favorited ? 1 : -1))
    ElMessage.success(data.favorited ? '已加入收藏' : '已取消收藏')
  } catch (e) {
    ElMessage.error(e.message)
  }
}

function openOrder() {
  if (!state.user) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  orderVisible.value = true
}

async function submitOrder() {
  submitting.value = true
  try {
    await orderApi.create({
      productId: product.value.id,
      remark: orderForm.remark,
      tradeLocation: orderForm.tradeLocation,
      deliveryMethod: orderForm.deliveryMethod
    })
    orderVisible.value = false
    ElMessage.success('下单成功，等待卖家确认')
    router.push({ path: '/user', query: { tab: 'bought' } })
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    submitting.value = false
  }
}

async function changeStatus(status) {
  const action = status === 'OFF_SHELF' ? '下架' : '重新上架'
  try {
    await ElMessageBox.confirm(`确定要${action}这件商品吗？`, '操作确认', { type: 'warning' })
    await productApi.changeStatus(product.value.id, status)
    ElMessage.success(`${action}成功`)
    await load()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message)
  }
}

async function removeProduct() {
  try {
    await ElMessageBox.confirm('删除后商品将不再展示，确定继续吗？', '删除商品', { type: 'warning' })
    await productApi.remove(product.value.id)
    ElMessage.success('商品已删除')
    router.push('/user')
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message)
  }
}

onMounted(load)
</script>

<style scoped>
.detail-page {
  background: #f8f4ec;
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 7px;
  padding: 4px 0 16px;
  color: #8b958e;
  font-size: 11px;
}

.breadcrumb a:hover {
  color: var(--qh-green);
}

.breadcrumb .el-icon {
  font-size: 10px;
}

.status-banner {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 14px;
  padding: 11px 14px;
  border-radius: 8px;
  background: #f5ecdc;
  color: #8d673e;
  font-size: 12px;
}

.status-banner.sold {
  background: #ecebe7;
  color: #6f736e;
}

.detail-card {
  display: grid;
  grid-template-columns: 1.04fr 0.96fr;
  gap: 36px;
  padding: 26px;
}

.gallery {
  min-width: 0;
}

.main-image {
  aspect-ratio: 4 / 3;
  overflow: hidden;
  border-radius: 12px;
  background: #ece7db;
}

.main-image :deep(.el-image) {
  width: 100%;
  height: 100%;
}

.thumbs {
  display: flex;
  gap: 8px;
  margin-top: 10px;
}

.thumbs button {
  width: 68px;
  height: 54px;
  padding: 0;
  overflow: hidden;
  border: 2px solid transparent;
  border-radius: 6px;
  background: #eee;
  cursor: pointer;
}

.thumbs button.active {
  border-color: var(--qh-green);
}

.thumbs img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-note {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 12px;
  color: #a0a8a2;
  font-size: 10px;
}

.info {
  display: flex;
  flex-direction: column;
}

.condition-tag {
  display: inline-block;
  margin-bottom: 9px;
  padding: 3px 8px;
  border-radius: 4px;
  background: var(--qh-green-soft);
  color: var(--qh-green);
  font-size: 11px;
}

.title-row h1 {
  margin: 0;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 28px;
  line-height: 1.45;
  font-weight: 700;
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin-top: 17px;
  padding-bottom: 18px;
  border-bottom: 1px solid #efe9de;
}

.price-row .qh-price {
  font-size: 38px;
}

.original {
  color: #a7afa9;
  font-size: 12px;
  text-decoration: line-through;
}

.views {
  margin-left: auto;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #929b95;
  font-size: 11px;
}

.facts {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px 18px;
  padding: 16px 0;
  border-bottom: 1px solid #efe9de;
}

.fact {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.fact span {
  color: #9a9f9b;
  font-size: 10px;
}

.fact strong {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #47554c;
  font-size: 12px;
  font-weight: 500;
}

.description {
  padding: 16px 0;
}

.description h3,
.panel-head h2 {
  margin: 0;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 16px;
  font-weight: 600;
}

.description p {
  margin: 9px 0 0;
  color: #5f6b64;
  font-size: 13px;
  line-height: 1.95;
  white-space: pre-wrap;
}

.seller-card {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 12px;
  border: 1px solid #eee8dc;
  border-radius: 10px;
  background: #fbf8f1;
}

.seller-info {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.seller-name {
  display: flex;
  align-items: center;
  gap: 7px;
}

.seller-name strong {
  font-size: 13px;
}

.verified {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  color: var(--qh-green);
  font-size: 9px;
}

.seller-meta {
  color: #939c96;
  font-size: 10px;
}

.seller-credit {
  margin-left: auto;
  text-align: right;
}

.seller-credit span {
  display: block;
  color: #9aa29c;
  font-size: 9px;
}

.seller-credit strong {
  color: #b17744;
  font-size: 13px;
  font-weight: 500;
}

.actions {
  display: flex;
  gap: 10px;
  margin-top: auto;
  padding-top: 18px;
}

.order-btn {
  flex: 1;
  height: 46px;
  letter-spacing: 2px;
}

.fav-action {
  height: 46px;
  border-color: #d9cfc0;
  color: #735f4e;
}

.fav-action.active {
  border-color: #d7b28e;
  color: #b26932;
  background: #fbf1e6;
}

.owner-locked {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 10px 0;
  color: #9a8a76;
  font-size: 11px;
  line-height: 1.7;
}

.safe-note {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-top: 12px;
  color: #a0a8a2;
  font-size: 10px;
  line-height: 1.5;
}

.lower-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 340px;
  gap: 26px;
  margin-top: 26px;
  align-items: start;
}

.message-panel,
.review-panel {
  padding: 24px;
}

.panel-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
}

.panel-head p {
  margin: 5px 0 0;
  color: #969e98;
  font-size: 11px;
}

.panel-head .count {
  color: #a3aaa4;
  font-family: Georgia, serif;
  font-size: 12px;
}

.message-editor {
  display: flex;
  gap: 10px;
  padding: 14px;
  border-radius: 10px;
  background: #faf7f0;
}

.editor-main {
  flex: 1;
  min-width: 0;
}

.reply-hint {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 7px;
  color: #8a6b4f;
  font-size: 11px;
}

.reply-hint button {
  border: 0;
  background: none;
  color: #a08b76;
  font-size: 10px;
  cursor: pointer;
}

.message-editor :deep(.el-textarea__inner) {
  background: #fffdf9;
  box-shadow: 0 0 0 1px #eae2d5 inset;
  font-size: 12px;
}

.editor-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
}

.editor-actions span {
  color: #a7ada8;
  font-size: 9px;
}

.message-list {
  margin-top: 8px;
}

.message-item {
  display: flex;
  gap: 10px;
  padding: 16px 0;
  border-bottom: 1px solid #f1ece2;
}

.message-item:last-child {
  border-bottom: 0;
}

.message-body {
  min-width: 0;
  flex: 1;
}

.message-meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.message-meta strong {
  font-size: 12px;
}

.message-meta span {
  color: #a5aca6;
  font-size: 9px;
}

.message-meta button {
  margin-left: auto;
  border: 0;
  background: none;
  color: var(--qh-green);
  font-size: 10px;
  cursor: pointer;
}

.message-body > p {
  margin: 7px 0 0;
  color: #4f5c54;
  font-size: 12px;
  line-height: 1.75;
}

.reply-item {
  position: relative;
  margin-top: 9px;
  padding: 9px 11px;
  border-radius: 7px;
  background: #f8f5ee;
}

.reply-item strong {
  color: #456b57;
  font-size: 11px;
}

.reply-item span {
  color: #9aa29c;
  font-size: 10px;
}

.reply-item p {
  margin: 4px 0 0;
  color: #59655e;
  font-size: 11px;
  line-height: 1.7;
}

.reply-time {
  display: block;
  margin-top: 4px;
  text-align: right;
  font-size: 9px;
}

.message-empty,
.review-empty {
  padding: 26px 0 10px;
  text-align: center;
  color: #a2aaa4;
  font-size: 11px;
}

.side-panel {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.review-panel .panel-head {
  margin-bottom: 6px;
}

.review-item {
  padding: 14px 0;
  border-bottom: 1px dashed #eee7db;
}

.review-item:last-child {
  border-bottom: 0;
}

.review-head {
  display: flex;
  align-items: center;
  gap: 8px;
}

.review-head > div {
  display: flex;
  flex-direction: column;
  gap: 1px;
}

.review-head strong {
  font-size: 11px;
}

.review-head > span {
  margin-left: auto;
  color: #a8afa9;
  font-size: 9px;
}

.review-head :deep(.el-rate) {
  height: 13px;
}

.review-head :deep(.el-rate__icon) {
  margin-right: 1px;
  font-size: 11px;
}

.review-item p {
  margin: 8px 0 0;
  color: #5c6961;
  font-size: 11px;
  line-height: 1.75;
}

.review-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin-top: 7px;
}

.review-tags span {
  padding: 2px 7px;
  border-radius: 3px;
  background: #f3efe6;
  color: #8d816f;
  font-size: 9px;
}

.tip-card {
  padding: 18px;
  border-radius: 12px;
  background: #243b30;
  color: #e8efe9;
}

.tip-card h4 {
  margin: 0 0 8px;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 14px;
}

.tip-card p {
  margin: 0;
  color: #a7b8ae;
  font-size: 10px;
  line-height: 1.8;
}

.order-dialog {
  padding: 0 2px;
}

.order-product {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 18px;
  padding: 10px;
  border-radius: 8px;
  background: #f8f5ee;
}

.order-product img {
  width: 58px;
  height: 48px;
  border-radius: 5px;
  object-fit: cover;
}

.order-product > div {
  min-width: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.order-product strong {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-size: 12px;
}

.order-product span {
  color: #929b95;
  font-size: 10px;
}

.dialog-note {
  display: flex;
  gap: 6px;
  padding: 9px 11px;
  border-radius: 6px;
  background: #f5f0e5;
  color: #8d806c;
  font-size: 10px;
  line-height: 1.6;
}

@media (max-width: 1000px) {
  .detail-card {
    grid-template-columns: 1fr;
  }

  .lower-grid {
    grid-template-columns: 1fr;
  }

  .side-panel {
    display: grid;
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 600px) {
  .detail-card {
    padding: 15px;
  }

  .title-row h1 {
    font-size: 22px;
  }

  .price-row .qh-price {
    font-size: 32px;
  }

  .facts {
    grid-template-columns: 1fr 1fr;
  }

  .side-panel {
    grid-template-columns: 1fr;
  }

  .actions {
    flex-wrap: wrap;
  }
}
</style>
