<template>
  <!-- 页面标题 -->
  <div class="page-header">
    <div class="page-header-left">
      <h1 class="page-title">用户管理</h1>
      <p class="page-desc">全平台注册用户 · 支持搜索与筛选</p>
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
          <label class="filter-label">昵称</label>
          <el-input
              v-model="filters.nickname"
              placeholder="请输入用户昵称"
              clearable
              :prefix-icon="Search"
              @input="handleSearchDebounced"
          />
        </div>

        <div class="filter-item">
          <label class="filter-label">手机号</label>
          <el-input
              v-model="filters.phone"
              placeholder="请输入手机号"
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
            <el-option label="正常" value="1" />
            <el-option label="禁用" value="0" />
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
          用户列表
          <span class="table-count" v-if="!initialLoading">已加载 {{ userList.length }} 条</span>
        </span>
        <div class="table-actions">
          <el-button size="small" :icon="Refresh" :disabled="initialLoading" @click="refreshUsers">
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
            <el-skeleton-item variant="text" style="width: 12%; height: 16px" />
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
            <el-skeleton-item variant="text" style="width: 12%" />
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
            ref="tableRef"
            :data="userList"
            style="width: 100%"
            class="dark-table"
            height="640"
            @row-click="handleRowClick"
        >
          <el-table-column label="用户" min-width="240">
            <template #default="{ row }">
              <div class="user-cell">
                <el-avatar
                    :size="40"
                    class="user-avatar"
                >
                  <el-icon><User /></el-icon>
                </el-avatar>
                <div class="user-info">
                  <div class="user-name">
                    {{ row.nickname || row.username || '未命名' }}
                    <span v-if="isSelf(row)" class="self-badge">当前账户</span>
                  </div>
                  <div class="user-sub">@{{ row.username || '-' }}</div>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="email" label="邮箱" min-width="180" align="center">
            <template #default="{ row }">
              {{ row.email || '-' }}
            </template>
          </el-table-column>

          <el-table-column prop="phone" label="手机号" min-width="130" align="center">
            <template #default="{ row }">
              {{ row.phone || '-' }}
            </template>
          </el-table-column>

          <el-table-column prop="status" label="状态" min-width="100" align="center">
            <template #default="{ row }">
              <span
                  class="status-text"
                  :class="userStatusMap[Number(row.status)]?.type ?? 'info'"
              >
                {{ userStatusMap[Number(row.status)]?.text ?? row.status }}
              </span>
            </template>
          </el-table-column>

          <el-table-column prop="createTime" label="注册时间" min-width="170">
            <template #default="{ row }">
              {{ formatDateTime(row.createTime) }}
            </template>
          </el-table-column>

          <el-table-column label="操作" width="200" align="center" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click.stop="handleView(row)">
                详情
              </el-button>

              <!-- 当前登录账户：不显示禁用/启用按钮 -->
              <span v-if="isSelf(row)" class="self-hint"></span>
              <el-button
                  v-else
                  link
                  :type="Number(row.status) === 1 ? 'danger' : 'success'"
                  size="small"
                  @click.stop="handleToggleStatus(row)"
              >
                {{ Number(row.status) === 1 ? '禁用' : '启用' }}
              </el-button>
            </template>
          </el-table-column>

          <template #empty>
            <div class="empty-block">
              <el-icon :size="48" color="#4a5a6a"><User /></el-icon>
              <p>暂无用户数据</p>
            </div>
          </template>
        </el-table>

        <!-- 底部加载状态 -->
        <div class="scroll-footer" v-if="userList.length > 0">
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
      title="用户详情"
      size="620px"
      :close-on-click-modal="true"
      class="dark-drawer"
  >
    <div v-loading="detailLoading" class="detail-wrap">
      <template v-if="detailData">
        <div class="detail-hero">
          <el-avatar
              :size="80"
              class="detail-cover"
          >
            <el-icon :size="36"><User /></el-icon>
          </el-avatar>
          <div class="detail-hero-info">
            <h2 class="detail-name">
              {{ detailData.nickname || detailData.username || '未命名' }}
              <span v-if="isSelf(detailData)" class="self-badge">当前账户</span>
            </h2>
            <div class="detail-tags">
              <span
                  class="status-text"
                  :class="userStatusMap[Number(detailData.status)]?.type ?? 'info'"
              >
                {{ userStatusMap[Number(detailData.status)]?.text ?? detailData.status }}
              </span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">基本信息</div>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">用户ID</span>
              <span class="info-value">{{ detailData.id }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">用户名</span>
              <span class="info-value">{{ detailData.username || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">昵称</span>
              <span class="info-value">{{ detailData.nickname || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">邮箱</span>
              <span class="info-value">{{ detailData.email || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">手机号</span>
              <span class="info-value">{{ detailData.phone || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">状态</span>
              <span class="info-value">
                {{ userStatusMap[Number(detailData.status)]?.text ?? detailData.status }}
              </span>
            </div>
            <div class="info-item">
              <span class="info-label">注册时间</span>
              <span class="info-value">{{ formatDateTime(detailData.createTime) }}</span>
            </div>
          </div>
        </div>
      </template>
    </div>
  </el-drawer>
</template>

<script lang="ts" setup>
import {computed, onBeforeUnmount, onMounted, reactive, ref} from 'vue'
import {ElMessage, ElMessageBox} from 'element-plus'
import dayjs from 'dayjs'
import {InfoFilled, Loading, Refresh, RefreshLeft, Search, User} from '@element-plus/icons-vue'

// ==================== 接口引入 ====================
// 请根据你项目的实际路径调整
import {getUserCardData, getUserDetail, getUserList, updateUserStatus} from '@/api/PlatFormAdmin.ts'
import type {UserListQueryParam, UserListVo} from '@/types/PlatFormAdmin.ts'

defineOptions({ name: 'PlatformUserManagement' })

// ==================== 时间格式化 ====================
function formatDateTime(value: string | null | undefined): string {
  if (!value) return '-'
  const d = dayjs(value)
  return d.isValid() ? d.format('YYYY:MM:DD HH:mm:ss') : value
}

// ==================== 当前登录用户手机号 ====================
const currentUserPhone = ref<string>('')

function loadCurrentUserPhone() {
  const phoneKeys = ['user_phone', 'admin_phone', 'phone', 'mobile']
  for (const key of phoneKeys) {
    const value = localStorage.getItem(key)
    if (value) {
      currentUserPhone.value = String(value).trim()
      return
    }
  }

  const userStr = localStorage.getItem('user_info') || localStorage.getItem('admin_info')
  if (userStr) {
    try {
      const obj = JSON.parse(userStr)
      const phone = obj?.phone || obj?.mobile || obj?.phoneNumber
      if (phone) {
        currentUserPhone.value = String(phone).trim()
      }
    } catch {
      // ignore
    }
  }
}

// 判断某行是否是当前登录用户（按手机号匹配）
function isSelf(row: Pick<UserListVo, 'phone'> | null | undefined): boolean {
  if (!row || !currentUserPhone.value) return false
  if (!row.phone) return false
  return String(row.phone).trim() === currentUserPhone.value
}

// ==================== 统计条 ====================
const statsLoading = ref(false)

const statItems = reactive([
  { key: 'totalUserCount', label: '用户总数', value: 0, unit: '人', color: '#e8edf2' },
  { key: 'activeUserCount', label: '正常用户', value: 0, unit: '人', color: '#52c41a' },
  { key: 'disabledUserCount', label: '禁用用户', value: 0, unit: '人', color: '#faad14' }
])

async function loadStats() {
  statsLoading.value = true
  try {
    const res: any = await getUserCardData()
    const data = res?.data ?? res

    statItems[0]!.value = data?.totalUserCount ?? data?.totalUsers ?? 0
    statItems[1]!.value = data?.activeUserCount ?? data?.activeUsers ?? 0
    statItems[2]!.value = data?.disabledUserCount ?? data?.disabledUsers ?? 0
  } catch (e: any) {
    ElMessage.error(e?.message || '获取统计数据失败')
  } finally {
    statsLoading.value = false
  }
}

// ==================== 状态映射（后端 status 为数字） ====================
const userStatusMap: Record<number, { text: string; type: 'warning' | 'success' | 'danger' | 'info' }> = {
  1: { text: '正常', type: 'success' },
  0: { text: '禁用', type: 'danger' }
}

// ==================== 筛选条件 ====================
const filters = reactive({
  nickname: '',
  phone: '',
  status: '' as string
})

// ==================== 用户列表数据 ====================
const initialLoading = ref(false)
const loadingMore = ref(false)
const noMore = ref(false)

const userList = ref<UserListVo[]>([])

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

// ==================== 构建查询参数（过滤空值） ====================
function buildQuery(pageNum: number): UserListQueryParam {
  return {
    pageNum,
    pageSize: pagination.pageSize,
    nickname: filters.nickname || undefined,
    phone: filters.phone || undefined,
    status: filters.status || undefined
  }
}

// ==================== 首次加载 / 刷新 ====================
async function refreshUsers() {
  pagination.pageNum = 1
  noMore.value = false
  userList.value = []
  initialLoading.value = true
  const startTime = Date.now()

  try {
    const res: any = await getUserList(buildQuery(pagination.pageNum))
    const list: UserListVo[] = Array.isArray(res) ? res : (res?.data ?? [])

    userList.value = list

    if (list.length === 0 || list.length < pagination.pageSize) {
      noMore.value = true
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '获取用户列表失败')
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
    const res: any = await getUserList(buildQuery(pagination.pageNum))
    const list: UserListVo[] = Array.isArray(res) ? res : (res?.data ?? [])

    userList.value = [...userList.value, ...list]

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
  refreshUsers()
}

function handleReset() {
  filters.nickname = ''
  filters.phone = ''
  filters.status = ''
  refreshUsers()
}

function handleRowClick(row: UserListVo) {
  handleView(row)
}

// ==================== 详情 ====================
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailData = ref<UserListVo | null>(null)

async function handleView(row: UserListVo) {
  detailVisible.value = true
  detailLoading.value = true
  detailData.value = null

  try {
    const res: any = await getUserDetail(row.id)
    detailData.value = res?.data ?? res
  } catch (e: any) {
    ElMessage.error(e?.message || '获取用户详情失败')
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

// ==================== 启用 / 禁用 ====================
async function handleToggleStatus(row: UserListVo) {
  // 双保险：拦截自己操作自己
  if (isSelf(row)) {
    ElMessage.warning('不能对自己的账户执行此操作')
    return
  }

  const isDisabling = Number(row.status) === 1
  const actionText = isDisabling ? '禁用' : '启用'

  try {
    await ElMessageBox.confirm(
        `确定要${actionText}用户「${row.nickname || row.username}」吗？`,
        `${actionText}确认`,
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
          customClass: 'dark-message-box', // 使用暗色主题 class
          closeOnClickModal: false
        }
    )
  } catch {
    return
  }

  try {
    await updateUserStatus(row.id)

    ElMessage.success(`${actionText}成功`)

    // 本地同步状态，避免整页刷新
    const listIndex = userList.value.findIndex((u) => u.id === row.id)
    if (listIndex !== -1) {
      userList.value[listIndex]!.status = isDisabling ? 0 : 1
    }

    // 刷新统计
    loadStats()
  } catch (e: any) {
    ElMessage.error(e?.message || `${actionText}失败`)
  }
}

// ==================== 生命周期 ====================
onMounted(() => {
  loadCurrentUserPhone()
  loadStats()
  refreshUsers()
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
  grid-template-columns: repeat(3, minmax(0, 1fr));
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
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-sub {
  font-size: 12px;
  color: #8b9aab;
  margin-top: 2px;
}

.self-badge {
  font-size: 11px;
  font-weight: 400;
  color: #ff9a76;
  padding: 0 6px;
  border: 1px solid rgba(255, 154, 118, 0.4);
  border-radius: 6px;
  line-height: 16px;
}

.self-hint {
  font-size: 12px;
  color: #4a5a6a;
  user-select: none;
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
  display: flex;
  align-items: center;
  gap: 10px;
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

<!-- ==================== 非 scoped：el-drawer / el-message-box 全局暗色 ==================== -->
<style>
/* ==================== 抽屉暗色 ==================== */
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

/* ==================== MessageBox 暗色主题 ==================== */
.dark-message-box {
  background-color: #141b22 !important;
  border: 1px solid #2a3440 !important;
  border-radius: 14px !important;
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.5) !important;
  padding: 20px 22px !important;
}

/* 标题 */
.dark-message-box .el-message-box__header {
  padding: 0 0 12px 0 !important;
}

.dark-message-box .el-message-box__title {
  color: #e8edf2 !important;
  font-size: 16px !important;
  font-weight: 600 !important;
}

/* 内容 */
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

/* 警告图标 */
.dark-message-box .el-message-box__status.el-icon {
  color: #faad14 !important;
}

/* 关闭按钮 */
.dark-message-box .el-message-box__headerbtn {
  top: 16px !important;
  right: 16px !important;
}

.dark-message-box .el-message-box__close {
  color: #8b9aab !important;
}

.dark-message-box .el-message-box__headerbtn:hover .el-message-box__close {
  color: #ff9a76 !important;
}

/* 按钮区 */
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

/* 确认按钮（主按钮）：使用系统主题渐变 */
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

/* 禁用/启用确认框：警告按钮也用系统主题色 */
.dark-message-box .el-message-box__btns .el-button--warning {
  background: linear-gradient(135deg, #ff9a76, #ff7e5f) !important;
  border: none !important;
  color: #ffffff !important;
  height: 34px;
  padding: 0 18px;
  border-radius: 8px;
}

.dark-message-box .el-message-box__btns .el-button--warning:hover {
  background: linear-gradient(135deg, #ff8f68, #ff6b4a) !important;
}

/* 遮罩层加深，与暗色主题更协调 */
.el-overlay.is-message-box {
  background-color: rgba(0, 0, 0, 0.6) !important;
}
</style>