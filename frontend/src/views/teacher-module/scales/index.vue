<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { request } from '@/service/request';

defineOptions({ name: 'TeacherScales' });

const loading = ref(false);
const scales = ref<Api.Admin.ScaleVO[]>([]);
const total = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

// 筛选条件
const filterCategory = ref('');
const filterKeyword = ref('');

// 编辑弹窗
const dialogVisible = ref(false);
const dialogTitle = ref('新增量表');
const editingId = ref<number | null>(null);
const formData = ref({
  name: '',
  code: '',
  category: 'EMOTION',
  description: '',
  instruction: '',
  applicablePopulation: '',
  estimatedTime: 15,
  isPublic: true,
  isActive: true
});

const categories = [
  { label: '情绪评估', value: 'EMOTION' },
  { label: '压力评估', value: 'STRESS' },
  { label: '人际关系', value: 'INTERPERSONAL' },
  { label: '学业适应', value: 'ACADEMIC' },
  { label: '人格特质', value: 'PERSONALITY' },
  { label: '其他', value: 'OTHER' }
];

async function loadScales() {
  loading.value = true;
  try {
    const { data, error } = await request<Api.Common.PageResult<Api.Admin.ScaleVO>>({
      url: '/teacher/scales',
      method: 'get',
      params: {
        page: currentPage.value,
        size: pageSize.value,
        category: filterCategory.value || undefined,
        keyword: filterKeyword.value || undefined
      }
    });
    if (!error && data) {
      scales.value = data.records || [];
      total.value = data.total || 0;
    }
  } finally {
    loading.value = false;
  }
}

function handleAdd() {
  editingId.value = null;
  dialogTitle.value = '新增量表';
  formData.value = {
    name: '',
    code: '',
    category: 'EMOTION',
    description: '',
    instruction: '',
    applicablePopulation: '',
    estimatedTime: 15,
    isPublic: true,
    isActive: true
  };
  dialogVisible.value = true;
}

function handleEdit(row: Api.Admin.ScaleVO) {
  editingId.value = row.id;
  dialogTitle.value = '编辑量表';
  formData.value = {
    name: row.name,
    code: row.code,
    category: row.category,
    description: row.description || '',
    instruction: row.instruction || '',
    applicablePopulation: row.applicablePopulation || '',
    estimatedTime: row.estimatedTime || 15,
    isPublic: row.isPublic,
    isActive: row.isActive
  };
  dialogVisible.value = true;
}

async function handleSave() {
  if (!formData.value.name || !formData.value.code) {
    ElMessage.warning('请填写量表名称和编码');
    return;
  }
  loading.value = true;
  try {
    if (editingId.value) {
      const { error } = await request({
        url: `/teacher/scales/${editingId.value}`,
        method: 'put',
        data: formData.value
      });
      if (!error) {
        ElMessage.success('更新成功');
        dialogVisible.value = false;
        loadScales();
      }
    } else {
      const { error } = await request({
        url: '/teacher/scales',
        method: 'post',
        data: formData.value
      });
      if (!error) {
        ElMessage.success('创建成功');
        dialogVisible.value = false;
        loadScales();
      }
    }
  } finally {
    loading.value = false;
  }
}

async function handleDelete(row: Api.Admin.ScaleVO) {
  try {
    await ElMessageBox.confirm('确定要删除该量表吗？', '提示', { type: 'warning' });
    const { error } = await request({
      url: `/teacher/scales/${row.id}`,
      method: 'delete'
    });
    if (!error) {
      ElMessage.success('删除成功');
      loadScales();
    }
  } catch {}
}

async function handleTogglePublic(row: Api.Admin.ScaleVO) {
  const { error } = await request({
    url: `/teacher/scales/${row.id}/public`,
    method: 'put',
    params: { isPublic: !row.isPublic }
  });
  if (!error) {
    ElMessage.success(row.isPublic ? '已关闭对学生开放' : '已对学生开放');
    loadScales();
  }
}

async function handleToggleActive(row: Api.Admin.ScaleVO) {
  const { error } = await request({
    url: `/teacher/scales/${row.id}/active`,
    method: 'put',
    params: { isActive: !row.isActive }
  });
  if (!error) {
    ElMessage.success(row.isActive ? '已禁用' : '已启用');
    loadScales();
  }
}

function handlePageChange(page: number) {
  currentPage.value = page;
  loadScales();
}

function getCategoryText(category: string) {
  const item = categories.find(c => c.value === category);
  return item?.label || category;
}

onMounted(() => {
  loadScales();
});
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">量表管理</h2>
      <p class="page-desc">管理心理测评量表</p>
    </div>
    
    <ElCard class="mt-4">
      <div class="flex justify-between items-center mb-4">
        <div class="flex gap-4">
          <ElSelect v-model="filterCategory" placeholder="分类" clearable @change="loadScales" style="width: 140px">
            <ElOption v-for="c in categories" :key="c.value" :label="c.label" :value="c.value" />
          </ElSelect>
          <ElInput v-model="filterKeyword" placeholder="搜索量表" clearable @clear="loadScales" @keyup.enter="loadScales" style="width: 200px">
            <template #prefix><i class="i-carbon-search" /></template>
          </ElInput>
        </div>
        <ElButton type="primary" @click="handleAdd">
          <i class="i-carbon-add mr-1" />新增量表
        </ElButton>
      </div>
      
      <ElTable :data="scales" v-loading="loading" stripe>
        <ElTableColumn prop="name" label="量表名称" min-width="200" />
        <ElTableColumn prop="code" label="编码" width="120" />
        <ElTableColumn label="分类" width="100">
          <template #default="{ row }">{{ getCategoryText(row.category) }}</template>
        </ElTableColumn>
        <ElTableColumn prop="totalQuestions" label="题目数" width="80" />
        <ElTableColumn prop="estimatedTime" label="时长(分)" width="90" />
        <ElTableColumn label="对学生开放" width="110">
          <template #default="{ row }">
            <ElSwitch v-model="row.isPublic" @change="handleTogglePublic(row)" />
          </template>
        </ElTableColumn>
        <ElTableColumn label="启用" width="80">
          <template #default="{ row }">
            <ElSwitch v-model="row.isActive" @change="handleToggleActive(row)" />
          </template>
        </ElTableColumn>
        <ElTableColumn label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <ElButton type="primary" link @click="handleEdit(row)">编辑</ElButton>
            <ElButton type="danger" link @click="handleDelete(row)">删除</ElButton>
          </template>
        </ElTableColumn>
      </ElTable>
      
      <div class="flex justify-end mt-4">
        <ElPagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="handlePageChange"
        />
      </div>
    </ElCard>

    <!-- 编辑弹窗 -->
    <ElDialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <ElForm :model="formData" label-width="100px">
        <ElFormItem label="量表名称" required>
          <ElInput v-model="formData.name" placeholder="请输入量表名称" />
        </ElFormItem>
        <ElFormItem label="量表编码" required>
          <ElInput v-model="formData.code" placeholder="如：SCL-90" />
        </ElFormItem>
        <ElFormItem label="分类">
          <ElSelect v-model="formData.category" style="width: 100%">
            <ElOption v-for="c in categories" :key="c.value" :label="c.label" :value="c.value" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="描述">
          <ElInput v-model="formData.description" type="textarea" :rows="3" placeholder="量表描述" />
        </ElFormItem>
        <ElFormItem label="测评说明">
          <ElInput v-model="formData.instruction" type="textarea" :rows="3" placeholder="测评说明" />
        </ElFormItem>
        <ElFormItem label="适用人群">
          <ElInput v-model="formData.applicablePopulation" placeholder="如：大学生" />
        </ElFormItem>
        <ElFormItem label="预估时长">
          <ElInputNumber v-model="formData.estimatedTime" :min="1" :max="120" />
          <span class="ml-2 text-gray-500">分钟</span>
        </ElFormItem>
        <ElFormItem label="设置">
          <ElCheckbox v-model="formData.isPublic">对学生开放</ElCheckbox>
          <ElCheckbox v-model="formData.isActive">启用</ElCheckbox>
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="dialogVisible = false">取消</ElButton>
        <ElButton type="primary" @click="handleSave" :loading="loading">保存</ElButton>
      </template>
    </ElDialog>
  </div>
</template>

<style scoped>
.page-container { padding: 20px; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 24px; font-weight: 600; margin-bottom: 8px; }
.page-desc { color: #666; font-size: 14px; }
</style>
