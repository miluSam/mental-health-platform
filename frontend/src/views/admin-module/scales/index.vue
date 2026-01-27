<script setup lang="tsx">
import { ref } from 'vue';
import { ElButton, ElMessage, ElMessageBox, ElPopconfirm, ElTag } from 'element-plus';
import { fetchScaleList, deleteScale, setScalePublic, setScaleActive } from '@/service/api';
import { useTableOperate, useUIPaginatedTable, defaultTransform } from '@/hooks/common/table';
import ScaleDrawer from './modules/scale-drawer.vue';

defineOptions({ name: 'AdminScaleManage' });

const searchParams = ref({
  page: 1,
  size: 10,
  category: '' as string,
  isPublic: '' as boolean | string,
  isActive: '' as boolean | string,
  keyword: ''
});

const categoryMap: Record<string, string> = {
  EMOTION: '情绪类',
  STRESS: '压力类',
  INTERPERSONAL: '人际关系',
  ACADEMIC: '学业类',
  PERSONALITY: '人格类',
  OTHER: '其他'
};

const { columns, columnChecks, data, getData, getDataByPage, loading, mobilePagination } = useUIPaginatedTable({
  paginationProps: {
    currentPage: searchParams.value.page,
    pageSize: searchParams.value.size
  },
  api: () => fetchScaleList(searchParams.value),
  transform: response => defaultTransform(response),
  onPaginationParamsChange: params => {
    searchParams.value.page = params.currentPage;
    searchParams.value.size = params.pageSize;
  },
  columns: () => [
    { prop: 'index', type: 'index', label: '序号', width: 64 },
    { prop: 'name', label: '量表名称', minWidth: 180 },
    { prop: 'code', label: '编码', width: 100 },
    {
      prop: 'category',
      label: '分类',
      width: 100,
      formatter: row => categoryMap[row.category] || row.category
    },
    { prop: 'totalQuestions', label: '题目数', width: 80, align: 'center' },
    { prop: 'estimatedTime', label: '时长(分)', width: 80, align: 'center' },
    {
      prop: 'isActive',
      label: '启用',
      width: 80,
      align: 'center',
      formatter: row => (
        <ElTag type={row.isActive ? 'success' : 'info'}>{row.isActive ? '是' : '否'}</ElTag>
      )
    },
    {
      prop: 'isPublic',
      label: '开放',
      width: 80,
      align: 'center',
      formatter: row => (
        <ElTag type={row.isPublic ? 'success' : 'info'}>{row.isPublic ? '是' : '否'}</ElTag>
      )
    },
    {
      prop: 'createdTime',
      label: '创建时间',
      width: 160,
      formatter: row => row.createdTime?.substring(0, 16)
    },
    {
      prop: 'operate',
      label: '操作',
      width: 260,
      align: 'center',
      fixed: 'right',
      formatter: row => (
        <div class="flex-center gap-4px">
          <ElButton type="primary" link size="small" onClick={() => handleEdit(row.id)}>
            编辑
          </ElButton>
          <ElButton
            type={row.isPublic ? 'warning' : 'success'}
            link
            size="small"
            onClick={() => handleTogglePublic(row.id, !row.isPublic)}
          >
            {row.isPublic ? '关闭' : '开放'}
          </ElButton>
          <ElButton
            type={row.isActive ? 'warning' : 'success'}
            link
            size="small"
            onClick={() => handleToggleActive(row.id, !row.isActive)}
          >
            {row.isActive ? '禁用' : '启用'}
          </ElButton>
          <ElPopconfirm title="确定删除该量表吗？" onConfirm={() => handleDelete(row.id)}>
            {{
              reference: () => (
                <ElButton type="danger" link size="small">
                  删除
                </ElButton>
              )
            }}
          </ElPopconfirm>
        </div>
      )
    }
  ]
});

const drawerVisible = ref(false);
const operateType = ref<'add' | 'edit'>('add');
const editingId = ref<number | null>(null);

function handleAdd() {
  operateType.value = 'add';
  editingId.value = null;
  drawerVisible.value = true;
}

function handleEdit(id: number) {
  operateType.value = 'edit';
  editingId.value = id;
  drawerVisible.value = true;
}

async function handleDelete(id: number) {
  const { error } = await deleteScale(id);
  if (!error) {
    ElMessage.success('删除成功');
    getData();
  }
}

async function handleTogglePublic(id: number, isPublic: boolean) {
  const { error } = await setScalePublic(id, isPublic);
  if (!error) {
    ElMessage.success(isPublic ? '已对学生开放' : '已关闭开放');
    getData();
  }
}

async function handleToggleActive(id: number, isActive: boolean) {
  const { error } = await setScaleActive(id, isActive);
  if (!error) {
    ElMessage.success(isActive ? '已启用' : '已禁用');
    getData();
  }
}

function resetSearchParams() {
  searchParams.value = {
    page: 1,
    size: 10,
    category: '',
    isPublic: '',
    isActive: '',
    keyword: ''
  };
}
</script>

<template>
  <div class="min-h-500px flex-col-stretch gap-16px overflow-hidden lt-sm:overflow-auto">
    <!-- 搜索区域 -->
    <ElCard>
      <ElForm :model="searchParams" label-width="80px">
        <ElRow :gutter="20">
          <ElCol :xs="24" :sm="12" :md="8" :lg="6">
            <ElFormItem label="关键词">
              <ElInput v-model="searchParams.keyword" placeholder="量表名称/编码" clearable @keyup.enter="getDataByPage" />
            </ElFormItem>
          </ElCol>
          <ElCol :xs="24" :sm="12" :md="8" :lg="6">
            <ElFormItem label="分类">
              <ElSelect v-model="searchParams.category" placeholder="请选择" clearable class="w-full">
                <ElOption label="全部" value="" />
                <ElOption label="情绪类" value="EMOTION" />
                <ElOption label="压力类" value="STRESS" />
                <ElOption label="人际关系" value="INTERPERSONAL" />
                <ElOption label="学业类" value="ACADEMIC" />
                <ElOption label="人格类" value="PERSONALITY" />
                <ElOption label="其他" value="OTHER" />
              </ElSelect>
            </ElFormItem>
          </ElCol>
          <ElCol :xs="24" :sm="12" :md="8" :lg="6">
            <ElFormItem label="状态">
              <ElSelect v-model="searchParams.isActive" placeholder="请选择" clearable class="w-full">
                <ElOption label="全部" value="" />
                <ElOption label="已启用" :value="true" />
                <ElOption label="已禁用" :value="false" />
              </ElSelect>
            </ElFormItem>
          </ElCol>
          <ElCol :xs="24" :sm="12" :md="8" :lg="6">
            <ElFormItem>
              <ElButton type="primary" @click="getDataByPage">搜索</ElButton>
              <ElButton @click="resetSearchParams">重置</ElButton>
            </ElFormItem>
          </ElCol>
        </ElRow>
      </ElForm>
    </ElCard>

    <!-- 表格区域 -->
    <ElCard class="card-wrapper sm:flex-1-hidden" body-class="ht50">
      <template #header>
        <div class="flex items-center justify-between">
          <p>量表管理</p>
          <div class="flex gap-8px">
            <ElButton type="primary" @click="handleAdd">
              <template #icon><icon-mdi-plus /></template>
              新增量表
            </ElButton>
            <TableHeaderOperation v-model:columns="columnChecks" :loading="loading" :show-add="false" :show-delete="false" @refresh="getData" />
          </div>
        </div>
      </template>
      <div class="h-[calc(100%-50px)]">
        <ElTable v-loading="loading" height="100%" border class="sm:h-full" :data="data" row-key="id">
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
    </ElCard>

    <ScaleDrawer v-model:visible="drawerVisible" :operate-type="operateType" :scale-id="editingId" @submitted="getData" />
  </div>
</template>

<style lang="scss" scoped>
:deep(.el-card) {
  .ht50 {
    height: calc(100% - 50px);
  }
}
</style>
