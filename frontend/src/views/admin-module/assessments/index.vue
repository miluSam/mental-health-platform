<script setup lang="ts">
import { ref } from 'vue';
import { ElMessage } from 'element-plus';

defineOptions({ name: 'AdminAssessments' });

const dateRange = ref<[Date, Date]>([
  new Date(new Date().setMonth(new Date().getMonth() - 1)),
  new Date()
]);

const statsData = ref({
  totalParticipants: 1234,
  completedCount: 856,
  completionRate: 69.4,
  avgScore: 75.6,
  riskStudents: 378,
  riskRate: 30.6
});

const scaleUsage = ref([
  { scaleName: 'SCL-90', count: 456, rate: 37.0, avgScore: 82 },
  { scaleName: 'SDS', count: 234, rate: 19.0, avgScore: 68 },
  { scaleName: 'SAS', count: 166, rate: 13.4, avgScore: 71 }
]);

const riskDistribution = ref([
  { grade: '2024级', total: 320, low: 220, medium: 80, high: 20 },
  { grade: '2023级', total: 298, low: 195, medium: 85, high: 18 },
  { grade: '2022级', total: 276, low: 180, medium: 76, high: 20 },
  { grade: '2021级', total: 340, low: 261, medium: 71, high: 8 }
]);

const systemStatus = ref({
  status: 'normal',
  cpu: 45,
  memory: 62,
  disk: 38,
  activeUsers: 156,
  todayAssessments: 89
});

const feedbacks = ref([
  {
    id: 1,
    studentName: '张**',
    scaleName: 'SCL-90',
    issue: '量表题目显示不完整',
    status: 'pending',
    createTime: '2024-01-25 10:30'
  },
  {
    id: 2,
    studentName: '李**',
    scaleName: 'SDS',
    issue: '提交后无法查看报告',
    status: 'processing',
    createTime: '2024-01-24 15:20'
  }
]);

const statusMap: Record<string, { label: string; type: any }> = {
  pending: { label: '待处理', type: 'warning' },
  processing: { label: '处理中', type: 'info' },
  resolved: { label: '已解决', type: 'success' }
};

function handleExport() {
  ElMessage.success('导出测评数据');
}

function handleRefresh() {
  ElMessage.info('刷新系统状态');
}

function handleFeedback(row: any) {
  ElMessage.info(`处理反馈：${row.issue}`);
}
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">测评管理</h2>
      <p class="page-desc">查看全校测评数据统计，监控系统运行状态</p>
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
          />
        </ElFormItem>
        <ElFormItem>
          <ElButton type="primary" @click="handleExport">
            <i class="i-carbon-download mr-1" />
            导出数据
          </ElButton>
        </ElFormItem>
      </ElForm>
    </ElCard>
    
    <!-- 统计卡片 -->
    <div class="mt-4">
      <ElRow :gutter="20">
        <ElCol :span="6">
          <ElCard class="stat-card">
            <div class="stat-content">
              <div class="stat-label">总参与人数</div>
              <div class="stat-value">{{ statsData.totalParticipants }}</div>
            </div>
          </ElCard>
        </ElCol>
        <ElCol :span="6">
          <ElCard class="stat-card">
            <div class="stat-content">
              <div class="stat-label">完成测评</div>
              <div class="stat-value text-green-500">{{ statsData.completedCount }}</div>
              <div class="stat-rate">完成率 {{ statsData.completionRate }}%</div>
            </div>
          </ElCard>
        </ElCol>
        <ElCol :span="6">
          <ElCard class="stat-card">
            <div class="stat-content">
              <div class="stat-label">平均分数</div>
              <div class="stat-value text-blue-500">{{ statsData.avgScore }}</div>
            </div>
          </ElCard>
        </ElCol>
        <ElCol :span="6">
          <ElCard class="stat-card">
            <div class="stat-content">
              <div class="stat-label">风险学生</div>
              <div class="stat-value text-red-500">{{ statsData.riskStudents }}</div>
              <div class="stat-rate">风险率 {{ statsData.riskRate }}%</div>
            </div>
          </ElCard>
        </ElCol>
      </ElRow>
    </div>
    
    <!-- 量表使用统计 -->
    <ElCard class="mt-4">
      <template #header>
        <span class="font-semibold">量表使用频率</span>
      </template>
      <ElTable :data="scaleUsage" stripe>
        <ElTableColumn prop="scaleName" label="量表名称" />
        <ElTableColumn prop="count" label="使用次数" width="120" />
        <ElTableColumn label="使用率" width="200">
          <template #default="{ row }">
            <div class="flex items-center gap-2">
              <ElProgress :percentage="row.rate" />
            </div>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="avgScore" label="平均分" width="100" />
      </ElTable>
    </ElCard>
    
    <!-- 风险分布 -->
    <ElCard class="mt-4">
      <template #header>
        <span class="font-semibold">各年级风险学生分布</span>
      </template>
      <ElTable :data="riskDistribution" stripe>
        <ElTableColumn prop="grade" label="年级" width="120" />
        <ElTableColumn prop="total" label="总人数" width="100" />
        <ElTableColumn prop="low" label="低风险" width="100">
          <template #default="{ row }">
            <span class="text-green-500 font-semibold">{{ row.low }}</span>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="medium" label="中风险" width="100">
          <template #default="{ row }">
            <span class="text-orange-500 font-semibold">{{ row.medium }}</span>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="high" label="高风险" width="100">
          <template #default="{ row }">
            <span class="text-red-500 font-semibold">{{ row.high }}</span>
          </template>
        </ElTableColumn>
        <ElTableColumn label="风险率" width="200">
          <template #default="{ row }">
            {{ ((row.medium + row.high) / row.total * 100).toFixed(1) }}%
          </template>
        </ElTableColumn>
      </ElTable>
    </ElCard>
    
    <!-- 系统状态监控 -->
    <ElRow :gutter="20" class="mt-4">
      <ElCol :span="12">
        <ElCard>
          <template #header>
            <div class="flex justify-between items-center">
              <span class="font-semibold">系统运行状态</span>
              <ElButton size="small" @click="handleRefresh">
                <i class="i-carbon-renew mr-1" />
                刷新
              </ElButton>
            </div>
          </template>
          <div class="system-status">
            <div class="status-item">
              <div class="status-label">系统状态</div>
              <ElTag type="success" size="large">正常运行</ElTag>
            </div>
            <div class="status-item">
              <div class="status-label">CPU使用率</div>
              <ElProgress :percentage="systemStatus.cpu" :color="systemStatus.cpu > 80 ? '#f56c6c' : '#67c23a'" />
            </div>
            <div class="status-item">
              <div class="status-label">内存使用率</div>
              <ElProgress :percentage="systemStatus.memory" :color="systemStatus.memory > 80 ? '#f56c6c' : '#67c23a'" />
            </div>
            <div class="status-item">
              <div class="status-label">磁盘使用率</div>
              <ElProgress :percentage="systemStatus.disk" />
            </div>
            <div class="status-grid">
              <div class="status-box">
                <div class="status-value">{{ systemStatus.activeUsers }}</div>
                <div class="status-desc">在线用户</div>
              </div>
              <div class="status-box">
                <div class="status-value">{{ systemStatus.todayAssessments }}</div>
                <div class="status-desc">今日测评</div>
              </div>
            </div>
          </div>
        </ElCard>
      </ElCol>
      <ElCol :span="12">
        <ElCard>
          <template #header>
            <span class="font-semibold">异常反馈处理</span>
          </template>
          <ElTable :data="feedbacks" stripe max-height="400">
            <ElTableColumn prop="studentName" label="学生" width="80" />
            <ElTableColumn prop="scaleName" label="量表" width="100" />
            <ElTableColumn prop="issue" label="问题描述" min-width="150" />
            <ElTableColumn label="状态" width="100">
              <template #default="{ row }">
                <ElTag :type="statusMap[row.status].type" size="small">
                  {{ statusMap[row.status].label }}
                </ElTag>
              </template>
            </ElTableColumn>
            <ElTableColumn label="操作" width="100">
              <template #default="{ row }">
                <ElButton type="primary" link size="small" @click="handleFeedback(row)">
                  处理
                </ElButton>
              </template>
            </ElTableColumn>
          </ElTable>
        </ElCard>
      </ElCol>
    </ElRow>
  </div>
</template>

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
  text-align: center;
}

.stat-content {
  padding: 20px 0;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 4px;
}

.stat-rate {
  font-size: 12px;
  color: #999;
}

.system-status {
  padding: 10px 0;
}

.status-item {
  margin-bottom: 20px;
}

.status-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.status-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-top: 20px;
}

.status-box {
  text-align: center;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.status-value {
  font-size: 28px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 8px;
}

.status-desc {
  font-size: 13px;
  color: #666;
}
</style>
