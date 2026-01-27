<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { fetchGroupTasks, fetchGroupTaskDetail, createGroupTask, publishGroupTask, cancelGroupTask, fetchGroupStats } from '@/service/api/teacher';
import { fetchScaleList } from '@/service/api/admin';

defineOptions({ name: 'GroupStats' });

const loading = ref(false);
const activeTab = ref('stats');

// 统计数据
const statsData = ref({
  totalStudents: 0,
  completedAssessments: 0,
  lowRisk: 0,
  mediumRisk: 0,
  highRisk: 0,
  completionRate: 0
});

// 团体任务
const groupTasks = ref<Api.Teacher.GroupTask[]>([]);
const taskDetailDialogVisible = ref(false);
const currentTask = ref<Api.Teacher.GroupTask | null>(null);

// 创建任务弹窗
const createTaskDialogVisible = ref(false);
const taskForm = ref({
  taskName: '',
  scaleId: undefined as number | undefined,
  targetType: 'ALL',
  targetCriteria: '',
  startTime: '',
  endTime: '',
  description: ''
});
const scales = ref<Api.Admin.ScaleVO[]>([]);

const targetTypes = [
  { label: '全部学生', value: 'ALL' },
  { label: '按年级', value: 'GRADE' },
  { label: '按专业', value: 'MAJOR' },
  { label: '按学院', value: 'COLLEGE' },
  { label: '按班级', value: 'CLASS' }
];

const taskStatusMap: Record<string, { label: string; type: any }> = {
  DRAFT: { label: '草稿', type: 'info' },
  PUBLISHED: { label: '已发布', type: 'success' },
  COMPLETED: { label: '已完成', type: 'primary' },
  CANCELLED: { label: '已取消', type: 'danger' }
};

async function loadGroupTasks() {
  loading.value = true;
  try {
    const { data, error } = await fetchGroupTasks();
    if (!error && data) {
      groupTasks.value = data;
    }
  } finally {
    loading.value = false;
  }
}

async function loadScales() {
  const { data, error } = await fetchScaleList({ page: 1, size: 100 });
  if (!error && data) {
    scales.value = data.records || [];
  }
}

function handleShowCreateDialog() {
  taskForm.value = {
    taskName: '',
    scaleId: undefined,
    targetType: 'ALL',
    targetCriteria: '',
    startTime: '',
    endTime: '',
    description: ''
  };
  createTaskDialogVisible.value = true;
}

async function handleCreateTask() {
  if (!taskForm.value.taskName || !taskForm.value.scaleId) {
    ElMessage.warning('请填写任务名称和选择量表');
    return;
  }
  loading.value = true;
  try {
    const { error } = await createGroupTask(taskForm.value as Api.Teacher.GroupTaskRequest);
    if (!error) {
      ElMessage.success('创建成功');
      createTaskDialogVisible.value = false;
      loadGroupTasks();
    }
  } finally {
    loading.value = false;
  }
}

async function handleViewTaskDetail(task: Api.Teacher.GroupTask) {
  loading.value = true;
  try {
    const { data, error } = await fetchGroupTaskDetail(task.id);
    if (!error && data) {
      currentTask.value = data;
      taskDetailDialogVisible.value = true;
    }
  } finally {
    loading.value = false;
  }
}

async function handlePublishTask(task: Api.Teacher.GroupTask) {
  try {
    await ElMessageBox.confirm('确定要发布该任务吗？发布后将向目标学生发送测评邀请。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    loading.value = true;
    const { error } = await publishGroupTask(task.id);
    if (!error) {
      ElMessage.success('发布成功');
      loadGroupTasks();
    }
  } catch {
    // 用户取消
  } finally {
    loading.value = false;
  }
}

async function handleCancelTask(task: Api.Teacher.GroupTask) {
  try {
    await ElMessageBox.confirm('确定要取消该任务吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    loading.value = true;
    const { error } = await cancelGroupTask(task.id);
    if (!error) {
      ElMessage.success('已取消');
      loadGroupTasks();
    }
  } catch {
    // 用户取消
  } finally {
    loading.value = false;
  }
}

function getTaskStatusInfo(status: string) {
  return taskStatusMap[status?.toUpperCase()] || taskStatusMap.DRAFT;
}

function formatDateTime(dateStr: string) {
  if (!dateStr) return '-';
  return dateStr.replace('T', ' ').substring(0, 16);
}

function handleExportReport() {
  ElMessage.success('导出统计报表');
}

async function loadStats() {
  try {
    const { data, error } = await fetchGroupStats();
    if (!error && data) {
      statsData.value = {
        totalStudents: data.totalParticipants || 0,
        completedAssessments: data.completedCount || 0,
        lowRisk: data.riskDistribution?.LOW || 0,
        mediumRisk: data.riskDistribution?.MEDIUM || 0,
        highRisk: data.riskDistribution?.HIGH || 0,
        completionRate: data.completionRate || 0
      };
    }
  } catch (e) {
    console.error('加载统计数据失败', e);
  }
}

onMounted(() => {
  loadGroupTasks();
  loadScales();
  loadStats();
});
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">群体数据统计</h2>
      <p class="page-desc">查看学生群体的心理健康数据统计，管理团体测评任务</p>
    </div>
    
    <ElCard class="mt-4">
      <ElTabs v-model="activeTab">
        <ElTabPane label="数据统计" name="stats">
          <!-- 统计卡片 -->
          <div class="mt-4">
            <ElRow :gutter="20">
              <ElCol :span="6">
                <ElCard class="stat-card">
                  <div class="stat-icon total"><i class="i-carbon-user-multiple" /></div>
                  <div class="stat-content">
                    <div class="stat-value">{{ statsData.totalStudents }}</div>
                    <div class="stat-label">总学生数</div>
                  </div>
                </ElCard>
              </ElCol>
              <ElCol :span="6">
                <ElCard class="stat-card">
                  <div class="stat-icon completed"><i class="i-carbon-checkmark-filled" /></div>
                  <div class="stat-content">
                    <div class="stat-value">{{ statsData.completedAssessments }}</div>
                    <div class="stat-label">完成测评</div>
                  </div>
                </ElCard>
              </ElCol>
              <ElCol :span="6">
                <ElCard class="stat-card">
                  <div class="stat-icon low"><i class="i-carbon-face-satisfied" /></div>
                  <div class="stat-content">
                    <div class="stat-value text-green-500">{{ statsData.lowRisk }}</div>
                    <div class="stat-label">低风险学生</div>
                  </div>
                </ElCard>
              </ElCol>
              <ElCol :span="6">
                <ElCard class="stat-card">
                  <div class="stat-icon high"><i class="i-carbon-warning-alt" /></div>
                  <div class="stat-content">
                    <div class="stat-value text-red-500">{{ statsData.highRisk }}</div>
                    <div class="stat-label">高风险学生</div>
                  </div>
                </ElCard>
              </ElCol>
            </ElRow>
          </div>
          
          <div class="mt-4 text-center py-8">
            <i class="i-carbon-chart-bar text-6xl text-gray-300" />
            <p class="text-gray-400 mt-4">数据统计图表开发中...</p>
            <ElButton type="primary" class="mt-4" @click="handleExportReport">
              <i class="i-carbon-download mr-1" />导出报表
            </ElButton>
          </div>
        </ElTabPane>
        
        <ElTabPane label="团体测评任务" name="tasks">
          <div class="flex justify-end mb-4">
            <ElButton type="primary" @click="handleShowCreateDialog">
              <i class="i-carbon-add mr-1" />创建任务
            </ElButton>
          </div>
          
          <ElTable :data="groupTasks" v-loading="loading" stripe>
            <ElTableColumn prop="taskName" label="任务名称" min-width="150" />
            <ElTableColumn prop="scaleName" label="测评量表" width="150" />
            <ElTableColumn prop="targetTypeText" label="目标范围" width="100" />
            <ElTableColumn label="时间范围" width="200">
              <template #default="{ row }">
                <div class="text-sm">
                  <div>{{ formatDateTime(row.startTime) }}</div>
                  <div class="text-gray-500">至 {{ formatDateTime(row.endTime) }}</div>
                </div>
              </template>
            </ElTableColumn>
            <ElTableColumn label="完成进度" width="150">
              <template #default="{ row }">
                <div class="flex items-center gap-2">
                  <ElProgress :percentage="row.completionRate || 0" :stroke-width="8" style="width: 80px" />
                  <span class="text-sm">{{ row.completedCount }}/{{ row.totalTarget }}</span>
                </div>
              </template>
            </ElTableColumn>
            <ElTableColumn label="状态" width="100">
              <template #default="{ row }">
                <ElTag :type="getTaskStatusInfo(row.status).type">
                  {{ row.statusText || getTaskStatusInfo(row.status).label }}
                </ElTag>
              </template>
            </ElTableColumn>
            <ElTableColumn label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <ElSpace>
                  <ElButton type="primary" link @click="handleViewTaskDetail(row)">详情</ElButton>
                  <ElButton v-if="row.status === 'DRAFT'" type="success" link @click="handlePublishTask(row)">发布</ElButton>
                  <ElButton v-if="row.status !== 'CANCELLED' && row.status !== 'COMPLETED'" type="danger" link @click="handleCancelTask(row)">取消</ElButton>
                </ElSpace>
              </template>
            </ElTableColumn>
          </ElTable>
        </ElTabPane>
      </ElTabs>
    </ElCard>

    <!-- 创建任务弹窗 -->
    <ElDialog v-model="createTaskDialogVisible" title="创建团体测评任务" width="600px">
      <ElForm :model="taskForm" label-width="100px">
        <ElFormItem label="任务名称" required>
          <ElInput v-model="taskForm.taskName" placeholder="请输入任务名称" />
        </ElFormItem>
        <ElFormItem label="测评量表" required>
          <ElSelect v-model="taskForm.scaleId" placeholder="请选择量表" style="width: 100%">
            <ElOption v-for="scale in scales" :key="scale.id" :label="scale.name" :value="scale.id" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="目标范围">
          <ElSelect v-model="taskForm.targetType" style="width: 150px">
            <ElOption v-for="type in targetTypes" :key="type.value" :label="type.label" :value="type.value" />
          </ElSelect>
          <ElInput v-if="taskForm.targetType !== 'ALL'" v-model="taskForm.targetCriteria" placeholder="请输入具体条件" style="width: 200px; margin-left: 10px" />
        </ElFormItem>
        <ElFormItem label="开始时间">
          <ElDatePicker v-model="taskForm.startTime" type="datetime" placeholder="选择开始时间" />
        </ElFormItem>
        <ElFormItem label="结束时间">
          <ElDatePicker v-model="taskForm.endTime" type="datetime" placeholder="选择结束时间" />
        </ElFormItem>
        <ElFormItem label="任务描述">
          <ElInput v-model="taskForm.description" type="textarea" :rows="3" placeholder="请输入任务描述" />
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="createTaskDialogVisible = false">取消</ElButton>
        <ElButton type="primary" @click="handleCreateTask" :loading="loading">创建</ElButton>
      </template>
    </ElDialog>
    
    <!-- 任务详情弹窗 -->
    <ElDialog v-model="taskDetailDialogVisible" :title="currentTask?.taskName + ' - 任务详情'" width="800px">
      <div v-if="currentTask" class="task-detail">
        <div class="detail-section">
          <h4>基本信息</h4>
          <div class="info-grid">
            <div class="info-item"><span class="label">任务名称：</span>{{ currentTask.taskName }}</div>
            <div class="info-item"><span class="label">测评量表：</span>{{ currentTask.scaleName }}</div>
            <div class="info-item"><span class="label">目标范围：</span>{{ currentTask.targetTypeText }} {{ currentTask.targetCriteria }}</div>
            <div class="info-item"><span class="label">状态：</span><ElTag :type="getTaskStatusInfo(currentTask.status).type" size="small">{{ currentTask.statusText }}</ElTag></div>
            <div class="info-item"><span class="label">开始时间：</span>{{ formatDateTime(currentTask.startTime) }}</div>
            <div class="info-item"><span class="label">结束时间：</span>{{ formatDateTime(currentTask.endTime) }}</div>
            <div class="info-item"><span class="label">创建人：</span>{{ currentTask.createdByName }}</div>
            <div class="info-item"><span class="label">创建时间：</span>{{ formatDateTime(currentTask.createdTime) }}</div>
          </div>
        </div>
        
        <div class="detail-section">
          <h4>完成进度</h4>
          <div class="progress-info">
            <ElProgress :percentage="currentTask.completionRate || 0" :stroke-width="20" />
            <div class="progress-text">{{ currentTask.completedCount }} / {{ currentTask.totalTarget }} 人已完成</div>
          </div>
        </div>
        
        <div v-if="currentTask.participants?.length" class="detail-section">
          <h4>参与者列表</h4>
          <ElTable :data="currentTask.participants" max-height="300">
            <ElTableColumn prop="studentNo" label="学号" width="120" />
            <ElTableColumn prop="name" label="姓名" width="100" />
            <ElTableColumn prop="className" label="班级" width="150" />
            <ElTableColumn label="状态" width="100">
              <template #default="{ row }">
                <ElTag :type="row.status === 'COMPLETED' ? 'success' : 'info'" size="small">
                  {{ row.statusText }}
                </ElTag>
              </template>
            </ElTableColumn>
            <ElTableColumn label="完成时间" width="160">
              <template #default="{ row }">{{ formatDateTime(row.completedTime) }}</template>
            </ElTableColumn>
          </ElTable>
        </div>
      </div>
    </ElDialog>
  </div>
</template>

<style scoped>
.page-container { padding: 20px; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 24px; font-weight: 600; margin-bottom: 8px; }
.page-desc { color: #666; font-size: 14px; }
.stat-card { display: flex; align-items: center; gap: 16px; padding: 20px; }
.stat-icon { width: 60px; height: 60px; border-radius: 12px; display: flex; align-items: center; justify-content: center; font-size: 28px; color: white; }
.stat-icon.total { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.stat-icon.completed { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.stat-icon.low { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
.stat-icon.high { background: linear-gradient(135deg, #fa709a 0%, #fee140 100%); }
.stat-content { flex: 1; }
.stat-value { font-size: 32px; font-weight: bold; margin-bottom: 4px; }
.stat-label { font-size: 14px; color: #666; }
.task-detail { }
.detail-section { margin-bottom: 24px; }
.detail-section h4 { font-size: 16px; font-weight: 600; margin-bottom: 12px; padding-bottom: 8px; border-bottom: 1px solid #eee; }
.info-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 12px; }
.info-item { font-size: 14px; }
.info-item .label { color: #666; }
.progress-info { text-align: center; padding: 20px; }
.progress-text { margin-top: 12px; font-size: 16px; color: #666; }
</style>
