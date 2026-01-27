<script setup lang="ts">
import { ref } from 'vue';
import { useAuthStore } from '@/store/modules/auth';
import { ElMessage } from 'element-plus';

defineOptions({ name: 'UserCenter' });

const authStore = useAuthStore();

const activeTab = ref('info');

const userForm = ref({
  realName: authStore.userInfo.realName || '',
  email: authStore.userInfo.email || '',
  phone: authStore.userInfo.phone || '',
  gender: '',
  major: '',
  grade: '',
  studentId: '',
  emergencyContact: '',
  emergencyPhone: '',
  emergencyRelation: ''
});

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
});

// 测评历史数据
const assessmentHistory = ref([
  {
    id: 1,
    date: '2024-01-15 10:45',
    scaleName: 'SCL-90 症状自评量表',
    score: 85,
    riskLevel: '低风险',
    status: 'completed'
  },
  {
    id: 2,
    date: '2024-01-10 09:30',
    scaleName: 'SDS 抑郁自评量表',
    score: 72,
    riskLevel: '中风险',
    status: 'completed'
  },
  {
    id: 3,
    date: '2024-01-05 14:20',
    scaleName: 'SAS 焦虑自评量表',
    score: 68,
    riskLevel: '低风险',
    status: 'completed'
  }
]);

// 干预记录数据
const interventionRecords = ref([
  {
    id: 1,
    date: '2024-01-12 14:00',
    type: '心理咨询',
    counselor: '张老师',
    duration: '60分钟',
    topic: '情绪管理',
    status: 'completed'
  },
  {
    id: 2,
    date: '2024-01-08 10:30',
    type: '团体辅导',
    counselor: '李老师',
    duration: '90分钟',
    topic: '人际关系',
    status: 'completed'
  }
]);

function handleUpdateInfo() {
  ElMessage.success('个人信息更新成功');
}

function handleChangePassword() {
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    ElMessage.error('两次输入的密码不一致');
    return;
  }
  if (passwordForm.value.newPassword.length < 6) {
    ElMessage.error('密码长度不能少于6位');
    return;
  }
  ElMessage.success('密码修改成功');
  passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' };
}

function getRiskLevelType(level: string) {
  const typeMap: Record<string, any> = {
    '低风险': 'success',
    '中风险': 'warning',
    '高风险': 'danger'
  };
  return typeMap[level] || 'info';
}

function viewReport(id: number) {
  ElMessage.info(`查看报告 #${id}`);
}

function viewRecord(id: number) {
  ElMessage.info(`查看记录 #${id}`);
}
</script>

<template>
  <div class="user-center-container">
    <ElCard class="mb-4">
      <template #header>
        <div class="card-header">
          <span class="text-lg font-semibold">个人中心</span>
          <ElTag type="primary">
            {{ authStore.userInfo.userType === 'STUDENT' ? '学生' : authStore.userInfo.userType === 'TEACHER' ? '教师' :
            '管理员' }}
          </ElTag>
        </div>
      </template>

      <ElTabs v-model="activeTab" class="user-tabs">
        <!-- 个人信息 -->
        <ElTabPane label="个人信息" name="info">
          <ElForm :model="userForm" label-width="120px" class="user-form">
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
                      <ElRadio label="male">男</ElRadio>
                      <ElRadio label="female">女</ElRadio>
                    </ElRadioGroup>
                  </ElFormItem>
                </ElCol>
              </ElRow>

              <ElRow :gutter="20">
                <ElCol :span="12">
                  <ElFormItem label="学号/工号">
                    <ElInput v-model="userForm.studentId" placeholder="请输入学号或工号" />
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
                      <ElOption label="大一" value="1" />
                      <ElOption label="大二" value="2" />
                      <ElOption label="大三" value="3" />
                      <ElOption label="大四" value="4" />
                      <ElOption label="研一" value="5" />
                      <ElOption label="研二" value="6" />
                      <ElOption label="研三" value="7" />
                    </ElSelect>
                  </ElFormItem>
                </ElCol>
              </ElRow>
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

            <ElFormItem>
              <ElButton type="primary" @click="handleUpdateInfo">
                保存修改
              </ElButton>
              <ElButton>取消</ElButton>
            </ElFormItem>
          </ElForm>
        </ElTabPane>

        <!-- 修改密码 -->
        <ElTabPane label="修改密码" name="password">
          <ElForm :model="passwordForm" label-width="120px" class="user-form" style="max-width: 600px">
            <ElAlert title="密码安全提示" type="info" description="为了您的账户安全，建议定期修改密码，密码长度6-18位，建议包含字母、数字" :closable="false"
              class="mb-6" />

            <ElFormItem label="当前密码" required>
              <ElInput v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入当前密码" />
            </ElFormItem>
            <ElFormItem label="新密码" required>
              <ElInput v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码（6-18位）" />
            </ElFormItem>
            <ElFormItem label="确认新密码" required>
              <ElInput v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
            </ElFormItem>

            <ElFormItem>
              <ElButton type="primary" @click="handleChangePassword">
                修改密码
              </ElButton>
              <ElButton>取消</ElButton>
            </ElFormItem>
          </ElForm>
        </ElTabPane>

        <!-- 心理健康档案 -->
        <ElTabPane label="心理健康档案" name="archive">
          <div class="archive-container">
            <!-- 测评历史 -->
            <div class="archive-section">
              <div class="section-header">
                <span class="section-title">测评历史</span>
                <ElTag>共 {{ assessmentHistory.length }} 次测评</ElTag>
              </div>
              <ElTable :data="assessmentHistory" stripe>
                <ElTableColumn prop="date" label="测评时间" width="180" />
                <ElTableColumn prop="scaleName" label="量表名称" min-width="200" />
                <ElTableColumn prop="score" label="总分" width="100" align="center" />
                <ElTableColumn prop="riskLevel" label="风险等级" width="120" align="center">
                  <template #default="{ row }">
                    <ElTag :type="getRiskLevelType(row.riskLevel)" size="small">
                      {{ row.riskLevel }}
                    </ElTag>
                  </template>
                </ElTableColumn>
                <ElTableColumn label="操作" width="120" align="center">
                  <template #default="{ row }">
                    <ElButton type="primary" link @click="viewReport(row.id)">
                      查看报告
                    </ElButton>
                  </template>
                </ElTableColumn>
              </ElTable>
            </div>

            <!-- 干预记录 -->
            <div class="archive-section">
              <div class="section-header">
                <span class="section-title">干预记录</span>
                <ElTag>共 {{ interventionRecords.length }} 次干预</ElTag>
              </div>
              <ElTable :data="interventionRecords" stripe>
                <ElTableColumn prop="date" label="干预时间" width="180" />
                <ElTableColumn prop="type" label="干预类型" width="120" />
                <ElTableColumn prop="counselor" label="咨询师" width="120" />
                <ElTableColumn prop="topic" label="主题" min-width="150" />
                <ElTableColumn prop="duration" label="时长" width="100" align="center" />
                <ElTableColumn label="操作" width="120" align="center">
                  <template #default="{ row }">
                    <ElButton type="primary" link @click="viewRecord(row.id)">
                      查看详情
                    </ElButton>
                  </template>
                </ElTableColumn>
              </ElTable>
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
</style>
