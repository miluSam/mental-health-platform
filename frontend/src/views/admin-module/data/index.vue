<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { fetchOverallStatus, fetchRiskByGrade, fetchYearlyTrend, generateSchoolReport, backupDatabase } from '@/service/api';

defineOptions({ name: 'AdminDataManage' });

const loading = ref(false);
const overallStatus = ref<Api.Admin.OverallStatus | null>(null);
const gradeRisk = ref<Api.Admin.GradeRiskDistribution | null>(null);
const yearlyTrend = ref<Api.Admin.YearlyTrend | null>(null);

const riskLabels: Record<string, string> = {
  LOW: '低风险',
  MEDIUM: '中风险',
  HIGH: '高风险'
};

async function loadData() {
  loading.value = true;
  try {
    const [statusRes, gradeRes, trendRes] = await Promise.all([
      fetchOverallStatus(),
      fetchRiskByGrade(),
      fetchYearlyTrend()
    ]);
    
    if (!statusRes.error) overallStatus.value = statusRes.data;
    if (!gradeRes.error) gradeRisk.value = gradeRes.data;
    if (!trendRes.error) yearlyTrend.value = trendRes.data;
  } finally {
    loading.value = false;
  }
}

async function handleGenerateReport() {
  loading.value = true;
  const { data, error } = await generateSchoolReport();
  if (!error && data) {
    // 下载报告
    const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' });
    const link = document.createElement('a');
    link.href = URL.createObjectURL(blob);
    link.download = `心理健康分析报告_${data.generatedTime?.replace(/[:\s]/g, '_')}.json`;
    link.click();
    ElMessage.success('报告生成成功');
  }
  loading.value = false;
}

async function handleBackup() {
  try {
    await ElMessageBox.confirm('确定要备份数据库吗？', '提示', { type: 'warning' });
    loading.value = true;
    const { data, error } = await backupDatabase();
    if (!error) {
      ElMessage.success(`备份成功: ${data}`);
    }
  } catch {
    // 取消
  } finally {
    loading.value = false;
  }
}

onMounted(() => {
  loadData();
});
</script>

<template>
  <div class="flex-col-stretch gap-16px" v-loading="loading">
    <!-- 整体状况 -->
    <ElRow :gutter="16">
      <ElCol :xs="24" :sm="12" :md="6">
        <ElCard shadow="hover">
          <ElStatistic title="总学生数" :value="overallStatus?.totalStudents || 0">
            <template #prefix><icon-mdi-account-group class="text-primary" /></template>
          </ElStatistic>
        </ElCard>
      </ElCol>
      <ElCol :xs="24" :sm="12" :md="6">
        <ElCard shadow="hover">
          <ElStatistic title="已测评学生" :value="overallStatus?.assessedStudents || 0">
            <template #prefix><icon-mdi-clipboard-check class="text-success" /></template>
          </ElStatistic>
        </ElCard>
      </ElCol>
      <ElCol :xs="24" :sm="12" :md="6">
        <ElCard shadow="hover">
          <ElStatistic title="测评覆盖率" :value="Number(overallStatus?.coverageRate?.toFixed(1)) || 0" suffix="%">
            <template #prefix><icon-mdi-percent class="text-warning" /></template>
          </ElStatistic>
        </ElCard>
      </ElCol>
      <ElCol :xs="24" :sm="12" :md="6">
        <ElCard shadow="hover">
          <ElStatistic title="高风险学生" :value="overallStatus?.highRiskCount || 0">
            <template #prefix><icon-mdi-alert class="text-danger" /></template>
          </ElStatistic>
        </ElCard>
      </ElCol>
    </ElRow>

    <!-- 年级风险分布 -->
    <ElCard>
      <template #header>
        <span>各年级风险分布</span>
      </template>
      <ElTable :data="gradeRisk?.gradeStats || []" border>
        <ElTableColumn prop="grade" label="年级" width="100" />
        <ElTableColumn prop="totalStudents" label="学生总数" width="100" align="center" />
        <ElTableColumn label="低风险" align="center">
          <template #default="{ row }">
            <ElTag type="success">{{ row.riskDistribution?.LOW || 0 }}</ElTag>
          </template>
        </ElTableColumn>
        <ElTableColumn label="中风险" align="center">
          <template #default="{ row }">
            <ElTag type="warning">{{ row.riskDistribution?.MEDIUM || 0 }}</ElTag>
          </template>
        </ElTableColumn>
        <ElTableColumn label="高风险" align="center">
          <template #default="{ row }">
            <ElTag type="danger">{{ row.riskDistribution?.HIGH || 0 }}</ElTag>
          </template>
        </ElTableColumn>
      </ElTable>
    </ElCard>

    <!-- 年度趋势 -->
    <ElCard>
      <template #header>
        <span>{{ yearlyTrend?.year || new Date().getFullYear() }}年度测评趋势</span>
      </template>
      <ElTable :data="yearlyTrend?.monthlyTrend || []" border>
        <ElTableColumn prop="month" label="月份" width="120" />
        <ElTableColumn prop="assessmentCount" label="测评次数" align="center" />
      </ElTable>
    </ElCard>

    <!-- 操作按钮 -->
    <ElCard>
      <template #header>
        <span>数据操作</span>
      </template>
      <div class="flex gap-16px flex-wrap">
        <ElButton type="primary" @click="handleGenerateReport">
          <template #icon><icon-mdi-file-document /></template>
          生成分析报告
        </ElButton>
        <ElButton type="success" @click="handleBackup">
          <template #icon><icon-mdi-database-export /></template>
          备份数据库
        </ElButton>
        <ElButton @click="loadData">
          <template #icon><icon-mdi-refresh /></template>
          刷新数据
        </ElButton>
      </div>
    </ElCard>
  </div>
</template>

<style scoped>
.text-primary { color: var(--el-color-primary); }
.text-success { color: var(--el-color-success); }
.text-warning { color: var(--el-color-warning); }
.text-danger { color: var(--el-color-danger); }
</style>
