<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { fetchReportList, fetchReportDetail } from '@/service/api/report';
import { submitFeedback } from '@/service/api/feedback';

defineOptions({ name: 'AssessmentReports' });

const loading = ref(false);
const activeTab = ref('all');
const searchText = ref('');
const reports = ref<Api.Report.ReportDetail[]>([]);

const detailDialogVisible = ref(false);
const currentReport = ref<Api.Report.ReportDetail | null>(null);

// 量表评价相关
const showEvaluateDialog = ref(false);
const evaluateForm = ref({
  rating: 5,
  content: ''
});

const riskLevelMap: Record<string, { label: string; type: any; color: string }> = {
  LOW: { label: '低风险', type: 'success', color: '#67C23A' },
  MEDIUM: { label: '中风险', type: 'warning', color: '#E6A23C' },
  HIGH: { label: '高风险', type: 'danger', color: '#F56C6C' }
};

const filteredReports = computed(() => {
  let result = reports.value;
  if (activeTab.value !== 'all') {
    result = result.filter(item => item.riskLevel === activeTab.value.toUpperCase());
  }
  if (searchText.value) {
    result = result.filter(item => 
      item.scaleName?.includes(searchText.value) || 
      item.scaleCategory?.includes(searchText.value)
    );
  }
  return result;
});

async function loadReports() {
  loading.value = true;
  try {
    const { data, error } = await fetchReportList();
    if (!error && data) {
      reports.value = data;
    }
  } finally {
    loading.value = false;
  }
}

async function handleViewDetail(report: Api.Report.ReportDetail) {
  loading.value = true;
  try {
    const { data, error } = await fetchReportDetail(report.assessmentId);
    if (!error && data) {
      currentReport.value = data;
      detailDialogVisible.value = true;
    } else {
      ElMessage.error('获取报告详情失败');
    }
  } finally {
    loading.value = false;
  }
}

function handleDownload(report: Api.Report.ReportDetail) {
  const content = generateReportText(report);
  const blob = new Blob([content], { type: 'text/plain;charset=utf-8' });
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = `${report.scaleName}_测评报告.txt`;
  link.click();
  URL.revokeObjectURL(url);
  ElMessage.success('报告下载成功');
}

function generateReportText(report: Api.Report.ReportDetail): string {
  let text = `心理健康测评报告\n${'='.repeat(50)}\n\n`;
  text += `量表名称：${report.scaleName}\n`;
  text += `完成时间：${report.completeTime}\n`;
  text += `总分：${report.totalScore}\n`;
  text += `风险等级：${report.riskLevelText}\n\n`;
  text += `总体评估\n${'-'.repeat(30)}\n${report.overallEvaluation}\n\n`;
  if (report.dimensionScores?.length) {
    text += `维度得分\n${'-'.repeat(30)}\n`;
    report.dimensionScores.forEach(dim => {
      text += `• ${dim.dimensionName}：${dim.score}分 (${dim.levelText})\n`;
    });
    text += '\n';
  }
  text += `风险分析\n${'-'.repeat(30)}\n${report.riskAnalysis}\n\n`;
  text += `改善建议\n${'-'.repeat(30)}\n${report.suggestions}\n`;
  return text;
}

function getRiskInfo(level: string) {
  return riskLevelMap[level?.toUpperCase()] || riskLevelMap.LOW;
}

function formatDateTime(dateStr: string) {
  if (!dateStr) return '-';
  return dateStr.replace('T', ' ').substring(0, 16);
}

function getDimensionLevelColor(level: string) {
  switch (level) {
    case 'good': return '#67C23A';
    case 'normal': return '#409EFF';
    case 'attention': return '#E6A23C';
    case 'warning': return '#F56C6C';
    default: return '#909399';
  }
}

function getResourceIcon(type: string) {
  switch (type) {
    case 'document': return 'i-carbon-document';
    case 'audio': return 'i-carbon-music';
    case 'video': return 'i-carbon-video';
    case 'service': return 'i-carbon-user-avatar';
    case 'hotline': return 'i-carbon-phone';
    default: return 'i-carbon-link';
  }
}

// 打开量表评价弹窗
function openEvaluateDialog(report: Api.Report.ReportDetail) {
  evaluateForm.value = {
    rating: 5,
    content: ''
  };
  currentReport.value = report;
  showEvaluateDialog.value = true;
}

// 提交量表评价
async function handleSubmitEvaluation() {
  if (!currentReport.value) return;
  
  loading.value = true;
  try {
    const { error } = await submitFeedback({
      feedbackType: 'SCALE_EVALUATION',
      relatedId: currentReport.value.scaleId,
      title: `${currentReport.value.scaleName} 评价`,
      content: evaluateForm.value.content || '用户评价',
      rating: evaluateForm.value.rating
    });
    if (!error) {
      ElMessage.success('评价提交成功，感谢您的反馈！');
      showEvaluateDialog.value = false;
    }
  } finally {
    loading.value = false;
  }
}

onMounted(() => {
  loadReports();
});
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">测评报告查看</h2>
      <p class="page-desc">查看已完成测评的详细报告和干预建议</p>
    </div>
    
    <ElCard class="mt-4" v-loading="loading">
      <template #header>
        <div class="flex justify-between items-center">
          <ElTabs v-model="activeTab" class="flex-1">
            <ElTabPane label="全部报告" name="all" />
            <ElTabPane label="低风险" name="low" />
            <ElTabPane label="中风险" name="medium" />
            <ElTabPane label="高风险" name="high" />
          </ElTabs>
          <ElInput v-model="searchText" placeholder="搜索报告" style="width: 250px" clearable>
            <template #prefix><i class="i-carbon-search" /></template>
          </ElInput>
        </div>
      </template>
      
      <div v-if="filteredReports.length > 0" class="reports-grid">
        <ElCard v-for="report in filteredReports" :key="report.id" class="report-card" shadow="hover">
          <div class="report-header">
            <div class="flex items-start justify-between">
              <div class="flex-1">
                <h3 class="report-title">{{ report.scaleName }}</h3>
                <div class="report-meta">
                  <ElTag size="small" type="info">{{ report.scaleCategory || '心理健康' }}</ElTag>
                  <span class="text-gray-500 text-sm ml-2">{{ formatDateTime(report.completeTime) }}</span>
                </div>
              </div>
              <ElTag :type="getRiskInfo(report.riskLevel).type" size="large">
                {{ report.riskLevelText }}
              </ElTag>
            </div>
          </div>
          
          <div class="report-content">
            <div class="score-display">
              <div class="score-label">总分</div>
              <div class="score-value" :style="{ color: getRiskInfo(report.riskLevel).color }">
                {{ report.totalScore }}
              </div>
            </div>
            <div class="report-summary">
              <div class="summary-label"><i class="i-carbon-document" />报告摘要</div>
              <p class="summary-text">{{ report.overallEvaluation?.substring(0, 100) }}...</p>
            </div>
            <div v-if="report.hasIntervention" class="intervention-badge">
              <i class="i-carbon-warning-alt" />包含干预建议
            </div>
          </div>
          
          <div class="report-actions">
            <ElButton type="primary" @click="handleViewDetail(report)">
              <i class="i-carbon-view mr-1" />查看详情
            </ElButton>
            <ElButton @click="handleDownload(report)">
              <i class="i-carbon-download mr-1" />下载
            </ElButton>
            <ElButton type="success" @click="openEvaluateDialog(report)">
              <i class="i-carbon-star mr-1" />评价量表
            </ElButton>
          </div>
        </ElCard>
      </div>
      
      <div v-else class="py-8"><ElEmpty description="暂无测评报告" /></div>
    </ElCard>

    <!-- 报告详情弹窗 -->
    <ElDialog v-model="detailDialogVisible" :title="currentReport?.scaleName + ' - 测评报告'" width="800px" top="5vh">
      <div v-if="currentReport" class="report-detail">
        <div class="detail-section">
          <div class="detail-header">
            <ElTag :type="getRiskInfo(currentReport.riskLevel).type" size="large">
              {{ currentReport.riskLevelText }}
            </ElTag>
            <span class="detail-time">完成时间：{{ formatDateTime(currentReport.completeTime) }}</span>
          </div>
          <div class="detail-score">
            <span class="score-label">总分</span>
            <span class="score-value" :style="{ color: getRiskInfo(currentReport.riskLevel).color }">
              {{ currentReport.totalScore }}
            </span>
          </div>
        </div>
        
        <div class="detail-section">
          <h4 class="section-title"><i class="i-carbon-analytics mr-2" />总体评估</h4>
          <p class="section-content">{{ currentReport.overallEvaluation }}</p>
        </div>
        
        <div v-if="currentReport.dimensionScores?.length" class="detail-section">
          <h4 class="section-title"><i class="i-carbon-chart-bar mr-2" />维度得分</h4>
          <div class="dimension-list">
            <div v-for="dim in currentReport.dimensionScores" :key="dim.dimensionId" class="dimension-item">
              <div class="dimension-header">
                <span class="dimension-name">{{ dim.dimensionName }}</span>
                <span class="dimension-score">
                  {{ dim.score }}分
                  <ElTag size="small" :color="getDimensionLevelColor(dim.level)" effect="dark">
                    {{ dim.levelText }}
                  </ElTag>
                </span>
              </div>
              <ElProgress :percentage="dim.percentage" :color="getDimensionLevelColor(dim.level)" :stroke-width="12" />
              <p v-if="dim.description" class="dimension-desc">{{ dim.description }}</p>
            </div>
          </div>
        </div>
        
        <div class="detail-section">
          <h4 class="section-title"><i class="i-carbon-warning mr-2" />风险分析</h4>
          <p class="section-content whitespace-pre-line">{{ currentReport.riskAnalysis }}</p>
        </div>
        
        <div class="detail-section">
          <h4 class="section-title"><i class="i-carbon-idea mr-2" />改善建议</h4>
          <p class="section-content whitespace-pre-line">{{ currentReport.suggestions }}</p>
        </div>
        
        <div v-if="currentReport.resources?.length" class="detail-section">
          <h4 class="section-title"><i class="i-carbon-bookmark mr-2" />资源推荐</h4>
          <div class="resource-list">
            <div v-for="(res, index) in currentReport.resources" :key="index" class="resource-item">
              <i :class="getResourceIcon(res.type)" class="resource-icon" />
              <div class="resource-info">
                <span class="resource-title">{{ res.title }}</span>
                <span class="resource-desc">{{ res.description }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <template #footer>
        <ElButton @click="detailDialogVisible = false">关闭</ElButton>
        <ElButton type="primary" @click="handleDownload(currentReport!)">
          <i class="i-carbon-download mr-1" />下载报告
        </ElButton>
      </template>
    </ElDialog>

    <!-- 量表评价弹窗 -->
    <ElDialog v-model="showEvaluateDialog" title="评价量表" width="500px" destroy-on-close>
      <div class="evaluate-form">
        <div class="evaluate-scale-name">
          {{ currentReport?.scaleName }}
        </div>
        
        <div class="evaluate-item">
          <div class="evaluate-label">您对该量表的评分</div>
          <ElRate v-model="evaluateForm.rating" :texts="['很差', '较差', '一般', '较好', '很好']" show-text />
        </div>
        
        <div class="evaluate-item">
          <div class="evaluate-label">评价内容（选填）</div>
          <ElInput
            v-model="evaluateForm.content"
            type="textarea"
            :rows="4"
            placeholder="请分享您对该量表的使用体验和建议..."
            maxlength="500"
            show-word-limit
          />
        </div>
      </div>
      
      <template #footer>
        <ElButton @click="showEvaluateDialog = false">取消</ElButton>
        <ElButton type="primary" :loading="loading" @click="handleSubmitEvaluation">提交评价</ElButton>
      </template>
    </ElDialog>
  </div>
</template>

<style scoped>
.page-container { padding: 20px; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 24px; font-weight: 600; margin-bottom: 8px; }
.page-desc { color: #666; font-size: 14px; }
.reports-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(400px, 1fr)); gap: 20px; }
.report-card { transition: all 0.3s; }
.report-header { margin-bottom: 16px; }
.report-title { font-size: 18px; font-weight: 600; margin-bottom: 8px; }
.report-meta { display: flex; align-items: center; }
.report-content { margin-bottom: 16px; }
.score-display { text-align: center; padding: 20px; background: #f5f7fa; border-radius: 8px; margin-bottom: 16px; }
.score-label { font-size: 14px; color: #666; margin-bottom: 8px; }
.score-value { font-size: 48px; font-weight: bold; }
.report-summary { margin-bottom: 12px; }
.summary-label { display: flex; align-items: center; gap: 6px; font-size: 14px; font-weight: 600; margin-bottom: 8px; color: #333; }
.summary-text { font-size: 14px; color: #666; line-height: 1.6; }
.intervention-badge { display: inline-flex; align-items: center; gap: 4px; padding: 4px 12px; background: #fff3e0; color: #e65100; border-radius: 4px; font-size: 12px; }
.report-actions { display: flex; gap: 8px; padding-top: 16px; border-top: 1px solid #eee; }
.report-detail { max-height: 70vh; overflow-y: auto; }
.detail-section { margin-bottom: 24px; padding-bottom: 16px; border-bottom: 1px solid #eee; }
.detail-section:last-child { border-bottom: none; }
.detail-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.detail-time { color: #666; font-size: 14px; }
.detail-score { text-align: center; padding: 20px; background: #f5f7fa; border-radius: 8px; }
.detail-score .score-label { display: block; font-size: 14px; color: #666; margin-bottom: 8px; }
.detail-score .score-value { font-size: 56px; font-weight: bold; }
.section-title { display: flex; align-items: center; font-size: 16px; font-weight: 600; margin-bottom: 12px; color: #333; }
.section-content { font-size: 14px; color: #666; line-height: 1.8; }
.dimension-list { display: flex; flex-direction: column; gap: 16px; }
.dimension-item { padding: 12px; background: #f9f9f9; border-radius: 8px; }
.dimension-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.dimension-name { font-weight: 500; }
.dimension-score { display: flex; align-items: center; gap: 8px; }
.dimension-desc { margin-top: 8px; font-size: 12px; color: #999; }
.resource-list { display: flex; flex-direction: column; gap: 12px; }
.resource-item { display: flex; align-items: flex-start; gap: 12px; padding: 12px; background: #f5f7fa; border-radius: 8px; }
.resource-icon { font-size: 24px; color: #409EFF; }
.resource-info { display: flex; flex-direction: column; gap: 4px; }
.resource-title { font-weight: 500; color: #333; }
.resource-desc { font-size: 12px; color: #666; }
.evaluate-form { padding: 10px 0; }
.evaluate-scale-name { font-size: 18px; font-weight: 600; text-align: center; margin-bottom: 24px; color: #333; }
.evaluate-item { margin-bottom: 20px; }
.evaluate-label { font-size: 14px; color: #666; margin-bottom: 12px; }
</style>
