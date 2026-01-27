<script setup lang="ts">
defineOptions({ name: 'AssessmentReports' });
</script>

<template>
  <div class="page-container">
    <ElPageHeader title="测评报告查看" @back="$router.back()" />
    
    <ElCard class="mt-4">
      <ElEmpty description="暂无测评报告" />
    </ElCard>
  </div>
</template>

<style scoped>
.page-container {
  padding: 20px;
}
</style>
