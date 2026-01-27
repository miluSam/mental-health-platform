<script setup lang="ts">
defineOptions({ name: 'StudentList' });
</script>

<template>
  <div class="page-container">
    <ElPageHeader title="负责学生列表" @back="$router.back()" />
    
    <ElCard class="mt-4">
      <template #header>
        <div class="flex justify-between items-center">
          <span>学生管理</span>
          <ElInput placeholder="搜索学生" style="width: 200px" />
        </div>
      </template>
      <ElEmpty description="暂无学生数据" />
    </ElCard>
  </div>
</template>

<style scoped>
.page-container {
  padding: 20px;
}
</style>
