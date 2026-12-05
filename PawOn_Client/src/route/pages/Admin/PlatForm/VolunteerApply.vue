<template>
  <!-- 页面标题 -->
  <div class="page-header">
    <div class="page-header-left">
      <h1 class="page-title">志愿者申请审核</h1>
      <p class="page-desc">审核用户提交的志愿者申请 · 通过后可分配委托任务</p>
    </div>
    <div class="page-header-right">
      <el-tag type="info" effect="plain" size="small">
        <el-icon><InfoFilled /></el-icon>
        数据范围：本站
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
          <label class="filter-label">称呼</label>
          <el-input
              v-model="filters.name"
              placeholder="搜索称呼"
              clearable
              :prefix-icon="Search"
              @input="handleSearchDebounced"
          />
        </div>

        <div class="filter-item">
          <label class="filter-label">手机号</label>
          <el-input
              v-model="filters.phone"
              placeholder="搜索手机号"
              clearable
              :prefix-icon="Search"
              @input="handleSearchDebounced"
          />
        </div>

        <div class="filter-item">
          <label class="filter-label">状态</label>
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
          申请列表
          <span class="table-count" v-if="!initialLoading">已加载 {{ list.length }} / {{ total }} 条</span>
        </span>
        <div class="table-actions">
          <el-button size="small" :icon="Refresh" :disabled="initialLoading" @click="refreshList">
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
            <el-skeleton-item variant="text" style="width: 6%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 14%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 8%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 8%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 8%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 10%; height: 16px" />
          </div>
          <div class="skeleton-row" v-for="i in 8" :key="i">
            <el-skeleton-item variant="text" style="width: 6%" />
            <div class="skeleton-cell-user">
              <el-skeleton-item variant="text" style="width: 120px" />
              <el-skeleton-item variant="text" style="width: 80px" />
            </div>
            <el-skeleton-item variant="text" style="width: 8%" />
            <el-skeleton-item variant="text" style="width: 8%" />
            <el-skeleton-item variant="text" style="width: 8%" />
            <el-skeleton-item variant="text" style="width: 10%" />
          </div>
        </template>
      </el-skeleton>
    </div>

    <!-- 无限滚动列表 -->
    <template v-else>
      <div class="table-wrap">
        <el-table
            v-infinite-scroll="loadMore"
            :infinite-scroll-disabled="infiniteDisabled"
            :infinite-scroll-immediate="false"
            :infinite-scroll-distance="30"
            :data="list"
            style="width: 100%"
            class="dark-table"
            height="640"
            @row-click="openDetail"
        >
          <el-table-column type="index" label="#" width="60" align="center">
            <template #default="{ $index }">
              <span class="index-text">{{ $index + 1 }}</span>
            </template>
          </el-table-column>

          <el-table-column label="申请人" min-width="220">
            <template #default="{ row }">
              <div class="user-cell">
                <el-avatar :size="40" class="user-avatar">
                  <el-icon><UserFilled /></el-icon>
                </el-avatar>
                <div class="user-info">
                  <div class="user-name">{{ row.name || '未命名' }}</div>
                  <div class="user-sub">{{ row.phone || '未填写电话' }}</div>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="age" label="年龄" width="80" align="center">
            <template #default="{ row }">
              <span class="mono-text">{{ row.age ?? '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="city" label="所在城市" min-width="120" align="center">
            <template #default="{ row }">
              <span class="mono-text">{{ row.city || '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="occupation" label="职业" min-width="120" align="center">
            <template #default="{ row }">
              <span class="mono-text">{{ row.occupation || '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="roles" label="服务方向" min-width="180">
            <template #default="{ row }">
              <span v-if="parseList(row.roles).length">
                <el-tag
                    v-for="s in parseList(row.roles)"
                    :key="s"
                    size="small"
                    class="skill-tag"
                >{{ s }}</el-tag>
              </span>
              <span v-else class="status-text info">-</span>
            </template>
          </el-table-column>

          <el-table-column prop="availableTime" label="可服务时间" min-width="180" show-overflow-tooltip>
            <template #default="{ row }">
              <span class="reason-text">{{ row.availableTime || '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="status" label="状态" width="100" align="center">
            <template #default="{ row }">
              <span class="status-text" :class="statusMap[row.status]?.type ?? 'info'">
                {{ statusMap[row.status]?.text ?? row.status }}
              </span>
            </template>
          </el-table-column>

          <el-table-column prop="createdAt" label="申请时间" min-width="170">
            <template #default="{ row }">
              {{ formatDateTime(row.createdAt) }}
            </template>
          </el-table-column>

          <!-- 注意：这里已去掉 fixed="right" -->
          <el-table-column label="操作" width="220" align="center" class-name="op-col">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click.stop="openDetail(row)">
                详情
              </el-button>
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
              <el-icon :size="48" color="#4a5a6a"><UserFilled /></el-icon>
              <p>暂无申请数据</p>
            </div>
          </template>
        </el-table>

        <!-- 底部加载状态 -->
        <div class="scroll-footer" v-if="list.length > 0">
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
          <el-avatar :size="80" class="detail-cover">
            <el-icon :size="36"><UserFilled /></el-icon>
          </el-avatar>
          <div class="detail-hero-info">
            <h2 class="detail-name">{{ detailData.name || '未命名' }}</h2>
            <div class="detail-tags">
              <span class="status-text info">{{ detailData.phone || '-' }}</span>
              <span class="dot">·</span>
              <span class="status-text info">{{ detailData.city || '-' }}</span>
              <span class="dot">·</span>
              <span class="status-text" :class="statusMap[detailData.status]?.type ?? 'info'">
                {{ statusMap[detailData.status]?.text ?? detailData.status }}
              </span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">申请人信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">称呼</span>
              <span class="info-value">{{ detailData.name || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">年龄</span>
              <span class="info-value">{{ detailData.age ?? '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">手机号</span>
              <span class="info-value">{{ detailData.phone || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">微信号</span>
              <span class="info-value">{{ detailData.wechat || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">所在城市</span>
              <span class="info-value">{{ detailData.city || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">职业</span>
              <span class="info-value">{{ detailData.occupation || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">提交时间</span>
              <span class="info-value">{{ formatDateTime(detailData.createdAt) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">申请 ID</span>
              <span class="info-value">{{ detailData.id }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">服务方向</div>
          <div v-if="parseList(detailData.roles).length" class="skill-tags-block">
            <el-tag
                v-for="s in parseList(detailData.roles)"
                :key="s"
                size="default"
                class="skill-tag-lg"
            >{{ s }}</el-tag>
          </div>
          <div v-else class="info-text">未填写服务方向</div>
        </div>

        <div class="detail-section">
          <div class="section-title">可服务时间</div>
          <p class="info-text">{{ detailData.availableTime || '未填写' }}</p>
        </div>

        <div class="detail-section">
          <div class="section-title">个人介绍</div>
          <p class="info-text">{{ detailData.intro || '未填写' }}</p>
        </div>

        <div
            v-if="detailData.status === 'rejected' || detailData.status === 'passed'"
            class="detail-section"
        >
          <div class="section-title">审核备注</div>
          <p
              class="info-text"
              :class="{ 'reject-reason': detailData.status === 'rejected' }"
          >{{ detailData.reviewRemark || '无' }}</p>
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
import {onBeforeUnmount, onMounted, reactive, ref, watch} from 'vue'
import {ElMessage, ElMessageBox} from 'element-plus'
import {InfoFilled, Loading, Refresh, RefreshLeft, Search, UserFilled} from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import {
  approveVolunteerApplication,
  getVolunteerApplicationDetail,
  getVolunteerCardData,
  getVolunteerApplicationList
} from '@/api/PlatFormAdmin.ts'
import type {
  ReviewResultDto,
  VolunteerApplication,
  VolunteerApplicationCardDto,
  VolunteerFilterVo
} from '@/types/PlatFormAdmin.ts'

defineOptions({ name: 'StationVolunteerApply' })

// ==================== 状态映射 ====================
const statusMap: Record<string, { text: string; type: 'success' | 'warning' | 'danger' | 'info' }> = {
  pending: { text: '待审核', type: 'warning' },
  passed: { text: '已通过', type: 'success' },
  rejected: { text: '已拒绝', type: 'danger' },
  canceled: { text: '已取消', type: 'info' }
}

// ==================== 工具函数 ====================
function formatDateTime(v?: string | null) {
  if (!v) return '-'
  const d = dayjs(v)
  return d.isValid() ? d.format('YYYY-MM-DD HH:mm:ss') : v
}

function parseList(v?: string | null): string[] {
  if (!v) return []
  return v
      .split(/[,，]/)
      .map((s) => s.trim())
      .filter(Boolean)
}

// ==================== 统计条 ====================
const statsLoading = ref(false)

const statItems = reactive([
  { key: 'total', label: '总申请数', value: 0, unit: '条', color: '#e8edf2' },
  { key: 'pending', label: '待审核', value: 0, unit: '条', color: '#faad14' },
  { key: 'passed', label: '已通过', value: 0, unit: '条', color: '#52c41a' },
  { key: 'rejected', label: '已拒绝', value: 0, unit: '条', color: '#f5222d' }
])

async function loadStats() {
  statsLoading.value = true
  try {
    const data: VolunteerApplicationCardDto = await getVolunteerCardData()
    statItems[0]!.value = data?.totalApplicationsCount ?? 0
    statItems[1]!.value = data?.pendingApplicationsCount ?? 0
    statItems[2]!.value = data?.passedApplicationsCount ?? 0
    statItems[3]!.value = data?.rejectedApplicationsCount ?? 0
  } catch (e: any) {
    ElMessage.error(e?.message || '获取统计数据失败')
  } finally {
    statsLoading.value = false
  }
}

// ==================== 筛选 ====================
const filters = reactive({
  name: '',
  phone: '',
  status: '',
  dateRange: [] as string[]
})

let searchTimer: ReturnType<typeof setTimeout> | null = null
function handleSearchDebounced() {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => handleSearch(), 400)
}

function handleSearch() {
  refreshList()
}

function handleReset() {
  filters.name = ''
  filters.phone = ''
  filters.status = ''
  filters.dateRange = []
  refreshList()
}

// ==================== 无限滚动列表 ====================
const initialLoading = ref(false)
const loadingMore = ref(false)
const noMore = ref(false)
const list = ref<VolunteerApplication[]>([])
const total = ref(0)

const pagination = reactive({
  pageNum: 1,
  pageSize: 10
})

const MIN_LOADING_TIME = 300

const infiniteDisabled = ref(false)

watch([loadingMore, noMore, initialLoading], () => {
  infiniteDisabled.value = loadingMore.value || noMore.value || initialLoading.value
}, { immediate: true })

function buildParams(): VolunteerFilterVo {
  const [startDate, endDate] = filters.dateRange ?? []

  return {
    name: filters.name || undefined,
    phone: filters.phone || undefined,
    status: filters.status || undefined,
    startTime: startDate ? startDate : undefined,
    endTime: endDate ? endDate : undefined,
    pageNum: pagination.pageNum,
    pageSize: pagination.pageSize
  }
}

function parseListResponse(res: any): { records: VolunteerApplication[]; total: number } {
  if (Array.isArray(res)) {
    return { records: res, total: res.length }
  }
  const records = res?.records ?? res?.list ?? res?.data ?? []
  const total = res?.total ?? records.length
  return { records, total }
}

async function refreshList() {
  pagination.pageNum = 1
  noMore.value = false
  list.value = []
  initialLoading.value = true
  const startTime = Date.now()

  try {
    const res = await getVolunteerApplicationList(buildParams())
    const { records, total: t } = parseListResponse(res)
    list.value = records
    total.value = t
    if (records.length === 0 || records.length < pagination.pageSize) {
      noMore.value = true
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '获取申请列表失败')
  } finally {
    const elapsed = Date.now() - startTime
    if (elapsed < MIN_LOADING_TIME) {
      await new Promise((r) => setTimeout(r, MIN_LOADING_TIME - elapsed))
    }
    initialLoading.value = false
  }
}

async function loadMore() {
  if (loadingMore.value || noMore.value || initialLoading.value) return

  loadingMore.value = true
  pagination.pageNum += 1

  try {
    const res = await getVolunteerApplicationList(buildParams())
    const { records, total: t } = parseListResponse(res)
    list.value = [...list.value, ...records]
    total.value = t
    if (records.length === 0 || records.length < pagination.pageSize) {
      noMore.value = true
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '加载更多失败')
    pagination.pageNum -= 1
  } finally {
    loadingMore.value = false
  }
}

// ==================== 详情 ====================
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailData = ref<VolunteerApplication | null>(null)

async function openDetail(row: VolunteerApplication) {
  detailVisible.value = true
  detailLoading.value = true
  detailData.value = { ...row }

  try {
    detailData.value = await getVolunteerApplicationDetail(row.id)
  } catch (e: any) {
    ElMessage.error(e?.message || '获取申请详情失败')
  } finally {
    detailLoading.value = false
  }
}

// ==================== 审核操作 ====================
const submitting = ref(false)

async function handleApprove(row: Pick<VolunteerApplication, 'id' | 'name'>) {
  try {
    await ElMessageBox.confirm(
        `确定要通过「${row.name || '该申请人'}」的志愿者申请吗？`,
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
    await approveVolunteerApplication(payload)

    ElMessage.success('已通过')

    const listIndex = list.value.findIndex((a) => a.id === row.id)
    if (listIndex !== -1) {
      list.value[listIndex]!.status = 'passed'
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

async function handleReject(row: Pick<VolunteerApplication, 'id' | 'name'>) {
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
    await approveVolunteerApplication(payload)

    ElMessage.success('已拒绝')

    const listIndex = list.value.findIndex((a) => a.id === row.id)
    if (listIndex !== -1) {
      list.value[listIndex]!.status = 'rejected'
    }
    if (detailData.value && detailData.value.id === row.id) {
      detailData.value.status = 'rejected'
      detailData.value.reviewRemark = reason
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
  refreshList()
})

onBeforeUnmount(() => {
  if (searchTimer) clearTimeout(searchTimer)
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

.page-header-left { min-width: 0; }

.page-title {
  font-size: 22px;
  font-weight: 700;
  color: #e8edf2;
  margin: 0 0 6px;
  letter-spacing: 0.5px;
}

.page-desc { font-size: 14px; color: #8b9aab; margin: 0; }

.page-header-right { flex-shrink: 0; }

.page-header-right :deep(.el-tag) {
  display: flex;
  align-items: center;
  gap: 4px;
  background: rgba(107, 140, 255, 0.1);
  border-color: rgba(107, 140, 255, 0.3);
  color: #6b8cff;
}

/* ==================== 统计条 ==================== */
.stat-row { margin-bottom: 20px; }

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

.mini-stat-label { font-size: 12px; color: #8b9aab; margin-bottom: 6px; }

.mini-stat-value {
  font-size: 22px;
  font-weight: 700;
  line-height: 1.2;
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.mini-stat-unit { font-size: 12px; font-weight: 400; color: #8b9aab; }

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

.filter-card :deep(.el-card__body) { background: #141b22; padding: 20px; }

.filter-body { display: flex; flex-direction: column; gap: 16px; }

.filter-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px 20px;
  align-items: end;
}

.filter-item { display: flex; flex-direction: column; gap: 6px; min-width: 0; }

.filter-label {
  font-size: 12px;
  color: #8b9aab;
  font-weight: 400;
  padding-left: 2px;
}

.filter-footer { display: flex; justify-content: flex-end; }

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

.filter-card :deep(.el-range-separator) { color: #8b9aab; }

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

.table-card :deep(.el-card__body) { background: #141b22; padding: 0; }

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

.table-count { font-size: 12px; font-weight: 400; color: #8b9aab; }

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

.table-actions :deep(.el-button.is-disabled) { opacity: 0.5; }

.table-wrap { position: relative; }

/* ==================== 骨架屏 ==================== */
.table-skeleton { padding: 20px 24px; min-height: 620px; }

.table-skeleton :deep(.el-skeleton__item) {
  background: linear-gradient(90deg, #1a222b 25%, #222b36 37%, #1a222b 63%);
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

.skeleton-row:last-child { border-bottom: none; }

.skeleton-cell-user {
  display: flex;
  flex-direction: column;
  gap: 6px;
  width: 22%;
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

.dark-table :deep(.el-table__inner-wrapper::before) { display: none; }

.dark-table :deep(.el-table__cell) {
  border-bottom: 1px solid #2a3440;
  border-right: none !important;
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

/* ==================== 隐藏滚动条 ==================== */
.dark-table :deep(.el-scrollbar__bar) {
  background: transparent !important;
}

.dark-table :deep(.el-scrollbar__bar.is-vertical) {
  display: none !important;
  width: 0 !important;
}

.dark-table :deep(.el-scrollbar__bar.is-horizontal) {
  background: transparent !important;
}

.dark-table :deep(.el-scrollbar__thumb) {
  background: #2a3440 !important;
  opacity: 0 !important;
  transition: opacity 0.2s;
}

.dark-table:hover :deep(.el-scrollbar__thumb) {
  opacity: 0.6 !important;
}

.dark-table:hover :deep(.el-scrollbar__thumb:hover) {
  background: #3a4655 !important;
  opacity: 1 !important;
}

/* 申请人单元格 */
.user-cell { display: flex; align-items: center; gap: 12px; }

.user-avatar {
  background: #1a222b;
  border: 1px solid #2a3440;
  flex-shrink: 0;
}

.user-avatar :deep(.el-icon) { color: #4a5a6a; }

.user-info { min-width: 0; }

.user-name {
  font-size: 14px;
  color: #e8edf2;
  font-weight: 500;
  line-height: 1.3;
}

.user-sub { font-size: 12px; color: #8b9aab; margin-top: 2px; }

.index-text {
  font-family: 'SF Mono', 'Monaco', 'Menlo', monospace;
  font-size: 12px;
  color: #4a5a6a;
}

.mono-text {
  font-family: 'SF Mono', 'Monaco', 'Menlo', monospace;
  font-size: 13px;
  color: #e8edf2;
}

.skill-tag {
  margin-right: 4px;
  margin-bottom: 2px;
  background: rgba(255, 154, 118, 0.12);
  border-color: rgba(255, 154, 118, 0.35);
  color: #ff9a76;
}

.skill-tag-lg {
  margin-right: 6px;
  margin-bottom: 6px;
  background: rgba(255, 154, 118, 0.12);
  border-color: rgba(255, 154, 118, 0.35);
  color: #ff9a76;
}

.skill-tags-block { display: flex; flex-wrap: wrap; gap: 6px; }

.reason-text { font-size: 13px; color: #8b9aab; }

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

.empty-block p { margin: 0; }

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

.footer-text { line-height: 1; }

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

.dark-drawer :deep(.el-drawer__close-btn) { color: #8b9aab; }
.dark-drawer :deep(.el-drawer__close-btn:hover) { color: #ff9a76; }

.detail-wrap { min-height: 200px; }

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

.detail-cover :deep(.el-icon) { color: #4a5a6a; }

.detail-hero-info { min-width: 0; }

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
  flex-wrap: wrap;
}

.detail-tags .dot { color: #4a5a6a; }

.detail-section { margin-bottom: 24px; }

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

.info-item { display: flex; flex-direction: column; gap: 4px; }

.info-label { font-size: 12px; color: #8b9aab; }

.info-value { font-size: 14px; color: #e8edf2; }

.info-text {
  font-size: 13px;
  color: #e8edf2;
  line-height: 1.7;
  margin: 0;
  padding: 10px 12px;
  background: #141b22;
  border-radius: 8px;
  border: 1px solid #2a3440;
  white-space: pre-wrap;
  word-break: break-word;
}

.info-text.reject-reason {
  border-color: rgba(245, 34, 45, 0.3);
  background: rgba(245, 34, 45, 0.05);
  color: #f5222d;
}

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

.detail-actions .el-button--danger:hover { background: rgba(245, 34, 45, 0.1); }

.detail-actions .el-button--primary {
  background: linear-gradient(135deg, #ff9a76, #ff7e5f);
  border: none;
}

.detail-actions .el-button--primary:hover {
  background: linear-gradient(135deg, #ff8f68, #ff6b4a);
}

@media (max-width: 1200px) {
  .filter-grid { grid-template-columns: repeat(3, minmax(0, 1fr)); }
}

@media (max-width: 768px) {
  .page-title { font-size: 18px; }
  .page-header-right { display: none; }
  .filter-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .skeleton-header, .skeleton-row { gap: 8px; }
  .info-grid { grid-template-columns: 1fr; }
}

@media (max-width: 480px) {
  .filter-grid { grid-template-columns: 1fr; }
}
</style>

<!-- ==================== 非 scoped：全局暗色 ==================== -->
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

.dark-drawer .el-drawer__close-btn { color: #8b9aab; }
.dark-drawer .el-drawer__close-btn:hover { color: #ff9a76; }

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
.dark-drawer .el-drawer .el-scrollbar__bar { display: none !important; }

.dark-drawer .el-empty { background: transparent; }

.dark-drawer .detail-wrap { background: transparent; }
.dark-drawer .detail-hero { border-bottom: 1px solid #2a3440; }
.dark-drawer .detail-cover {
  background-color: #141b22 !important;
  border: 1px solid #2a3440;
}
.dark-drawer .detail-cover .el-icon { color: #4a5a6a; }
.dark-drawer .detail-name { color: #e8edf2; }
.dark-drawer .section-title { color: #ff9a76; border-left: 3px solid #ff9a76; }
.dark-drawer .info-label { color: #8b9aab; }
.dark-drawer .info-value { color: #e8edf2; }

/* MessageBox 暗色 */
.dark-message-box {
  background-color: #141b22 !important;
  border: 1px solid #2a3440 !important;
  border-radius: 14px !important;
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.5) !important;
  padding: 20px 22px !important;
}

.dark-message-box .el-message-box__header { padding: 0 0 12px 0 !important; }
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
.dark-message-box .el-message-box__message p { margin: 0; color: #e8edf2 !important; }
.dark-message-box .el-message-box__status.el-icon { color: #faad14 !important; }
.dark-message-box .el-message-box__headerbtn { top: 16px !important; right: 16px !important; }
.dark-message-box .el-message-box__close { color: #8b9aab !important; }
.dark-message-box .el-message-box__headerbtn:hover .el-message-box__close { color: #ff9a76 !important; }
.dark-message-box .el-message-box__btns { padding-top: 4px !important; }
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
.dark-message-box .el-message-box__input { padding-top: 8px; }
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
.dark-message-box .el-textarea__inner::placeholder { color: #4a5a6a !important; }
.el-overlay.is-message-box { background-color: rgba(0, 0, 0, 0.6) !important; }
</style>