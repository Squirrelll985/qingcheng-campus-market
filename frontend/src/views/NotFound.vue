<template>
  <div class="not-found">
    <div class="nf-number">404</div>
    <span class="nf-eyebrow">LOST IN CAMPUS</span>
    <h1>这条小路好像走错了</h1>
    <p>页面可能已经下架，或者链接输错了。回到首页，继续逛逛校园里的闲置。</p>
    <div class="nf-actions">
      <el-button type="primary" round @click="router.push('/')">回到首页</el-button>
      <el-button round @click="router.push('/search')">去逛闲置</el-button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
const router = useRouter()
</script>

<style scoped>
.not-found {
  min-height: 560px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  text-align: center;
  background: #f8f4ec;
}

.nf-number {
  color: rgba(47, 107, 82, 0.12);
  font-family: Georgia, serif;
  font-size: 150px;
  line-height: 1;
}

.nf-eyebrow {
  margin-top: -10px;
  color: #b08c66;
  font-family: Georgia, serif;
  font-size: 9px;
  letter-spacing: 2.5px;
}

.not-found h1 {
  margin: 14px 0 10px;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 28px;
}

.not-found p {
  max-width: 380px;
  margin: 0;
  color: #87918a;
  font-size: 12px;
  line-height: 1.9;
}

.nf-actions {
  display: flex;
  gap: 8px;
  margin-top: 22px;
}
</style>
