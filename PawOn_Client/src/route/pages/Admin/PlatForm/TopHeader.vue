<template>
  <el-header class="top-header">
    <div class="header-left">
      <el-icon class="collapse-btn" @click="$emit('toggle-collapse')">
        <Fold v-if="!collapse" />
        <Expand v-else />
      </el-icon>

      <el-breadcrumb separator="/" class="breadcrumb">
        <el-breadcrumb-item :to="{ path: homePath }">首页</el-breadcrumb-item>
        <el-breadcrumb-item v-for="item in breadcrumbs" :key="item.path">
          {{ item.title }}
        </el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="header-right">
      <el-tag class="role-badge" effect="dark" round size="small">
        <el-icon><CircleCheckFilled /></el-icon>
        {{ roleLabel }}
      </el-tag>

      <el-dropdown trigger="click" @command="handleCommand">
        <div class="user-info">
          <el-avatar :size="32" class="user-avatar">
            {{ adminName.charAt(0) }}
          </el-avatar>
          <span class="user-name">{{ adminName }}</span>
          <el-icon><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">个人中心</el-dropdown-item>
            <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </el-header>
</template>

<script lang="ts" setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Fold, Expand, ArrowDown, CircleCheckFilled } from '@element-plus/icons-vue'

defineOptions({ name: 'AdminTopHeader' })

defineProps<{
  collapse: boolean
}>()

defineEmits<{
  (e: 'toggle-collapse'): void
}>()

const route = useRoute()
const router = useRouter()

const adminName = ref(localStorage.getItem('admin_phone') || '管理员')

const isPlatform = computed(() => route.path.startsWith('/admin/platform'))
const isStation = computed(() => route.path.startsWith('/admin/station'))

const roleLabel = computed(() => {
  if (isPlatform.value) return '平台管理员'
  if (isStation.value) return '救助站管理员'
  return ''
})

const homePath = computed(() => {
  if (isPlatform.value) return '/admin/platform/dashboard'
  if (isStation.value) return '/admin/station/dashboard'
  return '/'
})

const ROUTE_TITLE_MAP: Record<string, string> = {
  // 平台端
  '/admin/platform/dashboard': '平台仪表盘',
  '/admin/platform/animaloverview': '动物总览',
  '/admin/platform/stations': '救助站管理',
  '/admin/platform/users': '用户管理',
  '/admin/platform/adoptions': '领养申请（全平台）',
  '/admin/platform/donations': '捐赠记录（全平台）',
  '/admin/platform/settings': '系统设置',
  '/admin/platform/settings/basic': '基础配置',
  '/admin/platform/settings/roles': '角色权限',
  // 救助站端
  '/admin/station/dashboard': '本站仪表盘',
  '/admin/station/animals': '动物管理',
  '/admin/station/adoptions': '领养审核',
  '/admin/station/donations': '捐赠记录',
  '/admin/station/settings': '资料设置',
  '/admin/station/settings/profile': '救助站资料',
  '/admin/station/settings/volunteers': '志愿者管理'
}

interface BreadcrumbItem {
  path: string
  title: string
}

const breadcrumbs = computed<BreadcrumbItem[]>(() => {
  const path = route.path
  if (path === '/admin/platform/dashboard' || path === '/admin/station/dashboard') {
    return []
  }

  const segments = path.split('/').filter(Boolean)
  const items: BreadcrumbItem[] = []

  for (let i = 0; i < segments.length; i++) {
    if (segments[i] === 'admin') continue
    const subPath = '/' + segments.slice(0, i + 1).join('/')
    const title = ROUTE_TITLE_MAP[subPath]
    if (title) {
      items.push({ path: subPath, title })
    }
  }
  return items
})

function handleCommand(command: string) {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      const role = localStorage.getItem('admin_role')
      if (role) {
        localStorage.removeItem(role)
      }
      localStorage.removeItem('admin_role')
      localStorage.removeItem('admin_phone')

      ElMessage.success('已退出登录')
      router.push('/admin/login')
    }).catch(() => {})
  } else if (command === 'profile') {
    ElMessage.info('跳转到个人中心')
  }
}
</script>

<style scoped>
.top-header {
  height: 60px;
  background: #141b22;
  border-bottom: 1px solid #2a3440;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  flex-shrink: 0;
  --el-header-padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
  min-width: 0;
}

.collapse-btn {
  font-size: 20px;
  color: #8b9aab;
  cursor: pointer;
  transition: color 0.2s ease;
  flex-shrink: 0;
}

.collapse-btn:hover {
  color: #ff9a76;
}

.breadcrumb {
  font-size: 13px;
}

.breadcrumb :deep(.el-breadcrumb__inner),
.breadcrumb :deep(.el-breadcrumb__inner a) {
  color: #8b9aab;
  font-weight: 400;
}

.breadcrumb :deep(.el-breadcrumb__inner.is-link:hover) {
  color: #ff9a76;
}

.breadcrumb :deep(.el-breadcrumb__separator) {
  color: #4a5a6a;
}

.breadcrumb :deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
  color: #e8edf2;
  font-weight: 500;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.role-badge {
  display: flex;
  align-items: center;
  gap: 4px;
  background: linear-gradient(135deg, #ff9a76, #ff7e5f) !important;
  border: none !important;
  font-weight: 500;
  font-size: 12px;
}

.role-badge .el-icon {
  font-size: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 10px;
  border-radius: 10px;
  transition: background 0.2s ease;
}

.user-info:hover {
  background: rgba(255, 255, 255, 0.04);
}

.user-avatar {
  background: linear-gradient(135deg, #ff9a76, #ff7e5f);
  color: #fff;
  font-weight: 600;
}

.user-name {
  font-size: 13px;
  color: #e8edf2;
}

.user-info .el-icon {
  color: #8b9aab;
  font-size: 12px;
}

@media (max-width: 768px) {
  .breadcrumb {
    display: none;
  }

  .user-name {
    display: none;
  }

  .role-badge {
    display: none;
  }
}
</style>