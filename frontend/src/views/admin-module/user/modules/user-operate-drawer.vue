<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import { fetchUserDetail } from '@/service/api';

defineOptions({ name: 'UserOperateDrawer' });

interface Props {
  operateType: 'add' | 'edit';
  rowData?: Api.Admin.UserVO | null;
}

const props = defineProps<Props>();

const visible = defineModel<boolean>('visible', { default: false });

const userDetail = ref<Api.Admin.UserVO | null>(null);
const loading = ref(false);

const title = computed(() => {
  return props.operateType === 'edit' ? '用户详情' : '新增用户';
});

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

watch(
  () => visible.value,
  async val => {
    if (val && props.rowData?.id) {
      loading.value = true;
      const { data, error } = await fetchUserDetail(props.rowData.id);
      if (!error && data) {
        userDetail.value = data;
      }
      loading.value = false;
    } else {
      userDetail.value = null;
    }
  }
);
</script>

<template>
  <ElDrawer v-model="visible" :title="title" size="500px">
    <div v-loading="loading">
      <template v-if="userDetail">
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

        <!-- 学生信息 -->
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

        <!-- 教师信息 -->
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
