<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { fetchOverallStatus, fetchRiskByGrade, fetchYearlyTrend, generateSchoolReport, backupDatabase } from '@/service/api';
import { useEcharts } from '@/hooks/common/echarts';
import type { ECOption } from '@/hooks/common/echarts';
import { request } from '@/service/request';

defineOptions({ name: 'AdminDataManage' });

interface BackupFile {
  fileName: string;
  size: number;
  sizeFormatted: string;
  lastModified: string;
}

const loading = ref(false);
const overallStatus = ref<Api.Admin.OverallStatus | null>(null);
const gradeRisk = ref<Api.Admin.GradeRiskDistribution | null>(null);
const yearlyTrend = ref<Api.Admin.YearlyTrend | null>(null);
const backupFiles = ref<BackupFile[]>([]);
const backupLoading = ref(false);

// 风险分布饼图
const { domRef: pieChartRef, updateOptions: updatePieChart } = useEcharts<ECOption>(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c}人 ({d}%)' },
  legend: { orient: 'vertical', left: 'left', top: 'center' },
  series: [{
    name: '风险分布',
    type: 'pie',
    radius: ['40%', '70%'],
    avoidLabelOverlap: false,
    itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
    label: { show: true, formatter: '{b}\n{c}人' },
    data: []
  }]
}));

// 年度趋势折线图
const { domRef: lineChartRef, updateOptions: updateLineChart } = useEcharts<ECOption>(() => ({
  tooltip: { trigger: 'axis' },
  legend: { data: ['测评次数'], bottom: 0 },
  grid: { left: '3%', right: '4%', bottom: '15%', top: '5%', containLabel: true },
  xAxis: { type: 'category', boundaryGap: false, data: [] },
  yAxis: { type: 'value' },
  series: [{
    name: '测评次数',
    type: 'line',
    smooth: true,
    areaStyle: { opacity: 0.3 },
    emphasis: { focus: 'series' },
    data: [],
    itemStyle: { color: '#409EFF' }
  }]
}));

// 年级风险柱状图
const { domRef: barChartRef, updateOptions: updateBarChart } = useEcharts<ECOption>(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  legend: { data: ['低风险', '中风险', '高风险'], bottom: 0 },
  grid: { left: '3%', right: '4%', bottom: '15%', top: '5%', containLabel: true },
  xAxis: { type: 'category', data: [] },
  yAxis: { type: 'value' },
  series: [
    { name: '低风险', type: 'bar', stack: 'total', data: [], itemStyle: { color: '#67C23A' } },
    { name: '中风险', type: 'bar', stack: 'total', data: [], itemStyle: { color: '#E6A23C' } },
    { name: '高风险', type: 'bar', stack: 'total', data: [], itemStyle: { color: '#F56C6C' } }
  ]
}));

async function loadData() {
  loading.value = true;
  try {
    const [statusRes, gradeRes, trendRes] = await Promise.all([
      fetchOverallStatus(),
      fetchRiskByGrade(),
      fetchYearlyTrend()
    ]);
    
    if (!statusRes.error && statusRes.data) {
      overallStatus.value = statusRes.data;
      // 更新饼图
      const riskData = statusRes.data.riskDistribution || {};
      updatePieChart(() => ({
        tooltip: { trigger: 'item', formatter: '{b}: {c}人 ({d}%)' },
        legend: { orient: 'vertical', left: 'left', top: 'center' },
        series: [{
          name: '风险分布',
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
          label: { show: true, formatter: '{b}\n{c}人' },
          data: [
            { value: riskData.LOW || 0, name: '低风险', itemStyle: { color: '#67C23A' } },
            { value: riskData.MEDIUM || 0, name: '中风险', itemStyle: { color: '#E6A23C' } },
            { value: riskData.HIGH || 0, name: '高风险', itemStyle: { color: '#F56C6C' } }
          ]
        }]
      }));
    }
    
    if (!gradeRes.error && gradeRes.data) {
      gradeRisk.value = gradeRes.data;
      // 更新柱状图
      const stats = gradeRes.data.gradeStats || [];
      const grades = stats.map(s => s.grade);
      updateBarChart(() => ({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        legend: { data: ['低风险', '中风险', '高风险'], bottom: 0 },
        grid: { left: '3%', right: '4%', bottom: '15%', top: '5%', containLabel: true },
        xAxis: { type: 'category', data: grades },
        yAxis: { type: 'value' },
        series: [
          { name: '低风险', type: 'bar', stack: 'total', data: stats.map(s => s.riskDistribution?.LOW || 0), itemStyle: { color: '#67C23A' } },
          { name: '中风险', type: 'bar', stack: 'total', data: stats.map(s => s.riskDistribution?.MEDIUM || 0), itemStyle: { color: '#E6A23C' } },
          { name: '高风险', type: 'bar', stack: 'total', data: stats.map(s => s.riskDistribution?.HIGH || 0), itemStyle: { color: '#F56C6C' } }
        ]
      }));
    }
    
    if (!trendRes.error && trendRes.data) {
      yearlyTrend.value = trendRes.data;
      // 更新折线图
      const trend = trendRes.data.monthlyTrend || [];
      updateLineChart(() => ({
        tooltip: { trigger: 'axis' },
        legend: { data: ['测评次数'], bottom: 0 },
        grid: { left: '3%', right: '4%', bottom: '15%', top: '5%', containLabel: true },
        xAxis: { type: 'category', boundaryGap: false, data: trend.map(t => t.month) },
        yAxis: { type: 'value' },
        series: [{
          name: '测评次数',
          type: 'line',
          smooth: true,
          areaStyle: { opacity: 0.3 },
          emphasis: { focus: 'series' },
          data: trend.map(t => t.assessmentCount),
          itemStyle: { color: '#409EFF' }
        }]
      }));
    }
  } finally {
    loading.value = false;
  }
}

async function handleGenerateReport() {
  loading.value = true;
  const { data, error } = await generateSchoolReport();
  if (!error && data) {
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
    backupLoading.value = true;
    const { data, error } = await backupDatabase();
    if (!error) {
      ElMessage.success(`备份成功: ${data}`);
      loadBackupFiles();
    }
  } catch {
    // 取消
  } finally {
    backupLoading.value = false;
  }
}

async function loadBackupFiles() {
  const { data, error } = await request<BackupFile[]>({
    url: '/admin/data/backups',
    method: 'get'
  });
  if (!error && data) {
    backupFiles.value = data;
  }
}

async function handleRestore(fileName: string) {
  try {
    await ElMessageBox.confirm(
      `确定要从备份文件 "${fileName}" 恢复数据库吗？此操作将覆盖当前数据！`,
      '危险操作',
      { type: 'error', confirmButtonText: '确定恢复', cancelButtonText: '取消' }
    );
    backupLoading.value = true;
    const { error } = await request<string>({
      url: '/admin/data/restore',
      method: 'post',
      params: { backupFile: fileName }
    });
    if (!error) {
      ElMessage.success('数据库恢复成功');
    }
  } catch {
    // 取消
  } finally {
    backupLoading.value = false;
  }
}

async function handleDeleteBackup(fileName: string) {
  try {
    await ElMessageBox.confirm(`确定要删除备份文件 "${fileName}" 吗？`, '提示', { type: 'warning' });
    const { error } = await request<string>({
      url: `/admin/data/backups/${fileName}`,
      method: 'delete'
    });
    if (!error) {
      ElMessage.success('删除成功');
      loadBackupFiles();
    }
  } catch {
    // 取消
  }
}

function formatDate(isoString: string) {
  if (!isoString) return '';
  const date = new Date(isoString);
  return date.toLocaleString('zh-CN');
}

onMounted(() => {
  loadData();
  loadBackupFiles();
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

    <!-- 图表区域 -->
    <ElRow :gutter="16">
      <ElCol :xs="24" :md="12">
        <ElCard>
          <template #header><span>风险等级分布</span></template>
          <div ref="pieChartRef" class="chart-container"></div>
        </ElCard>
      </ElCol>
      <ElCol :xs="24" :md="12">
        <ElCard>
          <template #header><span>{{ yearlyTrend?.year || new Date().getFullYear() }}年度测评趋势</span></template>
          <div ref="lineChartRef" class="chart-container"></div>
        </ElCard>
      </ElCol>
    </ElRow>

    <!-- 年级风险分布图表 -->
    <ElCard>
      <template #header><span>各年级风险分布</span></template>
      <div ref="barChartRef" class="chart-container"></div>
    </ElCard>

    <!-- 操作按钮 -->
    <ElCard>
      <template #header><span>数据操作</span></template>
      <div class="flex gap-16px flex-wrap">
        <ElButton type="primary" @click="handleGenerateReport">
          <template #icon><icon-mdi-file-document /></template>
          生成分析报告
        </ElButton>
        <ElButton type="success" :loading="backupLoading" @click="handleBackup">
          <template #icon><icon-mdi-database-export /></template>
          备份数据库
        </ElButton>
        <ElButton @click="loadData">
          <template #icon><icon-mdi-refresh /></template>
          刷新数据
        </ElButton>
      </div>
    </ElCard>
    
    <!-- 备份文件列表 -->
    <ElCard>
      <template #header>
        <div class="flex justify-between items-center">
          <span>数据库备份文件</span>
          <ElButton size="small" @click="loadBackupFiles">
            <template #icon><icon-mdi-refresh /></template>
            刷新
          </ElButton>
        </div>
      </template>
      <ElTable :data="backupFiles" v-loading="backupLoading" empty-text="暂无备份文件">
        <ElTableColumn prop="fileName" label="文件名" min-width="200" />
        <ElTableColumn prop="sizeFormatted" label="文件大小" width="120" />
        <ElTableColumn label="备份时间" width="180">
          <template #default="{ row }">{{ formatDate(row.lastModified) }}</template>
        </ElTableColumn>
        <ElTableColumn label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <ElButton type="primary" size="small" @click="handleRestore(row.fileName)">恢复</ElButton>
            <ElButton type="danger" size="small" @click="handleDeleteBackup(row.fileName)">删除</ElButton>
          </template>
        </ElTableColumn>
      </ElTable>
      <div class="mt-12px text-gray-400 text-12px">
        备份文件保存在后端项目的 backups 目录下
      </div>
    </ElCard>
  </div>
</template>

<style scoped>
.text-primary { color: var(--el-color-primary); }
.text-success { color: var(--el-color-success); }
.text-warning { color: var(--el-color-warning); }
.text-danger { color: var(--el-color-danger); }
.chart-container { height: 300px; width: 100%; }
</style>
