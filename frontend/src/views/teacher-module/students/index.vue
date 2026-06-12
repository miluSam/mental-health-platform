<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { fetchStudentList, fetchStudentAssessments, addFocusStudent, removeFocusStudent } from '@/service/api/teacher';

defineOptions({ name: 'StudentList' });

const router = useRouter();
const loading = ref(false);
const searchForm = ref({
  keyword: '',
  grade: '',
  className: '',
  riskLevel: ''
});

const students = ref<Api.Teacher.StudentInfo[]>([]);
const total = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

// 学生详情弹窗
const detailDialogVisible = ref(false);
const currentStudent = ref<Api.Teacher.StudentInfo | null>(null);
const studentAssessments = ref<Api.User.AssessmentHistory[]>([]);

// 添加关注弹窗
const focusDialogVisible = ref(false);
const focusForm = ref({
  studentId: 0,
  focusReason: '',
  riskLevel: 'MEDIUM',
  notes: ''
});

const riskLevelMap: Record<string, { label: string; type: any }> = {
  LOW: { label: '低风险', type: 'success' },
  MEDIUM: { label: '中风险', type: 'warning' },
  HIGH: { label: '高风险', type: 'danger' }
};

// 动态获取的年级和班级选项
const grades = ref<string[]>([]);
const classes = ref<string[]>([]);
const riskLevels = [
  { label: '低风险', value: 'LOW' },
  { label: '中风险', value: 'MEDIUM' },
  { label: '高风险', value: 'HIGH' }
];

// 从学生数据中提取年级和班级选项
function extractFilterOptions() {
  const gradeSet = new Set<string>();
  const classSet = new Set<string>();
  
  students.value.forEach(s => {
    if (s.grade) gradeSet.add(s.grade);
    if (s.className) classSet.add(s.className);
  });
  
  grades.value = Array.from(gradeSet).sort().reverse();
  classes.value = Array.from(classSet).sort();
}

async function loadStudents() {
  loading.value = true;
  try {
    const { data, error } = await fetchStudentList({
      keyword: searchForm.value.keyword,
      grade: searchForm.value.grade,
      className: searchForm.value.className,
      riskLevel: searchForm.value.riskLevel,
      page: currentPage.value,
      size: pageSize.value
    });
    if (!error && data) {
      students.value = data.records || [];
      total.value = data.total || 0;
      // 首次加载时提取筛选选项
      if (grades.value.length === 0) {
        extractFilterOptions();
      }
    }
  } finally {
    loading.value = false;
  }
}

function handleSearch() {
  currentPage.value = 1;
  loadStudents();
}

function handleReset() {
  searchForm.value = { keyword: '', grade: '', className: '', riskLevel: '' };
  handleSearch();
}

async function handleViewDetail(row: Api.Teacher.StudentInfo) {
  currentStudent.value = row;
  loading.value = true;
  try {
    const { data, error } = await fetchStudentAssessments(row.id);
    if (!error && data) {
      studentAssessments.value = data;
    }
  } finally {
    loading.value = false;
  }
  detailDialogVisible.value = true;
}

function handleShowFocusDialog(row: Api.Teacher.StudentInfo) {
  focusForm.value = {
    studentId: row.id,
    focusReason: '',
    riskLevel: row.riskLevel || 'MEDIUM',
    notes: ''
  };
  focusDialogVisible.value = true;
}

async function handleAddFocus() {
  if (!focusForm.value.focusReason) {
    ElMessage.warning('请填写关注原因');
    return;
  }
  loading.value = true;
  try {
    const { error } = await addFocusStudent(focusForm.value);
    if (!error) {
      ElMessage.success('添加重点关注成功');
      focusDialogVisible.value = false;
      loadStudents();
    }
  } finally {
    loading.value = false;
  }
}

async function handleRemoveFocus(row: Api.Teacher.StudentInfo) {
  if (!row.focusId) return;
  
  try {
    await ElMessageBox.confirm('确定要取消对该学生的重点关注吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    loading.value = true;
    const { error } = await removeFocusStudent(row.focusId);
    if (!error) {
      ElMessage.success('已取消重点关注');
      loadStudents();
    }
  } catch {
    // 用户取消
  } finally {
    loading.value = false;
  }
}

// 跳转到私信页面与学生聊天
function handleGoToChat(row: Api.Teacher.StudentInfo) {
  // 跳转到私信页面，可以带上学生ID作为参数
  router.push({
    path: '/public-module/chat',
    query: { userId: row.id, userName: row.name }
  });
}

function handlePageChange(page: number) {
  currentPage.value = page;
  loadStudents();
}

function handleExport() {
  if (students.value.length === 0) {
    ElMessage.warning('暂无数据可导出');
    return;
  }
  
  // 构建CSV数据
  const headers = ['学号', '姓名', '性别', '年级', '班级', '专业', '联系电话', '风险等级', '最近测评', '测评时间', '测评分数', '是否关注'];
  const rows = students.value.map(student => [
    student.studentNo || '',
    student.name || '',
    student.gender || '',
    student.grade || '',
    student.className || '',
    student.major || '',
    student.phone || '',
    student.riskLevelText || getRiskInfo(student.riskLevel).label || '-',
    student.latestScaleName || '-',
    formatDateTime(student.latestAssessmentTime),
    student.latestScore || '-',
    student.isFocused ? '是' : '否'
  ]);
  
  // 添加BOM以支持中文
  let csvContent = '\uFEFF' + headers.join(',') + '\n';
  rows.forEach(row => {
    // 处理包含逗号或换行的字段
    const processedRow = row.map(cell => {
      const cellStr = String(cell);
      if (cellStr.includes(',') || cellStr.includes('\n') || cellStr.includes('"')) {
        return '"' + cellStr.replace(/"/g, '""') + '"';
      }
      return cellStr;
    });
    csvContent += processedRow.join(',') + '\n';
  });
  
  // 创建下载
  const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
  const link = document.createElement('a');
  const url = URL.createObjectURL(blob);
  link.setAttribute('href', url);
  link.setAttribute('download', `学生列表_${new Date().toISOString().slice(0, 10)}.csv`);
  link.style.visibility = 'hidden';
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
  
  ElMessage.success('导出成功');
}

function getRiskInfo(level: string) {
  return riskLevelMap[level?.toUpperCase()] || { label: '-', type: 'info' };
}

function formatDateTime(dateStr: string) {
  if (!dateStr) return '-';
  return dateStr.replace('T', ' ').substring(0, 16);
}

onMounted(() => {
  loadStudents();
});
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">负责学生列表</h2>
      <p class="page-desc">管理您负责的学生信息，查看学生测评数据</p>
    </div>
    
    <ElCard class="mt-4">
      <ElForm :model="searchForm" inline class="search-form">
        <ElFormItem label="关键词">
          <ElInput v-model="searchForm.keyword" placeholder="学号/姓名/手机号" clearable style="width: 180px" />
        </ElFormItem>
        <ElFormItem label="年级">
          <ElSelect v-model="searchForm.grade" placeholder="全部年级" clearable style="width: 140px">
            <ElOption v-for="grade in grades" :key="grade" :label="grade" :value="grade" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="班级">
          <ElSelect v-model="searchForm.className" placeholder="全部班级" clearable style="width: 140px">
            <ElOption v-for="cls in classes" :key="cls" :label="cls" :value="cls" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="风险等级">
          <ElSelect v-model="searchForm.riskLevel" placeholder="全部等级" clearable style="width: 120px">
            <ElOption v-for="level in riskLevels" :key="level.value" :label="level.label" :value="level.value" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem>
          <ElButton type="primary" @click="handleSearch">
            <i class="i-carbon-search mr-1" />搜索
          </ElButton>
          <ElButton @click="handleReset">重置</ElButton>
        </ElFormItem>
      </ElForm>
    </ElCard>
    
    <ElCard class="mt-4" v-loading="loading">
      <template #header>
        <div class="flex justify-between items-center">
          <span>学生列表（共 {{ total }} 人）</span>
          <ElButton type="success" @click="handleExport">
            <i class="i-carbon-download mr-1" />导出数据
          </ElButton>
        </div>
      </template>
      
      <ElTable :data="students" stripe style="width: 100%">
        <ElTableColumn prop="studentNo" label="学号" min-width="120" />
        <ElTableColumn prop="name" label="姓名" min-width="80" />
        <ElTableColumn prop="gender" label="性别" width="60" />
        <ElTableColumn label="班级" min-width="140">
          <template #default="{ row }">{{ row.grade }} {{ row.className }}</template>
        </ElTableColumn>
        <ElTableColumn prop="phone" label="联系电话" min-width="120" />
        <ElTableColumn label="最近测评" min-width="160">
          <template #default="{ row }">
            <div v-if="row.latestScaleName" class="text-sm">
              <div>{{ row.latestScaleName }}</div>
              <div class="text-gray-500">{{ formatDateTime(row.latestAssessmentTime) }}</div>
            </div>
            <span v-else class="text-gray-400">暂无</span>
          </template>
        </ElTableColumn>
        <ElTableColumn label="风险等级" width="100" align="center">
          <template #default="{ row }">
            <ElTag v-if="row.riskLevel" :type="getRiskInfo(row.riskLevel).type" size="small">
              {{ row.riskLevelText || getRiskInfo(row.riskLevel).label }}
            </ElTag>
            <span v-else class="text-gray-400">-</span>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="latestScore" label="总分" width="70" align="center" />
        <ElTableColumn label="关注" width="80" align="center">
          <template #default="{ row }">
            <ElTag v-if="row.isFocused" type="warning" size="small">
              <i class="i-carbon-star-filled" />关注
            </ElTag>
            <span v-else class="text-gray-400">-</span>
          </template>
        </ElTableColumn>
        <ElTableColumn label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <ElButton type="primary" link size="small" @click="handleViewDetail(row)">详情</ElButton>
            <ElButton type="success" link size="small" @click="handleGoToChat(row)">私信</ElButton>
            <ElButton v-if="row.isFocused" type="warning" link size="small" @click="handleRemoveFocus(row)">取消关注</ElButton>
            <ElButton v-else link size="small" @click="handleShowFocusDialog(row)">关注</ElButton>
          </template>
        </ElTableColumn>
      </ElTable>
      
      <div class="mt-4 flex justify-end">
        <ElPagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="handlePageChange"
        />
      </div>
    </ElCard>

    <!-- 学生详情弹窗 -->
    <ElDialog v-model="detailDialogVisible" :title="currentStudent?.name + ' - 学生详情'" width="700px">
      <div v-if="currentStudent" class="student-detail">
        <div class="info-section">
          <h4>基本信息</h4>
          <div class="info-grid">
            <div class="info-item"><span class="label">学号：</span>{{ currentStudent.studentNo }}</div>
            <div class="info-item"><span class="label">姓名：</span>{{ currentStudent.name }}</div>
            <div class="info-item"><span class="label">性别：</span>{{ currentStudent.gender }}</div>
            <div class="info-item"><span class="label">年级：</span>{{ currentStudent.grade }}</div>
            <div class="info-item"><span class="label">班级：</span>{{ currentStudent.className }}</div>
            <div class="info-item"><span class="label">专业：</span>{{ currentStudent.major }}</div>
            <div class="info-item"><span class="label">电话：</span>{{ currentStudent.phone }}</div>
            <div class="info-item"><span class="label">邮箱：</span>{{ currentStudent.email || '-' }}</div>
          </div>
        </div>
        
        <div class="info-section">
          <h4>测评统计</h4>
          <div class="stats-row">
            <div class="stat-item">
              <div class="stat-value">{{ currentStudent.totalAssessments || 0 }}</div>
              <div class="stat-label">总测评次数</div>
            </div>
            <div class="stat-item">
              <div class="stat-value text-red-500">{{ currentStudent.highRiskCount || 0 }}</div>
              <div class="stat-label">高风险次数</div>
            </div>
          </div>
        </div>
        
        <div class="info-section">
          <h4>测评历史</h4>
          <ElTable :data="studentAssessments" max-height="300">
            <ElTableColumn prop="scaleName" label="量表名称" />
            <ElTableColumn label="完成时间" width="160">
              <template #default="{ row }">{{ formatDateTime(row.completeTime) }}</template>
            </ElTableColumn>
            <ElTableColumn prop="totalScore" label="总分" width="80" />
            <ElTableColumn label="风险等级" width="100">
              <template #default="{ row }">
                <ElTag :type="getRiskInfo(row.riskLevel).type">{{ row.riskLevelText }}</ElTag>
              </template>
            </ElTableColumn>
          </ElTable>
        </div>
      </div>
    </ElDialog>
    
    <!-- 添加关注弹窗 -->
    <ElDialog v-model="focusDialogVisible" title="添加重点关注" width="500px">
      <ElForm :model="focusForm" label-width="100px">
        <ElFormItem label="关注原因" required>
          <ElInput v-model="focusForm.focusReason" type="textarea" :rows="3" placeholder="请输入关注原因" />
        </ElFormItem>
        <ElFormItem label="风险等级">
          <ElSelect v-model="focusForm.riskLevel">
            <ElOption v-for="level in riskLevels" :key="level.value" :label="level.label" :value="level.value" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="备注">
          <ElInput v-model="focusForm.notes" type="textarea" :rows="2" placeholder="其他备注信息" />
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="focusDialogVisible = false">取消</ElButton>
        <ElButton type="primary" @click="handleAddFocus" :loading="loading">确定</ElButton>
      </template>
    </ElDialog>
  </div>
</template>

<style scoped>
.page-container { 
  padding: 16px; 
  width: 100%;
  box-sizing: border-box;
}
.page-header { margin-bottom: 16px; }
.page-title { font-size: 22px; font-weight: 600; margin-bottom: 6px; }
.page-desc { color: #666; font-size: 14px; }
.student-detail { }
.info-section { margin-bottom: 24px; }
.info-section h4 { font-size: 16px; font-weight: 600; margin-bottom: 12px; padding-bottom: 8px; border-bottom: 1px solid #eee; }
.info-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 12px; }
.info-item { font-size: 14px; }
.info-item .label { color: #666; }
.stats-row { display: flex; gap: 40px; }
.stat-item { text-align: center; }
.stat-value { font-size: 32px; font-weight: bold; }
.stat-label { font-size: 14px; color: #666; }

:deep(.el-card) {
  width: 100%;
}

:deep(.el-table) {
  width: 100% !important;
}
</style>
