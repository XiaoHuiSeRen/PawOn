<template>
  <div class="login-container">
    <!-- 背景装饰元素 -->
    <div class="bg-decoration">
      <div class="paw paw-1">🐾</div>
      <div class="paw paw-2">🐾</div>
      <div class="paw paw-3">🐾</div>
      <div class="paw paw-4">🐾</div>
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
    </div>

    <!-- 登录卡片（始终居中） -->
    <div class="login-card">
      <!-- 左侧品牌区域 -->
      <div class="brand-section">
        <div class="logo-area">
          <span class="logo-icon">🐕</span>
          <span class="logo-icon">🐈</span>
        </div>
        <h1 class="brand-title">爪安</h1>
        <p class="brand-subtitle">后台管理</p>
        <div class="brand-divider"></div>
        <p class="brand-quote">用爱终止流浪，让每个生命都被温柔以待</p>
      </div>

      <!-- 右侧表单区域 -->
      <div class="form-section">
        <h2 class="form-title">{{ currentRoleTitle }}</h2>
        <p class="form-desc">欢迎回来，请登录您的账号</p>

        <!-- 身份切换 -->
        <div class="role-switcher">
          <button
              type="button"
              class="role-tab"
              :class="{ active: loginForm.type === 'ROLE_ADMIN' }"
              @click="switchRole('ROLE_ADMIN')"
          >
            <span class="role-icon">🛡️</span>
            <span class="role-text">平台管理员</span>
          </button>
          <button
              type="button"
              class="role-tab"
              :class="{ active: loginForm.type === 'ROLE_MANAGER' }"
              @click="switchRole('ROLE_MANAGER')"
          >
            <span class="role-icon">🏠</span>
            <span class="role-text">救助站管理员</span>
          </button>
        </div>

        <el-form
            ref="loginFormRef"
            :model="loginForm"
            :rules="loginRules"
            class="login-form"
            label-position="top"
            size="large"
            @keyup.enter="handleLogin"
        >
          <!-- 手机号 -->
          <el-form-item prop="phone">
            <el-input
                v-model="loginForm.phone"
                placeholder="请输入手机号"
                clearable
                :prefix-icon="Iphone"
            />
          </el-form-item>

          <!-- 密码 -->
          <el-form-item prop="password">
            <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                show-password
                :prefix-icon="Lock"
            />
          </el-form-item>

          <!-- 验证码 -->
          <el-form-item prop="code">
            <div class="captcha-row">
              <el-input
                  v-model="loginForm.code"
                  placeholder="请输入验证码"
                  clearable
                  :prefix-icon="Key"
                  style="flex: 1"
              />
              <img
                  v-if="captchaImg"
                  :src="captchaImg"
                  class="captcha-img"
                  alt="验证码"
                  @click="loadCaptcha"
              />
              <span v-else class="captcha-placeholder" @click="loadCaptcha">
                加载中...
              </span>
            </div>
          </el-form-item>

          <!-- 记住我 & 忘记密码 -->
          <div class="form-options">
            <el-checkbox v-model="loginForm.rememberMe">记住手机号</el-checkbox>
            <el-link type="primary" :underline="false" @click="handleForgotPassword">
              忘记密码？
            </el-link>
          </div>

          <!-- 登录按钮 -->
          <el-form-item>
            <el-button
                type="primary"
                class="login-button"
                :loading="loading"
                @click="handleLogin"
            >
              {{ loading ? '登录中...' : '登 录 / 注 册' }}
            </el-button>
          </el-form-item>
        </el-form>

        <!-- 底部提示 -->
        <div class="form-footer">
          <p class="footer-text">
            <el-icon><InfoFilled /></el-icon>
            {{ currentRoleHint }}
          </p>
        </div>
      </div>
    </div>

    <!-- 页面底部版权 -->
    <div class="copyright">
      © 2026 爪安 · 让爱不再流浪
    </div>

    <!-- 忘记密码弹窗（左右布局） -->
    <el-dialog
        v-model="forgotDialogVisible"
        width="720px"
        :close-on-click-modal="false"
        align-center
        destroy-on-close
        class="forgot-dialog"
    >
      <div class="forgot-layout">
        <!-- 左侧品牌区 -->
        <div class="forgot-left">
          <div class="brand">
            <div class="brand-logo">
              <span style="font-size: 28px">🐾</span>
            </div>
            <h2>PawOn</h2>
            <p class="brand-slogan">爪安</p>
          </div>
          <div class="brand-footer">
            <h3>重置密码</h3>
            <p>验证身份后，设置新密码</p>
          </div>
        </div>

        <!-- 右侧表单区 -->
        <div class="forgot-right">
          <div class="forgot-header">
            <h2>重置密码</h2>
            <p>请填写以下信息完成身份验证</p>
          </div>

          <!-- 当前身份提示 -->
          <div class="forgot-role-tip">
            当前身份：<strong>{{ currentRoleTitle }}</strong>
          </div>

          <el-form
              ref="forgotFormRef"
              :model="forgotForm"
              :rules="forgotRules"
              label-position="top"
              class="forgot-form"
              size="large"
          >
            <el-form-item label="手机号" prop="phone">
              <el-input
                  v-model="forgotForm.phone"
                  placeholder="请输入绑定的手机号"
                  clearable
              />
            </el-form-item>

            <el-form-item label="验证码" prop="code">
              <div class="captcha-row">
                <el-input
                    v-model="forgotForm.code"
                    placeholder="请输入验证码"
                    clearable
                    style="flex: 1"
                />
                <img
                    v-if="forgotCaptchaImg"
                    :src="forgotCaptchaImg"
                    class="captcha-img"
                    alt="验证码"
                    @click="loadForgotCaptcha"
                />
                <span v-else class="captcha-placeholder" @click="loadForgotCaptcha">
                  加载中...
                </span>
              </div>
            </el-form-item>

            <el-form-item label="新密码" prop="newPassword">
              <el-input
                  v-model="forgotForm.newPassword"
                  type="password"
                  placeholder="请输入新密码"
                  show-password
                  clearable
              />
            </el-form-item>

            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input
                  v-model="forgotForm.confirmPassword"
                  type="password"
                  placeholder="请再次输入新密码"
                  show-password
                  clearable
              />
            </el-form-item>
          </el-form>

          <div class="forgot-footer">
            <el-button size="large" @click="forgotDialogVisible = false">取消</el-button>
            <el-button
                class="login-btn"
                size="large"
                :loading="forgotLoading"
                @click="handleForgotSubmit"
            >
              重置密码
            </el-button>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script lang="ts" setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElNotification } from 'element-plus'
import { Iphone, Lock, Key, InfoFilled } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import type { LoginDto, ModifyPassword } from '@/types/Login.ts'
import { getCode, loginOrRegister, modifyPassword } from '@/api/Authorization.ts'

defineOptions({ name: 'AdminLogin' })

const router = useRouter()

// 角色类型
type RoleType = 'ROLE_ADMIN' | 'ROLE_MANAGER'

// ==================== 本地存储键名区分 ====================
/**
 * 平台端：
 *   - admin_token
 *   - admin_role
 *   - admin_phone
 *   - admin_remembered_phone
 * 救助站端：
 *   - station_token
 *   - station_role
 *   - station_phone
 *   - station_admin_name（登录成功后若后端返回昵称可存）
 *   - station_name（救助站名称）
 *   - station_remembered_phone
 */
const STORAGE_KEYS = {
  ROLE_ADMIN: {
    token: 'admin_token',
    role: 'admin_role',
    phone: 'admin_phone',
    remembered: 'admin_remembered_phone'
  },
  ROLE_MANAGER: {
    token: 'station_token',
    role: 'station_role',
    phone: 'station_phone',
    remembered: 'station_remembered_phone'
  }
} as const

function getStorageKeys(type: RoleType) {
  return STORAGE_KEYS[type]
}

// ==================== 登录表单 ====================
const loginFormRef = ref<FormInstance>()
const loading = ref(false)
const captchaImg = ref('')

const loginForm = reactive<LoginDto & { rememberMe: boolean }>({
  id: '',
  code: '',
  phone: '',
  password: '',
  type: 'ROLE_ADMIN',
  rememberMe: false
})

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

// 角色标题与提示
const currentRoleTitle = computed(() =>
    loginForm.type === 'ROLE_ADMIN' ? '平台管理员' : '救助站管理员'
)

const currentRoleHint = computed(() =>
    loginForm.type === 'ROLE_ADMIN'
        ? '仅限平台授权管理员访问，请妥善保管账号信息'
        : '仅限救助站授权管理员访问，请妥善保管账号信息'
)

// 切换角色
function switchRole(role: RoleType) {
  if (loginForm.type === role) return
  loginForm.type = role
  loginForm.password = ''
  loginForm.code = ''

  // 切换身份后，回显对应身份上次记住的手机号（如果有）
  const keys = getStorageKeys(role)
  const remembered = localStorage.getItem(keys.remembered)
  if (remembered) {
    try {
      const { phone } = JSON.parse(remembered)
      loginForm.phone = phone || ''
      loginForm.rememberMe = true
    } catch {
      loginForm.phone = ''
      loginForm.rememberMe = false
      localStorage.removeItem(keys.remembered)
    }
  } else {
    loginForm.phone = ''
    loginForm.rememberMe = false
  }

  loadCaptcha()
}

// 加载验证码
async function loadCaptcha() {
  try {
    const res: any = await getCode()
    loginForm.id = res.id
    captchaImg.value = res.codeImg
    loginForm.code = ''
  } catch (e) {
    ElNotification({
      title: '操作失败',
      message: '获取验证码失败',
      type: 'error',
      zIndex: 9999
    })
  }
}

// 生命周期：回显记住的手机号 + 加载验证码
onMounted(() => {
  // 默认按平台端身份回显
  const keys = getStorageKeys(loginForm.type)
  const remembered = localStorage.getItem(keys.remembered)
  if (remembered) {
    try {
      const { phone, type } = JSON.parse(remembered)
      loginForm.phone = phone || ''
      if (type === 'ROLE_ADMIN' || type === 'ROLE_MANAGER') {
        loginForm.type = type
      }
      loginForm.rememberMe = true
    } catch {
      localStorage.removeItem(keys.remembered)
    }
  }
  loadCaptcha()
})

// 登录 / 注册
async function handleLogin() {
  if (!loginFormRef.value) return

  try {
    await loginFormRef.value.validate()
  } catch {
    return
  }

  loading.value = true
  try {
    const res: any = await loginOrRegister({
      id: loginForm.id,
      code: loginForm.code,
      phone: loginForm.phone,
      password: loginForm.password,
      type: loginForm.type
    })

    // ========== 按身份存不同键名的 token / role / phone ==========
    const keys = getStorageKeys(loginForm.type as RoleType)

    localStorage.setItem(keys.token, <string>res)
    localStorage.setItem(keys.role, <string>loginForm.type)
    localStorage.setItem(keys.phone, loginForm.phone)

    // 若后端返回了用户昵称/用户名，按身份分别存储
    const nickname = res?.nickname || res?.username
    if (nickname) {
      if (loginForm.type === 'ROLE_ADMIN') {
        localStorage.setItem('admin_name', nickname)
      } else {
        localStorage.setItem('station_admin_name', nickname)
      }
    }

    // 若后端返回了救助站名称，存到救助站端专属键名
    if (loginForm.type === 'ROLE_MANAGER' && res?.stationName) {
      localStorage.setItem('station_name', res.stationName)
    }
    if (loginForm.type === 'ROLE_MANAGER' && res?.stationId) {
      localStorage.setItem('station_id', String(res.stationId))
    }

    // 处理"记住我"（按身份分别存）
    if (loginForm.rememberMe) {
      localStorage.setItem(
          keys.remembered,
          JSON.stringify({ phone: loginForm.phone, type: loginForm.type })
      )
    } else {
      localStorage.removeItem(keys.remembered)
    }

    ElNotification({
      title: '操作成功',
      message: '登录成功，欢迎回来！',
      type: 'success',
      zIndex: 9999
    })

    // ========== 按身份编程式跳转到对应页面 ==========
    if (loginForm.type === 'ROLE_ADMIN') {
      router.push('/admin/platform/dashboard')
    } else {
      router.push('/admin/station/dashboard')
    }
  } catch (e: any) {
    ElNotification({
      title: '操作失败',
      message: e?.response?.data?.message || '登录失败，请重试',
      type: 'error',
      zIndex: 9999
    })
    // 刷新验证码
    loadCaptcha()
    loginForm.password = ''
  } finally {
    loading.value = false
  }
}

// ==================== 忘记密码 ====================
const forgotDialogVisible = ref(false)
const forgotLoading = ref(false)
const forgotCaptchaImg = ref('')
const forgotFormRef = ref<FormInstance>()

const forgotForm = reactive({
  id: '',
  phone: '',
  code: '',
  newPassword: '',
  confirmPassword: ''
})

const forgotRules: FormRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  code: [{ required: true, message: '请输入验证码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 30, message: '密码长度应在 6 到 30 个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (_rule: any, value: string, callback: any) => {
        if (value !== forgotForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

function handleForgotPassword() {
  forgotForm.id = ''
  forgotForm.phone = loginForm.phone || ''
  forgotForm.code = ''
  forgotForm.newPassword = ''
  forgotForm.confirmPassword = ''
  forgotDialogVisible.value = true
  loadForgotCaptcha()
}

async function loadForgotCaptcha() {
  try {
    const res: any = await getCode()
    forgotForm.id = res.id
    forgotCaptchaImg.value = res.codeImg
    forgotForm.code = ''
  } catch (e) {
    console.error('获取验证码失败', e)
    ElNotification({
      title: '操作失败',
      message: '获取验证码失败',
      type: 'error',
      zIndex: 9999
    })
  }
}

async function handleForgotSubmit() {
  if (!forgotFormRef.value) return

  try {
    await forgotFormRef.value.validate()
  } catch {
    return
  }

  forgotLoading.value = true
  try {
    const payload: ModifyPassword = {
      phone: forgotForm.phone,
      id: forgotForm.id,
      code: forgotForm.code,
      type: <string>loginForm.type, // 跟随当前登录身份
      password: forgotForm.newPassword
    }

    await modifyPassword(payload)

    ElNotification({
      title: '操作成功',
      message: '密码已重置，请使用新密码登录',
      type: 'success',
      zIndex: 9999
    })

    forgotDialogVisible.value = false
    // 回填手机号
    loginForm.phone = forgotForm.phone
    // 刷新登录验证码
    loadCaptcha()
  } catch (e: any) {
    ElNotification({
      title: '操作失败',
      message: e?.response?.data?.message || '重置失败',
      type: 'error',
      zIndex: 9999
    })
    loadForgotCaptcha()
  } finally {
    forgotLoading.value = false
  }
}
</script>

<style scoped>
/* ==================== 全局容器：禁止滚动，强制居中 ==================== */
.login-container {
  position: fixed;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #fdf6f0 0%, #fff5f5 50%, #f0f4ff 100%);
  overflow: hidden;
  padding: 20px;
  box-sizing: border-box;
}

/* ==================== 背景装饰 ==================== */
.bg-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.paw {
  position: absolute;
  font-size: 48px;
  opacity: 0.08;
  animation: floatPaw 8s ease-in-out infinite;
}

.paw-1 { top: 10%; left: 8%; animation-delay: 0s; transform: rotate(-15deg); }
.paw-2 { top: 65%; left: 5%; animation-delay: 2s; transform: rotate(25deg); font-size: 64px; }
.paw-3 { top: 15%; right: 10%; animation-delay: 4s; transform: rotate(45deg); font-size: 56px; }
.paw-4 { bottom: 12%; right: 15%; animation-delay: 1s; transform: rotate(-30deg); font-size: 40px; }

.circle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.06;
}

.circle-1 { width: 400px; height: 400px; background: #ff9a76; top: -150px; right: -100px; }
.circle-2 { width: 300px; height: 300px; background: #6b8cff; bottom: -100px; left: -80px; }

@keyframes floatPaw {
  0%, 100% { transform: translateY(0) rotate(-15deg); }
  50% { transform: translateY(-20px) rotate(-5deg); }
}

/* ==================== 登录卡片 ==================== */
.login-card {
  position: relative;
  z-index: 10;
  display: flex;
  width: 900px;
  max-width: 100%;
  min-height: 560px;
  max-height: calc(100vh - 100px);
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  box-shadow:
      0 20px 60px rgba(180, 120, 100, 0.15),
      0 8px 24px rgba(0, 0, 0, 0.06),
      inset 0 1px 0 rgba(255, 255, 255, 0.8);
  overflow: hidden;
  animation: cardIn 0.6s ease-out;
}

@keyframes cardIn {
  from { opacity: 0; transform: translateY(30px) scale(0.98); }
  to { opacity: 1; transform: translateY(0) scale(1); }
}

/* ==================== 左侧品牌区 ==================== */
.brand-section {
  flex: 0 0 380px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 48px 32px;
  background: linear-gradient(160deg, #ff9a76 0%, #ff7e5f 40%, #feb47b 100%);
  color: #fff;
  text-align: center;
  position: relative;
  overflow: hidden;
}

.brand-section::before {
  content: '';
  position: absolute;
  width: 250px;
  height: 250px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  top: -80px;
  right: -80px;
}

.brand-section::after {
  content: '';
  position: absolute;
  width: 180px;
  height: 180px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 50%;
  bottom: -60px;
  left: -60px;
}

.logo-area {
  display: flex;
  gap: 12px;
  font-size: 48px;
  margin-bottom: 20px;
  position: relative;
  z-index: 1;
}

.logo-icon {
  display: inline-block;
  animation: bounce 2s ease-in-out infinite;
  filter: drop-shadow(0 4px 8px rgba(0, 0, 0, 0.15));
}

.logo-icon:nth-child(2) { animation-delay: 0.3s; }

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-8px); }
}

.brand-title {
  font-size: 24px;
  font-weight: 700;
  margin: 0 0 8px;
  letter-spacing: 2px;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: relative;
  z-index: 1;
}

.brand-subtitle {
  font-size: 15px;
  opacity: 0.9;
  margin: 0 0 24px;
  letter-spacing: 4px;
  font-weight: 300;
  position: relative;
  z-index: 1;
}

.brand-divider {
  width: 60px;
  height: 2px;
  background: rgba(255, 255, 255, 0.5);
  border-radius: 2px;
  margin-bottom: 24px;
  position: relative;
  z-index: 1;
}

.brand-quote {
  font-size: 13px;
  line-height: 1.8;
  opacity: 0.85;
  margin: 0;
  font-style: italic;
  max-width: 240px;
  position: relative;
  z-index: 1;
}

/* ==================== 右侧表单区 ==================== */
.form-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 36px 48px;
  overflow-y: auto;
}

.form-title {
  font-size: 24px;
  font-weight: 700;
  color: #2d3748;
  margin: 0 0 8px;
  letter-spacing: 1px;
}

.form-desc {
  font-size: 14px;
  color: #a0aec0;
  margin: 0 0 16px;
}

/* ==================== 身份切换 ==================== */
.role-switcher {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  padding: 4px;
  background: #f7fafc;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
}

.role-tab {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 10px 8px;
  font-size: 13px;
  font-weight: 500;
  color: #718096;
  background: transparent;
  border: none;
  border-radius: 9px;
  cursor: pointer;
  transition: all 0.25s ease;
  font-family: inherit;
}

.role-tab:hover {
  color: #2d3748;
  background: rgba(255, 255, 255, 0.6);
}

.role-tab.active {
  background: #fff;
  color: #ff7e5f;
  box-shadow: 0 2px 8px rgba(255, 126, 95, 0.15);
}

.role-icon {
  font-size: 15px;
  line-height: 1;
}

.role-text {
  white-space: nowrap;
}

/* ==================== 登录表单 ==================== */
.login-form {
  width: 100%;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: 12px;
  padding: 4px 16px;
  background: #f7fafc;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  transition: all 0.25s ease;
}

.login-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #cbd5e0 inset;
  background: #fff;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #ff9a76 inset;
  background: #fff;
}

.login-form :deep(.el-input__inner) {
  height: 44px;
  font-size: 14px;
  color: #2d3748;
}

.login-form :deep(.el-input__prefix) {
  color: #a0aec0;
  font-size: 18px;
}

.captcha-row {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
}

.captcha-img {
  height: 54px;
  border-radius: 12px;
  cursor: pointer;
  border: 1px solid #e2e8f0;
  background: #f7fafc;
  object-fit: cover;
}

.captcha-placeholder {
  height: 54px;
  line-height: 54px;
  padding: 0 16px;
  font-size: 12px;
  color: #a0aec0;
  border: 1px dashed #e2e8f0;
  border-radius: 12px;
  cursor: pointer;
  background: #f7fafc;
}

.form-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
}

.form-options :deep(.el-checkbox__label) {
  font-size: 13px;
  color: #718096;
}

.form-options :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #ff9a76;
  border-color: #ff9a76;
}

.form-options :deep(.el-link) {
  font-size: 13px;
  color: #ff7e5f;
}

.form-options :deep(.el-link:hover) {
  color: #ff9a76;
}

.login-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 4px;
  border-radius: 12px;
  border: none;
  background: linear-gradient(135deg, #ff9a76 0%, #ff7e5f 100%);
  transition: all 0.3s ease;
  box-shadow: 0 4px 16px rgba(255, 126, 95, 0.35);
}

.login-button:hover {
  background: linear-gradient(135deg, #ff8f68 0%, #ff6b4a 100%);
  box-shadow: 0 6px 24px rgba(255, 126, 95, 0.5);
  transform: translateY(-1px);
}

.login-button:active {
  transform: translateY(0);
  box-shadow: 0 2px 8px rgba(255, 126, 95, 0.3);
}

.form-footer {
  margin-top: 16px;
  text-align: center;
}

.footer-text {
  font-size: 12px;
  color: #a0aec0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  margin: 0;
}

.footer-text .el-icon {
  font-size: 14px;
  color: #cbd5e0;
}

/* ==================== 版权信息 ==================== */
.copyright {
  position: fixed;
  bottom: 20px;
  left: 0;
  right: 0;
  text-align: center;
  font-size: 12px;
  color: #a0aec0;
  z-index: 10;
  letter-spacing: 1px;
  pointer-events: none;
}

/* ==================== 忘记密码弹窗 ==================== */
.forgot-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
}

.forgot-dialog :deep(.el-dialog__header) {
  display: none;
}

.forgot-dialog :deep(.el-dialog__body) {
  padding: 0;
}

.forgot-layout {
  display: flex;
  min-height: 520px;
}

.forgot-left {
  width: 260px;
  flex-shrink: 0;
  background: linear-gradient(160deg, #ff9a76 0%, #ff7e5f 100%);
  color: #fff;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 40px 28px 32px;
}

.forgot-left .brand {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.forgot-left .brand-logo {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
}

.forgot-left .brand h2 {
  font-size: 20px;
  font-weight: 600;
  margin: 0 0 4px;
  letter-spacing: 1px;
}

.forgot-left .brand-slogan {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.7);
  margin: 0;
  letter-spacing: 3px;
}

.forgot-left .brand-footer h3 {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 6px;
}

.forgot-left .brand-footer p {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
  margin: 0;
  line-height: 1.6;
}

.forgot-right {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 32px 32px 24px;
  background: #fff;
}

.forgot-header {
  margin-bottom: 12px;
}

.forgot-header h2 {
  font-size: 20px;
  color: #1a1a1a;
  font-weight: 600;
  margin: 0 0 6px;
}

.forgot-header p {
  font-size: 13px;
  color: #909399;
  margin: 0;
}

.forgot-role-tip {
  font-size: 13px;
  color: #718096;
  margin-bottom: 16px;
  padding: 8px 12px;
  background: #f7fafc;
  border-radius: 8px;
  border-left: 3px solid #ff9a76;
}

.forgot-role-tip strong {
  color: #ff7e5f;
  font-weight: 600;
}

.forgot-form {
  flex: 1;
}

.forgot-form :deep(.el-form-item__label) {
  font-size: 13px;
  color: #606266;
  font-weight: 500;
  padding-bottom: 6px;
}

.forgot-form :deep(.el-input__wrapper) {
  border-radius: 10px;
  padding: 4px 14px;
}

.forgot-form :deep(.el-input__inner) {
  font-size: 14px;
}

.forgot-footer {
  display: flex;
  gap: 12px;
  margin-top: 8px;
}

.forgot-footer .el-button {
  flex: 1;
  border-radius: 10px;
  height: 44px;
}

.forgot-footer .login-btn {
  background: linear-gradient(135deg, #ff9a76 0%, #ff7e5f 100%) !important;
  border: none !important;
  color: #fff !important;
}

.forgot-footer .login-btn:hover {
  background: linear-gradient(135deg, #ff8f68 0%, #ff6b4a 100%) !important;
}

/* ==================== 响应式适配 ==================== */
@media (max-width: 768px) {
  .login-card {
    flex-direction: column;
    min-height: auto;
    width: 100%;
    max-width: 420px;
    max-height: calc(100vh - 80px);
  }

  .brand-section {
    flex: none;
    padding: 28px 24px;
  }

  .brand-title { font-size: 20px; }
  .logo-area { font-size: 36px; margin-bottom: 12px; }
  .brand-quote { display: none; }
  .brand-divider { margin-bottom: 0; }

  .form-section { padding: 28px 28px 32px; }
  .form-title { font-size: 20px; }
  .login-button { letter-spacing: 3px; }
  .paw { display: none; }

  .role-tab { font-size: 12px; padding: 9px 6px; }
  .role-icon { font-size: 13px; }

  .forgot-dialog :deep(.el-dialog) { width: 90% !important; }
  .forgot-layout { flex-direction: column; min-height: auto; }

  .forgot-left {
    width: 100%;
    padding: 24px 20px;
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
  }

  .forgot-left .brand { flex-direction: row; align-items: center; gap: 12px; }
  .forgot-left .brand-logo { width: 40px; height: 40px; margin-bottom: 0; }
  .forgot-left .brand h2 { font-size: 16px; margin: 0; }
  .forgot-left .brand-slogan,
  .forgot-left .brand-footer { display: none; }

  .forgot-right { padding: 24px 20px 20px; }
}

@media (max-width: 400px) {
  .form-section { padding: 24px 20px 28px; }
  .form-options { flex-direction: column; align-items: flex-start; gap: 12px; }
  .role-text { font-size: 11px; }
}

@media (max-height: 700px) {
  .brand-section { padding: 28px 24px; }
  .form-section { padding: 24px 36px; }
  .form-desc { margin-bottom: 12px; }
  .login-form :deep(.el-form-item) { margin-bottom: 14px; }
  .form-footer { margin-top: 12px; }
}
</style>

<style>
html, body {
  margin: 0;
  padding: 0;
  overflow: hidden;
  width: 100%;
  height: 100%;
}
</style>