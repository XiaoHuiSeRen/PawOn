<template>
  <!-- 页面标题 -->
  <div class="page-header">
    <div class="page-header-left">
      <h1 class="page-title">捐赠记录</h1>
      <p class="page-desc">全平台捐赠记录 · 支持搜索与筛选</p>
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
    <el-col :xs="12" :sm="6" :md="8" v-for="item in statItems" :key="item.key">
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
          <label class="filter-label">捐赠人</label>
          <el-input
              v-model="filters.donor"
              placeholder="请输入捐赠人称呼"
              clearable
              :prefix-icon="Search"
              @input="handleSearchDebounced"
          />
        </div>

        <div class="filter-item">
          <label class="filter-label">救助站名称</label>
          <el-input
              v-model="filters.receiverStation"
              placeholder="请输入救助站名称"
              clearable
              :prefix-icon="Search"
              @input="handleSearchDebounced"
          />
        </div>

        <div class="filter-item">
          <label class="filter-label">支付状态</label>
          <el-select
              v-model="filters.status"
              placeholder="全部状态"
              clearable
              style="width: 100%"
              @change="handleSearch"
          >
            <el-option label="已支付" value="paid" />
            <el-option label="待支付" value="unpaid" />
            <el-option label="支付失败" value="failed" />
            <el-option label="已退款" value="refunded" />
          </el-select>
        </div>

        <div class="filter-item">
          <label class="filter-label">捐赠时间</label>
          <el-date-picker
              v-model="filters.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              style="width: 100%"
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
          捐赠记录
          <span class="table-count" v-if="!initialLoading">已加载 {{ donationList.length }} 条</span>
        </span>
        <div class="table-actions">
          <el-button size="small" :icon="Refresh" :disabled="initialLoading" @click="refreshDonations">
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
            <el-skeleton-item variant="text" style="width: 14%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 18%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 10%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 12%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 10%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 14%; height: 16px" />
          </div>
          <div class="skeleton-row" v-for="i in 8" :key="i">
            <div class="skeleton-cell-user">
              <el-skeleton-item variant="image" style="width: 40px; height: 40px; border-radius: 50%" />
              <div class="skeleton-cell-text">
                <el-skeleton-item variant="text" style="width: 100px" />
                <el-skeleton-item variant="text" style="width: 80px" />
              </div>
            </div>
            <el-skeleton-item variant="text" style="width: 18%" />
            <el-skeleton-item variant="text" style="width: 10%" />
            <el-skeleton-item variant="text" style="width: 12%" />
            <el-skeleton-item variant="text" style="width: 10%" />
            <el-skeleton-item variant="text" style="width: 14%" />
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
            :data="donationList"
            style="width: 100%"
            class="dark-table"
            height="640"
            @row-click="handleRowClick"
        >
          <!-- 捐赠人 -->
          <el-table-column label="捐赠人" min-width="180">
            <template #default="{ row }">
              <div class="user-cell">
                <el-avatar
                    :size="40"
                    class="user-avatar"
                >
                  <el-icon><User /></el-icon>
                </el-avatar>
                <div class="user-info">
                  <div class="user-name">{{ row.donorName || '匿名' }}</div>
                  <div class="user-sub">{{ row.phone || '-' }}</div>
                </div>
              </div>
            </template>
          </el-table-column>

          <!-- 救助站名称 -->
          <el-table-column prop="stationName" label="救助站名称" min-width="200" show-overflow-tooltip>
            <template #default="{ row }">
              {{ row.stationName || '-' }}
            </template>
          </el-table-column>

          <!-- 金额 -->
          <el-table-column prop="amount" label="金额" min-width="120" align="center">
            <template #default="{ row }">
              <span class="donation-amount">¥ {{ formatAmount(row.amount) }}</span>
            </template>
          </el-table-column>

          <!-- 支付状态 -->
          <el-table-column prop="paymentStatus" label="支付状态" min-width="110" align="center">
            <template #default="{ row }">
              <span
                  class="status-text"
                  :class="paymentStatusTagMap[row.paymentStatus]?.type ?? 'info'"
              >
                {{ paymentStatusMap[row.paymentStatus] ?? row.paymentStatus ?? '-' }}
              </span>
            </template>
          </el-table-column>

          <!-- 是否匿名 -->
          <el-table-column label="是否匿名" min-width="100" align="center">
            <template #default="{ row }">
              <span :class="row.anonymous ? 'text-info' : 'text-primary'">
                {{ row.anonymous ? '匿名' : '实名' }}
              </span>
            </template>
          </el-table-column>

          <!-- 捐赠时间 -->
          <el-table-column prop="createdAt" label="捐赠时间" min-width="170">
            <template #default="{ row }">
              {{ formatDateTime(row.createdAt) }}
            </template>
          </el-table-column>

          <!-- 操作 -->
          <el-table-column label="操作" width="120" align="center" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click.stop="handleView(row)">
                详情
              </el-button>
            </template>
          </el-table-column>

          <template #empty>
            <div class="empty-block">
              <el-icon :size="48" color="#4a5a6a"><Money /></el-icon>
              <p>暂无捐赠记录</p>
            </div>
          </template>
        </el-table>

        <!-- 底部加载状态 -->
        <div class="scroll-footer" v-if="donationList.length > 0">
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
      title="捐赠详情"
      size="620px"
      :close-on-click-modal="true"
      class="dark-drawer"
  >
    <div v-loading="detailLoading" class="detail-wrap">
      <template v-if="detailData">
        <div class="detail-hero">
          <div class="detail-cover donation-cover">
            <el-icon :size="36"><Money /></el-icon>
          </div>
          <div class="detail-hero-info">
            <h2 class="detail-name">¥ {{ formatAmount(detailData.amount) }}</h2>
            <div class="detail-tags">
              <span
                  class="status-text"
                  :class="paymentStatusTagMap[detailData.paymentStatus]?.type ?? 'info'"
              >
                {{ paymentStatusMap[detailData.paymentStatus] ?? detailData.paymentStatus }}
              </span>
            </div>
          </div>
        </div>

        <!-- 捐赠信息 -->
        <div class="detail-section">
          <div class="section-title">捐赠信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">救助站名称</span>
              <span class="info-value">{{ detailData.stationName || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">捐赠用途</span>
              <span class="info-value">{{ formatPurpose(detailData.purpose) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">捐赠金额</span>
              <span class="info-value donation-amount">¥ {{ formatAmount(detailData.amount) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">是否匿名</span>
              <span class="info-value">{{ detailData.anonymous ? '是' : '否' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">支付状态</span>
              <span class="info-value">
                <span
                    class="status-text"
                    :class="paymentStatusTagMap[detailData.paymentStatus]?.type ?? 'info'"
                >
                  {{ paymentStatusMap[detailData.paymentStatus] ?? detailData.paymentStatus }}
                </span>
              </span>
            </div>
          </div>
        </div>

        <!-- 捐赠人信息 -->
        <div class="detail-section">
          <div class="section-title">捐赠人信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">称呼</span>
              <span class="info-value">{{ detailData.donorName || '匿名' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">手机号</span>
              <span class="info-value">{{ detailData.phone || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">邮箱</span>
              <span class="info-value">{{ detailData.email || '-' }}</span>
            </div>
          </div>
        </div>

        <!-- 时间信息 -->
        <div class="detail-section">
          <div class="section-title">时间信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">支付时间</span>
              <span class="info-value">{{ formatDateTime(detailData.paidAt) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">创建时间</span>
              <span class="info-value">{{ formatDateTime(detailData.createdAt) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">更新时间</span>
              <span class="info-value">{{ formatDateTime(detailData.updatedAt) }}</span>
            </div>
          </div>
        </div>
      </template>
    </div>
  </el-drawer>
</template>

<script lang="ts" setup>
import {computed, onBeforeUnmount, onMounted, reactive, ref} from 'vue'
import {ElMessage} from 'element-plus'
import dayjs from 'dayjs'
import {InfoFilled, Loading, Money, Refresh, RefreshLeft, Search, User} from '@element-plus/icons-vue'

// ==================== 接口引入 ====================
// 请根据你项目的实际路径调整
import {getDonationCardData, getDonationDetail, getDonationList} from '@/api/PlatFormAdmin.ts'
import type {DonationDataCardDto, DonationFilterVo, DonationOrder, DonationOrderDetail} from '@/types/PlatFormAdmin.ts'

defineOptions({ name: 'PlatformDonations' })

// ==================== 时间格式化 ====================
function formatDateTime(value: string | null | undefined): string {
  if (!value) return '-'
  const d = dayjs(value)
  return d.isValid() ? d.format('YYYY:MM:DD HH:mm:ss') : value
}

// ==================== 金额格式化 ====================
function formatAmount(value: number | null | undefined): string {
  if (value == null) return '0.00'
  return Number(value).toFixed(2)
}

// ==================== 用途格式化 ====================
function formatPurpose(purpose: string | null | undefined): string {
  if (!purpose) return '-'
  if (purpose.toLowerCase() === 'any') {
    return '随意分配'
  }
  return purpose
}

// ==================== 支付状态映射 ====================
const paymentStatusMap: Record<string, string> = {
  paid: '已支付',
  unpaid: '待支付',
  failed: '支付失败',
  refunded: '已退款',
  PAID: '已支付',
  UNPAID: '待支付',
  FAILED: '支付失败',
  REFUNDED: '已退款'
}

const paymentStatusTagMap: Record<string, { type: 'success' | 'warning' | 'danger' | 'info' }> = {
  paid: { type: 'success' },
  unpaid: { type: 'warning' },
  failed: { type: 'danger' },
  refunded: { type: 'info' },
  PAID: { type: 'success' },
  UNPAID: { type: 'warning' },
  FAILED: { type: 'danger' },
  REFUNDED: { type: 'info' }
}

// ==================== 统计条 ====================
const statsLoading = ref(false)

const statItems = reactive([
  { key: 'totalDonationsCount', label: '捐赠总数', value: 0, unit: '笔', color: '#e8edf2' },
  { key: 'totalDonationsAmount', label: '累计金额', value: 0, unit: '元', color: '#52c41a' },
  { key: 'totalDonationsUsersCount', label: '捐赠人数', value: 0, unit: '人', color: '#6b8cff' }
])

async function loadStats() {
  statsLoading.value = true
  try {
    const res: any = await getDonationCardData()
    const data: DonationDataCardDto = res?.data ?? res

    statItems[0]!.value = data?.totalDonationsCount ?? 0
    statItems[1]!.value = data?.totalDonationsAmount ?? 0
    statItems[2]!.value = data?.totalDonationsUsersCount ?? 0
  } catch (e: any) {
    ElMessage.error(e?.message || '获取统计数据失败')
  } finally {
    statsLoading.value = false
  }
}

// ==================== 筛选条件 ====================
const filters = reactive({
  donor: '',
  receiverStation: '',
  status: '',
  dateRange: [] as string[]
})

// ==================== 捐赠列表数据 ====================
const initialLoading = ref(false)
const loadingMore = ref(false)
const noMore = ref(false)

const donationList = ref<DonationOrder[]>([])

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
/**
 * 把日期字符串补齐成 yyyy-MM-dd HH:mm:ss
 * - 已带时间（含 ":"）→ 原样返回
 * - 纯日期 → 开始时间补 00:00:00，结束时间补 23:59:59
 */
function padTime(dateStr: string, endOfDay = false): string {
  if (!dateStr) return ''
  if (dateStr.includes(':')) return dateStr
  return endOfDay ? `${dateStr} 23:59:59` : `${dateStr} 00:00:00`
}

// ==================== 构建查询参数 ====================
function buildQuery(): DonationFilterVo {
  const dateRange = filters.dateRange

  let startTime = ''
  let endTime = ''

  if (dateRange && dateRange.length === 2) {
    startTime = padTime(dateRange[0]!, false)
    endTime = padTime(dateRange[1]!, true)
  }

  return {
    donor: filters.donor || '',
    receiverStation: filters.receiverStation || '',
    status: filters.status || '',
    startTime,
    endTime
  }
}

// ==================== 首次加载 / 刷新 ====================
async function refreshDonations() {
  pagination.pageNum = 1
  noMore.value = false
  donationList.value = []
  initialLoading.value = true
  const startTime = Date.now()

  try {
    const res: any = await getDonationList(buildQuery())
    const list: DonationOrder[] = Array.isArray(res) ? res : (res?.data ?? [])

    donationList.value = list

    if (list.length === 0 || list.length < pagination.pageSize) {
      noMore.value = true
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '获取捐赠列表失败')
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
    const res: any = await getDonationList(buildQuery())
    const list: DonationOrder[] = Array.isArray(res) ? res : (res?.data ?? [])

    donationList.value = [...donationList.value, ...list]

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
  refreshDonations()
}

function handleReset() {
  filters.donor = ''
  filters.receiverStation = ''
  filters.status = ''
  filters.dateRange = []
  refreshDonations()
}

function handleRowClick(row: DonationOrder) {
  handleView(row)
}

// ==================== 详情 ====================
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailData = ref<DonationOrderDetail | null>(null)

async function handleView(row: DonationOrder) {
  detailVisible.value = true
  detailLoading.value = true
  detailData.value = null

  try {
    const res: any = await getDonationDetail(row.id)
    detailData.value = res?.data ?? res
  } catch (e: any) {
    ElMessage.error(e?.message || '获取捐赠详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

// ==================== 生命周期 ====================
onMounted(() => {
  loadStats()
  refreshDonations()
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

.text-info {
  font-size: 13px;
  color: #8b9aab;
}

.text-primary {
  font-size: 13px;
  color: #6b8cff;
}

.donation-amount {
  font-size: 14px;
  font-weight: 600;
  color: #52c41a;
  font-family: 'SF Mono', 'Monaco', 'Menlo', monospace;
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
  width: 72px;
  height: 72px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.detail-cover :deep(.el-icon) {
  color: #4a5a6a;
}

.donation-cover {
  color: #52c41a;
}

.donation-cover :deep(.el-icon) {
  color: #52c41a;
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

.info-block {
  margin-top: 12px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.info-text {
  font-size: 13px;
  color: #e8edf2;
  line-height: 1.7;
  margin: 0;
  padding: 10px 12px;
  background: #141b22;
  border-radius: 8px;
  border: 1px solid #2a3440;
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

<!-- ==================== 非 scoped：el-drawer 全局暗色 ==================== -->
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

.dark-drawer .info-text {
  background-color: #141b22 !important;
  border: 1px solid #2a3440;
  color: #e8edf2;
}
</style>