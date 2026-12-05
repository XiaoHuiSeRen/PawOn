<template>
  <el-scrollbar>
    <div class="main_container">
      <HomePage/>
    </div>
  </el-scrollbar>
</template>

<script setup lang="ts">
import HomePage from "@/components/HomePage.vue";


</script>

<style scoped>
.main_container {
  height: 100%;
  width: auto;
  background-color: rgb(241, 241, 241);
}
</style>
