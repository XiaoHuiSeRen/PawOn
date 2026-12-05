<template>
  <div class="admin-layout">
    <!-- 左侧 Aside（占满左侧整个高度） -->
    <div
        class="layout-aside"
        :style="{ width: isCollapse ? '64px' : '220px' }"
    >
      <Sidebar :collapse="isCollapse" />
    </div>

    <!-- 右侧主体：Header + Main -->
    <div class="layout-right">
      <!-- 顶部 Header -->
      <div class="layout-header">
        <TopHeader
            :collapse="isCollapse"
            @toggle-collapse="isCollapse = !isCollapse"
        />
      </div>

      <!-- 内容区 Main -->
      <div class="layout-main">
        <RouterView />
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue'
import { RouterView } from 'vue-router'
import Sidebar from '@/route/pages/Admin/Station/StationSidebar.vue'
import TopHeader from '@/route/pages/Admin/Station/StationTopHeader.vue'

defineOptions({ name: 'StationLayout' })

const isCollapse = ref(false)

// 侧边栏折叠状态变化后，等 CSS 过渡动画完成，再派发 resize 事件
// 让子页面（如 Dashboard）有机会调用 ECharts 的 resize()
watch(isCollapse, () => {
  setTimeout(() => {
    window.dispatchEvent(new Event('layout-resize'))
  }, 320) // 略大于 CSS transition 的 0.28s
})
</script>

<style scoped>
/* ==================== 外层：横向 flex ==================== */
.admin-layout {
  width: 100vw;
  height: 100vh;
  display: flex;
  flex-direction: row;
  overflow: hidden;
  background: #0e1217;
}

/* ==================== 左侧 Aside（整列） ==================== */
.layout-aside {
  height: 100%;
  flex-shrink: 0;
  background: #141b22;
  border-right: 1px solid #2a3440;
  transition: width 0.28s ease;
  overflow: hidden;
}

/* ==================== 右侧主体（纵向 flex） ==================== */
.layout-right {
  flex: 1;
  min-width: 0;
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* ==================== 顶部 Header ==================== */
.layout-header {
  width: 100%;
  height: 60px;
  flex-shrink: 0;
  background: #141b22;
  border-bottom: 1px solid #2a3440;
  overflow: hidden;
}

/* ==================== 内容区 Main ==================== */
.layout-main {
  flex: 1;
  min-height: 0;
  padding: 11px 24px 24px;
  overflow-y: auto;
  background: #0e1217;
}

.layout-main::-webkit-scrollbar {
  width: 6px;
}

.layout-main::-webkit-scrollbar-thumb {
  background: #2a3440;
  border-radius: 3px;
}

@media (max-width: 768px) {
  .layout-main {
    padding: 0 16px 16px;
  }
}
</style>