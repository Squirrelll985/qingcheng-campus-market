<template>
  <div class="auth-page">
    <div class="auth-shell">
      <div class="auth-visual">
        <div class="visual-bg">
          <img :src="'/uploads/demo/auth-campus.jpg'" alt="校园生活" />
          <div class="visual-overlay"></div>
        </div>
        <router-link to="/" class="visual-brand">
          <span class="mark">青</span>
          <span>青橙二手</span>
        </router-link>
        <div class="visual-copy">
          <span>WELCOME BACK</span>
          <h2>让每一件闲置，<br />都遇见需要它的人。</h2>
          <p>在校园里，用一次简单的面交，延续物品的使用寿命。</p>
        </div>
        <div class="visual-foot">QINGCHENG CAMPUS MARKET · 2026</div>
      </div>

      <div class="auth-form-wrap">
        <div class="auth-form">
          <span class="form-eyebrow">SIGN IN</span>
          <h1>欢迎回来</h1>
          <p class="form-sub">登录后继续发布、收藏和管理你的交易。</p>

          <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="submit">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="form.username" size="large" placeholder="请输入用户名" autocomplete="username">
                <template #prefix><el-icon><User /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input v-model="form.password" type="password" size="large" show-password placeholder="请输入密码" autocomplete="current-password">
                <template #prefix><el-icon><Lock /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-button class="submit-btn" type="primary" size="large" :loading="loading" @click="submit">登 录</el-button>
          </el-form>

          <div class="form-links">
            <span>还没有账号？<router-link to="/register">立即注册</router-link></span>
            <router-link to="/">先随便逛逛</router-link>
          </div>

          <div class="demo-box">
            <div class="demo-title"><el-icon><InfoFilled /></el-icon> 演示账号</div>
            <div class="demo-row">
              <span>普通用户</span><code>xiaolin / 123456</code>
              <button @click="fillDemo('xiaolin')">填入</button>
            </div>
            <div class="demo-row">
              <span>平台管理员</span><code>admin / 123456</code>
              <button @click="fillDemo('admin')">填入</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { InfoFilled, Lock, User } from '@element-plus/icons-vue'
import { authApi } from '../api'
import { useUserStore } from '../store/user'

const route = useRoute()
const router = useRouter()
const { setSession } = useUserStore()
const formRef = ref(null)
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function fillDemo(username) {
  form.username = username
  form.password = '123456'
}

async function submit() {
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  loading.value = true
  try {
    const data = await authApi.login(form)
    setSession(data.token, data.user)
    ElMessage.success(`欢迎回来，${data.user.nickname}`)
    const redirect = route.query.redirect
    if (redirect) {
      router.replace(String(redirect))
    } else {
      router.replace(data.user.role === 'ADMIN' ? '/admin' : '/')
    }
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: calc(100vh - 74px);
  padding: 38px 20px 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f0e5;
  background-image: radial-gradient(circle at 10% 15%, rgba(47, 107, 82, 0.08), transparent 26%), radial-gradient(circle at 90% 85%, rgba(227, 154, 91, 0.1), transparent 26%);
}

.auth-shell {
  width: min(980px, 100%);
  min-height: 580px;
  display: grid;
  grid-template-columns: 0.95fr 1.05fr;
  overflow: hidden;
  border-radius: 20px;
  background: #fffdf9;
  box-shadow: 0 24px 70px rgba(49, 63, 54, 0.15);
}

.auth-visual {
  position: relative;
  overflow: hidden;
  padding: 30px;
  color: #fff;
}

.visual-bg,
.visual-overlay {
  position: absolute;
  inset: 0;
}

.visual-bg img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.visual-overlay {
  background: linear-gradient(180deg, rgba(27, 49, 38, 0.28), rgba(27, 49, 38, 0.9));
}

.visual-brand {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  gap: 9px;
  color: #fff;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 17px;
  letter-spacing: 1px;
}

.mark {
  display: grid;
  place-items: center;
  width: 34px;
  height: 34px;
  border-radius: 9px 9px 9px 2px;
  background: #f0c79f;
  color: #2b4a3a;
  font-size: 18px;
}

.visual-copy {
  position: absolute;
  left: 34px;
  right: 30px;
  bottom: 90px;
  z-index: 2;
}

.visual-copy > span {
  color: #d9b58f;
  font-family: Georgia, serif;
  font-size: 9px;
  letter-spacing: 2px;
}

.visual-copy h2 {
  margin: 14px 0 12px;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 26px;
  font-weight: 500;
  line-height: 1.55;
}

.visual-copy p {
  margin: 0;
  max-width: 310px;
  color: #bdcbc2;
  font-size: 11px;
  line-height: 1.9;
}

.visual-foot {
  position: absolute;
  left: 34px;
  bottom: 25px;
  z-index: 2;
  color: rgba(255, 255, 255, 0.4);
  font-family: Georgia, serif;
  font-size: 8px;
  letter-spacing: 1.2px;
}

.auth-form-wrap {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 42px 52px;
}

.auth-form {
  width: 100%;
  max-width: 360px;
}

.form-eyebrow {
  color: #b08c66;
  font-family: Georgia, serif;
  font-size: 9px;
  letter-spacing: 2px;
}

.auth-form h1 {
  margin: 10px 0 7px;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 30px;
  font-weight: 700;
}

.form-sub {
  margin: 0 0 24px;
  color: #89938c;
  font-size: 12px;
}

.auth-form :deep(.el-form-item__label) {
  color: #5e6b63;
  font-size: 12px;
}

.auth-form :deep(.el-input__wrapper) {
  padding: 3px 12px;
  background: #fbf8f1;
  box-shadow: 0 0 0 1px #eae2d5 inset;
}

.submit-btn {
  width: 100%;
  height: 44px;
  margin-top: 5px;
  letter-spacing: 4px;
}

.form-links {
  display: flex;
  justify-content: space-between;
  margin-top: 17px;
  color: #929b95;
  font-size: 11px;
}

.form-links a {
  color: var(--qh-green);
}

.form-links a:hover {
  text-decoration: underline;
}

.demo-box {
  margin-top: 26px;
  padding: 12px 13px;
  border: 1px dashed #ddd2c1;
  border-radius: 8px;
  background: #faf6ed;
}

.demo-title {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 7px;
  color: #8e7b65;
  font-size: 10px;
}

.demo-row {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 0;
  font-size: 10px;
  color: #8c958f;
}

.demo-row span {
  width: 58px;
}

.demo-row code {
  flex: 1;
  color: #5e6b63;
  font-family: "Times New Roman", monospace;
}

.demo-row button {
  border: 0;
  background: none;
  color: var(--qh-green);
  font-size: 10px;
  cursor: pointer;
}

@media (max-width: 760px) {
  .auth-page {
    padding: 16px;
  }

  .auth-shell {
    grid-template-columns: 1fr;
    min-height: auto;
  }

  .auth-visual {
    min-height: 190px;
  }

  .visual-copy {
    bottom: 26px;
  }

  .visual-copy h2 {
    margin: 8px 0 0;
    font-size: 21px;
  }

  .visual-copy p,
  .visual-foot {
    display: none;
  }

  .auth-form-wrap {
    padding: 28px 22px 30px;
  }
}
</style>
