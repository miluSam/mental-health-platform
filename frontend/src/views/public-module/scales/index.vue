<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useRouter } from 'vue-router';
import { 
  fetchPublicScaleList, 
  startAssessment,
  fetchInProgressAssessments,
  fetchCompletedAssessments
} from '@/service/api/student';

defineOptions({ name: 'ScalesList' });

const router = useRouter();
const loading = ref(false);
const activeTab = ref('scales');
const searchText = ref('');
const filterCategory = ref('');

const scales = ref<Api.Student.Scale[]>([]);
const inProgressAssessments = ref<Api.Student.AssessmentDetail[]>([]);
const completedAssessments = ref<Api.Student.AssessmentDetail[]>([]);

const categories = [
  { label: '情绪类', value: 'EMOTION' },
  { label: '压力类', value: 'STRESS' },
  { label: '人际关系', value: 'INTERPERSONAL' },
  { label: '学业类', value: 'ACADEMIC' },
  { label: '人格类', value: 'PERSONALITY' },
  { label: '其他', value: 'OTHER' }
];

const categoryTextMap: Record<string, string> = {
  COMPREHENSIVE: '综合',
  EMOTION: '情绪类',
  STRESS: '压力类',
  INTERPERSONAL: '人际关系',
  ACADEMIC: '学业类',
  PERSONALITY: '人格类',
  OTHER: '其他'
};

const riskLevelMap: Record<string, { label: string; type: 'success' | 'warning' | 'danger' }> = {
  LOW: { label: '低风险', type: 'success' },
  MEDIUM: { label: '中风险', type: 'warning' },
  HIGH: { label: '高风险', type: 'danger' }
};


const filteredScales = computed(() => {
  let result = scales.value;
  if (filterCategory.value) {
    result = result.filter(item => item.category === filterCategory.value);
  }
  if (searchText.value) {
    result = result.filter(item => 
      item.name?.includes(searchText.value) || 
      item.description?.includes(searchText.value)
    );
  }
  return result;
});

async function loadScales() {
  loading.value = true;
  try {
    const { data, error } = await fetchPublicScaleList();
    if (!error && data) {
      scales.value = data;
    }
  } finally {
    loading.value = false;
  }
}

async function loadInProgressAssessments() {
  loading.value = true;
  try {
    const { data, error } = await fetchInProgressAssessments();
    if (!error && data) {
      inProgressAssessments.value = data;
    }
  } finally {
    loading.value = false;
  }
}

async function loadCompletedAssessments() {
  loading.value = true;
  try {
    const { data, error } = await fetchCompletedAssessments();
    if (!error && data) {
      completedAssessments.value = data;
    }
  } finally {
    loading.value = false;
  }
}

function handleTabChange(tabName: string | number) {
  if (tabName === 'scales') {
    loadScales();
  } else if (tabName === 'in_progress') {
    loadInProgressAssessments();
  } else if (tabName === 'completed') {
    loadCompletedAssessments();
  }
}

// 量表详情弹窗
const detailVisible = ref(false);
const currentScale = ref<Api.Student.Scale | null>(null);

function handleViewDetail(scale: Api.Student.Scale) {
  currentScale.value = scale;
  detailVisible.value = true;
}

async function handleStartAssessment(scale: Api.Student.Scale) {
  try {
    await ElMessageBox.confirm(
      `确定要开始「${scale.name}」测评吗？预计用时 ${scale.estimatedMinutes || 15} 分钟`,
      '开始测评',
      { confirmButtonText: '开始', cancelButtonText: '取消', type: 'info' }
    );
    
    loading.value = true;
    const { data, error } = await startAssessment({ scaleId: scale.id });
    if (!error && data) {
      ElMessage.success('测评开始');
      detailVisible.value = false;
      router.push(`/student-module/assessment-take/${data.id}`);
    }
  } catch {
    // 用户取消
  } finally {
    loading.value = false;
  }
}

function handleContinueAssessment(assessment: Api.Student.AssessmentDetail) {
  router.push(`/student-module/assessment-take/${assessment.id}`);
}

function handleViewReport(assessment: Api.Student.AssessmentDetail) {
  router.push(`/student-module/reports?id=${assessment.id}`);
}

function getCategoryText(category?: string) {
  return categoryTextMap[category || ''] || category || '其他';
}

onMounted(() => {
  loadScales();
});
</script>


<template>
  <div class="flex-col-stretch gap-16px">
    <ElCard>
      <ElTabs v-model="activeTab" @tab-change="handleTabChange">
        <ElTabPane label="测评量表" name="scales">
          <!-- 搜索筛选 -->
          <div class="flex justify-between items-center mb-16px flex-wrap gap-12px">
            <div class="flex gap-12px flex-wrap">
              <ElInput v-model="searchText" placeholder="搜索量表名称" clearable style="width: 200px" @keyup.enter="loadScales">
                <template #prefix><i class="i-carbon-search" /></template>
              </ElInput>
              <ElSelect v-model="filterCategory" placeholder="分类筛选" clearable style="width: 140px">
                <ElOption v-for="cat in categories" :key="cat.value" :label="cat.label" :value="cat.value" />
              </ElSelect>
            </div>
            <ElButton @click="loadScales">
              <template #icon><i class="i-carbon-refresh" /></template>
              刷新
            </ElButton>
          </div>
          
          <!-- 量表表格 -->
          <ElTable :data="filteredScales" v-loading="loading" stripe>
            <ElTableColumn prop="name" label="量表名称" min-width="180">
              <template #default="{ row }">
                <ElButton type="primary" link @click="handleViewDetail(row)">{{ row.name }}</ElButton>
              </template>
            </ElTableColumn>
            <ElTableColumn label="分类" width="100">
              <template #default="{ row }">
                <ElTag size="small">{{ getCategoryText(row.category) }}</ElTag>
              </template>
            </ElTableColumn>
            <ElTableColumn prop="questionCount" label="题目数" width="80" align="center" />
            <ElTableColumn label="预计时长" width="100" align="center">
              <template #default="{ row }">{{ row.estimatedMinutes || 15 }}分钟</template>
            </ElTableColumn>
            <ElTableColumn prop="description" label="简介" min-width="200" show-overflow-tooltip />
            <ElTableColumn label="操作" width="150" align="center" fixed="right">
              <template #default="{ row }">
                <ElButton type="info" link size="small" @click="handleViewDetail(row)">详情</ElButton>
                <ElButton type="primary" link size="small" @click="handleStartAssessment(row)">开始</ElButton>
              </template>
            </ElTableColumn>
          </ElTable>
        </ElTabPane>
        
        <ElTabPane name="in_progress">
          <template #label>
            <span>进行中</span>
            <ElBadge v-if="inProgressAssessments.length" :value="inProgressAssessments.length" class="ml-8px" />
          </template>
          <ElTable :data="inProgressAssessments" v-loading="loading" stripe>
            <ElTableColumn prop="scaleName" label="量表名称" min-width="180" />
            <ElTableColumn label="进度" width="200">
              <template #default="{ row }">
                <div class="flex items-center gap-8px">
                  <ElProgress :percentage="Math.round(row.progress || 0)" :stroke-width="8" style="width: 100px" />
                  <span class="text-12px text-gray">{{ row.answeredQuestions || 0 }}/{{ row.totalQuestions || 0 }}</span>
                </div>
              </template>
            </ElTableColumn>
            <ElTableColumn label="开始时间" width="160">
              <template #default="{ row }">{{ row.startTime?.substring(0, 16) || '-' }}</template>
            </ElTableColumn>
            <ElTableColumn label="操作" width="100" align="center" fixed="right">
              <template #default="{ row }">
                <ElButton type="warning" link @click="handleContinueAssessment(row)">继续答题</ElButton>
              </template>
            </ElTableColumn>
          </ElTable>
          <ElEmpty v-if="inProgressAssessments.length === 0 && !loading" description="暂无进行中的测评" />
        </ElTabPane>
        
        <ElTabPane label="已完成" name="completed">
          <ElTable :data="completedAssessments" v-loading="loading" stripe>
            <ElTableColumn prop="scaleName" label="量表名称" min-width="180" />
            <ElTableColumn label="得分" width="100" align="center">
              <template #default="{ row }">{{ row.totalScore ?? '-' }}</template>
            </ElTableColumn>
            <ElTableColumn label="风险等级" width="100" align="center">
              <template #default="{ row }">
                <ElTag v-if="row.riskLevel" :type="riskLevelMap[row.riskLevel]?.type || 'info'" size="small">
                  {{ riskLevelMap[row.riskLevel]?.label || row.riskLevel }}
                </ElTag>
                <span v-else>-</span>
              </template>
            </ElTableColumn>
            <ElTableColumn label="完成时间" width="160">
              <template #default="{ row }">{{ row.completeTime?.substring(0, 16) || '-' }}</template>
            </ElTableColumn>
            <ElTableColumn label="操作" width="100" align="center" fixed="right">
              <template #default="{ row }">
                <ElButton type="primary" link @click="handleViewReport(row)">查看报告</ElButton>
              </template>
            </ElTableColumn>
          </ElTable>
          <ElEmpty v-if="completedAssessments.length === 0 && !loading" description="暂无已完成的测评" />
        </ElTabPane>
      </ElTabs>
    </ElCard>
    
    <!-- 量表详情弹窗 -->
    <ElDialog v-model="detailVisible" :title="currentScale?.name" width="550px">
      <div v-if="currentScale">
        <ElDescriptions :column="2" border>
          <ElDescriptionsItem label="分类">
            <ElTag size="small">{{ getCategoryText(currentScale.category) }}</ElTag>
          </ElDescriptionsItem>
          <ElDescriptionsItem label="题目数">{{ currentScale.questionCount || 0 }} 题</ElDescriptionsItem>
          <ElDescriptionsItem label="预计时长">{{ currentScale.estimatedMinutes || 15 }} 分钟</ElDescriptionsItem>
        </ElDescriptions>
        
        <div v-if="currentScale.description" class="mt-16px">
          <div class="font-bold mb-8px">量表简介</div>
          <div class="text-gray-600 leading-relaxed">{{ currentScale.description }}</div>
        </div>
      </div>
      <template #footer>
        <ElButton @click="detailVisible = false">关闭</ElButton>
        <ElButton type="primary" @click="handleStartAssessment(currentScale!)">开始测评</ElButton>
      </template>
    </ElDialog>
  </div>
</template>

<style scoped>
.text-12px { font-size: 12px; }
.text-gray { color: #909399; }
</style>