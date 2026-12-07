<template>
  <header class="header">
    <div class="qh-container header-inner">
      <router-link to="/" class="brand">
        <span class="brand-mark">
          <span class="brand-leaf"></span>
          <span class="brand-dot"></span>
        </span>
        <span class="brand-text">
          <strong>青橙二手</strong>
          <small>校园闲置集市</small>
        </span>
      </router-link>

      <nav class="nav">
        <router-link to="/" class="nav-link" :class="{ active: route.path === '/' }">首页</router-link>
        <router-link to="/search" class="nav-link" :class="{ active: route.path.startsWith('/search') }">逛闲置</router-link>
        <router-link
          v-if="state.user"
          to="/user"
          class="nav-link"
          :class="{ active: route.path.startsWith('/user') }"
        >我的交易</router-link>
        <router-link v-if="isAdmin" to="/admin" class="nav-link" :class="{ active: route.path.startsWith('/admin') }">平台管理</router-link>
      </nav>

      <div v-if="route.path !== '/'" class="header-search">
        <el-input
          v-model="keyword"
          placeholder="搜教材、数码、宿舍好物"
          clearable
          @keyup.enter="goSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>

      <div class="header-actions">
        <el-button class="publish-btn" type="primary" round @click="goPublish">
          <el-icon><Plus /></el-icon>
          发布闲置
        </el-button>

        <template v-if="state.user">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-entry">
              <el-avatar :size="34" :src="state.user.avatar">
                {{ state.user.nickname?.slice(0, 1) }}
              </el-avatar>
              <span class="user-name">{{ state.user.nickname }}</span>
              <el-icon class="arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="user">个人中心</el-dropdown-item>
                <el-dropdown-item command="orders">我的交易</el-dropdown-item>
                <el-dropdown-item v-if="isAdmin" command="admin">平台管理</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button text class="login-btn" @click="router.push('/login')">登录</el-button>
          <el-button plain round @click="router.push('/register')">注册</el-button>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../store/user'

const route = useRoute()
const router = useRouter()
const { state, isAdmin, clearSession } = useUserStore()
const keyword = ref('')

function goSearch() {
  router.push({ path: '/search', query: keyword.value ? { keyword: keyword.value } : {} })
}

function goPublish() {
  if (!state.token) {
    router.push({ path: '/login', query: { redirect: '/publish' } })
    return
  }
  router.push('/publish')
}

function handleCommand(command) {
  if (command === 'logout') {
    clearSession()
    ElMessage.success('已退出登录')
    router.push('/')
    return
  }
  if (command === 'admin') {
    router.push('/admin')
    return
  }
  if (command === 'orders') {
    router.push({ path: '/user', query: { tab: 'bought' } })
    return
  }
  router.push('/user')
}
</script>

<style scoped>
.header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(255, 253, 249, 0.95);
  border-bottom: 1px solid var(--qh-line);
  backdrop-filter: blur(12px);
}

.header-inner {
  height: 74px;
  display: flex;
  align-items: center;
  gap: 30px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 11px;
  flex-shrink: 0;
}

.brand-mark {
  position: relative;
  width: 39px;
  height: 39px;
  border-radius: 12px 12px 12px 3px;
  background: var(--qh-green);
  display: inline-block;
  transform: rotate(-4deg);
}

.brand-leaf {
  position: absolute;
  width: 15px;
  height: 9px;
  left: 11px;
  top: 10px;
  border-radius: 15px 0 15px 0;
  background: #f5d9b9;
  transform: rotate(-22deg);
}

.brand-dot {
  position: absolute;
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #f5d9b9;
  left: 22px;
  top: 23px;
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.15;
}

.brand-text strong {
  font-family: "Noto Serif SC", "Songti SC", "SimSun", serif;
  font-size: 21px;
  letter-spacing: 1px;
  color: var(--qh-green-dark);
}

.brand-text small {
  margin-top: 3px;
  font-family: Georgia, serif;
  font-size: 8px;
  letter-spacing: 1.2px;
  color: #8c958e;
}

.nav {
  display: flex;
  align-items: center;
  gap: 26px;
  flex-shrink: 0;
}

.nav-link {
  position: relative;
  padding: 8px 0;
  font-size: 14px;
  color: #556159;
  transition: color 0.2s;
}

.nav-link:hover,
.nav-link.active {
  color: var(--qh-green);
}

.nav-link.active::after {
  content: "";
  position: absolute;
  left: 50%;
  bottom: -2px;
  width: 16px;
  height: 2px;
  background: var(--qh-green);
  border-radius: 2px;
  transform: translateX(-50%);
}

.header-search {
  width: min(320px, 28vw);
  margin-left: auto;
}

.header-search :deep(.el-input__wrapper) {
  background: #f5f1e8;
  box-shadow: none;
  border-radius: 999px;
  padding: 2px 14px;
}

.header-search :deep(.el-input__inner) {
  height: 36px;
  font-size: 13px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.publish-btn {
  padding-left: 16px;
  padding-right: 18px;
}

.login-btn {
  color: var(--qh-ink);
}

.user-entry {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 3px 4px;
}

.user-name {
  max-width: 76px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 13px;
}

.arrow {
  color: #8b958e;
  font-size: 12px;
}

@media (max-width: 1020px) {
  .nav {
    display: none;
  }

  .header-search {
    width: auto;
    flex: 1;
    margin-left: 0;
  }
}

@media (max-width: 720px) {
  .header-inner {
    height: 64px;
    gap: 12px;
  }

  .brand-text small,
  .user-name,
  .publish-btn span {
    display: none;
  }

  .brand-text strong {
    font-size: 18px;
  }

  .brand-mark {
    width: 34px;
    height: 34px;
  }

  .header-actions .el-button {
    padding: 8px 10px;
  }

  .header-search {
    max-width: 180px;
  }
}
</style>
