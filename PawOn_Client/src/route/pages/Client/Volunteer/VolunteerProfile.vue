<template>
  <div class="profile-view" v-loading="loading">
    <!-- 未登录状态 -->
    <div v-if="!isLogin" class="guest-view">
      <el-avatar :size="72" class="avatar guest-avatar">
        <el-icon :size="36"><User /></el-icon>
      </el-avatar>
      <div class="guest-info">
        <h2 class="name">未登录</h2>
        <p class="desc">登录后可查看个人服务数据与积分</p>
      </div>
      <button class="btn-login" @click="handleLogin">立即登录</button>
    </div>

    <!-- 已登录状态 -->
    <template v-else>
      <div class="profile-header">
        <el-avatar :size="72" class="avatar">
          {{ avatarText }}
        </el-avatar>
        <div class="user-info">
          <h2 class="name">{{ info.nickname || '未设置昵称' }}</h2>
          <div class="tags">
            <span class="tag-vol">认证志愿者</span>
            <span
                class="tag-score"
                :class="isCreditWarning ? 'score-danger' : 'score-success'"
            >
              信用分 {{ info.creditScore ?? 0 }}
            </span>
            <span v-if="isCreditWarning" class="tag-warning">
              信誉分过低 接单已冻结
            </span>
          </div>
        </div>
      </div>

      <div class="stats-board">
        <div class="stat-item">
          <div class="num">{{ info.serviceHours ?? 0 }}</div>
          <div class="label">服务时长(分钟)</div>
        </div>
        <div class="stat-item">
          <div class="num">{{ info.completedTasks ?? 0 }}</div>
          <div class="label">完成委托</div>
        </div>
        <div class="stat-item">
          <div class="num">{{ info.points ?? 0 }}</div>
          <div class="label">累计积分</div>
        </div>
      </div>

      <div class="menu-list">
        <div class="menu-item">
          <span>我的证书</span>
          <el-icon><ArrowRight /></el-icon>
        </div>
        <div class="menu-item">
          <span>积分商城</span>
          <el-icon><ArrowRight /></el-icon>
        </div>
      </div>

      <button class="btn-logout" @click="handleLogout">退出登录</button>
    </template>
  </div>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { ArrowRight, User } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { getAccountInfo } from '@/api/VolunteerSide.ts'
import type { VolunteerUserInfoVo } from '@/types/VolunteerSide.ts'

defineOptions({ name: 'VolunteerProfile' })

const router = useRouter()

// ==================== 登录状态 ====================
const isLogin = ref(!!localStorage.getItem('volunteer_token'))

// ==================== 数据状态 ====================
const loading = ref(false)
const info = ref<VolunteerUserInfoVo>({})

// 头像文字：取昵称的第一个字，没有昵称则默认“志”
const avatarText = computed(() => {
  const name = info.value.nickname?.trim()
  return name ? name.charAt(0).toUpperCase() : '志'
})

// 信誉分是否低于 60 分
const isCreditWarning = computed(() => {
  return (info.value.creditScore ?? 0) < 60
})

// ==================== 获取信息 ====================
async function loadAccountInfo() {
  if (!isLogin.value) return
  loading.value = true
  try {
    const data = await getAccountInfo()
    info.value = data || {}
  } catch (e: any) {
    ElMessage.error(e?.message || '获取账户信息失败')
  } finally {
    loading.value = false
  }
}

// ==================== 登录 ====================
const handleLogin = () => {
  // 请根据你的路由实际路径调整
  router.push('/volunteer/login')
}

// ==================== 退出登录 ====================
const handleLogout = () => {
  // 1. 删除本地存储的 token
  localStorage.removeItem('volunteer_token')
  localStorage.removeItem('volunteer_user_info') // 如果有其他需要清理的数据也可以一起清理

  // 2. 状态复位
  isLogin.value = false
  info.value = {}

  // 3. 提示
  ElMessage.success('已退出登录')
}

// ==================== 生命周期 ====================
onMounted(() => {
  loadAccountInfo()
})
</script>

<style scoped>
.profile-view {
  padding: 24px 16px;
  min-height: 200px;
}

/* ==================== 未登录状态 ==================== */
.guest-view {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 0;
  text-align: center;
}

.guest-avatar {
  background: #1a222b;
  border: 1px solid #2a3440;
  color: #4a5a6a;
  margin-bottom: 16px;
}

.guest-info .name {
  font-size: 20px;
  color: #e8edf2;
  margin: 0 0 8px;
}

.guest-info .desc {
  font-size: 13px;
  color: #8b9aab;
  margin: 0 0 32px;
}

.btn-login {
  width: 200px;
  padding: 12px 0;
  background: linear-gradient(135deg, #ff9a76, #ff7e5f);
  border: none;
  color: #fff;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn-login:hover {
  background: linear-gradient(135deg, #ff8f68, #ff6b4a);
}

/* ==================== 已登录状态 ==================== */
.profile-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.avatar {
  background: linear-gradient(135deg, #ff9a76, #ff7e5f);
  color: #fff;
  font-weight: 600;
  font-size: 28px;
  flex-shrink: 0;
}

.name {
  font-size: 20px;
  color: #e8edf2;
  margin: 0 0 8px;
}

.tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  align-items: center;
}

.tag-vol {
  font-size: 12px;
  color: #6b8cff;
  background: rgba(107, 140, 255, 0.1);
  padding: 2px 8px;
  border-radius: 4px;
}

.tag-score {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
}

.score-success {
  color: #52c41a;
  background: rgba(82, 196, 26, 0.1);
}

.score-danger {
  color: #f5222d;
  background: rgba(245, 34, 45, 0.1);
}

.tag-warning {
  font-size: 12px;
  color: #f5222d;
  background: rgba(245, 34, 45, 0.1);
  padding: 2px 8px;
  border-radius: 4px;
  font-weight: 500;
}

.stats-board {
  display: flex;
  background: #141b22;
  border: 1px solid #2a3440;
  border-radius: 12px;
  padding: 20px 0;
  margin-bottom: 24px;
}

.stat-item {
  flex: 1;
  text-align: center;
  position: relative;
}

.stat-item:not(:last-child)::after {
  content: '';
  position: absolute;
  right: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 1px;
  height: 30px;
  background: #2a3440;
}

.stat-item .num {
  font-size: 20px;
  font-weight: 700;
  color: #e8edf2;
  margin-bottom: 4px;
}

.stat-item .label {
  font-size: 12px;
  color: #8b9aab;
}

.menu-list {
  background: #141b22;
  border: 1px solid #2a3440;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 24px;
}

.menu-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  color: #e8edf2;
  font-size: 15px;
  border-bottom: 1px solid #2a3440;
  cursor: pointer;
  transition: background 0.2s ease;
}

.menu-item:hover {
  background: #1a222b;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-item .el-icon {
  color: #4a5a6a;
}

.btn-logout {
  width: 100%;
  padding: 14px 0;
  background: transparent;
  border: 1px solid #f5222d;
  color: #f5222d;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn-logout:hover {
  background: rgba(245, 34, 45, 0.1);
  color: #ff4d4f;
  border-color: #ff4d4f;
}
</style>