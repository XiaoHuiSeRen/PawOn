<template>
  <div class="login-page">
    <!-- 顶部状态栏占位 (适配刘海屏) -->
    <div class="safe-area-top"></div>

    <div class="login-content">
      <div class="login-header">
        <h1 class="logo-text">爪安志愿者</h1>
        <p class="sub-text">用爱心，温暖每一个流浪生命</p>
      </div>

      <div class="login-form">
        <el-form
            ref="loginFormRef"
            :model="loginForm"
            :rules="loginRules"
            label-position="top"
            @keyup.enter="handleLogin"
        >
          <!-- 手机号 -->
          <el-form-item prop="phone">
            <div class="input-group">
              <el-icon><Iphone /></el-icon>
              <input
                  v-model="loginForm.phone"
                  type="tel"
                  placeholder="请输入手机号"
                  maxlength="11"
                  @focus="handleFocus"
              />
            </div>
          </el-form-item>

          <!-- 密码 -->
          <el-form-item prop="password">
            <div class="input-group">
              <el-icon><Lock /></el-icon>
              <input
                  v-model="loginForm.password"
                  type="password"
                  placeholder="请输入密码"
                  @focus="handleFocus"
              />
            </div>
          </el-form-item>

          <!-- 验证码 -->
          <el-form-item prop="code">
            <div class="input-group" style="padding-right: 4px;">
              <el-icon><Key /></el-icon>
              <input
                  v-model="loginForm.code"
                  type="text"
                  placeholder="请输入验证码"
                  maxlength="6"
                  style="flex: 1;"
                  @focus="handleFocus"
              />
              <!-- 模拟验证码，真实接口应该返回 base64 或图片链接，这里你可以自行替换 -->
              <div
                  v-if="captchaLoading"
                  class="captcha-placeholder"
              >
                加载中...
              </div>
              <img
                  v-else-if="captchaImg"
                  :src="captchaImg"
                  class="captcha-img"
                  alt="验证码"
                  @click="loadCaptcha"
              />
              <div
                  v-else
                  class="captcha-placeholder"
                  @click="loadCaptcha"
              >
                点击获取
              </div>
            </div>
          </el-form-item>

          <!-- 记住我 -->
          <div class="form-options">
            <el-checkbox v-model="loginForm.rememberMe">记住手机号</el-checkbox>
          </div>

          <!-- 登录按钮 -->
          <button
              type="button"
              class="btn-login"
              :disabled="loading"
              @click="handleLogin"
          >
            {{ loading ? '登录中...' : '登 录 / 注 册' }}
          </button>
        </el-form>

        <div class="login-tips">
          <p>登录即代表同意《志愿者服务协议》</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { reactive, ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Iphone, Lock, Key } from '@element-plus/icons-vue'
import { getCode, loginOrRegister, getUserInfo } from '@/api/Authorization.ts'
import type { LoginDto } from '@/types/Login.ts'

defineOptions({ name: 'VolunteerLogin' })

const router = useRouter()

// 表单引用与状态
const loginFormRef = ref<FormInstance>()
const loading = ref(false)
const captchaLoading = ref(false)
// 注意：如果你后端的 getCode 返回的是 base64 字段，这里直接赋值即可
const captchaImg = ref('')

// 登录表单数据
const loginForm = reactive<LoginDto & { rememberMe: boolean }>({
  id: '',
  phone: '',
  password: '',
  code: '',
  type: 'VOLUNTEER', // 强制传入 VOLUNTEER
  rememberMe: false
})

// 表单校验规则
const loginRules: FormRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 30, message: '密码长度应在 6 到 30 个字符之间', trigger: 'blur' }
  ],
  code: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

// ==================== 移动端防缩放与滚动锁定 ====================
let lastTouchEnd = 0
const preventDoubleTapZoom = (event: TouchEvent) => {
  const now = new Date().getTime()
  if (now - lastTouchEnd <= 300) {
    event.preventDefault()
  }
  lastTouchEnd = now
}

const resetScroll = () => {
  window.scrollTo(0, 0)
  document.documentElement.scrollTop = 0
  document.body.scrollTop = 0
}

const handleFocus = () => {
  setTimeout(() => {
    resetScroll()
  }, 100)
}

// ==================== 业务逻辑 ====================

// 加载验证码
async function loadCaptcha() {
  captchaLoading.value = true
  try {
    const res = await getCode() as any
    // 假设后端的 CodeVo 里有 id 和 base64 图片（如果字段名是 codeImg 或 img 请自行调整）
    loginForm.id = res.id
    // 如果后端返回的 code 是 base64 或者图片 URL
    captchaImg.value = res.code || res.codeImg || ''
    loginForm.code = ''
  } catch (e: any) {
    ElMessage.error('获取验证码失败')
  } finally {
    captchaLoading.value = false
  }
}

// 生命周期
onMounted(() => {
  document.addEventListener('touchend', preventDoubleTapZoom, { passive: false })
  resetScroll()

  // 回显上次记住的手机号
  const remembered = localStorage.getItem('volunteer_remembered_phone')
  if (remembered) {
    try {
      const { phone } = JSON.parse(remembered)
      loginForm.phone = phone || ''
      loginForm.rememberMe = true
    } catch {
      localStorage.removeItem('volunteer_remembered_phone')
    }
  }

  loadCaptcha()
})

onBeforeUnmount(() => {
  document.removeEventListener('touchend', preventDoubleTapZoom)
})

// 登录处理
async function handleLogin() {
  if (!loginFormRef.value) return

  try {
    await loginFormRef.value.validate()
  } catch {
    return
  }

  loading.value = true
  try {
    // 1. 调用登录接口，此时 loginForm.type 为 "VOLUNTEER"
    const token: any = await loginOrRegister({
      id: loginForm.id,
      phone: loginForm.phone,
      password: loginForm.password,
      code: loginForm.code,
      type: 'VOLUNTEER' // 强制传递
    })

    // 2. 存储 Token (后端直接返回 token 字符串或包含 token 的对象，这里根据你实际返回调整)
    const tokenStr = typeof token === 'string' ? token : token?.token
    if (!tokenStr) {
      throw new Error('登录失败，未获取到 Token')
    }
    localStorage.setItem('volunteer_token', tokenStr)
    localStorage.setItem('volunteer_phone', loginForm.phone)

    // 3. 获取用户信息 (调用 getUserInfo)
    try {
      const userInfo = await getUserInfo()
      if (userInfo) {
        localStorage.setItem('volunteer_name', userInfo.nickname || userInfo.username || '志愿者')
      }
    } catch (err) {
      console.warn('获取用户信息失败', err)
    }

    // 4. 处理记住手机号
    if (loginForm.rememberMe) {
      localStorage.setItem(
          'volunteer_remembered_phone',
          JSON.stringify({ phone: loginForm.phone })
      )
    } else {
      localStorage.removeItem('volunteer_remembered_phone')
    }

    ElMessage.success('登录成功，欢迎回来！')

    // 5. 跳转 (使用 replace 防止微信出现返回黑条)
    router.replace('/volunteer/hall')

  } catch (e: any) {
    ElMessage.error(e?.response?.data?.message || e?.message || '登录失败，请重试')
    loadCaptcha() // 刷新验证码
    loginForm.password = '' // 清空密码
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* ==================== 全局锁死，禁止滚动缩放 ==================== */
:global(html), :global(body) {
  margin: 0;
  padding: 0;
  width: 100vw;
  height: 100vh;
  overflow: hidden !important;
  -webkit-text-size-adjust: 100% !important;
  touch-action: pan-x !important;
}

/* ==================== 根容器 ==================== */
.login-page {
  height: 100vh;
  width: 100vw;
  background: #0e1217;
  display: flex;
  flex-direction: column;
  color: #e8edf2;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
  position: fixed;
  top: 0;
  left: 0;
  overflow: hidden;
}

.safe-area-top {
  height: env(safe-area-inset-top, 20px);
  flex-shrink: 0;
}

.login-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  width: 100%;
  max-width: 440px;
  margin: 0 auto;
  padding: 0 32px 10vh 32px;
  box-sizing: border-box;
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.logo-text {
  font-size: 28px;
  font-weight: 700;
  color: #ff9a76;
  margin: 0 0 12px;
  letter-spacing: 1px;
}

.sub-text {
  font-size: 14px;
  color: #8b9aab;
  margin: 0;
}

.login-form {
  background: #141b22;
  border: 1px solid #2a3440;
  border-radius: 16px;
  padding: 24px;
}

/* ==================== 输入框组 ==================== */
.input-group {
  display: flex;
  align-items: center;
  background: #1a222b;
  border: 1px solid #2a3440;
  border-radius: 10px;
  padding: 0 16px;
  height: 48px;
  width: 100%;
  transition: border-color 0.2s;
  box-sizing: border-box;
}

.input-group:focus-within {
  border-color: #ff9a76;
}

.input-group .el-icon {
  color: #4a5a6a;
  font-size: 18px;
  margin-right: 10px;
  flex-shrink: 0;
}

.input-group input {
  flex: 1;
  background: transparent;
  border: none;
  outline: none;
  color: #e8edf2;
  font-size: 16px !important; /* 必须 16px 防止 iOS 缩放 */
  height: 100%;
  width: 100%;
  min-width: 0;
  transform: translateZ(0);
  touch-action: manipulation;
}

.input-group input::placeholder {
  font-size: 14px;
  color: #4a5a6a;
}

/* ==================== 验证码 ==================== */
.captcha-img {
  height: 36px;
  border-radius: 6px;
  cursor: pointer;
  border: 1px solid #2a3440;
  flex-shrink: 0;
}

.captcha-placeholder {
  height: 36px;
  line-height: 36px;
  padding: 0 12px;
  font-size: 12px;
  color: #4a5a6a;
  border: 1px dashed #2a3440;
  border-radius: 6px;
  cursor: pointer;
  flex-shrink: 0;
  background: #141b22;
}

/* ==================== 记住我 ==================== */
.form-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  margin-top: -4px;
}

.form-options :deep(.el-checkbox__label) {
  font-size: 13px;
  color: #8b9aab;
}

.form-options :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #ff9a76;
  border-color: #ff9a76;
}

/* ==================== 登录按钮 ==================== */
.btn-login {
  width: 100%;
  height: 48px;
  background: linear-gradient(135deg, #ff9a76, #ff7e5f);
  color: #fff;
  border: none;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  margin-top: 4px;
  cursor: pointer;
  transition: opacity 0.2s;
  touch-action: manipulation;
}

.btn-login:active {
  opacity: 0.8;
}

.btn-login:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.login-tips {
  text-align: center;
  margin-top: 20px;
  font-size: 12px;
  color: #4a5a6a;
}

.login-tips p {
  margin: 0;
}

/* ==================== 覆盖 Element Plus 默认样式 ==================== */
:deep(.el-form-item) {
  margin-bottom: 16px;
}
:deep(.el-form-item__error) {
  padding-top: 4px;
  font-size: 12px;
  color: #f5222d;
}
</style>