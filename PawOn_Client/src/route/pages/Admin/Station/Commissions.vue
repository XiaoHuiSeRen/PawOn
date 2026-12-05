<template>
  <!-- 页面标题 -->
  <div class="page-header">
    <div class="page-header-left">
      <h1 class="page-title">委托发布</h1>
      <p class="page-desc">发布志愿者可承接的任务 · 日常照料 / 宣传推广 / 运输接送等</p>
    </div>
    <div class="page-header-right">
      <el-tag type="info" effect="plain" size="small">
        <el-icon>
          <InfoFilled/>
        </el-icon>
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
            <el-icon class="is-loading">
              <Loading/>
            </el-icon>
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
          <label class="filter-label">委托标题</label>
          <el-input
              v-model="filters.title"
              placeholder="搜索委托标题"
              clearable
              :prefix-icon="Search"
              @input="handleSearchDebounced"
          />
        </div>

        <div class="filter-item">
          <label class="filter-label">类型</label>
          <el-select
              v-model="filters.type"
              placeholder="全部类型"
              clearable
              style="width: 100%"
              @change="handleSearch"
          >
            <el-option v-for="(label, val) in typeMap" :key="val" :label="label" :value="val"/>
          </el-select>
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
            <el-option label="招募中" value="recruiting"/>
            <el-option label="进行中" value="ongoing"/>
            <el-option label="已完成" value="done"/>
            <el-option label="已取消" value="canceled"/>
          </el-select>
        </div>

        <div class="filter-item">
          <label class="filter-label">截止时间</label>
          <el-date-picker
              v-model="filters.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              :disabled-date="disabledDate"
              style="width: 100%"
              @change="handleSearch"
          />
        </div>
      </div>
    </div>
  </el-card>

  <!-- 表格区 -->
  <el-card class="table-card" shadow="never">
    <template #header>
      <div class="table-header">
        <span class="table-title">
          委托列表
          <span class="table-count" v-if="!initialLoading">已加载 {{ taskList.length }} 条</span>
        </span>
        <div class="table-actions">
          <el-button
              size="small"
              :icon="Refresh"
              :disabled="initialLoading"
              @click="refreshTasks"
          >
            刷新
          </el-button>
          <el-button
              size="small"
              class="action-reset"
              :icon="RefreshLeft"
              @click="handleReset"
          >
            重置筛选
          </el-button>
          <el-button
              size="small"
              class="action-create"
              :icon="Plus"
              @click="openCreate"
          >
            发布委托
          </el-button>
        </div>
      </div>
    </template>

    <!-- 首次加载：骨架屏 -->
    <div v-if="initialLoading" class="table-skeleton">
      <el-skeleton animated>
        <template #template>
          <div class="skeleton-header">
            <el-skeleton-item variant="text" style="width: 22%; height: 16px"/>
            <el-skeleton-item variant="text" style="width: 10%; height: 16px"/>
            <el-skeleton-item variant="text" style="width: 12%; height: 16px"/>
            <el-skeleton-item variant="text" style="width: 8%; height: 16px"/>
            <el-skeleton-item variant="text" style="width: 8%; height: 16px"/>
            <el-skeleton-item variant="text" style="width: 10%; height: 16px"/>
          </div>
          <div class="skeleton-row" v-for="i in 8" :key="i">
            <el-skeleton-item variant="text" style="width: 22%"/>
            <el-skeleton-item variant="text" style="width: 10%"/>
            <el-skeleton-item variant="text" style="width: 12%"/>
            <el-skeleton-item variant="text" style="width: 8%"/>
            <el-skeleton-item variant="text" style="width: 8%"/>
            <el-skeleton-item variant="text" style="width: 10%"/>
          </div>
        </template>
      </el-skeleton>
    </div>

    <!-- 无限滚动表格 -->
    <template v-else>
      <div class="table-wrap">
        <el-table
            ref="tableRef"
            :data="taskList"
            style="width: 100%"
            class="dark-table"
            height="640"
            @row-click="openDetail"
        >
          <el-table-column label="委托标题" min-width="220">
            <template #default="{ row }">
              <div class="commission-info">
                <div class="commission-title">{{ row.title }}</div>
                <div class="commission-desc">{{ row.description || '-' }}</div>
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="type" label="类型" width="110" align="center">
            <template #default="{ row }">
              <span class="type-text">{{ typeMap[row.type] ?? row.type }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="deadline" label="截止时间" min-width="160">
            <template #default="{ row }">
              {{ formatDateTime(row.deadline) }}
            </template>
          </el-table-column>

          <el-table-column prop="reward" label="奖励" width="110" align="center">
            <template #default="{ row }">
              <span v-if="row.reward" class="mono-text">{{ row.reward }} 积分</span>
              <span v-else class="status-text info">-</span>
            </template>
          </el-table-column>

          <el-table-column label="报名 / 需求" width="120" align="center">
            <template #default="{ row }">
              <span class="mono-text">
                {{ row.applicantCount ?? 0 }} / {{ row.needCount ?? 1 }}
              </span>
            </template>
          </el-table-column>

          <el-table-column prop="status" label="状态" width="100" align="center">
            <template #default="{ row }">
              <span class="status-text" :class="statusMap[row.status]?.type ?? 'info'">
                {{ statusMap[row.status]?.text ?? row.status }}
              </span>
            </template>
          </el-table-column>

          <el-table-column prop="createdAt" label="发布时间" min-width="160">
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
                  :disabled="row.status === 'done' || row.status === 'canceled'"
                  @click.stop="openEdit(row)"
              >
                编辑
              </el-button>
              <el-button
                  link
                  type="danger"
                  size="small"
                  :disabled="row.status === 'done' || row.status === 'canceled'"
                  @click.stop="handleCancel(row)"
              >
                取消
              </el-button>
            </template>
          </el-table-column>

          <template #empty>
            <div class="empty-block">
              <el-icon :size="48" color="#4a5a6a">
                <Promotion/>
              </el-icon>
              <p>暂无委托数据</p>
            </div>
          </template>
        </el-table>

        <!-- 底部加载状态 -->
        <div class="scroll-footer">
          <template v-if="loadingMore">
            <el-icon class="is-loading footer-icon">
              <Loading/>
            </el-icon>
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

  <!-- ==================== 发布/编辑抽屉 ==================== -->
  <el-drawer
      v-model="dialogVisible"
      :title="dialogMode === 'create' ? '发布委托' : '编辑委托'"
      size="620px"
      :close-on-click-modal="true"
      destroy-on-close
      class="dark-drawer"
  >
    <div class="edit-wrap">
      <el-form
          ref="formRef"
          :model="form"
          :rules="formRules"
          label-position="top"
          class="edit-form"
      >
        <el-form-item label="委托标题" prop="title">
          <el-input
              v-model="form.title"
              placeholder="例如：周六上午日常照料 3 只猫咪"
              maxlength="50"
              show-word-limit
              clearable
          />
        </el-form-item>

        <el-form-item label="任务类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择任务类型" style="width: 100%">
            <el-option v-for="(label, val) in typeMap" :key="val" :label="label" :value="val"/>
          </el-select>
        </el-form-item>

        <el-form-item label="截止时间" prop="deadline">
          <el-date-picker
              v-model="form.deadline"
              type="datetime"
              value-format="YYYY-MM-DD HH:mm:ss"
              placeholder="选择截止时间"
              :disabled-date="disabledDate"
              style="width: 100%"
          />
        </el-form-item>

        <!-- 委托地点 -->
        <el-form-item label="委托地点" prop="location">
          <el-input
              v-model="form.location"
              placeholder="请输入详细地址，或点击右侧图标地图选点"
              clearable
          >
            <template #suffix>
              <el-icon class="map-picker-icon" @click="openMapPicker" title="地图选点">
                <Location/>
              </el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="奖励积分" prop="reward">
              <el-input-number
                  v-model="form.reward"
                  :min="0"
                  :max="1000"
                  :step="10"
                  controls-position="right"
                  style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="需求人数" prop="needCount">
              <el-input-number
                  v-model="form.needCount"
                  :min="1"
                  :max="50"
                  controls-position="right"
                  style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="任务描述" prop="description">
          <el-input
              v-model="form.description"
              type="textarea"
              :rows="4"
              maxlength="500"
              show-word-limit
              placeholder="请填写任务详情、集合地点、注意事项等"
          />
        </el-form-item>
      </el-form>
    </div>

    <template #footer>
      <div class="edit-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">
          保存
        </el-button>
      </div>
    </template>
  </el-drawer>

  <!-- ==================== 详情抽屉 ==================== -->
  <el-drawer
      v-model="detailVisible"
      title="委托详情"
      size="620px"
      :close-on-click-modal="true"
      class="dark-drawer"
  >
    <div v-loading="detailLoading" class="detail-wrap">
      <template v-if="detailData">
        <div class="detail-hero">
          <div class="detail-hero-info">
            <h2 class="detail-name">{{ detailData.title }}</h2>
            <div class="detail-tags">
              <span class="type-text">{{ typeMap[detailData.type] ?? detailData.type }}</span>
              <span class="dot">·</span>
              <span class="status-text" :class="statusMap[detailData.status]?.type ?? 'info'">
                {{ statusMap[detailData.status]?.text ?? detailData.status }}
              </span>
            </div>
          </div>
        </div>

        <!-- ★ 签退码展示区 -->
        <div class="detail-section" v-if="detailData.status === 'ongoing' && signOutCode">
          <div class="section-title">任务签退码</div>
          <div class="sign-out-box">
            <span class="code-text">{{ signOutCode }}</span>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">基本信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">类型</span>
              <span class="info-value">{{ typeMap[detailData.type] ?? '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">截止时间</span>
              <span class="info-value">{{ formatDateTime(detailData.deadline) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">奖励</span>
              <span class="info-value">
                {{ detailData.reward ? detailData.reward + ' 积分' : '-' }}
              </span>
            </div>
            <div class="info-item">
              <span class="info-label">需求人数</span>
              <span class="info-value">{{ detailData.needCount ?? '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">已报名</span>
              <span class="info-value">{{ detailData.applicantCount ?? 0 }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">委托地点</span>
              <span class="info-value">{{ detailData.location || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">发布时间</span>
              <span class="info-value">{{ formatDateTime(detailData.createdAt) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">更新时间</span>
              <span class="info-value">{{ formatDateTime(detailData.updatedAt) }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">任务描述</div>
          <div class="info-block">
            <p class="info-text">{{ detailData.description || '暂无描述' }}</p>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">发布信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">发布方类型</span>
              <span class="info-value">{{ publisherTypeCn(detailData.publisherType) }}</span>
            </div>
          </div>
        </div>
      </template>
    </div>
  </el-drawer>

  <!-- ==================== 地图选点弹窗 ==================== -->
  <el-dialog
      v-model="mapDialogVisible"
      title="地图选点"
      width="800px"
      class="dark-dialog"
      destroy-on-close
  >
    <div id="map-container" class="map-container"></div>
    <template #footer>
      <div class="dialog-footer">
        <div class="selected-address" v-if="tempLocation">已选择：{{ tempLocation }}</div>
        <div v-else class="selected-address">请在地图上点击选择地点</div>
        <div>
          <el-button @click="mapDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmMapLocation" :disabled="!tempLocation">确定</el-button>
        </div>
      </div>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import {onMounted, onBeforeUnmount, reactive, ref, nextTick} from 'vue'
import {ElMessage, ElMessageBox, type FormInstance, type FormRules} from 'element-plus'
import {
  Plus, Search, Refresh, RefreshLeft, InfoFilled, Loading, Promotion, Location
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'

import {
  getCommissionCardData,
  getCommissionList,
  getCommissionDetail,
  addCommission,
  updateCommission,
  getCheckOutCode // ★ 引入获取签退码接口
} from '@/api/StationAdmin.ts'
import type {TaskCardVo, TaskFilterDto, VolunteerTask} from '@/types/StationAdmin.ts'

defineOptions({name: 'StationCommissions'})

// ==================== 救助站 ID ====================
function resolveStationId(): number | undefined {
  const raw =
      localStorage.getItem('station_id') ??
      localStorage.getItem('stationId') ??
      localStorage.getItem('stationID')
  if (!raw) return undefined
  const n = Number(raw)
  return Number.isFinite(n) ? n : undefined
}

const stationId = ref<number | undefined>(resolveStationId())

// ==================== 映射 ====================
const typeMap: Record<string, string> = {
  '日常照料': '日常照料', '宣传推广': '宣传推广', '拍摄记录': '拍摄记录',
  '活动策划': '活动策划', '运输接送': '运输接送', '技术支持': '技术支持',
  '领养回访': '领养回访', '物资募集': '物资募集'
}

const statusMap: Record<string, { text: string; type: 'success' | 'warning' | 'danger' | 'info' | 'primary' }> = {
  recruiting: {text: '招募中', type: 'primary'},
  ongoing: {text: '进行中', type: 'warning'},
  done: {text: '已完成', type: 'success'},
  canceled: {text: '已取消', type: 'info'}
}

function publisherTypeCn(type?: string | null) {
  if (!type) return '-'
  return type === 'platform' ? '平台' : type === 'station' ? '救助站' : type
}

function formatDateTime(v?: string | null) {
  if (!v) return '-'
  const d = dayjs(v)
  return d.isValid() ? d.format('YYYY-MM-DD HH:mm:ss') : v
}

function disabledDate(time: Date) {
  return time.getTime() < Date.now() - 24 * 60 * 60 * 1000
}

// ==================== 统计条 ====================
const statsLoading = ref(false)

const statItems = reactive([
  {key: 'total', label: '总委托数', value: 0, unit: '条', color: '#e8edf2'},
  {key: 'recruiting', label: '招募中', value: 0, unit: '条', color: '#6b8cff'},
  {key: 'ongoing', label: '进行中', value: 0, unit: '条', color: '#faad14'},
  {key: 'done', label: '已完成', value: 0, unit: '条', color: '#52c41a'}
])

async function loadStats() {
  if (!stationId.value) {
    ElMessage.warning('未获取到救助站 ID，无法加载统计数据')
    return
  }
  statsLoading.value = true
  try {
    const data: TaskCardVo = await getCommissionCardData(stationId.value)
    statItems[0]!.value = data?.totalTasksCount ?? 0
    statItems[1]!.value = data?.totalRecruitingTaskCount ?? 0
    statItems[2]!.value = data?.totalOngoingTaskCount ?? 0
    statItems[3]!.value = data?.totalDoneTaskCount ?? 0
  } catch (e: any) {
    ElMessage.error(e?.message || '获取统计卡片失败')
  } finally {
    statsLoading.value = false
  }
}

// ==================== 筛选 ====================
const filters = reactive({
  title: '',
  type: '',
  status: '',
  dateRange: [] as string[]
})

let searchTimer: ReturnType<typeof setTimeout> | null = null

function handleSearchDebounced() {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => handleSearch(), 400)
}

function handleSearch() {
  refreshTasks()
}

function handleReset() {
  filters.title = ''
  filters.type = ''
  filters.status = ''
  filters.dateRange = []
  refreshTasks()
}

// ==================== 列表（无限滚动） ====================
const initialLoading = ref(false)
const loadingMore = ref(false)
const noMore = ref(false)

const taskList = ref<VolunteerTask[]>([])
const tableRef = ref()

const pagination = reactive({
  pageNum: 1,
  pageSize: 10
})

const MIN_LOADING_TIME = 300

function buildQuery(): TaskFilterDto {
  const query: TaskFilterDto = {
    title: filters.title || undefined,
    type: filters.type || undefined,
    status: filters.status || undefined,
    pageNum: pagination.pageNum,
    pageSize: pagination.pageSize,
    stationId: stationId.value
  }
  if (filters.dateRange && filters.dateRange.length === 2) {
    query.startTime = `${filters.dateRange[0]} 00:00:00`
    query.endTime = `${filters.dateRange[1]} 23:59:59`
  }
  return query
}

function parseList(res: any): VolunteerTask[] {
  if (Array.isArray(res)) return res
  return res?.records ?? res?.rows ?? res?.list ?? res?.data?.records ?? res?.data?.rows ?? res?.data?.list ?? []
}

function parseTotal(res: any, fallback: number): number {
  return res?.total ?? res?.data?.total ?? fallback
}

async function refreshTasks() {
  pagination.pageNum = 1
  noMore.value = false
  taskList.value = []
  initialLoading.value = true
  const startTime = Date.now()

  try {
    const res: any = await getCommissionList(buildQuery())
    const records = parseList(res)
    const total = parseTotal(res, records.length)

    taskList.value = records
    if (records.length < pagination.pageSize || records.length >= total) {
      noMore.value = true
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '获取委托列表失败')
  } finally {
    const elapsed = Date.now() - startTime
    if (elapsed < MIN_LOADING_TIME) {
      await new Promise((resolve) => setTimeout(resolve, MIN_LOADING_TIME - elapsed))
    }
    initialLoading.value = false

    await nextTick()
    detachTableScroll()
    attachTableScroll()
  }
}

async function loadMore() {
  if (loadingMore.value || noMore.value || initialLoading.value) return

  loadingMore.value = true
  pagination.pageNum += 1

  try {
    const res: any = await getCommissionList(buildQuery())
    const records = parseList(res)
    const total = parseTotal(res, taskList.value.length + records.length)

    taskList.value = [...taskList.value, ...records]
    if (records.length < pagination.pageSize || taskList.value.length >= total) {
      noMore.value = true
    }

    await nextTick()
    detachTableScroll()
    attachTableScroll()
  } catch (e: any) {
    ElMessage.error(e?.message || '加载更多失败')
    pagination.pageNum -= 1
  } finally {
    loadingMore.value = false
  }
}

function getTableScrollEl(): HTMLElement | null {
  const wrap = document.querySelector('.table-wrap')
  if (!wrap) return null

  const scrollbarWrap = wrap.querySelector('.el-scrollbar__wrap') as HTMLElement
  if (scrollbarWrap && scrollbarWrap.scrollHeight > scrollbarWrap.clientHeight) {
    return scrollbarWrap
  }

  const bodyWrapper = wrap.querySelector('.el-table__body-wrapper') as HTMLElement
  if (bodyWrapper && bodyWrapper.scrollHeight > bodyWrapper.clientHeight) {
    return bodyWrapper
  }

  return scrollbarWrap || bodyWrapper || null
}

let tableScrollEl: HTMLElement | null = null

function attachTableScroll() {
  tableScrollEl = getTableScrollEl()
  if (tableScrollEl) {
    tableScrollEl.addEventListener('scroll', onTableScroll, {passive: true})
  }
}

function detachTableScroll() {
  if (tableScrollEl) {
    tableScrollEl.removeEventListener('scroll', onTableScroll)
    tableScrollEl = null
  }
}

function onTableScroll() {
  if (!tableScrollEl) return

  const {scrollTop, scrollHeight, clientHeight} = tableScrollEl
  const distanceToBottom = scrollHeight - scrollTop - clientHeight

  if (distanceToBottom < 80 && !loadingMore.value && !noMore.value && !initialLoading.value) {
    loadMore()
  }
}

// ==================== 新增/编辑 ====================
const dialogVisible = ref(false)
const dialogMode = ref<'create' | 'edit'>('create')
const formRef = ref<FormInstance>()
const saving = ref(false)

const form = reactive<VolunteerTask>({
  id: undefined,
  title: '',
  type: '日常照料',
  deadline: '',
  reward: 0,
  needCount: 1,
  applicantCount: 0,
  location: '', // ★ 新增字段
  status: 'recruiting',
  description: '',
  createdAt: '',
  updatedAt: '',
  publisherType: undefined,
  publisherId: undefined
})

// ★ 自定义校验规则：截止时间不能早于当前时间
const validateDeadline = (rule: any, value: string, callback: any) => {
  if (!value) {
    callback(new Error('请选择截止时间'))
    return
  }
  const selectedTime = dayjs(value)
  const now = dayjs()
  if (selectedTime.isBefore(now)) {
    callback(new Error('截止时间不能早于当前时间'))
  } else {
    callback()
  }
}

const formRules: FormRules = {
  title: [{required: true, message: '请输入标题', trigger: 'blur'}],
  type: [{required: true, message: '请选择类型', trigger: 'change'}],
  deadline: [
    {required: true, message: '请选择截止时间', trigger: 'change'},
    {validator: validateDeadline, trigger: 'change'}
  ],
  location: [{required: true, message: '请输入或选择委托地点', trigger: 'blur'}],
  description: [{required: true, message: '请填写任务描述', trigger: 'blur'}]
}

function openCreate() {
  if (!stationId.value) {
    ElMessage.warning('未获取到救助站 ID，无法发布委托')
    return
  }
  dialogMode.value = 'create'
  Object.assign(form, {
    id: undefined,
    title: '',
    type: '日常照料',
    deadline: '',
    reward: 0,
    needCount: 1,
    applicantCount: 0,
    location: '',
    status: 'recruiting',
    description: '',
    createdAt: '',
    updatedAt: '',
    publisherType: 'station',
    publisherId: stationId.value
  })
  dialogVisible.value = true
}

function openEdit(row: VolunteerTask) {
  dialogMode.value = 'edit'
  Object.assign(form, {...row})
  dialogVisible.value = true
}

async function handleSave() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    if (!stationId.value) {
      ElMessage.warning('未获取到救助站 ID，无法保存')
      return
    }
    saving.value = true
    try {
      if (dialogMode.value === 'create') {
        const payload: VolunteerTask = {
          ...form,
          publisherType: 'station',
          publisherId: stationId.value,
          status: form.status || 'recruiting'
        }
        delete payload.id
        await addCommission(payload)
        ElMessage.success('发布成功')
      } else {
        const payload: VolunteerTask = {
          ...form,
          publisherType: form.publisherType || 'station',
          publisherId: form.publisherId ?? stationId.value
        }
        await updateCommission(payload)
        ElMessage.success('保存成功')
      }
      dialogVisible.value = false
      refreshTasks()
      loadStats()
    } catch (e: any) {
      ElMessage.error(e?.message || '保存失败')
    } finally {
      saving.value = false
    }
  })
}

// ==================== 取消委托 ====================
function handleCancel(row: VolunteerTask) {
  ElMessageBox.confirm(`确定取消委托「${row.title}」吗？`, '提示', {
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    customClass: 'dark-message-box'
  }).then(async () => {
    try {
      const payload: VolunteerTask = {
        ...row,
        status: 'canceled'
      }
      await updateCommission(payload)
      ElMessage.success('已取消')
      refreshTasks()
      loadStats()
    } catch (e: any) {
      ElMessage.error(e?.message || '取消失败')
    }
  }).catch(() => {
  })
}

// ==================== 详情 ====================
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailData = ref<VolunteerTask | null>(null)
const signOutCode = ref('') // ★ 存储签退码

async function openDetail(row: VolunteerTask) {
  if (!row.id) {
    detailData.value = {...row}
    detailVisible.value = true
    return
  }
  detailVisible.value = true
  detailLoading.value = true
  detailData.value = null
  signOutCode.value = '' // 重置

  try {
    const data = await getCommissionDetail(row.id)
    detailData.value = data ?? {...row}

    // ★ 核心逻辑：如果任务状态为 ongoing，则调用接口获取签退码
    if (detailData.value.status === 'ongoing') {
      try {
        const code = await getCheckOutCode(row.id)
        signOutCode.value = code
      } catch (err) {
        console.error('获取签退码失败', err)
      }
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '获取详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

// ==================== ★ 高德地图选点逻辑 ====================
const mapDialogVisible = ref(false)
const tempLocation = ref('')
let pickerMap: any = null
let pickerMarker: any = null
let geocoder: any = null

function loadAMapScript(): Promise<void> {
  return new Promise((resolve, reject) => {
    if ((window as any).AMap) {
      resolve();
      return
    }
    ;(window as any)._AMapSecurityConfig = {securityJsCode: 'ff3211e271d6b8f8299a0a3053a84bec'}
    const script = document.createElement('script')
    script.src = `https://webapi.amap.com/maps?v=2.0&key=a03bcde76317d70af5bacaf8ab425241&plugin=AMap.Geocoder`
    script.onload = () => resolve()
    script.onerror = () => reject(new Error('高德地图 JS API 加载失败'))
    document.head.appendChild(script)
  })
}

async function openMapPicker() {
  mapDialogVisible.value = true
  tempLocation.value = ''
  await nextTick()

  try {
    await loadAMapScript()
    const AMap = (window as any).AMap

    pickerMap = new AMap.Map('map-container', {
      zoom: 13,
      resizeEnable: true
    })

    geocoder = new AMap.Geocoder({radius: 1000, extensions: 'all'})
    pickerMarker = null

    pickerMap.on('click', (e: any) => {
      const {lng, lat} = e.lnglat

      if (pickerMarker) {
        pickerMarker.setPosition([lng, lat])
      } else {
        pickerMarker = new AMap.Marker({
          position: [lng, lat],
          animation: 'AMAP_ANIMATION_DROP'
        })
        pickerMap.add(pickerMarker)
      }

      geocoder.getAddress([lng, lat], (status: string, result: any) => {
        if (status === 'complete' && result.regeocode) {
          tempLocation.value = result.regeocode.formattedAddress
        } else {
          tempLocation.value = `经纬度：${lng},${lat}`
        }
      })
    })

  } catch (error) {
    ElMessage.error('地图加载失败，请检查网络')
    mapDialogVisible.value = false
  }
}

function confirmMapLocation() {
  if (!tempLocation.value) {
    ElMessage.warning('请先在地图上选择地点')
    return
  }
  form.location = tempLocation.value
  mapDialogVisible.value = false
}

// ==================== 生命周期 ====================
onMounted(() => {
  if (!stationId.value) {
    ElMessage.warning('未获取到救助站 ID，请重新登录')
    return
  }
  refreshTasks()
  loadStats()
})

onBeforeUnmount(() => {
  if (searchTimer) clearTimeout(searchTimer)
  detachTableScroll()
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
  from {
    transform: rotate(0);
  }
  to {
    transform: rotate(360deg);
  }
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

.filter-card :deep(.el-input__wrapper), .filter-card :deep(.el-select__wrapper), .filter-card :deep(.el-date-editor) {
  background: #1a222b;
  box-shadow: 0 0 0 1px #2a3440 inset;
  border-radius: 8px;
}

.filter-card :deep(.el-input__wrapper:hover), .filter-card :deep(.el-select__wrapper:hover) {
  box-shadow: 0 0 0 1px #3a4655 inset;
}

.filter-card :deep(.el-input__wrapper.is-focus), .filter-card :deep(.el-select__wrapper.is-focused) {
  box-shadow: 0 0 0 1px #ff9a76 inset;
}

.filter-card :deep(.el-input__inner), .filter-card :deep(.el-select__selected-item), .filter-card :deep(.el-range-input) {
  color: #e8edf2;
}

.filter-card :deep(.el-input__inner::placeholder), .filter-card :deep(.el-range-input::placeholder) {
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

.table-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.table-actions :deep(.el-button) {
  height: 32px;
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

.table-actions :deep(.action-reset) {
  color: #8b9aab;
}

.table-actions :deep(.action-reset:hover) {
  color: #6b8cff;
  border-color: #3a4655;
  background: #222b36;
}

.table-actions :deep(.action-create) {
  color: #ff9a76;
}

.table-actions :deep(.action-create:hover) {
  color: #fff;
  background: linear-gradient(135deg, #ff9a76, #ff7e5f);
  border-color: transparent;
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

.skeleton-row:last-child {
  border-bottom: none;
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

.dark-table :deep(.el-table__body tr) {
  cursor: pointer;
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

/* ==================== 委托信息单元格 ==================== */
.commission-info {
  min-width: 0;
}

.commission-title {
  font-size: 14px;
  color: #e8edf2;
  font-weight: 500;
  line-height: 1.3;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.commission-desc {
  font-size: 12px;
  color: #8b9aab;
  line-height: 1.3;
  margin-top: 2px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 360px;
}

.type-text {
  color: #6b8cff;
  font-weight: 500;
  font-size: 13px;
}

.mono-text {
  font-family: 'SF Mono', 'Monaco', 'Menlo', monospace;
  font-size: 13px;
  color: #e8edf2;
}

.status-text {
  font-size: 13px;
  font-weight: 500;
  display: inline-block;
  line-height: 1.4;
  padding: 0;
  background: transparent;
  border: none;
}

.status-text.success {
  color: #52c41a;
}

.status-text.warning {
  color: #faad14;
}

.status-text.danger {
  color: #f5222d;
}

.status-text.info {
  color: #8b9aab;
}

.status-text.primary {
  color: #6b8cff;
}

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
}

/* ★ 新增：签退码展示区样式 */
.sign-out-box {
  background: #141b22;
  border: 1px dashed #ff9a76;
  border-radius: 8px;
  padding: 16px;
  text-align: center;
}
.code-text {
  font-size: 24px;
  font-weight: 700;
  color: #ff9a76;
  letter-spacing: 4px;
  font-family: 'SF Mono', 'Monaco', 'Menlo', monospace;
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

.edit-form :deep(.el-input__wrapper), .edit-form :deep(.el-textarea__inner), .edit-form :deep(.el-select__wrapper), .edit-form :deep(.el-input-number) {
  background: #141b22;
  box-shadow: 0 0 0 1px #2a3440 inset;
  border-radius: 8px;
}

.edit-form :deep(.el-input__wrapper:hover), .edit-form :deep(.el-textarea__inner:hover), .edit-form :deep(.el-select__wrapper:hover) {
  box-shadow: 0 0 0 1px #3a4655 inset;
}

.edit-form :deep(.el-input__wrapper.is-focus), .edit-form :deep(.el-textarea__inner:focus), .edit-form :deep(.el-select__wrapper.is-focused) {
  box-shadow: 0 0 0 1px #ff9a76 inset;
}

.edit-form :deep(.el-input__inner), .edit-form :deep(.el-textarea__inner), .edit-form :deep(.el-select__selected-item) {
  color: #e8edf2;
  background: transparent;
}

.edit-form :deep(.el-input__inner::placeholder), .edit-form :deep(.el-textarea__inner::placeholder) {
  color: #4a5a6a;
}

.edit-form :deep(.el-input-number .el-input__wrapper) {
  padding-left: 12px;
  padding-right: 36px;
}

.edit-form :deep(.el-input-number__decrease), .edit-form :deep(.el-input-number__increase) {
  background: #141b22;
  color: #8b9aab;
  border-color: #2a3440;
}

.edit-form :deep(.el-input-number__decrease:hover), .edit-form :deep(.el-input-number__increase:hover) {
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

/* ==================== 地图选点相关样式 ==================== */
.map-picker-icon {
  cursor: pointer;
  font-size: 18px;
  color: #8b9aab;
  transition: color 0.2s;
}

.map-picker-icon:hover {
  color: #ff9a76;
}

.map-container {
  width: 100%;
  height: 450px;
  background: #141b22;
  border-radius: 8px;
  overflow: hidden;
}

.dialog-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.selected-address {
  font-size: 14px;
  color: #e8edf2;
  max-width: 500px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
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

  .table-actions {
    gap: 8px;
  }

  .skeleton-header, .skeleton-row {
    gap: 8px;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }

  .commission-desc {
    max-width: 180px;
  }
}

@media (max-width: 480px) {
  .filter-grid {
    grid-template-columns: 1fr;
  }
}
</style>

<!-- ==================== 非 scoped：全局暗色适配 ==================== -->
<style>
/* ============ 抽屉 ============ */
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

.dark-drawer .el-drawer__body, .dark-drawer .el-drawer__body * {
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.dark-drawer .el-drawer__body::-webkit-scrollbar, .dark-drawer .el-drawer__body *::-webkit-scrollbar {
  width: 0 !important;
  height: 0 !important;
  display: none !important;
}

.dark-drawer .el-drawer__body .el-scrollbar__bar, .dark-drawer .el-drawer .el-scrollbar__bar {
  display: none !important;
}

.dark-drawer .edit-form, .dark-drawer .detail-wrap, .dark-drawer .edit-wrap {
  background: transparent;
}

.dark-drawer .el-input__wrapper, .dark-drawer .el-textarea__inner, .dark-drawer .el-select__wrapper, .dark-drawer .el-date-editor {
  background-color: #141b22 !important;
  box-shadow: 0 0 0 1px #2a3440 inset !important;
  border-radius: 8px;
  color: #e8edf2;
}

.dark-drawer .el-input__wrapper:hover, .dark-drawer .el-textarea__inner:hover, .dark-drawer .el-select__wrapper:hover {
  box-shadow: 0 0 0 1px #3a4655 inset !important;
}

.dark-drawer .el-input__wrapper.is-focus, .dark-drawer .el-textarea__inner:focus, .dark-drawer .el-select__wrapper.is-focused {
  box-shadow: 0 0 0 1px #ff9a76 inset !important;
}

.dark-drawer .el-input__inner, .dark-drawer .el-textarea__inner, .dark-drawer .el-select__selected-item {
  color: #e8edf2 !important;
  background: transparent !important;
}

.dark-drawer .el-input__inner::placeholder, .dark-drawer .el-textarea__inner::placeholder {
  color: #4a5a6a;
}

.dark-drawer .el-input__count, .dark-drawer .el-textarea .el-input__count {
  background: transparent !important;
}

.dark-drawer .el-input__count-inner, .dark-drawer .el-textarea .el-input__count-inner {
  background: transparent !important;
  color: #8b9aab !important;
}

.dark-drawer .el-input-number {
  background: transparent;
}

.dark-drawer .el-input-number__decrease, .dark-drawer .el-input-number__increase {
  background-color: #141b22 !important;
  color: #8b9aab;
  border-color: #2a3440;
}

.dark-drawer .el-input-number__decrease:hover, .dark-drawer .el-input-number__increase:hover {
  color: #ff9a76;
}

.dark-drawer .el-form-item__label {
  color: #8b9aab !important;
  font-size: 13px;
  font-weight: 400;
}

.dark-drawer .detail-hero {
  border-bottom: 1px solid #2a3440;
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

/* ============ 下拉面板 / 日期面板 ============ */
.el-select__popper, .el-cascader__popper, .el-picker__popper {
  --el-bg-color-overlay: #141b22;
  --el-border-color-light: #2a3440;
  --el-text-color-regular: #e8edf2;
  --el-fill-color-light: #1a222b;
  --el-text-color-secondary: #8b9aab;
  background-color: #141b22 !important;
  border-color: #2a3440 !important;
}

.el-select__popper .el-select-dropdown__item, .el-cascader__popper .el-cascader-node {
  color: #e8edf2;
}

.el-select__popper .el-select-dropdown__item.is-hovering, .el-select__popper .el-select-dropdown__item:hover, .el-cascader__popper .el-cascader-node:hover {
  background-color: #1a222b;
}

.el-select__popper .el-select-dropdown__item.is-selected, .el-cascader__popper .el-cascader-node.in-active-path {
  color: #ff9a76;
  font-weight: 500;
}

.el-picker__popper .el-date-table td, .el-picker__popper .el-date-picker__header-label, .el-picker__popper .el-month-table td, .el-picker__popper .el-year-table td {
  color: #e8edf2;
}

.el-picker__popper .el-date-table td.available:hover, .el-picker__popper .el-month-table td.available:hover, .el-picker__popper .el-year-table td.available:hover {
  color: #ff9a76;
}

.el-picker__popper .el-date-table td.current:not(.disabled) .el-date-table-cell__text, .el-picker__popper .el-month-table td.current:not(.disabled) .cell, .el-picker__popper .el-year-table td.current:not(.disabled) .cell {
  background-color: #ff9a76 !important;
  color: #fff !important;
}

.el-picker__popper .el-date-table td.today .el-date-table-cell__text {
  color: #ff9a76;
  font-weight: 600;
}

.el-picker__popper .el-date-table td.in-range .el-date-table-cell {
  background-color: rgba(255, 154, 118, 0.15);
}

.el-picker__popper .el-picker-panel__icon-btn {
  color: #8b9aab;
}

.el-picker__popper .el-picker-panel__icon-btn:hover {
  color: #ff9a76;
}

.el-picker__popper .el-date-table td.disabled .el-date-table-cell__text {
  color: #4a5a6a !important;
  background-color: transparent !important;
}

.el-picker__popper .el-date-table td.disabled .cell {
  color: #4a5a6a !important;
}

/* ============ 确认弹窗 ============ */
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

/* ============ 表格内 link 按钮 ============ */
.dark-table .el-button.is-link.el-button--primary {
  color: #6b8cff;
}

.dark-table .el-button.is-link.el-button--primary:hover {
  color: #8aa4ff;
}

.dark-table .el-button.is-link.el-button--warning {
  color: #faad14;
}

.dark-table .el-button.is-link.el-button--warning:hover {
  color: #ffc53d;
}

.dark-table .el-button.is-link.el-button--danger {
  color: #f5222d;
}

.dark-table .el-button.is-link.el-button--danger:hover {
  color: #ff4d4f;
}

.dark-table .el-button.is-link.is-disabled {
  color: #4a5a6a !important;
  opacity: 0.6;
}

/* ============ ★ 地图选点弹窗深色统一 ============ */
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

.dark-dialog .el-dialog__footer {
  background-color: #141b22 !important;
  border-top: 1px solid #2a3440;
  padding: 16px 20px !important;
}

.dark-dialog .el-button--default {
  background-color: #1a222b !important;
  border-color: #2a3440 !important;
  color: #8b9aab !important;
}

.dark-dialog .el-button--default:hover {
  background-color: #222b36 !important;
  border-color: #3a4655 !important;
  color: #ff9a76 !important;
}

.dark-dialog .el-button--primary {
  background: linear-gradient(135deg, #ff9a76, #ff7e5f) !important;
  border: none !important;
  color: #fff !important;
}

.dark-dialog .el-button--primary:hover {
  background: linear-gradient(135deg, #ff8f68, #ff6b4a) !important;
}
</style>