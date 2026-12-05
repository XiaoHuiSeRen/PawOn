<template>
  <!-- 页面标题 -->
  <div class="page-header">
    <div class="page-header-left">
      <h1 class="page-title">领养申请</h1>
      <p class="page-desc">全平台领养申请记录 · 支持搜索与筛选</p>
    </div>
    <div class="page-header-right">
      <el-tag type="info" effect="plain" size="small">
        <el-icon><InfoFilled /></el-icon>
        数据范围：全平台
      </el-tag>
    </div>
  </div>

  <!-- 统计条 -->
  <el-row :gutter="20" class="stat-row">
    <el-col :xs="12" :sm="6" :md="3" v-for="item in statItems" :key="item.key">
      <div class="mini-stat">
        <div class="mini-stat-label">{{ item.label }}</div>
        <div class="mini-stat-value" :style="{ color: item.color }">
          <template v-if="statsLoading">
            <el-icon class="is-loading"><Loading /></el-icon>
          </template>
          <template v-else>
            {{ item.value }}
            <span class="mini-stat-unit">{{ item.unit }}</span>
          </template>
        </div>
      </div>
    </el-col>
  </el-row>

  <!-- 筛选区 -->
  <el-card class="filter-card" shadow="never">
    <div class="filter-body">
      <div class="filter-grid">
        <div class="filter-item">
          <label class="filter-label">申请人</label>
          <el-input
              v-model="filters.applicant"
              placeholder="请输入申请人昵称"
              clearable
              :prefix-icon="Search"
              @input="handleSearchDebounced"
          />
        </div>

        <div class="filter-item">
          <label class="filter-label">联系电话</label>
          <el-input
              v-model="filters.phone"
              placeholder="请输入联系电话"
              clearable
              :prefix-icon="Search"
              @input="handleSearchDebounced"
          />
        </div>

        <div class="filter-item">
          <label class="filter-label">申请状态</label>
          <el-select
              v-model="filters.status"
              placeholder="全部状态"
              clearable
              style="width: 100%"
              @change="handleSearch"
          >
            <el-option label="待审核" value="pending" />
            <el-option label="已通过" value="passed" />
            <el-option label="已拒绝" value="rejected" />
            <el-option label="已取消" value="canceled" />
          </el-select>
        </div>

        <div class="filter-item">
          <label class="filter-label">申请时间</label>
          <el-date-picker
              v-model="filters.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD HH:mm:ss"
              :default-time="[new Date(2000, 0, 1, 0, 0, 0), new Date(2000, 0, 1, 23, 59, 59)]"
              style="width: 300px"
              @change="handleSearch"
          />
        </div>
      </div>

      <div class="filter-footer">
        <el-button :icon="RefreshLeft" @click="handleReset">
          重置筛选
        </el-button>
      </div>
    </div>
  </el-card>

  <!-- 表格区 -->
  <el-card class="table-card" shadow="never">
    <template #header>
      <div class="table-header">
        <span class="table-title">
          申请列表
          <span class="table-count" v-if="!initialLoading">已加载 {{ applicationList.length }} 条</span>
        </span>
        <div class="table-actions">
          <el-button size="small" :icon="Refresh" :disabled="initialLoading" @click="refreshApplications">
            刷新
          </el-button>
        </div>
      </div>
    </template>

    <!-- 首次加载：骨架屏 -->
    <div v-if="initialLoading" class="table-skeleton">
      <el-skeleton animated>
        <template #template>
          <div class="skeleton-header">
            <el-skeleton-item variant="text" style="width: 12%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 10%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 8%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 8%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 8%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 10%; height: 16px" />
          </div>
          <div class="skeleton-row" v-for="i in 8" :key="i">
            <div class="skeleton-cell-user">
              <el-skeleton-item variant="image" style="width: 40px; height: 40px; border-radius: 50%" />
              <div class="skeleton-cell-text">
                <el-skeleton-item variant="text" style="width: 100px" />
                <el-skeleton-item variant="text" style="width: 60px" />
              </div>
            </div>
            <el-skeleton-item variant="text" style="width: 10%" />
            <el-skeleton-item variant="text" style="width: 8%" />
            <el-skeleton-item variant="text" style="width: 8%" />
            <el-skeleton-item variant="text" style="width: 8%" />
            <el-skeleton-item variant="text" style="width: 10%" />
          </div>
        </template>
      </el-skeleton>
    </div>

    <!-- 无限滚动表格 -->
    <template v-else>
      <div class="table-wrap">
        <el-table
            v-infinite-scroll="loadMore"
            :infinite-scroll-disabled="infiniteScrollDisabled"
            :infinite-scroll-immediate="false"
            :infinite-scroll-distance="30"
            ref="tableRef"
            :data="applicationList"
            style="width: 100%"
            class="dark-table"
            height="640"
            @row-click="handleRowClick"
        >
          <!-- 申请人 -->
          <el-table-column label="申请人" min-width="220">
            <template #default="{ row }">
              <div class="user-cell">
                <el-avatar
                    :size="40"
                    class="user-avatar"
                >
                  <el-icon><User /></el-icon>
                </el-avatar>
                <div class="user-info">
                  <div class="user-name">{{ row.applicant || '未命名' }}</div>
                  <div class="user-sub">{{ row.applicantPhone || '未填写电话' }}</div>
                </div>
              </div>
            </template>
          </el-table-column>

          <!-- 动物名称 -->
          <el-table-column prop="animalName" label="动物名称" min-width="140" align="center">
            <template #default="{ row }">
              {{ row.animalName || '-' }}
            </template>
          </el-table-column>

          <!-- 动物类型 -->
          <el-table-column prop="animalType" label="动物类型" min-width="100" align="center">
            <template #default="{ row }">
              <span class="status-text info">{{ toAnimalTypeCn(row.animalType) }}</span>
            </template>
          </el-table-column>

          <!-- 所属救助站 -->
          <el-table-column prop="stationName" label="所属救助站" min-width="180" show-overflow-tooltip>
            <template #default="{ row }">
              {{ row.stationName || '-' }}
            </template>
          </el-table-column>

          <!-- 状态 -->
          <el-table-column prop="status" label="状态" min-width="100" align="center">
            <template #default="{ row }">
              <span
                  class="status-text"
                  :class="getStatusMeta(row.status).type"
              >
                {{ getStatusMeta(row.status).text }}
              </span>
            </template>
          </el-table-column>

          <!-- 申请时间 -->
          <el-table-column prop="applicationDate" label="申请时间" min-width="170">
            <template #default="{ row }">
              {{ formatDateTime(row.applicationDate) }}
            </template>
          </el-table-column>

          <!-- 操作 -->
          <el-table-column label="操作" width="200" align="center" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click.stop="handleView(row)">
                详情
              </el-button>

              <!-- 仅待审核可操作 -->
              <template v-if="row.status === 'pending'">
                <el-button link type="success" size="small" @click.stop="handleApprove(row)">
                  通过
                </el-button>
                <el-button link type="danger" size="small" @click.stop="handleReject(row)">
                  拒绝
                </el-button>
              </template>
            </template>
          </el-table-column>

          <template #empty>
            <div class="empty-block">
              <el-icon :size="48" color="#4a5a6a"><DocumentChecked /></el-icon>
              <p>暂无领养申请</p>
            </div>
          </template>
        </el-table>

        <!-- 底部加载状态 -->
        <div class="scroll-footer" v-if="applicationList.length > 0">
          <template v-if="loadingMore">
            <el-icon class="is-loading footer-icon"><Loading /></el-icon>
            <span class="footer-text">加载中...</span>
          </template>
          <template v-else-if="noMore">
            <span class="footer-text">— 已经到底啦 —</span>
          </template>
          <template v-else>
            <span class="footer-text">向下滚动加载更多</span>
          </template>
        </div>
      </div>
    </template>
  </el-card>

  <!-- ==================== 详情抽屉 ==================== -->
  <el-drawer
      v-model="detailVisible"
      title="申请详情"
      size="620px"
      :close-on-click-modal="true"
      class="dark-drawer"
  >
    <div v-loading="detailLoading" class="detail-wrap">
      <template v-if="detailData">
        <div class="detail-hero">
          <el-avatar
              :size="80"
              class="detail-cover"
          >
            <el-icon :size="36"><User /></el-icon>
          </el-avatar>
          <div class="detail-hero-info">
            <h2 class="detail-name">{{ detailData.applicant || '未命名' }}</h2>
            <div class="detail-tags">
              <span
                  class="status-text"
                  :class="getStatusMeta(detailData.status).type"
              >
                {{ getStatusMeta(detailData.status).text }}
              </span>
              <span class="dot">·</span>
              <span class="status-text info">{{ toAnimalTypeCn(detailData.animalType) }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">申请人信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">申请人</span>
              <span class="info-value">{{ detailData.applicant || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">联系电话</span>
              <span class="info-value">{{ detailData.applicantPhone || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">申请 ID</span>
              <span class="info-value">{{ detailData.id }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">申请时间</span>
              <span class="info-value">{{ formatDateTime(detailData.applicationDate) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">申请状态</span>
              <span class="info-value">
                <span
                    class="status-text"
                    :class="getStatusMeta(detailData.status).type"
                >
                  {{ getStatusMeta(detailData.status).text }}
                </span>
              </span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">动物信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">动物 ID</span>
              <span class="info-value">{{ detailData.animalId }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">动物名称</span>
              <span class="info-value">{{ detailData.animalName || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">动物类型</span>
              <span class="info-value">{{ toAnimalTypeCn(detailData.animalType) }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">所属救助站</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">救助站 ID</span>
              <span class="info-value">{{ detailData.stationId }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">救助站名称</span>
              <span class="info-value">{{ detailData.stationName || '-' }}</span>
            </div>
          </div>
        </div>

        <!-- 待审核：操作按钮 -->
        <div v-if="detailData.status === 'pending'" class="detail-actions">
          <el-button
              type="danger"
              :loading="submitting"
              @click="handleReject(detailData)"
          >
            拒绝
          </el-button>
          <el-button
              type="primary"
              :loading="submitting"
              @click="handleApprove(detailData)"
          >
            通过
          </el-button>
        </div>
      </template>
    </div>
  </el-drawer>
</template>

<script lang="ts" setup>
import { ref, reactive, onMounted, onBeforeUnmount, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import {
  User,
  Search,
  Refresh,
  RefreshLeft,
  InfoFilled,
  DocumentChecked,
  Loading
} from '@element-plus/icons-vue'

// ==================== 接口引入 ====================
// 请根据你项目的实际路径调整
import {
  getAdoptionApplicationCardData,
  getAdoptionApplicationList,
  getAdoptionApplicationDetail,
  approveAdoptionApplication
} from '@/api/PlatFormAdmin.ts'
import type {
  AdoptionApplicationCardVo,
  AdoptionFilterVo,
  AdoptionApplicationVo,
  ReviewResultDto
} from '@/types/PlatFormAdmin.ts'

defineOptions({ name: 'PlatformAdoptionApplications' })

// ==================== 时间格式化 ====================
function formatDateTime(value: string | null | undefined): string {
  if (!value) return '-'
  const d = dayjs(value)
  return d.isValid() ? d.format('YYYY:MM:DD HH:mm:ss') : value
}

// ==================== 动物种类映射 ====================
const ANIMAL_TYPE_CN: Record<string, string> = {
  cat: '猫',
  dog: '狗',
  rabbit: '兔',
  bird: '鸟',
  hamster: '仓鼠',
  guinea_pig: '荷兰猪',
  turtle: '乌龟',
  fish: '鱼',
  snake: '蛇',
  lizard: '蜥蜴',
  other: '其他'
}

function toAnimalTypeCn(type: string | null | undefined): string {
  if (!type) return '未知'
  return ANIMAL_TYPE_CN[type.toLowerCase()] ?? type
}

// ==================== 状态映射 ====================
type StatusType = 'success' | 'warning' | 'danger' | 'info'

const STATUS_MAP: Record<string, { text: string; type: StatusType }> = {
  // 小写
  pending: { text: '待审核', type: 'warning' },
  passed: { text: '已通过', type: 'success' },
  approved: { text: '已通过', type: 'success' },
  rejected: { text: '已拒绝', type: 'danger' },
  canceled: { text: '已取消', type: 'info' },
  cancelled: { text: '已取消', type: 'info' },

  // 大写
  PENDING: { text: '待审核', type: 'warning' },
  PASSED: { text: '已通过', type: 'success' },
  APPROVED: { text: '已通过', type: 'success' },
  REJECTED: { text: '已拒绝', type: 'danger' },
  CANCELED: { text: '已取消', type: 'info' },
  CANCELLED: { text: '已取消', type: 'info' },

  // 数字
  '0': { text: '待审核', type: 'warning' },
  '1': { text: '已通过', type: 'success' },
  '2': { text: '已拒绝', type: 'danger' },
  '3': { text: '已取消', type: 'info' },

  // 中文
  '待审核': { text: '待审核', type: 'warning' },
  '已通过': { text: '已通过', type: 'success' },
  '已拒绝': { text: '已拒绝', type: 'danger' },
  '已取消': { text: '已取消', type: 'info' }
}

function getStatusMeta(status: string | number | null | undefined): { text: string; type: StatusType } {
  if (status === null || status === undefined || status === '') {
    return { text: '-', type: 'info' }
  }
  const key = String(status).trim()
  return STATUS_MAP[key] ?? { text: key, type: 'info' }
}

// ==================== 统计条 ====================
const statsLoading = ref(false)

const statItems = reactive([
  { key: 'totalAdoptionApplicationCount', label: '申请总数', value: 0, unit: '条', color: '#e8edf2' },
  { key: 'pendingAdoptionApplicationCount', label: '待审核', value: 0, unit: '条', color: '#faad14' },
  { key: 'adoptedAdoptionApplicationCount', label: '已通过', value: 0, unit: '条', color: '#52c41a' },
  { key: 'rejectedAdoptionApplicationCount', label: '已拒绝', value: 0, unit: '条', color: '#f5222d' }
])

async function loadStats() {
  statsLoading.value = true
  try {
    const res: any = await getAdoptionApplicationCardData()
    const data: AdoptionApplicationCardVo = res?.data ?? res

    statItems[0]!.value = data?.totalAdoptionApplicationCount ?? 0
    statItems[1]!.value = data?.pendingAdoptionApplicationCount ?? 0
    statItems[2]!.value = data?.adoptedAdoptionApplicationCount ?? 0
    statItems[3]!.value = data?.rejectedAdoptionApplicationCount ?? 0
  } catch (e: any) {
    ElMessage.error(e?.message || '获取统计数据失败')
  } finally {
    statsLoading.value = false
  }
}

// ==================== 筛选条件 ====================
const filters = reactive({
  applicant: '',
  phone: '',
  status: '' as string,
  dateRange: [] as string[]
})

// ==================== 申请列表数据 ====================
const initialLoading = ref(false)
const loadingMore = ref(false)
const noMore = ref(false)

const applicationList = ref<AdoptionApplicationVo[]>([])

const pagination = reactive({
  pageNum: 1,
  pageSize: 10
})

const MIN_LOADING_TIME = 300

const infiniteScrollDisabled = computed(
    () => initialLoading.value || loadingMore.value || noMore.value
)

// ==================== 防抖 ====================
let searchTimer: ReturnType<typeof setTimeout> | null = null

function handleSearchDebounced() {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    handleSearch()
  }, 400)
}

onBeforeUnmount(() => {
  if (searchTimer) clearTimeout(searchTimer)
})

// ==================== 时间兜底：确保传给后端的是 yyyy-MM-dd HH:mm:ss ====================
function padTime(dateStr: string, endOfDay = false): string {
  if (!dateStr) return ''
  if (dateStr.includes(':')) return dateStr
  return endOfDay ? `${dateStr} 23:59:59` : `${dateStr} 00:00:00`
}

// ==================== 构建查询参数 ====================
function buildQuery(pageNum: number): AdoptionFilterVo {
  const dateRange = filters.dateRange

  let startTime = ''
  let endTime = ''

  if (dateRange && dateRange.length === 2) {
    startTime = padTime(dateRange[0]!, false)
    endTime = padTime(dateRange[1]!, true)
  }

  return {
    pageNum,
    pageSize: pagination.pageSize,
    applicant: filters.applicant || '',
    phone: filters.phone || '',
    status: filters.status || '',
    startTime,
    endTime
  }
}

// ==================== 首次加载 / 刷新 ====================
async function refreshApplications() {
  pagination.pageNum = 1
  noMore.value = false
  applicationList.value = []
  initialLoading.value = true
  const startTime = Date.now()

  try {
    const res: any = await getAdoptionApplicationList(buildQuery(pagination.pageNum))
    const list: AdoptionApplicationVo[] = Array.isArray(res) ? res : (res?.data ?? [])

    applicationList.value = list

    if (list.length === 0 || list.length < pagination.pageSize) {
      noMore.value = true
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '获取申请列表失败')
  } finally {
    const elapsed = Date.now() - startTime
    if (elapsed < MIN_LOADING_TIME) {
      await new Promise((resolve) => setTimeout(resolve, MIN_LOADING_TIME - elapsed))
    }
    initialLoading.value = false
  }
}

// ==================== 加载更多 ====================
async function loadMore() {
  if (loadingMore.value || noMore.value || initialLoading.value) return

  loadingMore.value = true
  pagination.pageNum += 1

  try {
    const res: any = await getAdoptionApplicationList(buildQuery(pagination.pageNum))
    const list: AdoptionApplicationVo[] = Array.isArray(res) ? res : (res?.data ?? [])

    applicationList.value = [...applicationList.value, ...list]

    if (list.length === 0 || list.length < pagination.pageSize) {
      noMore.value = true
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '加载更多失败')
    pagination.pageNum -= 1
  } finally {
    loadingMore.value = false
  }
}

// ==================== 操作 ====================
function handleSearch() {
  refreshApplications()
}

function handleReset() {
  filters.applicant = ''
  filters.phone = ''
  filters.status = ''
  filters.dateRange = []
  refreshApplications()
}

function handleRowClick(row: AdoptionApplicationVo) {
  handleView(row)
}

// ==================== 详情 ====================
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailData = ref<AdoptionApplicationVo | null>(null)

async function handleView(row: AdoptionApplicationVo) {
  detailVisible.value = true
  detailLoading.value = true
  detailData.value = null

  try {
    const res: any = await getAdoptionApplicationDetail(row.id)
    const data: AdoptionApplicationVo = res?.data ?? res
    detailData.value = data
  } catch (e: any) {
    ElMessage.error(e?.message || '获取申请详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

// ==================== 审核操作 ====================
const submitting = ref(false)

/**
 * 通过申请
 */
async function handleApprove(row: Pick<AdoptionApplicationVo, 'id' | 'applicant'>) {
  try {
    await ElMessageBox.confirm(
        `确定要通过「${row.applicant || '该申请人'}」的领养申请吗？`,
        '通过确认',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
          customClass: 'dark-message-box',
          closeOnClickModal: false
        }
    )
  } catch {
    return
  }

  submitting.value = true
  try {
    const payload: ReviewResultDto = {
      id: row.id,
      status: 'passed',
      remark: ''
    }
    await approveAdoptionApplication(payload)

    ElMessage.success('已通过')

    // 本地同步状态
    const listIndex = applicationList.value.findIndex((a) => a.id === row.id)
    if (listIndex !== -1) {
      applicationList.value[listIndex]!.status = 'passed'
    }
    if (detailData.value && detailData.value.id === row.id) {
      detailData.value.status = 'passed'
    }

    loadStats()
  } catch (e: any) {
    ElMessage.error(e?.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

/**
 * 拒绝申请：弹出输入框填写拒绝理由
 */
async function handleReject(row: Pick<AdoptionApplicationVo, 'id' | 'applicant'>) {
  let reason = ''
  try {
    const { value } = await ElMessageBox.prompt(
        '请输入拒绝理由',
        '拒绝申请',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          inputPlaceholder: '请输入拒绝理由',
          inputValidator: (val) => {
            if (!val || !val.trim()) return '拒绝理由不能为空'
            return true
          },
          customClass: 'dark-message-box',
          closeOnClickModal: false
        }
    )
    reason = value
  } catch {
    return
  }

  submitting.value = true
  try {
    const payload: ReviewResultDto = {
      id: row.id,
      status: 'rejected',
      remark: reason
    }
    await approveAdoptionApplication(payload)

    ElMessage.success('已拒绝')

    // 本地同步状态
    const listIndex = applicationList.value.findIndex((a) => a.id === row.id)
    if (listIndex !== -1) {
      applicationList.value[listIndex]!.status = 'rejected'
    }
    if (detailData.value && detailData.value.id === row.id) {
      detailData.value.status = 'rejected'
    }

    loadStats()
  } catch (e: any) {
    ElMessage.error(e?.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

// ==================== 生命周期 ====================
onMounted(() => {
  loadStats()
  refreshApplications()
})
</script>

<style scoped>
/* ==================== 页面标题 ==================== */
.page-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 20px;
  padding-top: 4px;
  gap: 16px;
}

.page-header-left {
  min-width: 0;
}

.page-title {
  font-size: 22px;
  font-weight: 700;
  color: #e8edf2;
  margin: 0 0 6px;
  letter-spacing: 0.5px;
}

.page-desc {
  font-size: 14px;
  color: #8b9aab;
  margin: 0;
}

.page-header-right {
  flex-shrink: 0;
}

.page-header-right :deep(.el-tag) {
  display: flex;
  align-items: center;
  gap: 4px;
  background: rgba(107, 140, 255, 0.1);
  border-color: rgba(107, 140, 255, 0.3);
  color: #6b8cff;
}

/* ==================== 统计条 ==================== */
.stat-row {
  margin-bottom: 20px;
}

.mini-stat {
  background: #141b22;
  border: 1px solid #2a3440;
  border-radius: 12px;
  padding: 14px 18px;
  margin-bottom: 12px;
  transition: all 0.25s ease;
}

.mini-stat:hover {
  border-color: #3a4655;
  transform: translateY(-2px);
}

.mini-stat-label {
  font-size: 12px;
  color: #8b9aab;
  margin-bottom: 6px;
}

.mini-stat-value {
  font-size: 22px;
  font-weight: 700;
  line-height: 1.2;
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.mini-stat-unit {
  font-size: 12px;
  font-weight: 400;
  color: #8b9aab;
}

.mini-stat-value .is-loading {
  animation: rotating 1.4s linear infinite;
  color: #8b9aab;
}

@keyframes rotating {
  from { transform: rotate(0); }
  to { transform: rotate(360deg); }
}

/* ==================== 筛选卡片 ==================== */
.filter-card {
  background: #141b22;
  border: 1px solid #2a3440;
  border-radius: 14px;
  margin-bottom: 20px;
}

.filter-card :deep(.el-card__body) {
  background: #141b22;
  padding: 20px;
}

.filter-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.filter-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px 20px;
  align-items: end;
}

.filter-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 0;
}

.filter-label {
  font-size: 12px;
  color: #8b9aab;
  font-weight: 400;
  padding-left: 2px;
}

.filter-footer {
  display: flex;
  justify-content: flex-end;
}

.filter-footer :deep(.el-button) {
  height: 32px;
  background: #1a222b;
  border-color: #2a3440;
  color: #8b9aab;
}

.filter-footer :deep(.el-button:hover) {
  background: #222b36;
  border-color: #3a4655;
  color: #ff9a76;
}

.filter-card :deep(.el-input__wrapper),
.filter-card :deep(.el-select__wrapper),
.filter-card :deep(.el-date-editor) {
  background: #1a222b;
  box-shadow: 0 0 0 1px #2a3440 inset;
  border-radius: 8px;
}

.filter-card :deep(.el-input__wrapper:hover),
.filter-card :deep(.el-select__wrapper:hover),
.filter-card :deep(.el-date-editor:hover) {
  box-shadow: 0 0 0 1px #3a4655 inset;
}

.filter-card :deep(.el-input__wrapper.is-focus),
.filter-card :deep(.el-select__wrapper.is-focused),
.filter-card :deep(.el-date-editor.is-active) {
  box-shadow: 0 0 0 1px #ff9a76 inset;
}

.filter-card :deep(.el-input__inner),
.filter-card :deep(.el-select__selected-item),
.filter-card :deep(.el-range-input) {
  color: #e8edf2;
  background: transparent;
}

.filter-card :deep(.el-input__inner::placeholder),
.filter-card :deep(.el-range-input::placeholder) {
  color: #4a5a6a;
}

.filter-card :deep(.el-range-separator) {
  color: #8b9aab;
}

/* ==================== 表格卡片 ==================== */
.table-card {
  background: #141b22;
  border: 1px solid #2a3440;
  border-radius: 14px;
}

.table-card :deep(.el-card__header) {
  background: #141b22;
  border-bottom: 1px solid #2a3440;
  padding: 14px 20px;
}

.table-card :deep(.el-card__body) {
  background: #141b22;
  padding: 0;
}

.table-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.table-title {
  font-size: 15px;
  font-weight: 600;
  color: #e8edf2;
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.table-count {
  font-size: 12px;
  font-weight: 400;
  color: #8b9aab;
}

.table-actions :deep(.el-button) {
  background: #1a222b;
  border-color: #2a3440;
  color: #8b9aab;
}

.table-actions :deep(.el-button:hover) {
  background: #222b36;
  border-color: #3a4655;
  color: #ff9a76;
}

.table-actions :deep(.el-button.is-disabled) {
  opacity: 0.5;
}

.table-wrap {
  position: relative;
}

/* ==================== 骨架屏 ==================== */
.table-skeleton {
  padding: 20px 24px;
  min-height: 620px;
}

.table-skeleton :deep(.el-skeleton__item) {
  background: linear-gradient(
      90deg,
      #1a222b 25%,
      #222b36 37%,
      #1a222b 63%
  );
  background-size: 400% 100%;
  border-radius: 6px;
}

.skeleton-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 12px 0;
  border-bottom: 1px solid #2a3440;
  margin-bottom: 4px;
}

.skeleton-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 14px 0;
  border-bottom: 1px solid #2a3440;
}

.skeleton-row:last-child {
  border-bottom: none;
}

.skeleton-cell-user {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 22%;
}

.skeleton-cell-text {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex: 1;
}

/* ==================== 暗色表格 ==================== */
.dark-table {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: transparent;
  --el-table-border-color: #2a3440;
  --el-table-text-color: #e8edf2;
  --el-table-header-text-color: #8b9aab;
  --el-table-row-hover-bg-color: rgba(255, 255, 255, 0.04);
  background: transparent;
  font-size: 14px;
}

.dark-table :deep(.el-table__inner-wrapper::before) {
  display: none;
}

.dark-table :deep(.el-table__cell) {
  border-bottom: 1px solid #2a3440;
  padding: 12px 0;
}

.dark-table :deep(.el-table__header th) {
  background: #141b22 !important;
  color: #8b9aab;
  font-weight: 500;
  padding: 12px 0;
}

.dark-table :deep(.el-table__body tr:hover > td) {
  background: rgba(255, 255, 255, 0.04) !important;
}

.dark-table :deep(.el-table__fixed-right) {
  background: #141b22;
  box-shadow: -6px 0 8px -6px rgba(0, 0, 0, 0.3);
}

.dark-table :deep(.el-table__fixed-right::before) {
  display: none;
}

.dark-table :deep(.el-table__fixed-right .el-table__cell) {
  background: #141b22;
}

.dark-table :deep(.el-scrollbar__bar) {
  z-index: 5;
}

.dark-table :deep(.el-scrollbar__thumb) {
  background: #2a3440;
  opacity: 0.6;
}

.dark-table :deep(.el-scrollbar__thumb:hover) {
  background: #3a4655;
  opacity: 1;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-avatar {
  background: #1a222b;
  border: 1px solid #2a3440;
  flex-shrink: 0;
}

.user-avatar :deep(.el-icon) {
  color: #4a5a6a;
}

.user-info {
  min-width: 0;
}

.user-name {
  font-size: 14px;
  color: #e8edf2;
  font-weight: 500;
  line-height: 1.3;
}

.user-sub {
  font-size: 12px;
  color: #8b9aab;
  margin-top: 2px;
}

/* ==================== 状态文字（无底色） ==================== */
.status-text {
  font-size: 13px;
  font-weight: 500;
  display: inline-block;
  line-height: 1.4;
  padding: 0;
  background: transparent;
  border: none;
}

.status-text.success { color: #52c41a; }
.status-text.warning { color: #faad14; }
.status-text.danger  { color: #f5222d; }
.status-text.info    { color: #8b9aab; }
.status-text.primary { color: #6b8cff; }

.empty-block {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 40px 0;
  color: #4a5a6a;
  font-size: 14px;
}

.empty-block p {
  margin: 0;
}

/* ==================== 滚动底部状态 ==================== */
.scroll-footer {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 16px 0;
  color: #8b9aab;
  font-size: 13px;
  background: #141b22;
  user-select: none;
  border-top: 1px solid #2a3440;
}

.footer-icon {
  animation: rotating 1.4s linear infinite;
  color: #ff9a76;
}

.footer-text {
  line-height: 1;
}

/* ==================== 详情抽屉 ==================== */
.dark-drawer :deep(.el-drawer) {
  background: #0e1217;
  border-left: 1px solid #2a3440;
}

.dark-drawer :deep(.el-drawer__header) {
  color: #e8edf2;
  border-bottom: 1px solid #2a3440;
  padding: 16px 20px;
  margin-bottom: 0;
  background: #0e1217;
}

.dark-drawer :deep(.el-drawer__body) {
  background: #0e1217;
  padding: 20px;
}

.dark-drawer :deep(.el-drawer__close-btn) {
  color: #8b9aab;
}

.dark-drawer :deep(.el-drawer__close-btn:hover) {
  color: #ff9a76;
}

.detail-wrap {
  min-height: 200px;
}

.detail-hero {
  display: flex;
  align-items: center;
  gap: 16px;
  padding-bottom: 20px;
  border-bottom: 1px solid #2a3440;
  margin-bottom: 20px;
}

.detail-cover {
  background: #141b22;
  border: 1px solid #2a3440;
  flex-shrink: 0;
}

.detail-cover :deep(.el-icon) {
  color: #4a5a6a;
}

.detail-hero-info {
  min-width: 0;
}

.detail-name {
  font-size: 20px;
  font-weight: 600;
  color: #e8edf2;
  margin: 0 0 8px;
}

.detail-tags {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.detail-tags .dot {
  color: #4a5a6a;
}

.detail-section {
  margin-bottom: 24px;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #ff9a76;
  margin-bottom: 12px;
  padding-left: 8px;
  border-left: 3px solid #ff9a76;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px 24px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: #8b9aab;
}

.info-value {
  font-size: 14px;
  color: #e8edf2;
}

/* ==================== 详情底部操作按钮 ==================== */
.detail-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid #2a3440;
}

.detail-actions .el-button--danger {
  background: #141b22;
  border-color: #f5222d;
  color: #f5222d;
}

.detail-actions .el-button--danger:hover {
  background: rgba(245, 34, 45, 0.1);
}

.detail-actions .el-button--primary {
  background: linear-gradient(135deg, #ff9a76, #ff7e5f);
  border: none;
}

.detail-actions .el-button--primary:hover {
  background: linear-gradient(135deg, #ff8f68, #ff6b4a);
}

/* ==================== 响应式 ==================== */
@media (max-width: 1200px) {
  .filter-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .page-title {
    font-size: 18px;
  }

  .page-header-right {
    display: none;
  }

  .filter-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .skeleton-header,
  .skeleton-row {
    gap: 8px;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .filter-grid {
    grid-template-columns: 1fr;
  }
}
</style>

<!-- ==================== 非 scoped：el-drawer / el-message-box 全局暗色 ==================== -->
<style>
.dark-drawer .el-drawer {
  background-color: #0e1217 !important;
  border-left: 1px solid #2a3440;
  color: #e8edf2;
}

.dark-drawer .el-drawer__header {
  background-color: #0e1217 !important;
  color: #e8edf2;
  border-bottom: 1px solid #2a3440;
  padding: 16px 20px;
  margin-bottom: 0;
}

.dark-drawer .el-drawer__title {
  color: #e8edf2;
  font-size: 16px;
  font-weight: 600;
}

.dark-drawer .el-drawer__close-btn {
  color: #8b9aab;
}

.dark-drawer .el-drawer__close-btn:hover {
  color: #ff9a76;
}

.dark-drawer .el-drawer__body {
  background-color: #0e1217 !important;
  color: #e8edf2;
  padding: 20px;
}

.dark-drawer .el-drawer__body,
.dark-drawer .el-drawer__body * {
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.dark-drawer .el-drawer__body::-webkit-scrollbar,
.dark-drawer .el-drawer__body *::-webkit-scrollbar {
  width: 0 !important;
  height: 0 !important;
  display: none !important;
}

.dark-drawer .el-drawer__body .el-scrollbar__bar,
.dark-drawer .el-drawer .el-scrollbar__bar {
  display: none !important;
}

.dark-drawer .el-empty {
  background: transparent;
}

.dark-drawer .detail-wrap {
  background: transparent;
}

.dark-drawer .detail-hero {
  border-bottom: 1px solid #2a3440;
}

.dark-drawer .detail-cover {
  background-color: #141b22 !important;
  border: 1px solid #2a3440;
}

.dark-drawer .detail-cover .el-icon {
  color: #4a5a6a;
}

.dark-drawer .detail-name {
  color: #e8edf2;
}

.dark-drawer .section-title {
  color: #ff9a76;
  border-left: 3px solid #ff9a76;
}

.dark-drawer .info-label {
  color: #8b9aab;
}

.dark-drawer .info-value {
  color: #e8edf2;
}

/* ==================== MessageBox 暗色主题 ==================== */
.dark-message-box {
  background-color: #141b22 !important;
  border: 1px solid #2a3440 !important;
  border-radius: 14px !important;
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.5) !important;
  padding: 20px 22px !important;
}

.dark-message-box .el-message-box__header {
  padding: 0 0 12px 0 !important;
}

.dark-message-box .el-message-box__title {
  color: #e8edf2 !important;
  font-size: 16px !important;
  font-weight: 600 !important;
}

.dark-message-box .el-message-box__content {
  padding: 4px 0 20px 0 !important;
  color: #e8edf2 !important;
}

.dark-message-box .el-message-box__message {
  color: #e8edf2 !important;
  font-size: 14px !important;
  line-height: 1.6 !important;
}

.dark-message-box .el-message-box__message p {
  margin: 0;
  color: #e8edf2 !important;
}

.dark-message-box .el-message-box__status.el-icon {
  color: #faad14 !important;
}

.dark-message-box .el-message-box__headerbtn {
  top: 16px !important;
  right: 16px !important;
}

.dark-message-box .el-message-box__close {
  color: #8b9aab !important;
}

.dark-message-box .el-message-box__headerbtn:hover .el-message-box__close {
  color: #ff9a76 !important;
}

.dark-message-box .el-message-box__btns {
  padding-top: 4px !important;
}

.dark-message-box .el-message-box__btns .el-button--default {
  background: #1a222b !important;
  border-color: #2a3440 !important;
  color: #8b9aab !important;
  height: 34px;
  padding: 0 18px;
  border-radius: 8px;
}

.dark-message-box .el-message-box__btns .el-button--default:hover {
  background: #222b36 !important;
  border-color: #3a4655 !important;
  color: #e8edf2 !important;
}

.dark-message-box .el-message-box__btns .el-button--primary {
  background: linear-gradient(135deg, #ff9a76, #ff7e5f) !important;
  border: none !important;
  color: #ffffff !important;
  height: 34px;
  padding: 0 18px;
  border-radius: 8px;
}

.dark-message-box .el-message-box__btns .el-button--primary:hover {
  background: linear-gradient(135deg, #ff8f68, #ff6b4a) !important;
}

.dark-message-box .el-message-box__btns .el-button--danger {
  background: linear-gradient(135deg, #ff7875, #f5222d) !important;
  border: none !important;
  color: #ffffff !important;
  height: 34px;
  padding: 0 18px;
  border-radius: 8px;
}

.dark-message-box .el-message-box__btns .el-button--danger:hover {
  background: linear-gradient(135deg, #ff6b68, #e8110a) !important;
}

.dark-message-box .el-message-box__input {
  padding-top: 8px;
}

.dark-message-box .el-input__wrapper,
.dark-message-box .el-textarea__inner {
  background-color: #1a222b !important;
  box-shadow: 0 0 0 1px #2a3440 inset !important;
  border-radius: 8px;
}

.dark-message-box .el-input__wrapper.is-focus,
.dark-message-box .el-textarea__inner:focus {
  box-shadow: 0 0 0 1px #ff9a76 inset !important;
}

.dark-message-box .el-input__inner,
.dark-message-box .el-textarea__inner {
  color: #e8edf2 !important;
  background: transparent !important;
}

.dark-message-box .el-input__inner::placeholder,
.dark-message-box .el-textarea__inner::placeholder {
  color: #4a5a6a !important;
}

.el-overlay.is-message-box {
  background-color: rgba(0, 0, 0, 0.6) !important;
}
</style>