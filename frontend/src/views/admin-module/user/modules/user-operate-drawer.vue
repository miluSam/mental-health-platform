<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import { ElMessage } from 'element-plus';
import { fetchUserDetail, createUser } from '@/service/api';

defineOptions({ name: 'UserOperateDrawer' });

interface Props {
  operateType: 'add' | 'edit';
  rowData?: Api.Admin.UserVO | null;
}

const props = defineProps<Props>();
const emit = defineEmits<{ submitted: [] }>();

const visible = defineModel<boolean>('visible', { default: false });

const userDetail = ref<Api.Admin.UserVO | null>(null);
const loading = ref(false);

// 新增用户表单
const formData = ref({
  username: '',
  password: '123456',
  realName: '',
  userType: 'STUDENT' as 'STUDENT' | 'TEACHER' | 'ADMIN',
  phone: '',
  email: '',
  // 学生信息
  studentNo: '',
  grade: '',
  college: '',
  major: '',
  className: '',
  // 教师信息
  teacherNo: '',
  title: '',
  department: '',
  isCounselor: false
});

const title = computed(() => props.operateType === 'edit' ? '用户详情' : '新增用户');

const userTypeMap: Record<string, string> = {
  STUDENT: '学生',
  TEACHER: '教师',
  ADMIN: '管理员'
};

const statusMap: Record<string, string> = {
  ACTIVE: '正常',
  INACTIVE: '未激活',
  LOCKED: '已禁用'
};


function resetForm() {
  formData.value = {
    username: '',
    password: '123456',
    realName: '',
    userType: 'STUDENT',
    phone: '',
    email: '',
    studentNo: '',
    grade: '',
    college: '',
    major: '',
    className: '',
    teacherNo: '',
    title: '',
    department: '',
    isCounselor: false
  };
}

async function handleSubmit() {
  if (!formData.value.username || !formData.value.realName) {
    ElMessage.warning('请填写用户名和真实姓名');
    return;
  }
  
  loading.value = true;
  try {
    const { error } = await createUser(formData.value);
    if (!error) {
      ElMessage.success('创建成功');
      visible.value = false;
      emit('submitted');
    }
  } finally {
    loading.value = false;
  }
}

watch(
  () => visible.value,
  async val => {
    if (val) {
      if (props.operateType === 'edit' && props.rowData?.id) {
        loading.value = true;
        const { data, error } = await fetchUserDetail(props.rowData.id);
        if (!error && data) {
          userDetail.value = data;
        }
        loading.value = false;
      } else {
        userDetail.value = null;
        resetForm();
      }
    }
  }
);
</script>

<template>
  <ElDrawer v-model="visible" :title="title" size="500px">
    <div v-loading="loading">
      <!-- 新增用户表单 -->
      <template v-if="operateType === 'add'">
        <ElForm :model="formData" label-width="100px">
          <ElFormItem label="用户名" required>
            <ElInput v-model="formData.username" placeholder="请输入用户名" />
          </ElFormItem>
          <ElFormItem label="初始密码">
            <ElInput v-model="formData.password" placeholder="默认123456" />
          </ElFormItem>
          <ElFormItem label="真实姓名" required>
            <ElInput v-model="formData.realName" placeholder="请输入真实姓名" />
          </ElFormItem>
          <ElFormItem label="用户类型">
            <ElSelect v-model="formData.userType" style="width: 100%">
              <ElOption label="学生" value="STUDENT" />
              <ElOption label="教师" value="TEACHER" />
              <ElOption label="管理员" value="ADMIN" />
            </ElSelect>
          </ElFormItem>
          <ElFormItem label="手机号">
            <ElInput v-model="formData.phone" placeholder="请输入手机号" />
          </ElFormItem>
          <ElFormItem label="邮箱">
            <ElInput v-model="formData.email" placeholder="请输入邮箱" />
          </ElFormItem>
          
          <!-- 学生信息 -->
          <template v-if="formData.userType === 'STUDENT'">
            <ElDivider>学生信息</ElDivider>
            <ElFormItem label="学号">
              <ElInput v-model="formData.studentNo" placeholder="请输入学号" />
            </ElFormItem>
            <ElFormItem label="年级">
              <ElInput v-model="formData.grade" placeholder="如：2024级" />
            </ElFormItem>
            <ElFormItem label="学院">
              <ElInput v-model="formData.college" placeholder="请输入学院" />
            </ElFormItem>
            <ElFormItem label="专业">
              <ElInput v-model="formData.major" placeholder="请输入专业" />
            </ElFormItem>
            <ElFormItem label="班级">
              <ElInput v-model="formData.className" placeholder="请输入班级" />
            </ElFormItem>
          </template>
          
          <!-- 教师信息 -->
          <template v-if="formData.userType === 'TEACHER'">
            <ElDivider>教师信息</ElDivider>
            <ElFormItem label="工号">
              <ElInput v-model="formData.teacherNo" placeholder="请输入工号" />
            </ElFormItem>
            <ElFormItem label="职称">
              <ElInput v-model="formData.title" placeholder="请输入职称" />
            </ElFormItem>
            <ElFormItem label="部门">
              <ElInput v-model="formData.department" placeholder="请输入部门" />
            </ElFormItem>
            <ElFormItem label="心理咨询师">
              <ElSwitch v-model="formData.isCounselor" />
            </ElFormItem>
          </template>
          
          <ElFormItem>
            <ElButton type="primary" @click="handleSubmit" :loading="loading">创建用户</ElButton>
            <ElButton @click="visible = false">取消</ElButton>
          </ElFormItem>
        </ElForm>
      </template>

      
      <!-- 查看详情 -->
      <template v-if="operateType === 'edit' && userDetail">
        <ElDescriptions :column="1" border>
          <ElDescriptionsItem label="用户名">{{ userDetail.username }}</ElDescriptionsItem>
          <ElDescriptionsItem label="真实姓名">{{ userDetail.realName }}</ElDescriptionsItem>
          <ElDescriptionsItem label="用户类型">
            <ElTag :type="userDetail.userType === 'STUDENT' ? 'primary' : userDetail.userType === 'TEACHER' ? 'success' : 'warning'">
              {{ userTypeMap[userDetail.userType] }}
            </ElTag>
          </ElDescriptionsItem>
          <ElDescriptionsItem label="状态">
            <ElTag :type="userDetail.status === 'ACTIVE' ? 'success' : userDetail.status === 'LOCKED' ? 'danger' : 'info'">
              {{ statusMap[userDetail.status] }}
            </ElTag>
          </ElDescriptionsItem>
          <ElDescriptionsItem label="手机号">{{ userDetail.phone || '-' }}</ElDescriptionsItem>
          <ElDescriptionsItem label="邮箱">{{ userDetail.email || '-' }}</ElDescriptionsItem>
          <ElDescriptionsItem label="最后登录">{{ userDetail.lastLoginTime || '-' }}</ElDescriptionsItem>
          <ElDescriptionsItem label="注册时间">{{ userDetail.createdTime }}</ElDescriptionsItem>
        </ElDescriptions>

        <template v-if="userDetail.userType === 'STUDENT'">
          <ElDivider>学生信息</ElDivider>
          <ElDescriptions :column="1" border>
            <ElDescriptionsItem label="学号">{{ userDetail.studentNo || '-' }}</ElDescriptionsItem>
            <ElDescriptionsItem label="年级">{{ userDetail.grade || '-' }}</ElDescriptionsItem>
            <ElDescriptionsItem label="学院">{{ userDetail.college || '-' }}</ElDescriptionsItem>
            <ElDescriptionsItem label="专业">{{ userDetail.major || '-' }}</ElDescriptionsItem>
            <ElDescriptionsItem label="班级">{{ userDetail.className || '-' }}</ElDescriptionsItem>
          </ElDescriptions>
        </template>

        <template v-if="userDetail.userType === 'TEACHER'">
          <ElDivider>教师信息</ElDivider>
          <ElDescriptions :column="1" border>
            <ElDescriptionsItem label="工号">{{ userDetail.teacherNo || '-' }}</ElDescriptionsItem>
            <ElDescriptionsItem label="职称">{{ userDetail.title || '-' }}</ElDescriptionsItem>
            <ElDescriptionsItem label="部门">{{ userDetail.department || '-' }}</ElDescriptionsItem>
            <ElDescriptionsItem label="心理咨询师">
              <ElTag :type="userDetail.isCounselor ? 'success' : 'info'">
                {{ userDetail.isCounselor ? '是' : '否' }}
              </ElTag>
            </ElDescriptionsItem>
          </ElDescriptions>
        </template>
      </template>
    </div>
  </ElDrawer>
</template>