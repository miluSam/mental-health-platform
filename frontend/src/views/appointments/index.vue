<script setup lang="ts">
defineOptions({ name: 'MyAppointments' });
</script>

<template>
  <div class="page-container">
    <ElPageHeader title="咨询预约管理" @back="$router.back()" />
    
    <ElCard class="mt-4">
      <template #header>
        <div class="flex justify-between items-center">
          <span>我的预约</span>
          <ElButton type="primary">新建预约</ElButton>
        </div>
      </template>
      <ElEmpty description="暂无预约记录" />
    </ElCard>
  </div>
</template>

<style scoped>
.page-container {
  padding: 20px;
}
</style>
