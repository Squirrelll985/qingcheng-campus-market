<template>
  <div class="admin-page">
    <div class="admin-shell">
      <aside class="admin-aside">
        <div class="aside-brand">
          <span class="aside-mark">青</span>
          <div><strong>青橙后台</strong><small>PLATFORM CONSOLE</small></div>
        </div>
        <div class="aside-label">工作台</div>
        <button v-for="menu in menus" :key="menu.key" class="menu-item" :class="{ active: activeMenu === menu.key }" @click="switchMenu(menu.key)">
          <el-icon><component :is="menu.icon" /></el-icon>
          <span>{{ menu.label }}</span>
          <em v-if="menu.key === 'orders' && stats.pendingOrderCount">{{ stats.pendingOrderCount }}</em>
        </button>
        <div class="aside-bottom">
          <div class="admin-identity">
            <el-avatar :size="30" :src="state.user?.avatar">{{ state.user?.nickname?.slice(0, 1) }}</el-avatar>
            <div><strong>{{ state.user?.nickname }}</strong><span>平台管理员</span></div>
          </div>
          <router-link to="/" class="back-site"><el-icon><Back /></el-icon>返回前台</router-link>
        </div>
      </aside>

      <main class="admin-main">
        <header class="admin-header">
          <div>
            <h1>{{ currentMenu.label }}</h1>
            <p>{{ currentMenu.desc }}</p>
          </div>
          <div class="header-right">
            <span class="today">{{ todayText }}</span>
            <el-button text @click="refreshCurrent"><el-icon><Refresh /></el-icon>刷新</el-button>
          </div>
        </header>

        <section v-if="activeMenu === 'dashboard'" class="admin-content">
          <div class="stat-grid">
            <div class="stat-card">
              <span class="stat-label">注册用户</span>
              <strong>{{ stats.userCount || 0 }}</strong>
              <div class="stat-foot"><el-icon><User /></el-icon>校园用户总数</div>
            </div>
            <div class="stat-card">
              <span class="stat-label">在售闲置</span>
              <strong>{{ stats.onSaleCount || 0 }}</strong>
              <div class="stat-foot"><el-icon><Goods /></el-icon>共 {{ stats.productCount || 0 }} 件商品</div>
            </div>
            <div class="stat-card">
              <span class="stat-label">累计订单</span>
              <strong>{{ stats.orderCount || 0 }}</strong>
              <div class="stat-foot"><el-icon><Document /></el-icon>今日新增 {{ stats.todayOrderCount || 0 }}</div>
            </div>
            <div class="stat-card accent">
              <span class="stat-label">累计成交额</span>
              <strong><small>¥</small>{{ Number(stats.totalAmount || 0).toLocaleString() }}</strong>
              <div class="stat-foot"><el-icon><Wallet /></el-icon>今日 ¥{{ Number(stats.todayAmount || 0).toFixed(2) }}</div>
            </div>
          </div>

          <div class="dashboard-grid">
            <div class="chart-card qh-panel">
              <div class="chart-head">
                <div><h3>近 7 天订单趋势</h3><p>按订单创建时间统计，金额为已完成订单成交额。</p></div>
                <span class="legend-dot">订单量</span>
              </div>
              <div class="bar-chart">
                <div v-for="item in stats.dailyStats || []" :key="item.date" class="bar-col">
                  <div class="bar-value">{{ item.orderCount }}</div>
                  <div class="bar-track"><i :style="{ height: `${barHeight(item.orderCount)}%` }"></i></div>
                  <span>{{ item.date }}</span>
                </div>
              </div>
            </div>

            <div class="pending-card qh-panel">
              <div class="chart-head">
                <div><h3>待处理事项</h3><p>及时处理可以让交易流转更顺畅。</p></div>
              </div>
              <div class="pending-list">
                <button @click="switchMenu('orders')"><span class="pending-num">{{ stats.pendingOrderCount || 0 }}</span><div><strong>进行中的订单</strong><small>待卖家确认或待双方确认</small></div><el-icon><ArrowRight /></el-icon></button>
                <button @click="switchMenu('products')"><span class="pending-num">{{ stats.productCount || 0 }}</span><div><strong>商品管理</strong><small>查看全部商品与违规下架</small></div><el-icon><ArrowRight /></el-icon></button>
                <button @click="switchMenu('users')"><span class="pending-num">{{ stats.userCount || 0 }}</span><div><strong>用户与认证</strong><small>审核学生认证、处理异常账号</small></div><el-icon><ArrowRight /></el-icon></button>
              </div>
            </div>

            <div class="category-card qh-panel">
              <div class="chart-head"><div><h3>分类商品分布</h3><p>了解校园闲置的主要构成。</p></div></div>
              <div v-for="cat in stats.categoryStats || []" :key="cat.name" class="category-row">
                <span class="cat-name">{{ cat.name }}</span>
                <div class="cat-track"><i :style="{ width: `${categoryWidth(cat.value)}%` }"></i></div>
                <span class="cat-value">{{ cat.value }}</span>
              </div>
            </div>

            <div class="recent-card qh-panel">
              <div class="chart-head"><div><h3>最近订单</h3><p>按创建时间倒序展示。</p></div><button class="text-link" @click="switchMenu('orders')">全部订单</button></div>
              <div v-for="row in recentOrders" :key="row.id" class="recent-row">
                <img :src="row.productCover" />
                <div><strong>{{ row.productTitle }}</strong><span>{{ row.orderNo }} · {{ row.buyerNickname }} → {{ row.sellerNickname }}</span></div>
                <span class="recent-amount">¥{{ Number(row.amount).toFixed(2) }}</span>
              </div>
              <div v-if="!recentOrders.length" class="qh-empty small">暂无订单</div>
            </div>
          </div>
        </section>

        <section v-else-if="activeMenu === 'products'" class="admin-content">
          <div class="table-panel qh-panel">
            <div class="toolbar">
              <el-input v-model="productKeyword" placeholder="搜索商品标题或描述" clearable style="width: 260px" @keyup.enter="loadAdminProducts">
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
              <el-select v-model="productStatus" clearable placeholder="全部状态" style="width: 130px" @change="loadAdminProducts">
                <el-option label="在售" value="ON_SALE" />
                <el-option label="已下架" value="OFF_SHELF" />
                <el-option label="交易中" value="LOCKED" />
                <el-option label="已售出" value="SOLD" />
                <el-option label="已删除" value="DELETED" />
              </el-select>
              <el-button type="primary" plain @click="loadAdminProducts">查询</el-button>
            </div>
            <el-table v-loading="productLoading" :data="adminProducts" row-key="id">
              <el-table-column label="商品" min-width="250">
                <template #default="{ row }">
                  <div class="admin-product"><img :src="row.cover" /><div><strong>{{ row.title }}</strong><span>{{ row.categoryName }} · {{ row.conditionLevel }}</span></div></div>
                </template>
              </el-table-column>
              <el-table-column label="卖家" width="100" prop="sellerNickname" />
              <el-table-column label="价格" width="100"><template #default="{ row }"><span class="qh-price">¥{{ Number(row.price).toFixed(2) }}</span></template></el-table-column>
              <el-table-column label="状态" width="95"><template #default="{ row }"><el-tag :type="productTag(row.status)" size="small" effect="plain">{{ productStatusText(row.status) }}</el-tag></template></el-table-column>
              <el-table-column label="浏览/收藏" width="100"><template #default="{ row }">{{ row.viewCount }} / {{ row.favoriteCount }}</template></el-table-column>
              <el-table-column label="发布时间" width="110"><template #default="{ row }">{{ formatDate(row.createdAt) }}</template></el-table-column>
              <el-table-column label="操作" width="150" fixed="right">
                <template #default="{ row }">
                  <div class="table-actions">
                    <button v-if="row.status === 'ON_SALE'" @click="adminProductStatus(row, 'OFF_SHELF')">下架</button>
                    <button v-if="row.status === 'OFF_SHELF'" @click="adminProductStatus(row, 'ON_SALE')">上架</button>
                    <button v-if="!['DELETED', 'LOCKED', 'SOLD'].includes(row.status)" class="danger" @click="adminProductStatus(row, 'DELETED')">删除</button>
                  </div>
                </template>
              </el-table-column>
            </el-table>
            <el-pagination v-if="productTotal > 10" v-model:current-page="productPage" :page-size="10" :total="productTotal" layout="prev, pager, next" @current-change="loadAdminProducts" />
          </div>
        </section>

        <section v-else-if="activeMenu === 'orders'" class="admin-content">
          <div class="table-panel qh-panel">
            <div class="toolbar">
              <el-input v-model="orderKeyword" placeholder="订单号、商品或用户昵称" clearable style="width: 270px" @keyup.enter="loadAdminOrders">
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
              <el-select v-model="orderFilterStatus" clearable placeholder="全部状态" style="width: 140px" @change="loadAdminOrders">
                <el-option label="待卖家确认" value="PENDING_CONFIRM" />
                <el-option label="待交易" value="PENDING_TRADE" />
                <el-option label="已完成" value="COMPLETED" />
                <el-option label="已取消" value="CANCELLED" />
              </el-select>
              <el-button type="primary" plain @click="loadAdminOrders">查询</el-button>
            </div>
            <el-table v-loading="orderLoading" :data="adminOrders" row-key="id">
              <el-table-column label="订单号" width="170" prop="orderNo" />
              <el-table-column label="商品" min-width="210"><template #default="{ row }"><div class="admin-product"><img :src="row.productCover" /><div><strong>{{ row.productTitle }}</strong><span>{{ row.tradeLocation }}</span></div></div></template></el-table-column>
              <el-table-column label="买卖双方" width="140"><template #default="{ row }"><div class="party"><span>买：{{ row.buyerNickname }}</span><span>卖：{{ row.sellerNickname }}</span></div></template></el-table-column>
              <el-table-column label="金额" width="95"><template #default="{ row }"><span class="qh-price">¥{{ Number(row.amount).toFixed(2) }}</span></template></el-table-column>
              <el-table-column label="状态" width="105"><template #default="{ row }"><el-tag :type="orderTag(row.status)" size="small" effect="plain">{{ orderStatusText(row.status) }}</el-tag></template></el-table-column>
              <el-table-column label="下单时间" width="115"><template #default="{ row }">{{ formatDate(row.createdAt) }}</template></el-table-column>
            </el-table>
            <div v-if="!orderLoading && !adminOrders.length" class="qh-empty small">暂无订单数据</div>
            <el-pagination v-if="orderTotal > 10" v-model:current-page="orderPage" :page-size="10" :total="orderTotal" layout="prev, pager, next" @current-change="loadAdminOrders" />
          </div>
        </section>

        <section v-else-if="activeMenu === 'users'" class="admin-content">
          <div class="table-panel qh-panel">
            <div class="toolbar">
              <el-input v-model="userKeyword" placeholder="用户名、昵称、学号或学校" clearable style="width: 280px" @keyup.enter="loadUsers">
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
              <el-select v-model="userStatusFilter" clearable placeholder="全部状态" style="width: 120px" @change="loadUsers">
                <el-option label="正常" :value="1" />
                <el-option label="停用" :value="0" />
              </el-select>
              <el-button type="primary" plain @click="loadUsers">查询</el-button>
            </div>
            <el-table v-loading="userLoading" :data="users" row-key="id">
              <el-table-column label="用户" min-width="180"><template #default="{ row }"><div class="user-cell"><el-avatar :size="32" :src="row.avatar">{{ row.nickname?.slice(0, 1) }}</el-avatar><div><strong>{{ row.nickname }}</strong><span>@{{ row.username }}</span></div></div></template></el-table-column>
              <el-table-column label="学校 / 学院" min-width="160"><template #default="{ row }">{{ row.school || '—' }}<br /><span class="sub">{{ row.college || '未填写' }}</span></template></el-table-column>
              <el-table-column label="学号" width="115" prop="studentNo" />
              <el-table-column label="信用分" width="85" prop="creditScore" />
              <el-table-column label="学生认证" width="95"><template #default="{ row }"><el-tag :type="row.studentVerified ? 'success' : 'info'" size="small" effect="plain">{{ row.studentVerified ? '已认证' : '未认证' }}</el-tag></template></el-table-column>
              <el-table-column label="状态" width="80"><template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small" effect="plain">{{ row.status === 1 ? '正常' : '停用' }}</el-tag></template></el-table-column>
              <el-table-column label="操作" width="165" fixed="right">
                <template #default="{ row }">
                  <div class="table-actions">
                    <button v-if="!row.studentVerified" @click="verifyUser(row, 1)">通过认证</button>
                    <button v-else @click="verifyUser(row, 0)">取消认证</button>
                    <button v-if="row.role !== 'ADMIN'" :class="{ danger: row.status === 1 }" @click="toggleUser(row)">{{ row.status === 1 ? '停用' : '启用' }}</button>
                  </div>
                </template>
              </el-table-column>
            </el-table>
            <el-pagination v-if="userTotal > 10" v-model:current-page="userPage" :page-size="10" :total="userTotal" layout="prev, pager, next" @current-change="loadUsers" />
          </div>
        </section>

        <section v-else-if="activeMenu === 'categories'" class="admin-content">
          <div class="table-panel qh-panel">
            <div class="toolbar">
              <div class="toolbar-title">商品分类</div>
              <el-button type="primary" plain @click="openCategory()"><el-icon><Plus /></el-icon>新增分类</el-button>
            </div>
            <el-table :data="adminCategories" row-key="id">
              <el-table-column label="分类名称" min-width="180" prop="name" />
              <el-table-column label="图标标识" width="150" prop="icon" />
              <el-table-column label="排序" width="90" prop="sort" />
              <el-table-column label="状态" width="100"><template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'" size="small" effect="plain">{{ row.status === 1 ? '启用' : '停用' }}</el-tag></template></el-table-column>
              <el-table-column label="操作" width="160"><template #default="{ row }"><div class="table-actions"><button @click="openCategory(row)">编辑</button><button :class="{ danger: row.status === 1 }" @click="toggleCategory(row)">{{ row.status === 1 ? '停用' : '启用' }}</button></div></template></el-table-column>
            </el-table>
          </div>
        </section>

        <section v-else class="admin-content">
          <div class="config-panel qh-panel">
            <div class="chart-head"><div><h3>信用分规则</h3><p>修改后立即影响后续评价产生的信用分变动，历史记录不会重算。</p></div></div>
            <div class="config-grid">
              <div v-for="item in configs" :key="item.configKey" class="config-item">
                <label>{{ item.description }}</label>
                <el-input v-model="configForm[item.configKey]" type="number">
                  <template #suffix>分</template>
                </el-input>
                <code>{{ item.configKey }}</code>
              </div>
            </div>
            <div class="config-note">信用分范围为 0-150 分，初始 100 分。建议好评 +2、中评 0、差评 -3。</div>
            <el-button type="primary" :loading="configSaving" @click="saveConfigs">保存配置</el-button>
          </div>
        </section>
      </main>
    </div>

    <el-dialog v-model="categoryVisible" :title="categoryForm.id ? '编辑分类' : '新增分类'" width="420px">
      <el-form :model="categoryForm" label-position="top">
        <el-form-item label="分类名称"><el-input v-model="categoryForm.name" maxlength="30" placeholder="例如：教材书籍" /></el-form-item>
        <el-form-item label="图标标识"><el-input v-model="categoryForm.icon" maxlength="40" placeholder="Element Plus 图标名，例如 Reading" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="categoryForm.sort" :min="1" :max="999" style="width: 100%" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="categoryForm.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="停用" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="categoryVisible = false">取消</el-button>
        <el-button type="primary" :loading="categorySaving" @click="saveCategory">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowRight, Back, DataAnalysis, Document, Goods, Menu, Plus, Refresh,
  Search, Setting, User, Wallet
} from '@element-plus/icons-vue'
import { adminApi } from '../api'
import { useUserStore } from '../store/user'

const { state } = useUserStore()
const activeMenu = ref('dashboard')
const stats = ref({})
const recentOrders = ref([])
const adminProducts = ref([])
const productLoading = ref(false)
const productKeyword = ref('')
const productStatus = ref('')
const productPage = ref(1)
const productTotal = ref(0)
const adminOrders = ref([])
const orderLoading = ref(false)
const orderKeyword = ref('')
const orderFilterStatus = ref('')
const orderPage = ref(1)
const orderTotal = ref(0)
const users = ref([])
const userLoading = ref(false)
const userKeyword = ref('')
const userStatusFilter = ref()
const userPage = ref(1)
const userTotal = ref(0)
const adminCategories = ref([])
const categoryVisible = ref(false)
const categorySaving = ref(false)
const categoryForm = reactive({ id: null, name: '', icon: 'Goods', sort: 99, status: 1 })
const configs = ref([])
const configForm = reactive({})
const configSaving = ref(false)

const menus = [
  { key: 'dashboard', label: '数据概览', desc: '平台运行情况与近期交易一览', icon: DataAnalysis },
  { key: 'products', label: '商品管理', desc: '查看商品、处理违规内容与上下架', icon: Goods },
  { key: 'orders', label: '订单管理', desc: '查看交易订单与订单状态', icon: Document },
  { key: 'users', label: '用户管理', desc: '用户状态与学生认证审核', icon: User },
  { key: 'categories', label: '分类管理', desc: '维护校园闲置分类与排序', icon: Menu },
  { key: 'configs', label: '系统配置', desc: '配置信用分规则等平台参数', icon: Setting }
]
const currentMenu = computed(() => menus.find((item) => item.key === activeMenu.value) || menus[0])
const todayText = computed(() => {
  const now = new Date()
  return `${now.getFullYear()} 年 ${now.getMonth() + 1} 月 ${now.getDate()} 日`
})

function formatDate(value) {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return String(value).slice(0, 10)
  return `${date.getMonth() + 1}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

function productStatusText(status) {
  return { ON_SALE: '在售', OFF_SHELF: '已下架', LOCKED: '交易中', SOLD: '已售出', DELETED: '已删除' }[status] || status
}

function productTag(status) {
  return { ON_SALE: 'success', OFF_SHELF: 'info', LOCKED: 'warning', SOLD: 'info', DELETED: 'danger' }[status] || 'info'
}

function orderStatusText(status) {
  return { PENDING_CONFIRM: '待确认', PENDING_TRADE: '待交易', COMPLETED: '已完成', CANCELLED: '已取消' }[status] || status
}

function orderTag(status) {
  return { PENDING_CONFIRM: 'warning', PENDING_TRADE: 'primary', COMPLETED: 'success', CANCELLED: 'info' }[status] || 'info'
}

function barHeight(value) {
  const max = Math.max(...(stats.value.dailyStats || []).map((item) => Number(item.orderCount || 0)), 1)
  return Math.max((Number(value || 0) / max) * 100, value ? 10 : 3)
}

function categoryWidth(value) {
  const max = Math.max(...(stats.value.categoryStats || []).map((item) => Number(item.value || 0)), 1)
  return Math.max((Number(value || 0) / max) * 100, 3)
}

async function loadStats() {
  try {
    stats.value = await adminApi.stats()
    const orderData = await adminApi.orders({ page: 1, pageSize: 5 })
    recentOrders.value = orderData.records
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function loadAdminProducts() {
  productLoading.value = true
  try {
    const data = await adminApi.products({
      keyword: productKeyword.value || undefined,
      status: productStatus.value || undefined,
      page: productPage.value,
      pageSize: 10
    })
    adminProducts.value = data.records
    productTotal.value = data.total
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    productLoading.value = false
  }
}

async function loadAdminOrders() {
  orderLoading.value = true
  try {
    const data = await adminApi.orders({
      keyword: orderKeyword.value || undefined,
      status: orderFilterStatus.value || undefined,
      page: orderPage.value,
      pageSize: 10
    })
    adminOrders.value = data.records
    orderTotal.value = data.total
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    orderLoading.value = false
  }
}

async function loadUsers() {
  userLoading.value = true
  try {
    const data = await adminApi.users({
      keyword: userKeyword.value || undefined,
      status: userStatusFilter.value === '' || userStatusFilter.value === null ? undefined : userStatusFilter.value,
      page: userPage.value,
      pageSize: 10
    })
    users.value = data.records
    userTotal.value = data.total
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    userLoading.value = false
  }
}

async function loadCategories() {
  try {
    adminCategories.value = await adminApi.categories()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function loadConfigs() {
  try {
    configs.value = await adminApi.configs()
    configs.value.forEach((item) => { configForm[item.configKey] = item.configValue })
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function switchMenu(key) {
  activeMenu.value = key
  if (key === 'dashboard') await loadStats()
  if (key === 'products') await loadAdminProducts()
  if (key === 'orders') await loadAdminOrders()
  if (key === 'users') await loadUsers()
  if (key === 'categories') await loadCategories()
  if (key === 'configs') await loadConfigs()
}

async function refreshCurrent() {
  await switchMenu(activeMenu.value)
}

async function adminProductStatus(row, status) {
  const action = status === 'DELETED' ? '删除' : status === 'OFF_SHELF' ? '下架' : '上架'
  try {
    await ElMessageBox.confirm(`确定要${action}“${row.title}”吗？`, '商品操作', { type: 'warning' })
    await adminApi.productStatus(row.id, status)
    ElMessage.success(`${action}成功`)
    await loadAdminProducts()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message)
  }
}

async function toggleUser(row) {
  const next = row.status === 1 ? 0 : 1
  try {
    await ElMessageBox.confirm(`确定要${next === 1 ? '启用' : '停用'}用户“${row.nickname}”吗？`, '用户状态', { type: 'warning' })
    await adminApi.userStatus(row.id, next)
    ElMessage.success('用户状态已更新')
    await loadUsers()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message)
  }
}

async function verifyUser(row, verified) {
  try {
    await adminApi.verify(row.id, verified)
    ElMessage.success(verified ? '已通过学生认证' : '已取消学生认证')
    await loadUsers()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

function openCategory(row) {
  Object.assign(categoryForm, row ? {
    id: row.id, name: row.name, icon: row.icon, sort: row.sort, status: row.status
  } : { id: null, name: '', icon: 'Goods', sort: 99, status: 1 })
  categoryVisible.value = true
}

async function saveCategory() {
  if (!categoryForm.name.trim()) {
    ElMessage.warning('请填写分类名称')
    return
  }
  categorySaving.value = true
  try {
    if (categoryForm.id) {
      await adminApi.updateCategory(categoryForm.id, categoryForm)
    } else {
      await adminApi.createCategory(categoryForm)
    }
    categoryVisible.value = false
    ElMessage.success('分类已保存')
    await loadCategories()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    categorySaving.value = false
  }
}

async function toggleCategory(row) {
  const next = row.status === 1 ? 0 : 1
  try {
    await adminApi.categoryStatus(row.id, next)
    ElMessage.success('分类状态已更新')
    await loadCategories()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function saveConfigs() {
  configSaving.value = true
  try {
    await adminApi.updateConfigs({ ...configForm })
    ElMessage.success('配置已保存')
    await loadConfigs()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    configSaving.value = false
  }
}

onMounted(loadStats)
</script>

<style scoped>
.admin-page {
  min-height: calc(100vh - 74px);
  background: #f5f2ea;
}

.admin-shell {
  display: grid;
  grid-template-columns: 222px minmax(0, 1fr);
  min-height: calc(100vh - 74px);
}

.admin-aside {
  position: sticky;
  top: 74px;
  height: calc(100vh - 74px);
  display: flex;
  flex-direction: column;
  padding: 22px 14px 16px;
  background: #24362c;
  color: #dbe5de;
}

.aside-brand {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 0 8px 22px;
}

.aside-mark {
  display: grid;
  place-items: center;
  width: 34px;
  height: 34px;
  border-radius: 9px 9px 9px 2px;
  background: #d9b58f;
  color: #2e4c3b;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 18px;
}

.aside-brand strong {
  display: block;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 15px;
  font-weight: 500;
  color: #f2f5f2;
}

.aside-brand small {
  display: block;
  margin-top: 2px;
  color: #7d9285;
  font-family: Georgia, serif;
  font-size: 7px;
  letter-spacing: 1px;
}

.aside-label {
  padding: 0 10px 8px;
  color: #74897b;
  font-size: 9px;
  letter-spacing: 1px;
}

.menu-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 9px;
  width: 100%;
  padding: 10px;
  border: 0;
  border-radius: 7px;
  background: transparent;
  color: #a9b9ae;
  font-size: 11px;
  text-align: left;
  cursor: pointer;
  transition: 0.2s;
}

.menu-item:hover {
  background: rgba(255, 255, 255, 0.05);
  color: #f0f4f1;
}

.menu-item.active {
  background: rgba(217, 181, 143, 0.13);
  color: #f1d6b7;
}

.menu-item.active::before {
  content: "";
  position: absolute;
  left: -14px;
  top: 9px;
  bottom: 9px;
  width: 2px;
  background: #d9b58f;
}

.menu-item em {
  margin-left: auto;
  min-width: 18px;
  height: 18px;
  padding: 0 4px;
  border-radius: 9px;
  background: #c27c43;
  color: #fff;
  font-family: Georgia, serif;
  font-size: 9px;
  font-style: normal;
  line-height: 18px;
  text-align: center;
}

.aside-bottom {
  margin-top: auto;
  padding-top: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.admin-identity {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 4px 13px;
}

.admin-identity strong {
  display: block;
  color: #e4ebe6;
  font-size: 11px;
  font-weight: 500;
}

.admin-identity span {
  color: #7d9285;
  font-size: 8px;
}

.back-site {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 7px 4px;
  color: #9eb0a4;
  font-size: 10px;
}

.back-site:hover {
  color: #d9b58f;
}

.admin-main {
  min-width: 0;
  padding: 26px 30px 50px;
}

.admin-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 20px;
  margin-bottom: 24px;
}

.admin-header h1 {
  margin: 0;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 26px;
  font-weight: 700;
}

.admin-header p {
  margin: 6px 0 0;
  color: #8d978f;
  font-size: 11px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 9px;
  color: #9da49e;
  font-size: 10px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
}

.stat-card {
  padding: 18px 18px 15px;
  border: 1px solid var(--qh-line);
  border-radius: 11px;
  background: #fffdf9;
}

.stat-card.accent {
  background: #243b30;
  border-color: #243b30;
  color: #f7f3ea;
}

.stat-label {
  color: #8b958e;
  font-size: 10px;
}

.stat-card.accent .stat-label {
  color: #a6b8ac;
}

.stat-card strong {
  display: block;
  margin: 10px 0 12px;
  font-family: Georgia, "Times New Roman", serif;
  font-size: 30px;
  font-weight: 400;
  color: #2d4035;
}

.stat-card.accent strong {
  color: #f0c79f;
}

.stat-card strong small {
  margin-right: 2px;
  font-size: 13px;
}

.stat-foot {
  display: flex;
  align-items: center;
  gap: 4px;
  padding-top: 9px;
  border-top: 1px solid #f0ebe2;
  color: #a2a9a3;
  font-size: 9px;
}

.stat-card.accent .stat-foot {
  border-color: rgba(255, 255, 255, 0.12);
  color: #93a79a;
}

.dashboard-grid {
  display: grid;
  grid-template-columns: 1.4fr 0.9fr;
  gap: 16px;
  margin-top: 18px;
}

.chart-card,
.pending-card,
.category-card,
.recent-card {
  padding: 20px;
}

.chart-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 10px;
  margin-bottom: 14px;
}

.chart-head h3 {
  margin: 0;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 15px;
  font-weight: 600;
}

.chart-head p {
  margin: 5px 0 0;
  color: #99a19b;
  font-size: 9px;
}

.legend-dot {
  color: #8e978f;
  font-size: 9px;
}

.legend-dot::before {
  content: "";
  display: inline-block;
  width: 6px;
  height: 6px;
  margin-right: 4px;
  border-radius: 1px;
  background: #4f8266;
  vertical-align: 1px;
}

.bar-chart {
  display: flex;
  align-items: flex-end;
  gap: 12px;
  height: 190px;
  padding: 8px 6px 0;
  border-bottom: 1px solid #eee8dd;
}

.bar-col {
  flex: 1;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-end;
  gap: 5px;
}

.bar-value {
  color: #768178;
  font-family: Georgia, serif;
  font-size: 9px;
}

.bar-track {
  width: min(30px, 70%);
  height: 140px;
  display: flex;
  align-items: flex-end;
  background: #f4f0e7;
  border-radius: 3px 3px 0 0;
}

.bar-track i {
  width: 100%;
  min-height: 3px;
  border-radius: 3px 3px 0 0;
  background: linear-gradient(180deg, #5b8c71, #2f6b52);
  transition: height 0.4s;
}

.bar-col > span {
  color: #9ba39d;
  font-family: Georgia, serif;
  font-size: 8px;
}

.pending-list button {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  padding: 12px 0;
  border: 0;
  border-bottom: 1px dashed #eee7db;
  background: transparent;
  text-align: left;
  cursor: pointer;
}

.pending-list button:last-child {
  border-bottom: 0;
}

.pending-num {
  display: grid;
  place-items: center;
  width: 37px;
  height: 37px;
  border-radius: 9px;
  background: #f4efe4;
  color: #a2764b;
  font-family: Georgia, serif;
  font-size: 14px;
}

.pending-list button div {
  flex: 1;
}

.pending-list strong {
  display: block;
  color: #48564d;
  font-size: 11px;
  font-weight: 500;
}

.pending-list small {
  color: #9da59f;
  font-size: 8px;
}

.pending-list .el-icon {
  color: #b2b8b3;
  font-size: 12px;
}

.category-card .chart-head {
  margin-bottom: 8px;
}

.category-row {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 7px 0;
}

.cat-name {
  width: 64px;
  color: #6d786f;
  font-size: 9px;
}

.cat-track {
  flex: 1;
  height: 6px;
  overflow: hidden;
  border-radius: 4px;
  background: #f1ece2;
}

.cat-track i {
  display: block;
  height: 100%;
  border-radius: 4px;
  background: #9bb6a5;
}

.cat-value {
  width: 22px;
  color: #89938c;
  font-family: Georgia, serif;
  font-size: 9px;
  text-align: right;
}

.text-link {
  border: 0;
  background: none;
  color: var(--qh-green);
  font-size: 9px;
  cursor: pointer;
}

.recent-row {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 9px 0;
  border-bottom: 1px dashed #eee7db;
}

.recent-row:last-child {
  border-bottom: 0;
}

.recent-row img {
  width: 42px;
  height: 34px;
  border-radius: 4px;
  object-fit: cover;
}

.recent-row div {
  min-width: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.recent-row strong {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-size: 10px;
  font-weight: 500;
}

.recent-row span {
  color: #a0a7a1;
  font-size: 8px;
}

.recent-amount {
  color: #b45f2f !important;
  font-family: Georgia, serif;
  font-size: 10px !important;
}

.table-panel {
  padding: 20px;
}

.toolbar {
  display: flex;
  align-items: center;
  gap: 9px;
  flex-wrap: wrap;
  margin-bottom: 15px;
}

.toolbar-title {
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 16px;
  font-weight: 600;
}

.toolbar .el-button {
  margin-left: auto;
}

.table-panel :deep(.el-table) {
  --el-table-border-color: #f0ebe2;
  --el-table-header-bg-color: #f6f2e9;
  font-size: 11px;
}

.table-panel :deep(.el-table th.el-table__cell) {
  font-size: 10px;
  font-weight: 500;
}

.admin-product {
  display: flex;
  align-items: center;
  gap: 8px;
}

.admin-product img {
  width: 45px;
  height: 38px;
  border-radius: 4px;
  object-fit: cover;
}

.admin-product div {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.admin-product strong {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-size: 10px;
  font-weight: 500;
}

.admin-product span,
.sub {
  color: #a1a8a2;
  font-size: 8px;
}

.party {
  display: flex;
  flex-direction: column;
  gap: 3px;
  color: #6d7971;
  font-size: 9px;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 7px;
}

.user-cell div {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.user-cell strong {
  font-size: 10px;
  font-weight: 500;
}

.user-cell span {
  color: #a1a8a2;
  font-size: 8px;
}

.table-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
}

.table-actions button {
  padding: 0;
  border: 0;
  background: none;
  color: var(--qh-green);
  font-size: 9px;
  cursor: pointer;
}

.table-actions button.danger {
  color: #b2564c;
}

.config-panel {
  padding: 26px;
}

.config-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
  margin: 22px 0;
}

.config-item {
  padding: 16px;
  border: 1px solid #eee7db;
  border-radius: 8px;
  background: #fcfaf5;
}

.config-item label {
  display: block;
  margin-bottom: 8px;
  color: #5e6b63;
  font-size: 10px;
}

.config-item code {
  display: block;
  margin-top: 6px;
  color: #a5aca6;
  font-family: "Times New Roman", monospace;
  font-size: 8px;
}

.config-note {
  margin-bottom: 18px;
  padding: 9px 11px;
  border-radius: 6px;
  background: #f7f1e5;
  color: #8d806c;
  font-size: 9px;
}

.qh-empty.small {
  padding: 30px;
  border: 0;
  background: transparent;
  font-size: 11px;
}

@media (max-width: 1000px) {
  .admin-shell {
    grid-template-columns: 1fr;
  }

  .admin-aside {
    position: static;
    height: auto;
    flex-direction: row;
    flex-wrap: wrap;
    align-items: center;
    gap: 2px;
    padding: 10px 14px;
  }

  .aside-brand {
    padding: 0 12px 0 0;
  }

  .aside-label,
  .aside-bottom {
    display: none;
  }

  .menu-item {
    width: auto;
    padding: 8px 9px;
  }

  .menu-item.active::before {
    display: none;
  }

  .admin-main {
    padding: 20px;
  }

  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .dashboard-grid {
    grid-template-columns: 1fr;
  }

  .config-grid {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 600px) {
  .admin-header {
    display: block;
  }

  .header-right {
    margin-top: 8px;
  }

  .stat-grid {
    gap: 8px;
  }

  .stat-card {
    padding: 13px;
  }

  .stat-card strong {
    font-size: 24px;
  }

  .config-grid {
    grid-template-columns: 1fr;
  }

  .admin-main {
    padding: 15px;
  }
}
</style>
