<script setup lang="ts">
import { computed, ref } from 'vue';
import { Lock, User } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import { useAuthStore } from '@/store/modules/auth';
import { useRouterPush } from '@/hooks/common/router';
import { $t } from '@/locales';

defineOptions({ name: 'PwdLogin' });

const authStore = useAuthStore();
const { toggleLoginModule } = useRouterPush();
const formRef = ref<FormInstance>();

interface FormModel {
  userName: string;
  password: string;
  userType: Api.Auth.UserType;
}

const model = ref<FormModel>({
  userName: '',
  password: '',
  userType: 'STUDENT'
});

const rules = {
  userName: [{ required: true, message: '请输入用户名/学号/工号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  userType: [{ required: true, message: '请选择身份类型', trigger: 'change' }]
};

const userTypeOptions = [
  { label: '学生', value: 'STUDENT' },
  { label: '教师', value: 'TEACHER' },
  { label: '管理员', value: 'ADMIN' }
];

const usernamePlaceholder = computed(() => {
  const placeholderMap = {
    STUDENT: '请输入用户名或学号',
    TEACHER: '请输入用户名或工号',
    ADMIN: '请输入用户名'
  };
  return placeholderMap[model.value.userType];
});

async function handleSubmit() {
  if (!formRef.value) return;
  
  try {
    await formRef.value.validate();
  } catch {
    return;
  }
  
  const loginData: Api.Auth.LoginRequest = {
    username: model.value.userName,
    password: model.value.password,
    userType: model.value.userType
  };
  await authStore.login(loginData);
}
</script>

<template>
  <ElForm ref="formRef" :model="model" :rules="rules" size="large" :show-label="false" @keyup.enter="handleSubmit">
    <ElFormItem prop="userType">
      <ElSelect v-model="model.userType" placeholder="请选择身份类型" class="w-full">
        <ElOption v-for="item in userTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
      </ElSelect>
    </ElFormItem>
    <ElFormItem prop="userName">
      <ElInput v-model="model.userName" :placeholder="usernamePlaceholder">
        <template #prefix>
          <ElIcon><User /></ElIcon>
        </template>
      </ElInput>
    </ElFormItem>
    <ElFormItem prop="password">
      <ElInput
        v-model="model.password"
        type="password"
        show-password
        :placeholder="$t('page.login.common.passwordPlaceholder')"
      >
        <template #prefix>
          <ElIcon><Lock /></ElIcon>
        </template>
      </ElInput>
    </ElFormItem>
    <ElSpace direction="vertical" :size="24" class="w-full" fill>
      <ElButton type="primary" size="large" round block :loading="authStore.loginLoading" @click="handleSubmit">
        {{ $t('common.confirm') }}
      </ElButton>
      <div class="flex-y-center justify-center">
        <ElButton text @click="toggleLoginModule('register')">还没有账号？立即注册</ElButton>
      </div>
    </ElSpace>
  </ElForm>
</template>

<style scoped></style>
