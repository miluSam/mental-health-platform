<script setup lang="ts">
import { computed } from 'vue';

defineOptions({ name: 'UserSearch' });

interface Emits {
  (e: 'reset'): void;
  (e: 'search'): void;
}

const emit = defineEmits<Emits>();

const model = defineModel<Api.Admin.UserSearchParams>('model', { required: true });

const userTypeOptions = [
  { label: '全部', value: '' },
  { label: '学生', value: 'STUDENT' },
  { label: '教师', value: 'TEACHER' },
  { label: '管理员', value: 'ADMIN' }
];

const statusOptions = [
  { label: '全部', value: '' },
  { label: '正常', value: 'ACTIVE' },
  { label: '未激活', value: 'INACTIVE' },
  { label: '已禁用', value: 'LOCKED' }
];

function reset() {
  emit('reset');
}

function search() {
  emit('search');
}
</script>

<template>
  <ElCard>
    <ElForm :model="model" label-width="80px" class="search-form">
      <ElRow :gutter="20">
        <ElCol :xs="24" :sm="12" :md="8" :lg="6">
          <ElFormItem label="关键词">
            <ElInput v-model="model.keyword" placeholder="用户名/姓名/手机号" clearable @keyup.enter="search" />
          </ElFormItem>
        </ElCol>
        <ElCol :xs="24" :sm="12" :md="8" :lg="6">
          <ElFormItem label="用户类型">
            <ElSelect v-model="model.userType" placeholder="请选择" clearable class="w-full">
              <ElOption
                v-for="item in userTypeOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </ElSelect>
          </ElFormItem>
        </ElCol>
        <ElCol :xs="24" :sm="12" :md="8" :lg="6">
          <ElFormItem label="状态">
            <ElSelect v-model="model.status" placeholder="请选择" clearable class="w-full">
              <ElOption
                v-for="item in statusOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </ElSelect>
          </ElFormItem>
        </ElCol>
        <ElCol :xs="24" :sm="12" :md="8" :lg="6">
          <ElFormItem>
            <ElButton type="primary" @click="search">
              <template #icon>
                <icon-mdi-magnify />
              </template>
              搜索
            </ElButton>
            <ElButton @click="reset">
              <template #icon>
                <icon-mdi-refresh />
              </template>
              重置
            </ElButton>
          </ElFormItem>
        </ElCol>
      </ElRow>
    </ElForm>
  </ElCard>
</template>

<style scoped>
.search-form :deep(.el-form-item) {
  margin-bottom: 12px;
}
</style>
