<template>
  <!-- 页面标题 -->
  <div class="page-header">
    <div class="page-header-left">
      <h1 class="page-title">动物总览</h1>
      <p class="page-desc">全平台动物档案 · 支持跨站查看与筛选</p>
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
          <label class="filter-label">动物ID</label>
          <el-input
              v-model="filters.id"
              placeholder="请输入动物ID"
              clearable
              :prefix-icon="Search"
              @input="handleSearchDebounced"
          />
        </div>

        <div class="filter-item">
          <label class="filter-label">动物名称</label>
          <el-input
              v-model="filters.name"
              placeholder="请输入动物名称"
              clearable
              :prefix-icon="Search"
              @input="handleSearchDebounced"
          />
        </div>

        <div class="filter-item">
          <label class="filter-label">种类</label>
          <el-select
              v-model="filters.animalType"
              placeholder="全部种类"
              clearable
              style="width: 100%"
              @change="handleSearch"
          >
            <el-option label="猫" value="cat" />
            <el-option label="狗" value="dog" />
          </el-select>
        </div>

        <div class="filter-item">
          <label class="filter-label">品种</label>
          <el-select
              v-model="filters.breed"
              placeholder="全部品种"
              clearable
              filterable
              :loading="breedLoading"
              style="width: 100%"
              @change="handleSearch"
          >
            <el-option
                v-for="breed in breedOptions"
                :key="breed"
                :label="breed"
                :value="breed"
            />
          </el-select>
        </div>

        <div class="filter-item">
          <label class="filter-label">救助站</label>
          <el-select
              v-model="filters.stationId"
              placeholder="全部救助站"
              clearable
              filterable
              :loading="stationLoading"
              style="width: 100%"
              @change="handleSearch"
          >
            <el-option
                v-for="opt in stationOptions"
                :key="opt.id"
                :label="opt.name"
                :value="opt.id"
            />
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
            <el-option label="待领养" value="available" />
            <el-option label="已领养" value="adopted" />
            <el-option label="救助审核中" value="rescuing" />
            <el-option label="已下架" value="offline" />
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
          动物列表
          <span class="table-count" v-if="!initialLoading">已加载 {{ animalList.length }} 条</span>
        </span>
        <div class="table-actions">
          <el-button size="small" :icon="Refresh" :disabled="initialLoading" @click="refreshAnimals">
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
            <el-skeleton-item variant="text" style="width: 12%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 8%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 8%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 8%; height: 16px" />
            <el-skeleton-item variant="text" style="width: 10%; height: 16px" />
          </div>
          <div class="skeleton-row" v-for="i in 8" :key="i">
            <el-skeleton-item variant="text" style="width: 6%" />
            <div class="skeleton-cell-animal">
              <el-skeleton-item variant="image" style="width: 36px; height: 36px; border-radius: 6px" />
              <div class="skeleton-cell-text">
                <el-skeleton-item variant="text" style="width: 80px" />
              </div>
            </div>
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
            ref="tableRef"
            :data="animalList"
            style="width: 100%"
            class="dark-table"
            height="640"
            @row-click="handleRowClick"
        >
          <el-table-column prop="id" label="动物ID" width="100" align="center">
            <template #default="{ row }">
              <span class="animal-id">{{ row.id }}</span>
            </template>
          </el-table-column>

          <el-table-column label="动物" min-width="160">
            <template #default="{ row }">
              <div class="animal-cell">
                <el-avatar
                    :size="36"
                    :src="row.cover"
                    shape="square"
                    class="animal-avatar"
                >
                  <el-icon><Postcard /></el-icon>
                </el-avatar>
                <div class="animal-info">
                  <div class="animal-name">{{ row.name || '未命名' }}</div>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="animalType" label="种类" min-width="90" align="center">
            <template #default="{ row }">
              <span class="status-text info">
                {{ toAnimalTypeCn(row.animalType) }}
              </span>
            </template>
          </el-table-column>

          <el-table-column prop="gender" label="性别" min-width="80" align="center">
            <template #default="{ row }">
              <span :class="['gender-tag', row.gender === 'male' ? 'male' : 'female']">
                {{ row.gender === 'male' ? '♂ 公' : row.gender === 'female' ? '♀ 母' : '-' }}
              </span>
            </template>
          </el-table-column>

          <el-table-column label="年龄" min-width="110" align="center">
            <template #default="{ row }">
              {{ formatAge(row) }}
            </template>
          </el-table-column>

          <el-table-column label="操作" width="140" align="center" fixed="right">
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
              <el-icon :size="48" color="#4a5a6a"><Postcard /></el-icon>
              <p>暂无动物数据</p>
            </div>
          </template>
        </el-table>

        <!-- 底部加载状态 -->
        <div class="scroll-footer">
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
      title="动物详情"
      size="620px"
      :close-on-click-modal="true"
      class="dark-drawer"
  >
    <div v-loading="detailLoading" class="detail-wrap">
      <template v-if="detailData">
        <div class="detail-hero">
          <el-avatar
              :size="80"
              :src="detailData.cover"
              shape="square"
              class="detail-cover"
          >
            <el-icon :size="36"><Postcard /></el-icon>
          </el-avatar>
          <div class="detail-hero-info">
            <h2 class="detail-name">{{ detailData.name || '未命名' }}</h2>
            <div class="detail-tags">
              <span class="status-text info">{{ toAnimalTypeCn(detailData.animalType) }}</span>
              <span class="dot">·</span>
              <span class="status-text info">{{ detailData.breed || '-' }}</span>
              <span class="dot">·</span>
              <span :class="['gender-tag', detailData.gender === 'male' ? 'male' : 'female']">
                {{ detailData.gender === 'male' ? '♂ 公' : detailData.gender === 'female' ? '♀ 母' : '未知' }}
              </span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">基本信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">动物ID</span>
              <span class="info-value">{{ detailData.id }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">所属救助站</span>
              <span class="info-value">{{ detailData.stationName || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">品种</span>
              <span class="info-value">{{ detailData.breed || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">年龄</span>
              <span class="info-value">{{ formatAge(detailData) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">体重</span>
              <span class="info-value">{{ detailData.weight ? detailData.weight + ' kg' : '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">毛色</span>
              <span class="info-value">{{ detailData.color || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">发布时间</span>
              <span class="info-value">{{ formatDateTime(detailData.publishTime) }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">健康信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">绝育</span>
              <span class="info-value">{{ detailData.isSterilized ? '已绝育' : '未绝育' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">疫苗</span>
              <span class="info-value">{{ detailData.isVaccinated ? '已接种' : '未接种' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">驱虫</span>
              <span class="info-value">{{ detailData.isDewormed ? '已驱虫' : '未驱虫' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">健康状况</span>
              <span class="info-value">{{ detailData.healthStatus || '-' }}</span>
            </div>
          </div>
          <div v-if="detailData.disability" class="info-block">
            <span class="info-label">特殊情况</span>
            <p class="info-text">{{ detailData.disability }}</p>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">描述信息</div>
          <div v-if="detailData.characterDesc" class="info-block">
            <span class="info-label">性格描述</span>
            <p class="info-text">{{ detailData.characterDesc }}</p>
          </div>
          <div v-if="detailData.rescueStory" class="info-block">
            <span class="info-label">救助故事</span>
            <p class="info-text">{{ detailData.rescueStory }}</p>
          </div>
          <div v-if="detailData.adoptRequire" class="info-block">
            <span class="info-label">领养要求</span>
            <p class="info-text">{{ detailData.adoptRequire }}</p>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">所在位置</div>
          <div class="info-item">
            <span class="info-label">地址</span>
            <span class="info-value">
              {{ [detailData.province, detailData.city, detailData.district].filter(Boolean).join(' ') || '-' }}
            </span>
          </div>
        </div>
      </template>
    </div>
  </el-drawer>

  <!-- ==================== 编辑抽屉 ==================== -->
  <el-drawer
      v-model="editVisible"
      title="编辑动物信息"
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
            <el-form-item label="动物名字" prop="name">
              <el-input v-model="editForm.name" placeholder="请输入名字" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属救助站" prop="stationId">
              <el-select
                  v-model="editForm.stationId"
                  placeholder="请选择救助站"
                  clearable
                  filterable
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
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="种类" prop="animalType">
              <el-select v-model="editForm.animalType" placeholder="请选择种类" clearable style="width: 100%">
                <el-option label="猫" value="cat" />
                <el-option label="狗" value="dog" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品种" prop="breed">
              <el-select
                  v-model="editForm.breed"
                  placeholder="请选择品种"
                  clearable
                  filterable
                  style="width: 100%"
              >
                <el-option
                    v-for="breed in breedOptions"
                    :key="breed"
                    :label="breed"
                    :value="breed"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-select v-model="editForm.gender" placeholder="请选择性别" clearable style="width: 100%">
                <el-option label="公" value="male" />
                <el-option label="母" value="female" />
                <el-option label="未知" value="unknown" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="毛色" prop="color">
              <el-input v-model="editForm.color" placeholder="请输入毛色" clearable />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="年龄（岁）" prop="age">
              <el-input-number
                  v-model="editForm.age"
                  :min="0"
                  :max="30"
                  controls-position="right"
                  style="width: 100%"
                  @change="handleAgeChange"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="月龄（不足一岁时）" prop="ageMonth">
              <el-input-number
                  v-model="editForm.ageMonth"
                  :min="0"
                  :max="11"
                  controls-position="right"
                  style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="体重（kg）" prop="weight">
              <el-input-number
                  v-model="editForm.weight"
                  :min="0"
                  :precision="2"
                  :step="0.1"
                  controls-position="right"
                  style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="健康状况" prop="healthStatus">
              <el-select v-model="editForm.healthStatus" placeholder="请选择健康状况" clearable style="width: 100%">
                <el-option label="健康" value="健康" />
                <el-option label="亚健康" value="亚健康" />
                <el-option label="患病中" value="患病中" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="绝育">
              <el-switch v-model="editForm.isSterilized" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="疫苗">
              <el-switch v-model="editForm.isVaccinated" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="驱虫">
              <el-switch v-model="editForm.isDewormed" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="特殊情况说明">
          <el-input
              v-model="editForm.disability"
              type="textarea"
              :rows="2"
              placeholder="如无特殊情况可不填"
              clearable
          />
        </el-form-item>

        <el-form-item label="性格描述">
          <el-input
              v-model="editForm.characterDesc"
              type="textarea"
              :rows="2"
              placeholder="描述这只动物的性格"
          />
        </el-form-item>

        <el-form-item label="救助故事">
          <el-input
              v-model="editForm.rescueStory"
              type="textarea"
              :rows="3"
              placeholder="讲述它的救助故事"
          />
        </el-form-item>

        <el-form-item label="领养要求">
          <el-input
              v-model="editForm.adoptRequire"
              type="textarea"
              :rows="2"
              placeholder="对领养人的要求"
          />
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="省" prop="province">
              <el-input v-model="editForm.province" placeholder="省" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="市" prop="city">
              <el-input v-model="editForm.city" placeholder="市" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="区" prop="district">
              <el-input v-model="editForm.district" placeholder="区" clearable />
            </el-form-item>
          </el-col>
        </el-row>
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
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import type { FormInstance, FormRules } from 'element-plus'
import {
  Postcard,
  Search,
  Refresh,
  RefreshLeft,
  InfoFilled,
  Loading
} from '@element-plus/icons-vue'

import {
  getTopCardData,
  getAllBreeds,
  getAllStations,
  getRegisteredAnimalsList,
  getAdoptableAnimalDetail,
  updateRegisteredAnimal
} from '@/api/PlatFormAdmin.ts'
import type { AnimalOverviewCardDto } from '@/types/PlatFormAdmin.ts'
import type { StationOption } from '@/types/RescueStation.ts'
import type { AdoptAnimalDetail } from '@/types/Adoption.ts'

defineOptions({ name: 'PlatformAnimalOverview' })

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

// ==================== 时间格式化 ====================
function formatDateTime(value: string | null | undefined): string {
  if (!value) return '-'
  const d = dayjs(value)
  return d.isValid() ? d.format('YYYY:MM:DD HH:mm:ss') : value
}

// ==================== 年龄格式化 ====================
function formatAge(row: { age?: number | null; ageMonth?: number | null }): string {
  const age = row.age ?? 0
  const ageMonth = row.ageMonth ?? 0

  if (age > 0 && ageMonth > 0) return `${age} 岁 ${ageMonth} 个月`
  if (age > 0) return `${age} 岁`
  if (ageMonth > 0) return `${ageMonth} 个月`
  return '-'
}

// ==================== 统计条 ====================
const statsLoading = ref(false)

const statItems = reactive([
  { key: 'total', label: '总动物数', value: 0, unit: '只', color: '#e8edf2' },
  { key: 'available', label: '待领养', value: 0, unit: '只', color: '#52c41a' },
  { key: 'adopted', label: '已领养', value: 0, unit: '只', color: '#6b8cff' },
  { key: 'rescuing', label: '救助审核中', value: 0, unit: '只', color: '#faad14' }
])

async function loadTopCardData() {
  statsLoading.value = true
  try {
    const data: AnimalOverviewCardDto = await getTopCardData()
    statItems[0]!.value = data?.totalAnimals ?? 0
    statItems[1]!.value = data?.totalAvailable ?? 0
    statItems[2]!.value = data?.totalAdopted ?? 0
    statItems[3]!.value = data?.totalAdopting ?? 0
  } catch (e: any) {
    ElMessage.error(e?.message || '获取统计数据失败')
  } finally {
    statsLoading.value = false
  }
}

// ==================== 品种下拉 ====================
const breedOptions = ref<string[]>([])
const breedLoading = ref(false)

async function loadBreedOptions() {
  breedLoading.value = true
  try {
    const data: string[] = await getAllBreeds()
    breedOptions.value = data ?? []
  } catch (e: any) {
    ElMessage.error(e?.message || '获取品种列表失败')
  } finally {
    breedLoading.value = false
  }
}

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

// ==================== 筛选条件 ====================
const filters = reactive({
  id: '' as string | number,
  name: '',
  animalType: '' as string,
  breed: '' as string,
  stationId: '' as string | number,
  status: ''
})

// ==================== 动物列表数据 ====================
const initialLoading = ref(false)
const loadingMore = ref(false)
const noMore = ref(false)

const animalList = ref<AdoptAnimalDetail[]>([])

const pagination = reactive({
  pageNum: 1,
  pageSize: 10
})

const MIN_LOADING_TIME = 300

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

// ==================== 表格滚动到底触发加载 ====================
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
    tableScrollEl.addEventListener('scroll', onTableScroll, { passive: true })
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

  const { scrollTop, scrollHeight, clientHeight } = tableScrollEl
  const distanceToBottom = scrollHeight - scrollTop - clientHeight

  if (distanceToBottom < 80 && !loadingMore.value && !noMore.value && !initialLoading.value) {
    loadMore()
  }
}

// ==================== 首次加载 / 刷新 ====================
async function refreshAnimals() {
  pagination.pageNum = 1
  noMore.value = false
  animalList.value = []
  initialLoading.value = true
  const startTime = Date.now()

  try {
    const query: any = {
      id: filters.id || undefined,
      name: filters.name || undefined,
      animalType: filters.animalType || undefined,
      breed: filters.breed || undefined,
      stationId: filters.stationId || undefined,
      status: filters.status || undefined,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }

    const res: any = await getRegisteredAnimalsList(query)
    const list = parseList(res)

    animalList.value = list

    if (list.length < pagination.pageSize) {
      noMore.value = true
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '获取动物列表失败')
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

// ==================== 加载更多 ====================
async function loadMore() {
  if (loadingMore.value || noMore.value || initialLoading.value) return

  loadingMore.value = true
  pagination.pageNum += 1

  try {
    const query: any = {
      id: filters.id || undefined,
      name: filters.name || undefined,
      animalType: filters.animalType || undefined,
      breed: filters.breed || undefined,
      stationId: filters.stationId || undefined,
      status: filters.status || undefined,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }

    const res: any = await getRegisteredAnimalsList(query)
    const list = parseList(res)

    animalList.value = [...animalList.value, ...list]

    if (list.length < pagination.pageSize) {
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

// ==================== 解析返回：只要数组 ====================
function parseList(res: any): AdoptAnimalDetail[] {
  if (Array.isArray(res)) return res
  return res?.list ?? res?.records ?? []
}

// ==================== 操作 ====================
function handleSearch() {
  refreshAnimals()
}

function handleReset() {
  filters.id = ''
  filters.name = ''
  filters.animalType = ''
  filters.breed = ''
  filters.stationId = ''
  filters.status = ''
  refreshAnimals()
}

// ==================== 行点击：直接打开详情 ====================
function handleRowClick(row: AdoptAnimalDetail) {
  handleView(row)
}

// ==================== 详情 ====================
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailData = ref<AdoptAnimalDetail | null>(null)

async function handleView(row: AdoptAnimalDetail) {
  detailVisible.value = true
  detailLoading.value = true
  detailData.value = null

  try {
    const data: AdoptAnimalDetail = await getAdoptableAnimalDetail(row.id)
    detailData.value = data
  } catch (e: any) {
    ElMessage.error(e?.message || '获取动物详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

// ==================== 编辑 ====================
const editVisible = ref(false)
const editLoading = ref(false)
const editSubmitting = ref(false)
const editFormRef = ref<FormInstance>()
const editForm = ref<AdoptAnimalDetail | null>(null)
const currentEditId = ref<number | null>(null)

const editRules: FormRules = {
  name: [{ required: true, message: '请输入动物名字', trigger: 'blur' }],
  animalType: [{ required: true, message: '请选择种类', trigger: 'change' }],
  breed: [{ required: true, message: '请选择品种', trigger: 'change' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  healthStatus: [{ required: true, message: '请选择健康状况', trigger: 'change' }],
  ageMonth: [
    {
      validator: (_rule, value, callback) => {
        const age = editForm.value?.age ?? 0
        if (age === 0 && (value === null || value === undefined || value === 0)) {
          callback(new Error('不满一岁时，请填写月龄'))
        } else {
          callback()
        }
      },
      trigger: 'change'
    }
  ]
}

// 年龄变化时重新校验月龄
function handleAgeChange() {
  nextTick(() => {
    editFormRef.value?.validateField('ageMonth').catch(() => {})
  })
}

async function handleEdit(row: AdoptAnimalDetail) {
  editVisible.value = true
  editLoading.value = true
  editForm.value = null
  currentEditId.value = row.id

  try {
    const data: AdoptAnimalDetail = await getAdoptableAnimalDetail(row.id)
    editForm.value = {
      id: data.id,
      stationId: data.stationId,
      stationName: data.stationName,
      name: data.name,
      cover: data.cover,
      gender: data.gender,
      animalType: data.animalType,
      breed: data.breed,
      age: data.age,
      ageMonth: data.ageMonth,
      weight: data.weight,
      color: data.color,
      isSterilized: data.isSterilized,
      isVaccinated: data.isVaccinated,
      isDewormed: data.isDewormed,
      healthStatus: data.healthStatus,
      disability: data.disability,
      characterDesc: data.characterDesc,
      rescueStory: data.rescueStory,
      adoptRequire: data.adoptRequire,
      province: data.province,
      city: data.city,
      district: data.district,
      publishTime: data.publishTime
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '获取动物详情失败')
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
    const payload: Partial<AdoptAnimalDetail> = {}
    const src = editForm.value

    payload.id = currentEditId.value

    if (src.stationId != null) payload.stationId = src.stationId
    if (src.name) payload.name = src.name
    if (src.animalType) payload.animalType = src.animalType
    if (src.breed) payload.breed = src.breed
    if (src.gender) payload.gender = src.gender
    if (src.age != null) payload.age = src.age
    if (src.ageMonth != null) payload.ageMonth = src.ageMonth
    if (src.weight != null) payload.weight = src.weight
    if (src.color) payload.color = src.color
    if (src.isSterilized != null) payload.isSterilized = src.isSterilized
    if (src.isVaccinated != null) payload.isVaccinated = src.isVaccinated
    if (src.isDewormed != null) payload.isDewormed = src.isDewormed
    if (src.healthStatus) payload.healthStatus = src.healthStatus
    if (src.disability) payload.disability = src.disability
    if (src.characterDesc) payload.characterDesc = src.characterDesc
    if (src.rescueStory) payload.rescueStory = src.rescueStory
    if (src.adoptRequire) payload.adoptRequire = src.adoptRequire
    if (src.province) payload.province = src.province
    if (src.city) payload.city = src.city
    if (src.district) payload.district = src.district

    await updateRegisteredAnimal(payload as AdoptAnimalDetail)

    ElMessage.success('保存成功')
    editVisible.value = false
    refreshAnimals()
  } catch (e: any) {
    ElMessage.error(e?.message || '保存失败')
  } finally {
    editSubmitting.value = false
  }
}

// ==================== 生命周期 ====================
onMounted(() => {
  loadTopCardData()
  loadBreedOptions()
  loadStationOptions()
  refreshAnimals()
})

onBeforeUnmount(() => {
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

.skeleton-cell-animal {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 12%;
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

.animal-id {
  font-family: 'SF Mono', 'Monaco', 'Menlo', monospace;
  font-size: 13px;
  color: #8b9aab;
}

.animal-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.animal-avatar {
  background: #1a222b;
  border: 1px solid #2a3440;
  flex-shrink: 0;
}

.animal-avatar :deep(.el-icon) {
  color: #4a5a6a;
}

.animal-info {
  min-width: 0;
}

.animal-name {
  font-size: 14px;
  color: #e8edf2;
  font-weight: 500;
  line-height: 1.3;
}

.gender-tag {
  font-size: 12px;
  font-weight: 500;
}

.gender-tag.male {
  color: #6b8cff;
}

.gender-tag.female {
  color: #ff9a76;
}

/* ==================== 状态/种类文字（无底色） ==================== */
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

.edit-form :deep(.el-switch.is-checked .el-switch__core) {
  background-color: #ff9a76;
  border-color: #ff9a76;
}

.edit-form :deep(.el-switch__core) {
  background-color: #141b22;
  border-color: #2a3440;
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

<!-- ==================== 非 scoped：el-drawer 全局暗色 + 隐藏滚动条 ==================== -->
<style>
/* 抽屉整体 */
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

/* 抽屉内容区 */
.dark-drawer .el-drawer__body {
  background-color: #0e1217 !important;
  color: #e8edf2;
  padding: 20px;
}

/* 抽屉底部 */
.dark-drawer .el-drawer__footer {
  background-color: #0e1217 !important;
  border-top: 1px solid #2a3440;
  padding: 14px 20px;
}

/* ==================== 隐藏 el-drawer 的滚动条（保留滚动能力） ==================== */

/* Firefox */
.dark-drawer .el-drawer__body,
.dark-drawer .el-drawer__body * {
  scrollbar-width: none;
}

/* IE / 老 Edge */
.dark-drawer .el-drawer__body,
.dark-drawer .el-drawer__body * {
  -ms-overflow-style: none;
}

/* Chrome / Safari / 新 Edge */
.dark-drawer .el-drawer__body::-webkit-scrollbar,
.dark-drawer .el-drawer__body *::-webkit-scrollbar {
  width: 0 !important;
  height: 0 !important;
  display: none !important;
}

/* el-drawer 内部某些版本会把滚动条挂在 .el-scrollbar 上 */
.dark-drawer .el-drawer__body .el-scrollbar__bar,
.dark-drawer .el-drawer .el-scrollbar__bar {
  display: none !important;
}

/* 空状态透明 */
.dark-drawer .el-empty {
  background: transparent;
}

/* ==================== 表单/详情内白底修正 ==================== */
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

.dark-drawer .el-input-number {
  background: transparent;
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

.dark-drawer .el-form-item__label {
  color: #8b9aab !important;
  font-size: 13px;
  font-weight: 400;
}

.dark-drawer .el-switch.is-checked .el-switch__core {
  background-color: #ff9a76 !important;
  border-color: #ff9a76 !important;
}

.dark-drawer .el-switch__core {
  background-color: #141b22 !important;
  border-color: #2a3440 !important;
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

/* 详情内容 */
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

/* 底部按钮 */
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
</style>