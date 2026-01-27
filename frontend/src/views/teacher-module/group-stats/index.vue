<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';

defineOptions({ name: 'GroupStats' });

const dateRange = ref<[Date, Date]>([
  new Date(new Date().setMonth(new Date().getMonth() - 1)),
  new Date()
]);

const statsData = ref({
  totalStudents: 1234,
  completedAssessments: 856,
  lowRisk: 856,
  mediumRisk: 312,
  highRisk: 66,
  completionRate: 69.4
});

const scaleStats = ref([
  { scaleName: 'SCL-90症状自评', count: 456, avgScore: 82, riskRate: 15.2 },
  { scaleName: 'SDS抑郁自评', count: 234, avgScore: 68, riskRate: 22.6 },
  { scaleName: 'SAS焦虑自评', count: 166, avgScore: 71, riskRate: 18.7 }
]);

const trendData = ref([
  { month: '2023-10', total: 120, low: 85, medium: 28, high: 7 },
  { month: '2023-11', total: 145, low: 98, medium: 38, high: 9 },
  { month: '2023-12', total: 178, low: 125, medium: 42, high: 11 },
  { month: '2024-01', total: 234, low: 165, medium: 55, high: 14 }
]);

function handleDateChange() {
  ElMessage.info('数据筛选功能开发中');
}

function handleExportReport() {
  ElMessage.success('导出统计报表');
}

function handleExportChart() {
  ElMessage.success('导出图表');
}

// 模拟图表初始化
onMounted(() => {
  // 这里可以集成 ECharts 或其他图表库
  console.log('初始化图表');
});
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">群体数据统计</h2>
      <p class="page-desc">查看学生群体的心理健康数据统计和趋势分析</p>
    </div>
    
    <!-- 筛选条件 -->
    <ElCard class="mt-4">
      <ElForm inline>
        <ElFormItem label="统计时间">
          <ElDatePicker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            @change="handleDateChange"
          />
        </ElFormItem>
        <ElFormItem>
          <ElButton type="primary" @click="handleExportReport">
            <i class="i-carbon-download mr-1" />
            导出报表
          </ElButton>
        </ElFormItem>
      </ElForm>
    </ElCard>
    
    <!-- 统计卡片 -->
    <div class="mt-4">
      <ElRow :gutter="20">
        <ElCol :span="6">
          <ElCard class="stat-card">
            <div class="stat-icon total">
              <i class="i-carbon-user-multiple" />
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ statsData.totalStudents }}</div>
              <div class="stat-label">总学生数</div>
            </div>
          </ElCard>
        </ElCol>
        <ElCol :span="6">
          <ElCard class="stat-card">
            <div class="stat-icon completed">
              <i class="i-carbon-checkmark-filled" />
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ statsData.completedAssessments }}</div>
              <div class="stat-label">完成测评</div>
              <div class="stat-rate">完成率 {{ statsData.completionRate }}%</div>
            </div>
          </ElCard>
        </ElCol>
        <ElCol :span="6">
          <ElCard class="stat-card">
            <div class="stat-icon low">
              <i class="i-carbon-face-satisfied" />
            </div>
            <div class="stat-content">
              <div class="stat-value text-green-500">{{ statsData.lowRisk }}</div>
              <div class="stat-label">低风险学生</div>
              <div class="stat-rate">占比 {{ (statsData.lowRisk / statsData.completedAssessments * 100).toFixed(1) }}%</div>
            </div>
          </ElCard>
        </ElCol>
        <ElCol :span="6">
          <ElCard class="stat-card">
            <div class="stat-icon high">
              <i class="i-carbon-warning-alt" />
            </div>
            <div class="stat-content">
              <div class="stat-value text-red-500">{{ statsData.highRisk }}</div>
              <div class="stat-label">高风险学生</div>
              <div class="stat-rate">占比 {{ (statsData.highRisk / statsData.completedAssessments * 100).toFixed(1) }}%</div>
            </div>
          </ElCard>
        </ElCol>
      </ElRow>
    </div>
    
    <!-- 量表统计 -->
    <ElCard class="mt-4">
      <template #header>
        <div class="flex justify-between items-center">
          <span class="font-semibold">量表使用统计</span>
        </div>
      </template>
      <ElTable :data="scaleStats" stripe>
        <ElTableColumn prop="scaleName" label="量表名称" />
        <ElTableColumn prop="count" label="使用次数" width="120">
          <template #default="{ row }">
            <span class="font-semibold">{{ row.count }}</span>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="avgScore" label="平均分" width="120">
          <template #default="{ row }">
            <span class="font-semibold">{{ row.avgScore }}</span>
          </template>
        </ElTableColumn>
        <ElTableColumn label="风险率" width="150">
          <template #default="{ row }">
            <div class="flex items-center gap-2">
              <ElProgress 
                :percentage="row.riskRate" 
                :color="row.riskRate > 20 ? '#f56c6c' : '#e6a23c'"
              />
            </div>
          </template>
        </ElTableColumn>
      </ElTable>
    </ElCard>
    
    <!-- 趋势图表 -->
    <ElRow :gutter="20" class="mt-4">
      <ElCol :span="12">
        <ElCard>
          <template #header>
            <div class="flex justify-between items-center">
              <span class="font-semibold">风险等级分布</span>
              <ElButton size="small" @click="handleExportChart">
                <i class="i-carbon-download mr-1" />
                导出
              </ElButton>
            </div>
          </template>
          <div class="chart-container">
            <div class="chart-placeholder">
              <i class="i-carbon-chart-pie text-6xl text-gray-300" />
              <p class="text-gray-400 mt-4">饼图：风险等级分布</p>
              <div class="mt-4 text-sm text-gray-500">
                <div>低风险：{{ statsData.lowRisk }}人 ({{ (statsData.lowRisk / statsData.completedAssessments * 100).toFixed(1) }}%)</div>
                <div>中风险：{{ statsData.mediumRisk }}人 ({{ (statsData.mediumRisk / statsData.completedAssessments * 100).toFixed(1) }}%)</div>
                <div>高风险：{{ statsData.highRisk }}人 ({{ (statsData.highRisk / statsData.completedAssessments * 100).toFixed(1) }}%)</div>
              </div>
            </div>
          </div>
        </ElCard>
      </ElCol>
      <ElCol :span="12">
        <ElCard>
          <template #header>
            <div class="flex justify-between items-center">
              <span class="font-semibold">测评趋势分析</span>
              <ElButton size="small" @click="handleExportChart">
                <i class="i-carbon-download mr-1" />
                导出
              </ElButton>
            </div>
          </template>
          <div class="chart-container">
            <div class="chart-placeholder">
              <i class="i-carbon-chart-line text-6xl text-gray-300" />
              <p class="text-gray-400 mt-4">折线图：测评趋势</p>
              <div class="mt-4 text-sm text-gray-500">
                <div v-for="item in trendData" :key="item.month" class="mb-2">
                  {{ item.month }}：总计 {{ item.total }}人
                  (低{{ item.low }} / 中{{ item.medium }} / 高{{ item.high }})
                </div>
              </div>
            </div>
          </div>
        </ElCard>
      </ElCol>
    </ElRow>
    
    <!-- 班级对比 -->
    <ElCard class="mt-4">
      <template #header>
        <div class="flex justify-between items-center">
          <span class="font-semibold">班级数据对比</span>
        </div>
      </template>
      <div class="chart-container">
        <div class="chart-placeholder">
          <i class="i-carbon-chart-bar text-6xl text-gray-300" />
          <p class="text-gray-400 mt-4">柱状图：班级数据对比</p>
          <p class="text-sm text-gray-500 mt-2">展示各班级的测评完成率和风险分布情况</p>
        </div>
      </div>
    </ElCard>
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

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: white;
}

.stat-icon.total {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.completed {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.low {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-icon.high {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 4px;
}

.stat-rate {
  font-size: 12px;
  color: #999;
}

.chart-container {
  height: 350px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.chart-placeholder {
  text-align: center;
  padding: 40px;
}
</style>
