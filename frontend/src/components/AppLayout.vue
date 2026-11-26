<template>
  <div class="layout">
    <AppHeader />
    <main class="layout-main">
      <router-view />
    </main>
    <AppFooter />
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import AppHeader from './AppHeader.vue'
import AppFooter from './AppFooter.vue'
import { authApi } from '../api'
import { useUserStore } from '../store/user'

const { state, updateUser } = useUserStore()

onMounted(async () => {
  if (!state.token) return
  try {
    const profile = await authApi.me()
    updateUser(profile)
  } catch (e) {
    // 令牌失效由请求拦截器统一处理，这里不重复提示
  }
})
</script>

<style scoped>
.layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.layout-main {
  flex: 1;
}
</style>
