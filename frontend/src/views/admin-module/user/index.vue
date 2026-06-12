<script setup lang="tsx">
import { ref } from 'vue';
import { ElButton, ElMessage, ElMessageBox, ElPopconfirm, ElTag } from 'element-plus';
import { fetchUserList, resetUserPassword, enableUser, disableUser, exportUsers, deleteUser } from '@/service/api';
import { useTableOperate, useUIPaginatedTable, defaultTransform } from '@/hooks/common/table';
import { $t } from '@/locales';
import UserOperateDrawer from './modules/user-operate-drawer.vue';
import UserSearch from './modules/user-search.vue';

defineOptions({ name: 'AdminUserManage' });

const searchParams = ref(getInitSearchParams());

function getInitSearchParams(): Api.Admin.UserSearchParams {
  return {
    page: 1,
    size: 10,
    status: undefined,
    userType: undefined,
    keyword: undefined
  };
}

const userTypeMap: Record<string, { label: string; type: 'primary' | 'success' | 'warning' }> = {
  STUDENT: { label: '学生', type: 'primary' },
  TEACHER: { label: '教师', type: 'success' },
  ADMIN: { label: '管理员', type: 'warning' }
};

const statusMap: Record<string, { label: string; type: 'success' | 'info' | 'danger' }> = {
  ACTIVE: { label: '正常', type: 'success' },
  INACTIVE: { label: '未激活', type: 'info' },
  LOCKED: { label: '已禁用', type: 'danger' }
};

const { columns, columnChecks, data, getData, getDataByPage, loading, mobilePagination } = useUIPaginatedTable({
  paginationProps: {
    currentPage: searchParams.value.page,
    pageSize: searchParams.value.size
  },
  api: () => fetchUserList(searchParams.value),
  transform: response => {
    return defaultTransform(response);
  },
  onPaginationParamsChange: params => {
    searchParams.value.page = params.currentPage;
    searchParams.value.size = params.pageSize;
  },
  columns: () => [
    { prop: 'selection', type: 'selection', width: 48 },
    { prop: 'index', type: 'index', label: '序号', width: 64 },
    { prop: 'username', label: '用户名', minWidth: 100 },
    { prop: 'realName', label: '真实姓名', minWidth: 100 },
    {
      prop: 'userType',
      label: '用户类型',
      width: 100,
      formatter: row => {
        const info = userTypeMap[row.userType];
        return info ? <ElTag type={info.type}>{info.label}</ElTag> : row.userType;
      }
    },
    { prop: 'phone', label: '手机号', width: 120 },
    { prop: 'email', label: '邮箱', minWidth: 180 },
    {
      prop: 'status',
      label: '状态',
      width: 100,
      align: 'center',
      formatter: row => {
        const info = statusMap[row.status];
        return info ? <ElTag type={info.type}>{info.label}</ElTag> : row.status;
      }
    },
    {
      prop: 'createdTime',
      label: '注册时间',
      width: 160,
      formatter: row => row.createdTime?.substring(0, 16)
    },
    {
      prop: 'operate',
      label: '操作',
      width: 280,
      align: 'center',
      fixed: 'right',
      formatter: row => (
        <div class="flex-center gap-8px">
          <ElButton type="primary" link size="small" onClick={() => handleResetPassword(row.id)}>
            重置密码
          </ElButton>
          {row.status === 'ACTIVE' ? (
            <ElPopconfirm title="确定禁用该用户吗？" onConfirm={() => handleDisable(row.id)}>
              {{
                reference: () => (
                  <ElButton type="danger" link size="small">
                    禁用
                  </ElButton>
                )
              }}
            </ElPopconfirm>
          ) : (
            <ElButton type="success" link size="small" onClick={() => handleEnable(row.id)}>
              启用
            </ElButton>
          )}
          <ElButton type="info" link size="small" onClick={() => edit(row.id)}>
            详情
          </ElButton>
          {row.userType !== 'ADMIN' && (
            <ElPopconfirm title="确定删除该用户吗？删除后不可恢复！" onConfirm={() => handleDelete(row.id)}>
              {{
                reference: () => (
                  <ElButton type="danger" link size="small">
                    删除
                  </ElButton>
                )
              }}
            </ElPopconfirm>
          )}
        </div>
      )
    }
  ]
});

const {
  drawerVisible,
  operateType,
  editingData,
  handleAdd,
  handleEdit,
  checkedRowKeys
} = useTableOperate(data, 'id', getData);

async function handleResetPassword(userId: number) {
  try {
    await ElMessageBox.confirm('确定要重置该用户的密码吗？重置后密码为：123456', '提示', {
      type: 'warning'
    });
    const { error } = await resetUserPassword(userId);
    if (!error) {
      ElMessage.success('密码重置成功');
    }
  } catch {
    // 用户取消
  }
}

async function handleEnable(userId: number) {
  const { error } = await enableUser(userId);
  if (!error) {
    ElMessage.success('用户已启用');
    getData();
  }
}

async function handleDisable(userId: number) {
  const { error } = await disableUser(userId);
  if (!error) {
    ElMessage.success('用户已禁用');
    getData();
  }
}

async function handleDelete(userId: number) {
  const { error } = await deleteUser(userId);
  if (!error) {
    ElMessage.success('用户已删除');
    getData();
  }
}

async function handleExport() {
  const { data: users, error } = await exportUsers(searchParams.value);
  if (!error && users) {
    // 简单的CSV导出
    const headers = ['用户名', '真实姓名', '用户类型', '手机号', '邮箱', '状态', '注册时间'];
    const rows = users.map(u => [
      u.username,
      u.realName,
      userTypeMap[u.userType]?.label || u.userType,
      u.phone || '',
      u.email || '',
      statusMap[u.status]?.label || u.status,
      u.createdTime || ''
    ]);
    const csv = [headers.join(','), ...rows.map(r => r.join(','))].join('\n');
    const blob = new Blob(['\ufeff' + csv], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    link.href = URL.createObjectURL(blob);
    link.download = `用户数据_${new Date().toLocaleDateString()}.csv`;
    link.click();
    ElMessage.success('导出成功');
  }
}

function resetSearchParams() {
  searchParams.value = getInitSearchParams();
}

function edit(id: number) {
  handleEdit(id);
}
</script>

<template>
  <div class="min-h-500px flex-col-stretch gap-16px overflow-hidden lt-sm:overflow-auto">
    <UserSearch v-model:model="searchParams" @reset="resetSearchParams" @search="getDataByPage" />
    <ElCard class="card-wrapper sm:flex-1-hidden" body-class="ht50">
      <template #header>
        <div class="flex items-center justify-between">
          <p>用户管理</p>
          <div class="flex gap-8px">
            <ElButton type="primary" @click="handleAdd">
              <template #icon>
                <icon-mdi-plus />
              </template>
              添加用户
            </ElButton>
            <ElButton type="success" @click="handleExport">
              <template #icon>
                <icon-mdi-download />
              </template>
              导出数据
            </ElButton>
            <TableHeaderOperation
              v-model:columns="columnChecks"
              :disabled-delete="checkedRowKeys.length === 0"
              :loading="loading"
              :show-add="false"
              :show-delete="false"
              @refresh="getData"
            />
          </div>
        </div>
      </template>
      <div class="h-[calc(100%-50px)]">
        <ElTable
          v-loading="loading"
          height="100%"
          border
          class="sm:h-full"
          :data="data"
          row-key="id"
          @selection-change="checkedRowKeys = $event"
        >
          <ElTableColumn v-for="col in columns" :key="col.prop" v-bind="col" />
        </ElTable>
      </div>
      <div class="mt-20px flex justify-end">
        <ElPagination
          v-if="mobilePagination.total"
          layout="total,prev,pager,next,sizes"
          v-bind="mobilePagination"
          @current-change="mobilePagination['current-change']"
          @size-change="mobilePagination['size-change']"
        />
      </div>
      <UserOperateDrawer
        v-model:visible="drawerVisible"
        :operate-type="operateType"
        :row-data="editingData"
        @submitted="getDataByPage"
      />
    </ElCard>
  </div>
</template>

<style lang="scss" scoped>
:deep(.el-card) {
  .ht50 {
    height: calc(100% - 50px);
  }
}
</style>
