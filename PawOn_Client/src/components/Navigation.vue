<template>
  <el-menu
      :default-active="activeIndex"
      class="el-menu-demo"
      mode="horizontal"
      :ellipsis="false"
  >
    <el-menu-item index="0">
      <img
          style="width: 50px"
          src="../assets/kitty_logo.png"
          alt="kitty"
      />
      <h2 class="title">PawOn</h2>
    </el-menu-item>
    <el-menu-item index="/">
      <RouterLink to="/">首页</RouterLink>
    </el-menu-item>
    <el-menu-item index="/species">
      <RouterLink to="/species">种类图鉴</RouterLink>
    </el-menu-item>
    <el-menu-item index="/encyclopedia">
      <RouterLink to="/encyclopedia">百科知识</RouterLink>
    </el-menu-item>
    <el-menu-item index="/aid">
      <RouterLink to="/aid">请求援助</RouterLink>
    </el-menu-item>
    <el-sub-menu index="7" style="margin-right: -15px">
      <template #title>
        <RouterLink to="/adoption/process">宠物领养</RouterLink>
      </template>
      <el-menu-item index="/adoption/process">
        <RouterLink to="/adoption/process">领养流程</RouterLink>
      </el-menu-item>
      <el-menu-item index="/adoption/offline">
        <RouterLink to="/adoption/offline">领养</RouterLink>
      </el-menu-item>
    </el-sub-menu>
    <el-sub-menu index="8" style="margin-right: -15px">
      <template #title>加入我们</template>
      <el-menu-item index="/join/volunteer">
        <RouterLink to="/join/volunteer">志愿者</RouterLink>
      </el-menu-item>
      <el-menu-item index="/join/sponsor">
        <RouterLink to="/join/sponsor">助养</RouterLink>
      </el-menu-item>
      <el-menu-item index="/join/rescue">
        <RouterLink to="/join/rescue">救助站</RouterLink>
      </el-menu-item>
    </el-sub-menu>
    <el-menu-item index="/donate">
      <RouterLink to="/donate">捐赠</RouterLink>
    </el-menu-item>

    <!-- 右侧头像 -->
    <el-menu-item index="avatar" class="avatar-item">
      <el-dropdown v-if="isLoggedIn" trigger="click" @command="handleCommand">
        <el-avatar :size="36" :src="userAvatar"/>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">
              <RouterLink to="/profile">个人中心</RouterLink>
            </el-dropdown-item>
            <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
      <el-avatar
          v-else
          :size="36"
          :src="defaultAvatar"
          class="avatar-clickable"
          @click="loginDialogVisible = true"
      />
    </el-menu-item>
  </el-menu>

  <!-- 登录弹窗 -->
  <el-dialog
      v-model="loginDialogVisible"
      width="420px"
      :close-on-click-modal="false"
      align-center
      destroy-on-close
      class="login-dialog"
  >
    <div class="login-header">
      <div class="logo">
        <img src="../assets/kitty_logo.png" alt="PawOn"/>
      </div>
      <h2>欢迎回来</h2>
      <p>登录爪安，一起守护它们</p>
    </div>

    <el-alert
        title="未注册的账号将直接自动注册"
        type="info"
        :closable="false"
        show-icon
        class="login-alert"
    />

    <el-form :model="loginForm" label-position="top" class="login-form">
      <el-form-item label="手机号">
        <el-input v-model="loginForm.phone" placeholder="请输入手机号" clearable size="large"/>
      </el-form-item>

      <el-form-item label="密码">
        <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" show-password clearable size="large"/>
      </el-form-item>

      <el-form-item label="验证码">
        <div class="captcha-row">
          <el-input v-model="loginForm.code" placeholder="请输入验证码" clearable size="large" style="flex: 1"/>
          <img v-if="captchaImg" :src="captchaImg" class="captcha-img" alt="验证码" @click="loadCaptcha"/>
          <span v-else class="captcha-placeholder" @click="loadCaptcha">加载中...</span>
        </div>
      </el-form-item>
    </el-form>

    <div class="forgot-row">
      <el-button link @click="openForgotDialog">忘记密码？</el-button>
    </div>

    <template #footer>
      <div class="login-footer">
        <el-button size="large" @click="loginDialogVisible = false">取消</el-button>
        <el-button class="login-btn" size="large" :loading="loginLoading" @click="handleLogin">
          登录 / 注册
        </el-button>
      </div>
    </template>
  </el-dialog>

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
            <img src="../assets/kitty_logo.png" alt="PawOn"/>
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

        <el-form :model="forgotForm" label-position="top" class="forgot-form">
          <el-form-item label="手机号">
            <el-input v-model="forgotForm.phone" placeholder="请输入绑定的手机号" clearable size="large"/>
          </el-form-item>

          <el-form-item label="验证码">
            <div class="captcha-row">
              <el-input v-model="forgotForm.code" placeholder="请输入验证码" clearable size="large" style="flex: 1"/>
              <img v-if="forgotCaptchaImg" :src="forgotCaptchaImg" class="captcha-img" alt="验证码" @click="loadForgotCaptcha"/>
              <span v-else class="captcha-placeholder" @click="loadForgotCaptcha">加载中...</span>
            </div>
          </el-form-item>

          <el-form-item label="新密码">
            <el-input v-model="forgotForm.newPassword" type="password" placeholder="请输入新密码" show-password clearable size="large"/>
          </el-form-item>

          <el-form-item label="确认新密码">
            <el-input v-model="forgotForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password clearable size="large"/>
          </el-form-item>
        </el-form>

        <div class="forgot-footer">
          <el-button size="large" @click="forgotDialogVisible = false">取消</el-button>
          <el-button class="login-btn" size="large" :loading="forgotLoading" @click="handleForgotSubmit">
            重置密码
          </el-button>
        </div>
      </div>
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
import {onMounted, ref, watch} from 'vue'
import {RouterLink, useRoute, useRouter} from 'vue-router'
import {ElNotification} from 'element-plus'
import type {LoginDto, ModifyPassword} from "@/types/Login.ts";
import {getCode, loginOrRegister, modifyPassword} from "@/api/Authorization.ts";

defineOptions({name: 'Navigation'})

const route = useRoute()
const router = useRouter()

const activeIndex = ref(route.path)
watch(
    () => route.path,
    (path) => {
      activeIndex.value = path
    }
)

// ------------------- 头像相关 -------------------
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
const userAvatar = ref(defaultAvatar)
const isLoggedIn = ref(false)

function checkLogin() {
  const token = localStorage.getItem('token')
  isLoggedIn.value = !!token
}

onMounted(() => {
  checkLogin()
})

function handleCommand(command: string) {
  if (command === 'logout') {
    localStorage.removeItem('token')
    isLoggedIn.value = false
    ElNotification({
      title: '操作成功',
      message: '退出登录成功',
      type: 'success',
      zIndex: 9999
    })
    router.push('/')
  } else if (command === 'profile') {
    router.push('/profile')
  }
}

// ------------------- 登录相关 -------------------
const loginDialogVisible = ref(false)
const loginLoading = ref(false)
const captchaImg = ref('')

const loginForm = ref<LoginDto>({
  id: '',
  code: '',
  phone: '',
  password: '',
  type: 'ROLE_USER'
})

async function loadCaptcha() {
  try {
    const res: any = await getCode()
    loginForm.value.id = res.id
    captchaImg.value = res.codeImg
    loginForm.value.code = ''
  } catch (e) {
    ElNotification({
      title: '操作失败',
      message: '获取验证码失败',
      type: 'error',
      zIndex: 9999
    })
  }
}

watch(loginDialogVisible, (val) => {
  if (val) {
    loginForm.value = {id: '', code: '', phone: '', password: '', type: 'ROLE_USER'}
    loadCaptcha()
  }
})

async function handleLogin() {
  if (!loginForm.value.phone) {
    ElNotification({title: '操作提示', message: '请输入手机号', type: 'warning', zIndex: 9999})
    return
  }
  if (!loginForm.value.password) {
    ElNotification({title: '操作提示', message: '请输入密码', type: 'warning', zIndex: 9999})
    return
  }
  if (!loginForm.value.code) {
    ElNotification({title: '操作提示', message: '请输入验证码', type: 'warning', zIndex: 9999})
    return
  }

  loginLoading.value = true
  try {
    const res: any = await loginOrRegister(loginForm.value)
    localStorage.setItem('token', res)
    isLoggedIn.value = true
    loginDialogVisible.value = false
    ElNotification({title: '操作成功', message: '登录成功', type: 'success', zIndex: 9999})
    loginForm.value = {id: '', code: '', phone: '', password: '', type: 'ROLE_USER'}
  } catch (e: any) {
    ElNotification({
      title: '操作失败',
      message: e?.response?.data?.message || '登录失败',
      type: 'error',
      zIndex: 9999
    })
    loadCaptcha()
  } finally {
    loginLoading.value = false
  }
}

// ------------------- 忘记密码相关 -------------------
const forgotDialogVisible = ref(false)
const forgotLoading = ref(false)
const forgotCaptchaImg = ref('')

const forgotForm = ref({
  id: '',
  phone: '',
  code: '',
  newPassword: '',
  confirmPassword: ''
})

function openForgotDialog() {
  loginDialogVisible.value = false
  forgotForm.value = {
    id: '',
    phone: '',
    code: '',
    newPassword: '',
    confirmPassword: ''
  }
  forgotDialogVisible.value = true
  loadForgotCaptcha()
}

async function loadForgotCaptcha() {
  try {
    const res: any = await getCode()
    forgotForm.value.id = res.id
    forgotCaptchaImg.value = res.codeImg
    forgotForm.value.code = ''
  } catch (e) {
    console.error('获取验证码失败', e)
    ElNotification({title: '操作失败', message: '获取验证码失败', type: 'error', zIndex: 9999})
  }
}

async function handleForgotSubmit() {
  if (!forgotForm.value.phone) {
    ElNotification({title: '操作提示', message: '请输入手机号', type: 'warning', zIndex: 9999})
    return
  }
  if (!forgotForm.value.code) {
    ElNotification({title: '操作提示', message: '请输入验证码', type: 'warning', zIndex: 9999})
    return
  }
  if (!forgotForm.value.newPassword) {
    ElNotification({title: '操作提示', message: '请输入新密码', type: 'warning', zIndex: 9999})
    return
  }
  if (forgotForm.value.newPassword !== forgotForm.value.confirmPassword) {
    ElNotification({title: '操作提示', message: '两次输入的密码不一致', type: 'warning', zIndex: 9999})
    return
  }

  forgotLoading.value = true
  try {
    const payload: ModifyPassword = {
      phone: forgotForm.value.phone,
      id: forgotForm.value.id,
      code: forgotForm.value.code,
      type: 'ROLE_USER',
      password: forgotForm.value.newPassword
    }

    await modifyPassword(payload)

    ElNotification({
      title: '操作成功',
      message: '密码已重置，请使用新密码登录',
      type: 'success',
      zIndex: 9999
    })
    forgotDialogVisible.value = false
    loginDialogVisible.value = true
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
.el-menu--horizontal > .el-menu-item:nth-child(1) {
  margin-right: auto;
}

.demo-type > div {
  flex: 1;
  text-align: center;
}

.demo-type > div:not(:last-child) {
  border-right: 1px solid var(--el-border-color);
}

.el-menu-item {
  text-align: center;
  justify-content: center;
}

a {
  text-decoration: none;
  color: black;
}

.avatar-item {
  margin-left: auto;
  padding: 0 16px;
}

.avatar-clickable {
  cursor: pointer;
}

/* ============ 登录弹窗样式 ============ */
.login-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
}

.login-dialog :deep(.el-dialog__header) {
  display: none;
}

.login-dialog :deep(.el-dialog__body) {
  padding: 0;
}

.login-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 32px 24px 20px;
  background: linear-gradient(135deg, #f5f5f5 0%, #e8e8e8 100%);
}

.login-header .logo {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
}

.login-header .logo img {
  width: 40px;
  height: 40px;
  object-fit: contain;
}

.login-header h2 {
  font-size: 20px;
  color: #1a1a1a;
  font-weight: 600;
  margin: 0 0 6px;
}

.login-header p {
  font-size: 13px;
  color: #909399;
  margin: 0;
}

.login-alert {
  margin: 10px 1px 0;
  border-radius: 8px;
}

.login-form {
  padding: 20px 24px 4px;
}

.login-form :deep(.el-form-item__label) {
  font-size: 13px;
  color: #606266;
  font-weight: 500;
  padding-bottom: 6px;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: 10px;
  padding: 4px 14px;
}

.login-form :deep(.el-input__inner) {
  font-size: 14px;
}

.forgot-row {
  display: flex;
  justify-content: flex-end;
  padding: 0 24px;
  margin-top: -8px;
}

.forgot-row :deep(.el-button) {
  font-size: 13px;
  color: #909399;
}

.forgot-row :deep(.el-button:hover) {
  color: #1a1a1a;
}

.captcha-row {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
}

.captcha-img {
  height: 40px;
  border-radius: 8px;
  cursor: pointer;
  border: 1px solid #dcdfe6;
}

.captcha-placeholder {
  height: 40px;
  line-height: 40px;
  padding: 0 12px;
  font-size: 12px;
  color: #909399;
  border: 1px dashed #dcdfe6;
  border-radius: 8px;
  cursor: pointer;
}

.login-footer {
  display: flex;
  gap: 12px;
  padding: 0 24px 24px;
}

.login-footer .el-button {
  flex: 1;
  border-radius: 10px;
  height: 44px;
}

.login-btn {
  background: #1a1a1a !important;
  border-color: #1a1a1a !important;
  color: #fff !important;
}

.login-btn:hover {
  background: #333 !important;
  border-color: #333 !important;
}

/* ============ 忘记密码弹窗（左右布局） ============ */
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
  background: linear-gradient(160deg, #1a1a1a 0%, #333 100%);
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
  background: rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
}

.forgot-left .brand-logo img {
  width: 32px;
  height: 32px;
  object-fit: contain;
}

.forgot-left .brand h2 {
  font-size: 20px;
  font-weight: 600;
  margin: 0 0 4px;
  letter-spacing: 1px;
}

.forgot-left .brand-slogan {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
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
  color: rgba(255, 255, 255, 0.6);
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
  margin-bottom: 20px;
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

@media (max-width: 768px) {
  .forgot-dialog :deep(.el-dialog) {
    width: 90% !important;
  }

  .forgot-layout {
    flex-direction: column;
    min-height: auto;
  }

  .forgot-left {
    width: 100%;
    padding: 24px 20px;
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
  }

  .forgot-left .brand {
    flex-direction: row;
    align-items: center;
    gap: 12px;
  }

  .forgot-left .brand-logo {
    width: 40px;
    height: 40px;
    margin-bottom: 0;
  }

  .forgot-left .brand-logo img {
    width: 24px;
    height: 24px;
  }

  .forgot-left .brand h2 {
    font-size: 16px;
    margin: 0;
  }

  .forgot-left .brand-slogan,
  .forgot-left .brand-footer {
    display: none;
  }

  .forgot-right {
    padding: 24px 20px 20px;
  }
}
</style>