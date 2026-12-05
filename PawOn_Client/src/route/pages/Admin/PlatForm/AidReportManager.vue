<template>
  <!-- 页面标题 -->
  <div class="page-header">
    <div class="page-header-left">
      <h1 class="page-title">救助报告管理</h1>
      <p class="page-desc">全平台救助报告 · 分配救助站 · 跟踪处理进度</p>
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
          <label class="filter-label">报告状态</label>
          <el-select
              v-model="filters.status"
              placeholder="全部状态"
              clearable
              style="width: 100%"
              @change="handleSearch"
          >
            <el-option label="待处理" :value="0" />
            <el-option label="已对接" :value="1" />
            <el-option label="救助中" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已关闭" :value="4" />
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
          救助报告列表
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
            <div class="skeleton-cell-report">
              <el-skeleton-item variant="text" style="width: 100px" />
              <el-skeleton-item variant="text" style="width: 140px; margin-top: 6px" />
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
            @row-click="openDetail"
        >
          <el-table-column label="报告信息" min-width="260">
            <template #default="{ row }">
              <div class="report-cell">
                <div class="report-info">
                  <div class="report-title-row">
                    <span class="report-title">{{ row.location || '未填写地点' }}</span>
                    <span
                        v-if="row.injured === 'yes'"
                        class="urgency-tag urgency-urgent"
                    >
                      已受伤
                    </span>
                  </div>
                  <div class="report-sub">
                    <span>{{ toAnimalTypeCn(row.animalType) }}</span>
                    <span class="dot">·</span>
                    <span>{{ formatDateTime(row.foundTime) }}</span>
                  </div>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="报告人" min-width="140">
            <template #default="{ row }">
              <div class="reporter-cell">
                <div class="reporter-name">{{ row.reporterName || '匿名' }}</div>
                <div class="reporter-phone">{{ row.phone || '-' }}</div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="伤情描述" min-width="200" show-overflow-tooltip>
            <template #default="{ row }">
              <span class="mono-text">{{ row.conditionDesc || '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column label="状态" width="110" align="center">
            <template #default="{ row }">
              <span class="status-text" :class="statusMap[row.status]?.type ?? 'info'">
                {{ statusMap[row.status]?.text ?? row.status }}
              </span>
            </template>
          </el-table-column>

          <el-table-column label="提交时间" min-width="170">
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
                  type="warning"
                  size="small"
                  @click.stop="openAssign(row)"
              >
                {{ row.status === 0 ? '分配' : '重新分配' }}
              </el-button>
            </template>
          </el-table-column>

          <template #empty>
            <div class="empty-block">
              <el-icon :size="48" color="#4a5a6a"><Document /></el-icon>
              <p>暂无救助报告</p>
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
      title="救助报告详情"
      size="640px"
      :close-on-click-modal="true"
      class="dark-drawer"
  >
    <div v-if="detailData" v-loading="detailLoading" class="detail-wrap">
      <div class="detail-hero">
        <div class="detail-cover">
          <el-icon :size="36"><Document /></el-icon>
        </div>
        <div class="detail-hero-info">
          <h2 class="detail-name">
            {{ detailData.location || '未填写地点' }}
          </h2>
          <div class="detail-tags">
            <span class="status-text info">{{ toAnimalTypeCn(detailData.animalType) }}</span>
            <span class="dot">·</span>
            <span class="status-text info">{{ injuredMap[detailData.injured] ?? detailData.injured }}</span>
            <span class="dot">·</span>
            <span class="status-text" :class="statusMap[detailData.status]?.type ?? 'info'">
              {{ statusMap[detailData.status]?.text ?? detailData.status }}
            </span>
          </div>
        </div>
      </div>

      <div class="detail-section">
        <div class="section-title">发现信息</div>
        <div class="info-grid">
          <div class="info-item">
            <span class="info-label">发现地点</span>
            <span class="info-value">{{ detailData.location || '-' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">发现时间</span>
            <span class="info-value">{{ formatDateTime(detailData.foundTime) }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">动物类型</span>
            <span class="info-value">{{ toAnimalTypeCn(detailData.animalType) }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">是否仍在原地</span>
            <span class="info-value">{{ stillThereMap[detailData.stillThere] ?? detailData.stillThere }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">是否受伤</span>
            <span class="info-value">{{ injuredMap[detailData.injured] ?? detailData.injured }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">是否愿意协助</span>
            <span class="info-value">{{ canHelpMap[detailData.canHelp] ?? detailData.canHelp }}</span>
          </div>
        </div>
      </div>

      <div class="detail-section">
        <div class="section-title">伤情 / 身体状况</div>
        <div class="info-block">
          <p class="info-text">{{ detailData.conditionDesc || '未填写' }}</p>
        </div>
      </div>

      <div class="detail-section">
        <div class="section-title">报告人信息</div>
        <div class="info-grid">
          <div class="info-item">
            <span class="info-label">称呼</span>
            <span class="info-value">{{ detailData.reporterName || '匿名' }}</span>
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
            <span class="info-label">提交时间</span>
            <span class="info-value">{{ formatDateTime(detailData.createdAt) }}</span>
          </div>
        </div>
      </div>

      <div class="detail-section">
        <div class="section-title">补充说明</div>
        <div class="info-block">
          <p class="info-text">{{ detailData.remark || '未填写' }}</p>
        </div>
      </div>

      <!-- 分配信息（救助站相关字段不为空时展示） -->
      <div v-if="hasAssignInfo" class="detail-section">
        <div class="section-title">分配信息</div>
        <div class="info-grid">
          <div v-if="detailData.stationName" class="info-item">
            <span class="info-label">受理救助站</span>
            <span class="info-value">{{ detailData.stationName }}</span>
          </div>
          <div v-if="detailData.stationContact" class="info-item">
            <span class="info-label">救助站联系方式</span>
            <span class="info-value">{{ detailData.stationContact }}</span>
          </div>
          <div v-if="detailData.updatedAt" class="info-item">
            <span class="info-label">分配时间</span>
            <span class="info-value">{{ formatDateTime(detailData.updatedAt) }}</span>
          </div>
        </div>
        <div v-if="detailData.reviewNotes" class="info-block">
          <span class="info-label">审核备注</span>
          <p class="info-text">{{ detailData.reviewNotes }}</p>
        </div>
      </div>

      <!-- 底部操作按钮 -->
      <div class="detail-actions">
        <el-button @click="detailVisible = false">
          关闭
        </el-button>
        <el-button
            type="primary"
            @click="openAssign(detailData!)"
        >
          {{ detailData.status === 0 ? '分配救助站' : '重新分配' }}
        </el-button>
      </div>
    </div>
  </el-drawer>

  <!-- ==================== 分配弹窗 ==================== -->
  <el-dialog
      v-model="assignVisible"
      :title="assignForm.id ? '重新分配救助站' : '分配救助站'"
      width="520px"
      :close-on-click-modal="false"
      class="dark-dialog"
  >
    <el-form
        ref="assignFormRef"
        :model="assignForm"
        :rules="assignRules"
        label-position="top"
    >
      <el-form-item label="选择救助站" prop="stationId">
        <el-select
            v-model="assignForm.stationId"
            placeholder="请选择救助站"
            clearable
            filterable
            :loading="stationLoading"
            style="width: 100%"
        >
          <el-option
              v-for="opt in stationOptions"
              :key="opt.id"
              :label="opt.name"
              :value="opt.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="审核备注（可选）">
        <el-input
            v-model="assignForm.reviewNotes"
            type="textarea"
            :rows="3"
            maxlength="200"
            show-word-limit
            placeholder="可填写分配说明，救助站将看到此备注"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="edit-footer">
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" :loading="assignSubmitting" @click="handleAssignSubmit">
          确认分配
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { onMounted, reactive, ref, computed } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import {
  Refresh,
  RefreshLeft,
  InfoFilled,
  Loading,
  Document
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import {
  getAssistanceReportCardData,
  getAssistanceReportList,
  getAssistanceReportDetail,
  assignAssistanceReport,
  getAllStations
} from '@/api/PlatFormAdmin.ts'
import type {
  AnimalReport,
  AnimalReportDetail,
  AidReportCardDto,
  AidReportFilterVo
} from '@/types/PlatFormAdmin.ts'
import type { StationOption } from '@/types/RescueStation.ts'

defineOptions({ name: 'PlatformRescueReport' })

// ==================== 救助站下拉 ====================
const stationOptions = ref<StationOption[]>([])
const stationLoading = ref(false)

async function loadStationOptions() {
  stationLoading.value = true
  try {
    const data: StationOption[] = await getAllStations()
    stationOptions.value = data ?? []
  } catch (e: any) {
    ElMessage.error(e?.message || '获取救助站列表失败')
  } finally {
    stationLoading.value = false
  }
}

// ==================== 映射 ====================
const ANIMAL_TYPE_CN: Record<string, string> = {
  cat: '猫',
  dog: '狗',
  other: '其它'
}

function toAnimalTypeCn(type?: string | null): string {
  if (!type) return '未知'
  return ANIMAL_TYPE_CN[type.toLowerCase()] ?? type
}

const statusMap: Record<number, { text: string; type: 'success' | 'warning' | 'danger' | 'info' | 'primary' }> = {
  0: { text: '待处理', type: 'warning' },
  1: { text: '已对接', type: 'primary' },
  2: { text: '救助中', type: 'warning' },
  3: { text: '已完成', type: 'success' },
  4: { text: '已关闭', type: 'info' }
}

const stillThereMap: Record<string, string> = {
  yes: '仍在原地',
  no: '已不在原地',
  unsure: '不确定'
}

const injuredMap: Record<string, string> = {
  yes: '已受伤',
  no: '未受伤',
  unsure: '不确定'
}

const canHelpMap: Record<string, string> = {
  yes: '愿意协助',
  no: '无法协助',
  maybe: '视情况而定'
}

// ==================== 工具 ====================
function formatDateTime(v?: string | null): string {
  if (!v) return '-'
  const d = dayjs(v)
  return d.isValid() ? d.format('YYYY:MM:DD HH:mm:ss') : v
}

// ==================== 统计条 ====================
const statsLoading = ref(false)

const statItems = reactive([
  { key: 'total', label: '报告总数', value: 0, unit: '条', color: '#e8edf2' },
  { key: 'pending', label: '待处理', value: 0, unit: '条', color: '#faad14' },
  { key: 'rescuing', label: '救助中', value: 0, unit: '条', color: '#6b8cff' },
  { key: 'completed', label: '已完成', value: 0, unit: '条', color: '#52c41a' }
])

async function loadStats() {
  statsLoading.value = true
  try {
    const data: AidReportCardDto = await getAssistanceReportCardData()
    statItems[0]!.value = data?.totalAids ?? 0
    statItems[1]!.value = data?.pendingAids ?? 0
    statItems[2]!.value = data?.rescuingAids ?? 0
    statItems[3]!.value = data?.completedAids ?? 0
  } catch (e: any) {
    ElMessage.error(e?.message || '获取统计数据失败')
  } finally {
    statsLoading.value = false
  }
}

// ==================== 筛选 ====================
const filters = reactive({
  status: undefined as number | undefined
})

function handleSearch() {
  refreshList()
}

function handleReset() {
  filters.status = undefined
  refreshList()
}

// ==================== 无限滚动 ====================
const initialLoading = ref(false)
const loadingMore = ref(false)
const noMore = ref(false)
const list = ref<AnimalReport[]>([])
const total = ref(0)

const pagination = reactive({
  pageNum: 1,
  pageSize: 10
})

const MIN_LOADING_TIME = 300

const infiniteScrollDisabled = computed(
    () => initialLoading.value || loadingMore.value || noMore.value
)

function buildParams(): AidReportFilterVo {
  const params: AidReportFilterVo = {
    pageNum: pagination.pageNum,
    pageSize: pagination.pageSize
  }
  if (filters.status !== undefined && filters.status !== null) {
    params.status = filters.status
  }
  return params
}

function parseListResponse(res: any): { records: AnimalReport[]; total: number } {
  if (Array.isArray(res)) return { records: res, total: res.length }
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
    const res = await getAssistanceReportList(buildParams())
    const { records, total: t } = parseListResponse(res)
    list.value = records
    total.value = t
    if (records.length === 0 || records.length < pagination.pageSize) {
      noMore.value = true
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '获取救助报告失败')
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
    const res = await getAssistanceReportList(buildParams())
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
const detailData = ref<AnimalReportDetail | null>(null)

async function openDetail(row: AnimalReport) {
  detailVisible.value = true
  detailLoading.value = true
  detailData.value = null

  try {
    const data: AnimalReportDetail = await getAssistanceReportDetail(row.id)
    detailData.value = data
  } catch (e: any) {
    ElMessage.error(e?.message || '获取报告详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

/**
 * 是否展示分配信息
 * 救助站名称、联系方式、更新时间任意一个不为空时展示
 */
const hasAssignInfo = computed(() => {
  if (!detailData.value) return false
  const { stationName, stationContact, updatedAt } = detailData.value
  return !!(stationName || stationContact || updatedAt)
})

// ==================== 分配 ====================
const assignVisible = ref(false)
const assignSubmitting = ref(false)
const assignFormRef = ref<FormInstance>()

const assignForm = reactive({
  id: 0,
  stationId: '' as number | '',
  reviewNotes: ''
})

const assignRules: FormRules = {
  stationId: [{ required: true, message: '请选择救助站', trigger: 'change' }]
}

function openAssign(row: AnimalReport | AnimalReportDetail) {
  assignForm.id = row.id
  assignForm.stationId = (row as any).stationId ?? ''

  const detail = detailData.value
  if (detail && detail.id === row.id && detail.reviewNotes) {
    assignForm.reviewNotes = detail.reviewNotes
  } else {
    assignForm.reviewNotes = (row as any).reviewNotes ?? ''
  }

  assignVisible.value = true
}

async function handleAssignSubmit() {
  if (!assignFormRef.value) return
  await assignFormRef.value.validate(async (valid) => {
    if (!valid) return

    assignSubmitting.value = true
    try {
      await assignAssistanceReport({
        id: assignForm.id,
        stationId: Number(assignForm.stationId),
        reviewNotes: assignForm.reviewNotes || undefined
      })

      ElMessage.success('分配成功')
      assignVisible.value = false
      detailVisible.value = false

      const idx = list.value.findIndex((r) => r.id === assignForm.id)
      if (idx !== -1) {
        const target = list.value[idx]!
        target.stationId = Number(assignForm.stationId)
        target.status = 1
        target.reviewNotes = assignForm.reviewNotes || target.reviewNotes
      }

      loadStats()
    } catch (e: any) {
      ElMessage.error(e?.message || '分配失败')
    } finally {
      assignSubmitting.value = false
    }
  })
}

// ==================== 生命周期 ====================
onMounted(() => {
  loadStats()
  loadStationOptions()
  refreshList()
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

.skeleton-cell-report {
  display: flex;
  flex-direction: column;
  gap: 4px;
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

/* 报告单元格 */
.report-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.report-info {
  min-width: 0;
}

.report-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.report-title {
  font-size: 14px;
  color: #e8edf2;
  font-weight: 500;
  line-height: 1.3;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 220px;
}

.report-sub {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #8b9aab;
  margin-top: 4px;
}

.report-sub .dot {
  color: #4a5a6a;
}

/* 受伤标签 */
.urgency-tag {
  font-size: 11px;
  font-weight: 500;
  padding: 0 6px;
  line-height: 16px;
  border-radius: 6px;
  white-space: nowrap;
}

.urgency-tag.urgency-urgent {
  color: #f5222d;
  background: rgba(245, 34, 45, 0.12);
  border: 1px solid rgba(245, 34, 45, 0.35);
}

/* 报告人 */
.reporter-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.reporter-name {
  font-size: 14px;
  color: #e8edf2;
  font-weight: 500;
}

.reporter-phone {
  font-size: 12px;
  color: #8b9aab;
}

.mono-text {
  font-family: 'SF Mono', 'Monaco', 'Menlo', monospace;
  font-size: 13px;
  color: #e8edf2;
}

/* ==================== 状态文字 ==================== */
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

/* 空状态 */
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
  width: 80px;
  height: 80px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #ff9a76, #ff7e5f);
  color: #fff;
  flex-shrink: 0;
}

.detail-hero-info {
  min-width: 0;
}

.detail-name {
  font-size: 20px;
  font-weight: 600;
  color: #e8edf2;
  margin: 0 0 8px;
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.detail-tags {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  flex-wrap: wrap;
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
  white-space: pre-wrap;
  word-break: break-word;
}

/* ==================== 详情底部操作按钮 ==================== */
.detail-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid #2a3440;
}

.detail-actions .el-button--default {
  background: #141b22;
  border-color: #2a3440;
  color: #8b9aab;
}

.detail-actions .el-button--default:hover {
  background: #1a222b;
  border-color: #3a4655;
  color: #e8edf2;
}

.detail-actions .el-button--primary {
  background: linear-gradient(135deg, #ff9a76, #ff7e5f);
  border: none;
  color: #fff;
}

.detail-actions .el-button--primary:hover {
  background: linear-gradient(135deg, #ff8f68, #ff6b4a);
}

/* ==================== 弹窗底部按钮 ==================== */
.edit-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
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

<!-- ==================== 非 scoped：el-drawer / el-dialog 全局暗色 ==================== -->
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
  background: linear-gradient(135deg, #ff9a76, #ff7e5f);
  color: #fff;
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

.dark-drawer .detail-actions .el-button--default {
  background-color: #141b22 !important;
  border-color: #2a3440 !important;
  color: #8b9aab !important;
}

.dark-drawer .detail-actions .el-button--default:hover {
  background-color: #1a222b !important;
  border-color: #3a4655 !important;
  color: #e8edf2 !important;
}

.dark-drawer .detail-actions .el-button--primary {
  background: linear-gradient(135deg, #ff9a76, #ff7e5f) !important;
  border: none !important;
  color: #fff !important;
}

.dark-drawer .detail-actions .el-button--primary:hover {
  background: linear-gradient(135deg, #ff8f68, #ff6b4a) !important;
}

.dark-dialog.el-dialog {
  background-color: #141b22 !important;
  border: 1px solid #2a3440 !important;
  border-radius: 14px !important;
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.5) !important;
  overflow: hidden;
}

.dark-dialog.el-dialog .el-dialog__header {
  background-color: #141b22 !important;
  border-bottom: 1px solid #2a3440 !important;
  padding: 16px 20px !important;
  margin-bottom: 0 !important;
}

.dark-dialog.el-dialog .el-dialog__title {
  color: #e8edf2 !important;
  font-size: 16px !important;
  font-weight: 600 !important;
}

.dark-dialog.el-dialog .el-dialog__headerbtn {
  top: 16px !important;
  right: 16px !important;
}

.dark-dialog.el-dialog .el-dialog__headerbtn .el-dialog__close {
  color: #8b9aab !important;
  font-size: 16px;
}

.dark-dialog.el-dialog .el-dialog__headerbtn:hover .el-dialog__close {
  color: #ff9a76 !important;
}

.dark-dialog.el-dialog .el-dialog__body {
  background-color: #141b22 !important;
  padding: 20px !important;
  color: #e8edf2 !important;
}

.dark-dialog.el-dialog .el-dialog__footer {
  background-color: #141b22 !important;
  border-top: 1px solid #2a3440 !important;
  padding: 14px 20px !important;
}

.dark-dialog.el-dialog .el-form-item__label {
  color: #8b9aab !important;
  font-size: 13px !important;
  font-weight: 400 !important;
}

.dark-dialog.el-dialog .el-input__wrapper,
.dark-dialog.el-dialog .el-textarea__inner,
.dark-dialog.el-dialog .el-select__wrapper {
  background-color: #0e1217 !important;
  box-shadow: 0 0 0 1px #2a3440 inset !important;
  border-radius: 8px !important;
  color: #e8edf2 !important;
}

.dark-dialog.el-dialog .el-input__wrapper:hover,
.dark-dialog.el-dialog .el-textarea__inner:hover,
.dark-dialog.el-dialog .el-select__wrapper:hover {
  box-shadow: 0 0 0 1px #3a4655 inset !important;
}

.dark-dialog.el-dialog .el-input__wrapper.is-focus,
.dark-dialog.el-dialog .el-textarea__inner:focus,
.dark-dialog.el-dialog .el-select__wrapper.is-focused {
  box-shadow: 0 0 0 1px #ff9a76 inset !important;
}

.dark-dialog.el-dialog .el-input__inner,
.dark-dialog.el-dialog .el-textarea__inner,
.dark-dialog.el-dialog .el-select__selected-item,
.dark-dialog.el-dialog .el-select__placeholder {
  color: #e8edf2 !important;
  background: transparent !important;
}

.dark-dialog.el-dialog .el-input__inner::placeholder,
.dark-dialog.el-dialog .el-textarea__inner::placeholder,
.dark-dialog.el-dialog .el-select__placeholder.is-transparent {
  color: #4a5a6a !important;
}

.dark-dialog.el-dialog .el-select__caret,
.dark-dialog.el-dialog .el-select__icon {
  color: #8b9aab !important;
}

.dark-dialog.el-dialog .el-input__count,
.dark-dialog.el-dialog .el-input__count-inner {
  background: transparent !important;
  color: #8b9aab !important;
}

.dark-dialog.el-dialog .el-form-item__error {
  color: #f5222d !important;
}

.dark-dialog.el-dialog .el-dialog__footer .el-button--default {
  background-color: #141b22 !important;
  border-color: #2a3440 !important;
  color: #8b9aab !important;
  height: 34px;
  padding: 0 18px;
  border-radius: 8px;
}

.dark-dialog.el-dialog .el-dialog__footer .el-button--default:hover {
  background-color: #1a222b !important;
  border-color: #3a4655 !important;
  color: #e8edf2 !important;
}

.dark-dialog.el-dialog .el-dialog__footer .el-button--primary {
  background: linear-gradient(135deg, #ff9a76, #ff7e5f) !important;
  border: none !important;
  color: #ffffff !important;
  height: 34px;
  padding: 0 18px;
  border-radius: 8px;
}

.dark-dialog.el-dialog .el-dialog__footer .el-button--primary:hover {
  background: linear-gradient(135deg, #ff8f68, #ff6b4a) !important;
}

.dark-dialog .el-dialog {
  background-color: #141b22 !important;
  border: 1px solid #2a3440 !important;
  border-radius: 14px !important;
}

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
  color: #ff9a76;
  font-weight: 500;
}

.el-overlay {
  background-color: rgba(0, 0, 0, 0.6) !important;
}
</style>