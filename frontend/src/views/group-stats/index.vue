<script setup lang="ts">
defineOptions({ name: 'GroupStats' });
</script>

<template>
  <div class="page-container">
    <ElPageHeader title="群体数据统计" @back="$router.back()" />
    
    <div class="mt-4">
      <ElRow :gutter="20">
        <ElCol :span="6">
          <ElCard>
            <div class="stat-card">
              <div class="stat-value">1,234</div>
              <div class="stat-label">总测评人数</div>
            </div>
          </ElCard>
        </ElCol>
        <ElCol :span="6">
          <ElCard>
            <div class="stat-card">
              <div class="stat-value text-green-500">856</div>
              <div class="stat-label">低风险</div>
            </div>
          </ElCard>
        </ElCol>
        <ElCol :span="6">
          <ElCard>
            <div class="stat-card">
              <div class="stat-value text-orange-500">312</div>
              <div class="stat-label">中风险</div>
            </div>
          </ElCard>
        </ElCol>
        <ElCol :span="6">
          <ElCard>
            <div class="stat-card">
              <div class="stat-value text-red-500">66</div>
              <div class="stat-label">高风险</div>
            </div>
          </ElCard>
        </ElCol>
      </ElRow>
      
      <ElCard class="mt-4">
        <div style="height: 400px; display: flex; align-items: center; justify-content: center;">
          <ElEmpty description="图表功能开发中" />
        </div>
      </ElCard>
    </div>
  </div>
</template>

<style scoped>
.page-container {
  padding: 20px;
}

.stat-card {
  text-align: center;
  padding: 20px 0;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}
</style>
