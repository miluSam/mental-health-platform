<script setup lang="ts">
import { ref } from 'vue';
import { ElMessage } from 'element-plus';

defineOptions({ name: 'AdminSystem' });

const activeTab = ref('account');

// 账户信息
const accountForm = ref({
  username: 'admin',
  email: 'admin@example.com',
  phone: '138****1234',
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
});

// 系统公告
const announcements = ref([
  {
    id: 1,
    title: '关于开展2024年春季心理健康测评的通知',
    type: 'notice',
    content: '各位同学：为全面了解学生心理健康状况...',
    status: 'published',
    publishTime: '2024-01-20 10:00',
    views: 1234
  },
  {
    id: 2,
    title: '心理咨询预约系统升级公告',
    type: 'system',
    content: '系统将于本周六进行升级维护...',
    status: 'draft',
    publishTime: null,
    views: 0
  }
]);

const announcementDialogVisible = ref(false);
const announcementForm = ref({
  title: '',
  type: 'notice',
  content: ''
});

// 科普资源
const resources = ref([
  {
    id: 1,
    title: '如何应对考试焦虑',
    category: '情绪管理',
    type: 'article',
    author: '张老师',
    views: 856,
    createTime: '2024-01-15'
  },
  {
    id: 2,
    title: '大学生人际交往技巧',
    category: '人际关系',
    type: 'video',
    author: '李老师',
    views: 623,
    createTime: '2024-01-10'
  }
]);

const resourceDialogVisible = ref(false);

// 预约规则
const appointmentRules = ref({
  maxDailyAppointments: 10,
  appointmentDuration: 60,
  advanceBookingDays: 7,
  cancelDeadlineHours: 24,
  workingDays: ['周一', '周二', '周三', '周四', '周五'],
  workingHours: { start: '09:00', end: '17:00' }
});

// 测评周期
const assessmentCycle = ref({
  enabled: true,
  frequency: 'semester',
  reminderDays: 7,
  mandatoryScales: ['SCL-90', 'SDS']
});

const announcementTypes = [
  { label: '系统通知', value: 'notice' },
  { label: '系统公告', value: 'system' },
  { label: '政策更新', value: 'policy' }
];

function handleUpdateAccount() {
  ElMessage.success('账户信息更新成功');
}

function handleChangePassword() {
  if (accountForm.value.newPassword !== accountForm.value.confirmPassword) {
    ElMessage.error('两次输入的密码不一致');
    return;
  }
  ElMessage.success('密码修改成功');
  accountForm.value.oldPassword = '';
  accountForm.value.newPassword = '';
  accountForm.value.confirmPassword = '';
}

function handleAddAnnouncement() {
  announcementForm.value = { title: '', type: 'notice', content: '' };
  announcementDialogVisible.value = true;
}

function handlePublishAnnouncement(row: any) {
  row.status = 'published';
  row.publishTime = new Date().toLocaleString();
  ElMessage.success('公告已发布');
}

function handleAddResource() {
  resourceDialogVisible.value = true;
}

function handleSaveRules() {
  ElMessage.success('预约规则保存成功');
}

function handleSaveCycle() {
  ElMessage.success('测评周期设置成功');
}
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">系统管理</h2>
      <p class="page-desc">管理系统设置、公告发布和资源维护</p>
    </div>
    
    <ElCard class="mt-4">
      <ElTabs v-model="activeTab">
        <!-- 账户管理 -->
        <ElTabPane label="账户管理" name="account">
          <div class="tab-content">
            <ElForm :model="accountForm" label-width="120px" style="max-width: 600px">
              <h3 class="section-title">基本信息</h3>
              <ElFormItem label="用户名">
                <ElInput v-model="accountForm.username" disabled />
              </ElFormItem>
              <ElFormItem label="邮箱">
                <ElInput v-model="accountForm.email" />
              </ElFormItem>
              <ElFormItem label="手机号">
                <ElInput v-model="accountForm.phone" />
              </ElFormItem>
              <ElFormItem>
                <ElButton type="primary" @click="handleUpdateAccount">
                  更新信息
                </ElButton>
              </ElFormItem>
              
              <ElDivider />
              
              <h3 class="section-title">修改密码</h3>
              <ElFormItem label="原密码">
                <ElInput v-model="accountForm.oldPassword" type="password" show-password />
              </ElFormItem>
              <ElFormItem label="新密码">
                <ElInput v-model="accountForm.newPassword" type="password" show-password />
              </ElFormItem>
              <ElFormItem label="确认密码">
                <ElInput v-model="accountForm.confirmPassword" type="password" show-password />
              </ElFormItem>
              <ElFormItem>
                <ElButton type="primary" @click="handleChangePassword">
                  修改密码
                </ElButton>
              </ElFormItem>
            </ElForm>
          </div>
        </ElTabPane>
        
        <!-- 系统公告 -->
        <ElTabPane label="系统公告" name="announcement">
          <div class="tab-content">
            <div class="mb-4">
              <ElButton type="primary" @click="handleAddAnnouncement">
                <i class="i-carbon-add mr-1" />
                发布公告
              </ElButton>
            </div>
            <ElTable :data="announcements" stripe>
              <ElTableColumn prop="title" label="标题" min-width="200" />
              <ElTableColumn prop="type" label="类型" width="120">
                <template #default="{ row }">
                  <ElTag>{{ announcementTypes.find(t => t.value === row.type)?.label }}</ElTag>
                </template>
              </ElTableColumn>
              <ElTableColumn label="状态" width="100">
                <template #default="{ row }">
                  <ElTag :type="row.status === 'published' ? 'success' : 'info'">
                    {{ row.status === 'published' ? '已发布' : '草稿' }}
                  </ElTag>
                </template>
              </ElTableColumn>
              <ElTableColumn prop="publishTime" label="发布时间" width="160" />
              <ElTableColumn prop="views" label="浏览量" width="100" />
              <ElTableColumn label="操作" width="200">
                <template #default="{ row }">
                  <ElSpace>
                    <ElButton v-if="row.status === 'draft'" type="success" link @click="handlePublishAnnouncement(row)">
                      发布
                    </ElButton>
                    <ElButton type="primary" link>编辑</ElButton>
                    <ElButton type="danger" link>删除</ElButton>
                  </ElSpace>
                </template>
              </ElTableColumn>
            </ElTable>
          </div>
        </ElTabPane>
        
        <!-- 科普资源 -->
        <ElTabPane label="科普资源" name="resource">
          <div class="tab-content">
            <div class="mb-4">
              <ElButton type="primary" @click="handleAddResource">
                <i class="i-carbon-add mr-1" />
                添加资源
              </ElButton>
            </div>
            <ElTable :data="resources" stripe>
              <ElTableColumn prop="title" label="标题" min-width="200" />
              <ElTableColumn prop="category" label="分类" width="120" />
              <ElTableColumn prop="type" label="类型" width="100">
                <template #default="{ row }">
                  <ElTag :type="row.type === 'article' ? 'primary' : 'success'">
                    {{ row.type === 'article' ? '文章' : '视频' }}
                  </ElTag>
                </template>
              </ElTableColumn>
              <ElTableColumn prop="author" label="作者" width="100" />
              <ElTableColumn prop="views" label="浏览量" width="100" />
              <ElTableColumn prop="createTime" label="创建时间" width="120" />
              <ElTableColumn label="操作" width="150">
                <template #default>
                  <ElSpace>
                    <ElButton type="primary" link>编辑</ElButton>
                    <ElButton type="danger" link>删除</ElButton>
                  </ElSpace>
                </template>
              </ElTableColumn>
            </ElTable>
          </div>
        </ElTabPane>
        
        <!-- 预约规则 -->
        <ElTabPane label="预约规则" name="appointment">
          <div class="tab-content">
            <ElForm :model="appointmentRules" label-width="150px" style="max-width: 600px">
              <ElFormItem label="每日最大预约数">
                <ElInputNumber v-model="appointmentRules.maxDailyAppointments" :min="1" :max="50" />
              </ElFormItem>
              <ElFormItem label="单次咨询时长">
                <ElInputNumber v-model="appointmentRules.appointmentDuration" :min="30" :max="120" />
                <span class="ml-2 text-gray-500">分钟</span>
              </ElFormItem>
              <ElFormItem label="提前预约天数">
                <ElInputNumber v-model="appointmentRules.advanceBookingDays" :min="1" :max="30" />
                <span class="ml-2 text-gray-500">天</span>
              </ElFormItem>
              <ElFormItem label="取消截止时间">
                <ElInputNumber v-model="appointmentRules.cancelDeadlineHours" :min="1" :max="72" />
                <span class="ml-2 text-gray-500">小时前</span>
              </ElFormItem>
              <ElFormItem label="工作时间">
                <div class="flex gap-2 items-center">
                  <ElTimePicker v-model="appointmentRules.workingHours.start" placeholder="开始时间" />
                  <span>至</span>
                  <ElTimePicker v-model="appointmentRules.workingHours.end" placeholder="结束时间" />
                </div>
              </ElFormItem>
              <ElFormItem>
                <ElButton type="primary" @click="handleSaveRules">
                  保存设置
                </ElButton>
              </ElFormItem>
            </ElForm>
          </div>
        </ElTabPane>
        
        <!-- 测评周期 -->
        <ElTabPane label="测评周期" name="cycle">
          <div class="tab-content">
            <ElForm :model="assessmentCycle" label-width="150px" style="max-width: 600px">
              <ElFormItem label="启用定期测评">
                <ElSwitch v-model="assessmentCycle.enabled" />
              </ElFormItem>
              <ElFormItem label="测评频率">
                <ElSelect v-model="assessmentCycle.frequency">
                  <ElOption label="每学期" value="semester" />
                  <ElOption label="每月" value="month" />
                  <ElOption label="每季度" value="quarter" />
                </ElSelect>
              </ElFormItem>
              <ElFormItem label="提前提醒天数">
                <ElInputNumber v-model="assessmentCycle.reminderDays" :min="1" :max="30" />
                <span class="ml-2 text-gray-500">天</span>
              </ElFormItem>
              <ElFormItem label="必测量表">
                <ElCheckboxGroup v-model="assessmentCycle.mandatoryScales">
                  <ElCheckbox label="SCL-90" />
                  <ElCheckbox label="SDS" />
                  <ElCheckbox label="SAS" />
                </ElCheckboxGroup>
              </ElFormItem>
              <ElFormItem>
                <ElButton type="primary" @click="handleSaveCycle">
                  保存设置
                </ElButton>
              </ElFormItem>
            </ElForm>
          </div>
        </ElTabPane>
      </ElTabs>
    </ElCard>
    
    <!-- 公告对话框 -->
    <ElDialog v-model="announcementDialogVisible" title="发布公告" width="700px">
      <ElForm :model="announcementForm" label-width="100px">
        <ElFormItem label="公告标题" required>
          <ElInput v-model="announcementForm.title" placeholder="请输入公告标题" />
        </ElFormItem>
        <ElFormItem label="公告类型" required>
          <ElSelect v-model="announcementForm.type" class="w-full">
            <ElOption v-for="type in announcementTypes" :key="type.value" :label="type.label" :value="type.value" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="公告内容" required>
          <ElInput 
            v-model="announcementForm.content" 
            type="textarea" 
            :rows="8"
            placeholder="请输入公告内容"
          />
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="announcementDialogVisible = false">取消</ElButton>
        <ElButton type="primary">发布</ElButton>
      </template>
    </ElDialog>
  </div>
</template>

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

.tab-content {
  padding: 20px 0;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #333;
}
</style>
