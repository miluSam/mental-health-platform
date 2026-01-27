<script setup lang="ts">
import { ref } from 'vue';
import { ElMessage } from 'element-plus';

defineOptions({ name: 'StudentList' });

const searchForm = ref({
  keyword: '',
  grade: '',
  class: '',
  riskLevel: ''
});

const students = ref([
  {
    id: 1,
    studentNo: '2024001',
    name: '张三',
    gender: '男',
    grade: '2024级',
    class: '1班',
    phone: '138****1234',
    latestAssessment: 'SCL-90',
    assessmentDate: '2024-01-15',
    riskLevel: 'low',
    totalScore: 85,
    isFocused: false
  },
  {
    id: 2,
    studentNo: '2024002',
    name: '李四',
    gender: '女',
    grade: '2024级',
    class: '1班',
    phone: '139****5678',
    latestAssessment: 'SDS',
    assessmentDate: '2024-01-10',
    riskLevel: 'medium',
    totalScore: 72,
    isFocused: true
  },
  {
    id: 3,
    studentNo: '2024003',
    name: '王五',
    gender: '男',
    grade: '2024级',
    class: '2班',
    phone: '137****9012',
    latestAssessment: 'SAS',
    assessmentDate: '2024-01-12',
    riskLevel: 'high',
    totalScore: 95,
    isFocused: true
  }
]);

const riskLevelMap: Record<string, { label: string; type: any }> = {
  low: { label: '低风险', type: 'success' },
  medium: { label: '中风险', type: 'warning' },
  high: { label: '高风险', type: 'danger' }
};

const grades = ['2024级', '2023级', '2022级', '2021级'];
const classes = ['1班', '2班', '3班', '4班', '5班'];
const riskLevels = [
  { label: '低风险', value: 'low' },
  { label: '中风险', value: 'medium' },
  { label: '高风险', value: 'high' }
];

function handleSearch() {
  ElMessage.info('搜索功能开发中');
}

function handleReset() {
  searchForm.value = {
    keyword: '',
    grade: '',
    class: '',
    riskLevel: ''
  };
}

function handleViewDetail(row: any) {
  ElMessage.info(`查看学生详情：${row.name}`);
}

function handleViewAssessments(row: any) {
  ElMessage.info(`查看测评记录：${row.name}`);
}

function handleToggleFocus(row: any) {
  row.isFocused = !row.isFocused;
  ElMessage.success(row.isFocused ? '已添加到重点关注' : '已取消重点关注');
}

function handleExport() {
  ElMessage.success('导出学生数据');
}
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">负责学生列表</h2>
      <p class="page-desc">管理您负责的学生信息，查看学生测评数据</p>
    </div>
    
    <!-- 搜索表单 -->
    <ElCard class="mt-4">
      <ElForm :model="searchForm" inline>
        <ElFormItem label="关键词">
          <ElInput 
            v-model="searchForm.keyword" 
            placeholder="学号/姓名/手机号"
            clearable
          />
        </ElFormItem>
        <ElFormItem label="年级">
          <ElSelect v-model="searchForm.grade" placeholder="请选择" clearable>
            <ElOption v-for="grade in grades" :key="grade" :label="grade" :value="grade" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="班级">
          <ElSelect v-model="searchForm.class" placeholder="请选择" clearable>
            <ElOption v-for="cls in classes" :key="cls" :label="cls" :value="cls" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="风险等级">
          <ElSelect v-model="searchForm.riskLevel" placeholder="请选择" clearable>
            <ElOption 
              v-for="level in riskLevels" 
              :key="level.value" 
              :label="level.label" 
              :value="level.value" 
            />
          </ElSelect>
        </ElFormItem>
        <ElFormItem>
          <ElButton type="primary" @click="handleSearch">
            <i class="i-carbon-search mr-1" />
            搜索
          </ElButton>
          <ElButton @click="handleReset">重置</ElButton>
        </ElFormItem>
      </ElForm>
    </ElCard>
    
    <!-- 学生列表 -->
    <ElCard class="mt-4">
      <template #header>
        <div class="flex justify-between items-center">
          <span>学生列表（共 {{ students.length }} 人）</span>
          <ElButton type="success" @click="handleExport">
            <i class="i-carbon-download mr-1" />
            导出数据
          </ElButton>
        </div>
      </template>
      
      <ElTable :data="students" stripe>
        <ElTableColumn prop="studentNo" label="学号" width="120" />
        <ElTableColumn prop="name" label="姓名" width="100" />
        <ElTableColumn prop="gender" label="性别" width="80" />
        <ElTableColumn label="班级" width="150">
          <template #default="{ row }">
            {{ row.grade }} {{ row.class }}
          </template>
        </ElTableColumn>
        <ElTableColumn prop="phone" label="联系电话" width="130" />
        <ElTableColumn label="最近测评" width="200">
          <template #default="{ row }">
            <div class="text-sm">
              <div>{{ row.latestAssessment }}</div>
              <div class="text-gray-500">{{ row.assessmentDate }}</div>
            </div>
          </template>
        </ElTableColumn>
        <ElTableColumn label="风险等级" width="120">
          <template #default="{ row }">
            <ElTag :type="riskLevelMap[row.riskLevel].type">
              {{ riskLevelMap[row.riskLevel].label }}
            </ElTag>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="totalScore" label="总分" width="80" />
        <ElTableColumn label="关注状态" width="100">
          <template #default="{ row }">
            <ElTag v-if="row.isFocused" type="warning">
              <i class="i-carbon-star-filled" />
              重点关注
            </ElTag>
            <span v-else class="text-gray-400">-</span>
          </template>
        </ElTableColumn>
        <ElTableColumn label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <ElSpace>
              <ElButton type="primary" link @click="handleViewDetail(row)">
                详情
              </ElButton>
              <ElButton type="info" link @click="handleViewAssessments(row)">
                测评记录
              </ElButton>
              <ElButton 
                :type="row.isFocused ? 'warning' : 'default'" 
                link
                @click="handleToggleFocus(row)"
              >
                <i :class="row.isFocused ? 'i-carbon-star-filled' : 'i-carbon-star'" />
                {{ row.isFocused ? '取消关注' : '重点关注' }}
              </ElButton>
            </ElSpace>
          </template>
        </ElTableColumn>
      </ElTable>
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
