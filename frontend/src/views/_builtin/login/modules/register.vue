<script setup lang="ts">
import { computed, ref } from 'vue';
import { fetchRegisterStudent, fetchRegisterTeacher } from '@/service/api';
import { useRouterPush } from '@/hooks/common/router';
import { useForm, useFormRules } from '@/hooks/common/form';
import { $t } from '@/locales';

defineOptions({ name: 'Register' });

const { toggleLoginModule } = useRouterPush();
const { formRef, validate } = useForm();

interface FormModel {
  userType: 'student' | 'teacher';
  password: string;
  confirmPassword: string;
  realName: string;
  email: string;
  phone: string;
  studentNo?: string;
  major?: string;
  grade?: string;
  college?: string;
  className?: string;
  teacherId?: string;
  department?: string;
  title?: string;
}

const model = ref<FormModel>({
  userType: 'student',
  password: '',
  confirmPassword: '',
  realName: '',
  email: '',
  phone: '',
  studentNo: '',
  major: '',
  grade: '',
  college: '',
  className: ''
});

const rules = computed<Record<string, App.Global.FormRule[]>>(() => {
  const { formRules, createConfirmPwdRule } = useFormRules();

  const baseRules = {
    userType: [{ required: true, message: '请选择用户类型' }],
    password: formRules.pwd,
    confirmPassword: createConfirmPwdRule(model.value.password),
    realName: [{ required: true, message: '请输入姓名' }],
    email: formRules.email,
    phone: formRules.phone
  };

  if (model.value.userType === 'student') {
    return {
      ...baseRules,
      studentNo: [{ required: true, message: '请输入学号' }],
      major: [{ required: true, message: '请输入专业' }],
      grade: [{ required: true, message: '请输入年级' }],
      college: [{ required: true, message: '请输入学院' }]
    };
  }
  return {
    ...baseRules,
    teacherId: [{ required: true, message: '请输入工号' }],
    department: [{ required: true, message: '请输入院系' }],
    title: [{ required: true, message: '请输入职称' }]
  };
});

const loading = ref(false);

async function handleSubmit() {
  await validate();

  loading.value = true;
  try {
    let result;

    if (model.value.userType === 'student') {
      const studentData: Api.Auth.StudentRegisterRequest = {
        username: model.value.studentNo!, // 学号作为用户名
        password: model.value.password,
        realName: model.value.realName,
        email: model.value.email || '',
        phone: model.value.phone || '',
        studentNo: model.value.studentNo!,
        major: model.value.major!,
        grade: model.value.grade!,
        college: model.value.college!,
        className: model.value.className
      };
      result = await fetchRegisterStudent(studentData);
    } else {
      const teacherData: Api.Auth.TeacherRegisterRequest = {
        username: model.value.teacherId!, // 工号作为用户名
        password: model.value.password,
        realName: model.value.realName,
        email: model.value.email || '',
        phone: model.value.phone || '',
        teacherId: model.value.teacherId!,
        department: model.value.department!,
        title: model.value.title!
      };
      result = await fetchRegisterTeacher(teacherData);
    }

    if (!result.error) {
      window.$message?.success('注册成功！请使用学号/工号登录');
      toggleLoginModule('pwd-login');
    } else {
      window.$message?.error('注册失败');
    }
  } catch (err: any) {
    window.$message?.error(err.message || '注册失败，请稍后重试');
  } finally {
    loading.value = false;
  }
}

function handleUserTypeChange() {
  // 清空特定字段
  if (model.value.userType === 'student') {
    model.value.teacherId = undefined;
    model.value.department = undefined;
    model.value.title = undefined;
    model.value.studentNo = '';
    model.value.major = '';
    model.value.grade = '';
    model.value.college = '';
    model.value.className = '';
  } else {
    model.value.studentNo = undefined;
    model.value.major = undefined;
    model.value.grade = undefined;
    model.value.college = undefined;
    model.value.className = undefined;
    model.value.teacherId = '';
    model.value.department = '';
    model.value.title = '';
  }
}
</script>

<template>
  <ElForm ref="formRef" :model="model" :rules="rules" size="large" label-width="80px" @keyup.enter="handleSubmit">
    <!-- 用户类型选择 -->
    <ElFormItem label="用户类型" prop="userType">
      <ElRadioGroup v-model="model.userType" @change="handleUserTypeChange">
        <ElRadio value="student">学生</ElRadio>
        <ElRadio value="teacher">教师</ElRadio>
      </ElRadioGroup>
    </ElFormItem>

    <!-- 基础信息 - 两列布局 -->
    <ElRow :gutter="16">
      <ElCol :span="12">
        <ElFormItem label="姓名" prop="realName">
          <ElInput v-model="model.realName" placeholder="请输入真实姓名" />
        </ElFormItem>
      </ElCol>
      <ElCol :span="12">
        <ElFormItem label="手机号" prop="phone">
          <ElInput v-model="model.phone" placeholder="请输入手机号" />
        </ElFormItem>
      </ElCol>
    </ElRow>

    <ElRow :gutter="16">
      <ElCol :span="12">
        <ElFormItem label="邮箱" prop="email">
          <ElInput v-model="model.email" placeholder="请输入邮箱" />
        </ElFormItem>
      </ElCol>
      <ElCol :span="12">
        <ElFormItem label="密码" prop="password">
          <ElInput v-model="model.password" type="password" show-password placeholder="字母+数字，6-20位" />
        </ElFormItem>
      </ElCol>
    </ElRow>

    <ElFormItem label="确认密码" prop="confirmPassword">
      <ElInput v-model="model.confirmPassword" type="password" show-password placeholder="请再次输入密码" />
    </ElFormItem>

    <!-- 学生特有字段 - 两列布局 -->
    <template v-if="model.userType === 'student'">
      <ElRow :gutter="16">
        <ElCol :span="12">
          <ElFormItem label="学号" prop="studentNo">
            <ElInput v-model="model.studentNo" placeholder="请输入学号" />
          </ElFormItem>
        </ElCol>
        <ElCol :span="12">
          <ElFormItem label="学院" prop="college">
            <ElInput v-model="model.college" placeholder="请输入学院" />
          </ElFormItem>
        </ElCol>
      </ElRow>

      <ElRow :gutter="16">
        <ElCol :span="12">
          <ElFormItem label="专业" prop="major">
            <ElInput v-model="model.major" placeholder="请输入专业" />
          </ElFormItem>
        </ElCol>
        <ElCol :span="12">
          <ElFormItem label="年级" prop="grade">
            <ElInput v-model="model.grade" placeholder="如：2022" />
          </ElFormItem>
        </ElCol>
      </ElRow>

      <ElFormItem label="班级" prop="className">
        <ElInput v-model="model.className" placeholder="请输入班级（选填）" />
      </ElFormItem>
    </template>

    <!-- 教师特有字段 - 两列布局 -->
    <template v-if="model.userType === 'teacher'">
      <ElRow :gutter="16">
        <ElCol :span="12">
          <ElFormItem label="工号" prop="teacherId">
            <ElInput v-model="model.teacherId" placeholder="请输入工号" />
          </ElFormItem>
        </ElCol>
        <ElCol :span="12">
          <ElFormItem label="院系" prop="department">
            <ElInput v-model="model.department" placeholder="请输入院系" />
          </ElFormItem>
        </ElCol>
      </ElRow>

      <ElFormItem label="职称" prop="title">
        <ElInput v-model="model.title" placeholder="请输入职称" />
      </ElFormItem>
    </template>

    <!-- 按钮 -->
    <ElSpace direction="vertical" :size="18" fill class="w-full">
      <ElButton type="primary" size="large" round block :loading="loading" @click="handleSubmit">
        {{ $t('common.confirm') }}
      </ElButton>
      <ElButton size="large" round block @click="toggleLoginModule('pwd-login')">
        {{ $t('page.login.common.back') }}
      </ElButton>
    </ElSpace>
  </ElForm>
</template>

<style scoped>
/* 优化表单间距 */
:deep(.el-form-item) {
  margin-bottom: 18px;
}

:deep(.el-row) {
  margin-bottom: 0;
}
</style>
