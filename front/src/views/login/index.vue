<template>
  <div class="login-page">
    <!-- 背景装饰 -->
    <div class="bg-shapes">
      <div class="shape shape-1"></div>
      <div class="shape shape-2"></div>
      <div class="shape shape-3"></div>
      <div class="shape shape-4"></div>
    </div>

    <div class="login-card">
      <div class="card-header-section">
        <div class="logo-circle">
          <span>🏥</span>
        </div>
        <h1>慧医数字医疗</h1>
        <p>智慧数字医疗管理平台</p>
      </div>

      <el-form :model="form" :rules="rules" ref="formRef" @keyup.enter="handleLogin">
        <el-form-item prop="uname">
          <el-input
            v-model="form.uname"
            placeholder="用户名"
            :prefix-icon="User"
            size="large"
            class="custom-input"
          />
        </el-form-item>
        <el-form-item prop="pwd">
          <el-input
            v-model="form.pwd"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            show-password
            size="large"
            class="custom-input"
          />
        </el-form-item>
        <el-form-item prop="code">
          <div class="captcha-row">
            <el-input
              v-model="form.code"
              placeholder="验证码"
              :prefix-icon="Key"
              size="large"
              class="custom-input captcha-input"
            />
            <div class="captcha-box" @click="loadCaptcha" title="点击刷新">
              <img v-if="captchaImg" :src="captchaImg" />
              <span v-else class="captcha-loading">加载中...</span>
            </div>
          </div>
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
            size="large"
          >
            {{ loading ? '登录中...' : '登 录' }}
          </el-button>
        </el-form-item>
      </el-form>

      <div class="card-footer">
        <span>默认账号：admin / admin123</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { User, Lock, Key } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const captchaImg = ref('')
const captchaUuid = ref('')

const form = reactive({ uname: '', pwd: '', code: '' })

const rules = {
  uname: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  pwd: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  code: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

const loadCaptcha = async () => {
  try {
    const res = await request.get('/captcha')
    captchaUuid.value = res.data.uuid
    captchaImg.value = res.data.img
    form.code = ''
  } catch (e) {}
}

const handleLogin = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await userStore.login(form.uname, form.pwd, captchaUuid.value, form.code)
    ElMessage.success('登录成功')
    router.push('/home')
  } catch (e) {
    loadCaptcha()
  } finally {
    loading.value = false
  }
}

onMounted(loadCaptcha)
</script>

<style scoped>
.login-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0f172a 0%, #1e1b4b 40%, #312e81 70%, #1e1b4b 100%);
  position: relative;
  overflow: hidden;
}

/* ===== 背景装饰圆 ===== */
.bg-shapes { position: absolute; inset: 0; pointer-events: none; }
.shape {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.12;
  animation: float 20s ease-in-out infinite;
}
.shape-1 {
  width: 500px; height: 500px;
  background: #6366f1;
  top: -15%; left: -10%;
  animation-delay: 0s;
}
.shape-2 {
  width: 400px; height: 400px;
  background: #8b5cf6;
  top: 50%; right: -8%;
  animation-delay: -5s;
}
.shape-3 {
  width: 350px; height: 350px;
  background: #06b6d4;
  bottom: -12%; left: 30%;
  animation-delay: -10s;
}
.shape-4 {
  width: 250px; height: 250px;
  background: #f59e0b;
  top: 20%; right: 25%;
  animation-delay: -15s;
}
@keyframes float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  25% { transform: translate(30px, -30px) scale(1.05); }
  50% { transform: translate(-20px, 20px) scale(0.95); }
  75% { transform: translate(-30px, -20px) scale(1.02); }
}

/* ===== 登录卡片 ===== */
.login-card {
  width: 420px;
  background: rgba(255,255,255,.92);
  backdrop-filter: blur(24px);
  border-radius: 20px;
  box-shadow: 0 25px 60px rgba(0,0,0,.3), 0 0 0 1px rgba(255,255,255,.1);
  padding: 44px 40px 32px;
  position: relative;
  z-index: 1;
  animation: cardIn 0.6s ease;
}
@keyframes cardIn {
  from { opacity: 0; transform: translateY(30px) scale(.96); }
  to { opacity: 1; transform: translateY(0) scale(1); }
}

.card-header-section {
  text-align: center;
  margin-bottom: 36px;
}
.logo-circle {
  width: 64px; height: 64px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 30px;
  margin-bottom: 16px;
  box-shadow: 0 8px 24px rgba(99,102,241,.35);
}
.card-header-section h1 {
  font-size: 22px;
  font-weight: 800;
  color: #1e293b;
  margin-bottom: 6px;
  letter-spacing: 1px;
}
.card-header-section p {
  font-size: 13px;
  color: #94a3b8;
  font-weight: 500;
}

/* ===== 输入框 ===== */
:deep(.custom-input .el-input__wrapper) {
  border-radius: 12px !important;
  border: 1px solid #e2e8f0 !important;
  box-shadow: none !important;
  background: #f8fafc !important;
  padding: 4px 14px !important;
  transition: all 0.25s ease;
  height: 48px;
}
:deep(.custom-input .el-input__wrapper:hover) {
  border-color: #818cf8 !important;
  background: #fff !important;
}
:deep(.custom-input.is-focus .el-input__wrapper) {
  border-color: #6366f1 !important;
  background: #fff !important;
  box-shadow: 0 0 0 4px rgba(99,102,241,.08) !important;
}

/* ===== 验证码 ===== */
.captcha-row { display: flex; gap: 12px; width: 100%; align-items: stretch; }
.captcha-input { flex: 1; }
.captcha-box {
  width: 120px;
  height: 48px;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  border: 1px solid #e2e8f0;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.25s;
}
.captcha-box:hover { border-color: #6366f1; box-shadow: 0 0 0 3px rgba(99,102,241,.1); }
.captcha-box img { width: 100%; height: 100%; object-fit: cover; }
.captcha-loading { font-size: 12px; color: #94a3b8; }

/* ===== 登录按钮 ===== */
.login-btn {
  width: 100% !important;
  height: 48px !important;
  border-radius: 12px !important;
  font-size: 16px !important;
  font-weight: 700 !important;
  letter-spacing: 2px;
  background: linear-gradient(135deg, #6366f1, #4f46e5) !important;
  border: none !important;
  box-shadow: 0 4px 16px rgba(99,102,241,.4) !important;
  transition: all 0.3s ease !important;
  margin-top: 8px;
}
.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(99,102,241,.5) !important;
}
.login-btn:active { transform: translateY(0); }

.card-footer {
  text-align: center;
  margin-top: 20px;
  font-size: 12px;
  color: #cbd5e1;
}
</style>
