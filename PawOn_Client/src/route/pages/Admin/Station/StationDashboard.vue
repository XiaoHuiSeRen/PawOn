<template>
  <!-- 页面标题 -->
  <div class="page-header">
    <div class="page-header-left">
      <h1 class="page-title">{{ stationName }}</h1>
      <p class="page-desc">欢迎回来，{{ adminName }} · 本站数据总览</p>
    </div>
    <div class="page-header-right">
      <el-tag type="info" effect="plain" size="small">
        <el-icon><InfoFilled /></el-icon>
        数据范围：本站
      </el-tag>
    </div>
  </div>

  <!-- 数据卡片区 -->
  <el-row :gutter="20" class="stat-row">
    <el-col :xs="24" :sm="8" :md="8" v-for="item in statCards" :key="item.key">
      <el-card class="stat-card" shadow="hover" :body-style="{ padding: '20px' }">
        <div class="stat-content">
          <div
              class="stat-icon"
              :style="{ background: item.bgColor, color: item.iconColor }"
          >
            <el-icon :size="28">
              <component :is="item.icon" />
            </el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">{{ item.label }}</div>
            <div class="stat-value">
              <template v-if="statsLoading">
                <el-icon class="is-loading"><Loading /></el-icon>
              </template>
              <template v-else>
                {{ item.value }}
                <span class="stat-unit">{{ item.unit }}</span>
              </template>
            </div>
          </div>
        </div>
      </el-card>
    </el-col>
  </el-row>

  <!-- 图表区第一行 -->
  <el-row :gutter="20" class="chart-row">
    <el-col :xs="24" :lg="16">
      <el-card class="chart-card" shadow="hover" v-loading="trendLoading">
        <template #header>
          <div class="card-header">
            <span class="card-title">近 7 日救助 / 领养趋势</span>
            <el-radio-group v-model="trendPeriod" size="small">
              <el-radio-button label="week">本周</el-radio-button>
              <el-radio-button label="month">本月</el-radio-button>
            </el-radio-group>
          </div>
        </template>
        <div ref="trendChartRef" class="chart-box"></div>
      </el-card>
    </el-col>

    <el-col :xs="24" :lg="8">
      <el-card class="chart-card" shadow="hover" v-loading="pieLoading">
        <template #header>
          <div class="card-header">
            <span class="card-title">本站动物种类分布</span>
          </div>
        </template>
        <div ref="pieChartRef" class="chart-box"></div>
      </el-card>
    </el-col>
  </el-row>

  <!-- 图表区第二行（仅保留最近领养申请，占满整行） -->
  <el-row :gutter="20" class="chart-row">
    <el-col :xs="24">
      <el-card class="chart-card" shadow="hover" v-loading="adoptionLoading">
        <template #header>
          <div class="card-header">
            <span class="card-title">最近领养申请</span>
            <el-link type="primary" :underline="false">查看全部</el-link>
          </div>
        </template>
        <el-table
            :data="recentAdoptions"
            style="width: 100%"
            size="default"
            class="dark-table"
            height="320"
        >
          <el-table-column prop="applicant" label="申请人" min-width="100" />
          <el-table-column prop="animalName" label="动物" min-width="100" show-overflow-tooltip />
          <el-table-column prop="animalType" label="种类" min-width="80" align="center">
            <template #default="{ row }">
              {{ toAnimalTypeCn(row.animalType) }}
            </template>
          </el-table-column>
          <el-table-column prop="applicationDate" label="申请时间" min-width="170">
            <template #default="{ row }">
              {{ formatDateTime(row.applicationDate) }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" min-width="90" align="center">
            <template #default="{ row }">
              <span
                  class="status-text"
                  :class="adoptionStatusMap[row.status]?.type ?? 'info'"
              >
                {{ adoptionStatusMap[row.status]?.text ?? row.status }}
              </span>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-col>
  </el-row>

  <!-- 图表区第三行 -->
  <el-row :gutter="20" class="chart-row">
    <el-col :xs="24">
      <el-card class="chart-card" shadow="hover" v-loading="donationLoading">
        <template #header>
          <div class="card-header">
            <span class="card-title">最近捐赠记录</span>
            <el-link type="primary" :underline="false">查看全部</el-link>
          </div>
        </template>
        <el-table
            :data="recentDonations"
            style="width: 100%"
            size="default"
            class="dark-table"
            height="360"
        >
          <el-table-column prop="donorName" label="捐赠人" min-width="120">
            <template #default="{ row }">
              {{ row.anonymous ? '匿名' : (row.donorName || '-') }}
            </template>
          </el-table-column>
          <el-table-column prop="amount" label="金额" min-width="120" align="center">
            <template #default="{ row }">
              <span class="donation-amount">¥ {{ formatAmount(row.amount) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="purpose" label="用途" min-width="180" show-overflow-tooltip>
            <template #default="{ row }">
              {{ formatPurpose(row.purpose) }}
            </template>
          </el-table-column>
          <el-table-column prop="paymentStatus" label="支付状态" min-width="110" align="center">
            <template #default="{ row }">
              <span
                  class="status-text"
                  :class="paymentStatusMap[row.paymentStatus]?.type ?? 'info'"
              >
                {{ paymentStatusMap[row.paymentStatus]?.text ?? row.paymentStatus }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="捐赠时间" min-width="170">
            <template #default="{ row }">
              {{ formatDateTime(row.createdAt) }}
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-col>
  </el-row>
</template>

<script lang="ts" setup>
import { ref, reactive, onMounted, onBeforeUnmount, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import {
  Postcard,
  DocumentChecked,
  Money,
  Loading,
  InfoFilled
} from '@element-plus/icons-vue'
import {
  getStationNameAndId,
  getRegisteredAnimals,
  getMonthlyAdoptions,
  getTotalDonations,
  getTrendData,
  getSpeciesDistribution,
  getAdoptionApplications,
  getDonationList
} from '@/api/StationAdmin.ts'
import type {
  TrendDto,
  SpeciesDistributionDto,
  AdoptionApplicationDto,
  DonationFilterVo,
  DonationOrder
} from '@/types/StationAdmin.ts'

defineOptions({ name: 'StationDashboard' })

// ==================== 管理员信息 ====================
const adminName = ref(
    localStorage.getItem('station_admin_name') ||
    localStorage.getItem('station_phone') ||
    '管理员'
)

// ==================== 救助站名称 ====================
const stationName = ref('本站仪表盘')
const stationId = ref<number | null>(null)

async function loadStationName() {
  try {
    const res = await getStationNameAndId()
    if (res?.name) {
      stationName.value = res.name
      stationId.value = res.id
      localStorage.setItem('station_name', res.name)
      localStorage.setItem('station_id', String(res.id))
    }
  } catch (e) {
    console.warn('获取救助站名称失败', e)
  }
}

// ==================== 动物种类英文 → 中文映射 ====================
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

// ==================== 数据卡片 ====================
const statsLoading = ref(false)

interface StatCard {
  key: string
  label: string
  value: number
  unit: string
  icon: any
  bgColor: string
  iconColor: string
}

const statCards = reactive<StatCard[]>([
  {
    key: 'animals',
    label: '本站待领养动物',
    value: 0,
    unit: '只',
    icon: Postcard,
    bgColor: 'rgba(255, 154, 118, 0.15)',
    iconColor: '#ff9a76'
  },
  {
    key: 'adoptions',
    label: '本月领养',
    value: 0,
    unit: '次',
    icon: DocumentChecked,
    bgColor: 'rgba(107, 140, 255, 0.15)',
    iconColor: '#6b8cff'
  },
  {
    key: 'donations',
    label: '捐赠总额',
    value: 0,
    unit: '元',
    icon: Money,
    bgColor: 'rgba(82, 196, 26, 0.15)',
    iconColor: '#52c41a'
  }
])

async function loadStatCards() {
  statsLoading.value = true
  const id = stationId.value ?? undefined

  const [animalsRes, adoptionsRes, donationsRes] = await Promise.allSettled([
    getRegisteredAnimals('Station', id as number | undefined),
    getMonthlyAdoptions('Station', id as number | undefined),
    id != null ? getTotalDonations(id) : Promise.resolve(0)
  ])

  if (animalsRes.status === 'fulfilled') {
    const v = animalsRes.value
    statCards[0]!.value = typeof v === 'number' ? v : Number(v) || 0
  }

  if (adoptionsRes.status === 'fulfilled') {
    const v = adoptionsRes.value
    statCards[1]!.value = typeof v === 'number' ? v : Number(v) || 0
  }

  if (donationsRes.status === 'fulfilled') {
    const v = donationsRes.value
    statCards[2]!.value = typeof v === 'number' ? v : Number(v) || 0
  }

  statsLoading.value = false
}

// ==================== 图表 refs ====================
const trendChartRef = ref<HTMLDivElement>()
const pieChartRef = ref<HTMLDivElement>()

let trendChart: echarts.ECharts | null = null
let pieChart: echarts.ECharts | null = null

const trendPeriod = ref<'week' | 'month'>('week')
const trendLoading = ref(false)
const pieLoading = ref(false)
const adoptionLoading = ref(false)
const donationLoading = ref(false)

// ==================== 暗色主题常量 ====================
const DARK = {
  textPrimary: '#e8edf2',
  textSecondary: '#8b9aab',
  border: '#2a3440',
  splitLine: '#1f2832',
  tooltipBg: 'rgba(20, 27, 34, 0.95)',
  tooltipBorder: '#2a3440',
  accent: '#ff9a76',
  accent2: '#6b8cff'
}

// ==================== 折线图 ====================
async function loadTrendChart() {
  trendLoading.value = true
  try {
    const data: TrendDto = await getTrendData(
        trendPeriod.value,
        stationId.value ?? undefined
    )

    if (!trendChartRef.value) return
    if (!trendChart) {
      trendChart = echarts.init(trendChartRef.value)
    }

    trendChart.setOption({
      tooltip: {
        trigger: 'axis',
        backgroundColor: DARK.tooltipBg,
        borderColor: DARK.tooltipBorder,
        textStyle: { color: DARK.textPrimary }
      },
      legend: {
        data: ['救助数量', '领养数量'],
        right: 0,
        top: 0,
        icon: 'circle',
        textStyle: { color: DARK.textSecondary, fontSize: 12 }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top: '15%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: data?.xAxis ?? [],
        axisLine: { lineStyle: { color: DARK.border } },
        axisLabel: { color: DARK.textSecondary, fontSize: 12 },
        axisTick: { show: false }
      },
      yAxis: {
        type: 'value',
        axisLine: { show: false },
        axisTick: { show: false },
        axisLabel: { color: DARK.textSecondary, fontSize: 12 },
        splitLine: { lineStyle: { color: DARK.splitLine, type: 'dashed' } }
      },
      series: [
        {
          name: '救助数量',
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 8,
          data: data?.rescued ?? [],
          lineStyle: { color: DARK.accent, width: 3 },
          itemStyle: { color: DARK.accent, borderColor: '#141b22', borderWidth: 2 },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(255, 154, 118, 0.35)' },
              { offset: 1, color: 'rgba(255, 154, 118, 0.02)' }
            ])
          }
        },
        {
          name: '领养数量',
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 8,
          data: data?.adopted ?? [],
          lineStyle: { color: DARK.accent2, width: 3 },
          itemStyle: { color: DARK.accent2, borderColor: '#141b22', borderWidth: 2 },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(107, 140, 255, 0.35)' },
              { offset: 1, color: 'rgba(107, 140, 255, 0.02)' }
            ])
          }
        }
      ]
    })
  } catch (e: any) {
    ElMessage.error(e?.message || '获取趋势数据失败')
  } finally {
    trendLoading.value = false
  }
}

// ==================== 饼图 ====================
async function loadPieChart() {
  if (stationId.value == null) return
  pieLoading.value = true
  try {
    const list: SpeciesDistributionDto[] = await getSpeciesDistribution(stationId.value)

    const pieData = (list ?? []).map((item) => ({
      name: toAnimalTypeCn(item.animalType),
      value: item.value,
      itemStyle: { color: item.color }
    }))

    if (!pieChartRef.value) return
    if (!pieChart) {
      pieChart = echarts.init(pieChartRef.value)
    }

    pieChart.setOption({
      tooltip: {
        trigger: 'item',
        backgroundColor: DARK.tooltipBg,
        borderColor: DARK.tooltipBorder,
        textStyle: { color: DARK.textPrimary },
        formatter: '{b}: {c} 只 ({d}%)'
      },
      legend: {
        orient: 'vertical',
        right: 0,
        top: 'center',
        icon: 'circle',
        textStyle: { color: DARK.textSecondary, fontSize: 12 }
      },
      series: [
        {
          name: '动物种类',
          type: 'pie',
          radius: ['50%', '75%'],
          center: ['38%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 8,
            borderColor: '#141b22',
            borderWidth: 3
          },
          label: { show: false },
          labelLine: { show: false },
          data: pieData
        }
      ]
    })
  } catch (e: any) {
    ElMessage.error(e?.message || '获取种类分布失败')
  } finally {
    pieLoading.value = false
  }
}

// ==================== 最近领养申请 ====================
const recentAdoptions = ref<AdoptionApplicationDto[]>([])

const adoptionStatusMap: Record<string, { text: string; type: 'warning' | 'success' | 'danger' | 'info' }> = {
  pending: { text: '待审核', type: 'warning' },
  passed: { text: '已通过', type: 'success' },
  rejected: { text: '已拒绝', type: 'danger' },
  canceled: { text: '已取消', type: 'info' },
  PENDING: { text: '待审核', type: 'warning' },
  PASSED: { text: '已通过', type: 'success' },
  REJECTED: { text: '已拒绝', type: 'danger' },
  CANCELED: { text: '已取消', type: 'info' }
}

async function loadRecentAdoptions() {
  if (stationId.value == null) return
  adoptionLoading.value = true
  try {
    const res: AdoptionApplicationDto[] = await getAdoptionApplications(stationId.value)
    // 只取最近 5 条
    recentAdoptions.value = (res ?? []).slice(0, 5)
  } catch (e: any) {
    ElMessage.error(e?.message || '获取领养申请失败')
  } finally {
    adoptionLoading.value = false
  }
}

// ==================== 最近捐赠记录 ====================
const recentDonations = ref<DonationOrder[]>([])

const paymentStatusMap: Record<string, { text: string; type: 'warning' | 'success' | 'danger' | 'info' }> = {
  paid: { text: '已支付', type: 'success' },
  unpaid: { text: '待支付', type: 'warning' },
  failed: { text: '支付失败', type: 'danger' },
  refunded: { text: '已退款', type: 'info' },
  PAID: { text: '已支付', type: 'success' },
  UNPAID: { text: '待支付', type: 'warning' },
  FAILED: { text: '支付失败', type: 'danger' },
  REFUNDED: { text: '已退款', type: 'info' }
}

async function loadRecentDonations() {
  if (stationId.value == null) return
  donationLoading.value = true
  try {
    const params: DonationFilterVo = {
      stationId: stationId.value,
      pageNum: 1,
      pageSize: 5
    }
    const res: DonationOrder[] = await getDonationList(params)
    recentDonations.value = res ?? []
  } catch (e: any) {
    ElMessage.error(e?.message || '获取捐赠记录失败')
  } finally {
    donationLoading.value = false
  }
}

// ==================== 生命周期 ====================
function resizeCharts() {
  trendChart?.resize()
  pieChart?.resize()
}

onMounted(async () => {
  // 1. 先获取救助站名称和 id（后续接口依赖 id）
  await loadStationName()

  // 2. 数据卡片（依赖 stationId）
  loadStatCards()

  // 3. 图表与表格
  nextTick(() => {
    loadTrendChart()
    loadPieChart()
    loadRecentAdoptions()
    loadRecentDonations()
    window.addEventListener('resize', resizeCharts)
    window.addEventListener('layout-resize', resizeCharts)
  })
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts)
  window.removeEventListener('layout-resize', resizeCharts)

  trendChart?.dispose()
  pieChart?.dispose()
  trendChart = null
  pieChart = null
})

watch(trendPeriod, () => {
  loadTrendChart()
})
</script>

<style scoped>
/* ==================== 页面标题 ==================== */
.page-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 24px;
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

/* ==================== 数据卡片 ==================== */
.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 16px;
  border: 1px solid #2a3440;
  background: #141b22;
  transition: all 0.3s ease;
  margin-bottom: 20px;
}

.stat-card :deep(.el-card__body) {
  background: #141b22;
}

.stat-card:hover {
  transform: translateY(-4px);
  border-color: #ff9a76;
  box-shadow: 0 12px 32px rgba(255, 154, 118, 0.12) !important;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
  min-width: 0;
}

.stat-label {
  font-size: 13px;
  color: #8b9aab;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #e8edf2;
  line-height: 1.2;
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.stat-unit {
  font-size: 12px;
  font-weight: 400;
  color: #8b9aab;
}

.stat-value .is-loading {
  animation: rotating 1.4s linear infinite;
  color: #8b9aab;
}

@keyframes rotating {
  from { transform: rotate(0); }
  to { transform: rotate(360deg); }
}

/* ==================== 图表卡片 ==================== */
.chart-row {
  margin-bottom: 20px;
}

.chart-card {
  border-radius: 16px;
  border: 1px solid #2a3440;
  background: #141b22;
  margin-bottom: 20px;
}

.chart-card :deep(.el-card__header) {
  background: #141b22;
  border-bottom: 1px solid #2a3440;
  padding: 16px 20px;
}

.chart-card :deep(.el-card__body) {
  background: #141b22;
  padding: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #e8edf2;
}

.chart-box {
  width: 100%;
  height: 320px;
}

.chart-card :deep(.el-radio-button__inner) {
  background: #1a222b;
  border-color: #2a3440;
  color: #8b9aab;
  box-shadow: none;
}

.chart-card :deep(.el-radio-button__inner:hover) {
  color: #ff9a76;
}

.chart-card :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: rgba(255, 154, 118, 0.15);
  border-color: #ff9a76;
  color: #ff9a76;
  box-shadow: none;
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
  padding: 14px 0;
}

.dark-table :deep(.el-table__header th) {
  background: transparent !important;
  color: #8b9aab;
  font-weight: 500;
  padding: 14px 0;
}

.dark-table :deep(.el-table__body tr:hover > td) {
  background: rgba(255, 255, 255, 0.04) !important;
}

.donation-amount {
  font-size: 14px;
  font-weight: 600;
  color: #52c41a;
  font-family: 'SF Mono', 'Monaco', 'Menlo', monospace;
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

.chart-card :deep(.el-link) {
  --el-link-text-color: #ff9a76;
  --el-link-hover-text-color: #ffb08e;
}

@media (max-width: 768px) {
  .stat-value {
    font-size: 20px;
  }

  .chart-box {
    height: 260px;
  }

  .page-title {
    font-size: 18px;
  }

  .page-header-right {
    display: none;
  }
}
</style>