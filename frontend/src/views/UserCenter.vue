<template>
  <div class="qh-page user-page">
    <div class="qh-container">
      <section class="profile-banner">
        <div class="banner-texture"></div>
        <div class="profile-main">
          <el-avatar :size="78" :src="profile.avatar" class="profile-avatar">
            {{ profile.nickname?.slice(0, 1) }}
          </el-avatar>
          <div class="profile-info">
            <div class="name-row">
              <h1>{{ profile.nickname || '同学' }}</h1>
              <span v-if="profile.studentVerified" class="verified"><el-icon><CircleCheckFilled /></el-icon>学生认证</span>
            </div>
            <p>{{ profile.school || '青橙大学' }}<span v-if="profile.college"> · {{ profile.college }}</span></p>
            <div class="profile-badges">
              <span><el-icon><Star /></el-icon>信用分 {{ profile.creditScore || 100 }}</span>
              <span><el-icon><Clock /></el-icon>{{ formatJoinDate(profile.createdAt) }} 加入</span>
            </div>
          </div>
          <div class="profile-actions">
            <el-button plain size="small" @click="openProfile">编辑资料</el-button>
            <el-button text size="small" class="password-btn" @click="passwordVisible = true">修改密码</el-button>
          </div>
        </div>
        <div class="profile-stats">
          <button @click="switchTab('products')"><strong>{{ profile.onSaleCount || 0 }}</strong><span>在售闲置</span></button>
          <button @click="switchTab('sold')"><strong>{{ profile.soldCount || 0 }}</strong><span>已售出</span></button>
          <button @click="switchTab('favorites')"><strong>{{ favoriteTotal }}</strong><span>我的收藏</span></button>
          <button><strong>{{ profile.reviewCount || 0 }}</strong><span>收到评价</span></button>
          <div class="rating-block">
            <strong>{{ profile.averageRating ? Number(profile.averageRating).toFixed(1) : '—' }}</strong>
            <el-rate :model-value="Number(profile.averageRating || 0)" disabled allow-half />
          </div>
        </div>
      </section>

      <div class="center-layout">
        <aside class="center-nav qh-panel">
          <div class="nav-title">我的空间</div>
          <button :class="{ active: activeTab === 'products' }" @click="switchTab('products')">
            <el-icon><Goods /></el-icon><span>我发布的</span><em>{{ profile.onSaleCount || 0 }}</em>
          </button>
          <button :class="{ active: activeTab === 'bought' }" @click="switchTab('bought')">
            <el-icon><ShoppingBag /></el-icon><span>我买到的</span>
          </button>
          <button :class="{ active: activeTab === 'sold' }" @click="switchTab('sold')">
            <el-icon><Sell /></el-icon><span>我卖出的</span>
          </button>
          <button :class="{ active: activeTab === 'favorites' }" @click="switchTab('favorites')">
            <el-icon><Star /></el-icon><span>我的收藏</span>
          </button>
          <div class="nav-divider"></div>
          <div class="credit-card">
            <span>信用等级</span>
            <strong>{{ creditLabel }}</strong>
            <div class="credit-bar"><i :style="{ width: `${Math.min(profile.creditScore || 100, 150) / 1.5}%` }"></i></div>
            <p>完成交易并获得好评，可以提升信用分。</p>
          </div>
        </aside>

        <section class="center-content">
          <div v-if="activeTab === 'products'" class="content-panel qh-panel">
            <div class="content-head">
              <div>
                <h2>我发布的闲置</h2>
                <p>管理商品状态，及时下架已经不需要展示的物品。</p>
              </div>
              <el-button type="primary" plain @click="router.push('/publish')"><el-icon><Plus /></el-icon>发布新闲置</el-button>
            </div>
            <div v-loading="productLoading" class="my-product-grid">
              <article v-for="item in myProducts" :key="item.id" class="my-product">
                <div class="my-cover" @click="router.push(`/product/${item.id}`)">
                  <img :src="item.cover" :alt="item.title" />
                  <span class="status-mark" :class="statusClass(item.status)">{{ productStatusText(item.status) }}</span>
                </div>
                <div class="my-body">
                  <h3 @click="router.push(`/product/${item.id}`)">{{ item.title }}</h3>
                  <div class="my-meta"><span class="qh-price">¥{{ Number(item.price).toFixed(2) }}</span><small>{{ item.viewCount }} 浏览 · {{ item.favoriteCount }} 收藏</small></div>
                  <div class="my-actions">
                    <template v-if="['ON_SALE', 'OFF_SHELF'].includes(item.status)">
                      <button @click="router.push(`/product/${item.id}/edit`)">编辑</button>
                      <button v-if="item.status === 'ON_SALE'" @click="changeProductStatus(item, 'OFF_SHELF')">下架</button>
                      <button v-else @click="changeProductStatus(item, 'ON_SALE')">上架</button>
                      <button class="danger" @click="deleteProduct(item)">删除</button>
                    </template>
                    <span v-else class="locked-hint">{{ item.status === 'LOCKED' ? '交易中，暂不可编辑' : '交易已结束' }}</span>
                  </div>
                </div>
              </article>
            </div>
            <div v-if="!productLoading && !myProducts.length" class="qh-empty">还没有发布过闲置，去发布第一件吧。</div>
            <el-pagination v-if="productTotal > 12" v-model:current-page="productPage" :page-size="12" :total="productTotal" layout="prev, pager, next" @current-change="loadProducts" />
          </div>

          <div v-else-if="activeTab === 'bought' || activeTab === 'sold'" class="content-panel qh-panel">
            <div class="content-head">
              <div>
                <h2>{{ activeTab === 'bought' ? '我买到的' : '我卖出的' }}</h2>
                <p>订单状态会随着双方确认实时更新，点击详情可查看完整时间线。</p>
              </div>
              <el-select v-model="orderStatus" clearable placeholder="全部状态" style="width: 130px" @change="loadOrders">
                <el-option label="待卖家确认" value="PENDING_CONFIRM" />
                <el-option label="待交易" value="PENDING_TRADE" />
                <el-option label="已完成" value="COMPLETED" />
                <el-option label="已取消" value="CANCELLED" />
              </el-select>
            </div>
            <el-table v-loading="orderLoading" :data="orders" class="order-table" row-key="id">
              <el-table-column label="商品" min-width="250">
                <template #default="{ row }">
                  <div class="order-product" @click="router.push(`/product/${row.productId}`)">
                    <img :src="row.productCover" :alt="row.productTitle" />
                    <div><strong>{{ row.productTitle }}</strong><span>{{ row.orderNo }}</span></div>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="交易对方" width="100">
                <template #default="{ row }">{{ activeTab === 'bought' ? row.sellerNickname : row.buyerNickname }}</template>
              </el-table-column>
              <el-table-column label="金额" width="95">
                <template #default="{ row }"><span class="qh-price">¥{{ Number(row.amount).toFixed(2) }}</span></template>
              </el-table-column>
              <el-table-column label="状态" width="125">
                <template #default="{ row }">
                  <span class="order-status" :class="orderStatusClass(row.status)">{{ orderStatusText(row.status) }}</span>
                  <div v-if="row.status === 'PENDING_TRADE'" class="confirm-flags">
                    {{ row.buyerConfirmed ? '买家已确认' : '买家待确认' }} · {{ row.sellerConfirmed ? '卖家已确认' : '卖家待确认' }}
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="下单时间" width="115">
                <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
              </el-table-column>
              <el-table-column label="操作" width="200" fixed="right">
                <template #default="{ row }">
                  <div class="table-actions">
                    <button @click="openOrderDetail(row)">详情</button>
                    <button v-if="activeTab === 'sold' && row.status === 'PENDING_CONFIRM'" class="primary" @click="sellerConfirm(row)">确认接单</button>
                    <button v-if="row.status === 'PENDING_TRADE' && !isConfirmed(row)" class="primary" @click="confirmTrade(row)">{{ activeTab === 'bought' ? '确认收货' : '确认完成' }}</button>
                    <button v-if="['PENDING_CONFIRM', 'PENDING_TRADE'].includes(row.status)" @click="cancelOrder(row)">取消</button>
                    <button v-if="row.status === 'COMPLETED' && !row.reviewed" class="primary" @click="openReview(row)">评价</button>
                    <span v-if="row.status === 'COMPLETED' && row.reviewed" class="done">已评价</span>
                  </div>
                </template>
              </el-table-column>
            </el-table>
            <div v-if="!orderLoading && !orders.length" class="qh-empty">这里还没有订单记录。</div>
            <el-pagination v-if="orderTotal > 10" v-model:current-page="orderPage" :page-size="10" :total="orderTotal" layout="prev, pager, next" @current-change="loadOrders" />
          </div>

          <div v-else class="content-panel qh-panel">
            <div class="content-head">
              <div>
                <h2>我的收藏</h2>
                <p>先收藏，再慢慢决定。已下架或售出的商品也会保留在这里。</p>
              </div>
            </div>
            <div v-loading="favoriteLoading" class="qh-grid">
              <ProductCard v-for="item in favorites" :key="item.id" :product="item" />
            </div>
            <div v-if="!favoriteLoading && !favorites.length" class="qh-empty">还没有收藏任何闲置。</div>
            <el-pagination v-if="favoriteTotal > 12" v-model:current-page="favoritePage" :page-size="12" :total="favoriteTotal" layout="prev, pager, next" @current-change="loadFavorites" />
          </div>
        </section>
      </div>
    </div>

    <el-dialog v-model="profileVisible" title="编辑个人资料" width="520px">
      <el-form :model="profileForm" label-position="top">
        <div class="dialog-two">
          <el-form-item label="昵称"><el-input v-model="profileForm.nickname" maxlength="20" /></el-form-item>
          <el-form-item label="学校"><el-input v-model="profileForm.school" maxlength="60" /></el-form-item>
        </div>
        <div class="dialog-two">
          <el-form-item label="学院"><el-input v-model="profileForm.college" maxlength="60" /></el-form-item>
          <el-form-item label="学号"><el-input v-model="profileForm.studentNo" maxlength="30" /></el-form-item>
        </div>
        <div class="dialog-two">
          <el-form-item label="手机号"><el-input v-model="profileForm.phone" maxlength="20" /></el-form-item>
          <el-form-item label="邮箱"><el-input v-model="profileForm.email" maxlength="60" /></el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="profileVisible = false">取消</el-button>
        <el-button type="primary" :loading="profileSaving" @click="saveProfile">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="passwordVisible" title="修改密码" width="420px">
      <el-form ref="passwordRef" :model="passwordForm" :rules="passwordRules" label-position="top">
        <el-form-item label="原密码" prop="oldPassword"><el-input v-model="passwordForm.oldPassword" type="password" show-password /></el-form-item>
        <el-form-item label="新密码" prop="newPassword"><el-input v-model="passwordForm.newPassword" type="password" show-password /></el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword"><el-input v-model="passwordForm.confirmPassword" type="password" show-password /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordVisible = false">取消</el-button>
        <el-button type="primary" :loading="passwordSaving" @click="savePassword">确认修改</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reviewVisible" title="评价这次交易" width="480px">
      <div v-if="reviewOrder" class="review-dialog">
        <div class="review-product"><img :src="reviewOrder.productCover" /><span>{{ reviewOrder.productTitle }}</span></div>
        <el-rate v-model="reviewForm.rating" show-text :texts="['不满意', '一般', '还不错', '满意', '非常满意']" />
        <div class="tag-label">选择标签</div>
        <el-checkbox-group v-model="reviewForm.tags">
          <el-checkbox-button v-for="tag in reviewTags" :key="tag" :value="tag">{{ tag }}</el-checkbox-button>
        </el-checkbox-group>
        <el-input v-model="reviewForm.content" type="textarea" :rows="3" maxlength="300" show-word-limit placeholder="说说这次交易的感受，给其他同学一个参考。" />
      </div>
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button type="primary" :loading="reviewSaving" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="orderDrawer" title="订单详情" size="420px">
      <div v-if="currentOrder" class="order-detail">
        <div class="detail-no">订单号 {{ currentOrder.orderNo }}</div>
        <div class="detail-product">
          <img :src="currentOrder.productCover" />
          <div><strong>{{ currentOrder.productTitle }}</strong><span>¥{{ Number(currentOrder.amount).toFixed(2) }}</span></div>
        </div>
        <el-timeline>
          <el-timeline-item :timestamp="formatDateTime(currentOrder.createdAt)" color="#2f6b52">买家提交订单</el-timeline-item>
          <el-timeline-item v-if="currentOrder.confirmedAt" :timestamp="formatDateTime(currentOrder.confirmedAt)" color="#2f6b52">卖家确认接单，商品已锁定</el-timeline-item>
          <el-timeline-item v-if="currentOrder.buyerConfirmed" :timestamp="formatDateTime(currentOrder.createdAt)" color="#8aa894">买家确认交易</el-timeline-item>
          <el-timeline-item v-if="currentOrder.sellerConfirmed" :timestamp="formatDateTime(currentOrder.createdAt)" color="#8aa894">卖家确认交易</el-timeline-item>
          <el-timeline-item v-if="currentOrder.completedAt" :timestamp="formatDateTime(currentOrder.completedAt)" color="#b17744">订单完成</el-timeline-item>
          <el-timeline-item v-if="currentOrder.cancelledAt" :timestamp="formatDateTime(currentOrder.cancelledAt)" color="#9a9a94">订单取消：{{ currentOrder.cancelReason }}</el-timeline-item>
        </el-timeline>
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="买家">{{ currentOrder.buyerNickname }}</el-descriptions-item>
          <el-descriptions-item label="卖家">{{ currentOrder.sellerNickname }}</el-descriptions-item>
          <el-descriptions-item label="交付方式">{{ currentOrder.deliveryMethod === 'ONLINE' ? '线上交付' : '校内面交' }}</el-descriptions-item>
          <el-descriptions-item :label="currentOrder.deliveryMethod === 'ONLINE' ? '交付说明' : '交易地点'">{{ currentOrder.tradeLocation }}</el-descriptions-item>
          <el-descriptions-item label="买家留言">{{ currentOrder.remark || '无' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  CircleCheckFilled, Clock, Goods, Plus, Sell, ShoppingBag, Star
} from '@element-plus/icons-vue'
import ProductCard from '../components/ProductCard.vue'
import { orderApi, productApi, reviewApi, userApi } from '../api'
import { useUserStore } from '../store/user'

const route = useRoute()
const router = useRouter()
const { state, updateUser } = useUserStore()
const profile = ref({ ...state.user })
const activeTab = ref('products')
const myProducts = ref([])
const productTotal = ref(0)
const productPage = ref(1)
const productLoading = ref(false)
const orders = ref([])
const orderTotal = ref(0)
const orderPage = ref(1)
const orderLoading = ref(false)
const orderStatus = ref('')
const favorites = ref([])
const favoriteTotal = ref(0)
const favoritePage = ref(1)
const favoriteLoading = ref(false)
const profileVisible = ref(false)
const profileSaving = ref(false)
const passwordVisible = ref(false)
const passwordSaving = ref(false)
const passwordRef = ref(null)
const reviewVisible = ref(false)
const reviewSaving = ref(false)
const reviewOrder = ref(null)
const orderDrawer = ref(false)
const currentOrder = ref(null)
const profileForm = reactive({ nickname: '', avatar: '', studentNo: '', school: '', college: '', phone: '', email: '' })
const passwordForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const reviewForm = reactive({ rating: 5, tags: [], content: '' })
const reviewTags = ['描述相符', '沟通顺畅', '守时', '态度好', '包装仔细', '略有瑕疵']
const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, min: 6, message: '新密码至少 6 位', trigger: 'blur' }],
  confirmPassword: [{
    validator: (rule, value, callback) => {
      if (!value) callback(new Error('请再次输入新密码'))
      else if (value !== passwordForm.newPassword) callback(new Error('两次输入的密码不一致'))
      else callback()
    },
    trigger: 'blur'
  }]
}
const creditLabel = computed(() => {
  const score = Number(profile.value.creditScore || 100)
  if (score >= 110) return '优秀'
  if (score >= 100) return '良好'
  if (score >= 90) return '一般'
  return '待提升'
})

function switchTab(tab) {
  activeTab.value = tab
  router.replace({ path: '/user', query: { tab } })
  if (tab === 'products') loadProducts()
  if (tab === 'bought' || tab === 'sold') loadOrders()
  if (tab === 'favorites') loadFavorites()
}

function productStatusText(status) {
  return { ON_SALE: '在售', OFF_SHELF: '已下架', LOCKED: '交易中', SOLD: '已售出', DELETED: '已删除' }[status] || status
}

function statusClass(status) {
  return { ON_SALE: 'green', LOCKED: 'orange', SOLD: 'gray', OFF_SHELF: 'gray' }[status] || 'gray'
}

function orderStatusText(status) {
  return {
    PENDING_CONFIRM: '待卖家确认', PENDING_TRADE: '待交易', COMPLETED: '已完成', CANCELLED: '已取消'
  }[status] || status
}

function orderStatusClass(status) {
  return { PENDING_CONFIRM: 'orange', PENDING_TRADE: 'blue', COMPLETED: 'green', CANCELLED: 'gray' }[status] || 'gray'
}

function formatDate(value) {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return String(value).slice(0, 10)
  return `${date.getMonth() + 1}-${String(date.getDate()).padStart(2, '0')}`
}

function formatDateTime(value) {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return String(value).replace('T', ' ').slice(0, 16)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

function formatJoinDate(value) {
  if (!value) return '刚刚'
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? '' : `${date.getFullYear()}.${String(date.getMonth() + 1).padStart(2, '0')}`
}

function isConfirmed(row) {
  return activeTab.value === 'bought' ? row.buyerConfirmed : row.sellerConfirmed
}

async function loadProfile() {
  try {
    const data = await userApi.me()
    profile.value = data
    updateUser({ ...state.user, ...data })
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function loadProducts() {
  productLoading.value = true
  try {
    const data = await productApi.mine({ page: productPage.value, pageSize: 12 })
    myProducts.value = data.records
    productTotal.value = data.total
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    productLoading.value = false
  }
}

async function loadOrders() {
  if (activeTab.value !== 'bought' && activeTab.value !== 'sold') return
  orderLoading.value = true
  try {
    const data = await orderApi.list({
      role: activeTab.value === 'bought' ? 'buyer' : 'seller',
      status: orderStatus.value || undefined,
      page: orderPage.value,
      pageSize: 10
    })
    orders.value = data.records
    orderTotal.value = data.total
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    orderLoading.value = false
  }
}

async function loadFavorites() {
  favoriteLoading.value = true
  try {
    const data = await productApi.favorites({ page: favoritePage.value, pageSize: 12 })
    favorites.value = data.records
    favoriteTotal.value = data.total
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    favoriteLoading.value = false
  }
}

function openProfile() {
  Object.assign(profileForm, {
    nickname: profile.value.nickname,
    avatar: profile.value.avatar,
    studentNo: profile.value.studentNo || '',
    school: profile.value.school || '',
    college: profile.value.college || '',
    phone: profile.value.phone || '',
    email: profile.value.email || ''
  })
  profileVisible.value = true
}

async function saveProfile() {
  if (!profileForm.nickname?.trim()) {
    ElMessage.warning('昵称不能为空')
    return
  }
  profileSaving.value = true
  try {
    const data = await userApi.update(profileForm)
    profile.value = data
    updateUser({ ...state.user, ...data })
    profileVisible.value = false
    ElMessage.success('资料已更新')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    profileSaving.value = false
  }
}

async function savePassword() {
  try {
    await passwordRef.value.validate()
  } catch (e) {
    return
  }
  passwordSaving.value = true
  try {
    await userApi.password({ oldPassword: passwordForm.oldPassword, newPassword: passwordForm.newPassword })
    passwordVisible.value = false
    Object.assign(passwordForm, { oldPassword: '', newPassword: '', confirmPassword: '' })
    ElMessage.success('密码已修改，请牢记新密码')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    passwordSaving.value = false
  }
}

async function changeProductStatus(item, status) {
  const action = status === 'OFF_SHELF' ? '下架' : '上架'
  try {
    await ElMessageBox.confirm(`确定要${action}“${item.title}”吗？`, '操作确认', { type: 'warning' })
    await productApi.changeStatus(item.id, status)
    ElMessage.success(`${action}成功`)
    await Promise.all([loadProducts(), loadProfile()])
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message)
  }
}

async function deleteProduct(item) {
  try {
    await ElMessageBox.confirm('删除后商品将不再展示，确定继续吗？', '删除商品', { type: 'warning' })
    await productApi.remove(item.id)
    ElMessage.success('商品已删除')
    await Promise.all([loadProducts(), loadProfile()])
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message)
  }
}

async function sellerConfirm(row) {
  try {
    await ElMessageBox.confirm('确认接单后，商品会为买家锁定，其他同学将无法下单。', '确认接单', { type: 'warning' })
    await orderApi.sellerConfirm(row.id)
    ElMessage.success('已确认接单，请尽快与买家约定交易时间')
    await loadOrders()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message)
  }
}

async function confirmTrade(row) {
  try {
    await ElMessageBox.confirm('请确认已经当面查验商品并完成交易，确认后订单将进入完成状态。', '确认交易', { type: 'warning' })
    await orderApi.confirm(row.id)
    ElMessage.success('已确认，等待对方确认后订单完成')
    await loadOrders()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message)
  }
}

async function cancelOrder(row) {
  try {
    const { value } = await ElMessageBox.prompt('请填写取消原因，便于对方了解情况。', '取消订单', {
      inputPlaceholder: '例如：临时有事，改天再约',
      inputValidator: (val) => (val && val.trim() ? true : '请填写取消原因'),
      confirmButtonText: '确认取消',
      cancelButtonText: '再想想'
    })
    await orderApi.cancel(row.id, value.trim())
    ElMessage.success('订单已取消，商品已自动释放')
    await loadOrders()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message)
  }
}

function openReview(row) {
  reviewOrder.value = row
  reviewForm.rating = 5
  reviewForm.tags = []
  reviewForm.content = ''
  reviewVisible.value = true
}

async function submitReview() {
  if (!reviewForm.rating) {
    ElMessage.warning('请选择评分')
    return
  }
  reviewSaving.value = true
  try {
    await reviewApi.create({
      orderId: reviewOrder.value.id,
      rating: reviewForm.rating,
      tags: reviewForm.tags.join(','),
      content: reviewForm.content
    })
    reviewVisible.value = false
    ElMessage.success('评价已提交，感谢你的反馈')
    await Promise.all([loadOrders(), loadProfile()])
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    reviewSaving.value = false
  }
}

function openOrderDetail(row) {
  currentOrder.value = row
  orderDrawer.value = true
}

watch(
  () => route.query.tab,
  (tab) => {
    const next = ['products', 'bought', 'sold', 'favorites'].includes(tab) ? tab : 'products'
    if (next === activeTab.value && (next === 'products' || orders.value.length || favorites.value.length)) return
    activeTab.value = next
    if (next === 'products') loadProducts()
    if (next === 'bought' || next === 'sold') loadOrders()
    if (next === 'favorites') loadFavorites()
  }
)

onMounted(async () => {
  const tab = ['products', 'bought', 'sold', 'favorites'].includes(route.query.tab) ? route.query.tab : 'products'
  activeTab.value = tab
  await loadProfile()
  if (tab === 'products') await loadProducts()
  if (tab === 'bought' || tab === 'sold') await loadOrders()
  if (tab === 'favorites') await loadFavorites()
  if (!favorites.value.length) {
    try {
      const data = await productApi.favorites({ page: 1, pageSize: 1 })
      favoriteTotal.value = data.total
    } catch (e) {
      // 收藏总数用于侧栏展示，失败时保留 0
    }
  }
})
</script>

<style scoped>
.user-page {
  background: #f8f4ec;
}

.profile-banner {
  position: relative;
  overflow: hidden;
  border-radius: 18px;
  background: #243b30;
  color: #f5f1e8;
  padding: 26px 30px 0;
}

.banner-texture {
  position: absolute;
  right: -100px;
  top: -120px;
  width: 380px;
  height: 380px;
  border: 1px solid rgba(240, 199, 159, 0.18);
  border-radius: 50%;
}

.banner-texture::after {
  content: "";
  position: absolute;
  inset: 45px;
  border: 1px solid rgba(240, 199, 159, 0.12);
  border-radius: 50%;
}

.profile-main {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 18px;
}

.profile-avatar {
  border: 2px solid rgba(255, 255, 255, 0.28);
}

.profile-info {
  min-width: 0;
}

.name-row {
  display: flex;
  align-items: center;
  gap: 9px;
}

.name-row h1 {
  margin: 0;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 25px;
  font-weight: 500;
}

.verified {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  padding: 2px 7px;
  border-radius: 999px;
  background: rgba(240, 199, 159, 0.16);
  color: #f0c79f;
  font-size: 9px;
}

.profile-info > p {
  margin: 6px 0 9px;
  color: #aebdb3;
  font-size: 11px;
}

.profile-badges {
  display: flex;
  gap: 14px;
  color: #96a99d;
  font-size: 10px;
}

.profile-badges span {
  display: inline-flex;
  align-items: center;
  gap: 3px;
}

.profile-actions {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 6px;
}

.profile-actions :deep(.el-button) {
  border-color: rgba(255, 255, 255, 0.25);
  color: #e4ece6;
  background: rgba(255, 255, 255, 0.06);
}

.profile-actions .password-btn {
  border: 0;
  color: #a8b9af;
}

.profile-stats {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 0;
  margin-top: 26px;
  padding: 16px 0;
  border-top: 1px solid rgba(255, 255, 255, 0.12);
}

.profile-stats button {
  min-width: 108px;
  padding: 0 20px;
  border: 0;
  border-right: 1px solid rgba(255, 255, 255, 0.1);
  background: transparent;
  color: #f5f1e8;
  text-align: left;
  cursor: pointer;
}

.profile-stats button:first-child {
  padding-left: 0;
}

.profile-stats button:hover strong {
  color: #f0c79f;
}

.profile-stats strong {
  display: block;
  font-family: Georgia, serif;
  font-size: 25px;
  font-weight: 400;
}

.profile-stats span {
  color: #9eb0a4;
  font-size: 9px;
}

.rating-block {
  margin-left: auto;
  text-align: right;
}

.rating-block strong {
  display: block;
  color: #f0c79f;
  font-family: Georgia, serif;
  font-size: 24px;
  font-weight: 400;
}

.rating-block :deep(.el-rate) {
  height: 14px;
}

.rating-block :deep(.el-rate__icon) {
  margin-right: 1px;
  font-size: 12px;
}

.center-layout {
  display: grid;
  grid-template-columns: 210px minmax(0, 1fr);
  gap: 22px;
  margin-top: 24px;
  align-items: start;
}

.center-nav {
  padding: 16px 12px;
  position: sticky;
  top: 94px;
}

.nav-title {
  padding: 3px 10px 12px;
  color: #9d9486;
  font-size: 10px;
  letter-spacing: 1px;
}

.center-nav > button {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 10px;
  border: 0;
  border-radius: 7px;
  background: transparent;
  color: #647169;
  font-size: 12px;
  text-align: left;
  cursor: pointer;
}

.center-nav > button:hover {
  background: #f7f2e9;
}

.center-nav > button.active {
  background: var(--qh-green-soft);
  color: var(--qh-green-dark);
}

.center-nav > button em {
  margin-left: auto;
  color: #a6ada7;
  font-family: Georgia, serif;
  font-size: 11px;
  font-style: normal;
}

.nav-divider {
  height: 1px;
  margin: 12px 10px;
  background: #f0ebe1;
}

.credit-card {
  padding: 5px 10px 8px;
}

.credit-card > span {
  color: #9b9285;
  font-size: 9px;
}

.credit-card > strong {
  display: block;
  margin: 3px 0 7px;
  color: #b17744;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 17px;
}

.credit-bar {
  height: 4px;
  overflow: hidden;
  border-radius: 4px;
  background: #eee7dc;
}

.credit-bar i {
  display: block;
  height: 100%;
  border-radius: 4px;
  background: #c48d5d;
}

.credit-card p {
  margin: 8px 0 0;
  color: #a0a7a1;
  font-size: 9px;
  line-height: 1.6;
}

.center-content {
  min-width: 0;
}

.content-panel {
  padding: 24px;
  min-height: 420px;
}

.content-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.content-head h2 {
  margin: 0;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 22px;
  font-weight: 600;
}

.content-head p {
  margin: 6px 0 0;
  color: #949d97;
  font-size: 11px;
}

.my-product-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
}

.my-product {
  overflow: hidden;
  border: 1px solid #eee8dd;
  border-radius: 10px;
  background: #fffdf9;
}

.my-cover {
  position: relative;
  aspect-ratio: 4 / 3;
  overflow: hidden;
  background: #eee;
  cursor: pointer;
}

.my-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.status-mark {
  position: absolute;
  left: 8px;
  top: 8px;
  padding: 2px 7px;
  border-radius: 3px;
  background: rgba(47, 107, 82, 0.9);
  color: #fff;
  font-size: 9px;
}

.status-mark.orange {
  background: rgba(190, 125, 60, 0.92);
}

.status-mark.gray {
  background: rgba(85, 90, 86, 0.8);
}

.my-body {
  padding: 10px;
}

.my-body h3 {
  margin: 0;
  height: 36px;
  overflow: hidden;
  font-size: 12px;
  font-weight: 500;
  line-height: 1.5;
  cursor: pointer;
}

.my-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 7px;
}

.my-meta .qh-price {
  font-size: 18px;
}

.my-meta small {
  color: #a1a8a2;
  font-size: 8px;
}

.my-actions {
  display: flex;
  gap: 9px;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid #f2ede4;
}

.my-actions button,
.table-actions button {
  padding: 0;
  border: 0;
  background: none;
  color: #7c8980;
  font-size: 10px;
  cursor: pointer;
}

.my-actions button:hover,
.table-actions button:hover {
  color: var(--qh-green);
}

.my-actions button.danger:hover,
.table-actions button.danger:hover {
  color: #b54f45;
}

.locked-hint {
  color: #a7ada7;
  font-size: 9px;
}

.order-table :deep(.el-table__cell) {
  padding: 8px 0;
}

.order-product {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.order-product img {
  width: 48px;
  height: 40px;
  border-radius: 4px;
  object-fit: cover;
}

.order-product div {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.order-product strong {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-size: 11px;
  font-weight: 500;
}

.order-product span {
  color: #a1a8a2;
  font-family: "Times New Roman", serif;
  font-size: 9px;
}

.order-status {
  display: inline-block;
  padding: 2px 7px;
  border-radius: 3px;
  background: #eef4f0;
  color: var(--qh-green);
  font-size: 9px;
}

.order-status.orange {
  background: #fbf1e5;
  color: #a76d35;
}

.order-status.blue {
  background: #edf2f6;
  color: #4e7184;
}

.order-status.gray {
  background: #f0efec;
  color: #818781;
}

.confirm-flags {
  margin-top: 4px;
  color: #a3aaa4;
  font-size: 8px;
  line-height: 1.4;
}

.table-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
}

.table-actions button.primary {
  color: var(--qh-green);
  font-weight: 500;
}

.table-actions .done {
  color: #b0b5b1;
  font-size: 9px;
}

.dialog-two {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.review-dialog .review-product {
  display: flex;
  align-items: center;
  gap: 9px;
  margin-bottom: 16px;
  padding: 9px;
  border-radius: 6px;
  background: #f8f5ee;
  font-size: 11px;
}

.review-dialog .review-product img {
  width: 48px;
  height: 40px;
  border-radius: 4px;
  object-fit: cover;
}

.tag-label {
  margin: 14px 0 8px;
  color: #6d7971;
  font-size: 11px;
}

.review-dialog :deep(.el-checkbox-group) {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin-bottom: 14px;
}

.review-dialog :deep(.el-checkbox-button__inner) {
  padding: 5px 10px;
  border: 1px solid #e7dfd2 !important;
  border-radius: 4px !important;
  box-shadow: none !important;
  font-size: 10px;
}

.review-dialog :deep(.el-checkbox-button.is-checked .el-checkbox-button__inner) {
  border-color: var(--qh-green) !important;
  background: var(--qh-green);
}

.order-detail {
  padding: 0 2px;
}

.detail-no {
  color: #9ea59f;
  font-family: "Times New Roman", serif;
  font-size: 10px;
}

.detail-product {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 15px 0 22px;
  padding: 9px;
  border-radius: 7px;
  background: #f8f5ee;
}

.detail-product img {
  width: 54px;
  height: 45px;
  border-radius: 5px;
  object-fit: cover;
}

.detail-product div {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.detail-product strong {
  font-size: 11px;
}

.detail-product span {
  color: #b45f2f;
  font-family: Georgia, serif;
  font-size: 13px;
}

.order-detail :deep(.el-timeline-item__timestamp) {
  font-size: 9px;
}

.order-detail :deep(.el-timeline-item__content) {
  color: #59665e;
  font-size: 11px;
}

@media (max-width: 1000px) {
  .center-layout {
    grid-template-columns: 1fr;
  }

  .center-nav {
    position: static;
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 2px;
  }

  .nav-title,
  .nav-divider,
  .credit-card {
    display: none;
  }

  .center-nav > button {
    width: auto;
  }

  .my-product-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 760px) {
  .profile-banner {
    padding: 20px 16px 0;
  }

  .profile-main {
    flex-wrap: wrap;
  }

  .profile-actions {
    width: 100%;
    margin-left: 0;
  }

  .profile-stats {
    overflow-x: auto;
  }

  .profile-stats button {
    min-width: 88px;
    padding: 0 12px;
  }

  .rating-block {
    display: none;
  }

  .center-nav > button em {
    display: none;
  }

  .content-panel {
    padding: 15px;
  }

  .content-head {
    display: block;
  }

  .content-head > .el-button,
  .content-head > .el-select {
    margin-top: 10px;
  }

  .my-product-grid {
    grid-template-columns: 1fr 1fr;
    gap: 8px;
  }
}
</style>
