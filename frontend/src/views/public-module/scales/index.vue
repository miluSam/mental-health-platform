<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';
import { fetchPublicScaleList } from '@/service/api/student';

defineOptions({ name: 'ScalesList' });

const router = useRouter();
const loading = ref(false);
const activeCategory = ref('all');
const searchText = ref('');
const viewMode = ref<'card' | 'list'>('card');

const scales = ref<Api.Student.Scale[]>([]);

const categories = [
  { label: '全部量表', value: 'all', icon: 'i-carbon-grid' },
  { label: '综合评估', value: 'COMPREHENSIVE', icon: 'i-carbon-chart-radar' },
  { label: '情绪状态', value: 'EMOTION', icon: 'i-carbon-face-satisfied' },
  { label: '压力水平', value: 'STRESS', icon: 'i-carbon-warning-alt' },
  { label: '人际交往', value: 'INTERPERSONAL', icon: 'i-carbon-user-multiple' },
  { label: '学业适应', value: 'ACADEMIC', icon: 'i-carbon-education' }
];

const categoryTextMap: Record<string, string> = {
  COMPREHENSIVE: '综合评估',
  EMOTION: '情绪状态',
  STRESS: '压力水平',
  INTERPERSONAL: '人际交往',
  ACADEMIC: '学业适应',
  PERSONALITY: '人格特质',
  OTHER: '其他'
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

const recommendedScales = computed(() => {
  return scales.value.filter(item => item.isRecommended);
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

function handleStartAssessment(scale: Api.Student.Scale) {
  router.push({ 
    path: '/student-module/assessments',
    query: { scaleId: scale.id }
  });
}

function handleViewDetail(scale: Api.Student.Scale) {
  ElMessage.info(`查看详情：${scale.name}`);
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
      <h2 class="page-title">心理测评量表</h2>
      <p class="page-desc">选择适合您的心理测评量表，了解自己的心理健康状况</p>
    </div>
    
    <!-- 搜索栏 -->
    <ElCard class="mt-4">
      <div class="search-bar">
        <ElInput 
          v-model="searchText" 
          placeholder="搜索量表名称、关键词..." 
          size="large"
          clearable
        >
          <template #prefix>
            <i class="i-carbon-search" />
          </template>
        </ElInput>
        <div class="view-toggle">
          <ElButtonGroup>
            <ElButton :type="viewMode === 'card' ? 'primary' : 'default'" @click="viewMode = 'card'">
              <i class="i-carbon-grid" />
            </ElButton>
            <ElButton :type="viewMode === 'list' ? 'primary' : 'default'" @click="viewMode = 'list'">
              <i class="i-carbon-list" />
            </ElButton>
          </ElButtonGroup>
        </div>
      </div>
    </ElCard>
    
    <!-- 分类导航 -->
    <ElCard class="mt-4">
      <div class="categories">
        <div 
          v-for="cat in categories" 
          :key="cat.value"
          class="category-item"
          :class="{ active: activeCategory === cat.value }"
          @click="activeCategory = cat.value"
        >
          <i :class="cat.icon" />
          <span>{{ cat.label }}</span>
        </div>
      </div>
    </ElCard>
    
    <!-- 推荐量表 -->
    <ElCard v-if="activeCategory === 'all' && recommendedScales.length > 0" class="mt-4">
      <template #header>
        <div class="flex items-center gap-2">
          <i class="i-carbon-star-filled text-yellow-500" />
          <span class="font-semibold">系统推荐</span>
        </div>
      </template>
      <div class="scales-grid">
        <ElCard 
          v-for="scale in recommendedScales" 
          :key="scale.id" 
          class="scale-card recommended"
          shadow="hover"
        >
          <div class="scale-badge">推荐</div>
          <div class="scale-header">
            <h3 class="scale-name">{{ scale.name }}</h3>
            <ElTag size="small">{{ getCategoryText(scale.category) }}</ElTag>
          </div>
          <div class="scale-desc">{{ scale.description }}</div>
          <div class="scale-meta">
            <div class="meta-item">
              <i class="i-carbon-time" />
              <span>约{{ scale.estimatedMinutes || 15 }}分钟</span>
            </div>
            <div class="meta-item">
              <i class="i-carbon-document" />
              <span>{{ scale.questionCount || 0 }}题</span>
            </div>
          </div>
          <div class="scale-actions">
            <ElButton type="primary" @click="handleStartAssessment(scale)">
              开始测评
            </ElButton>
            <ElButton @click="handleViewDetail(scale)">
              查看详情
            </ElButton>
          </div>
        </ElCard>
      </div>
    </ElCard>
    
    <!-- 量表列表 -->
    <ElCard class="mt-4">
      <template #header>
        <span class="font-semibold">
          {{ activeCategory === 'all' ? '全部量表' : categories.find(c => c.value === activeCategory)?.label }}
          ({{ filteredScales.length }})
        </span>
      </template>
      
      <div v-if="viewMode === 'card'" class="scales-grid">
        <ElCard 
          v-for="scale in filteredScales" 
          :key="scale.id" 
          class="scale-card"
          shadow="hover"
        >
          <div class="scale-header">
            <h3 class="scale-name">{{ scale.name }}</h3>
            <ElTag size="small">{{ getCategoryText(scale.category) }}</ElTag>
          </div>
          <div class="scale-desc">{{ scale.description }}</div>
          <div class="scale-meta">
            <div class="meta-item">
              <i class="i-carbon-time" />
              <span>约{{ scale.estimatedMinutes || 15 }}分钟</span>
            </div>
            <div class="meta-item">
              <i class="i-carbon-document" />
              <span>{{ scale.questionCount || 0 }}题</span>
            </div>
          </div>
          <div class="scale-actions">
            <ElButton type="primary" @click="handleStartAssessment(scale)">
              开始测评
            </ElButton>
            <ElButton @click="handleViewDetail(scale)">
              查看详情
            </ElButton>
          </div>
        </ElCard>
      </div>
      
      <ElTable v-else :data="filteredScales" stripe>
        <ElTableColumn prop="name" label="量表名称" min-width="200" />
        <ElTableColumn label="类别" width="120">
          <template #default="{ row }">
            {{ getCategoryText(row.category) }}
          </template>
        </ElTableColumn>
        <ElTableColumn label="时长/题数" width="150">
          <template #default="{ row }">
            {{ row.estimatedMinutes || 15 }}分钟 / {{ row.questionCount || 0 }}题
          </template>
        </ElTableColumn>
        <ElTableColumn label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <ElSpace>
              <ElButton type="primary" link @click="handleStartAssessment(row)">
                开始测评
              </ElButton>
              <ElButton link @click="handleViewDetail(row)">
                查看详情
              </ElButton>
            </ElSpace>
          </template>
        </ElTableColumn>
      </ElTable>
      
      <div v-if="filteredScales.length === 0" class="py-8">
        <ElEmpty description="暂无相关量表" />
      </div>
    </ElCard>
  </div>
</template>

<style scoped>
.page-container { padding: 20px; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 24px; font-weight: 600; margin-bottom: 8px; }
.page-desc { color: #666; font-size: 14px; }
.search-bar { display: flex; gap: 16px; align-items: center; }
.view-toggle { flex-shrink: 0; }
.categories { display: flex; gap: 12px; flex-wrap: wrap; }
.category-item { display: flex; align-items: center; gap: 6px; padding: 8px 16px; border-radius: 8px; background: #f5f7fa; cursor: pointer; transition: all 0.3s; }
.category-item:hover { background: #e4e7ed; }
.category-item.active { background: #409eff; color: white; }
.scales-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(350px, 1fr)); gap: 20px; }
.scale-card { position: relative; transition: all 0.3s; }
.scale-card:hover { transform: translateY(-4px); }
.scale-card.recommended { border: 2px solid #f59e0b; }
.scale-badge { position: absolute; top: 12px; right: 12px; padding: 4px 12px; background: linear-gradient(135deg, #f59e0b 0%, #f97316 100%); color: white; border-radius: 12px; font-size: 12px; font-weight: 600; }
.scale-header { display: flex; justify-content: space-between; align-items: start; margin-bottom: 12px; }
.scale-name { font-size: 16px; font-weight: 600; flex: 1; margin-right: 8px; }
.scale-desc { font-size: 14px; color: #666; line-height: 1.6; margin-bottom: 16px; min-height: 44px; }
.scale-meta { display: grid; grid-template-columns: repeat(2, 1fr); gap: 8px; margin-bottom: 16px; }
.meta-item { display: flex; align-items: center; gap: 4px; font-size: 13px; color: #666; }
.scale-actions { display: flex; gap: 8px; padding-top: 16px; border-top: 1px solid #eee; }
</style>
