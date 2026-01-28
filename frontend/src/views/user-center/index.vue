<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useAuthStore } from '@/store/modules/auth';
import { ElMessage } from 'element-plus';
import {
  fetchUserProfile,
  updateUserProfile,
  changePassword,
  fetchAssessmentHistory,
  fetchInterventionRecords
} from '@/service/api/user';
import { fetchTeacherAppointments, fetchConsultationStats } from '@/service/api/consultation';

defineOptions({ name: 'UserCenter' });

const authStore = useAuthStore();

const activeTab = ref('info');
const loading = ref(false);

const userForm = ref<Api.User.UserProfileRequest>({
  realName: '',
  email: '',
  phone: '',
  gender: '',
  major: '',
  grade: '',
  studentNo: '',
  college: '',
  className: '',
  emergencyContact: '',
  emergencyPhone: '',
  emergencyRelation: '',
  teacherNo: '',
  title: '',
  department: '',
  specialization: '',
  consultationAreas: ''
});

const passwordForm = ref<Api.User.ChangePasswordRequest>({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
});

// 测评历史数据
const assessmentHistory = ref<Api.User.AssessmentHistory[]>([]);

// 干预记录数据
const interventionRecords = ref<Api.User.InterventionRecord[]>([]);

// 教师咨询预约记录
const consultationRecords = ref<Api.Consultation.ConsultationDetail[]>([]);

// 教师咨询统计
const consultationStats = ref<Api.Consultation.ConsultationStats>({
  totalConsultations: 0,
  pendingCount: 0,
  confirmedCount: 0,
  completedCount: 0,
  cancelledCount: 0,
  avgRating: 0,
  thisMonthCount: 0,
  thisWeekCount: 0
});

// 加载用户信息
async function loadUserProfile() {
  loading.value = true;
  try {
    const { data, error } = await fetchUserProfile();
    if (!error && data) {
      userForm.value.realName = data.realName || '';
      userForm.value.email = data.email || '';
      userForm.value.phone = data.phone || '';
      userForm.value.gender = data.gender || '';

      if (data.studentInfo) {
        userForm.value.studentNo = data.studentInfo.studentNo || '';
        userForm.value.grade = data.studentInfo.grade || '';
        userForm.value.major = data.studentInfo.major || '';
        userForm.value.college = data.studentInfo.college || '';
        userForm.value.className = data.studentInfo.className || '';
        userForm.value.emergencyContact = data.studentInfo.emergencyContact || '';
        userForm.value.emergencyPhone = data.studentInfo.emergencyPhone || '';
        userForm.value.emergencyRelation = data.studentInfo.emergencyRelation || '';
      }

      if (data.teacherInfo) {
        userForm.value.teacherNo = data.teacherInfo.teacherNo || '';
        userForm.value.title = data.teacherInfo.title || '';
        userForm.value.department = data.teacherInfo.department || '';
        userForm.value.specialization = data.teacherInfo.specialization || '';
        userForm.value.consultationAreas = data.teacherInfo.consultationAreas || '';
      }
    }
  } catch (error) {
    console.error('加载用户信息失败:', error);
  } finally {
    loading.value = false;
  }
}

// 加载测评历史
async function loadAssessmentHistory() {
  try {
    const { data, error } = await fetchAssessmentHistory();
    if (!error && data) {
      assessmentHistory.value = data;
    }
  } catch (error) {
    console.error('加载测评历史失败:', error);
  }
}

// 加载干预记录
async function loadInterventionRecords() {
  try {
    const { data, error } = await fetchInterventionRecords();
    if (!error && data) {
      interventionRecords.value = data;
    }
  } catch (error) {
    console.error('加载干预记录失败:', error);
  }
}

// 加载教师咨询记录
async function loadConsultationRecords() {
  try {
    const { data, error } = await fetchTeacherAppointments();
    if (!error && data) {
      consultationRecords.value = data;
    }
  } catch (error) {
    console.error('加载咨询记录失败:', error);
  }
}

// 加载教师咨询统计
async function loadConsultationStats() {
  try {
    const { data, error } = await fetchConsultationStats();
    if (!error && data) {
      consultationStats.value = data;
    }
  } catch (error) {
    console.error('加载咨询统计失败:', error);
  }
}

// 更新个人信息
async function handleUpdateInfo() {
  loading.value = true;
  try {
    const { error } = await updateUserProfile(userForm.value);
    if (!error) {
      ElMessage.success('个人信息更新成功');
    }
  } catch (error) {
    console.error('更新个人信息失败:', error);
  } finally {
    loading.value = false;
  }
}

// 修改密码
async function handleChangePassword() {
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    ElMessage.error('两次输入的密码不一致');
    return;
  }
  if (passwordForm.value.newPassword.length < 6) {
    ElMessage.error('密码长度不能少于6位');
    return;
  }

  loading.value = true;
  try {
    const { error } = await changePassword(passwordForm.value);
    if (!error) {
      ElMessage.success('密码修改成功，即将跳转到登录页...');
      passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' };
      
      // 清除本地存储并强制刷新到登录页
      setTimeout(() => {
        authStore.resetStore();
        window.location.href = '/login/pwd-login';
      }, 1500);
    }
  } catch (error) {
    console.error('修改密码失败:', error);
  } finally {
    loading.value = false;
  }
}

function getRiskLevelType(level?: string) {
  const typeMap: Record<string, 'success' | 'warning' | 'danger' | 'info'> = {
    LOW: 'success',
    MEDIUM: 'warning',
    HIGH: 'danger',
    低风险: 'success',
    中风险: 'warning',
    高风险: 'danger'
  };
  return typeMap[level || ''] || 'info';
}

function viewReport(id: number) {
  ElMessage.info(`查看报告 #${id}`);
}

function viewRecord(id: number) {
  ElMessage.info(`查看记录 #${id}`);
}

// Tab切换时加载数据
function handleTabChange(tabName: string | number) {
  if (tabName === 'archive') {
    loadAssessmentHistory();
    loadInterventionRecords();
  } else if (tabName === 'consultation') {
    loadConsultationRecords();
    loadConsultationStats();
  }
}

function getConsultationStatusType(status: string) {
  const typeMap: Record<string, 'info' | 'warning' | 'success' | 'danger'> = {
    PENDING: 'warning',
    CONFIRMED: 'info',
    COMPLETED: 'success',
    CANCELLED: 'danger'
  };
  return typeMap[status] || 'info';
}

onMounted(() => {
  loadUserProfile();
});
</script>

<template>
  <div class="user-center-container">
    <ElCard class="mb-4">
      <template #header>
        <div class="card-header">
          <span class="text-lg font-semibold">个人中心</span>
          <ElTag type="primary">
            {{
              authStore.userInfo.userType === 'STUDENT'
                ? '学生'
                : authStore.userInfo.userType === 'TEACHER'
                  ? '教师'
                  : '管理员'
            }}
          </ElTag>
        </div>
      </template>

      <ElTabs v-model="activeTab" class="user-tabs" @tab-change="handleTabChange">
        <!-- 个人信息 -->
        <ElTabPane label="个人信息" name="info">
          <ElForm v-loading="loading" :model="userForm" label-width="120px" class="user-form">
            <div class="form-section">
              <div class="section-title">基本信息</div>
              <ElRow :gutter="20">
                <ElCol :span="12">
                  <ElFormItem label="真实姓名" required>
                    <ElInput v-model="userForm.realName" placeholder="请输入真实姓名" />
                  </ElFormItem>
                </ElCol>
                <ElCol :span="12">
                  <ElFormItem label="性别">
                    <ElRadioGroup v-model="userForm.gender">
                      <ElRadio value="male">男</ElRadio>
                      <ElRadio value="female">女</ElRadio>
                    </ElRadioGroup>
                  </ElFormItem>
                </ElCol>
              </ElRow>

              <!-- 学生特有字段 -->
              <template v-if="authStore.userInfo.userType === 'STUDENT'">
                <ElRow :gutter="20">
                  <ElCol :span="12">
                    <ElFormItem label="学号">
                      <ElInput v-model="userForm.studentNo" placeholder="请输入学号" disabled />
                    </ElFormItem>
                  </ElCol>
                  <ElCol :span="12">
                    <ElFormItem label="专业">
                      <ElInput v-model="userForm.major" placeholder="请输入专业" />
                    </ElFormItem>
                  </ElCol>
                </ElRow>

                <ElRow :gutter="20">
                  <ElCol :span="12">
                    <ElFormItem label="年级">
                      <ElSelect v-model="userForm.grade" placeholder="请选择年级" class="w-full">
                        <ElOption label="大一" value="大一" />
                        <ElOption label="大二" value="大二" />
                        <ElOption label="大三" value="大三" />
                        <ElOption label="大四" value="大四" />
                        <ElOption label="研一" value="研一" />
                        <ElOption label="研二" value="研二" />
                        <ElOption label="研三" value="研三" />
                      </ElSelect>
                    </ElFormItem>
                  </ElCol>
                  <ElCol :span="12">
                    <ElFormItem label="学院">
                      <ElInput v-model="userForm.college" placeholder="请输入学院" />
                    </ElFormItem>
                  </ElCol>
                </ElRow>

                <ElRow :gutter="20">
                  <ElCol :span="12">
                    <ElFormItem label="班级">
                      <ElInput v-model="userForm.className" placeholder="请输入班级" />
                    </ElFormItem>
                  </ElCol>
                </ElRow>
              </template>

              <!-- 教师特有字段 -->
              <template v-if="authStore.userInfo.userType === 'TEACHER'">
                <ElRow :gutter="20">
                  <ElCol :span="12">
                    <ElFormItem label="工号">
                      <ElInput v-model="userForm.teacherNo" placeholder="请输入工号" disabled />
                    </ElFormItem>
                  </ElCol>
                  <ElCol :span="12">
                    <ElFormItem label="职称">
                      <ElInput v-model="userForm.title" placeholder="请输入职称" />
                    </ElFormItem>
                  </ElCol>
                </ElRow>

                <ElRow :gutter="20">
                  <ElCol :span="12">
                    <ElFormItem label="所属部门">
                      <ElInput v-model="userForm.department" placeholder="请输入所属部门" />
                    </ElFormItem>
                  </ElCol>
                  <ElCol :span="12">
                    <ElFormItem label="专业方向">
                      <ElInput v-model="userForm.specialization" placeholder="请输入专业方向" />
                    </ElFormItem>
                  </ElCol>
                </ElRow>

                <ElRow :gutter="20">
                  <ElCol :span="24">
                    <ElFormItem label="咨询擅长领域">
                      <ElInput
                        v-model="userForm.consultationAreas"
                        type="textarea"
                        :rows="3"
                        placeholder="请输入咨询擅长领域"
                      />
                    </ElFormItem>
                  </ElCol>
                </ElRow>
              </template>
            </div>

            <div class="form-section">
              <div class="section-title">联系方式</div>
              <ElRow :gutter="20">
                <ElCol :span="12">
                  <ElFormItem label="手机号">
                    <ElInput v-model="userForm.phone" placeholder="请输入手机号" />
                  </ElFormItem>
                </ElCol>
                <ElCol :span="12">
                  <ElFormItem label="邮箱">
                    <ElInput v-model="userForm.email" placeholder="请输入邮箱" />
                  </ElFormItem>
                </ElCol>
              </ElRow>
            </div>

            <!-- 学生紧急联系人 -->
            <template v-if="authStore.userInfo.userType === 'STUDENT'">
              <div class="form-section">
                <div class="section-title">紧急联系人</div>
                <ElRow :gutter="20">
                  <ElCol :span="12">
                    <ElFormItem label="联系人姓名">
                      <ElInput v-model="userForm.emergencyContact" placeholder="请输入紧急联系人姓名" />
                    </ElFormItem>
                  </ElCol>
                  <ElCol :span="12">
                    <ElFormItem label="与本人关系">
                      <ElInput v-model="userForm.emergencyRelation" placeholder="如：父亲、母亲" />
                    </ElFormItem>
                  </ElCol>
                </ElRow>
                <ElRow :gutter="20">
                  <ElCol :span="12">
                    <ElFormItem label="联系人电话">
                      <ElInput v-model="userForm.emergencyPhone" placeholder="请输入紧急联系人电话" />
                    </ElFormItem>
                  </ElCol>
                </ElRow>
              </div>
            </template>

            <ElFormItem>
              <ElButton type="primary" :loading="loading" @click="handleUpdateInfo">保存修改</ElButton>
              <ElButton @click="loadUserProfile">取消</ElButton>
            </ElFormItem>
          </ElForm>
        </ElTabPane>

        <!-- 修改密码 -->
        <ElTabPane label="修改密码" name="password">
          <ElForm :model="passwordForm" label-width="120px" class="user-form" style="max-width: 600px">
            <ElAlert
              title="密码安全提示"
              type="info"
              description="为了您的账户安全，建议定期修改密码，密码长度6-18位，建议包含字母、数字"
              :closable="false"
              class="mb-6"
            />

            <ElFormItem label="当前密码" required>
              <ElInput v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入当前密码" />
            </ElFormItem>
            <ElFormItem label="新密码" required>
              <ElInput
                v-model="passwordForm.newPassword"
                type="password"
                show-password
                placeholder="请输入新密码（6-18位）"
              />
            </ElFormItem>
            <ElFormItem label="确认新密码" required>
              <ElInput
                v-model="passwordForm.confirmPassword"
                type="password"
                show-password
                placeholder="请再次输入新密码"
              />
            </ElFormItem>

            <ElFormItem>
              <ElButton type="primary" :loading="loading" @click="handleChangePassword">修改密码</ElButton>
              <ElButton
                @click="passwordForm = { oldPassword: '', newPassword: '', confirmPassword: '' }"
              >
                取消
              </ElButton>
            </ElFormItem>
          </ElForm>
        </ElTabPane>

        <!-- 心理健康档案 - 仅学生可见 -->
        <ElTabPane v-if="authStore.userInfo.userType === 'STUDENT'" label="心理健康档案" name="archive">
          <div class="archive-container">
            <!-- 测评历史 -->
            <div class="archive-section">
              <div class="section-header">
                <span class="section-title">测评历史</span>
                <ElTag>共 {{ assessmentHistory.length }} 次测评</ElTag>
              </div>
              <ElTable :data="assessmentHistory" stripe>
                <ElTableColumn prop="completeTime" label="测评时间" width="180">
                  <template #default="{ row }">
                    {{ row.completeTime || row.startTime || '-' }}
                  </template>
                </ElTableColumn>
                <ElTableColumn prop="scaleName" label="量表名称" min-width="200" />
                <ElTableColumn prop="totalScore" label="总分" width="100" align="center">
                  <template #default="{ row }">
                    {{ row.totalScore ?? '-' }}
                  </template>
                </ElTableColumn>
                <ElTableColumn prop="riskLevelText" label="风险等级" width="120" align="center">
                  <template #default="{ row }">
                    <ElTag v-if="row.riskLevel" :type="getRiskLevelType(row.riskLevel)" size="small">
                      {{ row.riskLevelText }}
                    </ElTag>
                    <span v-else>-</span>
                  </template>
                </ElTableColumn>
                <ElTableColumn prop="statusText" label="状态" width="100" align="center">
                  <template #default="{ row }">
                    <ElTag :type="row.status === 'COMPLETED' ? 'success' : 'info'" size="small">
                      {{ row.statusText }}
                    </ElTag>
                  </template>
                </ElTableColumn>
                <ElTableColumn label="操作" width="120" align="center">
                  <template #default="{ row }">
                    <ElButton
                      v-if="row.status === 'COMPLETED'"
                      type="primary"
                      link
                      @click="viewReport(row.id)"
                    >
                      查看报告
                    </ElButton>
                    <span v-else>-</span>
                  </template>
                </ElTableColumn>
              </ElTable>
              <ElEmpty v-if="assessmentHistory.length === 0" description="暂无测评记录" />
            </div>

            <!-- 干预记录 -->
            <div class="archive-section">
              <div class="section-header">
                <span class="section-title">干预记录</span>
                <ElTag>共 {{ interventionRecords.length }} 次干预</ElTag>
              </div>
              <ElTable :data="interventionRecords" stripe>
                <ElTableColumn prop="interventionTime" label="干预时间" width="180" />
                <ElTableColumn prop="type" label="干预类型" width="120" />
                <ElTableColumn prop="counselorName" label="咨询师" width="120" />
                <ElTableColumn prop="topic" label="主题" min-width="150" />
                <ElTableColumn prop="duration" label="时长" width="100" align="center">
                  <template #default="{ row }">
                    {{ row.duration }}分钟
                  </template>
                </ElTableColumn>
                <ElTableColumn label="操作" width="120" align="center">
                  <template #default="{ row }">
                    <ElButton type="primary" link @click="viewRecord(row.id)">查看详情</ElButton>
                  </template>
                </ElTableColumn>
              </ElTable>
              <ElEmpty v-if="interventionRecords.length === 0" description="暂无干预记录" />
            </div>
          </div>
        </ElTabPane>

        <!-- 咨询服务统计 - 仅教师可见 -->
        <ElTabPane v-if="authStore.userInfo.userType === 'TEACHER'" label="咨询服务统计" name="consultation">
          <div class="consultation-container">
            <!-- 统计卡片 -->
            <div class="stats-cards">
              <ElRow :gutter="20">
                <ElCol :span="6">
                  <ElCard shadow="hover" class="stat-card">
                    <div class="stat-value">{{ consultationStats.totalConsultations }}</div>
                    <div class="stat-label">总咨询次数</div>
                  </ElCard>
                </ElCol>
                <ElCol :span="6">
                  <ElCard shadow="hover" class="stat-card">
                    <div class="stat-value">{{ consultationStats.completedCount }}</div>
                    <div class="stat-label">已完成咨询</div>
                  </ElCard>
                </ElCol>
                <ElCol :span="6">
                  <ElCard shadow="hover" class="stat-card">
                    <div class="stat-value highlight">{{ consultationStats.avgRating?.toFixed(1) || '-' }}</div>
                    <div class="stat-label">学生满意度</div>
                  </ElCard>
                </ElCol>
                <ElCol :span="6">
                  <ElCard shadow="hover" class="stat-card">
                    <div class="stat-value">{{ consultationStats.thisMonthCount }}</div>
                    <div class="stat-label">本月咨询</div>
                  </ElCard>
                </ElCol>
              </ElRow>
            </div>

            <!-- 预约状态统计 -->
            <div class="status-stats">
              <ElRow :gutter="16">
                <ElCol :span="6">
                  <div class="status-item pending">
                    <span class="status-count">{{ consultationStats.pendingCount }}</span>
                    <span class="status-label">待确认</span>
                  </div>
                </ElCol>
                <ElCol :span="6">
                  <div class="status-item confirmed">
                    <span class="status-count">{{ consultationStats.confirmedCount }}</span>
                    <span class="status-label">已确认</span>
                  </div>
                </ElCol>
                <ElCol :span="6">
                  <div class="status-item completed">
                    <span class="status-count">{{ consultationStats.completedCount }}</span>
                    <span class="status-label">已完成</span>
                  </div>
                </ElCol>
                <ElCol :span="6">
                  <div class="status-item cancelled">
                    <span class="status-count">{{ consultationStats.cancelledCount }}</span>
                    <span class="status-label">已取消</span>
                  </div>
                </ElCol>
              </ElRow>
            </div>

            <!-- 咨询预约记录 -->
            <div class="archive-section">
              <div class="section-header">
                <span class="section-title">咨询预约记录</span>
                <ElTag>共 {{ consultationRecords.length }} 条记录</ElTag>
              </div>
              <ElTable :data="consultationRecords" stripe>
                <ElTableColumn prop="appointmentTime" label="预约时间" width="180" />
                <ElTableColumn prop="studentName" label="学生姓名" width="120" />
                <ElTableColumn prop="studentGrade" label="年级" width="100" />
                <ElTableColumn prop="consultationTypeText" label="咨询类型" width="120" />
                <ElTableColumn prop="statusText" label="状态" width="100" align="center">
                  <template #default="{ row }">
                    <ElTag :type="getConsultationStatusType(row.status)" size="small">
                      {{ row.statusText }}
                    </ElTag>
                  </template>
                </ElTableColumn>
                <ElTableColumn prop="satisfactionRating" label="满意度" width="120" align="center">
                  <template #default="{ row }">
                    <template v-if="row.status === 'COMPLETED' && row.satisfactionRating">
                      <ElRate v-model="row.satisfactionRating" disabled size="small" />
                    </template>
                    <span v-else>-</span>
                  </template>
                </ElTableColumn>
                <ElTableColumn prop="studentDescription" label="咨询描述" min-width="200" show-overflow-tooltip />
              </ElTable>
              <ElEmpty v-if="consultationRecords.length === 0" description="暂无咨询记录" />
            </div>
          </div>
        </ElTabPane>
      </ElTabs>
    </ElCard>
  </div>
</template>

<style scoped>
.user-center-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.user-tabs {
  margin-top: -10px;
}

.user-form {
  max-width: 900px;
  padding: 20px 0;
}

.form-section {
  margin-bottom: 32px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #e4e7ed;
}

.archive-container {
  padding: 20px 0;
}

.archive-section {
  margin-bottom: 40px;
}

.archive-section:last-child {
  margin-bottom: 0;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-header .section-title {
  margin-bottom: 0;
  padding-bottom: 0;
  border-bottom: none;
}

.consultation-container {
  padding: 20px 0;
}

.stats-cards {
  margin-bottom: 24px;
}

.stat-card {
  text-align: center;
  padding: 20px 0;
}

.stat-value {
  font-size: 32px;
  font-weight: 600;
  color: #409eff;
}

.stat-value.highlight {
  color: #e6a23c;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 8px;
}

.status-stats {
  margin-bottom: 24px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.status-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px;
  border-radius: 6px;
  background: #fff;
}

.status-count {
  font-size: 24px;
  font-weight: 600;
}

.status-label {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.status-item.pending .status-count {
  color: #e6a23c;
}

.status-item.confirmed .status-count {
  color: #409eff;
}

.status-item.completed .status-count {
  color: #67c23a;
}

.status-item.cancelled .status-count {
  color: #f56c6c;
}
</style>
