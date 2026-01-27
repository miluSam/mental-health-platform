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
const activeCategory = ref('all');
const searchText = ref('');

const scales = ref<Api.Student.Scale[]>([]);
const inProgressAssessments = ref<Api.Student.AssessmentDetail[]>([]);
const completedAssessments = ref<Api.Student.AssessmentDetail[]>([]);

const categories = [
  { label: '全部', value: 'all', icon: 'i-carbon-grid' },
  { label: '情绪', value: 'EMOTION', icon: 'i-carbon-face-satisfied' },
  { label: '压力', value: 'STRESS', icon: 'i-carbon-warning-alt' },
  { label: '人际', value: 'INTERPERSONAL', icon: 'i-carbon-user-multiple' },
  { label: '学业', value: 'ACADEMIC', icon: 'i-carbon-education' },
  { label: '人格', value: 'PERSONALITY', icon: 'i-carbon-user' }
];

const categoryTextMap: Record<string, string> = {
  COMPREHENSIVE: '综合',
  EMOTION: '情绪',
  STRESS: '压力',
  INTERPERSONAL: '人际',
  ACADEMIC: '学业',
  PERSONALITY: '人格',
  OTHER: '其他'
};

const riskLevelMap: Record<string, { label: string; type: 'success' | 'warning' | 'danger' }> = {
  LOW: { label: '低风险', type: 'success' },
  MEDIUM: { label: '中风险', type: 'warning' },
  HIGH: { label: '高风险', type: 'danger' }
};

const filteredScales = computed(() => {
  let result = scales.value;
  
  if (activeCategory.value !== 'all') {
    result = result.filter(item => item.category === activeCategory.value);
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

async function handleStartAssessment(scale: Api.Student.Scale) {
  try {
    await ElMessageBox.confirm(
      `确定要开始「${scale.name}」测评吗？\n预计用时 ${scale.estimatedMinutes || 15} 分钟`,
      '开始测评',
      { confirmButtonText: '开始', cancelButtonText: '取消', type: 'info' }
    );
    
    loading.value = true;
    const { data, error } = await startAssessment({ scaleId: scale.id });
    if (!error && data) {
      ElMessage.success('测评开始');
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
  <div class="page-container" v-loading="loading">
    <div class="page-header">
      <h2 class="page-title">心理测评</h2>
      <p class="page-desc">选择适合您的测评量表，了解心理健康状况</p>
    </div>
    
    <div class="main-card">
      <!-- Tab切换 -->
      <div class="tab-header">
        <div class="tabs">
          <div 
            class="tab-item" 
            :class="{ active: activeTab === 'scales' }"
            @click="activeTab = 'scales'; handleTabChange('scales')"
          >
            <i class="i-carbon-catalog" />
            <span>量表</span>
          </div>
          <div 
            class="tab-item" 
            :class="{ active: activeTab === 'in_progress' }"
            @click="activeTab = 'in_progress'; handleTabChange('in_progress')"
          >
            <i class="i-carbon-in-progress" />
            <span>进行中</span>
            <span v-if="inProgressAssessments.length" class="badge">{{ inProgressAssessments.length }}</span>
          </div>
          <div 
            class="tab-item" 
            :class="{ active: activeTab === 'completed' }"
            @click="activeTab = 'completed'; handleTabChange('completed')"
          >
            <i class="i-carbon-checkmark-outline" />
            <span>已完成</span>
          </div>
        </div>
        
        <div v-if="activeTab === 'scales'" class="search-box">
          <ElInput v-model="searchText" placeholder="搜索量表" clearable size="small">
            <template #prefix><i class="i-carbon-search" /></template>
          </ElInput>
        </div>
      </div>

      <!-- 测评量表 -->
      <div v-if="activeTab === 'scales'" class="tab-content">
        <!-- 分类筛选 -->
        <div class="categories">
          <div 
            v-for="cat in categories" 
            :key="cat.value"
            class="category-chip"
            :class="{ active: activeCategory === cat.value }"
            @click="activeCategory = cat.value"
          >
            <i :class="cat.icon" />
            <span>{{ cat.label }}</span>
          </div>
        </div>
        
        <!-- 量表列表 -->
        <div class="scales-list">
          <div 
            v-for="scale in filteredScales" 
            :key="scale.id" 
            class="scale-item"
            @click="handleStartAssessment(scale)"
          >
            <div class="scale-info">
              <div class="scale-name">{{ scale.name }}</div>
              <div class="scale-meta">
                <span><i class="i-carbon-document" />{{ scale.questionCount || 0 }}题</span>
                <span><i class="i-carbon-time" />{{ scale.estimatedMinutes || 15 }}分钟</span>
                <ElTag size="small" type="info">{{ getCategoryText(scale.category) }}</ElTag>
              </div>
              <div class="scale-desc" v-if="scale.description">{{ scale.description }}</div>
            </div>
            <div class="scale-action">
              <ElButton type="primary" size="small" round>开始</ElButton>
            </div>
          </div>
        </div>
        
        <ElEmpty v-if="filteredScales.length === 0" description="暂无相关量表" />
      </div>

      <!-- 进行中的测评 -->
      <div v-else-if="activeTab === 'in_progress'" class="tab-content">
        <div v-if="inProgressAssessments.length > 0" class="assessment-list">
          <div 
            v-for="item in inProgressAssessments" 
            :key="item.id" 
            class="assessment-item"
            @click="handleContinueAssessment(item)"
          >
            <div class="assessment-info">
              <div class="assessment-name">{{ item.scaleName }}</div>
              <div class="assessment-progress">
                <ElProgress 
                  :percentage="Math.round(item.progress || 0)" 
                  :stroke-width="6"
                  :show-text="false"
                />
                <span class="progress-label">{{ item.answeredQuestions || 0 }}/{{ item.totalQuestions || 0 }}</span>
              </div>
              <div class="assessment-time">
                开始于 {{ item.startTime?.substring(0, 16) || '-' }}
              </div>
            </div>
            <ElButton type="warning" size="small" round>继续</ElButton>
          </div>
        </div>
        <ElEmpty v-else description="暂无进行中的测评" />
      </div>

      <!-- 已完成的测评 -->
      <div v-else-if="activeTab === 'completed'" class="tab-content">
        <div v-if="completedAssessments.length > 0" class="assessment-list">
          <div 
            v-for="item in completedAssessments" 
            :key="item.id" 
            class="assessment-item completed"
            @click="handleViewReport(item)"
          >
            <div class="assessment-info">
              <div class="assessment-name">{{ item.scaleName }}</div>
              <div class="assessment-result">
                <span class="score">得分: {{ item.totalScore ?? '-' }}</span>
                <ElTag 
                  v-if="item.riskLevel" 
                  :type="riskLevelMap[item.riskLevel]?.type || 'info'" 
                  size="small"
                >
                  {{ riskLevelMap[item.riskLevel]?.label || item.riskLevel }}
                </ElTag>
              </div>
              <div class="assessment-time">
                完成于 {{ item.completeTime?.substring(0, 16) || '-' }}
              </div>
            </div>
            <ElButton type="primary" size="small" round>报告</ElButton>
          </div>
        </div>
        <ElEmpty v-else description="暂无已完成的测评" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.page-container { 
  padding: 20px;
  max-width: 900px;
  margin: 0 auto;
}

.page-header { 
  margin-bottom: 20px;
  text-align: center;
}

.page-title { 
  font-size: 24px; 
  font-weight: 600; 
  margin-bottom: 8px;
  color: #1e293b;
}

.page-desc { 
  color: #64748b; 
  font-size: 14px; 
}

.main-card {
  background: white;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  overflow: hidden;
}

/* Tab头部 */
.tab-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #f1f5f9;
  gap: 12px;
}

.tabs {
  display: flex;
  gap: 4px;
}

.tab-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
  color: #64748b;
  transition: all 0.2s;
  position: relative;
}

.tab-item:hover {
  background: #f8fafc;
}

.tab-item.active {
  background: #3b82f6;
  color: white;
}

.tab-item .badge {
  position: absolute;
  top: -2px;
  right: -2px;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  background: #ef4444;
  color: white;
  border-radius: 9px;
  font-size: 11px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.search-box {
  width: 180px;
}

/* Tab内容 */
.tab-content {
  padding: 16px;
}

/* 分类筛选 */
.categories {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.category-chip {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  border-radius: 16px;
  background: #f8fafc;
  cursor: pointer;
  font-size: 13px;
  color: #64748b;
  transition: all 0.2s;
}

.category-chip:hover {
  background: #e2e8f0;
}

.category-chip.active {
  background: #3b82f6;
  color: white;
}

/* 量表列表 */
.scales-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.scale-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: #f8fafc;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.scale-item:hover {
  background: #f1f5f9;
  transform: translateX(4px);
}

.scale-item:active {
  transform: scale(0.99);
}

.scale-info {
  flex: 1;
  min-width: 0;
}

.scale-name {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 6px;
}

.scale-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 12px;
  color: #94a3b8;
  margin-bottom: 6px;
}

.scale-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.scale-desc {
  font-size: 13px;
  color: #64748b;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.scale-action {
  flex-shrink: 0;
  margin-left: 12px;
}

/* 测评列表 */
.assessment-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.assessment-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: #fffbeb;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
  border-left: 4px solid #f59e0b;
}

.assessment-item.completed {
  background: #f0fdf4;
  border-left-color: #22c55e;
}

.assessment-item:hover {
  transform: translateX(4px);
}

.assessment-info {
  flex: 1;
  min-width: 0;
}

.assessment-name {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 8px;
}

.assessment-progress {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}

.assessment-progress .el-progress {
  flex: 1;
  max-width: 150px;
}

.progress-label {
  font-size: 12px;
  color: #64748b;
}

.assessment-result {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}

.assessment-result .score {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
}

.assessment-time {
  font-size: 12px;
  color: #94a3b8;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .page-container {
    padding: 12px;
  }
  
  .page-header {
    margin-bottom: 12px;
  }
  
  .page-title {
    font-size: 20px;
  }
  
  .page-desc {
    font-size: 13px;
  }
  
  .tab-header {
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
    padding: 10px 12px;
  }
  
  .tabs {
    justify-content: center;
  }
  
  .tab-item {
    padding: 6px 12px;
    font-size: 13px;
  }
  
  .tab-item span:not(.badge) {
    display: none;
  }
  
  .tab-item i {
    font-size: 18px;
  }
  
  .search-box {
    width: 100%;
  }
  
  .tab-content {
    padding: 12px;
  }
  
  .categories {
    gap: 6px;
    margin-bottom: 12px;
  }
  
  .category-chip {
    padding: 5px 10px;
    font-size: 12px;
  }
  
  .category-chip span {
    display: none;
  }
  
  .category-chip i {
    font-size: 16px;
  }
  
  .scale-item {
    padding: 12px;
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
  }
  
  .scale-action {
    margin-left: 0;
  }
  
  .scale-action .el-button {
    width: 100%;
  }
  
  .scale-meta {
    flex-wrap: wrap;
    gap: 8px;
  }
  
  .assessment-item {
    padding: 12px;
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
  }
  
  .assessment-item .el-button {
    width: 100%;
  }
}

@media (max-width: 480px) {
  .page-title {
    font-size: 18px;
  }
  
  .scale-name, .assessment-name {
    font-size: 14px;
  }
  
  .scale-desc {
    display: none;
  }
}
</style>
