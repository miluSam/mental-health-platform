<script setup lang="ts">
import { ref, computed } from 'vue';
import { ElMessage } from 'element-plus';

defineOptions({ name: 'AssessmentReports' });

const activeTab = ref('all');
const searchText = ref('');

const reports = ref([
  {
    id: 1,
    scaleName: 'SCL-90症状自评量表',
    scaleType: '心理健康',
    completeTime: '2024-01-15 10:45',
    totalScore: 85,
    riskLevel: 'low',
    hasIntervention: true,
    summary: '整体心理健康状况良好，各维度得分均在正常范围内。'
  },
  {
    id: 2,
    scaleName: 'SDS抑郁自评量表',
    scaleType: '抑郁评估',
    completeTime: '2024-01-10 09:30',
    totalScore: 72,
    riskLevel: 'medium',
    hasIntervention: true,
    summary: '存在轻度抑郁倾向，建议关注情绪变化，必要时寻求专业帮助。'
  },
  {
    id: 3,
    scaleName: 'SAS焦虑自评量表',
    scaleType: '焦虑评估',
    completeTime: '2024-01-05 16:20',
    totalScore: 58,
    riskLevel: 'low',
    hasIntervention: false,
    summary: '焦虑水平在正常范围内，保持良好的生活习惯即可。'
  }
]);

const riskLevelMap: Record<string, { label: string; type: any; color: string }> = {
  low: { label: '低风险', type: 'success', color: '#67C23A' },
  medium: { label: '中风险', type: 'warning', color: '#E6A23C' },
  high: { label: '高风险', type: 'danger', color: '#F56C6C' }
};

const filteredReports = computed(() => {
  let result = reports.value;
  
  if (activeTab.value !== 'all') {
    result = result.filter(item => item.riskLevel === activeTab.value);
  }
  
  if (searchText.value) {
    result = result.filter(item => 
      item.scaleName.includes(searchText.value) || 
      item.scaleType.includes(searchText.value)
    );
  }
  
  return result;
});

function handleViewDetail(row: any) {
  ElMessage.info(`查看详细报告：${row.scaleName}`);
}

function handleDownload(row: any) {
  ElMessage.success(`下载报告：${row.scaleName}`);
}

function handlePrint(row: any) {
  ElMessage.info(`打印报告：${row.scaleName}`);
}
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">测评报告查看</h2>
      <p class="page-desc">查看已完成测评的详细报告和干预建议</p>
    </div>
    
    <ElCard class="mt-4">
      <template #header>
        <div class="flex justify-between items-center">
          <ElTabs v-model="activeTab" class="flex-1">
            <ElTabPane label="全部报告" name="all" />
            <ElTabPane label="低风险" name="low" />
            <ElTabPane label="中风险" name="medium" />
            <ElTabPane label="高风险" name="high" />
          </ElTabs>
          <ElInput 
            v-model="searchText" 
            placeholder="搜索报告" 
            style="width: 250px"
            clearable
          >
            <template #prefix>
              <i class="i-carbon-search" />
            </template>
          </ElInput>
        </div>
      </template>
      
      <div v-if="filteredReports.length > 0" class="reports-grid">
        <ElCard 
          v-for="report in filteredReports" 
          :key="report.id" 
          class="report-card"
          shadow="hover"
        >
          <div class="report-header">
            <div class="flex items-start justify-between">
              <div class="flex-1">
                <h3 class="report-title">{{ report.scaleName }}</h3>
                <div class="report-meta">
                  <ElTag size="small" type="info">{{ report.scaleType }}</ElTag>
                  <span class="text-gray-500 text-sm ml-2">{{ report.completeTime }}</span>
                </div>
              </div>
              <ElTag :type="riskLevelMap[report.riskLevel].type" size="large">
                {{ riskLevelMap[report.riskLevel].label }}
              </ElTag>
            </div>
          </div>
          
          <div class="report-content">
            <div class="score-display">
              <div class="score-label">总分</div>
              <div class="score-value" :style="{ color: riskLevelMap[report.riskLevel].color }">
                {{ report.totalScore }}
              </div>
            </div>
            
            <div class="report-summary">
              <div class="summary-label">
                <i class="i-carbon-document" />
                报告摘要
              </div>
              <p class="summary-text">{{ report.summary }}</p>
            </div>
            
            <div v-if="report.hasIntervention" class="intervention-badge">
              <i class="i-carbon-warning-alt" />
              包含干预建议
            </div>
          </div>
          
          <div class="report-actions">
            <ElButton type="primary" @click="handleViewDetail(report)">
              <i class="i-carbon-view mr-1" />
              查看详情
            </ElButton>
            <ElButton @click="handleDownload(report)">
              <i class="i-carbon-download mr-1" />
              下载
            </ElButton>
            <ElButton @click="handlePrint(report)">
              <i class="i-carbon-printer mr-1" />
              打印
            </ElButton>
          </div>
        </ElCard>
      </div>
      
      <div v-else class="py-8">
        <ElEmpty description="暂无测评报告" />
      </div>
    </ElCard>
  </div>
</template>

<style scoped>
.page-container {
  padding: 20px;
}
</style>


<style scoped>
.page-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 8px;
}

.page-desc {
  color: #666;
  font-size: 14px;
}

.reports-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 20px;
}

.report-card {
  transition: all 0.3s;
}

.report-header {
  margin-bottom: 16px;
}

.report-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
}

.report-meta {
  display: flex;
  align-items: center;
}

.report-content {
  margin-bottom: 16px;
}

.score-display {
  text-align: center;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 16px;
}

.score-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.score-value {
  font-size: 48px;
  font-weight: bold;
}

.report-summary {
  margin-bottom: 12px;
}

.summary-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 8px;
  color: #333;
}

.summary-text {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

.intervention-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 12px;
  background: #fff3e0;
  color: #e65100;
  border-radius: 4px;
  font-size: 12px;
}

.report-actions {
  display: flex;
  gap: 8px;
  padding-top: 16px;
  border-top: 1px solid #eee;
}
</style>
