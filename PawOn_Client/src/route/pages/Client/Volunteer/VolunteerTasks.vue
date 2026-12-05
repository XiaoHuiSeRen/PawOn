<template>
  <div class="tasks-view">
    <div class="page-header-fixed">
      <h2>我的任务</h2>
    </div>

    <div class="list-container" v-loading="loading">
      <!-- 任务列表 -->
      <div
          class="task-card status-card"
          v-for="(task, index) in myTasks"
          :key="`${task.id}-${index}`"
          :class="{ 'is-canceled': task.applyStatus === 'canceled' }"
      >
        <!-- 卡片头部：类型 & 状态 -->
        <div class="card-header">
          <div class="tag" :class="getTagClass(task.type)">
            {{ task.type || '其他' }}
          </div>
          <div class="status-badge" :class="`status-${getDisplayStatus(task)}`">
            {{ getDisplayStatusText(task) }}
          </div>
        </div>

        <!-- 任务标题 -->
        <div class="card-title">{{ task.title }}</div>

        <!-- 补充信息：发布方 & 地址 -->
        <div class="card-info">
          <div class="info-row">
            <el-icon><OfficeBuilding /></el-icon>
            <span class="text-ellipsis">{{ task.publisherName || '爪安' }}</span>
          </div>
          <div class="info-row" v-if="task.location">
            <el-icon><Location /></el-icon>
            <span class="text-ellipsis">{{ task.location }}</span>
          </div>
        </div>

        <!-- 底部信息：时间 & 积分 -->
        <div class="card-footer">
          <span class="time-text">
            <el-icon><Clock /></el-icon>
            {{ formatTime(task.deadline) }}
          </span>
          <span class="reward">
            +{{ task.reward ?? 0 }} 积分
          </span>
        </div>

        <!-- ==================== 按钮操作区 ==================== -->
        <div class="action-wrap">
          <!-- 1. 已取消 -->
          <div class="tip-box canceled" v-if="task.applyStatus === 'canceled'">
            已取消接取
          </div>
          <!-- 2. 违规 -->
          <div class="tip-box penalty" v-else-if="task.applyStatus === 'penalized'">
            <el-icon><WarningFilled /></el-icon> 违规记录，扣除信用分
          </div>

          <!-- 3. 任务进行中 -->
          <template v-else-if="task.taskStatus === 'ongoing'">
            <!-- 3.1 已打卡，显示签退 -->
            <button
                v-if="task.applyStatus === 'ongoing'"
                class="btn-full btn-success"
                @click="handleCheckOut(task)"
            >
              完成签退
            </button>
            <!-- 3.2 未打卡，显示打卡 -->
            <button
                v-else
                class="btn-full btn-warning"
                :disabled="isCheckingIn"
                @click="handleCheckIn(task)"
            >
              <el-icon style="margin-right: 6px;" :class="{ 'is-loading': isCheckingIn }">
                <Position v-if="!isCheckingIn" />
                <Loading v-else />
              </el-icon>
              {{ isCheckingIn ? '定位打卡中...' : '到达打卡' }}
            </button>
          </template>

          <!-- 4. 已完成 -->
          <button
              v-else-if="task.taskStatus === 'done' || task.applyStatus === 'completed'"
              class="btn-full btn-success"
              disabled
          >
            任务已完成
          </button>

          <!-- 5. 未开始（双按钮） -->
          <div v-else class="btn-group">
            <button class="btn-half btn-primary" disabled>
              等待任务开始
            </button>
            <button class="btn-half btn-cancel" @click="handleCancel(task)">
              取消接取
            </button>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="!loading && myTasks.length === 0" class="empty-block">
        <el-icon :size="48" color="#4a5a6a"><Postcard /></el-icon>
        <p>暂无已接取的任务</p>
      </div>
    </div>

    <!-- ★ 自定义签退码输入弹窗 -->
    <el-dialog
        v-model="signOutDialogVisible"
        title="任务签退"
        width="360px"
        class="dark-dialog"
        :close-on-click-modal="false"
        destroy-on-close
    >
      <div class="otp-container">
        <p class="otp-tip">请输入委托方提供的 4 位签退码</p>

        <!-- 用 4 个原生 input 模拟 OTP 框 -->
        <div class="otp-inputs">
          <input
              v-for="(digit, index) in 4"
              :key="index"
              :ref="(el) => setOtpRef(el, index)"
              v-model="otpValues[index]"
              type="text"
              maxlength="1"
              class="otp-input"
              :disabled="isVerifying"
              @input="handleOtpInput(index, $event)"
              @keydown.delete="handleOtpDelete(index, $event)"
              @paste="handlePaste($event)"
          />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script lang="ts" setup>
import { ref, onMounted, nextTick } from 'vue'
import { Clock, Postcard, OfficeBuilding, Location, WarningFilled, Position, Loading } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

import {
  getAcceptedTaskList,
  arriveTask,
  cancelAcceptTask,
  getAccountInfo,
  checkCheckOutCode
} from '@/api/VolunteerSide.ts'
import type {
  TaskVo,
  VolunteerUserInfoVo,
  VerifySignOut
} from '@/types/VolunteerSide.ts'

defineOptions({ name: 'VolunteerTasks' })

// ==================== 数据状态 ====================
const loading = ref(false)
const myTasks = ref<TaskVo[]>([])
const isCheckingIn = ref(false)
const userInfo = ref<VolunteerUserInfoVo | null>(null)

// 签退弹窗相关状态
const signOutDialogVisible = ref(false)
const isVerifying = ref(false)
const currentTask = ref<TaskVo | null>(null)

const LOCATION_CACHE_KEY = 'volunteer_location_data'
let mapInstance: any = null

// ==================== OTP 输入框逻辑 ====================
const otpValues = ref(['', '', '', ''])
const otpRefs = ref<any[]>([])

const setOtpRef = (el: any, index: number) => {
  if (el) otpRefs.value[index] = el
}

// 监听输入
const handleOtpInput = (index: number, event: Event) => {
  const input = event.target as HTMLInputElement
  const val = input.value

  // 限制只能输入数字
  if (val && !/^\d+$/.test(val)) {
    otpValues.value[index] = ''
    input.value = ''
    return
  }

  // 自动聚焦下一个框
  if (val && index < 3) {
    otpRefs.value[index + 1]?.focus()
  }

  checkAutoVerify()
}

// 监听退格删除
const handleOtpDelete = (index: number, event: KeyboardEvent) => {
  if (!otpValues.value[index] && index > 0) {
    otpValues.value[index - 1] = ''
    otpRefs.value[index - 1]?.focus()
  }
}

// 监听粘贴事件
const handlePaste = (event: ClipboardEvent) => {
  event.preventDefault()
  const pastedData = event.clipboardData?.getData('text')
  if (pastedData && /^\d{4}$/.test(pastedData)) {
    otpValues.value = pastedData.split('')
    otpRefs.value[3]?.focus()
    checkAutoVerify()
  }
}

// 检查是否满 4 位，满则自动发起校验
const checkAutoVerify = () => {
  const code = otpValues.value.join('')
  if (code.length === 4 && !isVerifying.value) {
    verifyCode(code)
  }
}

const verifyCode = async (code: string) => {
  if (!currentTask.value?.id) return

  isVerifying.value = true
  try {
    const payload: VerifySignOut = {
      id: currentTask.value.id,
      code: code
    }
    await checkCheckOutCode(payload)

    ElMessage.success('签退成功！')
    currentTask.value.taskStatus = 'done'
    currentTask.value.applyStatus = 'completed'
    signOutDialogVisible.value = false
    myTasks.value = sortTasks(myTasks.value)
  } catch (error: any) {
    ElMessage.error(error?.message || '签退码错误，签退失败')
    // 校验失败清空输入框并聚焦第一个
    otpValues.value = ['', '', '', '']
    nextTick(() => {
      otpRefs.value[0]?.focus()
    })
  } finally {
    isVerifying.value = false
  }
}

// ==================== 映射与方法 ====================
function getTagClass(type?: string) {
  const map: Record<string, string> = {
    '日常照料': 'tag-care', '宣传推广': 'tag-promotion', '拍摄记录': 'tag-shooting',
    '活动策划': 'tag-planning', '运输接送': 'tag-transport', '技术支持': 'tag-tech',
    '领养回访': 'tag-followup', '物资募集': 'tag-materials'
  }
  return map[type || ''] || 'tag-other'
}

function getDisplayStatus(task: TaskVo) {
  if (task.applyStatus === 'canceled') return 'canceled'
  if (task.applyStatus === 'penalized') return 'penalized'
  if (task.taskStatus === 'done' || task.applyStatus === 'completed') return 'completed'
  if (task.taskStatus === 'ongoing') return 'ongoing'
  return 'waiting'
}

function getDisplayStatusText(task: TaskVo) {
  const status = getDisplayStatus(task)
  const map: Record<string, string> = {
    waiting: '等待开始', ongoing: '进行中', completed: '已完成', canceled: '已取消', penalized: '违规'
  }
  return map[status] || '未知状态'
}

const formatTime = (time?: string) => {
  if (!time) return '-'
  const d = dayjs(time)
  return d.isValid() ? d.format('MM月DD日 HH:mm') : time
}

// ==================== 排序逻辑 ====================
function sortTasks(tasks: TaskVo[]) {
  const statusWeight: Record<string, number> = { 'ongoing': 1, 'waiting': 2, 'penalized': 3, 'completed': 4, 'canceled': 5 }
  return tasks.sort((a, b) => {
    const aWeight = statusWeight[getDisplayStatus(a)] || 99
    const bWeight = statusWeight[getDisplayStatus(b)] || 99
    if (aWeight !== bWeight) return aWeight - bWeight
    const aTime = a.deadline ? dayjs(a.deadline) : dayjs(0)
    const bTime = b.deadline ? dayjs(b.deadline) : dayjs(0)
    if (['ongoing', 'waiting'].includes(getDisplayStatus(a))) return aTime.valueOf() - bTime.valueOf()
    return bTime.valueOf() - aTime.valueOf()
  })
}

// ==================== 接口对接 ====================
async function loadTasks() {
  loading.value = true
  try {
    const [res, userRes] = await Promise.all([
      getAcceptedTaskList(),
      getAccountInfo()
    ])
    const records: TaskVo[] = Array.isArray(res) ? res : (res.records ?? res.rows ?? res.list ?? res.data?.records ?? res.data?.list ?? [])
    myTasks.value = sortTasks(records)
    userInfo.value = userRes
  } catch (error: any) {
    ElMessage.error(error?.message || '获取任务列表失败')
  } finally {
    loading.value = false
  }
}

// ==================== 定位与打卡 ====================
function loadAMapScript(): Promise<void> {
  return new Promise((resolve, reject) => {
    if ((window as any).AMap) { resolve(); return }
    ;(window as any)._AMapSecurityConfig = { securityJsCode: 'ff3211e271d6b8f8299a0a3053a84bec' }
    const script = document.createElement('script')
    script.src = `https://webapi.amap.com/maps?v=2.0&key=a03bcde76317d70af5bacaf8ab425241&plugin=AMap.Geolocation,AMap.Geocoder`
    script.onload = () => resolve()
    script.onerror = () => reject(new Error('高德地图 JS API 加载失败'))
    document.head.appendChild(script)
  })
}

async function getCurrentLocation(): Promise<string> {
  return new Promise(async (resolve, reject) => {
    try {
      await loadAMapScript()
      const AMap = (window as any).AMap

      if (!mapInstance) {
        const div = document.createElement('div')
        div.id = 'amap-location-container-checkin'
        div.style.display = 'none'
        document.body.appendChild(div)
        mapInstance = new AMap.Map(div, { resizeEnable: true })
      }

      AMap.plugin(['AMap.Geolocation', 'AMap.Geocoder'], () => {
        const geolocation = new AMap.Geolocation({ enableHighAccuracy: true, timeout: 10000 })
        mapInstance.addControl(geolocation)

        geolocation.getCurrentPosition((status: string, result: any) => {
          if (status === 'complete') {
            const geocoder = new AMap.Geocoder({ radius: 1000 })
            geocoder.getAddress([result.position.lng, result.position.lat], (geoStatus: string, geoResult: any) => {
              if (geoStatus === 'complete' && geoResult.regeocode) {
                const addressComponent = geoResult.regeocode.addressComponent
                const city = addressComponent.city || addressComponent.province || ''
                const district = addressComponent.district || ''
                resolve(`${city}${district ? ' · ' + district : ''}`)
              } else {
                reject(new Error('逆地理编码失败'))
              }
            })
          } else {
            reject(new Error(result.message || '定位失败'))
          }
        })
      })
    } catch (error) {
      reject(error)
    }
  })
}

const handleCheckIn = async (task: TaskVo) => {
  if (!task.id || isCheckingIn.value) return

  isCheckingIn.value = true
  try {
    const cacheStr = sessionStorage.getItem(LOCATION_CACHE_KEY)
    if (!cacheStr) {
      ElMessage.warning('未获取到您的初始定位，请先返回首页刷新定位')
      return
    }

    const cacheData = JSON.parse(cacheStr)
    const cacheLocation = cacheData.address

    ElMessage.info('正在获取当前位置，请稍候...')
    const currentLocation = await getCurrentLocation()

    if (currentLocation.trim() !== cacheLocation.trim()) {
      ElMessage.error(`打卡失败：当前位置(${currentLocation})与接单位置(${cacheLocation})不符`)
      return
    }

    await arriveTask(task.id)
    ElMessage.success('打卡成功！')
    task.applyStatus = 'ongoing'

  } catch (error: any) {
    ElMessage.error(error?.message || '打卡失败，请重试')
  } finally {
    isCheckingIn.value = false
  }
}

// ==================== 取消接取 ====================
const handleCheckOut = (task: TaskVo) => {
  currentTask.value = task
  otpValues.value = ['', '', '', '']
  signOutDialogVisible.value = true
  nextTick(() => {
    otpRefs.value[0]?.focus()
  })
}

const handleCancel = (task: TaskVo) => {
  if (!task.id) return
  if (!userInfo.value?.volunteerId) {
    ElMessage.warning('未获取到志愿者信息，请重新登录')
    return
  }

  ElMessageBox.confirm('确定要取消接取该任务吗？', '提示', {
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '再想想',
    customClass: 'dark-message-box'
  }).then(async () => {
    try {
      await cancelAcceptTask({
        taskId: task.id!,
        volunteerId: userInfo.value.volunteerId
      })
      ElMessage.success('已取消接取')
      task.applyStatus = 'canceled'
      myTasks.value = sortTasks(myTasks.value)
    } catch (error: any) {
      ElMessage.error(error?.message || '取消失败')
    }
  }).catch(() => {})
}

// ==================== 生命周期 ====================
onMounted(() => {
  loadTasks()
})
</script>

<style scoped>
.tasks-view {
  padding-top: 50px;
  padding-bottom: 20px;
  min-height: 100vh;
  background-color: #0e1217;
}

.page-header-fixed {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 50px;
  background: #141b22;
  display: flex;
  align-items: center;
  padding: 0 16px;
  border-bottom: 1px solid #2a3440;
  z-index: 10;
}
.page-header-fixed h2 {
  font-size: 16px;
  margin: 0;
  color: #e8edf2;
}

.list-container {
  padding: 12px;
}

.task-card {
  background: #141b22;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
  border: 1px solid #2a3440;
  transition: all 0.3s;
}

.task-card.is-canceled {
  opacity: 0.6;
  background: #101419;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.tag {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 4px;
  font-weight: 500;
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

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #e8edf2;
  margin-bottom: 12px;
}

.card-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 12px;
}
.info-row {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #8b9aab;
}
.text-ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px dashed #2a3440;
  padding-top: 12px;
  font-size: 12px;
  color: #8b9aab;
}

.time-text {
  display: flex;
  align-items: center;
  gap: 4px;
}

.reward {
  color: #faad14;
  font-weight: 600;
  font-size: 16px;
}

.status-badge {
  font-size: 12px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 4px;
}
.status-badge.status-waiting { color: #6b8cff; background: rgba(107, 140, 255, 0.1); }
.status-badge.status-ongoing { color: #faad14; background: rgba(250, 173, 20, 0.1); }
.status-badge.status-completed { color: #52c41a; background: rgba(82, 196, 26, 0.1); }
.status-badge.status-canceled { color: #8b9aab; background: rgba(139, 154, 171, 0.1); }
.status-badge.status-penalized { color: #f5222d; background: rgba(245, 34, 45, 0.1); }

/* ==================== 操作区样式 ==================== */
.action-wrap {
  margin-top: 12px;
  width: 100% !important;
  display: block !important;
}

.btn-full {
  display: block !important;
  width: 100% !important;
  padding: 10px 0 !important;
  border-radius: 8px !important;
  font-size: 14px !important;
  font-weight: 600 !important;
  text-align: center !important;
  cursor: pointer !important;
  transition: all 0.2s !important;
  box-sizing: border-box !important;
  border: none !important;
}

.btn-group {
  display: flex !important;
  justify-content: space-between !important;
  width: 100% !important;
  gap: 12px;
}

.btn-half {
  flex: 1;
  padding: 10px 0 !important;
  border-radius: 8px !important;
  font-size: 14px !important;
  font-weight: 600 !important;
  text-align: center !important;
  cursor: pointer !important;
  transition: all 0.2s !important;
  box-sizing: border-box !important;
  border: none !important;
}

.btn-warning {
  background: rgba(250, 173, 20, 0.1) !important;
  color: #faad14 !important;
  border: 1px solid #faad14 !important;
}
.btn-warning:hover:not(:disabled) { background: rgba(250, 173, 20, 0.2) !important; }
.btn-warning:disabled { opacity: 0.6; cursor: not-allowed; }

.btn-primary {
  background: rgba(107, 140, 255, 0.1) !important;
  color: #6b8cff !important;
  border: 1px solid #6b8cff !important;
  cursor: not-allowed;
}

.btn-success {
  background: rgba(82, 196, 26, 0.1) !important;
  color: #52c41a !important;
  border: 1px solid #52c41a !important;
  cursor: pointer;
}
.btn-success:hover:not(:disabled) { background: rgba(82, 196, 26, 0.2) !important; }

.btn-cancel {
  background: transparent !important;
  color: #f5222d !important;
  border: 1px solid #f5222d !important;
}
.btn-cancel:hover:not(:disabled) { background: rgba(245, 34, 45, 0.1) !important; }

.tip-box {
  width: 100%;
  text-align: center;
  padding: 10px 12px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  box-sizing: border-box;
}
.tip-box.penalty {
  background: rgba(245, 34, 45, 0.1);
  border: 1px solid rgba(245, 34, 45, 0.3);
  color: #f5222d;
}
.tip-box.canceled {
  background: rgba(139, 154, 171, 0.1);
  border: 1px solid rgba(139, 154, 171, 0.2);
  color: #8b9aab;
}

/* ==================== 自定义 OTP 弹窗样式 ==================== */
.otp-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px 0;
}

.otp-tip {
  color: #8b9aab;
  font-size: 14px;
  margin: 0 0 20px;
}

.otp-inputs {
  display: flex;
  gap: 12px;
}

.otp-input {
  width: 48px;
  height: 48px;
  background-color: #1a222b;
  border: 1px solid #2a3440;
  border-radius: 8px;
  color: #e8edf2;
  font-size: 24px;
  font-weight: 600;
  text-align: center;
  outline: none;
  transition: all 0.2s;
}

.otp-input:focus {
  border-color: #ff9a76;
  box-shadow: 0 0 0 1px #ff9a76 inset;
}
</style>

<!-- ==================== 非 scoped：全局暗色适配 ==================== -->
<style>
/* ============ 自定义弹窗（ElDialog）暗色主题 ============ */
.dark-dialog.el-dialog {
  background-color: #141b22 !important;
  border: 1px solid #2a3440 !important;
  border-radius: 14px !important;
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.45) !important;
}

.dark-dialog .el-dialog__header {
  background-color: #141b22 !important;
  border-bottom: 1px solid #2a3440;
  padding: 20px 20px 16px;
  margin-right: 0;
}

.dark-dialog .el-dialog__title {
  color: #e8edf2 !important;
  font-size: 16px;
  font-weight: 600;
}

.dark-dialog .el-dialog__headerbtn .el-dialog__close {
  color: #8b9aab !important;
}

.dark-dialog .el-dialog__headerbtn:hover .el-dialog__close {
  color: #ff9a76 !important;
}

.dark-dialog .el-dialog__body {
  background-color: #141b22 !important;
  color: #e8edf2;
  padding: 20px !important;
}
</style>