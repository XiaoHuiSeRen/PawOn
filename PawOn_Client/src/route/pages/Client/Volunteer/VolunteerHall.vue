<template>
  <!-- 根容器改为 flex 列布局，高度撑满 -->
  <div class="hall-view-wrapper">
    <div class="hall-view">
      <!-- 头部定位与搜索 (固定不滚动) -->
      <div class="hall-header">
        <div class="location" @click="handleRefreshLocation" title="点击重新定位">
          <el-icon><Location /></el-icon>
          <span>
            {{ locationText || '定位中...' }}
          </span>
        </div>
        <div class="search-box">
          <el-icon><Search /></el-icon>
          <input
              v-model="query.taskName"
              type="text"
              placeholder="搜索任务、标题..."
              class="search-input"
              @input="handleSearchDebounced"
          />
        </div>
      </div>

      <!-- 分类 Tab (固定不滚动) -->
      <div class="tab-bar">
        <div
            v-for="tab in typeTabs"
            :key="tab.value"
            class="tab-item"
            :class="{ active: query.taskType === tab.value }"
            @click="handleTypeChange(tab.value)"
        >
          {{ tab.label }}
        </div>
      </div>

      <!-- 任务列表 (唯一滚动区域) -->
      <div class="list-container" v-loading="initialLoading">
        <!-- 点击卡片跳转详情页 -->
        <div class="task-card" v-for="task in taskList" :key="task.id" @click="goToDetail(task)">
          <div class="card-header">
            <div class="tag" :class="getTagClass(task.type)">
              {{ task.type || '其他' }}
            </div>
            <div class="publisher">{{ task.publisherName || '爪安' }}</div>
          </div>

          <div class="card-title">{{ task.title }}</div>
          <div class="card-desc">{{ task.description }}</div>

          <div class="card-location">
            <el-icon><Location /></el-icon>
            <span>{{ task.location || '-' }}</span>
          </div>

          <div class="card-footer">
            <div class="info-left">
              <span><el-icon><Clock /></el-icon> {{ formatTime(task.deadline) }}</span>
              <span><el-icon><User /></el-icon> {{ task.applicantCount ?? 0 }}/{{ task.needCount ?? 1 }}人</span>
            </div>
            <div class="info-right">
              <span class="reward">+{{ task.reward ?? 0 }}</span> 积分
            </div>
          </div>
        </div>

        <!-- 底部加载状态提示 -->
        <div class="scroll-footer" v-if="!initialLoading">
          <template v-if="loadingMore">
            <el-icon class="is-loading footer-icon"><Loading /></el-icon>
            <span class="footer-text">加载中...</span>
          </template>
          <template v-else-if="noMore && taskList.length > 0">
            <span class="footer-text">— 已经到底啦 —</span>
          </template>
          <template v-else-if="taskList.length === 0">
            <span class="footer-text">暂无符合条件的任务</span>
          </template>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Location, Search, Clock, User, Loading } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

import { getTaskList } from '@/api/VolunteerSide.ts'
import type { VolunteerUserListQuery, TaskVo } from '@/types/VolunteerSide.ts'

defineOptions({ name: 'VolunteerHall' })

const router = useRouter()

// ==================== 映射与配置 ====================
const typeTabs = [
  { label: '全部', value: '' },
  { label: '日常照料', value: '日常照料' },
  { label: '宣传推广', value: '宣传推广' },
  { label: '拍摄记录', value: '拍摄记录' },
  { label: '活动策划', value: '活动策划' },
  { label: '运输接送', value: '运输接送' },
  { label: '技术支持', value: '技术支持' },
  { label: '领养回访', value: '领养回访' },
  { label: '物资募集', value: '物资募集' }
]

function getTagClass(type?: string) {
  const map: Record<string, string> = {
    '日常照料': 'tag-care',
    '宣传推广': 'tag-promotion',
    '拍摄记录': 'tag-shooting',
    '活动策划': 'tag-planning',
    '运输接送': 'tag-transport',
    '技术支持': 'tag-tech',
    '领养回访': 'tag-followup',
    '物资募集': 'tag-materials'
  }
  return map[type || ''] || 'tag-other'
}

const formatTime = (time?: string) => {
  if (!time) return '-'
  const d = dayjs(time)
  return d.isValid() ? d.format('MM月DD日 HH:mm') : time
}

// ==================== 数据与分页 ====================
const taskList = ref<TaskVo[]>([])
const initialLoading = ref(false)
const loadingMore = ref(false)
const noMore = ref(false)

const query = reactive<VolunteerUserListQuery>({
  taskName: '',
  taskType: '',
  pageNum: 1,
  pageSize: 10
})

async function fetchTaskList(isRefresh = false) {
  if (isRefresh) {
    initialLoading.value = true
    query.pageNum = 1
    noMore.value = false
  } else {
    loadingMore.value = true
  }

  try {
    const res: any = await getTaskList(query)
    let records: TaskVo[] = Array.isArray(res) ? res : (res.records ?? res.rows ?? res.list ?? res.data?.records ?? res.data?.list ?? [])
    const total = res.total ?? res.data?.total ?? records.length

    // ★ 核心排序逻辑：如果存在用户定位，将匹配区县和城市的任务置顶
    records = sortTasksByLocation(records)

    if (isRefresh) {
      taskList.value = records
    } else {
      taskList.value = [...taskList.value, ...records]
    }

    if (records.length < query.pageSize! || taskList.value.length >= total) {
      noMore.value = true
    }

    await nextTick()
    if (isRefresh) {
      detachTableScroll()
      attachTableScroll()
    }
  } catch (error: any) {
    ElMessage.error(error?.message || '获取任务列表失败')
    if (!isRefresh) {
      query.pageNum!--
    }
  } finally {
    initialLoading.value = false
    loadingMore.value = false
  }
}

// ★ 排序逻辑：优先显示区县与城市都匹配的 -> 其次城市匹配的 -> 最后是不匹配的
function sortTasksByLocation(tasks: TaskVo[]): TaskVo[] {
  if (!locationText.value || !locationText.value.includes(' · ')) return tasks

  // 从 “广州市 · 天河区” 中提取
  const [currentCity, currentDistrict] = locationText.value.split(' · ')
  if (!currentCity || currentCity.includes('失败') || currentCity.includes('拒绝')) {
    return tasks
  }

  return [...tasks].sort((a, b) => {
    const getWeight = (task: TaskVo) => {
      if (!task.location) return 0
      const loc = task.location
      const cityMatch = loc.includes(currentCity)
      const districtMatch = currentDistrict ? loc.includes(currentDistrict) : false

      if (cityMatch && districtMatch) return 3 // 城市和区县都匹配
      if (cityMatch) return 2                   // 仅城市匹配
      return 1                                  // 都不匹配
    }

    const weightA = getWeight(a)
    const weightB = getWeight(b)
    // 权重高的排前面 (降序)
    return weightB - weightA
  })
}

// ==================== 搜索与筛选 ====================
let searchTimer: ReturnType<typeof setTimeout> | null = null
function handleSearchDebounced() {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    fetchTaskList(true)
  }, 400)
}

function handleTypeChange(type: string) {
  if (query.taskType === type) return
  query.taskType = type
  fetchTaskList(true)
}

// ==================== 无限滚动逻辑 ====================
let scrollEl: HTMLElement | null = null

function getScrollEl(): HTMLElement | null {
  const container = document.querySelector('.list-container')
  return container as HTMLElement | null
}

function attachTableScroll() {
  scrollEl = getScrollEl()
  if (scrollEl) {
    scrollEl.addEventListener('scroll', onScroll, { passive: true })
  }
}

function detachTableScroll() {
  if (scrollEl) {
    scrollEl.removeEventListener('scroll', onScroll)
    scrollEl = null
  }
}

function onScroll() {
  if (!scrollEl) return
  const { scrollTop, scrollHeight, clientHeight } = scrollEl
  const distanceToBottom = scrollHeight - scrollTop - clientHeight

  if (distanceToBottom < 80 && !loadingMore.value && !noMore.value && !initialLoading.value) {
    query.pageNum!++
    fetchTaskList(false)
  }
}

// ==================== 路由跳转 ====================
function goToDetail(task: TaskVo) {
  if (!task.id) return
  router.push(`/volunteer/task/${task.id}`)
}

// ==================== 高德地图定位逻辑 (带过期缓存) ====================
const locationText = ref('')
const LOCATION_CACHE_KEY = 'volunteer_location_data'
const CACHE_EXPIRE_TIME = 30 * 60 * 1000 // 缓存有效期：30分钟（单位：毫秒）

let mapInstance: any = null

function getCacheLocation(): string | null {
  const cacheStr = sessionStorage.getItem(LOCATION_CACHE_KEY)
  if (!cacheStr) return null

  try {
    const cache = JSON.parse(cacheStr)
    if (Date.now() - cache.timestamp < CACHE_EXPIRE_TIME) {
      return cache.address
    }
  } catch (e) {
    sessionStorage.removeItem(LOCATION_CACHE_KEY)
  }
  return null
}

function setCacheLocation(address: string) {
  const cacheData = {
    address,
    timestamp: Date.now()
  }
  sessionStorage.setItem(LOCATION_CACHE_KEY, JSON.stringify(cacheData))
}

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

async function initLocation(isManualRefresh = false) {
  if (!isManualRefresh) {
    const cachedAddress = getCacheLocation()
    if (cachedAddress) {
      locationText.value = cachedAddress
      if (taskList.value.length > 0) {
        taskList.value = sortTasksByLocation(taskList.value)
      }
      return
    }
  } else {
    locationText.value = '重新定位中...'
  }

  try {
    await loadAMapScript()
    const AMap = (window as any).AMap

    if (mapInstance) {
      mapInstance.clearMap()
    } else {
      const div = document.createElement('div')
      div.id = 'amap-location-container'
      div.style.display = 'none'
      document.body.appendChild(div)
      mapInstance = new AMap.Map(div, { resizeEnable: true })
    }

    AMap.plugin(['AMap.Geolocation', 'AMap.Geocoder'], () => {
      const geolocation = new AMap.Geolocation({
        enableHighAccuracy: true,
        timeout: 10000,
        zoomToAccuracy: true
      })
      mapInstance.addControl(geolocation)

      geolocation.getCurrentPosition((status: string, result: any) => {
        if (status === 'complete') {
          getAddressByLocation(result.position.lng, result.position.lat)
        } else {
          locationText.value = result.message?.includes('权限') ? '定位权限被拒绝' : '定位失败'
        }
      })
    })
  } catch (error) {
    console.error(error)
    locationText.value = '定位服务加载失败'
  }
}

function getAddressByLocation(lng: number, lat: number) {
  const AMap = (window as any).AMap
  const geocoder = new AMap.Geocoder({ radius: 1000, extensions: 'all' })
  geocoder.getAddress([lng, lat], (status: string, result: any) => {
    if (status === 'complete' && result.regeocode) {
      const addressComponent = result.regeocode.addressComponent
      const city = addressComponent.city || addressComponent.province || ''
      const district = addressComponent.district || ''
      const finalLocation = `${city}${district ? ' · ' + district : ''}`

      locationText.value = finalLocation
      setCacheLocation(finalLocation)

      // 定位成功后，如果当前已经有列表数据，重新排序一次
      if (taskList.value.length > 0) {
        taskList.value = sortTasksByLocation(taskList.value)
      }
    } else {
      locationText.value = '未知位置'
    }
  })
}

function handleRefreshLocation() {
  initLocation(true)
}

// ==================== 生命周期 ====================
onMounted(() => {
  initLocation(false)
  fetchTaskList(true)
})

onBeforeUnmount(() => {
  if (searchTimer) clearTimeout(searchTimer)
  detachTableScroll()
})
</script>

<style scoped>
/* ==================== 核心高度计算 ==================== */
.hall-view-wrapper {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  background-color: #0e1217;
  overflow: hidden;
}

.hall-view {
  width: calc(100vw - 20px);
  max-width: 600px;
  height: 100%;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
}

.hall-header {
  width: 100%;
  flex-shrink: 0;
  box-sizing: border-box;
  padding: 12px 0;
  display: flex;
  align-items: center;
  gap: 12px;
  background-color: #0e1217;
  z-index: 10;
}

.location {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #e8edf2;
  font-size: 14px;
  font-weight: 500;
  white-space: nowrap;
  max-width: 130px;
  cursor: pointer;
  transition: color 0.2s;
}
.location:hover {
  color: #ff9a76;
}
.location span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.search-box {
  flex: 1;
  background: #1a222b;
  border-radius: 16px;
  display: flex;
  align-items: center;
  padding: 0 12px;
  height: 36px;
  gap: 6px;
  color: #4a5a6a;
  border: 1px solid #2a3440;
  min-width: 0;
}

.search-input {
  flex: 1;
  background: transparent;
  border: none;
  outline: none;
  color: #e8edf2;
  font-size: 16px;
  height: 100%;
  width: 100%;
  min-width: 0;
}

.search-input::placeholder {
  font-size: 14px;
  color: #4a5a6a;
}

.tab-bar {
  width: 100%;
  flex-shrink: 0;
  box-sizing: border-box;
  display: flex;
  overflow-x: auto;
  padding: 10px 0;
  gap: 20px;
  border-bottom: 1px solid #2a3440;
  scrollbar-width: none;
  background-color: #0e1217;
}

.tab-bar::-webkit-scrollbar {
  display: none;
}

.tab-item {
  white-space: nowrap;
  font-size: 14px;
  color: #8b9aab;
  padding-bottom: 6px;
  transition: all 0.2s;
  cursor: pointer;
}

.tab-item.active {
  color: #ff9a76;
  font-weight: 600;
  position: relative;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 3px;
  background: #ff9a76;
  border-radius: 2px;
}

.list-container {
  width: 100%;
  flex: 1;
  overflow-y: auto;
  padding-top: 12px;
  padding-bottom: 20px;
  scrollbar-width: none;
  position: relative;
}

.list-container::-webkit-scrollbar {
  display: none;
}

.task-card {
  width: 100%;
  box-sizing: border-box;
  background: #141b22;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
  border: 1px solid #2a3440;
  cursor: pointer;
  transition: border-color 0.2s;
}

.task-card:hover {
  border-color: #3a4655;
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

.publisher {
  font-size: 12px;
  color: #8b9aab;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #e8edf2;
  margin-bottom: 6px;
}

.card-desc {
  font-size: 13px;
  color: #8b9aab;
  line-height: 1.4;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.card-location {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #8b9aab;
  margin-bottom: 12px;
}
.card-location span {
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
}

.info-left {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #8b9aab;
}

.info-left span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.info-right {
  color: #faad14;
  font-weight: 600;
}

.reward {
  font-size: 18px;
  font-family: 'SF Mono', monospace;
}

.scroll-footer {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 16px 0;
  color: #8b9aab;
  font-size: 13px;
  user-select: none;
}

.footer-icon {
  animation: rotating 1.4s linear infinite;
  color: #ff9a76;
}

@keyframes rotating {
  from { transform: rotate(0); }
  to { transform: rotate(360deg); }
}
</style>