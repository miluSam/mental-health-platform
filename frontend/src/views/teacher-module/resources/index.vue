<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { fetchTeacherResources, createTeacherResource, updateTeacherResource, deleteTeacherResource, publishTeacherResource, setTeacherResourceFeatured } from '@/service/api/teacher';

defineOptions({ name: 'TeacherResources' });

const loading = ref(false);
const resources = ref<Api.Resource.ResourceVO[]>([]);
const total = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

// 筛选条件
const filterType = ref('');
const filterCategory = ref('');
const filterPublished = ref<boolean | undefined>(undefined);

// 编辑弹窗
const dialogVisible = ref(false);
const dialogTitle = ref('新增资源');
const editingId = ref<number | null>(null);
const formData = ref<Api.Resource.ResourceRequest>({
  title: '',
  resourceType: 'ARTICLE',
  category: 'KNOWLEDGE',
  content: '',
  fileUrl: '',
  thumbnail: '',
  tags: '',
  isFeatured: false,
  isPublished: false
});

const resourceTypes = [
  { label: '文章', value: 'ARTICLE' },
  { label: '视频', value: 'VIDEO' },
  { label: '音频', value: 'AUDIO' },
  { label: '文档', value: 'DOCUMENT' },
  { label: '链接', value: 'LINK' }
];

const categories = [
  { label: '心理知识', value: 'KNOWLEDGE' },
  { label: '调节技巧', value: 'TECHNIQUE' },
  { label: '案例分析', value: 'CASE_STUDY' },
  { label: '求助指南', value: 'HELP_GUIDE' }
];

async function loadResources() {
  loading.value = true;
  try {
    const { data, error } = await fetchTeacherResources({
      resourceType: filterType.value || undefined,
      category: filterCategory.value || undefined,
      isPublished: filterPublished.value,
      page: currentPage.value,
      size: pageSize.value
    });
    if (!error && data) {
      resources.value = data.records || [];
      total.value = data.total || 0;
    }
  } finally {
    loading.value = false;
  }
}

function handleAdd() {
  editingId.value = null;
  dialogTitle.value = '新增资源';
  formData.value = {
    title: '',
    resourceType: 'ARTICLE',
    category: 'KNOWLEDGE',
    content: '',
    fileUrl: '',
    thumbnail: '',
    tags: '',
    isFeatured: false,
    isPublished: false
  };
  dialogVisible.value = true;
}

function handleEdit(row: Api.Resource.ResourceVO) {
  editingId.value = row.id;
  dialogTitle.value = '编辑资源';
  formData.value = {
    title: row.title,
    resourceType: row.resourceType,
    category: row.category,
    content: row.content,
    fileUrl: row.fileUrl,
    thumbnail: row.thumbnail,
    tags: row.tags,
    isFeatured: row.isFeatured,
    isPublished: row.isPublished
  };
  dialogVisible.value = true;
}

async function handleSave() {
  if (!formData.value.title) {
    ElMessage.warning('请输入标题');
    return;
  }
  loading.value = true;
  try {
    if (editingId.value) {
      const { error } = await updateTeacherResource(editingId.value, formData.value);
      if (!error) {
        ElMessage.success('更新成功');
        dialogVisible.value = false;
        loadResources();
      }
    } else {
      const { error } = await createTeacherResource(formData.value);
      if (!error) {
        ElMessage.success('创建成功');
        dialogVisible.value = false;
        loadResources();
      }
    }
  } finally {
    loading.value = false;
  }
}

async function handleDelete(row: Api.Resource.ResourceVO) {
  try {
    await ElMessageBox.confirm('确定要删除该资源吗？', '提示', { type: 'warning' });
    const { error } = await deleteTeacherResource(row.id);
    if (!error) {
      ElMessage.success('删除成功');
      loadResources();
    }
  } catch {}
}

async function handlePublish(row: Api.Resource.ResourceVO, publish: boolean) {
  const { error } = await publishTeacherResource(row.id, publish);
  if (!error) {
    ElMessage.success(publish ? '已发布' : '已取消发布');
    loadResources();
  }
}

async function handleFeatured(row: Api.Resource.ResourceVO, featured: boolean) {
  const { error } = await setTeacherResourceFeatured(row.id, featured);
  if (!error) {
    ElMessage.success(featured ? '已设为推荐' : '已取消推荐');
    loadResources();
  }
}

function handlePageChange(page: number) {
  currentPage.value = page;
  loadResources();
}

onMounted(() => {
  loadResources();
});
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">资源管理</h2>
      <p class="page-desc">管理心理健康科普文章、视频等资源</p>
    </div>
    
    <ElCard class="mt-4">
      <div class="flex justify-between items-center mb-4">
        <div class="flex gap-4">
          <ElSelect v-model="filterType" placeholder="资源类型" clearable @change="loadResources" style="width: 120px">
            <ElOption v-for="t in resourceTypes" :key="t.value" :label="t.label" :value="t.value" />
          </ElSelect>
          <ElSelect v-model="filterCategory" placeholder="分类" clearable @change="loadResources" style="width: 120px">
            <ElOption v-for="c in categories" :key="c.value" :label="c.label" :value="c.value" />
          </ElSelect>
          <ElSelect v-model="filterPublished" placeholder="发布状态" clearable @change="loadResources" style="width: 120px">
            <ElOption label="已发布" :value="true" />
            <ElOption label="未发布" :value="false" />
          </ElSelect>
        </div>
        <ElButton type="primary" @click="handleAdd">
          <i class="i-carbon-add mr-1" />新增资源
        </ElButton>
      </div>
      
      <ElTable :data="resources" v-loading="loading" stripe>
        <ElTableColumn prop="title" label="标题" min-width="200" />
        <ElTableColumn prop="resourceTypeText" label="类型" width="100" />
        <ElTableColumn prop="categoryText" label="分类" width="100" />
        <ElTableColumn label="浏览/点赞" width="100">
          <template #default="{ row }">
            {{ row.viewCount || 0 }} / {{ row.likeCount || 0 }}
          </template>
        </ElTableColumn>
        <ElTableColumn label="推荐" width="80">
          <template #default="{ row }">
            <ElSwitch v-model="row.isFeatured" @change="handleFeatured(row, $event as boolean)" />
          </template>
        </ElTableColumn>
        <ElTableColumn label="发布" width="80">
          <template #default="{ row }">
            <ElSwitch v-model="row.isPublished" @change="handlePublish(row, $event as boolean)" />
          </template>
        </ElTableColumn>
        <ElTableColumn prop="createdByName" label="创建人" width="100" />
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
    <ElDialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <ElForm :model="formData" label-width="100px">
        <ElFormItem label="标题" required>
          <ElInput v-model="formData.title" placeholder="请输入标题" />
        </ElFormItem>
        <ElFormItem label="资源类型">
          <ElSelect v-model="formData.resourceType" style="width: 100%">
            <ElOption v-for="t in resourceTypes" :key="t.value" :label="t.label" :value="t.value" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="分类">
          <ElSelect v-model="formData.category" style="width: 100%">
            <ElOption v-for="c in categories" :key="c.value" :label="c.label" :value="c.value" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="内容">
          <ElInput v-model="formData.content" type="textarea" :rows="8" placeholder="请输入内容" />
        </ElFormItem>
        <ElFormItem label="文件URL">
          <ElInput v-model="formData.fileUrl" placeholder="视频/文档等文件链接" />
        </ElFormItem>
        <ElFormItem label="缩略图">
          <ElInput v-model="formData.thumbnail" placeholder="缩略图URL" />
        </ElFormItem>
        <ElFormItem label="标签">
          <ElInput v-model="formData.tags" placeholder="多个标签用逗号分隔" />
        </ElFormItem>
        <ElFormItem label="设置">
          <ElCheckbox v-model="formData.isFeatured">推荐</ElCheckbox>
          <ElCheckbox v-model="formData.isPublished">发布</ElCheckbox>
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
