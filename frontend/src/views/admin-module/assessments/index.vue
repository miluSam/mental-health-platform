<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { fetchAssessmentStats } from '@/service/api';

defineOptions({ name: 'AdminAssessmentManage' });

const loading = ref(false);
const stats = ref<Api.Admin.AssessmentStatsVO | null>(null);

const riskColors: Record<string, string> = {
  LOW: '#67c23a',
  MEDIUM: '#e6a23c',
  HIGH: '#f56c6c'
};

const riskLabels: Record<string, string> = {
  LOW: '低风险',
  MEDIUM: '中风险',
  HIGH: '高风险'
};

async function loadStats() {
  loading.value = true;
  const { data, error } = await fetchAssessmentStats();
  if (!error && data) {
    stats.value = data;
  }
  loading.value = false;
}

onMounted(() => {
  loadStats();
});
</script>

<template>
  <div class="flex-col-stretch gap-16px" v-loading="loading">
    <!-- 统计卡片 -->
    <ElRow :gutter="16">
      <ElCol :xs="24" :sm="12" :md="6">
        <ElCard shadow="hover">
          <div class="stat-card">
            <div class="stat-icon bg-primary">
              <icon-mdi-account-group class="text-24px text-white" />
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats?.totalParticipants || 0 }}</div>
              <div class="stat-label">总参与人数</div>
            </div>
          </div>
        </ElCard>
      </ElCol>
      <ElCol :xs="24" :sm="12" :md="6">
        <ElCard shadow="hover">
          <div class="stat-card">
            <div class="stat-icon bg-success">
              <icon-mdi-check-circle class="text-24px text-white" />
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats?.completedCount || 0 }}</div>
              <div class="stat-label">已完成测评</div>
            </div>
          </div>
        </ElCard>
      </ElCol>
      <ElCol :xs="24" :sm="12" :md="6">
        <ElCard shadow="hover">
          <div class="stat-card">
            <div class="stat-icon bg-warning">
              <icon-mdi-percent class="text-24px text-white" />
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats?.completionRate?.toFixed(1) || 0 }}%</div>
              <div class="stat-label">完成率</div>
            </div>
          </div>
        </ElCard>
      </ElCol>
      <ElCol :xs="24" :sm="12" :md="6">
        <ElCard shadow="hover">
          <div class="stat-card">
            <div class="stat-icon bg-danger">
              <icon-mdi-alert class="text-24px text-white" />
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats?.riskDistribution?.HIGH || 0 }}</div>
              <div class="stat-label">高风险学生</div>
            </div>
          </div>
        </ElCard>
      </ElCol>
    </ElRow>

    <!-- 风险分布和量表使用 -->
    <ElRow :gutter="16">
      <ElCol :xs="24" :md="12">
        <ElCard>
          <template #header>
            <span>风险等级分布</span>
          </template>
          <div class="risk-distribution">
            <div v-for="(count, level) in stats?.riskDistribution" :key="level" class="risk-item">
              <div class="risk-label">
                <span class="risk-dot" :style="{ backgroundColor: riskColors[level] }"></span>
                {{ riskLabels[level] || level }}
              </div>
              <div class="risk-bar-wrapper">
                <div
                  class="risk-bar"
                  :style="{
                    width: `${(count / (stats?.completedCount || 1)) * 100}%`,
                    backgroundColor: riskColors[level]
                  }"
                ></div>
              </div>
              <div class="risk-count">{{ count }}人</div>
            </div>
          </div>
        </ElCard>
      </ElCol>
      <ElCol :xs="24" :md="12">
        <ElCard>
          <template #header>
            <span>量表使用频率</span>
          </template>
          <div class="scale-usage">
            <div v-for="item in stats?.scaleUsage" :key="item.scaleName" class="usage-item">
              <div class="usage-name">{{ item.scaleName }}</div>
              <div class="usage-bar-wrapper">
                <div class="usage-bar" :style="{ width: `${item.percentage}%` }"></div>
              </div>
              <div class="usage-count">{{ item.count }}次 ({{ item.percentage?.toFixed(1) }}%)</div>
            </div>
            <ElEmpty v-if="!stats?.scaleUsage?.length" description="暂无数据" />
          </div>
        </ElCard>
      </ElCol>
    </ElRow>

    <!-- 操作按钮 -->
    <ElCard>
      <template #header>
        <span>系统状态</span>
      </template>
      <div class="flex items-center gap-16px">
        <ElTag type="success" size="large">
          <icon-mdi-check-circle class="mr-4px" />
          测评系统运行正常
        </ElTag>
        <ElButton type="primary" @click="loadStats">
          <template #icon><icon-mdi-refresh /></template>
          刷新数据
        </ElButton>
      </div>
    </ElCard>
  </div>
</template>

<style scoped>
.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.bg-primary { background: var(--el-color-primary); }
.bg-success { background: var(--el-color-success); }
.bg-warning { background: var(--el-color-warning); }
.bg-danger { background: var(--el-color-danger); }

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.stat-label {
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.risk-distribution, .scale-usage {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.risk-item, .usage-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.risk-label {
  width: 80px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.risk-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.risk-bar-wrapper, .usage-bar-wrapper {
  flex: 1;
  height: 20px;
  background: var(--el-fill-color-light);
  border-radius: 10px;
  overflow: hidden;
}

.risk-bar, .usage-bar {
  height: 100%;
  border-radius: 10px;
  transition: width 0.3s;
}

.usage-bar {
  background: var(--el-color-primary);
}

.risk-count, .usage-count {
  width: 100px;
  text-align: right;
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.usage-name {
  width: 150px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
