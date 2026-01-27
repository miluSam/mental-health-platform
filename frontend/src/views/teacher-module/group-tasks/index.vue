<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { request } from '@/service/request';

defineOptions({ name: 'TeacherGroupTasks' });

interface GroupTaskVO {
  id: number;
  taskName: string;
  scaleId: number;
  scaleName: string;
  targetType: string;
  targetTypeText: string;
  targetValue: string;
  startTime: string;
  deadline: string;
  status: string;
  statusText: string;
  targetCount: number;
  completedCount: number;
  completionRate: number;
  createdByName: string;
  createdTime: string;
}

interface ScaleOption {
  id: number;
  name: string;
}

const loading = ref(false);
const tasks = ref<GroupTaskVO[]>([]);
const scales = ref<ScaleOption[]>([]);

// 筛选
const filterStatus = ref('');

// 创建任务弹窗
const dialogVisible = ref(false);
const formData = ref({
  taskName: '',
  scaleId: null as number | null,
  targetType: 'ALL',
  targetValue: '',
  startTime: '',
  deadline: ''
});

const targetTypes = [
  { label: '全部学生', value: 'ALL' },
  { label: '按学院', value: 'COLLEGE' },
  { label: '按专业', value: 'MAJOR' },
  { label: '按年级', value: 'GRADE' },
  { label: '按班级', value: 'CLASS' }
];

const statusOptions = [
  { label: '全部', value: '' },
  { label: '已发布', value: 'PUBLISHED' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '已取消', value: 'CANCELLED' }
];

const needTargetValue = computed(() => formData.value.targetType !== 'ALL');

async function loadTasks() {
  loading.value = true;
  try {
    const { data, error } = await request<GroupTaskVO[]>({
      url: '/teacher/group-tasks',
      method: 'get',
      params: { status: filterStatus.value || undefined }
    });
    if (!error && data) {
      tasks.value = data;
    }
  } finally {
    loading.value = false;
  }
}

async function loadScales() {
  const { data, error } = await request<ScaleOption[]>({
    url: '/teacher/scales/options',
    method: 'get'
  });
  if (!error && data) {
    scales.value = data;
  }
}

function handleCreate() {
  formData.value = {
    taskName: '',
    scaleId: null,
    targetType: 'ALL',
    targetValue: '',
    startTime: '',
    deadline: ''
  };
  dialogVisible.value = true;
}

async function handleSave() {
  if (!formData.value.taskName) {
    ElMessage.warning('请输入任务名称');
    return;
  }
  if (!formData.value.scaleId) {
    ElMessage.warning('请选择测评量表');
    return;
  }
  if (!formData.value.deadline) {
    ElMessage.warning('请设置截止时间');
    return;
  }
  if (needTargetValue.value && !formData.value.targetValue) {
    ElMessage.warning('请输入目标值');
    return;
  }

  loading.value = true;
  try {
    const { error } = await request({
      url: '/teacher/group-tasks',
      method: 'post',
      data: formData.value
    });
    if (!error) {
      ElMessage.success('任务创建成功');
      dialogVisible.value = false;
      loadTasks();
    }
  } finally {
    loading.value = false;
  }
}

async function handleCancel(task: GroupTaskVO) {
  try {
    await ElMessageBox.confirm('确定要取消该任务吗？', '提示', { type: 'warning' });
    const { error } = await request({
      url: `/teacher/group-tasks/${task.id}/cancel`,
      method: 'post'
    });
    if (!error) {
      ElMessage.success('任务已取消');
      loadTasks();
    }
  } catch {}
}

function getStatusType(status: string) {
  switch (status) {
    case 'PUBLISHED': return 'primary';
    case 'COMPLETED': return 'success';
    case 'CANCELLED': return 'info';
    default: return 'info';
  }
}

function formatDateTime(dateStr: string) {
  if (!dateStr) return '-';
  return dateStr.replace('T', ' ').substring(0, 16);
}

onMounted(() => {
  loadTasks();
  loadScales();
});
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">团体测评任务</h2>
      <p class="page-desc">创建和管理团体测评任务，向指定学生群体发布测评</p>
    </div>

    <ElCard class="mt-4">
      <div class="flex justify-between items-center mb-4">
        <div class="flex gap-4">
          <ElSelect v-model="filterStatus" placeholder="任务状态" clearable @change="loadTasks" style="width: 140px">
            <ElOption v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" />
          </ElSelect>
        </div>
        <ElButton type="primary" @click="handleCreate">
          <i class="i-carbon-add mr-1" />创建任务
        </ElButton>
      </div>

      <ElTable :data="tasks" v-loading="loading" stripe>
        <ElTableColumn prop="taskName" label="任务名称" min-width="180" />
        <ElTableColumn prop="scaleName" label="测评量表" width="150" />
        <ElTableColumn label="目标范围" width="150">
          <template #default="{ row }">
            <span>{{ row.targetTypeText }}</span>
            <span v-if="row.targetValue">: {{ row.targetValue }}</span>
          </template>
        </ElTableColumn>
        <ElTableColumn label="截止时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.deadline) }}</template>
        </ElTableColumn>
        <ElTableColumn label="完成进度" width="180">
          <template #default="{ row }">
            <div class="flex items-center gap-2">
              <ElProgress 
                :percentage="Math.round(row.completionRate)" 
                :stroke-width="8"
                style="width: 100px"
              />
              <span class="text-sm text-gray-500">{{ row.completedCount }}/{{ row.targetCount }}</span>
            </div>
          </template>
        </ElTableColumn>
        <ElTableColumn label="状态" width="100">
          <template #default="{ row }">
            <ElTag :type="getStatusType(row.status)" size="small">{{ row.statusText }}</ElTag>
          </template>
        </ElTableColumn>
        <ElTableColumn label="创建时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.createdTime) }}</template>
        </ElTableColumn>
        <ElTableColumn label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <ElButton 
              v-if="row.status === 'PUBLISHED'" 
              type="danger" 
              link 
              @click="handleCancel(row)"
            >取消</ElButton>
            <span v-else class="text-gray-400">-</span>
          </template>
        </ElTableColumn>
      </ElTable>
    </ElCard>

    <!-- 创建任务弹窗 -->
    <ElDialog v-model="dialogVisible" title="创建团体测评任务" width="550px">
      <ElForm :model="formData" label-width="100px">
        <ElFormItem label="任务名称" required>
          <ElInput v-model="formData.taskName" placeholder="如：2024年春季心理普查" />
        </ElFormItem>
        <ElFormItem label="测评量表" required>
          <ElSelect v-model="formData.scaleId" placeholder="选择量表" style="width: 100%">
            <ElOption v-for="s in scales" :key="s.id" :label="s.name" :value="s.id" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="目标范围" required>
          <ElSelect v-model="formData.targetType" style="width: 100%">
            <ElOption v-for="t in targetTypes" :key="t.value" :label="t.label" :value="t.value" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem v-if="needTargetValue" label="目标值" required>
          <ElInput v-model="formData.targetValue" :placeholder="'请输入' + targetTypes.find(t => t.value === formData.targetType)?.label.replace('按', '')" />
        </ElFormItem>
        <ElFormItem label="开始时间">
          <ElDatePicker 
            v-model="formData.startTime" 
            type="datetime" 
            placeholder="默认立即开始"
            style="width: 100%"
          />
        </ElFormItem>
        <ElFormItem label="截止时间" required>
          <ElDatePicker 
            v-model="formData.deadline" 
            type="datetime" 
            placeholder="选择截止时间"
            style="width: 100%"
          />
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="dialogVisible = false">取消</ElButton>
        <ElButton type="primary" @click="handleSave" :loading="loading">创建</ElButton>
      </template>
    </ElDialog>
  </div>
</template>

<style scoped>
.page-container { padding: 20px; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 24px; font-weight: 600; margin-bottom: 8px; }
.page-desc { color: #666; font-size: 14px; }
</style>
