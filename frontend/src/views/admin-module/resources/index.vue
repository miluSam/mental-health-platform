<script setup lang="ts">
import { ref, onMounted, computed, nextTick } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { fetchAllResources, createResource, updateResource, deleteResource, publishResource, setResourceFeatured } from '@/service/api';
import { request } from '@/service/request';
import MarkdownEditor from '@/components/custom/markdown-editor.vue';
import Vditor from 'vditor';
import { localStg } from '@/utils/storage';

defineOptions({ name: 'AdminResources' });

const loading = ref(false);
const resources = ref<Api.Resource.ResourceVO[]>([]);
const total = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

// 筛选条件
const filterCategory = ref('');
const filterPublished = ref<boolean | undefined>(undefined);
const filterKeyword = ref('');

// 编辑弹窗
const dialogVisible = ref(false);
const dialogTitle = ref('新增文章');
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

// 预览弹窗
const previewVisible = ref(false);
const previewContent = ref('');
const previewTitle = ref('');
const previewRef = ref<HTMLDivElement>();

// 上传相关
const uploadLoading = ref(false);
const thumbnailUploading = ref(false);

const categories = [
  { label: '心理知识', value: 'KNOWLEDGE' },
  { label: '调节技巧', value: 'TECHNIQUE' },
  { label: '案例分析', value: 'CASE_STUDY' },
  { label: '求助指南', value: 'HELP_GUIDE' }
];

const getCategoryLabel = (value: string) => {
  return categories.find(c => c.value === value)?.label || value;
};

// 获取后端基础URL（用于图片显示）
const getImageUrl = (url: string) => {
  if (!url) return '';
  if (url.startsWith('http')) return url;
  // 后端有context-path /api，静态资源也在/api下
  const baseUrl = import.meta.env.VITE_SERVICE_BASE_URL || 'http://localhost:8080/api';
  // URL已经是 /uploads/... 格式，需要拼接到 baseUrl
  return baseUrl + url;
};

// 从Markdown内容中提取第一张图片URL
const extractFirstImage = (content: string): string | null => {
  if (!content) return null;
  const mdImageRegex = /!\[.*?\]\((.*?)\)/;
  const htmlImageRegex = /<img[^>]+src=["']([^"']+)["']/i;
  
  const mdMatch = content.match(mdImageRegex);
  if (mdMatch && mdMatch[1]) return mdMatch[1];
  
  const htmlMatch = content.match(htmlImageRegex);
  if (htmlMatch && htmlMatch[1]) return htmlMatch[1];
  
  return null;
};

// 获取文章封面
const getCoverImage = (row: Api.Resource.ResourceVO): string | null => {
  if (row.thumbnail) return getImageUrl(row.thumbnail);
  const firstImage = extractFirstImage(row.content || '');
  if (firstImage) return getImageUrl(firstImage);
  return null;
};

async function loadResources() {
  loading.value = true;
  try {
    const { data, error } = await fetchAllResources({
      resourceType: 'ARTICLE', // 只显示文章类型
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
  dialogTitle.value = '新增文章';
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
  dialogTitle.value = '编辑文章';
  formData.value = {
    title: row.title,
    resourceType: 'ARTICLE',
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

function handlePreview(row: Api.Resource.ResourceVO) {
  previewTitle.value = row.title;
  previewContent.value = row.content;
  previewVisible.value = true;
  
  // 使用Vditor渲染Markdown
  nextTick(() => {
    if (previewRef.value) {
      Vditor.preview(previewRef.value, row.content, {
        mode: 'light',
        theme: {
          current: 'light'
        },
        hljs: {
          style: 'github'
        }
      });
    }
  });
}

async function handleSave() {
  if (!formData.value.title) {
    ElMessage.warning('请输入文章标题');
    return;
  }
  if (!formData.value.content) {
    ElMessage.warning('请输入文章内容');
    return;
  }
  
  loading.value = true;
  try {
    if (editingId.value) {
      const { error } = await updateResource(editingId.value, formData.value);
      if (!error) {
        ElMessage.success('更新成功');
        dialogVisible.value = false;
        loadResources();
      }
    } else {
      const { error } = await createResource(formData.value);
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
    await ElMessageBox.confirm('确定要删除该文章吗？', '提示', { type: 'warning' });
    const { error } = await deleteResource(row.id);
    if (!error) {
      ElMessage.success('删除成功');
      loadResources();
    }
  } catch {}
}

async function handlePublish(row: Api.Resource.ResourceVO, publish: boolean) {
  const { error } = await publishResource(row.id, publish);
  if (!error) {
    ElMessage.success(publish ? '已发布' : '已取消发布');
    loadResources();
  }
}

async function handleFeatured(row: Api.Resource.ResourceVO, featured: boolean) {
  const { error } = await setResourceFeatured(row.id, featured);
  if (!error) {
    ElMessage.success(featured ? '已设为推荐' : '已取消推荐');
    loadResources();
  }
}

// 上传封面图
async function handleThumbnailUpload(uploadFile: any) {
  const file = uploadFile.file;
  if (!file) return;
  
  const formDataObj = new FormData();
  formDataObj.append('file', file);
  
  thumbnailUploading.value = true;
  try {
    const token = localStg.get('token') || '';
    const response = await fetch(
      `${import.meta.env.VITE_SERVICE_BASE_URL || 'http://localhost:8080/api'}/upload/thumbnail`,
      {
        method: 'POST',
        headers: {
          Authorization: `Bearer ${token}`
        },
        body: formDataObj
      }
    );
    const res = await response.json();
    if (res.code === 200 && res.data) {
      formData.value.thumbnail = res.data;
      ElMessage.success('封面图上传成功');
    } else {
      ElMessage.error(res.message || '上传失败');
    }
  } catch (e: any) {
    ElMessage.error('上传失败: ' + e.message);
  } finally {
    thumbnailUploading.value = false;
  }
}

// 上传Markdown文件
async function handleMarkdownUpload(uploadFile: any) {
  const file = uploadFile.file;
  if (!file) return;
  
  const formDataObj = new FormData();
  formDataObj.append('file', file);
  
  uploadLoading.value = true;
  try {
    const token = localStg.get('token') || '';
    const response = await fetch(
      `${import.meta.env.VITE_SERVICE_BASE_URL || 'http://localhost:8080/api'}/upload/markdown`,
      {
        method: 'POST',
        headers: {
          Authorization: `Bearer ${token}`
        },
        body: formDataObj
      }
    );
    const res = await response.json();
    if (res.code === 200 && res.data) {
      formData.value.content = res.data.content;
      // 如果没有标题，使用文件名作为标题
      if (!formData.value.title && res.data.fileName) {
        formData.value.title = res.data.fileName.replace(/\.(md|markdown)$/i, '');
      }
      ElMessage.success('Markdown文件导入成功');
    } else {
      ElMessage.error(res.message || '导入失败');
    }
  } catch (e: any) {
    ElMessage.error('导入失败: ' + e.message);
  } finally {
    uploadLoading.value = false;
  }
}

function handlePageChange(page: number) {
  currentPage.value = page;
  loadResources();
}

function handleSearch() {
  currentPage.value = 1;
  loadResources();
}

onMounted(() => {
  loadResources();
});
</script>

<template>
  <div class="flex-col-stretch gap-16px">
    <ElCard>
      <template #header>
        <div class="flex justify-between items-center">
          <span class="text-18px font-bold">心理健康科普文章管理</span>
          <ElButton type="primary" @click="handleAdd">
            <i class="i-carbon-add mr-4px" />新增文章
          </ElButton>
        </div>
      </template>
      
      <!-- 筛选条件 -->
      <div class="flex gap-12px mb-16px flex-wrap">
        <ElSelect v-model="filterCategory" placeholder="文章分类" clearable @change="handleSearch" style="width: 140px">
          <ElOption v-for="c in categories" :key="c.value" :label="c.label" :value="c.value" />
        </ElSelect>
        <ElSelect v-model="filterPublished" placeholder="发布状态" clearable @change="handleSearch" style="width: 120px">
          <ElOption label="已发布" :value="true" />
          <ElOption label="未发布" :value="false" />
        </ElSelect>
        <ElButton @click="loadResources">
          <i class="i-carbon-refresh mr-4px" />刷新
        </ElButton>
      </div>
      
      <!-- 文章列表 -->
      <ElTable :data="resources" v-loading="loading" stripe>
        <ElTableColumn label="封面" width="100">
          <template #default="{ row }">
            <ElImage 
              v-if="getCoverImage(row)" 
              :src="getCoverImage(row)!" 
              fit="cover"
              style="width: 60px; height: 40px; border-radius: 4px;"
              :preview-src-list="[getCoverImage(row)!]"
            />
            <div v-else class="title-cover">
              <span>{{ row.title.substring(0, 6) }}</span>
            </div>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <ElTableColumn label="分类" width="100">
          <template #default="{ row }">
            <ElTag size="small">{{ getCategoryLabel(row.category) }}</ElTag>
          </template>
        </ElTableColumn>
        <ElTableColumn label="浏览/点赞" width="100">
          <template #default="{ row }">
            <span class="text-gray-500">{{ row.viewCount || 0 }} / {{ row.likeCount || 0 }}</span>
          </template>
        </ElTableColumn>
        <ElTableColumn label="推荐" width="80" align="center">
          <template #default="{ row }">
            <ElSwitch v-model="row.isFeatured" @change="handleFeatured(row, $event as boolean)" />
          </template>
        </ElTableColumn>
        <ElTableColumn label="发布" width="80" align="center">
          <template #default="{ row }">
            <ElSwitch v-model="row.isPublished" @change="handlePublish(row, $event as boolean)" />
          </template>
        </ElTableColumn>
        <ElTableColumn prop="createdByName" label="创建人" width="100" />
        <ElTableColumn prop="createdTime" label="创建时间" width="160" />
        <ElTableColumn label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <ElButton type="primary" link size="small" @click="handlePreview(row)">预览</ElButton>
            <ElButton type="primary" link size="small" @click="handleEdit(row)">编辑</ElButton>
            <ElButton type="danger" link size="small" @click="handleDelete(row)">删除</ElButton>
          </template>
        </ElTableColumn>
      </ElTable>
      
      <!-- 分页 -->
      <div class="flex justify-end mt-16px">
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
    <ElDialog 
      v-model="dialogVisible" 
      :title="dialogTitle" 
      width="90%" 
      top="5vh"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <ElForm :model="formData" label-width="100px">
        <ElRow :gutter="20">
          <ElCol :span="16">
            <ElFormItem label="文章标题" required>
              <ElInput v-model="formData.title" placeholder="请输入文章标题" maxlength="100" show-word-limit />
            </ElFormItem>
          </ElCol>
          <ElCol :span="8">
            <ElFormItem label="文章分类">
              <ElSelect v-model="formData.category" style="width: 100%">
                <ElOption v-for="c in categories" :key="c.value" :label="c.label" :value="c.value" />
              </ElSelect>
            </ElFormItem>
          </ElCol>
        </ElRow>
        
        <ElRow :gutter="20">
          <ElCol :span="16">
            <ElFormItem label="标签">
              <ElInput v-model="formData.tags" placeholder="多个标签用逗号分隔，如：焦虑,压力,调节" />
            </ElFormItem>
          </ElCol>
          <ElCol :span="8">
            <ElFormItem label="封面图">
              <div class="flex items-center gap-8px">
                <ElImage 
                  v-if="formData.thumbnail" 
                  :src="getImageUrl(formData.thumbnail)" 
                  fit="cover"
                  style="width: 80px; height: 50px; border-radius: 4px;"
                />
                <ElUpload
                  :show-file-list="false"
                  :http-request="handleThumbnailUpload"
                  accept="image/*"
                >
                  <ElButton size="small" :loading="thumbnailUploading">
                    {{ formData.thumbnail ? '更换' : '上传' }}
                  </ElButton>
                </ElUpload>
                <ElButton v-if="formData.thumbnail" size="small" type="danger" @click="formData.thumbnail = ''">
                  删除
                </ElButton>
              </div>
            </ElFormItem>
          </ElCol>
        </ElRow>
        
        <ElFormItem label="导入文件">
          <ElUpload
            :show-file-list="false"
            :http-request="handleMarkdownUpload"
            accept=".md,.markdown"
          >
            <ElButton :loading="uploadLoading">
              <i class="i-carbon-document-import mr-4px" />导入Markdown文件
            </ElButton>
          </ElUpload>
          <span class="ml-12px text-gray-400 text-12px">支持 .md 或 .markdown 文件</span>
        </ElFormItem>
        
        <ElFormItem label="文章内容" required class="editor-form-item">
          <div class="editor-wrapper">
            <MarkdownEditor 
              v-model="formData.content" 
              :height="450"
              placeholder="请输入文章内容，支持Markdown格式..."
            />
          </div>
        </ElFormItem>
        
        <ElFormItem label="设置">
          <ElCheckbox v-model="formData.isFeatured">推荐文章</ElCheckbox>
          <ElCheckbox v-model="formData.isPublished">立即发布</ElCheckbox>
        </ElFormItem>
      </ElForm>
      
      <template #footer>
        <ElButton @click="dialogVisible = false">取消</ElButton>
        <ElButton type="primary" @click="handleSave" :loading="loading">保存</ElButton>
      </template>
    </ElDialog>

    <!-- 预览弹窗 -->
    <ElDialog 
      v-model="previewVisible" 
      :title="previewTitle" 
      width="70%" 
      top="5vh"
      destroy-on-close
      class="preview-dialog"
    >
      <div class="preview-wrapper">
        <div ref="previewRef" class="markdown-preview"></div>
      </div>
    </ElDialog>
  </div>
</template>

<style scoped>
.title-cover {
  width: 60px;
  height: 40px;
  border-radius: 4px;
  background: linear-gradient(135deg, var(--el-color-primary-light-8) 0%, var(--el-color-primary-light-5) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  font-weight: 600;
  color: var(--el-color-primary-dark-2);
  text-align: center;
  overflow: hidden;
  padding: 2px;
}

.editor-wrapper {
  width: 100%;
  min-width: 0;
  overflow: hidden;
  box-sizing: border-box;
}

.editor-form-item {
  width: 100%;
  overflow: hidden;
}

.editor-form-item :deep(.el-form-item__content) {
  display: block;
  width: 100%;
  min-width: 0;
  overflow: hidden;
}

.editor-wrapper :deep(.markdown-editor) {
  width: 100% !important;
  max-width: 100% !important;
}

.editor-wrapper :deep(.vditor) {
  width: 100% !important;
  max-width: 100% !important;
}

.preview-wrapper {
  width: 100%;
  max-width: 100%;
  overflow: hidden;
}

.markdown-preview {
  padding: 16px;
  max-height: 70vh;
  overflow-y: auto;
  overflow-x: hidden;
  width: 100%;
  box-sizing: border-box;
}

.markdown-preview :deep(.vditor-reset) {
  max-width: 100% !important;
  overflow-x: hidden !important;
}

.markdown-preview :deep(img) {
  max-width: 100% !important;
  height: auto !important;
}

.markdown-preview :deep(pre) {
  overflow-x: auto !important;
  max-width: 100% !important;
  white-space: pre-wrap !important;
  word-wrap: break-word !important;
}

.markdown-preview :deep(code) {
  word-break: break-all !important;
}

.markdown-preview :deep(table) {
  max-width: 100% !important;
  overflow-x: auto !important;
  display: block !important;
  width: 100% !important;
}

.markdown-preview :deep(*) {
  max-width: 100% !important;
  word-wrap: break-word !important;
  overflow-wrap: break-word !important;
  box-sizing: border-box !important;
}
</style>

<style>
/* 全局样式修复对话框内编辑器溢出 */
.el-dialog__body {
  overflow: hidden !important;
}

.el-dialog__body .el-form {
  width: 100%;
  overflow: hidden;
}

.el-dialog__body .vditor {
  width: 100% !important;
  max-width: 100% !important;
}

.el-dialog__body .vditor-content {
  width: 100% !important;
  max-width: 100% !important;
  overflow-x: hidden !important;
}

.el-dialog__body .vditor-ir,
.el-dialog__body .vditor-sv,
.el-dialog__body .vditor-wysiwyg {
  width: 100% !important;
  max-width: 100% !important;
  overflow-x: hidden !important;
}

.el-dialog__body .vditor-ir pre.vditor-reset {
  width: 100% !important;
  max-width: 100% !important;
  overflow-x: hidden !important;
}
</style>
