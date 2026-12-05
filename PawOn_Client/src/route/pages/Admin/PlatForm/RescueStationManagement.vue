<template>
  <!-- 页面标题 -->
  <div class="page-header">
    <div class="page-header-left">
      <h1 class="page-title">救助站管理</h1>
      <p class="page-desc">全平台救助站档案 · 支持搜索与筛选</p>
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
          <label class="filter-label">救助站名称</label>
          <el-input
              v-model="filters.name"
              placeholder="请输入救助站名称"
              clearable
              :prefix-icon="Search"
              @input="handleSearchDebounced"
          />
        </div>

        <div class="filter-item">
          <label class="filter-label">城市</label>
          <el-input
              v-model="filters.city"
              placeholder="请输入城市"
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
            <el-option label="正常运营" value="active" />
            <el-option label="停用" value="disabled" />
          </el-select>
        </div>

        <div class="filter-item">
          <label class="filter-label">加入类型</label>
          <el-select
              v-model="filters.type"
              placeholder="全部类型"
              clearable
              style="width: 100%"
              @change="handleSearch"
          >
            <el-option label="平台创建" value="create" />
            <el-option label="自主入驻" value="join" />
          </el-select>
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
          救助站列表
          <span class="table-count" v-if="!initialLoading">已加载 {{ stationList.length }} 条</span>
        </span>
        <div class="table-actions">
          <el-button size="small" :icon="Refresh" :disabled="initialLoading" @click="refreshStations">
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
            <div class="skeleton-cell-station">
              <el-skeleton-item variant="image" style="width: 40px; height: 40px; border-radius: 8px" />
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
            :data="stationList"
            style="width: 100%"
            class="dark-table"
            height="640"
            @row-click="handleRowClick"
        >
          <el-table-column label="救助站" min-width="220">
            <template #default="{ row }">
              <div class="station-cell">
                <el-avatar
                    :size="40"
                    :src="row.logo"
                    shape="square"
                    class="station-avatar"
                >
                  <el-icon><House /></el-icon>
                </el-avatar>
                <div class="station-info">
                  <div class="station-name">{{ row.name || '未命名' }}</div>
                  <div class="station-sub">{{ row.city || '-' }}</div>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="contactName" label="联系人" min-width="100" align="center">
            <template #default="{ row }">
              {{ row.contactName || '-' }}
            </template>
          </el-table-column>

          <el-table-column prop="phone" label="联系电话" min-width="130" align="center">
            <template #default="{ row }">
              {{ row.phone || '-' }}
            </template>
          </el-table-column>

          <el-table-column prop="animalCount" label="动物数量" min-width="100" align="center">
            <template #default="{ row }">
              <span class="status-text info">{{ row.animalCount ?? 0 }} 只</span>
            </template>
          </el-table-column>

          <el-table-column prop="type" label="加入类型" min-width="110" align="center">
            <template #default="{ row }">
              <span
                  class="status-text"
                  :class="stationTypeTagMap[row.type]?.type ?? 'info'"
              >
                {{ stationTypeMap[row.type] ?? row.type ?? '-' }}
              </span>
            </template>
          </el-table-column>

          <el-table-column prop="status" label="状态" min-width="100" align="center">
            <template #default="{ row }">
              <span
                  class="status-text"
                  :class="stationStatusMap[row.status]?.type ?? 'info'"
              >
                {{ stationStatusMap[row.status]?.text ?? row.status }}
              </span>
            </template>
          </el-table-column>

          <el-table-column prop="joinedAt" label="入驻时间" min-width="170">
            <template #default="{ row }">
              {{ formatDateTime(row.joinedAt) }}
            </template>
          </el-table-column>

          <el-table-column label="操作" width="160" align="center" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click.stop="handleView(row)">
                详情
              </el-button>
              <el-button link type="warning" size="small" @click.stop="handleEdit(row)">
                编辑
              </el-button>
            </template>
          </el-table-column>

          <template #empty>
            <div class="empty-block">
              <el-icon :size="48" color="#4a5a6a"><House /></el-icon>
              <p>暂无救助站数据</p>
            </div>
          </template>
        </el-table>

        <!-- 底部加载状态 -->
        <div class="scroll-footer" v-if="stationList.length > 0">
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
      title="救助站详情"
      size="620px"
      :close-on-click-modal="true"
      class="dark-drawer"
  >
    <div v-loading="detailLoading" class="detail-wrap">
      <template v-if="detailData">
        <div class="detail-hero">
          <el-avatar
              :size="80"
              :src="detailData.logo"
              shape="square"
              class="detail-cover"
          >
            <el-icon :size="36"><House /></el-icon>
          </el-avatar>
          <div class="detail-hero-info">
            <h2 class="detail-name">{{ detailData.name || '未命名' }}</h2>
            <div class="detail-tags">
              <span
                  class="status-text"
                  :class="stationStatusMap[detailData.status]?.type ?? 'info'"
              >
                {{ stationStatusMap[detailData.status]?.text ?? detailData.status }}
              </span>
              <span class="dot">·</span>
              <span class="status-text info">{{ stationTypeMap[detailData.type] ?? detailData.type ?? '-' }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">基本信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">联系人</span>
              <span class="info-value">{{ detailData.contactName || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">联系电话</span>
              <span class="info-value">{{ detailData.phone || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">微信号</span>
              <span class="info-value">{{ detailData.wechat || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">动物数量</span>
              <span class="info-value">{{ detailData.animalCount ?? 0 }} 只</span>
            </div>
            <div class="info-item">
              <span class="info-label">成立年份</span>
              <span class="info-value">{{ detailData.foundYear || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">收容场所</span>
              <span class="info-value">{{ detailData.venueType || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">加入类型</span>
              <span class="info-value">{{ stationTypeMap[detailData.type] ?? detailData.type ?? '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">入驻时间</span>
              <span class="info-value">{{ formatDateTime(detailData.joinedAt) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">创建时间</span>
              <span class="info-value">{{ formatDateTime(detailData.createdAt) }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">负责人信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">负责人</span>
              <span class="info-value">{{ detailData.stationPersonResponsible || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">负责人电话</span>
              <span class="info-value">{{ detailData.stationPersonPhone || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">负责人邮箱</span>
              <span class="info-value">{{ detailData.stationPersonEmail || '-' }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">地址信息</div>
          <div class="info-item">
            <span class="info-label">地址</span>
            <span class="info-value">
              {{ [detailData.city, detailData.address].filter(Boolean).join(' ') || '-' }}
            </span>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">简介</div>
          <div v-if="detailData.intro" class="info-block">
            <p class="info-text">{{ detailData.intro }}</p>
          </div>
          <div v-else class="info-block">
            <p class="info-text">暂无简介</p>
          </div>
        </div>
      </template>
    </div>
  </el-drawer>

  <!-- ==================== 编辑抽屉 ==================== -->
  <el-drawer
      v-model="editVisible"
      title="编辑救助站信息"
      size="720px"
      :close-on-click-modal="false"
      destroy-on-close
      class="dark-drawer"
  >
    <div v-loading="editLoading" class="edit-wrap">
      <el-form
          v-if="editForm"
          ref="editFormRef"
          :model="editForm"
          :rules="editRules"
          label-position="top"
          class="edit-form"
      >
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="救助站名称" prop="name">
              <el-input v-model="editForm.name" placeholder="请输入救助站名称" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="editForm.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="正常运营" value="active" />
                <el-option label="停用" value="disabled" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 负责人下拉（打开抽屉时即加载用户列表） -->
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="负责人" prop="userId">
              <el-select
                  v-model="editForm.userId"
                  placeholder="请选择负责人"
                  clearable
                  filterable
                  :loading="userLoading"
                  style="width: 100%"
              >
                <el-option
                    v-for="user in userOptions"
                    :key="user.id"
                    :label="user.nickname"
                    :value="user.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactName">
              <el-input v-model="editForm.contactName" placeholder="请输入联系人姓名" clearable />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="editForm.phone" placeholder="请输入联系电话" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="微信号" prop="wechat">
              <el-input v-model="editForm.wechat" placeholder="请输入微信号" clearable />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="所在城市" prop="city">
              <el-input v-model="editForm.city" placeholder="请输入城市" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="收容场所" prop="venueType">
              <el-input v-model="editForm.venueType" placeholder="请输入收容场所" clearable />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="详细地址" prop="address">
          <el-input v-model="editForm.address" placeholder="请输入详细地址" clearable />
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="成立年份" prop="foundYear">
              <el-input-number
                  v-model="editForm.foundYear"
                  :min="1900"
                  :max="2100"
                  controls-position="right"
                  style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="现有动物数" prop="animalCount">
              <el-input-number
                  v-model="editForm.animalCount"
                  :min="0"
                  controls-position="right"
                  style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="简介" prop="intro">
          <el-input
              v-model="editForm.intro"
              type="textarea"
              :rows="4"
              placeholder="请输入救助站简介"
          />
        </el-form-item>
      </el-form>
    </div>

    <template #footer>
      <div class="edit-footer">
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="editSubmitting" @click="handleEditSubmit">
          保存
        </el-button>
      </div>
    </template>
  </el-drawer>
</template>

<script lang="ts" setup>
import { ref, reactive, onMounted, onBeforeUnmount, computed } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import type { FormInstance, FormRules } from 'element-plus'
import {
  House,
  Search,
  Refresh,
  RefreshLeft,
  InfoFilled,
  Loading
} from '@element-plus/icons-vue'

// ==================== 接口引入 ====================
// 请根据你项目的实际路径调整
import {
  getStationCardData,
  getStationList,
  getStationDetail,
  updateStationInfo,
  getOptionalUsers
} from '@/api/PlatFormAdmin.ts'
import type {
  StationOverviewCardDto,
  StationFilterVo,
  RescueStationListDto,
  StationDetailDto,
  UserBriefParam
} from '@/types/PlatFormAdmin.ts'

defineOptions({ name: 'PlatformStationManagement' })

// ==================== 时间格式化 ====================
function formatDateTime(value: string | null | undefined): string {
  if (!value) return '-'
  const d = dayjs(value)
  return d.isValid() ? d.format('YYYY:MM:DD HH:mm:ss') : value
}

// ==================== 统计条 ====================
const statsLoading = ref(false)

const statItems = reactive([
  { key: 'stationCount', label: '救助站总数', value: 0, unit: '个', color: '#e8edf2' },
  { key: 'activeCount', label: '正常运营', value: 0, unit: '个', color: '#52c41a' },
  { key: 'disableCount', label: '停用', value: 0, unit: '个', color: '#faad14' },
  { key: 'animalCount', label: '动物总数', value: 0, unit: '只', color: '#6b8cff' }
])

async function loadStats() {
  statsLoading.value = true
  try {
    const data: StationOverviewCardDto = await getStationCardData()

    statItems[0]!.value = data?.stationCount ?? 0
    statItems[1]!.value = data?.activeCount ?? 0
    statItems[2]!.value = data?.disableCount ?? 0
    statItems[3]!.value = data?.animalCount ?? 0
  } catch (e: any) {
    ElMessage.error(e?.message || '获取统计数据失败')
  } finally {
    statsLoading.value = false
  }
}

// ==================== 状态映射 ====================
const stationStatusMap: Record<string, { text: string; type: 'warning' | 'success' | 'danger' | 'info' }> = {
  active: { text: '正常运营', type: 'success' },
  disabled: { text: '停用', type: 'info' },
  ACTIVE: { text: '正常运营', type: 'success' },
  DISABLED: { text: '停用', type: 'info' }
}

const stationTypeMap: Record<string, string> = {
  create: '平台创建',
  join: '自主入驻',
  CREATE: '平台创建',
  JOIN: '自主入驻'
}

const stationTypeTagMap: Record<string, { type: 'primary' | 'success' | 'warning' | 'info' | 'danger' }> = {
  create: { type: 'primary' },
  join: { type: 'success' },
  CREATE: { type: 'primary' },
  JOIN: { type: 'success' }
}

// ==================== 筛选条件 ====================
const filters = reactive({
  name: '',
  city: '',
  status: '',
  type: ''
})

// ==================== 救助站列表数据 ====================
const initialLoading = ref(false)
const loadingMore = ref(false)
const noMore = ref(false)

const stationList = ref<RescueStationListDto[]>([])

const pagination = reactive({
  pageNum: 1,
  pageSize: 10
})

const MIN_LOADING_TIME = 300

// 无限滚动禁用条件：首次加载中 / 加载更多中 / 已无更多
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

// ==================== 构建查询参数（过滤空值） ====================
function buildQuery(pageNum: number): StationFilterVo {
  return {
    name: filters.name || undefined,
    city: filters.city || undefined,
    status: filters.status || undefined,
    type: filters.type || undefined,
    pageNum,
    pageSize: pagination.pageSize
  }
}

// ==================== 首次加载 / 刷新 ====================
async function refreshStations() {
  pagination.pageNum = 1
  noMore.value = false
  stationList.value = []
  initialLoading.value = true
  const startTime = Date.now()

  try {
    const res: RescueStationListDto[] = await getStationList(buildQuery(pagination.pageNum))
    const list = res ?? []

    stationList.value = list

    if (list.length === 0 || list.length < pagination.pageSize) {
      noMore.value = true
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '获取救助站列表失败')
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
    const res: RescueStationListDto[] = await getStationList(buildQuery(pagination.pageNum))
    const list = res ?? []

    stationList.value = [...stationList.value, ...list]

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
  refreshStations()
}

function handleReset() {
  filters.name = ''
  filters.city = ''
  filters.status = ''
  filters.type = ''
  refreshStations()
}

function handleRowClick(row: RescueStationListDto) {
  handleView(row)
}

// ==================== 详情 ====================
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailData = ref<StationDetailDto | null>(null)

async function handleView(row: RescueStationListDto) {
  detailVisible.value = true
  detailLoading.value = true
  detailData.value = null

  try {
    const data: StationDetailDto = await getStationDetail(row.id)
    detailData.value = data
  } catch (e: any) {
    ElMessage.error(e?.message || '获取救助站详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

// ==================== 可选用户下拉 ====================
const userOptions = ref<UserBriefParam[]>([])
const userLoading = ref(false)
const userLoaded = ref(false)

/**
 * 加载可选用户（首次加载后缓存，避免重复请求）
 */
async function loadOptionalUsers() {
  if (userLoaded.value || userLoading.value) return

  userLoading.value = true
  try {
    const data: UserBriefParam[] = await getOptionalUsers()
    userOptions.value = data ?? []
    userLoaded.value = true
  } catch (e: any) {
    ElMessage.error(e?.message || '获取用户列表失败')
  } finally {
    userLoading.value = false
  }
}

// ==================== 编辑 ====================
const editVisible = ref(false)
const editLoading = ref(false)
const editSubmitting = ref(false)
const editFormRef = ref<FormInstance>()
const editForm = ref<StationDetailDto | null>(null)
const currentEditId = ref<number | null>(null)

const editRules: FormRules = {
  name: [{ required: true, message: '请输入救助站名称', trigger: 'blur' }],
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1\d{10}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
  userId: [{ required: true, message: '请选择负责人', trigger: 'change' }]
}

async function handleEdit(row: RescueStationListDto) {
  editVisible.value = true
  editLoading.value = true
  editForm.value = null
  currentEditId.value = row.id

  // 打开抽屉时立即加载可选用户（已加载过则跳过）
  loadOptionalUsers()

  try {
    const data: StationDetailDto = await getStationDetail(row.id)
    // 确保 id 一定有值：优先用接口返回的，兜底用列表行的
    editForm.value = { ...data, id: data.id ?? row.id }
  } catch (e: any) {
    ElMessage.error(e?.message || '获取救助站详情失败')
    editVisible.value = false
  } finally {
    editLoading.value = false
  }
}

async function handleEditSubmit() {
  if (!editFormRef.value || !editForm.value || !currentEditId.value) return

  try {
    await editFormRef.value.validate()
  } catch {
    return
  }

  editSubmitting.value = true
  try {
    // 显式带上 id，避免后端更新时 id 为 null 导致 SQL 错误
    const payload: StationDetailDto = {
      ...editForm.value,
      id: currentEditId.value
    }

    await updateStationInfo(payload)

    ElMessage.success('保存成功')
    editVisible.value = false
    refreshStations()
    loadStats()
  } catch (e: any) {
    ElMessage.error(e?.message || '保存失败')
  } finally {
    editSubmitting.value = false
  }
}

// ==================== 生命周期 ====================
onMounted(() => {
  loadStats()
  refreshStations()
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
.filter-card :deep(.el-select__wrapper) {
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
.filter-card :deep(.el-select__selected-item) {
  color: #e8edf2;
}

.filter-card :deep(.el-input__inner::placeholder) {
  color: #4a5a6a;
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

.skeleton-cell-station {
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

.station-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.station-avatar {
  background: #1a222b;
  border: 1px solid #2a3440;
  flex-shrink: 0;
}

.station-avatar :deep(.el-icon) {
  color: #4a5a6a;
}

.station-info {
  min-width: 0;
}

.station-name {
  font-size: 14px;
  color: #e8edf2;
  font-weight: 500;
  line-height: 1.3;
}

.station-sub {
  font-size: 12px;
  color: #8b9aab;
  margin-top: 2px;
}

/* ==================== 状态/类型文字（无底色） ==================== */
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

/* ==================== 详情/编辑抽屉 ==================== */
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

.dark-drawer :deep(.el-drawer__footer) {
  background: #0e1217;
  border-top: 1px solid #2a3440;
  padding: 14px 20px;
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

/* ==================== 编辑抽屉内的表单 ==================== */
.edit-wrap {
  min-height: 200px;
}

.edit-form :deep(.el-form-item__label) {
  color: #8b9aab;
  font-size: 13px;
  font-weight: 400;
}

.edit-form :deep(.el-input__wrapper),
.edit-form :deep(.el-textarea__inner),
.edit-form :deep(.el-select__wrapper),
.edit-form :deep(.el-input-number) {
  background: #141b22;
  box-shadow: 0 0 0 1px #2a3440 inset;
  border-radius: 8px;
}

.edit-form :deep(.el-input__wrapper:hover),
.edit-form :deep(.el-textarea__inner:hover),
.edit-form :deep(.el-select__wrapper:hover) {
  box-shadow: 0 0 0 1px #3a4655 inset;
}

.edit-form :deep(.el-input__wrapper.is-focus),
.edit-form :deep(.el-textarea__inner:focus),
.edit-form :deep(.el-select__wrapper.is-focused) {
  box-shadow: 0 0 0 1px #ff9a76 inset;
}

.edit-form :deep(.el-input__inner),
.edit-form :deep(.el-textarea__inner),
.edit-form :deep(.el-select__selected-item) {
  color: #e8edf2;
  background: transparent;
}

.edit-form :deep(.el-input__inner::placeholder),
.edit-form :deep(.el-textarea__inner::placeholder) {
  color: #4a5a6a;
}

.edit-form :deep(.el-input-number .el-input__wrapper) {
  padding-left: 12px;
  padding-right: 36px;
}

.edit-form :deep(.el-input-number__decrease),
.edit-form :deep(.el-input-number__increase) {
  background: #141b22;
  color: #8b9aab;
  border-color: #2a3440;
}

.edit-form :deep(.el-input-number__decrease:hover),
.edit-form :deep(.el-input-number__increase:hover) {
  color: #ff9a76;
}

.edit-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.edit-footer .el-button--default {
  background: #141b22;
  border-color: #2a3440;
  color: #8b9aab;
}

.edit-footer .el-button--default:hover {
  background: #1a222b;
  border-color: #3a4655;
  color: #e8edf2;
}

.edit-footer .el-button--primary {
  background: linear-gradient(135deg, #ff9a76, #ff7e5f);
  border: none;
}

.edit-footer .el-button--primary:hover {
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

.dark-drawer .el-drawer__footer {
  background-color: #0e1217 !important;
  border-top: 1px solid #2a3440;
  padding: 14px 20px;
}

/* 隐藏 el-drawer 的滚动条（保留滚动能力） */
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

.dark-drawer .edit-form,
.dark-drawer .detail-wrap,
.dark-drawer .edit-wrap {
  background: transparent;
}

.dark-drawer .el-input__wrapper,
.dark-drawer .el-textarea__inner,
.dark-drawer .el-select__wrapper {
  background-color: #141b22 !important;
  box-shadow: 0 0 0 1px #2a3440 inset !important;
  border-radius: 8px;
  color: #e8edf2;
}

.dark-drawer .el-input__wrapper:hover,
.dark-drawer .el-textarea__inner:hover,
.dark-drawer .el-select__wrapper:hover {
  box-shadow: 0 0 0 1px #3a4655 inset !important;
}

.dark-drawer .el-input__wrapper.is-focus,
.dark-drawer .el-textarea__inner:focus,
.dark-drawer .el-select__wrapper.is-focused {
  box-shadow: 0 0 0 1px #ff9a76 inset !important;
}

.dark-drawer .el-input__inner,
.dark-drawer .el-textarea__inner,
.dark-drawer .el-select__selected-item {
  color: #e8edf2 !important;
  background: transparent !important;
}

.dark-drawer .el-input__inner::placeholder,
.dark-drawer .el-textarea__inner::placeholder {
  color: #4a5a6a;
}

.dark-drawer .el-form-item__label {
  color: #8b9aab !important;
  font-size: 13px;
  font-weight: 400;
}

.dark-drawer .el-input-number__decrease,
.dark-drawer .el-input-number__increase {
  background-color: #141b22 !important;
  color: #8b9aab;
  border-color: #2a3440;
}

.dark-drawer .el-input-number__decrease:hover,
.dark-drawer .el-input-number__increase:hover {
  color: #ff9a76;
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

.dark-drawer .edit-footer .el-button--default {
  background-color: #141b22 !important;
  border-color: #2a3440 !important;
  color: #8b9aab;
}

.dark-drawer .edit-footer .el-button--default:hover {
  background-color: #1a222b !important;
  border-color: #3a4655 !important;
  color: #e8edf2;
}

.dark-drawer .edit-footer .el-button--primary {
  background: linear-gradient(135deg, #ff9a76, #ff7e5f) !important;
  border: none !important;
  color: #fff !important;
}

.dark-drawer .edit-footer .el-button--primary:hover {
  background: linear-gradient(135deg, #ff8f68, #ff6b4a) !important;
}

/* Select 下拉面板（挂在 body 下） */
.el-select__popper {
  --el-bg-color-overlay: #141b22;
  --el-border-color-light: #2a3440;
  --el-text-color-regular: #e8edf2;
  --el-fill-color-light: #1a222b;
  --el-text-color-secondary: #8b9aab;
  background-color: #141b22 !important;
  border-color: #2a3440 !important;
}

.el-select__popper .el-select-dropdown__item {
  color: #e8edf2;
}

.el-select__popper .el-select-dropdown__item.is-hovering,
.el-select__popper .el-select-dropdown__item:hover {
  background-color: #1a222b;
}

.el-select__popper .el-select-dropdown__item.is-selected {
  color: #ff9a76;
  font-weight: 500;
}
</style>