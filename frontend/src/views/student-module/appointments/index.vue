<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { fetchCounselors, createAppointment, cancelStudentAppointment, fetchStudentAppointments, fetchStudentAppointmentDetail, submitRating } from '@/service/api/consultation';

defineOptions({ name: 'MyAppointments' });

const loading = ref(false);
const activeTab = ref('all');
const appointments = ref<Api.Consultation.ConsultationDetail[]>([]);
const counselors = ref<Api.Consultation.Counselor[]>([]);

// 新建预约弹窗
const dialogVisible = ref(false);
const appointmentForm = ref({
  teacherId: undefined as number | undefined,
  appointmentTime: '',
  consultationType: 'OFFLINE',
  description: ''
});

// 详情弹窗
const detailDialogVisible = ref(false);
const currentAppointment = ref<Api.Consultation.ConsultationDetail | null>(null);

// 评价弹窗
const ratingDialogVisible = ref(false);
const ratingForm = ref({
  consultationId: 0,
  rating: 5
});

const statusMap: Record<string, { label: string; type: any }> = {
  PENDING: { label: '待确认', type: 'warning' },
  CONFIRMED: { label: '已确认', type: 'success' },
  COMPLETED: { label: '已完成', type: 'info' },
  CANCELLED: { label: '已取消', type: 'danger' }
};

const consultationTypes = [
  { label: '线下咨询', value: 'OFFLINE' },
  { label: '线上咨询', value: 'ONLINE' }
];

const filteredAppointments = computed(() => {
  if (activeTab.value === 'all') return appointments.value;
  return appointments.value.filter(item => item.status === activeTab.value.toUpperCase());
});

async function loadAppointments() {
  loading.value = true;
  try {
    const { data, error } = await fetchStudentAppointments();
    if (!error && data) {
      appointments.value = data;
    }
  } finally {
    loading.value = false;
  }
}

async function loadCounselors() {
  const { data, error } = await fetchCounselors();
  if (!error && data) {
    counselors.value = data;
  }
}

function handleNewAppointment() {
  appointmentForm.value = {
    teacherId: undefined,
    appointmentTime: '',
    consultationType: 'OFFLINE',
    description: ''
  };
  dialogVisible.value = true;
}

async function handleSubmit() {
  if (!appointmentForm.value.teacherId || !appointmentForm.value.appointmentTime || !appointmentForm.value.description) {
    ElMessage.warning('请填写完整信息');
    return;
  }
  loading.value = true;
  try {
    const { error } = await createAppointment({
      teacherId: appointmentForm.value.teacherId,
      appointmentTime: appointmentForm.value.appointmentTime,
      consultationType: appointmentForm.value.consultationType,
      description: appointmentForm.value.description
    });
    if (!error) {
      ElMessage.success('预约申请已提交，等待老师确认');
      dialogVisible.value = false;
      loadAppointments();
    }
  } finally {
    loading.value = false;
  }
}

async function handleCancel(item: Api.Consultation.ConsultationDetail) {
  try {
    await ElMessageBox.confirm('确定要取消这个预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    loading.value = true;
    const { error } = await cancelStudentAppointment(item.id);
    if (!error) {
      ElMessage.success('预约已取消');
      loadAppointments();
    }
  } catch {
    // 用户取消
  } finally {
    loading.value = false;
  }
}

async function handleViewDetail(item: Api.Consultation.ConsultationDetail) {
  loading.value = true;
  try {
    const { data, error } = await fetchStudentAppointmentDetail(item.id);
    if (!error && data) {
      currentAppointment.value = data;
      detailDialogVisible.value = true;
    }
  } finally {
    loading.value = false;
  }
}

function handleShowRatingDialog(item: Api.Consultation.ConsultationDetail) {
  ratingForm.value = {
    consultationId: item.id,
    rating: item.satisfactionRating || 5
  };
  ratingDialogVisible.value = true;
}

async function handleSubmitRating() {
  loading.value = true;
  try {
    const { error } = await submitRating(ratingForm.value.consultationId, ratingForm.value.rating);
    if (!error) {
      ElMessage.success('评价成功');
      ratingDialogVisible.value = false;
      loadAppointments();
    }
  } finally {
    loading.value = false;
  }
}

function getStatusInfo(status: string) {
  return statusMap[status?.toUpperCase()] || statusMap.PENDING;
}

function formatDateTime(dateStr: string) {
  if (!dateStr) return '-';
  return dateStr.replace('T', ' ').substring(0, 16);
}

onMounted(() => {
  loadAppointments();
  loadCounselors();
});
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">咨询预约管理</h2>
      <p class="page-desc">管理您的心理咨询预约，查看咨询记录和反馈</p>
    </div>
    
    <ElCard class="mt-4" v-loading="loading">
      <template #header>
        <div class="flex justify-between items-center">
          <ElTabs v-model="activeTab" class="flex-1">
            <ElTabPane label="全部预约" name="all" />
            <ElTabPane label="待确认" name="pending" />
            <ElTabPane label="已确认" name="confirmed" />
            <ElTabPane label="已完成" name="completed" />
          </ElTabs>
          <ElButton type="primary" @click="handleNewAppointment">
            <i class="i-carbon-add mr-1" />新建预约
          </ElButton>
        </div>
      </template>
      
      <div v-if="filteredAppointments.length > 0" class="appointments-list">
        <ElCard v-for="item in filteredAppointments" :key="item.id" class="appointment-card" shadow="hover">
          <div class="appointment-header">
            <div class="flex items-start justify-between">
              <div class="counselor-info">
                <div class="flex items-center gap-2">
                  <ElAvatar :size="40"><i class="i-carbon-user-avatar text-2xl" /></ElAvatar>
                  <div>
                    <div class="counselor-name">{{ item.teacherName }}</div>
                    <div class="counselor-title">{{ item.teacherTitle }}</div>
                  </div>
                </div>
              </div>
              <ElTag :type="getStatusInfo(item.status).type">{{ item.statusText }}</ElTag>
            </div>
          </div>
          
          <div class="appointment-content">
            <div class="info-row"><i class="i-carbon-calendar" /><span>{{ formatDateTime(item.appointmentTime) }}</span></div>
            <div class="info-row"><i class="i-carbon-tag" /><span>{{ item.consultationTypeText }}</span></div>
            <div class="info-row"><i class="i-carbon-document" /><span>{{ item.studentDescription }}</span></div>
            
            <div v-if="item.consultationRecord" class="feedback-box">
              <div class="feedback-label">咨询记录</div>
              <div class="feedback-text">{{ item.consultationRecord }}</div>
            </div>
            
            <div v-if="item.satisfactionRating" class="rating-display">
              <span>我的评价：</span>
              <ElRate v-model="item.satisfactionRating" disabled />
            </div>
          </div>
          
          <div class="appointment-actions">
            <ElButton size="small" @click="handleViewDetail(item)">查看详情</ElButton>
            <ElButton v-if="item.status === 'COMPLETED' && !item.satisfactionRating" size="small" type="success" @click="handleShowRatingDialog(item)">评价</ElButton>
            <ElButton v-if="item.status === 'PENDING' || item.status === 'CONFIRMED'" size="small" type="danger" @click="handleCancel(item)">取消预约</ElButton>
          </div>
        </ElCard>
      </div>
      
      <div v-else class="py-8">
        <ElEmpty description="暂无预约记录">
          <ElButton type="primary" @click="handleNewAppointment">立即预约</ElButton>
        </ElEmpty>
      </div>
    </ElCard>

    <!-- 新建预约对话框 -->
    <ElDialog v-model="dialogVisible" title="新建咨询预约" width="600px">
      <ElForm :model="appointmentForm" label-width="100px">
        <ElFormItem label="咨询师" required>
          <ElSelect v-model="appointmentForm.teacherId" placeholder="请选择咨询师" class="w-full">
            <ElOption v-for="counselor in counselors" :key="counselor.id" :label="`${counselor.name} - ${counselor.title || ''}`" :value="counselor.id" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="预约时间" required>
          <ElDatePicker v-model="appointmentForm.appointmentTime" type="datetime" placeholder="选择日期时间" class="w-full" value-format="YYYY-MM-DDTHH:mm:ss" />
        </ElFormItem>
        <ElFormItem label="咨询方式" required>
          <ElSelect v-model="appointmentForm.consultationType" class="w-full">
            <ElOption v-for="type in consultationTypes" :key="type.value" :label="type.label" :value="type.value" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="问题描述" required>
          <ElInput v-model="appointmentForm.description" type="textarea" :rows="4" placeholder="请简要描述您的问题或困扰" />
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="dialogVisible = false">取消</ElButton>
        <ElButton type="primary" @click="handleSubmit" :loading="loading">提交预约</ElButton>
      </template>
    </ElDialog>
    
    <!-- 详情弹窗 -->
    <ElDialog v-model="detailDialogVisible" title="预约详情" width="600px">
      <div v-if="currentAppointment" class="detail-content">
        <div class="detail-section">
          <h4>咨询师信息</h4>
          <div class="info-grid">
            <div class="info-item"><span class="label">姓名：</span>{{ currentAppointment.teacherName }}</div>
            <div class="info-item"><span class="label">职称：</span>{{ currentAppointment.teacherTitle }}</div>
            <div class="info-item"><span class="label">部门：</span>{{ currentAppointment.teacherDepartment }}</div>
            <div class="info-item"><span class="label">专长：</span>{{ currentAppointment.teacherSpecialization }}</div>
          </div>
        </div>
        
        <div class="detail-section">
          <h4>预约信息</h4>
          <div class="info-grid">
            <div class="info-item"><span class="label">预约时间：</span>{{ formatDateTime(currentAppointment.appointmentTime) }}</div>
            <div class="info-item"><span class="label">咨询方式：</span>{{ currentAppointment.consultationTypeText }}</div>
            <div class="info-item"><span class="label">状态：</span><ElTag :type="getStatusInfo(currentAppointment.status).type" size="small">{{ currentAppointment.statusText }}</ElTag></div>
          </div>
          <div class="mt-3">
            <div class="label mb-1">问题描述：</div>
            <div class="text-gray-600">{{ currentAppointment.studentDescription }}</div>
          </div>
        </div>
        
        <div v-if="currentAppointment.consultationRecord" class="detail-section">
          <h4>咨询记录</h4>
          <div class="text-gray-600">{{ currentAppointment.consultationRecord }}</div>
        </div>
        
        <div v-if="currentAppointment.interventionPlan" class="detail-section">
          <h4>干预方案</h4>
          <div class="text-gray-600">{{ currentAppointment.interventionPlan }}</div>
        </div>
      </div>
    </ElDialog>
    
    <!-- 评价弹窗 -->
    <ElDialog v-model="ratingDialogVisible" title="咨询评价" width="400px">
      <div class="text-center py-4">
        <p class="mb-4">请对本次咨询进行评价</p>
        <ElRate v-model="ratingForm.rating" :max="5" show-text :texts="['很差', '较差', '一般', '满意', '非常满意']" />
      </div>
      <template #footer>
        <ElButton @click="ratingDialogVisible = false">取消</ElButton>
        <ElButton type="primary" @click="handleSubmitRating" :loading="loading">提交评价</ElButton>
      </template>
    </ElDialog>
  </div>
</template>

<style scoped>
.page-container { padding: 20px; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 24px; font-weight: 600; margin-bottom: 8px; }
.page-desc { color: #666; font-size: 14px; }
.appointments-list { display: flex; flex-direction: column; gap: 16px; }
.appointment-card { transition: all 0.3s; }
.appointment-header { margin-bottom: 16px; padding-bottom: 16px; border-bottom: 1px solid #eee; }
.counselor-info { flex: 1; }
.counselor-name { font-size: 16px; font-weight: 600; margin-bottom: 4px; }
.counselor-title { font-size: 13px; color: #666; }
.appointment-content { margin-bottom: 16px; }
.info-row { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; font-size: 14px; color: #333; }
.info-row i { color: #409eff; font-size: 16px; }
.feedback-box { margin-top: 16px; padding: 12px; background: #f0f9ff; border-left: 3px solid #409eff; border-radius: 4px; }
.feedback-label { font-size: 13px; font-weight: 600; color: #409eff; margin-bottom: 6px; }
.feedback-text { font-size: 14px; color: #666; line-height: 1.6; }
.rating-display { margin-top: 12px; display: flex; align-items: center; gap: 8px; }
.appointment-actions { display: flex; gap: 8px; padding-top: 16px; border-top: 1px solid #eee; }
.detail-content { }
.detail-section { margin-bottom: 20px; }
.detail-section h4 { font-size: 15px; font-weight: 600; margin-bottom: 12px; padding-bottom: 8px; border-bottom: 1px solid #eee; }
.info-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 10px; }
.info-item { font-size: 14px; }
.info-item .label { color: #666; }
</style>
