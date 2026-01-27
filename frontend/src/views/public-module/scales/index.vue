<script setup lang="ts">
import { ref, computed } from 'vue';
import { ElMessage } from 'element-plus';

defineOptions({ name: 'ScalesList' });

const activeCategory = ref('all');
const searchText = ref('');
const viewMode = ref<'card' | 'list'>('card');

const scales = ref([
  {
    id: 1,
    name: 'SCL-90症状自评量表',
    code: 'SCL-90',
    category: '综合评估',
    description: '全面评估心理健康状况，包含躯体化、强迫、人际关系等9个维度',
    duration: 15,
    questionCount: 90,
    dimensions: ['躯体化', '强迫症状', '人际关系', '抑郁', '焦虑'],
    participants: 1234,
    rating: 4.8,
    isRecommended: true,
    适用场景: '全面心理健康筛查'
  },
  {
    id: 2,
    name: 'SDS抑郁自评量表',
    code: 'SDS',
    category: '情绪状态',
    description: '评估抑郁情绪的严重程度，帮助识别抑郁倾向',
    duration: 10,
    questionCount: 20,
    dimensions: ['情感症状', '生理症状', '心理症状'],
    participants: 856,
    rating: 4.6,
    isRecommended: true,
    适用场景: '情绪低落、兴趣减退'
  },
  {
    id: 3,
    name: 'SAS焦虑自评量表',
    code: 'SAS',
    category: '情绪状态',
    description: '评估焦虑情绪的程度，识别焦虑症状',
    duration: 10,
    questionCount: 20,
    dimensions: ['精神性焦虑', '躯体性焦虑'],
    participants: 723,
    rating: 4.5,
    isRecommended: false,
    适用场景: '紧张不安、担心过度'
  },
  {
    id: 4,
    name: '大学生压力量表',
    code: 'STRESS',
    category: '压力水平',
    description: '评估学业、人际、家庭等多方面压力',
    duration: 12,
    questionCount: 30,
    dimensions: ['学业压力', '人际压力', '家庭压力', '经济压力'],
    participants: 645,
    rating: 4.7,
    isRecommended: true,
    适用场景: '学习压力大、适应困难'
  }
]);

const categories = [
  { label: '全部量表', value: 'all', icon: 'i-carbon-grid' },
  { label: '综合评估', value: '综合评估', icon: 'i-carbon-chart-radar' },
  { label: '情绪状态', value: '情绪状态', icon: 'i-carbon-face-satisfied' },
  { label: '压力水平', value: '压力水平', icon: 'i-carbon-warning-alt' },
  { label: '人际交往', value: '人际交往', icon: 'i-carbon-user-multiple' },
  { label: '学业适应', value: '学业适应', icon: 'i-carbon-education' }
];

const filteredScales = computed(() => {
  let result = scales.value;
  
  if (activeCategory.value !== 'all') {
    result = result.filter(item => item.category === activeCategory.value);
  }
  
  if (searchText.value) {
    result = result.filter(item => 
      item.name.includes(searchText.value) || 
      item.description.includes(searchText.value) ||
      item.适用场景.includes(searchText.value)
    );
  }
  
  return result;
});

const recommendedScales = computed(() => {
  return scales.value.filter(item => item.isRecommended);
});

function handleStartAssessment(scale: any) {
  ElMessage.success(`开始测评：${scale.name}`);
}

function handleViewDetail(scale: any) {
  ElMessage.info(`查看详情：${scale.name}`);
}
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">心理测评量表</h2>
      <p class="page-desc">选择适合您的心理测评量表，了解自己的心理健康状况</p>
    </div>
    
    <!-- 搜索栏 -->
    <ElCard class="mt-4">
      <div class="search-bar">
        <ElInput 
          v-model="searchText" 
          placeholder="搜索量表名称、关键词、适用场景..." 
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
    <ElCard v-if="activeCategory === 'all'" class="mt-4">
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
            <ElTag size="small">{{ scale.category }}</ElTag>
          </div>
          <div class="scale-desc">{{ scale.description }}</div>
          <div class="scale-meta">
            <div class="meta-item">
              <i class="i-carbon-time" />
              <span>约{{ scale.duration }}分钟</span>
            </div>
            <div class="meta-item">
              <i class="i-carbon-document" />
              <span>{{ scale.questionCount }}题</span>
            </div>
            <div class="meta-item">
              <i class="i-carbon-user-multiple" />
              <span>{{ scale.participants }}人参与</span>
            </div>
            <div class="meta-item">
              <i class="i-carbon-star-filled text-yellow-500" />
              <span>{{ scale.rating }}</span>
            </div>
          </div>
          <div class="scale-dimensions">
            <ElTag v-for="dim in scale.dimensions.slice(0, 3)" :key="dim" size="small" type="info">
              {{ dim }}
            </ElTag>
            <ElTag v-if="scale.dimensions.length > 3" size="small" type="info">
              +{{ scale.dimensions.length - 3 }}
            </ElTag>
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
          {{ activeCategory === 'all' ? '全部量表' : activeCategory }}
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
            <ElTag size="small">{{ scale.category }}</ElTag>
          </div>
          <div class="scale-scenario">
            <i class="i-carbon-tag" />
            适用场景：{{ scale.适用场景 }}
          </div>
          <div class="scale-desc">{{ scale.description }}</div>
          <div class="scale-meta">
            <div class="meta-item">
              <i class="i-carbon-time" />
              <span>约{{ scale.duration }}分钟</span>
            </div>
            <div class="meta-item">
              <i class="i-carbon-document" />
              <span>{{ scale.questionCount }}题</span>
            </div>
            <div class="meta-item">
              <i class="i-carbon-user-multiple" />
              <span>{{ scale.participants }}人</span>
            </div>
            <div class="meta-item">
              <i class="i-carbon-star-filled text-yellow-500" />
              <span>{{ scale.rating }}</span>
            </div>
          </div>
          <div class="scale-dimensions">
            <span class="dimensions-label">测评维度：</span>
            <ElTag v-for="dim in scale.dimensions" :key="dim" size="small" type="info">
              {{ dim }}
            </ElTag>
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
        <ElTableColumn prop="category" label="类别" width="120" />
        <ElTableColumn prop="适用场景" label="适用场景" width="150" />
        <ElTableColumn label="时长/题数" width="120">
          <template #default="{ row }">
            {{ row.duration }}分钟 / {{ row.questionCount }}题
          </template>
        </ElTableColumn>
        <ElTableColumn label="参与/评分" width="120">
          <template #default="{ row }">
            {{ row.participants }}人 / {{ row.rating }}分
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

.search-bar {
  display: flex;
  gap: 16px;
  align-items: center;
}

.view-toggle {
  flex-shrink: 0;
}

.categories {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.category-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 8px;
  background: #f5f7fa;
  cursor: pointer;
  transition: all 0.3s;
}

.category-item:hover {
  background: #e4e7ed;
}

.category-item.active {
  background: #409eff;
  color: white;
}

.scales-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.scale-card {
  position: relative;
  transition: all 0.3s;
}

.scale-card:hover {
  transform: translateY(-4px);
}

.scale-card.recommended {
  border: 2px solid #f59e0b;
}

.scale-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 4px 12px;
  background: linear-gradient(135deg, #f59e0b 0%, #f97316 100%);
  color: white;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.scale-header {
  display: flex;
  justify-content: space-between;
  align-items: start;
  margin-bottom: 12px;
}

.scale-name {
  font-size: 16px;
  font-weight: 600;
  flex: 1;
  margin-right: 8px;
}

.scale-scenario {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  background: #fff3e0;
  border-radius: 6px;
  font-size: 13px;
  color: #e65100;
  margin-bottom: 12px;
}

.scale-desc {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin-bottom: 16px;
}

.scale-meta {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
  margin-bottom: 12px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #666;
}

.scale-dimensions {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 16px;
  align-items: center;
}

.dimensions-label {
  font-size: 13px;
  color: #666;
}

.scale-actions {
  display: flex;
  gap: 8px;
  padding-top: 16px;
  border-top: 1px solid #eee;
}
</style>
