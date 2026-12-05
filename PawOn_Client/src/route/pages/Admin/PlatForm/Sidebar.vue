<template>
  <div class="sidebar-inner">
    <!-- Logo -->
    <div class="logo">
      <span class="logo-icon">
        <img style="height: 30px" src="@/components/icons/kitty_logo.ico" alt="爪安">
      </span>
      <transition name="fade">
        <span v-show="!isCollapse" class="logo-text">
          <span class="logo-brand">爪安</span>
          <span class="logo-role">{{ roleLabel }}</span>
        </span>
      </transition>
    </div>

    <!-- 菜单 -->
    <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        background-color="transparent"
        text-color="#8b9aab"
        active-text-color="#ff9a76"
        router
        class="sidebar-menu"
    >
      <template v-for="group in menuGroups" :key="group.title">
        <div class="menu-group-title" v-show="!isCollapse">{{ group.title }}</div>

        <template v-for="item in group.items" :key="item.index">
          <el-menu-item v-if="!item.children" :index="item.index">
            <el-icon><component :is="item.icon" /></el-icon>
            <template #title>{{ item.title }}</template>
          </el-menu-item>

          <el-sub-menu v-else :index="item.index">
            <template #title>
              <el-icon><component :is="item.icon" /></el-icon>
              <span>{{ item.title }}</span>
            </template>
            <el-menu-item
                v-for="child in item.children"
                :key="child.index"
                :index="child.index"
            >
              {{ child.title }}
            </el-menu-item>
          </el-sub-menu>
        </template>
      </template>
    </el-menu>
  </div>
</template>

<script lang="ts" setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import {
  Odometer,
  Postcard,
  House,
  User,
  DocumentChecked,
  Money,
  Setting,
  OfficeBuilding,
  Calendar,
  Avatar,
  Opportunity,
  List
} from '@element-plus/icons-vue'

defineOptions({ name: 'AdminSidebar' })

const props = defineProps<{
  collapse: boolean
}>()

const route = useRoute()

const isCollapse = computed(() => props.collapse)
const activeMenu = computed(() => route.path)

const isPlatform = computed(() => route.path.startsWith('/admin/platform'))
const isStation = computed(() => route.path.startsWith('/admin/station'))

const roleLabel = computed(() => {
  if (isPlatform.value) return '平台端'
  if (isStation.value) return '救助站'
  return ''
})

// ==================== 平台端菜单 ====================
const platformMenuGroups = [
  {
    title: '全局总览',
    items: [
      { index: '/admin/platform/dashboard', title: '平台仪表盘', icon: Odometer }
    ]
  },
  {
    title: '资源管理',
    items: [
      { index: '/admin/platform/animals', title: '动物总览', icon: Postcard },
      { index: '/admin/platform/stations', title: '救助站管理', icon: House },
      { index: '/admin/platform/users', title: '用户管理', icon: User },
      { index: '/admin/platform/volunteers', title: '志愿者管理', icon: Avatar },
      { index: '/admin/platform/aids', title: '援助管理', icon: Opportunity }
    ]
  },
  {
    title: '业务审核',
    items: [
      { index: '/admin/platform/adoption', title: '领养申请（全平台）', icon: DocumentChecked },
      { index: '/admin/platform/station', title: '救助站申请审核', icon: OfficeBuilding },
      { index: '/admin/platform/volunteerApply', title: '志愿者申请审核', icon: List },
      { index: '/admin/platform/donation', title: '捐赠记录（全平台）', icon: Money }
    ]
  },
  {
    title: '委托发布',
    items: [
      { index: '/admin/platform/commissions', title: '委托发布', icon: Calendar }
    ]
  },
  {
    title: '系统配置',
    items: [
      {
        index: '/admin/platform/settings',
        title: '系统设置',
        icon: Setting,
        children: [
          { index: '/admin/platform/settings/basic', title: '基础配置' },
          { index: '/admin/platform/settings/roles', title: '角色权限' }
        ]
      }
    ]
  }
] as any[]

const menuGroups = computed(() => {
  if (isPlatform.value) return platformMenuGroups
  return []
})
</script>

<style scoped>
.sidebar-inner {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #141b22;
  overflow: hidden;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  height: 60px;
  padding: 0 18px;
  border-bottom: 1px solid #2a3440;
  flex-shrink: 0;
  overflow: hidden;
}

.logo-icon {
  font-size: 24px;
  flex-shrink: 0;
}

.logo-text {
  display: flex;
  align-items: baseline;
  gap: 6px;
  white-space: nowrap;
  letter-spacing: 1px;
}

.logo-brand {
  font-size: 16px;
  font-weight: 600;
  color: #e8edf2;
}

.logo-role {
  font-size: 11px;
  font-weight: 400;
  color: #ff9a76;
  padding: 1px 6px;
  border: 1px solid rgba(255, 154, 118, 0.4);
  border-radius: 6px;
  letter-spacing: 0;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.sidebar-menu {
  flex: 1;
  border-right: none;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 8px 0;
}

.menu-group-title {
  font-size: 11px;
  font-weight: 500;
  color: #4a5a6a;
  text-transform: uppercase;
  letter-spacing: 1.5px;
  padding: 12px 20px 4px;
  user-select: none;
}

.sidebar-menu :deep(.el-menu-item),
.sidebar-menu :deep(.el-sub-menu__title) {
  height: 46px;
  line-height: 46px;
  margin: 2px 8px;
  border-radius: 10px;
  font-size: 14px;
  transition: color 0.18s ease;
}

/* ========== 彻底去掉所有 hover / active 的背景高光 ========== */

/* 普通 hover：无背景，只改文字颜色 */
.sidebar-menu :deep(.el-menu-item:hover),
.sidebar-menu :deep(.el-sub-menu__title:hover) {
  background-color: transparent !important;
  color: #ff9a76 !important;
}

/* 选中项：无背景，只改文字/图标颜色 */
.sidebar-menu :deep(.el-menu-item.is-active) {
  background-color: transparent !important;
  color: #ff9a76 !important;
  font-weight: 500;
}

/* 折叠状态下，hover 和选中都不带背景/光晕 */
.sidebar-menu :deep(.el-menu--collapse .el-menu-item),
.sidebar-menu :deep(.el-menu--collapse .el-sub-menu__title) {
  background-color: transparent !important;
}

.sidebar-menu :deep(.el-menu--collapse .el-menu-item:hover),
.sidebar-menu :deep(.el-menu--collapse .el-sub-menu__title:hover) {
  background-color: transparent !important;
  color: #ff9a76 !important;
  box-shadow: none !important;
}

.sidebar-menu :deep(.el-menu--collapse .el-menu-item.is-active) {
  background-color: transparent !important;
  color: #ff9a76 !important;
}

/* 子菜单内的项：同样无背景 */
.sidebar-menu :deep(.el-sub-menu .el-menu-item) {
  margin: 2px 8px 2px 20px;
  min-width: auto;
}

.sidebar-menu :deep(.el-sub-menu .el-menu-item:hover) {
  background-color: transparent !important;
  color: #ff9a76 !important;
}

.sidebar-menu :deep(.el-sub-menu .el-menu-item.is-active) {
  background-color: transparent !important;
  color: #ff9a76 !important;
}

/* 滚动条 */
.sidebar-menu::-webkit-scrollbar {
  width: 4px;
}

.sidebar-menu::-webkit-scrollbar-thumb {
  background: #2a3440;
  border-radius: 2px;
}
</style>