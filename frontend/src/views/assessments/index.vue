<script setup lang="ts">
import { ref } from 'vue';

defineOptions({ name: 'MyAssessments' });

// 模拟数据
const assessments = ref([
  {
    id: 1,
    scaleName: 'SCL-90症状自评量表',
    status: '已完成',
    startTime: '2024-01-15 10:30',
    completeTime: '2024-01-15 10:45',
    totalScore: 85,
    riskLevel: '低风险'
  },
  {
    id: 2,
    scaleName: 'SAS焦虑自评量表',
    status: '进行中',
    startTime: '2024-01-20 14:20',
    completeTime: '-',
    totalScore: null,
    riskLevel: '-'
  }
]);
</script>

<template>
  <div class="page-container">
    <ElPageHeader title="我的测评记录" @back="$router.back()" />
    
    <ElCard class="mt-4">
      <ElTable :data="assessments" stripe>
        <ElTableColumn prop="scaleName" label="量表名称" />
        <ElTableColumn prop="status" label="状态">
          <template #default="{ row }">
            <ElTag :type="row.status === '已完成' ? 'success' : 'warning'">
              {{ row.status }}
            </ElTag>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="startTime" label="开始时间" />
        <ElTableColumn prop="completeTime" label="完成时间" />
        <ElTableColumn prop="totalScore" label="总分" />
        <ElTableColumn prop="riskLevel" label="风险等级">
          <template #default="{ row }">
            <ElTag v-if="row.riskLevel !== '-'" :type="row.riskLevel === '低风险' ? 'success' : 'danger'">
              {{ row.riskLevel }}
            </ElTag>
            <span v-else>-</span>
          </template>
        </ElTableColumn>
        <ElTableColumn label="操作" width="200">
          <template #default="{ row }">
            <ElButton v-if="row.status === '已完成'" type="primary" link>
              查看报告
            </ElButton>
            <ElButton v-else type="warning" link>
              继续测评
            </ElButton>
          </template>
        </ElTableColumn>
      </ElTable>
    </ElCard>
  </div>
</template>

<style scoped>
.page-container {
  padding: 20px;
}
</style>
