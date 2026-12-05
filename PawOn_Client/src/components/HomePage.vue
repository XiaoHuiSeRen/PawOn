<template>
  <div class="common-layout">
    <el-container class="layout-container">
      <el-header v-if="!route.meta.HideNavigation" class="header">
        <navigation class="navigation"/>
      </el-header>
      <el-main class="main">
        <RouterView/>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import Navigation from "@/components/Navigation.vue";
import {useRoute} from "vue-router";

defineOptions({name: 'HomePage'})

const route = useRoute()

</script>

<style scoped>
.common-layout {
  height: 100%;
  width: auto;
}

.header {
  width: 100%;
  height: 60px;
  background-color: #ffffff;
  position: fixed;
  z-index: 9999;
}

.main {
  margin-top: 60px;
  overflow: hidden;
}

.el-main {
  --el-main-padding: 0px
}

.el-footer {
  --el-footer-padding: 0px
}
</style>

<style>
.layout-container .main:has(
.admin-layout,.login-page,.volunteer-layout,.station-layout
) {
  margin-top: 0 !important;
}


</style>