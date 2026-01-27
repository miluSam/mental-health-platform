<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { fetchGroupStats } from '@/service/api/teacher';
import { useEcharts } from '@/hooks/common/echarts';
import type { ECOption } from '@/hooks/common/echarts';

defineOptions({ name: 'GroupStats' });

const loading = ref(false);

// 统计数据
const statsData = ref({
  totalStudents: 0,
  completedAssessments: 0,
  lowRisk: 0,
  mediumRisk: 0,
  highRisk: 0,
  completionRate: 0
});

// 图表
const { domRef: pieChartRef, updateOptions: updatePieChart } = useEcharts<ECOption>(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { orient: 'vertical', left: 'left', top: 'center' },
  series: [{
    name: '风险分布',
    type: 'pie',
    radius: ['40%', '70%'],
    avoidLabelOverlap: false,
    itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
    label: { show: false, position: 'center' },
    emphasis: { label: { show: true, fontSize: 20, fontWeight: 'bold' } },
    labelLine: { show: false },
    data: []
  }]
}));

const { domRef: barChartRef, updateOptions: updateBarChart } = useEcharts<ECOption>(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  legend: { data: ['低风险', '中风险', '高风险'], bottom: 0 },
  grid: { left: '3%', right: '4%', bottom: '15%', top: '5%', containLabel: true },
  xAxis: { type: 'category', data: [] },
  yAxis: { type: 'value' },
  series: [
    { name: '低风险', type: 'bar', stack: 'total', emphasis: { focus: 'series' }, data: [], itemStyle: { color: '#67C23A' } },
    { name: '中风险', type: 'bar', stack: 'total', emphasis: { focus: 'series' }, data: [], itemStyle: { color: '#E6A23C' } },
    { name: '高风险', type: 'bar', stack: 'total', emphasis: { focus: 'series' }, data: [], itemStyle: { color: '#F56C6C' } }
  ]
}));


function handleExportReport() {
  // 导出统计数据为CSV
  const headers = ['指标', '数值'];
  const rows = [
    ['总学生数', statsData.value.totalStudents],
    ['完成测评', statsData.value.completedAssessments],
    ['低风险学生', statsData.value.lowRisk],
    ['中风险学生', statsData.value.mediumRisk],
    ['高风险学生', statsData.value.highRisk],
    ['完成率(%)', statsData.value.completionRate.toFixed(1)]
  ];
  const csv = [headers.join(','), ...rows.map(r => r.join(','))].join('\n');
  const blob = new Blob(['\ufeff' + csv], { type: 'text/csv;charset=utf-8;' });
  const link = document.createElement('a');
  link.href = URL.createObjectURL(blob);
  link.download = `群体数据统计_${new Date().toLocaleDateString()}.csv`;
  link.click();
  ElMessage.success('导出成功');
}

async function loadStats() {
  loading.value = true;
  try {
    const { data, error } = await fetchGroupStats();
    if (!error && data) {
      statsData.value = {
        totalStudents: data.totalParticipants || 0,
        completedAssessments: data.completedCount || 0,
        lowRisk: data.riskDistribution?.LOW || 0,
        mediumRisk: data.riskDistribution?.MEDIUM || 0,
        highRisk: data.riskDistribution?.HIGH || 0,
        completionRate: data.completionRate || 0
      };
      
      // 更新饼图
      updatePieChart(() => ({
        tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
        legend: { orient: 'vertical', left: 'left', top: 'center' },
        series: [{
          name: '风险分布',
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
          label: { show: false, position: 'center' },
          emphasis: { label: { show: true, fontSize: 20, fontWeight: 'bold' } },
          labelLine: { show: false },
          data: [
            { value: statsData.value.lowRisk, name: '低风险', itemStyle: { color: '#67C23A' } },
            { value: statsData.value.mediumRisk, name: '中风险', itemStyle: { color: '#E6A23C' } },
            { value: statsData.value.highRisk, name: '高风险', itemStyle: { color: '#F56C6C' } }
          ]
        }]
      }));
      
      // 更新柱状图（按年级分布）
      // 支持两种数据格式：gradeDistribution 或 gradeStats
      let gradeData: Record<string, { LOW: number; MEDIUM: number; HIGH: number }> = {};
      
      if (data.gradeStats && data.gradeStats.length > 0) {
        // 从 gradeStats 数组转换
        data.gradeStats.forEach(item => {
          gradeData[item.grade] = {
            LOW: item.riskDistribution?.LOW || 0,
            MEDIUM: item.riskDistribution?.MEDIUM || 0,
            HIGH: item.riskDistribution?.HIGH || 0
          };
        });
      } else if (data.gradeDistribution) {
        gradeData = data.gradeDistribution;
      }
      
      const grades = Object.keys(gradeData);
      if (grades.length > 0) {
        updateBarChart(() => ({
          tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
          legend: { data: ['低风险', '中风险', '高风险'], bottom: 0 },
          grid: { left: '3%', right: '4%', bottom: '15%', top: '5%', containLabel: true },
          xAxis: { type: 'category', data: grades },
          yAxis: { type: 'value' },
          series: [
            { name: '低风险', type: 'bar', stack: 'total', emphasis: { focus: 'series' }, data: grades.map(g => gradeData[g]?.LOW || 0), itemStyle: { color: '#67C23A' } },
            { name: '中风险', type: 'bar', stack: 'total', emphasis: { focus: 'series' }, data: grades.map(g => gradeData[g]?.MEDIUM || 0), itemStyle: { color: '#E6A23C' } },
            { name: '高风险', type: 'bar', stack: 'total', emphasis: { focus: 'series' }, data: grades.map(g => gradeData[g]?.HIGH || 0), itemStyle: { color: '#F56C6C' } }
          ]
        }));
      }
    }
  } catch (e) {
    console.error('加载统计数据失败', e);
  } finally {
    loading.value = false;
  }
}

onMounted(() => {
  loadStats();
});
</script>


<template>
  <div class="page-container" v-loading="loading">
    <div class="page-header">
      <h2 class="page-title">群体数据统计</h2>
      <p class="page-desc">查看学生群体的心理健康数据统计</p>
    </div>
    
    <!-- 统计卡片 -->
    <ElRow :gutter="20" class="mt-4">
      <ElCol :xs="12" :sm="6">
        <ElCard class="stat-card">
          <div class="stat-value color-primary">{{ statsData.totalStudents }}</div>
          <div class="stat-label">总学生数</div>
        </ElCard>
      </ElCol>
      <ElCol :xs="12" :sm="6">
        <ElCard class="stat-card">
          <div class="stat-value color-info">{{ statsData.completedAssessments }}</div>
          <div class="stat-label">完成测评</div>
        </ElCard>
      </ElCol>
      <ElCol :xs="12" :sm="6">
        <ElCard class="stat-card">
          <div class="stat-value color-success">{{ statsData.lowRisk }}</div>
          <div class="stat-label">低风险学生</div>
        </ElCard>
      </ElCol>
      <ElCol :xs="12" :sm="6">
        <ElCard class="stat-card">
          <div class="stat-value color-danger">{{ statsData.highRisk }}</div>
          <div class="stat-label">高风险学生</div>
        </ElCard>
      </ElCol>
    </ElRow>
    
    <!-- 图表区域 -->
    <ElRow :gutter="20" class="mt-4">
      <ElCol :xs="24" :md="12">
        <ElCard>
          <template #header><span>风险等级分布</span></template>
          <div ref="pieChartRef" class="chart-container"></div>
        </ElCard>
      </ElCol>
      <ElCol :xs="24" :md="12">
        <ElCard>
          <template #header><span>各年级风险分布</span></template>
          <div ref="barChartRef" class="chart-container"></div>
        </ElCard>
      </ElCol>
    </ElRow>
    
    <div class="mt-4 text-center">
      <ElButton type="primary" @click="handleExportReport">
        <i class="i-carbon-download mr-1" />导出报表
      </ElButton>
    </div>
  </div>
</template>


<style scoped>
.page-container { padding: 20px; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 24px; font-weight: 600; margin-bottom: 8px; }
.page-desc { color: #666; font-size: 14px; }
.stat-card { text-align: center; padding: 20px; }
.stat-value { font-size: 36px; font-weight: bold; margin-bottom: 8px; }
.stat-label { font-size: 14px; color: #666; }
.color-primary { color: #409EFF; }
.color-info { color: #909399; }
.color-success { color: #67C23A; }
.color-danger { color: #F56C6C; }
.chart-container { height: 300px; width: 100%; }

@media (max-width: 768px) {
  .stat-card { padding: 12px; }
  .stat-value { font-size: 28px; }
  .stat-label { font-size: 12px; }
}
</style>