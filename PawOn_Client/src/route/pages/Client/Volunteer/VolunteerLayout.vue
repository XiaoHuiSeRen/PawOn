<template>
  <div class="volunteer-layout">
    <!-- 顶部状态栏占位 (适配刘海屏) -->
    <div class="safe-area-top"></div>

    <!-- 页面内容区 -->
    <div class="layout-content">
      <router-view />
    </div>

    <!-- 底部导航栏 -->
    <div class="tabbar">
      <div
          class="tabbar-item"
          :class="{ active: route.path.includes('/hall') }"
          @click="switchTab('/volunteer/hall')"
      >
        <el-icon :size="22"><Compass /></el-icon>
        <span>接单大厅</span>
      </div>
      <div
          class="tabbar-item"
          :class="{ active: route.path.includes('/tasks') }"
          @click="switchTab('/volunteer/tasks')"
      >
        <el-icon :size="22"><Tickets /></el-icon>
        <span>我的任务</span>
      </div>
      <div
          class="tabbar-item"
          :class="{ active: route.path.includes('/profile') }"
          @click="switchTab('/volunteer/profile')"
      >
        <el-icon :size="22"><UserFilled /></el-icon>
        <span>个人中心</span>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { useRoute, useRouter } from 'vue-router'
import { Compass, Tickets, UserFilled } from '@element-plus/icons-vue'
import { onMounted } from 'vue'

defineOptions({ name: 'VolunteerLayout' })

const route = useRoute()
const router = useRouter()

// 自定义 Tab 切换
const switchTab = (path: string) => {
  if (route.path === path) return
  // 核心1：Tab 切换使用 replace，绝对不产生历史记录堆栈，避免微信出现黑条
  router.replace(path)
}

onMounted(() => {
  // 核心2：确保进入这个页面时，替换掉当前历史记录，防止黑条出现
  router.replace(route.fullPath)
})
</script>

<style scoped>
/* 全局锁定高度，阻断页面级滚动 */
:global(html), :global(body) {
  margin: 0;
  padding: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
  -webkit-text-size-adjust: 100% !important;
}

.volunteer-layout {
  display: flex;
  flex-direction: column;
  height: 100vh;
  height: 100dvh;
  width: 100vw;
  overflow: hidden;
  background-color: #0e1217;
}

.safe-area-top {
  height: env(safe-area-inset-top, 20px);
  background: #141b22;
  flex-shrink: 0;
}

.layout-content {
  flex: 1;
  width: 100%;
  overflow: hidden;
  position: relative;
}

/* 底部导航栏 */
.tabbar {
  display: flex;
  justify-content: space-around;
  align-items: center;
  height: 75px;
  background-color: #141b22;
  border-top: 1px solid #2a3440;
  padding-bottom: calc(12px + env(safe-area-inset-bottom));
  flex-shrink: 0;
  z-index: 99;
}

.tabbar-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  color: #4a5a6a;
  font-size: 11px;
  flex: 1;
  height: 100%;
  cursor: pointer;
}

.tabbar-item.active {
  color: #ff9a76;
}

.tabbar-item.active .el-icon {
  transform: scale(1.1);
}
</style>