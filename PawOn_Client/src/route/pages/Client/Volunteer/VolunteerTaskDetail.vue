<template>
  <div class="detail-view-wrapper" v-loading="loading">
    <div class="detail-view">
      <!-- 顶部导航 -->
      <div class="nav-header">
        <el-icon class="back-icon" @click="goBack"><ArrowLeft /></el-icon>
        <span class="nav-title">任务详情</span>
        <div class="nav-right"></div>
      </div>

      <!-- 滚动内容区 -->
      <div class="detail-content" v-if="task">
        <!-- 头部核心信息 -->
        <div class="info-header">
          <div class="tag" :class="getTagClass(task.type)">
            {{ task.type || '其他' }}
          </div>
          <h1 class="title">{{ task.title }}</h1>
          <div class="meta-row">
            <span class="publisher">{{ task.publisherName || '爪安' }} 发布</span>
            <span class="time">发布于 {{ formatTime(task.createdAt) }}</span>
          </div>
        </div>

        <!-- 数据看板 -->
        <div class="stats-board">
          <div class="stat-item">
            <div class="num reward-num">{{ task.reward ?? 0 }}</div>
            <div class="label">奖励积分</div>
          </div>
          <div class="stat-item">
            <div class="num">{{ task.applicantCount ?? 0 }} / {{ task.needCount ?? 1 }}</div>
            <div class="label">报名 / 需求</div>
          </div>
        </div>

        <!-- 委托地点（一键复制） -->
        <div class="detail-section">
          <div class="section-title">委托地点</div>
          <div class="desc-box address-box">
            <span class="address-text">{{ task.location || '-' }}</span>
            <el-icon
                v-if="task.location"
                class="copy-icon"
                title="复制地址"
                @click="copyAddress(task.location)"
            >
              <CopyDocument />
            </el-icon>
          </div>
        </div>

        <!-- 任务开始时间 -->
        <div class="detail-section">
          <div class="section-title">任务开始时间</div>
          <div class="desc-box">{{ formatTime(task.deadline, 'YYYY-MM-DD HH:mm') }}</div>
        </div>

        <!-- 任务描述 -->
        <div class="detail-section">
          <div class="section-title">任务描述</div>
          <div class="desc-box">{{ task.description || '暂无详细描述' }}</div>
        </div>
      </div>

      <!-- 底部操作栏 -->
      <div class="bottom-action" v-if="task">
        <!-- 1. 任务正在进行中（优先级最高） -->
        <template v-if="task.taskStatus === 'ongoing'">
          <button class="btn-accept btn-disabled" disabled>
            任务正在进行中
          </button>
        </template>

        <!-- 2. 已报名状态 -->
        <template v-else-if="task.applyStatus === 'accepted'">
          <button class="btn-accept btn-disabled" disabled>
            已报名
          </button>
          <button
              class="btn-cancel"
              :disabled="canceling || !canCancel"
              :title="!canCancel ? '任务开始前两小时不允许取消' : ''"
              @click="cancelTask"
          >
            {{ canceling ? '取消中...' : '取消接取' }}
          </button>
        </template>

        <!-- 3. 未报名状态 -->
        <template v-else>
          <button
              class="btn-accept"
              :disabled="isFulled || task.status !== 'recruiting' || submitting"
              @click="acceptTask"
          >
            {{
              submitting ? '报名中...' :
                  task.status !== 'recruiting'
                      ? '该任务不在招募中'
                      : (isFulled ? '已满员' : '报名')
            }}
          </button>
        </template>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, CopyDocument } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

// 引入接口和类型
import {
  getTaskDetail,
  acceptTask as apiAcceptTask,
  getAccountInfo,
  cancelAcceptTask as apiCancelAcceptTask
} from '@/api/VolunteerSide.ts'
import type { TaskVo, VolunteerUserInfoVo } from '@/types/VolunteerSide.ts'

defineOptions({ name: 'VolunteerTaskDetail' })

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const canceling = ref(false)
const task = ref<TaskVo | null>(null)
const userInfo = ref<VolunteerUserInfoVo | null>(null)

// 计算是否满员
const isFulled = computed(() => {
  if (!task.value) return true
  return (task.value.applicantCount ?? 0) >= (task.value.needCount ?? 1)
})

// 计算是否允许取消（任务开始前两小时内不允许取消）
const canCancel = computed(() => {
  if (!task.value?.deadline) return true

  const now = dayjs()
  const deadline = dayjs(task.value.deadline)

  if (now.isAfter(deadline)) return false

  return now.isBefore(deadline.subtract(2, 'hour'))
})

// 映射与方法
function getTagClass(type?: string) {
  const map: Record<string, string> = {
    '日常照料': 'tag-care', '宣传推广': 'tag-promotion', '拍摄记录': 'tag-shooting',
    '活动策划': 'tag-planning', '运输接送': 'tag-transport', '技术支持': 'tag-tech',
    '领养回访': 'tag-followup', '物资募集': 'tag-materials'
  }
  return map[type || ''] || 'tag-other'
}

const formatTime = (time?: string, format = 'MM月DD日 HH:mm') => {
  if (!time) return '-'
  const d = dayjs(time)
  return d.isValid() ? d.format(format) : time
}

function goBack() {
  router.back()
}

// ==================== 一键复制地址 ====================
const copyAddress = async (text: string) => {
  if (!text) return
  try {
    await navigator.clipboard.writeText(text)
    ElMessage.success('地址已复制到剪贴板')
  } catch (err) {
    const textArea = document.createElement('textarea')
    textArea.value = text
    textArea.style.position = 'fixed'
    textArea.style.opacity = '0'
    document.body.appendChild(textArea)
    textArea.select()
    try {
      document.execCommand('copy')
      ElMessage.success('地址已复制到剪贴板')
    } catch (e) {
      ElMessage.error('复制失败，请手动选择复制')
    }
    document.body.removeChild(textArea)
  }
}

// ==================== 获取详情数据与用户信息 ====================
async function loadPageData() {
  const id = route.params.id
  if (!id) {
    ElMessage.error('缺少任务ID参数')
    goBack()
    return
  }

  loading.value = true
  try {
    const [taskRes, userRes] = await Promise.all([
      getTaskDetail(Number(id)),
      getAccountInfo()
    ])
    task.value = taskRes
    userInfo.value = userRes
  } catch (error: any) {
    ElMessage.error(error?.message || '获取页面数据失败')
  } finally {
    loading.value = false
  }
}

// ==================== 报名操作 ====================
const acceptTask = async () => {
  if (!task.value || isFulled.value || task.value.status !== 'recruiting') return

  if (!userInfo.value?.volunteerId) {
    ElMessage.warning('未获取到志愿者信息，请重新登录')
    return
  }

  submitting.value = true
  try {
    await apiAcceptTask({
      taskId: task.value.id!,
      volunteerId: userInfo.value.volunteerId
    })

    ElMessage.success('报名成功！请按时前往')
    task.value.applyStatus = 'accepted'
    if (task.value.applicantCount !== undefined) {
      task.value.applicantCount++
    }
  } catch (error: any) {
    ElMessage.error(error?.message || '报名失败')
  } finally {
    submitting.value = false
  }
}

// ==================== 取消接取操作 ====================
const cancelTask = () => {
  if (!canCancel.value) {
    ElMessage.warning('任务开始前两小时内不可取消接取')
    return
  }

  ElMessageBox.confirm('确定要取消接取该任务吗？', '提示', {
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '再想想',
    customClass: 'dark-message-box'
  }).then(async () => {
    if (!task.value || !userInfo.value?.volunteerId) return

    canceling.value = true
    try {
      await apiCancelAcceptTask({
        taskId: task.value.id!,
        volunteerId: userInfo.value.volunteerId
      })

      ElMessage.success('已取消接取')
      task.value.applyStatus = 'not_accepted'
      if (task.value.applicantCount !== undefined && task.value.applicantCount > 0) {
        task.value.applicantCount--
      }
    } catch (error: any) {
      ElMessage.error(error?.message || '取消失败')
    } finally {
      canceling.value = false
    }
  }).catch(() => {})
}

onMounted(() => {
  loadPageData()
})
</script>

<style scoped>
/* ==================== 布局框架 ==================== */
.detail-view-wrapper {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  background-color: #0e1217;
  overflow: hidden;
}

.detail-view {
  width: calc(100vw - 20px);
  max-width: 600px;
  height: 100%;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
}

/* 顶部导航 */
.nav-header {
  width: 100%;
  height: 48px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 12px;
  box-sizing: border-box;
  background-color: #0e1217;
  border-bottom: 1px solid #2a3440;
}

.back-icon {
  font-size: 20px;
  color: #e8edf2;
  cursor: pointer;
}

.nav-title {
  font-size: 16px;
  font-weight: 600;
  color: #e8edf2;
}

.nav-right {
  width: 20px;
}

/* 滚动内容区 */
.detail-content {
  flex: 1;
  overflow-y: auto;
  padding: 20px 12px;
  scrollbar-width: none;
}

.detail-content::-webkit-scrollbar {
  display: none;
}

/* ==================== 头部信息 ==================== */
.info-header {
  margin-bottom: 24px;
}

.tag {
  display: inline-block;
  font-size: 12px;
  padding: 4px 10px;
  border-radius: 6px;
  font-weight: 500;
  margin-bottom: 12px;
}

.tag-care { color: #ff9a76; background: rgba(255, 154, 118, 0.12); }
.tag-promotion { color: #f5222d; background: rgba(245, 34, 45, 0.12); }
.tag-shooting { color: #722ed1; background: rgba(114, 46, 209, 0.12); }
.tag-planning { color: #eb2f96; background: rgba(235, 47, 150, 0.12); }
.tag-transport { color: #faad14; background: rgba(250, 173, 20, 0.12); }
.tag-tech { color: #1890ff; background: rgba(24, 144, 255, 0.12); }
.tag-followup { color: #13c2c2; background: rgba(19, 194, 194, 0.12); }
.tag-materials { color: #52c41a; background: rgba(82, 196, 26, 0.12); }
.tag-other { color: #8b9aab; background: rgba(139, 154, 171, 0.12); }

.title {
  font-size: 22px;
  color: #e8edf2;
  font-weight: 700;
  line-height: 1.4;
  margin: 0 0 12px;
}

.meta-row {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #8b9aab;
}

/* ==================== 数据看板 ==================== */
.stats-board {
  display: flex;
  background: #141b22;
  border: 1px solid #2a3440;
  border-radius: 12px;
  padding: 16px 0;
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

.stat-item .reward-num {
  color: #faad14;
}

.stat-item .label {
  font-size: 12px;
  color: #8b9aab;
}

/* ==================== 详情区块 ==================== */
.detail-section {
  margin-bottom: 24px;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #e8edf2;
  margin-bottom: 12px;
  padding-left: 8px;
  border-left: 3px solid #ff9a76;
}

.desc-box {
  font-size: 14px;
  color: #e8edf2;
  line-height: 1.6;
  padding: 12px 16px;
  background: #141b22;
  border: 1px solid #2a3440;
  border-radius: 10px;
}

/* 地址区域样式与复制图标 */
.address-box {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}
.address-text {
  flex: 1;
  word-break: break-all;
}
.copy-icon {
  font-size: 18px;
  color: #8b9aab;
  cursor: pointer;
  transition: color 0.2s;
  margin-top: 2px;
}
.copy-icon:hover {
  color: #ff9a76;
}

/* ==================== 底部操作栏 ==================== */
.bottom-action {
  width: 100%;
  flex-shrink: 0;
  padding: 12px 16px;
  box-sizing: border-box;
  background: #141b22;
  border-top: 1px solid #2a3440;
  display: flex;
  justify-content: center;
  gap: 12px;
}

.btn-accept {
  flex: 1;
  max-width: 600px;
  padding: 12px 0;
  background: linear-gradient(135deg, #ff9a76, #ff7e5f);
  color: #fff;
  border: none;
  border-radius: 24px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: opacity 0.2s;
}

.btn-accept:active:not(:disabled) {
  opacity: 0.8;
}

.btn-accept:disabled {
  background: #2a3440;
  color: #4a5a6a;
  cursor: not-allowed;
}

.btn-disabled {
  flex: 2;
}

.btn-cancel {
  flex: 1;
  padding: 12px 0;
  background: transparent;
  color: #f5222d;
  border: 1px solid #f5222d;
  border-radius: 24px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-cancel:active:not(:disabled) {
  background: rgba(245, 34, 45, 0.1);
}

.btn-cancel:disabled {
  border-color: #4a5a6a;
  color: #4a5a6a;
  cursor: not-allowed;
}
</style>

<!-- ==================== 非 scoped：全局暗色适配 ==================== -->
<style>
/* ============ 确认弹窗（ElMessageBox）暗色主题 ============ */
.dark-message-box.el-message-box {
  background-color: #141b22 !important;
  border: 1px solid #2a3440 !important;
  border-radius: 12px !important;
  padding: 20px 22px !important;
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.45) !important;
}

.dark-message-box .el-message-box__header {
  padding: 0 0 12px !important;
}

.dark-message-box .el-message-box__title {
  color: #e8edf2 !important;
  font-size: 16px;
  font-weight: 600;
}

.dark-message-box .el-message-box__headerbtn {
  top: 16px;
  right: 16px;
}

.dark-message-box .el-message-box__headerbtn .el-message-box__close {
  color: #8b9aab !important;
}

.dark-message-box .el-message-box__headerbtn:hover .el-message-box__close {
  color: #ff9a76 !important;
}

.dark-message-box .el-message-box__content {
  color: #e8edf2 !important;
  padding: 0 0 16px !important;
  font-size: 14px;
  line-height: 1.6;
}

.dark-message-box .el-message-box__message {
  color: #e8edf2 !important;
}

.dark-message-box .el-message-box__status.el-icon {
  color: #faad14 !important;
}

.dark-message-box .el-message-box__btns {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 0 !important;
}

.dark-message-box .el-message-box__btns .el-button--default {
  background-color: #141b22 !important;
  border-color: #2a3440 !important;
  color: #8b9aab !important;
  height: 32px;
}

.dark-message-box .el-message-box__btns .el-button--default:hover {
  background-color: #1a222b !important;
  border-color: #3a4655 !important;
  color: #e8edf2 !important;
}

.dark-message-box .el-message-box__btns .el-button--primary {
  background: linear-gradient(135deg, #ff9a76, #ff7e5f) !important;
  border: none !important;
  color: #fff !important;
  height: 32px;
}

.dark-message-box .el-message-box__btns .el-button--primary:hover {
  background: linear-gradient(135deg, #ff8f68, #ff6b4a) !important;
}
</style>