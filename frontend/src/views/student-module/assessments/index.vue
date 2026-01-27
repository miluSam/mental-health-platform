<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  fetchAvailableScales,
  fetchInProgressAssessments,
  fetchCompletedAssessments,
  startAssessment
} from '@/service/api/student';

defineOptions({ name: 'MyAssessments' });

const router = useRouter();
const activeTab = ref('scales');
const searchText = ref('');
const loading = ref(false);

// 可用量表列表
const availableScales = ref<Api.Student.ScaleDetail[]>([]);
// 进行中的测评
const inProgressAssessments = ref<Api.Student.AssessmentDetail[]>([]);
// 已完成的测评
const completedAssessments = ref<Api.Student.AssessmentDetail[]>([]);

const statusMap: Record<string, { label: string; type: 'success' | 'warning' | 'info' | 'danger' }> = {
  COMPLETED: { label: '已完成', type: 'success' },
  IN_PROGRESS: { label: '进行中', type: 'warning' },
  NOT_STARTED: { label: '未开始', type: 'info' },
  EXPIRED: { label: '已过期', type: 'danger' }
};

const riskLevelMap: Record<string, { label: string; type: 'success' | 'warning' | 'danger' }> = {
  LOW: { label: '低风险', type: 'success' },
  MEDIUM: { label: '中风险', type: 'warning' },
  HIGH: { label: '高风险', type: 'danger' }
};

// 过滤后的量表列表
const filteredScales = computed(() => {
  if (!searchText.value) return availableScales.value;
  return availableScales.value.filter(
    item => item.name.includes(searchText.value) || (item.category && item.category.includes(searchText.value))
  );
});

// 加载可用量表
async function loadAvailableScales() {
  loading.value = true;
  try {
    const { data, error } = await fetchAvailableScales();
    if (!error && data) {
      availableScales.value = data;
    }
  } catch (error) {
    console.error('加载量表列表失败:', error);
  } finally {
    loading.value = false;
  }
}

// 加载进行中的测评
async function loadInProgressAssessments() {
  loading.value = true;
  try {
    const { data, error } = await fetchInProgressAssessments();
    if (!error && data) {
      inProgressAssessments.value = data;
    }
  } catch (error) {
    console.error('加载进行中测评失败:', error);
  } finally {
    loading.value = false;
  }
}

// 加载已完成的测评
async function loadCompletedAssessments() {
  loading.value = true;
  try {
    const { data, error } = await fetchCompletedAssessments();
    if (!error && data) {
      completedAssessments.value = data;
    }
  } catch (error) {
    console.error('加载已完成测评失败:', error);
  } finally {
    loading.value = false;
  }
}

// Tab切换时加载数据
function handleTabChange(tabName: string | number) {
  if (tabName === 'scales') {
    loadAvailableScales();
  } else if (tabName === 'in_progress') {
    loadInProgressAssessments();
  } else if (tabName === 'completed') {
    loadCompletedAssessments();
  }
}

// 开始测评
async function handleStartAssessment(scale: Api.Student.ScaleDetail) {
  ElMessageBox.confirm(`确定要开始「${scale.name}」测评吗？预计用时${scale.estimatedMinutes || 15}分钟`, '开始测评', {
    confirmButtonText: '开始',
    cancelButtonText: '取消',
    type: 'info'
  })
    .then(async () => {
      try {
        const { data, error } = await startAssessment({ scaleId: scale.id });
        if (!error && data) {
          ElMessage.success('测评开始成功');
          // 跳转到测评页面
          router.push(`/student-module/assessment-take/${data.id}`);
        }
      } catch (error) {
        console.error('开始测评失败:', error);
      }
    })
    .catch(() => {});
}

// 继续测评
function handleContinueAssessment(assessment: Api.Student.AssessmentDetail) {
  router.push(`/student-module/assessment-take/${assessment.id}`);
}

// 查看报告
function handleViewReport(assessment: Api.Student.AssessmentDetail) {
  router.push(`/student-module/reports?id=${assessment.id}`);
}

onMounted(() => {
  loadAvailableScales();
});
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">测评管理</h2>
      <p class="page-desc">浏览测评量表，参与在线测评，查看测评进度</p>
    </div>

    <ElCard class="mt-4">
      <template #header>
        <div class="flex justify-between items-center">
          <ElTabs v-model="activeTab" class="flex-1" @tab-change="handleTabChange">
            <ElTabPane label="可用量表" name="scales" />
            <ElTabPane label="进行中" name="in_progress">
              <template #label>
                <span>
                  进行中
                  <ElBadge v-if="inProgressAssessments.length > 0" :value="inProgressAssessments.length" class="ml-1" />
                </span>
              </template>
            </ElTabPane>
            <ElTabPane label="已完成" name="completed" />
          </ElTabs>
          <ElInput v-model="searchText" placeholder="搜索量表名称" style="width: 250px" clearable>
            <template #prefix>
              <i class="i-carbon-search" />
            </template>
          </ElInput>
        </div>
      </template>

      <!-- 可用量表列表 -->
      <div v-if="activeTab === 'scales'" v-loading="loading">
        <div v-if="filteredScales.length > 0" class="scale-grid">
          <ElCard v-for="scale in filteredScales" :key="scale.id" class="scale-card" shadow="hover">
            <div class="scale-header">
              <h3 class="scale-name">{{ scale.name }}</h3>
              <ElTag v-if="scale.category" size="small">{{ scale.category }}</ElTag>
            </div>
            <p class="scale-desc">{{ scale.description || '暂无描述' }}</p>
            <div class="scale-info">
              <span><i class="i-carbon-document" /> {{ scale.questionCount || 0 }}题</span>
              <span><i class="i-carbon-time" /> 约{{ scale.estimatedMinutes || 15 }}分钟</span>
            </div>
            <div v-if="scale.dimensions && scale.dimensions.length > 0" class="scale-dimensions">
              <span class="dim-label">测评维度：</span>
              <ElTag v-for="dim in scale.dimensions.slice(0, 3)" :key="dim.id" size="small" type="info" class="mr-1">
                {{ dim.name }}
              </ElTag>
              <span v-if="scale.dimensions.length > 3" class="text-gray-400">+{{ scale.dimensions.length - 3 }}</span>
            </div>
            <div class="scale-actions">
              <ElButton type="primary" @click="handleStartAssessment(scale)">开始测评</ElButton>
              <ElButton @click="ElMessage.info('查看详情功能开发中')">查看详情</ElButton>
            </div>
          </ElCard>
        </div>
        <ElEmpty v-else description="暂无可用量表" />
      </div>

      <!-- 进行中的测评 -->
      <div v-else-if="activeTab === 'in_progress'" v-loading="loading">
        <ElTable v-if="inProgressAssessments.length > 0" :data="inProgressAssessments" stripe>
          <ElTableColumn prop="scaleName" label="量表名称" min-width="200" />
          <ElTableColumn label="进度" width="180">
            <template #default="{ row }">
              <div class="flex items-center gap-2">
                <ElProgress :percentage="Math.round(row.progress)" :stroke-width="8" style="width: 100px" />
                <span class="text-sm text-gray-500">{{ row.answeredQuestions }}/{{ row.totalQuestions }}</span>
              </div>
            </template>
          </ElTableColumn>
          <ElTableColumn prop="startTime" label="开始时间" width="180">
            <template #default="{ row }">
              {{ row.startTime?.substring(0, 16) || '-' }}
            </template>
          </ElTableColumn>
          <ElTableColumn label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <ElButton type="warning" link @click="handleContinueAssessment(row)">继续测评</ElButton>
            </template>
          </ElTableColumn>
        </ElTable>
        <ElEmpty v-else description="暂无进行中的测评" />
      </div>

      <!-- 已完成的测评 -->
      <div v-else-if="activeTab === 'completed'" v-loading="loading">
        <ElTable v-if="completedAssessments.length > 0" :data="completedAssessments" stripe>
          <ElTableColumn prop="scaleName" label="量表名称" min-width="200" />
          <ElTableColumn prop="totalScore" label="总分" width="100" align="center">
            <template #default="{ row }">
              {{ row.totalScore ?? '-' }}
            </template>
          </ElTableColumn>
          <ElTableColumn label="风险等级" width="120" align="center">
            <template #default="{ row }">
              <ElTag v-if="row.riskLevel" :type="riskLevelMap[row.riskLevel]?.type || 'info'" size="small">
                {{ row.riskLevelText || riskLevelMap[row.riskLevel]?.label }}
              </ElTag>
              <span v-else>-</span>
            </template>
          </ElTableColumn>
          <ElTableColumn prop="completeTime" label="完成时间" width="180">
            <template #default="{ row }">
              {{ row.completeTime?.substring(0, 16) || '-' }}
            </template>
          </ElTableColumn>
          <ElTableColumn label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <ElButton type="primary" link @click="handleViewReport(row)">查看报告</ElButton>
            </template>
          </ElTableColumn>
        </ElTable>
        <ElEmpty v-else description="暂无已完成的测评" />
      </div>
    </ElCard>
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

.scale-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

.scale-card {
  transition: transform 0.2s;
}

.scale-card:hover {
  transform: translateY(-4px);
}

.scale-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.scale-name {
  font-size: 16px;
  font-weight: 600;
  margin: 0;
  flex: 1;
}

.scale-desc {
  color: #666;
  font-size: 14px;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.scale-info {
  display: flex;
  gap: 16px;
  color: #999;
  font-size: 13px;
  margin-bottom: 12px;
}

.scale-info span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.scale-dimensions {
  margin-bottom: 16px;
}

.dim-label {
  font-size: 13px;
  color: #666;
  margin-right: 8px;
}

.scale-actions {
  display: flex;
  gap: 12px;
}
</style>
