<template>
  <div class="tabbar">
    <div
        class="tabbar-item"
        :class="{ active: modelValue === 'hall' }"
        @click="updateTab('hall')"
    >
      <el-icon :size="22"><Compass /></el-icon>
      <span>接单大厅</span>
    </div>
    <div
        class="tabbar-item"
        :class="{ active: modelValue === 'tasks' }"
        @click="updateTab('tasks')"
    >
      <el-icon :size="22"><Tickets /></el-icon>
      <span>我的任务</span>
    </div>
    <div
        class="tabbar-item"
        :class="{ active: modelValue === 'profile' }"
        @click="updateTab('profile')"
    >
      <el-icon :size="22"><UserFilled /></el-icon>
      <span>个人中心</span>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { Compass, Tickets, UserFilled } from '@element-plus/icons-vue'

defineOptions({ name: 'VolunteerTabBar' })

const props = defineProps<{
  modelValue: string
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', value: string): void
}>()

const updateTab = (val: string) => {
  emit('update:modelValue', val)
}
</script>

<style scoped>
.tabbar {
  display: flex;
  justify-content: space-around;
  align-items: center;
  height: 75px;
  background-color: #141b22;
  border-top: 1px solid #2a3440;
  padding-bottom: calc(12px + env(safe-area-inset-bottom));
  flex-shrink: 0;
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
  transition: all 0.2s;
}

.tabbar-item.active {
  color: #ff9a76;
}

.tabbar-item.active .el-icon {
  transform: scale(1.1);
}
</style>