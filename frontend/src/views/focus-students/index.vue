<script setup lang="ts">
defineOptions({ name: 'FocusStudents' });
</script>

<template>
  <div class="page-container">
    <ElPageHeader title="重点关注学生" @back="$router.back()" />
    
    <ElCard class="mt-4">
      <ElEmpty description="暂无重点关注学生" />
    </ElCard>
  </div>
</template>

<style scoped>
.page-container {
  padding: 20px;
}
</style>
