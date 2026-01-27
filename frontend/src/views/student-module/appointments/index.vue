<script setup lang="ts">
import { ref, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';

defineOptions({ name: 'MyAppointments' });

const activeTab = ref('all');
const dialogVisible = ref(false);
const appointmentForm = ref({
  counselorId: '',
  appointmentDate: '',
  appointmentTime: '',
  consultationType: '',
  description: ''
});

const appointments = ref([
  {
    id: 1,
    counselorName: '张老师',
    counselorTitle: '国家二级心理咨询师',
    appointmentDate: '2024-01-25',
    appointmentTime: '14:00-15:00',
    consultationType: '个体咨询',
    status: 'pending',
    createTime: '2024-01-20 10:30',
    description: '最近学习压力较大，希望寻求帮助'
  },
  {
    id: 2,
    counselorName: '李老师',
    counselorTitle: '心理学硕士',
    appointmentDate: '2024-01-15',
    appointmentTime: '10:00-11:00',
    consultationType: '情绪管理',
    status: 'completed',
    createTime: '2024-01-10 15:20',
    description: '情绪波动较大',
    feedback: '咨询效果良好，学生情绪得到有效疏导'
  },
  {
    id: 3,
    counselorName: '王老师',
    counselorTitle: '资深心理咨询师',
    appointmentDate: '2024-01-18',
    appointmentTime: '15:00-16:00',
    consultationType: '人际关系',
    status: 'cancelled',
    createTime: '2024-01-12 09:15',
    description: '人际交往困扰',
    cancelReason: '学生临时有事取消'
  }
]);

const statusMap: Record<string, { label: string; type: any }> = {
  pending: { label: '待确认', type: 'warning' },
  confirmed: { label: '已确认', type: 'success' },
  completed: { label: '已完成', type: 'info' },
  cancelled: { label: '已取消', type: 'danger' }
};

const consultationTypes = [
  { label: '个体咨询', value: '个体咨询' },
  { label: '情绪管理', value: '情绪管理' },
  { label: '人际关系', value: '人际关系' },
  { label: '学业压力', value: '学业压力' },
  { label: '其他', value: '其他' }
];

const counselors = ref([
  { id: 1, name: '张老师', title: '国家二级心理咨询师' },
  { id: 2, name: '李老师', title: '心理学硕士' },
  { id: 3, name: '王老师', title: '资深心理咨询师' }
]);

const filteredAppointments = computed(() => {
  if (activeTab.value === 'all') {
    return appointments.value;
  }
  return appointments.value.filter(item => item.status === activeTab.value);
});

function handleNewAppointment() {
  dialogVisible.value = true;
  appointmentForm.value = {
    counselorId: '',
    appointmentDate: '',
    appointmentTime: '',
    consultationType: '',
    description: ''
  };
}

function handleSubmit() {
  ElMessage.success('预约申请已提交，等待老师确认');
  dialogVisible.value = false;
}

function handleCancel(row: any) {
  ElMessageBox.confirm('确定要取消这个预约吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.status = 'cancelled';
    ElMessage.success('预约已取消');
  }).catch(() => {});
}

function handleViewDetail(row: any) {
  ElMessage.info(`查看预约详情：${row.counselorName}`);
}
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">咨询预约管理</h2>
      <p class="page-desc">管理您的心理咨询预约，查看咨询记录和反馈</p>
    </div>
    
    <ElCard class="mt-4">
      <template #header>
        <div class="flex justify-between items-center">
          <ElTabs v-model="activeTab" class="flex-1">
            <ElTabPane label="全部预约" name="all" />
            <ElTabPane label="待确认" name="pending" />
            <ElTabPane label="已确认" name="confirmed" />
            <ElTabPane label="已完成" name="completed" />
          </ElTabs>
          <ElButton type="primary" @click="handleNewAppointment">
            <i class="i-carbon-add mr-1" />
            新建预约
          </ElButton>
        </div>
      </template>
      
      <div v-if="filteredAppointments.length > 0" class="appointments-list">
        <ElCard 
          v-for="item in filteredAppointments" 
          :key="item.id" 
          class="appointment-card"
          shadow="hover"
        >
          <div class="appointment-header">
            <div class="flex items-start justify-between">
              <div class="counselor-info">
                <div class="flex items-center gap-2">
                  <ElAvatar :size="40">
                    <i class="i-carbon-user-avatar text-2xl" />
                  </ElAvatar>
                  <div>
                    <div class="counselor-name">{{ item.counselorName }}</div>
                    <div class="counselor-title">{{ item.counselorTitle }}</div>
                  </div>
                </div>
              </div>
              <ElTag :type="statusMap[item.status].type">
                {{ statusMap[item.status].label }}
              </ElTag>
            </div>
          </div>
          
          <div class="appointment-content">
            <div class="info-row">
              <i class="i-carbon-calendar" />
              <span>{{ item.appointmentDate }} {{ item.appointmentTime }}</span>
            </div>
            <div class="info-row">
              <i class="i-carbon-tag" />
              <span>{{ item.consultationType }}</span>
            </div>
            <div class="info-row">
              <i class="i-carbon-document" />
              <span>{{ item.description }}</span>
            </div>
            <div v-if="item.feedback" class="feedback-box">
              <div class="feedback-label">咨询反馈</div>
              <div class="feedback-text">{{ item.feedback }}</div>
            </div>
            <div v-if="item.cancelReason" class="cancel-reason">
              <i class="i-carbon-warning-alt" />
              取消原因：{{ item.cancelReason }}
            </div>
          </div>
          
          <div class="appointment-actions">
            <ElButton size="small" @click="handleViewDetail(item)">
              查看详情
            </ElButton>
            <ElButton 
              v-if="item.status === 'pending' || item.status === 'confirmed'" 
              size="small" 
              type="danger"
              @click="handleCancel(item)"
            >
              取消预约
            </ElButton>
          </div>
        </ElCard>
      </div>
      
      <div v-else class="py-8">
        <ElEmpty description="暂无预约记录">
          <ElButton type="primary" @click="handleNewAppointment">
            立即预约
          </ElButton>
        </ElEmpty>
      </div>
    </ElCard>
    
    <!-- 新建预约对话框 -->
    <ElDialog v-model="dialogVisible" title="新建咨询预约" width="600px">
      <ElForm :model="appointmentForm" label-width="100px">
        <ElFormItem label="咨询师" required>
          <ElSelect v-model="appointmentForm.counselorId" placeholder="请选择咨询师" class="w-full">
            <ElOption 
              v-for="counselor in counselors" 
              :key="counselor.id" 
              :label="`${counselor.name} - ${counselor.title}`" 
              :value="counselor.id"
            />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="预约日期" required>
          <ElDatePicker 
            v-model="appointmentForm.appointmentDate" 
            type="date" 
            placeholder="选择日期"
            class="w-full"
          />
        </ElFormItem>
        <ElFormItem label="预约时间" required>
          <ElTimePicker 
            v-model="appointmentForm.appointmentTime" 
            placeholder="选择时间"
            class="w-full"
          />
        </ElFormItem>
        <ElFormItem label="咨询类型" required>
          <ElSelect v-model="appointmentForm.consultationType" placeholder="请选择咨询类型" class="w-full">
            <ElOption 
              v-for="type in consultationTypes" 
              :key="type.value" 
              :label="type.label" 
              :value="type.value"
            />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="问题描述" required>
          <ElInput 
            v-model="appointmentForm.description" 
            type="textarea" 
            :rows="4"
            placeholder="请简要描述您的问题或困扰"
          />
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="dialogVisible = false">取消</ElButton>
        <ElButton type="primary" @click="handleSubmit">提交预约</ElButton>
      </template>
    </ElDialog>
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

.appointments-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.appointment-card {
  transition: all 0.3s;
}

.appointment-header {
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #eee;
}

.counselor-info {
  flex: 1;
}

.counselor-name {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 4px;
}

.counselor-title {
  font-size: 13px;
  color: #666;
}

.appointment-content {
  margin-bottom: 16px;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  font-size: 14px;
  color: #333;
}

.info-row i {
  color: #409eff;
  font-size: 16px;
}

.feedback-box {
  margin-top: 16px;
  padding: 12px;
  background: #f0f9ff;
  border-left: 3px solid #409eff;
  border-radius: 4px;
}

.feedback-label {
  font-size: 13px;
  font-weight: 600;
  color: #409eff;
  margin-bottom: 6px;
}

.feedback-text {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

.cancel-reason {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 12px;
  padding: 8px 12px;
  background: #fef0f0;
  color: #f56c6c;
  border-radius: 4px;
  font-size: 13px;
}

.appointment-actions {
  display: flex;
  gap: 8px;
  padding-top: 16px;
  border-top: 1px solid #eee;
}
</style>
