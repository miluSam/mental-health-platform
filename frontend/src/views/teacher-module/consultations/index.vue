<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { fetchTeacherAppointments, fetchTeacherAppointmentDetail, confirmAppointment, cancelTeacherAppointment, completeConsultation, fetchConsultationStats } from '@/service/api/consultation';

defineOptions({ name: 'TeacherConsultations' });

const loading = ref(false);
const activeTab = ref('all');
const appointments = ref<Api.Consultation.ConsultationDetail[]>([]);
const stats = ref<Api.Consultation.ConsultationStats | null>(null);

// 详情弹窗
const detailDialogVisible = ref(false);
const currentAppointment = ref<Api.Consultation.ConsultationDetail | null>(null);

// 完成咨询弹窗
const completeDialogVisible = ref(false);
const completeForm = ref({
  consultationId: 0,
  consultationRecord: '',
  interventionPlan: '',
  teacherNotes: ''
});

const statusMap: Record<string, { label: string; type: any }> = {
  PENDING: { label: '待确认', type: 'warning' },
  CONFIRMED: { label: '已确认', type: 'success' },
  COMPLETED: { label: '已完成', type: 'info' },
  CANCELLED: { label: '已取消', type: 'danger' }
};

const filteredAppointments = computed(() => {
  if (activeTab.value === 'all') return appointments.value;
  return appointments.value.filter(item => item.status === activeTab.value.toUpperCase());
});

async function loadAppointments() {
  loading.value = true;
  try {
    const { data, error } = await fetchTeacherAppointments();
    if (!error && data) {
      appointments.value = data;
    }
  } finally {
    loading.value = false;
  }
}

async function loadStats() {
  const { data, error } = await fetchConsultationStats();
  if (!error && data) {
    stats.value = data;
  }
}

async function handleViewDetail(item: Api.Consultation.ConsultationDetail) {
  loading.value = true;
  try {
    const { data, error } = await fetchTeacherAppointmentDetail(item.id);
    if (!error && data) {
      currentAppointment.value = data;
      detailDialogVisible.value = true;
    }
  } finally {
    loading.value = false;
  }
}

async function handleConfirm(item: Api.Consultation.ConsultationDetail) {
  try {
    await ElMessageBox.confirm('确定要确认这个预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    });
    
    loading.value = true;
    const { error } = await confirmAppointment(item.id);
    if (!error) {
      ElMessage.success('预约已确认');
      loadAppointments();
      loadStats();
    }
  } catch {
    // 用户取消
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
    const { error } = await cancelTeacherAppointment(item.id);
    if (!error) {
      ElMessage.success('预约已取消');
      loadAppointments();
      loadStats();
    }
  } catch {
    // 用户取消
  } finally {
    loading.value = false;
  }
}

function handleShowCompleteDialog(item: Api.Consultation.ConsultationDetail) {
  completeForm.value = {
    consultationId: item.id,
    consultationRecord: '',
    interventionPlan: '',
    teacherNotes: ''
  };
  completeDialogVisible.value = true;
}

async function handleComplete() {
  if (!completeForm.value.consultationRecord) {
    ElMessage.warning('请填写咨询记录');
    return;
  }
  loading.value = true;
  try {
    const { error } = await completeConsultation(completeForm.value);
    if (!error) {
      ElMessage.success('咨询记录已保存');
      completeDialogVisible.value = false;
      loadAppointments();
      loadStats();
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
  loadStats();
});
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">咨询管理</h2>
      <p class="page-desc">管理学生咨询预约，记录咨询过程</p>
    </div>
    
    <!-- 统计卡片 -->
    <div v-if="stats" class="stats-row mb-4">
      <ElCard class="stat-card">
        <div class="stat-value">{{ stats.totalConsultations }}</div>
        <div class="stat-label">总咨询数</div>
      </ElCard>
      <ElCard class="stat-card">
        <div class="stat-value text-orange-500">{{ stats.pendingCount }}</div>
        <div class="stat-label">待确认</div>
      </ElCard>
      <ElCard class="stat-card">
        <div class="stat-value text-green-500">{{ stats.confirmedCount }}</div>
        <div class="stat-label">已确认</div>
      </ElCard>
      <ElCard class="stat-card">
        <div class="stat-value text-blue-500">{{ stats.completedCount }}</div>
        <div class="stat-label">已完成</div>
      </ElCard>
      <ElCard class="stat-card">
        <div class="stat-value text-yellow-500">{{ stats.avgRating?.toFixed(1) || '-' }}</div>
        <div class="stat-label">平均评分</div>
      </ElCard>
    </div>
    
    <ElCard v-loading="loading">
      <template #header>
        <ElTabs v-model="activeTab">
          <ElTabPane label="全部" name="all" />
          <ElTabPane label="待确认" name="pending" />
          <ElTabPane label="已确认" name="confirmed" />
          <ElTabPane label="已完成" name="completed" />
        </ElTabs>
      </template>
      
      <ElTable :data="filteredAppointments" stripe>
        <ElTableColumn label="学生信息" width="180">
          <template #default="{ row }">
            <div class="text-sm">
              <div class="font-medium">{{ row.studentName }}</div>
              <div class="text-gray-500">{{ row.studentNo }}</div>
            </div>
          </template>
        </ElTableColumn>
        <ElTableColumn label="班级" width="150">
          <template #default="{ row }">{{ row.studentGrade }} {{ row.studentClassName }}</template>
        </ElTableColumn>
        <ElTableColumn label="预约时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.appointmentTime) }}</template>
        </ElTableColumn>
        <ElTableColumn prop="consultationTypeText" label="咨询方式" width="100" />
        <ElTableColumn label="问题描述" min-width="200">
          <template #default="{ row }">
            <div class="text-sm text-gray-600 truncate">{{ row.studentDescription }}</div>
          </template>
        </ElTableColumn>
        <ElTableColumn label="状态" width="100">
          <template #default="{ row }">
            <ElTag :type="getStatusInfo(row.status).type" size="small">{{ row.statusText }}</ElTag>
          </template>
        </ElTableColumn>
        <ElTableColumn label="评分" width="80">
          <template #default="{ row }">
            <span v-if="row.satisfactionRating">{{ row.satisfactionRating }}分</span>
            <span v-else class="text-gray-400">-</span>
          </template>
        </ElTableColumn>
        <ElTableColumn label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <ElSpace>
              <ElButton type="primary" link @click="handleViewDetail(row)">详情</ElButton>
              <ElButton v-if="row.status === 'PENDING'" type="success" link @click="handleConfirm(row)">确认</ElButton>
              <ElButton v-if="row.status === 'CONFIRMED'" type="primary" link @click="handleShowCompleteDialog(row)">完成</ElButton>
              <ElButton v-if="row.status !== 'COMPLETED' && row.status !== 'CANCELLED'" type="danger" link @click="handleCancel(row)">取消</ElButton>
            </ElSpace>
          </template>
        </ElTableColumn>
      </ElTable>
    </ElCard>

    <!-- 详情弹窗 -->
    <ElDialog v-model="detailDialogVisible" title="咨询详情" width="700px">
      <div v-if="currentAppointment" class="detail-content">
        <div class="detail-section">
          <h4>学生信息</h4>
          <div class="info-grid">
            <div class="info-item"><span class="label">姓名：</span>{{ currentAppointment.studentName }}</div>
            <div class="info-item"><span class="label">学号：</span>{{ currentAppointment.studentNo }}</div>
            <div class="info-item"><span class="label">班级：</span>{{ currentAppointment.studentGrade }} {{ currentAppointment.studentClassName }}</div>
            <div class="info-item"><span class="label">电话：</span>{{ currentAppointment.studentPhone }}</div>
          </div>
        </div>
        
        <div class="detail-section">
          <h4>预约信息</h4>
          <div class="info-grid">
            <div class="info-item"><span class="label">预约时间：</span>{{ formatDateTime(currentAppointment.appointmentTime) }}</div>
            <div class="info-item"><span class="label">咨询方式：</span>{{ currentAppointment.consultationTypeText }}</div>
            <div class="info-item"><span class="label">状态：</span><ElTag :type="getStatusInfo(currentAppointment.status).type" size="small">{{ currentAppointment.statusText }}</ElTag></div>
            <div class="info-item"><span class="label">创建时间：</span>{{ formatDateTime(currentAppointment.createdTime) }}</div>
          </div>
          <div class="mt-3">
            <div class="label mb-1">问题描述：</div>
            <div class="desc-box">{{ currentAppointment.studentDescription }}</div>
          </div>
        </div>
        
        <div v-if="currentAppointment.assessmentScaleName" class="detail-section">
          <h4>关联测评</h4>
          <div class="info-grid">
            <div class="info-item"><span class="label">量表：</span>{{ currentAppointment.assessmentScaleName }}</div>
            <div class="info-item"><span class="label">风险等级：</span>{{ currentAppointment.assessmentRiskLevel }}</div>
          </div>
        </div>
        
        <div v-if="currentAppointment.consultationRecord" class="detail-section">
          <h4>咨询记录</h4>
          <div class="desc-box">{{ currentAppointment.consultationRecord }}</div>
        </div>
        
        <div v-if="currentAppointment.interventionPlan" class="detail-section">
          <h4>干预方案</h4>
          <div class="desc-box">{{ currentAppointment.interventionPlan }}</div>
        </div>
        
        <div v-if="currentAppointment.satisfactionRating" class="detail-section">
          <h4>学生评价</h4>
          <ElRate v-model="currentAppointment.satisfactionRating" disabled />
        </div>
      </div>
    </ElDialog>
    
    <!-- 完成咨询弹窗 -->
    <ElDialog v-model="completeDialogVisible" title="完成咨询" width="600px">
      <ElForm :model="completeForm" label-width="100px">
        <ElFormItem label="咨询记录" required>
          <ElInput v-model="completeForm.consultationRecord" type="textarea" :rows="5" placeholder="请记录本次咨询的主要内容" />
        </ElFormItem>
        <ElFormItem label="干预方案">
          <ElInput v-model="completeForm.interventionPlan" type="textarea" :rows="3" placeholder="如有需要，请填写后续干预方案" />
        </ElFormItem>
        <ElFormItem label="备注">
          <ElInput v-model="completeForm.teacherNotes" type="textarea" :rows="2" placeholder="其他备注信息" />
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="completeDialogVisible = false">取消</ElButton>
        <ElButton type="primary" @click="handleComplete" :loading="loading">保存并完成</ElButton>
      </template>
    </ElDialog>
  </div>
</template>

<style scoped>
.page-container { padding: 20px; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 24px; font-weight: 600; margin-bottom: 8px; }
.page-desc { color: #666; font-size: 14px; }
.stats-row { display: flex; gap: 16px; }
.stat-card { flex: 1; text-align: center; padding: 16px; }
.stat-value { font-size: 28px; font-weight: bold; }
.stat-label { font-size: 14px; color: #666; margin-top: 4px; }
.detail-content { }
.detail-section { margin-bottom: 20px; }
.detail-section h4 { font-size: 15px; font-weight: 600; margin-bottom: 12px; padding-bottom: 8px; border-bottom: 1px solid #eee; }
.info-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 10px; }
.info-item { font-size: 14px; }
.info-item .label { color: #666; }
.desc-box { padding: 12px; background: #f5f7fa; border-radius: 6px; font-size: 14px; color: #333; line-height: 1.6; }
</style>
