<template>
  <div class="auth-page">
    <div class="register-shell">
      <div class="register-intro">
        <router-link to="/" class="back-home"><el-icon><ArrowLeft /></el-icon> 返回首页</router-link>
        <span class="eyebrow">JOIN THE CIRCLE</span>
        <h1>从一件闲置开始，<br />认识校园里的另一种可能。</h1>
        <p>注册后可以发布闲置、收藏好物，并与同校同学完成当面交易。</p>
        <div class="intro-points">
          <div><span>01</span> 学生身份，真实交易</div>
          <div><span>02</span> 下单锁定，避免一物多卖</div>
          <div><span>03</span> 互评积累信用，靠谱看得见</div>
        </div>
        <div class="intro-stamp">QINGCHENG<br />SINCE 2026</div>
      </div>

      <div class="register-form-wrap">
        <div class="register-form">
          <span class="form-eyebrow">CREATE ACCOUNT</span>
          <h2>注册青橙账号</h2>
          <p class="form-sub">带 * 为必填项，其他信息可以稍后在个人中心补充。</p>

          <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
            <div class="two-col">
              <el-form-item label="用户名" prop="username">
                <el-input v-model="form.username" placeholder="4-20 位字母开头" />
              </el-form-item>
              <el-form-item label="昵称" prop="nickname">
                <el-input v-model="form.nickname" maxlength="20" placeholder="同学们怎么称呼你" />
              </el-form-item>
            </div>
            <div class="two-col">
              <el-form-item label="密码" prop="password">
                <el-input v-model="form.password" type="password" show-password placeholder="至少 6 位" />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="form.confirmPassword" type="password" show-password placeholder="再次输入密码" />
              </el-form-item>
            </div>
            <div class="two-col">
              <el-form-item label="学号（选填）">
                <el-input v-model="form.studentNo" maxlength="30" placeholder="用于学生认证" />
              </el-form-item>
              <el-form-item label="学校（选填）">
                <el-input v-model="form.school" maxlength="60" placeholder="例如：青橙大学" />
              </el-form-item>
            </div>
            <div class="two-col">
              <el-form-item label="学院（选填）">
                <el-input v-model="form.college" maxlength="60" placeholder="例如：计算机学院" />
              </el-form-item>
              <el-form-item label="手机号（选填）">
                <el-input v-model="form.phone" maxlength="20" placeholder="仅用于交易联系" />
              </el-form-item>
            </div>
            <el-form-item label="邮箱（选填）">
              <el-input v-model="form.email" maxlength="60" placeholder="name@example.com" />
            </el-form-item>
            <el-checkbox v-model="agreed" class="agree">
              我已阅读并同意《校园闲置交易公约》，承诺如实描述商品、遵守校内交易规范。
            </el-checkbox>
            <el-button class="submit-btn" type="primary" size="large" :loading="loading" @click="submit">创建账号</el-button>
          </el-form>
          <div class="form-links">已有账号？<router-link to="/login">直接登录</router-link></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { authApi } from '../api'
import { useUserStore } from '../store/user'

const router = useRouter()
const { setSession } = useUserStore()
const formRef = ref(null)
const loading = ref(false)
const agreed = ref(false)
const form = reactive({
  username: '',
  nickname: '',
  password: '',
  confirmPassword: '',
  studentNo: '',
  school: '',
  college: '',
  phone: '',
  email: ''
})

const validateConfirm = (rule, value, callback) => {
  if (!value) callback(new Error('请再次输入密码'))
  else if (value !== form.password) callback(new Error('两次输入的密码不一致'))
  else callback()
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^[a-zA-Z][a-zA-Z0-9_]{3,19}$/, message: '4-20 位字母、数字或下划线，以字母开头', trigger: 'blur' }
  ],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 24, message: '密码长度为 6-24 位', trigger: 'blur' }
  ],
  confirmPassword: [{ validator: validateConfirm, trigger: 'blur' }]
}

async function submit() {
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  if (!agreed.value) {
    ElMessage.warning('请先阅读并同意交易公约')
    return
  }
  loading.value = true
  try {
    const data = await authApi.register({
      username: form.username,
      nickname: form.nickname,
      password: form.password,
      studentNo: form.studentNo,
      school: form.school,
      college: form.college,
      phone: form.phone,
      email: form.email
    })
    setSession(data.token, data.user)
    ElMessage.success('注册成功，欢迎加入青橙')
    router.replace('/')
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
  background-image: radial-gradient(circle at 12% 18%, rgba(47, 107, 82, 0.08), transparent 26%), radial-gradient(circle at 88% 82%, rgba(227, 154, 91, 0.1), transparent 26%);
}

.register-shell {
  width: min(1080px, 100%);
  display: grid;
  grid-template-columns: 0.8fr 1.2fr;
  overflow: hidden;
  border-radius: 20px;
  background: #fffdf9;
  box-shadow: 0 24px 70px rgba(49, 63, 54, 0.15);
}

.register-intro {
  position: relative;
  overflow: hidden;
  padding: 30px 34px;
  background: #243b30;
  color: #fff;
}

.register-intro::after {
  content: "";
  position: absolute;
  right: -100px;
  bottom: -100px;
  width: 300px;
  height: 300px;
  border: 1px solid rgba(240, 199, 159, 0.2);
  border-radius: 50%;
}

.back-home {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #b4c3b9;
  font-size: 11px;
}

.eyebrow,
.form-eyebrow {
  display: block;
  margin-top: 54px;
  color: #d9b58f;
  font-family: Georgia, serif;
  font-size: 9px;
  letter-spacing: 2px;
}

.register-intro h1 {
  margin: 15px 0 14px;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 27px;
  font-weight: 500;
  line-height: 1.55;
}

.register-intro > p {
  margin: 0;
  color: #adbbb2;
  font-size: 11px;
  line-height: 1.9;
}

.intro-points {
  margin-top: 32px;
  padding-top: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.12);
}

.intro-points div {
  display: flex;
  gap: 10px;
  margin-bottom: 12px;
  color: #c3d0c7;
  font-size: 11px;
}

.intro-points span {
  color: #d9a877;
  font-family: Georgia, serif;
  font-size: 10px;
}

.intro-stamp {
  position: absolute;
  left: 34px;
  bottom: 28px;
  color: rgba(255, 255, 255, 0.3);
  font-family: Georgia, serif;
  font-size: 8px;
  line-height: 1.5;
  letter-spacing: 1.2px;
}

.register-form-wrap {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 36px 50px;
}

.register-form {
  width: 100%;
  max-width: 470px;
}

.register-form .form-eyebrow {
  margin-top: 0;
  color: #b08c66;
}

.register-form h2 {
  margin: 9px 0 7px;
  font-family: "Noto Serif SC", "Songti SC", serif;
  font-size: 27px;
}

.form-sub {
  margin: 0 0 20px;
  color: #89938c;
  font-size: 11px;
}

.two-col {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.register-form :deep(.el-form-item__label) {
  padding-bottom: 4px !important;
  color: #5e6b63;
  font-size: 11px;
}

.register-form :deep(.el-form-item) {
  margin-bottom: 15px;
}

.register-form :deep(.el-input__wrapper) {
  background: #fbf8f1;
  box-shadow: 0 0 0 1px #eae2d5 inset;
}

.agree {
  margin: 2px 0 14px;
  height: auto;
  white-space: normal;
  align-items: flex-start;
}

.agree :deep(.el-checkbox__label) {
  color: #8a938d;
  font-size: 10px;
  line-height: 1.6;
}

.submit-btn {
  width: 100%;
  height: 43px;
  letter-spacing: 3px;
}

.form-links {
  margin-top: 14px;
  color: #929b95;
  font-size: 11px;
}

.form-links a {
  color: var(--qh-green);
}

@media (max-width: 860px) {
  .register-shell {
    grid-template-columns: 1fr;
  }

  .register-intro {
    padding: 24px;
  }

  .eyebrow {
    margin-top: 22px;
  }

  .register-intro h1 {
    font-size: 22px;
  }

  .intro-points,
  .intro-stamp {
    display: none;
  }

  .register-form-wrap {
    padding: 28px 22px 32px;
  }
}

@media (max-width: 520px) {
  .two-col {
    grid-template-columns: 1fr;
    gap: 0;
  }
}
</style>
