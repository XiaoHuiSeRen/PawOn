<template>
  <!-- 页面标题 -->
  <div class="page-header">
    <div class="page-header-left">
      <h1 class="page-title">平台仪表盘</h1>
      <p class="page-desc">欢迎回来，{{ adminName }} · 全平台数据总览</p>
    </div>
    <div class="page-header-right">
      <el-tag type="info" effect="plain" size="small">
        <el-icon><InfoFilled /></el-icon>
        数据范围：全平台
      </el-tag>
    </div>
  </div>

  <!-- 数据卡片区 -->
  <el-row :gutter="20" class="stat-row">
    <el-col :xs="24" :sm="12" :md="6" v-for="item in statCards" :key="item.key">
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
            <span class="card-title">近 7 日全平台救助趋势</span>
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
            <span class="card-title">全平台动物种类分布</span>
          </div>
        </template>
        <div ref="pieChartRef" class="chart-box"></div>
      </el-card>
    </el-col>
  </el-row>

  <!-- 图表区第二行 -->
  <el-row :gutter="20" class="chart-row">
    <el-col :xs="24" :lg="12">
      <el-card class="chart-card" shadow="hover" v-loading="barLoading">
        <template #header>
          <div class="card-header">
            <span class="card-title">各救助站动物数量对比</span>
            <span class="card-hint">
              共 {{ barTotal }} 个站 · 滚轮或拖动查看更多
            </span>
          </div>
        </template>
        <div ref="barChartRef" class="chart-box"></div>
      </el-card>
    </el-col>

    <el-col :xs="24" :lg="12">
      <el-card class="chart-card" shadow="hover" v-loading="adoptionLoading">
        <template #header>
          <div class="card-header">
            <span class="card-title">最近领养申请（全平台）</span>
            <el-link type="primary" :underline="false">
              <RouterLink to="/admin/platform/adoption">
                查看全部
              </RouterLink>
            </el-link>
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
      <el-card class="chart-card" shadow="hover" v-loading="stationAppLoading">
        <template #header>
          <div class="card-header">
            <span class="card-title">最近救助站入驻申请</span>
            <el-link type="primary" :underline="false">
              <RouterLink to="/admin/platform/station">
                查看全部
              </RouterLink>
            </el-link>
          </div>
        </template>
        <el-table
            :data="recentStationApplications"
            style="width: 100%"
            size="default"
            class="dark-table"
            height="360"
        >
          <el-table-column prop="name" label="救助站" min-width="180" show-overflow-tooltip />
          <el-table-column prop="applicant" label="申请人" min-width="120" />
          <el-table-column prop="mode" label="申请类型" min-width="120" align="center">
            <template #default="{ row }">
              <span
                  class="status-text"
                  :class="stationModeTagMap[row.mode]?.type ?? 'info'"
              >
                {{ stationModeMap[row.mode] ?? row.mode ?? '-' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="city" label="城市" min-width="100" />
          <el-table-column prop="createAt" label="申请时间" min-width="170">
            <template #default="{ row }">
              {{ formatDateTime(row.createAt) }}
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
  User,
  House,
  DocumentChecked,
  Loading,
  InfoFilled
} from '@element-plus/icons-vue'

import {
  getRegisteredAnimals,
  getAllUsers,
  getShelterCount,
  getMonthlyAdoptions,
  getTrendData,
  getSpeciesDistribution,
  getStationAnimalCount,
  getAdoptionApplications,
  getStationApplications
} from '@/api/PlatFormAdmin.ts'

import {
  type TrendDto,
  type SpeciesDistributionDto,
  type StationAnimalCountDto,
  type AdoptionApplicationDto
} from '@/types/PlatFormAdmin.ts'

// 本地适配后端实际返回（name 字段）
interface StationApplicationRow {
  id: number
  name: string
  applicant: string
  mode: string
  city: string
  status: string
  createAt: string
}

defineOptions({ name: 'PlatformDashboard' })

// ==================== 管理员信息 ====================
const adminName = ref(localStorage.getItem('admin_phone') || '管理员')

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
    label: '全平台待领养动物',
    value: 0,
    unit: '只',
    icon: Postcard,
    bgColor: 'rgba(255, 154, 118, 0.15)',
    iconColor: '#ff9a76'
  },
  {
    key: 'users',
    label: '全平台注册用户',
    value: 0,
    unit: '人',
    icon: User,
    bgColor: 'rgba(107, 140, 255, 0.15)',
    iconColor: '#6b8cff'
  },
  {
    key: 'stations',
    label: '合作救助站',
    value: 0,
    unit: '个',
    icon: House,
    bgColor: 'rgba(82, 196, 26, 0.15)',
    iconColor: '#52c41a'
  },
  {
    key: 'adoptions',
    label: '全平台本月领养',
    value: 0,
    unit: '次',
    icon: DocumentChecked,
    bgColor: 'rgba(250, 173, 20, 0.15)',
    iconColor: '#faad14'
  }
])

async function loadStatCards() {
  statsLoading.value = true
  try {
    const [animals, users, stations, adoptions] = await Promise.all([
      getRegisteredAnimals(),
      getAllUsers(),
      getShelterCount(),
      getMonthlyAdoptions()
    ])

    statCards[0]!.value = animals ?? 0
    statCards[1]!.value = users ?? 0
    statCards[2]!.value = stations ?? 0
    statCards[3]!.value = adoptions ?? 0
  } catch (e: any) {
    ElMessage.error(e?.message || '获取统计数据失败')
  } finally {
    statsLoading.value = false
  }
}

// ==================== 图表 refs ====================
const trendChartRef = ref<HTMLDivElement>()
const pieChartRef = ref<HTMLDivElement>()
const barChartRef = ref<HTMLDivElement>()

let trendChart: echarts.ECharts | null = null
let pieChart: echarts.ECharts | null = null
let barChart: echarts.ECharts | null = null

const trendPeriod = ref<'week' | 'month'>('week')
const trendLoading = ref(false)
const pieLoading = ref(false)
const barLoading = ref(false)
const adoptionLoading = ref(false)
const stationAppLoading = ref(false)

const barTotal = ref(0)
const BAR_VISIBLE_COUNT = 6
let barStartValue = 0

// ==================== 暗色主题常量 ====================
const DARK = {
  textPrimary: '#e8edf2',
  textSecondary: '#8b9aab',
  border: '#2a3440',
  splitLine: '#1f2832',
  tooltipBg: 'rgba(20, 27, 34, 0.95)',
  tooltipBorder: '#2a3440',
  accent: '#ff9a76',
  accent2: '#6b8cff',
  success: '#52c41a',
  warning: '#faad14'
}

// ==================== 折线图 ====================
async function loadTrendChart() {
  trendLoading.value = true
  try {
    const data: TrendDto = await getTrendData(trendPeriod.value)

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
        data: data.xAxis ?? [],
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
          data: data.rescued ?? [],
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
          data: data.adopted ?? [],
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
  pieLoading.value = true
  try {
    const data: SpeciesDistributionDto[] = await getSpeciesDistribution()

    if (!pieChartRef.value) return
    if (!pieChart) {
      pieChart = echarts.init(pieChartRef.value)
    }

    const pieData = (data ?? []).map((item) => ({
      name: toAnimalTypeCn(item.animalType),
      value: item.value,
      itemStyle: { color: item.color || '#8b9aab' }
    }))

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

// ==================== 横向条形图 ====================
async function loadBarChart() {
  barLoading.value = true
  try {
    const data: StationAnimalCountDto[] = await getStationAnimalCount()

    if (!barChartRef.value) return

    const sorted = [...(data ?? [])].sort((a, b) => b.animalCount - a.animalCount)
    const yData = sorted.map((item) => item.stationName)
    const seriesData = sorted.map((item) => item.animalCount)
    barTotal.value = sorted.length

    barStartValue = 0

    if (!barChart) {
      barChart = echarts.init(barChartRef.value)
    }

    const total = sorted.length
    const needScroll = total > BAR_VISIBLE_COUNT

    const dataZoom = needScroll
        ? [
          {
            type: 'inside',
            yAxisIndex: 0,
            startValue: 0,
            endValue: BAR_VISIBLE_COUNT - 1,
            zoomLock: true,
            orient: 'vertical',
            zoomOnMouseWheel: false,
            moveOnMouseWheel: false,
            moveOnMouseMove: true
          }
        ]
        : []

    barChart.setOption({
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' },
        backgroundColor: DARK.tooltipBg,
        borderColor: DARK.tooltipBorder,
        textStyle: { color: DARK.textPrimary },
        formatter: (params: any) => {
          const p = Array.isArray(params) ? params[0] : params
          return `${p.name}<br/>动物数量：<b>${p.value}</b> 只`
        }
      },
      grid: {
        left: 10,
        right: 40,
        bottom: 10,
        top: 10,
        containLabel: true
      },
      dataZoom,
      yAxis: {
        type: 'category',
        data: yData,
        axisLine: { show: false },
        axisTick: { show: false },
        axisLabel: {
          color: DARK.textSecondary,
          fontSize: 12,
          formatter: (value: string) => {
            return value.length > 8 ? value.slice(0, 8) + '…' : value
          }
        }
      },
      xAxis: {
        type: 'value',
        axisLine: { show: false },
        axisTick: { show: false },
        axisLabel: { color: DARK.textSecondary, fontSize: 12 },
        splitLine: { lineStyle: { color: DARK.splitLine, type: 'dashed' } }
      },
      series: [
        {
          name: '动物数量',
          type: 'bar',
          barWidth: 16,
          data: seriesData,
          itemStyle: {
            borderRadius: [0, 8, 8, 0],
            color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
              { offset: 0, color: '#ff7e5f' },
              { offset: 1, color: '#ff9a76' }
            ])
          },
          label: {
            show: true,
            position: 'right',
            color: DARK.textPrimary,
            fontSize: 12,
            formatter: '{c}'
          }
        }
      ]
    })

    barChart.resize()
    bindBarWheel(needScroll, total)
  } catch (e: any) {
    ElMessage.error(e?.message || '获取救助站数据失败')
  } finally {
    barLoading.value = false
  }
}

function bindBarWheel(needScroll: boolean, total: number) {
  const el = barChartRef.value
  if (!el) return

  if (!needScroll) {
    if ((el as any).__wheelHandler) {
      el.removeEventListener('wheel', (el as any).__wheelHandler)
      ;(el as any).__wheelHandler = null
    }
    return
  }

  if ((el as any).__wheelHandler) return

  const maxStart = total - BAR_VISIBLE_COUNT

  const handler = (e: WheelEvent) => {
    e.preventDefault()
    e.stopPropagation()

    const step = e.deltaY > 0 ? 1 : -1
    barStartValue = Math.max(0, Math.min(maxStart, barStartValue + step))

    barChart?.dispatchAction({
      type: 'dataZoom',
      startValue: barStartValue,
      endValue: barStartValue + BAR_VISIBLE_COUNT - 1
    })
  }

  el.addEventListener('wheel', handler, { passive: false })
  ;(el as any).__wheelHandler = handler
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
  CANCELED: { text: '已取消', type: 'info' },
  '待审核': { text: '待审核', type: 'warning' },
  '已通过': { text: '已通过', type: 'success' },
  '已拒绝': { text: '已拒绝', type: 'danger' },
  '已取消': { text: '已取消', type: 'info' }
}

async function loadRecentAdoptions() {
  adoptionLoading.value = true
  try {
    const data: AdoptionApplicationDto[] = await getAdoptionApplications()
    recentAdoptions.value = (data ?? []).slice(0, 7)
  } catch (e: any) {
    ElMessage.error(e?.message || '获取领养申请失败')
  } finally {
    adoptionLoading.value = false
  }
}

// ==================== 最近救助站申请 ====================
const recentStationApplications = ref<StationApplicationRow[]>([])

const stationStatusMap: Record<string, { text: string; type: 'warning' | 'success' | 'danger' | 'info' }> = {
  pending: { text: '待审核', type: 'warning' },
  passed: { text: '已通过', type: 'success' },
  rejected: { text: '已拒绝', type: 'danger' },
  canceled: { text: '已取消', type: 'info' },
  PENDING: { text: '待审核', type: 'warning' },
  PASSED: { text: '已通过', type: 'success' },
  REJECTED: { text: '已拒绝', type: 'danger' },
  CANCELED: { text: '已取消', type: 'info' },
  '待审核': { text: '待审核', type: 'warning' },
  '已通过': { text: '已通过', type: 'success' },
  '已拒绝': { text: '已拒绝', type: 'danger' },
  '已取消': { text: '已取消', type: 'info' }
}

const stationModeMap: Record<string, string> = {
  join: '加入申请',
  ceate: '创建申请',
  JOIN: '加入申请',
  CEATE: '创建申请'
}

const stationModeTagMap: Record<string, { type: 'primary' | 'success' | 'warning' | 'info' | 'danger' }> = {
  join: { type: 'success' },
  ceate: { type: 'warning' },
  JOIN: { type: 'success' },
  CEATE: { type: 'warning' }
}

async function loadStationApplications() {
  stationAppLoading.value = true
  try {
    const data: any[] = await getStationApplications()
    recentStationApplications.value = (data ?? []).slice(0, 8).map((item) => ({
      id: item.id,
      name: item.name,
      applicant: item.applicant,
      mode: item.mode,
      city: item.city,
      status: item.status,
      createAt: item.createAt
    }))
  } catch (e: any) {
    ElMessage.error(e?.message || '获取救助站申请失败')
  } finally {
    stationAppLoading.value = false
  }
}

// ==================== 生命周期 ====================
function resizeCharts() {
  trendChart?.resize()
  pieChart?.resize()
  barChart?.resize()
}

onMounted(() => {
  nextTick(() => {
    loadTrendChart()
    loadPieChart()
    loadBarChart()
    loadRecentAdoptions()
    loadStationApplications()
    window.addEventListener('resize', resizeCharts)
    window.addEventListener('layout-resize', resizeCharts)
  })

  loadStatCards()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts)
  window.removeEventListener('layout-resize', resizeCharts)

  const el = barChartRef.value
  if (el && (el as any).__wheelHandler) {
    el.removeEventListener('wheel', (el as any).__wheelHandler)
    ;(el as any).__wheelHandler = null
  }

  trendChart?.dispose()
  pieChart?.dispose()
  barChart?.dispose()
  trendChart = null
  pieChart = null
  barChart = null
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

a {
  color: #ff9a76;
  text-decoration: none;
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

.card-hint {
  font-size: 12px;
  color: #8b9aab;
  font-weight: 400;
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

/* 各种状态对应的文字颜色 */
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