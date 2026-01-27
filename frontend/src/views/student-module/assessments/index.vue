<script setup lang="ts">
import { ref, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';

defineOptions({ name: 'MyAssessments' });

const activeTab = ref('all');
const searchText = ref('');

// 模拟数据
const assessments = ref([
  {
    id: 1,
    scaleName: 'SCL-90症状自评量表',
    scaleType: '心理健康',
    status: 'completed',
    progress: 100,
    startTime: '2024-01-15 10:30',
    completeTime: '2024-01-15 10:45',
    totalScore: 85,
    riskLevel: 'low',
    duration: '15分钟'
  },
  {
    id: 2,
    scaleName: 'SAS焦虑自评量表',
    scaleType: '焦虑评估',
    status: 'in_progress',
    progress: 60,
    startTime: '2024-01-20 14:20',
    completeTime: '-',
    totalScore: null,
    riskLevel: null,
    duration: '-'
  },
  {
    id: 3,
    scaleName: 'SDS抑郁自评量表',
    scaleType: '抑郁评估',
    status: 'completed',
    progress: 100,
    startTime: '2024-01-10 09:15',
    completeTime: '2024-01-10 09:30',
    totalScore: 72,
    riskLevel: 'medium',
    duration: '15分钟'
  },
  {
    id: 4,
    scaleName: 'PSTR创伤后应激障碍量表',
    scaleType: '应激评估',
    status: 'not_started',
    progress: 0,
    startTime: '-',
    completeTime: '-',
    totalScore: null,
    riskLevel: null,
    duration: '-'
  }
]);

const statusMap: Record<string, { label: string; type: any }> = {
  completed: { label: '已完成', type: 'success' },
  in_progress: { label: '进行中', type: 'warning' },
  not_started: { label: '未开始', type: 'info' }
};

const riskLevelMap: Record<string, { label: string; type: any }> = {
  low: { label: '低风险', type: 'success' },
  medium: { label: '中风险', type: 'warning' },
  high: { label: '高风险', type: 'danger' }
};

const filteredAssessments = computed(() => {
  let result = assessments.value;
  
  if (activeTab.value !== 'all') {
    result = result.filter(item => item.status === activeTab.value);
  }
  
  if (searchText.value) {
    result = result.filter(item => 
      item.scaleName.includes(searchText.value) || 
      item.scaleType.includes(searchText.value)
    );
  }
  
  return result;
});

function handleContinue(row: any) {
  ElMessage.info(`继续测评：${row.scaleName}`);
}

function handleStart(row: any) {
  ElMessage.info(`开始测评：${row.scaleName}`);
}

function handleViewReport(row: any) {
  ElMessage.info(`查看报告：${row.scaleName}`);
}

function handleDelete(row: any) {
  ElMessageBox.confirm('确定要删除这条测评记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = assessments.value.findIndex(item => item.id === row.id);
    if (index > -1) {
      assessments.value.splice(index, 1);
      ElMessage.success('删除成功');
    }
  }).catch(() => {});
}
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">我的测评记录</h2>
      <p class="page-desc">查看和管理您的心理测评记录，跟踪测评进度</p>
    </div>
    
    <ElCard class="mt-4">
      <template #header>
        <div class="flex justify-between items-center">
          <ElTabs v-model="activeTab" class="flex-1">
            <ElTabPane label="全部" name="all" />
            <ElTabPane label="已完成" name="completed" />
            <ElTabPane label="进行中" name="in_progress" />
            <ElTabPane label="未开始" name="not_started" />
          </ElTabs>
          <ElInput 
            v-model="searchText" 
            placeholder="搜索量表名称或类型" 
            style="width: 250px"
            clearable
          >
            <template #prefix>
              <i class="i-carbon-search" />
            </template>
          </ElInput>
        </div>
      </template>
      
      <ElTable :data="filteredAssessments" stripe>
        <ElTableColumn prop="scaleName" label="量表名称" min-width="200" />
        <ElTableColumn prop="scaleType" label="测评类型" width="120" />
        <ElTableColumn label="状态" width="100">
          <template #default="{ row }">
            <ElTag :type="statusMap[row.status].type">
              {{ statusMap[row.status].label }}
            </ElTag>
          </template>
        </ElTableColumn>
        <ElTableColumn label="进度" width="150">
          <template #default="{ row }">
            <div class="flex items-center gap-2">
              <ElProgress 
                :percentage="row.progress" 
                :status="row.status === 'completed' ? 'success' : undefined"
                :stroke-width="8"
              />
            </div>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="startTime" label="开始时间" width="160" />
        <ElTableColumn prop="completeTime" label="完成时间" width="160" />
        <ElTableColumn prop="duration" label="用时" width="100" />
        <ElTableColumn label="风险等级" width="100">
          <template #default="{ row }">
            <ElTag v-if="row.riskLevel" :type="riskLevelMap[row.riskLevel].type">
              {{ riskLevelMap[row.riskLevel].label }}
            </ElTag>
            <span v-else class="text-gray-400">-</span>
          </template>
        </ElTableColumn>
        <ElTableColumn label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <ElSpace>
              <ElButton 
                v-if="row.status === 'completed'" 
                type="primary" 
                link
                @click="handleViewReport(row)"
              >
                查看报告
              </ElButton>
              <ElButton 
                v-else-if="row.status === 'in_progress'" 
                type="warning" 
                link
                @click="handleContinue(row)"
              >
                继续测评
              </ElButton>
              <ElButton 
                v-else 
                type="success" 
                link
                @click="handleStart(row)"
              >
                开始测评
              </ElButton>
              <ElButton 
                type="danger" 
                link
                @click="handleDelete(row)"
              >
                删除
              </ElButton>
            </ElSpace>
          </template>
        </ElTableColumn>
      </ElTable>
      
      <div v-if="filteredAssessments.length === 0" class="py-8">
        <ElEmpty description="暂无测评记录" />
      </div>
    </ElCard>
  </div>
</template>

<style scoped>
.page-container {
  padding: 20px;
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
</style>
