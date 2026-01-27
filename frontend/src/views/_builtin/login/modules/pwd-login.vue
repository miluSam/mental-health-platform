<script setup lang="ts">
import { computed, ref } from 'vue';
import { Lock, User } from '@element-plus/icons-vue';
import { loginModuleRecord } from '@/constants/app';
import { useAuthStore } from '@/store/modules/auth';
import { useRouterPush } from '@/hooks/common/router';
import { useForm, useFormRules } from '@/hooks/common/form';
import { $t } from '@/locales';

defineOptions({ name: 'PwdLogin' });

const authStore = useAuthStore();
const { toggleLoginModule } = useRouterPush();
const { formRef, validate } = useForm();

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

const rules = computed<Record<keyof FormModel, App.Global.FormRule[]>>(() => {
  const { formRules } = useFormRules();

  // 根据用户类型设置不同的用户名验证规则
  let userNameRules: App.Global.FormRule[];

  if (model.value.userType === 'STUDENT') {
    // 学生：学号验证（通常是数字）
    userNameRules = [
      { required: true, message: '请输入学号', trigger: 'blur' },
      { pattern: /^[0-9]+$/, message: '学号格式不正确', trigger: 'blur' }
    ];
  } else if (model.value.userType === 'TEACHER') {
    // 教师：工号验证（通常是数字或字母数字组合）
    userNameRules = [
      { required: true, message: '请输入工号', trigger: 'blur' },
      { pattern: /^[a-zA-Z0-9]+$/, message: '工号格式不正确', trigger: 'blur' }
    ];
  } else {
    // 管理员：用户名验证（字母数字下划线）
    userNameRules = [
      { required: true, message: '请输入用户名', trigger: 'blur' },
      { pattern: /^[a-zA-Z0-9_]{4,20}$/, message: '用户名为4-20位字母、数字或下划线', trigger: 'blur' }
    ];
  }

  return {
    userName: userNameRules,
    password: formRules.pwd,
    userType: [{ required: true, message: '请选择身份类型', trigger: 'change' }]
  };
});

const userTypeOptions = [
  { label: '学生', value: 'STUDENT' },
  { label: '教师', value: 'TEACHER' },
  { label: '管理员', value: 'ADMIN' }
];

const usernamePlaceholder = computed(() => {
  const placeholderMap = {
    STUDENT: '请输入学号',
    TEACHER: '请输入工号',
    ADMIN: '请输入用户名'
  };
  return placeholderMap[model.value.userType];
});

async function handleSubmit() {
  await validate();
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
      <ElSelect v-model="model.userType" placeholder="请选择身份类型" style="width: 100%">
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
