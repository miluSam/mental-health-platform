<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { fetchFocusStudents, fetchFocusStudentDetail, removeFocusStudent, addFollowUpRecord, updateInterventionStatus } from '@/service/api/teacher';

defineOptions({ name: 'FocusStudents' });

const loading = ref(false);
const activeTab = ref('all');
const focusStudents = ref<Api.Teacher.FocusStudent[]>([]);

// 详情弹窗
const detailDialogVisible = ref(false);
const currentStudent = ref<Api.Teacher.FocusStudent | null>(null);

// 跟进记录弹窗
const followUpDialogVisible = ref(false);
const followUpForm = ref({
  focusStudentId: 0,
  content: '',
  interventionStatus: ''
});

const statusMap: Record<string, { label: string; type: any; icon: string }> = {
  NONE: { label: '待干预', type: 'info', icon: 'i-carbon-time' },
  PLANNED: { label: '已计划', type: 'primary', icon: 'i-carbon-calendar' },
  IN_PROGRESS: { label: '进行中', type: 'warning', icon: 'i-carbon-view' },
  COMPLETED: { label: '已完成', type: 'success', icon: 'i-carbon-checkmark' }
};

const riskLevelMap: Record<string, { label: string; type: any }> = {
  LOW: { label: '低风险', type: 'success' },
  MEDIUM: { label: '中风险', type: 'warning' },
  HIGH: { label: '高风险', type: 'danger' }
};

const interventionStatuses = [
  { label: '待干预', value: 'NONE' },
  { label: '已计划', value: 'PLANNED' },
  { label: '进行中', value: 'IN_PROGRESS' },
  { label: '已完成', value: 'COMPLETED' }
];

const filteredStudents = computed(() => {
  if (activeTab.value === 'all') return focusStudents.value;
  return focusStudents.value.filter(item => item.interventionStatus === activeTab.value.toUpperCase());
});

async function loadFocusStudents() {
  loading.value = true;
  try {
    const { data, error } = await fetchFocusStudents();
    if (!error && data) {
      focusStudents.value = data;
    }
  } finally {
    loading.value = false;
  }
}

async function handleViewDetail(student: Api.Teacher.FocusStudent) {
  loading.value = true;
  try {
    const { data, error } = await fetchFocusStudentDetail(student.focusId);
    if (!error && data) {
      currentStudent.value = data;
      detailDialogVisible.value = true;
    }
  } finally {
    loading.value = false;
  }
}

function handleShowFollowUpDialog(student: Api.Teacher.FocusStudent) {
  followUpForm.value = {
    focusStudentId: student.focusId,
    content: '',
    interventionStatus: student.interventionStatus || ''
  };
  followUpDialogVisible.value = true;
}

async function handleAddFollowUp() {
  if (!followUpForm.value.content) {
    ElMessage.warning('请填写跟进内容');
    return;
  }
  loading.value = true;
  try {
    const { error } = await addFollowUpRecord(followUpForm.value);
    if (!error) {
      ElMessage.success('添加跟进记录成功');
      followUpDialogVisible.value = false;
      loadFocusStudents();
    }
  } finally {
    loading.value = false;
  }
}

async function handleRemoveFocus(student: Api.Teacher.FocusStudent) {
  try {
    await ElMessageBox.confirm('确定要取消对该学生的重点关注吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    loading.value = true;
    const { error } = await removeFocusStudent(student.focusId);
    if (!error) {
      ElMessage.success('已取消重点关注');
      loadFocusStudents();
    }
  } catch {
    // 用户取消
  } finally {
    loading.value = false;
  }
}

function handleExport() {
  if (focusStudents.value.length === 0) {
    ElMessage.warning('暂无数据可导出');
    return;
  }
  
  // 构建CSV数据
  const headers = ['学号', '姓名', '年级', '班级', '联系电话', '风险等级', '干预状态', '关注原因', '关注日期', '跟进次数', '最近跟进时间'];
  const rows = focusStudents.value.map(student => [
    student.studentNo || '',
    student.name || '',
    student.grade || '',
    student.className || '',
    student.phone || '',
    student.riskLevelText || getRiskInfo(student.riskLevel).label,
    student.interventionStatusText || getStatusInfo(student.interventionStatus).label,
    student.focusReason || '',
    formatDateTime(student.focusDate),
    student.followUpCount || 0,
    formatDateTime(student.lastFollowUpTime)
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
  link.setAttribute('download', `重点关注学生_${new Date().toISOString().slice(0, 10)}.csv`);
  link.style.visibility = 'hidden';
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
  
  ElMessage.success('导出成功');
}

function getStatusInfo(status: string) {
  return statusMap[status?.toUpperCase()] || statusMap.NONE;
}

function getRiskInfo(level: string) {
  return riskLevelMap[level?.toUpperCase()] || { label: '-', type: 'info' };
}

function formatDateTime(dateStr: string) {
  if (!dateStr) return '-';
  return dateStr.replace('T', ' ').substring(0, 16);
}

onMounted(() => {
  loadFocusStudents();
});
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">重点关注学生</h2>
      <p class="page-desc">管理需要重点关注的学生，记录跟进情况</p>
    </div>
    
    <ElCard class="mt-4" v-loading="loading">
      <template #header>
        <div class="flex justify-between items-center">
          <ElTabs v-model="activeTab" class="flex-1">
            <ElTabPane label="全部" name="all" />
            <ElTabPane label="待干预" name="none" />
            <ElTabPane label="进行中" name="in_progress" />
            <ElTabPane label="已完成" name="completed" />
          </ElTabs>
          <ElButton type="success" @click="handleExport">
            <i class="i-carbon-download mr-1" />导出数据
          </ElButton>
        </div>
      </template>
      
      <div v-if="filteredStudents.length > 0" class="students-grid">
        <ElCard v-for="student in filteredStudents" :key="student.focusId" class="student-card" shadow="hover">
          <div class="student-header">
            <div class="flex items-start justify-between">
              <div class="student-info">
                <div class="flex items-center gap-3">
                  <ElAvatar :size="50">{{ student.name?.charAt(0) }}</ElAvatar>
                  <div>
                    <div class="student-name">{{ student.name }}</div>
                    <div class="student-meta">{{ student.studentNo }} · {{ student.grade }} {{ student.className }}</div>
                  </div>
                </div>
              </div>
              <div class="flex flex-col items-end gap-2">
                <ElTag :type="getStatusInfo(student.interventionStatus).type">
                  <i :class="getStatusInfo(student.interventionStatus).icon" />
                  {{ student.interventionStatusText || getStatusInfo(student.interventionStatus).label }}
                </ElTag>
                <ElTag :type="getRiskInfo(student.riskLevel).type">
                  {{ student.riskLevelText || getRiskInfo(student.riskLevel).label }}
                </ElTag>
              </div>
            </div>
          </div>
          
          <div class="student-content">
            <div class="focus-reason">
              <div class="reason-label"><i class="i-carbon-warning-alt" />关注原因</div>
              <div class="reason-text">{{ student.focusReason }}</div>
            </div>
            
            <div class="info-grid">
              <div class="info-item">
                <div class="info-label">关注日期</div>
                <div class="info-value">{{ formatDateTime(student.focusDate) }}</div>
              </div>
              <div class="info-item">
                <div class="info-label">最近测评</div>
                <div class="info-value">{{ student.latestScaleName || '-' }}</div>
              </div>
              <div class="info-item">
                <div class="info-label">测评分数</div>
                <div class="info-value">{{ student.latestScore || '-' }}</div>
              </div>
              <div class="info-item">
                <div class="info-label">跟进次数</div>
                <div class="info-value">{{ student.followUpCount || 0 }} 次</div>
              </div>
              <div class="info-item">
                <div class="info-label">最近跟进</div>
                <div class="info-value">{{ formatDateTime(student.lastFollowUpTime) }}</div>
              </div>
              <div class="info-item">
                <div class="info-label">联系电话</div>
                <div class="info-value">{{ student.phone }}</div>
              </div>
            </div>
          </div>
          
          <div class="student-actions">
            <ElButton type="primary" size="small" @click="handleViewDetail(student)">
              <i class="i-carbon-view mr-1" />查看详情
            </ElButton>
            <ElButton type="success" size="small" @click="handleShowFollowUpDialog(student)">
              <i class="i-carbon-add mr-1" />添加跟进
            </ElButton>
            <ElButton type="danger" size="small" @click="handleRemoveFocus(student)">
              <i class="i-carbon-close mr-1" />取消关注
            </ElButton>
          </div>
        </ElCard>
      </div>
      
      <div v-else class="py-8"><ElEmpty description="暂无重点关注学生" /></div>
    </ElCard>

    <!-- 详情弹窗 -->
    <ElDialog v-model="detailDialogVisible" :title="currentStudent?.name + ' - 关注详情'" width="700px">
      <div v-if="currentStudent" class="focus-detail">
        <div class="detail-section">
          <h4>学生信息</h4>
          <div class="info-grid">
            <div class="info-item"><span class="label">学号：</span>{{ currentStudent.studentNo }}</div>
            <div class="info-item"><span class="label">姓名：</span>{{ currentStudent.name }}</div>
            <div class="info-item"><span class="label">班级：</span>{{ currentStudent.grade }} {{ currentStudent.className }}</div>
            <div class="info-item"><span class="label">电话：</span>{{ currentStudent.phone }}</div>
          </div>
        </div>
        
        <div class="detail-section">
          <h4>关注信息</h4>
          <div class="focus-info">
            <div class="focus-reason-box">
              <div class="reason-title">关注原因</div>
              <div class="reason-content">{{ currentStudent.focusReason }}</div>
            </div>
            <div class="focus-meta">
              <span>关注日期：{{ formatDateTime(currentStudent.focusDate) }}</span>
              <span>风险等级：<ElTag :type="getRiskInfo(currentStudent.riskLevel).type" size="small">{{ currentStudent.riskLevelText }}</ElTag></span>
              <span>干预状态：<ElTag :type="getStatusInfo(currentStudent.interventionStatus).type" size="small">{{ currentStudent.interventionStatusText }}</ElTag></span>
            </div>
          </div>
        </div>
        
        <div class="detail-section">
          <h4>跟进记录（{{ currentStudent.followUpRecords?.length || 0 }}条）</h4>
          <div v-if="currentStudent.followUpRecords?.length" class="follow-up-list">
            <div v-for="record in currentStudent.followUpRecords" :key="record.id" class="follow-up-item">
              <div class="follow-up-header">
                <span class="follow-up-time">{{ formatDateTime(record.recordTime) }}</span>
                <span class="follow-up-by">{{ record.recordBy }}</span>
              </div>
              <div class="follow-up-content">{{ record.content }}</div>
            </div>
          </div>
          <div v-else class="text-gray-400 text-center py-4">暂无跟进记录</div>
        </div>
      </div>
    </ElDialog>
    
    <!-- 跟进记录弹窗 -->
    <ElDialog v-model="followUpDialogVisible" title="添加跟进记录" width="500px">
      <ElForm :model="followUpForm" label-width="100px">
        <ElFormItem label="跟进内容" required>
          <ElInput v-model="followUpForm.content" type="textarea" :rows="4" placeholder="请输入跟进内容" />
        </ElFormItem>
        <ElFormItem label="干预状态">
          <ElSelect v-model="followUpForm.interventionStatus" placeholder="更新干预状态">
            <ElOption v-for="status in interventionStatuses" :key="status.value" :label="status.label" :value="status.value" />
          </ElSelect>
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="followUpDialogVisible = false">取消</ElButton>
        <ElButton type="primary" @click="handleAddFollowUp" :loading="loading">确定</ElButton>
      </template>
    </ElDialog>
  </div>
</template>

<style scoped>
.page-container { padding: 20px; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 24px; font-weight: 600; margin-bottom: 8px; }
.page-desc { color: #666; font-size: 14px; }
.students-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(450px, 1fr)); gap: 20px; }
.student-card { transition: all 0.3s; }
.student-header { margin-bottom: 16px; padding-bottom: 16px; border-bottom: 1px solid #eee; }
.student-info { flex: 1; }
.student-name { font-size: 18px; font-weight: 600; margin-bottom: 4px; }
.student-meta { font-size: 13px; color: #666; }
.student-content { margin-bottom: 16px; }
.focus-reason { margin-bottom: 16px; padding: 12px; background: #fff3e0; border-left: 3px solid #ff9800; border-radius: 4px; }
.reason-label { display: flex; align-items: center; gap: 6px; font-size: 13px; font-weight: 600; color: #e65100; margin-bottom: 6px; }
.reason-text { font-size: 14px; color: #666; line-height: 1.6; }
.info-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 12px; }
.info-item { padding: 8px; background: #f5f7fa; border-radius: 4px; }
.info-label { font-size: 12px; color: #999; margin-bottom: 4px; }
.info-value { font-size: 14px; color: #333; font-weight: 500; }
.student-actions { display: flex; gap: 8px; padding-top: 16px; border-top: 1px solid #eee; }
.focus-detail { }
.detail-section { margin-bottom: 24px; }
.detail-section h4 { font-size: 16px; font-weight: 600; margin-bottom: 12px; padding-bottom: 8px; border-bottom: 1px solid #eee; }
.detail-section .info-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 12px; }
.detail-section .info-item { font-size: 14px; }
.detail-section .info-item .label { color: #666; }
.focus-info { }
.focus-reason-box { padding: 12px; background: #fff3e0; border-radius: 8px; margin-bottom: 12px; }
.reason-title { font-weight: 600; color: #e65100; margin-bottom: 8px; }
.reason-content { color: #666; line-height: 1.6; }
.focus-meta { display: flex; gap: 20px; font-size: 14px; color: #666; }
.follow-up-list { max-height: 300px; overflow-y: auto; }
.follow-up-item { padding: 12px; background: #f5f7fa; border-radius: 8px; margin-bottom: 12px; }
.follow-up-header { display: flex; justify-content: space-between; margin-bottom: 8px; font-size: 12px; color: #999; }
.follow-up-content { font-size: 14px; color: #333; line-height: 1.6; }
</style>
