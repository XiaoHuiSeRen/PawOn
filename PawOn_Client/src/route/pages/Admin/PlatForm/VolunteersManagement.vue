<template>
  <!-- 页面标题 -->
  <div class="page-header">
    <div class="page-header-left">
      <h1 class="page-title">志愿者管理</h1>
      <p class="page-desc">管理平台志愿者信息 · 审核申请 · 查看服务记录</p>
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
    <el-col :xs="12" :sm="6" :md="6" v-for="item in statItems" :key="item.key">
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
          <label class="filter-label">姓名 / 手机号</label>
          <el-input
              v-model="filters.keyword"
              placeholder="搜索姓名或手机号"
              clearable
              :prefix-icon="Search"
              @input="handleSearchDebounced"
          />
        </div>

        <div class="filter-item">
          <label class="filter-label">服务方向</label>
          <el-select
              v-model="filters.role"
              placeholder="全部方向"
              clearable
              style="width: 100%"
              @change="handleSearch"
          >
            <el-option
                v-for="opt in ROLE_OPTIONS"
                :key="opt"
                :label="opt"
                :value="opt"
            />
          </el-select>
        </div>

        <div class="filter-item">
          <label class="filter-label">账户状态</label>
          <el-select
              v-model="filters.volunteerStatus"
              placeholder="全部状态"
              clearable
              style="width: 100%"
              @change="handleSearch"
          >
            <el-option label="正常" value="active" />
            <el-option label="禁用" value="disabled" />
          </el-select>
        </div>

        <div class="filter-item">
          <label class="filter-label">加入时间</label>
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
          志愿者列表
          <span class="table-count" v-if="!initialLoading">已加载 {{ list.length }} 条</span>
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
            <el-skeleton-item variant="text" style="width: 14%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 10%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 10%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 14%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 8%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 10%; height: 16px" />
          </div>
          <div class="skeleton-row" v-for="i in 8" :key="i">
            <div class="skeleton-cell-user">
              <el-skeleton-item variant="image" style="width: 40px; height: 40px; border-radius: 50%" />
              <div class="skeleton-cell-text">
                <el-skeleton-item variant="text" style="width: 100px" />
                <el-skeleton-item variant="text" style="width: 80px" />
              </div>
            </div>
            <el-skeleton-item variant="text" style="width: 10%" />
            <el-skeleton-item variant="text" style="width: 10%" />
            <el-skeleton-item variant="text" style="width: 14%" />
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
            :data="list"
            style="width: 100%"
            class="dark-table"
            height="640"
            @row-click="handleRowClick"
        >
          <el-table-column label="志愿者" min-width="220">
            <template #default="{ row }">
              <div class="user-cell">
                <el-avatar :size="40" class="user-avatar">
                  <el-icon><UserFilled /></el-icon>
                </el-avatar>
                <div class="user-info">
                  <div class="user-name">{{ row.name || '-' }}</div>
                  <div class="user-sub">{{ row.phone || '-' }}</div>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="age" label="年龄" width="80" align="center">
            <template #default="{ row }">
              <span class="mono-text">{{ row.age ?? '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="city" label="所在城市" width="120" align="center">
            <template #default="{ row }">
              <span class="mono-text">{{ row.city || '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="occupation" label="职业" width="120" align="center">
            <template #default="{ row }">
              <span class="mono-text">{{ row.occupation || '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="roles" label="服务方向" min-width="220">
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

          <el-table-column prop="volunteerStatus" label="账户状态" width="110" align="center">
            <template #default="{ row }">
              <span
                  class="status-text"
                  :class="accountStatusMap[row.volunteerStatus ?? '']?.type ?? 'info'"
              >
                {{ accountStatusMap[row.volunteerStatus ?? '']?.text ?? (row.volunteerStatus || '-') }}
              </span>
            </template>
          </el-table-column>

          <el-table-column prop="createdAt" label="加入时间" min-width="170">
            <template #default="{ row }">
              {{ formatDateTime(row.createdAt) }}
            </template>
          </el-table-column>

          <el-table-column label="操作" width="200" align="center" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click.stop="openDetail(row)">
                详情
              </el-button>
              <el-button
                  link
                  :type="row.volunteerStatus === 'active' ? 'danger' : 'success'"
                  size="small"
                  @click.stop="handleToggleStatus(row)"
              >
                {{ row.volunteerStatus === 'active' ? '禁用' : '启用' }}
              </el-button>
            </template>
          </el-table-column>

          <template #empty>
            <div class="empty-block">
              <el-icon :size="48" color="#4a5a6a"><UserFilled /></el-icon>
              <p>暂无志愿者数据</p>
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
      title="志愿者详情"
      size="620px"
      :close-on-click-modal="true"
      class="dark-drawer"
  >
    <div v-if="detailData" v-loading="detailLoading" class="detail-wrap">
      <div class="detail-hero">
        <el-avatar :size="80" class="detail-cover">
          <el-icon :size="36"><UserFilled /></el-icon>
        </el-avatar>
        <div class="detail-hero-info">
          <h2 class="detail-name">{{ detailData.name || '-' }}</h2>
          <div class="detail-tags">
            <span
                class="status-text"
                :class="accountStatusMap[detailData.accountStatus ?? '']?.type ?? 'info'"
            >
              {{ accountStatusMap[detailData.accountStatus ?? '']?.text ?? (detailData.accountStatus || '-') }}
            </span>
          </div>
        </div>
      </div>

      <div class="detail-section">
        <div class="section-title">基本信息</div>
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
            <span class="info-label">加入时间</span>
            <span class="info-value">{{ formatDateTime(detailData.createdAt) }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">更新时间</span>
            <span class="info-value">{{ formatDateTime(detailData.updatedAt) }}</span>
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
        <div class="info-block">
          <p class="info-text">{{ detailData.availableTime || '未填写' }}</p>
        </div>
      </div>

      <div class="detail-section">
        <div class="section-title">个人介绍</div>
        <div class="info-block">
          <p class="info-text">{{ detailData.intro || '未填写' }}</p>
        </div>
      </div>

      <div v-if="detailData.reviewRemark" class="detail-section">
        <div class="section-title">审核备注</div>
        <div class="info-block">
          <p class="info-text">{{ detailData.reviewRemark }}</p>
        </div>
      </div>
    </div>
  </el-drawer>
</template>

<script lang="ts" setup>
import { onMounted, onBeforeUnmount, reactive, ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search,
  Refresh,
  RefreshLeft,
  InfoFilled,
  Loading,
  UserFilled
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import {
  getVolunteerManagementCardData,
  getVolunteerList,
  getVolunteerDetail,
  updateVolunteerStatus
} from '@/api/PlatFormAdmin.ts'
import type {
  Volunteer,
  VolunteerManagementCardDto,
  VolunteerFilterVo,
  ReviewResultDto
} from '@/types/PlatFormAdmin.ts'

defineOptions({ name: 'PlatformVolunteers' })

// ==================== 服务方向选项 ====================
const ROLE_OPTIONS = [
  '日常照料',
  '宣传推广',
  '活动策划',
  '拍摄记录',
  '运输接送',
  '技术支持',
  '物资募集',
  '领养回访'
] as const

// ==================== 账户状态映射 ====================
const accountStatusMap: Record<string, { text: string; type: 'success' | 'warning' | 'danger' | 'info' }> = {
  active: { text: '正常', type: 'success' },
  disabled: { text: '禁用', type: 'danger' }
}

// ==================== 工具函数 ====================
function formatDateTime(v?: string | null) {
  if (!v) return '-'
  const d = dayjs(v)
  return d.isValid() ? d.format('YYYY:MM:DD HH:mm:ss') : v
}

/** 逗号分隔字符串 → 数组 */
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
  { key: 'total', label: '总人数', value: 0, unit: '人', color: '#e8edf2' },
  { key: 'active', label: '正常', value: 0, unit: '人', color: '#52c41a' },
  { key: 'disable', label: '禁用', value: 0, unit: '人', color: '#faad14' },
  { key: 'hours', label: '总服务时长', value: 0, unit: 'h', color: '#6b8cff' }
])

async function loadStats() {
  statsLoading.value = true
  try {
    const data: VolunteerManagementCardDto = await getVolunteerManagementCardData()
    statItems[0]!.value = data?.totalVolunteersCount ?? 0
    statItems[1]!.value = data?.totalActiveCount ?? 0
    statItems[2]!.value = data?.totalDisableCount ?? 0
    statItems[3]!.value = data?.totalServiceHours ?? 0
  } catch (e: any) {
    ElMessage.error(e?.message || '获取统计数据失败')
  } finally {
    statsLoading.value = false
  }
}

// ==================== 筛选 ====================
const filters = reactive({
  keyword: '',
  role: '',
  volunteerStatus: '',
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
  filters.keyword = ''
  filters.role = ''
  filters.volunteerStatus = ''
  filters.dateRange = []
  refreshList()
}

// ==================== 无限滚动列表 ====================
const initialLoading = ref(false)
const loadingMore = ref(false)
const noMore = ref(false)
const list = ref<Volunteer[]>([])
const total = ref(0)

const pagination = reactive({
  pageNum: 1,
  pageSize: 10
})

const MIN_LOADING_TIME = 300

const infiniteScrollDisabled = computed(
    () => initialLoading.value || loadingMore.value || noMore.value
)

function buildParams(): VolunteerFilterVo {
  const [startDate, endDate] = filters.dateRange ?? []
  return {
    name: filters.keyword || undefined,
    role: filters.role || undefined,
    volunteerStatus: filters.volunteerStatus || undefined,
    startTime: startDate ? `${startDate} 00:00:00` : undefined,
    endTime: endDate ? `${endDate} 23:59:59` : undefined,
    pageNum: pagination.pageNum,
    pageSize: pagination.pageSize
  } as VolunteerFilterVo
}

function parseListResponse(res: any): { records: Volunteer[]; total: number } {
  if (Array.isArray(res)) {
    return { records: res, total: res.length }
  }
  const records = res?.records ?? res?.list ?? res?.data ?? []
  const total = res?.total ?? records.length
  return { records, total }
}

/** 首次加载 / 刷新：重置分页并清空列表 */
async function refreshList() {
  pagination.pageNum = 1
  noMore.value = false
  list.value = []
  initialLoading.value = true
  const startTime = Date.now()

  try {
    const res = await getVolunteerList(buildParams())
    const { records, total: t } = parseListResponse(res)
    list.value = records
    total.value = t
    if (records.length === 0 || records.length < pagination.pageSize) {
      noMore.value = true
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '获取志愿者列表失败')
  } finally {
    const elapsed = Date.now() - startTime
    if (elapsed < MIN_LOADING_TIME) {
      await new Promise((r) => setTimeout(r, MIN_LOADING_TIME - elapsed))
    }
    initialLoading.value = false
  }
}

/** 滚动到底部 → 加载下一页 */
async function loadMore() {
  if (loadingMore.value || noMore.value || initialLoading.value) return

  loadingMore.value = true
  pagination.pageNum += 1

  try {
    const res = await getVolunteerList(buildParams())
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

// ==================== 行点击 ====================
function handleRowClick(row: Volunteer) {
  openDetail(row)
}

// ==================== 详情 ====================
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailData = ref<Volunteer | null>(null)

async function openDetail(row: Volunteer) {
  detailVisible.value = true
  detailLoading.value = true
  detailData.value = { ...row }

  try {
    const data = await getVolunteerDetail(row.id)
    detailData.value = data
  } catch (e: any) {
    ElMessage.error(e?.message || '获取志愿者详情失败')
  } finally {
    detailLoading.value = false
  }
}

// ==================== 切换状态（启用 / 禁用） ====================
async function handleToggleStatus(row: Volunteer) {
  const isActive = row.volunteerStatus === 'active'
  const actionText = isActive ? '禁用' : '启用'
  const targetStatus = isActive ? 'disabled' : 'active'

  try {
    await ElMessageBox.confirm(
        `确定要${actionText}志愿者「${row.name || ''}」吗？`,
        `${actionText}确认`,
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

  try {
    const payload: ReviewResultDto = {
      id: row.id,
      status: targetStatus
    }
    await updateVolunteerStatus(payload)

    ElMessage.success(`${actionText}成功`)

    // 本地同步状态，避免整页刷新
    const idx = list.value.findIndex((v) => v.id === row.id)
    if (idx !== -1) {
      list.value[idx]!.volunteerStatus = targetStatus
    }

    // 刷新统计
    loadStats()
  } catch (e: any) {
    ElMessage.error(e?.message || `${actionText}失败`)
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
  font-size: 22px; font-weight: 700; color: #e8edf2;
  margin: 0 0 6px; letter-spacing: 0.5px;
}
.page-desc { font-size: 14px; color: #8b9aab; margin: 0; }
.page-header-right { flex-shrink: 0; }
.page-header-right :deep(.el-tag) {
  display: flex; align-items: center; gap: 4px;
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
  font-size: 22px; font-weight: 700; line-height: 1.2;
  display: flex; align-items: baseline; gap: 4px;
}
.mini-stat-unit { font-size: 12px; font-weight: 400; color: #8b9aab; }
.mini-stat-value .is-loading { animation: rotating 1.4s linear infinite; color: #8b9aab; }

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
.filter-label { font-size: 12px; color: #8b9aab; font-weight: 400; padding-left: 2px; }
.filter-footer { display: flex; justify-content: flex-end; gap: 12px; }

.filter-footer :deep(.el-button) {
  height: 32px; background: #1a222b; border-color: #2a3440; color: #8b9aab;
}
.filter-footer :deep(.el-button:hover) {
  background: #222b36; border-color: #3a4655; color: #ff9a76;
}

.filter-card :deep(.el-input__wrapper),
.filter-card :deep(.el-select__wrapper),
.filter-card :deep(.el-date-editor) {
  background: #1a222b;
  box-shadow: 0 0 0 1px #2a3440 inset;
  border-radius: 8px;
}
.filter-card :deep(.el-input__wrapper:hover),
.filter-card :deep(.el-select__wrapper:hover) {
  box-shadow: 0 0 0 1px #3a4655 inset;
}
.filter-card :deep(.el-input__wrapper.is-focus),
.filter-card :deep(.el-select__wrapper.is-focused) {
  box-shadow: 0 0 0 1px #ff9a76 inset;
}
.filter-card :deep(.el-input__inner),
.filter-card :deep(.el-select__selected-item),
.filter-card :deep(.el-range-input) { color: #e8edf2; }
.filter-card :deep(.el-input__inner::placeholder),
.filter-card :deep(.el-range-input::placeholder) { color: #4a5a6a; }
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
  display: flex; align-items: center; justify-content: space-between;
}
.table-title {
  font-size: 15px; font-weight: 600; color: #e8edf2;
  display: flex; align-items: baseline; gap: 8px;
}
.table-count { font-size: 12px; font-weight: 400; color: #8b9aab; }
.table-actions :deep(.el-button) {
  background: #1a222b; border-color: #2a3440; color: #8b9aab;
}
.table-actions :deep(.el-button:hover) {
  background: #222b36; border-color: #3a4655; color: #ff9a76;
}
.table-actions :deep(.el-button.is-disabled) { opacity: 0.5; }

.table-wrap { position: relative; }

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
.skeleton-row:last-child { border-bottom: none; }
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
.dark-table :deep(.el-table__inner-wrapper::before) { display: none; }
.dark-table :deep(.el-table__cell) { border-bottom: 1px solid #2a3440; padding: 12px 0; }
.dark-table :deep(.el-table__header th) {
  background: #141b22 !important;
  color: #8b9aab; font-weight: 500; padding: 12px 0;
}
.dark-table :deep(.el-table__body tr:hover > td) {
  background: rgba(255, 255, 255, 0.04) !important;
}
.dark-table :deep(.el-table__fixed-right) {
  background: #141b22;
  box-shadow: -6px 0 8px -6px rgba(0, 0, 0, 0.3);
}
.dark-table :deep(.el-table__fixed-right::before) { display: none; }
.dark-table :deep(.el-table__fixed-right .el-table__cell) { background: #141b22; }

.dark-table :deep(.el-scrollbar__bar) { z-index: 5; }
.dark-table :deep(.el-scrollbar__thumb) {
  background: #2a3440;
  opacity: 0.6;
}
.dark-table :deep(.el-scrollbar__thumb:hover) {
  background: #3a4655;
  opacity: 1;
}

/* 志愿者单元格 */
.user-cell { display: flex; align-items: center; gap: 12px; }
.user-avatar {
  background: #1a222b;
  border: 1px solid #2a3440;
  flex-shrink: 0;
}
.user-avatar :deep(.el-icon) { color: #4a5a6a; }
.user-info { min-width: 0; }
.user-name {
  font-size: 14px; color: #e8edf2; font-weight: 500; line-height: 1.3;
  display: flex; align-items: center; gap: 8px;
}
.user-sub { font-size: 12px; color: #8b9aab; margin-top: 2px; }

.mono-text {
  font-family: 'SF Mono', 'Monaco', 'Menlo', monospace;
  font-size: 13px; color: #e8edf2;
}

.skill-tag {
  margin-right: 4px; margin-bottom: 2px;
  background: rgba(255, 154, 118, 0.12);
  border-color: rgba(255, 154, 118, 0.35);
  color: #ff9a76;
}
.skill-tag-lg {
  margin-right: 6px; margin-bottom: 6px;
  background: rgba(255, 154, 118, 0.12);
  border-color: rgba(255, 154, 118, 0.35);
  color: #ff9a76;
}
.skill-tags-block { display: flex; flex-wrap: wrap; gap: 6px; }

/* 状态文字 */
.status-text {
  font-size: 13px; font-weight: 500;
  display: inline-block; line-height: 1.4;
  padding: 0; background: transparent; border: none;
}
.status-text.success { color: #52c41a; }
.status-text.warning { color: #faad14; }
.status-text.danger  { color: #f5222d; }
.status-text.info    { color: #8b9aab; }
.status-text.primary { color: #6b8cff; }

/* 空状态 */
.empty-block {
  display: flex; flex-direction: column;
  align-items: center; gap: 8px;
  padding: 40px 0; color: #4a5a6a; font-size: 14px;
}
.empty-block p { margin: 0; }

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
.footer-text { line-height: 1; }

/* ==================== 详情抽屉 ==================== */
.detail-wrap { min-height: 200px; }
.detail-hero {
  display: flex; align-items: center; gap: 16px;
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
  font-size: 20px; font-weight: 600; color: #e8edf2; margin: 0 0 8px;
  display: flex; align-items: center; gap: 10px;
}
.detail-tags {
  display: flex; align-items: center; gap: 8px;
  font-size: 13px; flex-wrap: wrap;
}
.detail-tags .dot { color: #4a5a6a; }

.detail-section { margin-bottom: 24px; }
.section-title {
  font-size: 14px; font-weight: 600; color: #ff9a76;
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
.info-block {
  margin-top: 12px;
  display: flex; flex-direction: column; gap: 6px;
}
.info-text {
  font-size: 13px; color: #e8edf2; line-height: 1.7;
  margin: 0; padding: 10px 12px;
  background: #141b22;
  border-radius: 8px;
  border: 1px solid #2a3440;
  white-space: pre-wrap;
  word-break: break-word;
}

/* ==================== 响应式 ==================== */
@media (max-width: 1200px) {
  .filter-grid { grid-template-columns: repeat(3, minmax(0, 1fr)); }
}
@media (max-width: 768px) {
  .page-title { font-size: 18px; }
  .page-header-right { display: none; }
  .filter-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .info-grid { grid-template-columns: 1fr; }
}
@media (max-width: 480px) {
  .filter-grid { grid-template-columns: 1fr; }
}
</style>

<!-- ==================== 非 scoped：全局暗色抽屉 + MessageBox ==================== -->
<style>
/* 抽屉暗色 */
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
  color: #e8edf2; font-size: 16px; font-weight: 600;
}
.dark-drawer .el-drawer__close-btn { color: #8b9aab; }
.dark-drawer .el-drawer__close-btn:hover { color: #ff9a76; }
.dark-drawer .el-drawer__body {
  background-color: #0e1217 !important;
  color: #e8edf2;
  padding: 20px;
}
.dark-drawer .el-drawer__footer {
  background-color: #0e1217 !important;
  border-top: 1px solid #2a3440;
  padding: 14px 20px;
}

.dark-drawer .el-drawer__body,
.dark-drawer .el-drawer__body * {
  scrollbar-width: none;
  -ms-overflow-style: none;
}
.dark-drawer .el-drawer__body::-webkit-scrollbar,
.dark-drawer .el-drawer__body *::-webkit-scrollbar {
  width: 0 !important; height: 0 !important; display: none !important;
}
.dark-drawer .el-drawer__body .el-scrollbar__bar,
.dark-drawer .el-drawer .el-scrollbar__bar { display: none !important; }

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
.dark-drawer .info-text {
  background-color: #141b22 !important;
  border: 1px solid #2a3440;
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
.dark-message-box .el-message-box__close { color: #8b9aab !important; }
.dark-message-box .el-message-box__headerbtn:hover .el-message-box__close {
  color: #ff9a76 !important;
}
.dark-message-box .el-message-box__btns {
  padding-top: 4px !important;
}

/* 取消按钮 */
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

/* 主按钮 */
.dark-message-box .el-message-box__btns .el-button--primary {
  background: linear-gradient(135deg, #ff9a76, #ff7e5f) !important;
  border: none !important;
  color: #fff !important;
  height: 34px;
  padding: 0 18px;
  border-radius: 8px;
}
.dark-message-box .el-message-box__btns .el-button--primary:hover {
  background: linear-gradient(135deg, #ff8f68, #ff6b4a) !important;
}

/* 遮罩加深 */
.el-overlay.is-message-box {
  background-color: rgba(0, 0, 0, 0.6) !important;
}

/* Select / DatePicker 弹层暗色 */
.el-select__popper,
.el-picker__popper {
  --el-bg-color-overlay: #141b22;
  --el-border-color-light: #2a3440;
  --el-text-color-regular: #e8edf2;
  --el-fill-color-light: #1a222b;
  --el-text-color-secondary: #8b9aab;
  background-color: #141b22 !important;
  border-color: #2a3440 !important;
}
.el-select__popper .el-select-dropdown__item,
.el-picker__popper .el-date-table td,
.el-picker__popper .el-date-picker__header-label {
  color: #e8edf2;
}
.el-select__popper .el-select-dropdown__item.is-hovering,
.el-select__popper .el-select-dropdown__item:hover {
  background-color: #1a222b;
}
.el-select__popper .el-select-dropdown__item.is-selected {
  color: #ff9a76; font-weight: 500;
}
</style>