<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue';
import { ElMessage } from 'element-plus';
import { fetchPublishedResources, fetchResourceDetail, likeResource, unlikeResource, fetchLikedResourceIds, fetchEnabledHelpContacts } from '@/service/api';
import Vditor from 'vditor';
import 'vditor/dist/index.css';

defineOptions({ name: 'HealthZone' });

const loading = ref(false);
const activeTab = ref('articles');
const resources = ref<Api.Resource.ResourceVO[]>([]);
const currentResource = ref<Api.Resource.ResourceVO | null>(null);
const detailDialogVisible = ref(false);
const contentRef = ref<HTMLDivElement>();

const contacts = ref<Api.HelpContact.HelpContactVO[]>([]);

// 用户已点赞的资源ID集合
const likedResourceIds = ref<Set<number>>(new Set());

// 获取后端基础URL（用于图片显示）
const getImageUrl = (url: string) => {
  if (!url) return '';
  if (url.startsWith('http')) return url;
  // 后端有context-path /api，静态资源也在/api下
  const baseUrl = import.meta.env.VITE_SERVICE_BASE_URL || 'http://localhost:8080/api';
  return baseUrl + url;
};

// 从Markdown内容中提取第一张图片URL
const extractFirstImage = (content: string): string | null => {
  if (!content) return null;
  // 匹配 Markdown 图片语法 ![alt](url) 或 HTML img 标签
  const mdImageRegex = /!\[.*?\]\((.*?)\)/;
  const htmlImageRegex = /<img[^>]+src=["']([^"']+)["']/i;
  
  const mdMatch = content.match(mdImageRegex);
  if (mdMatch && mdMatch[1]) {
    return mdMatch[1];
  }
  
  const htmlMatch = content.match(htmlImageRegex);
  if (htmlMatch && htmlMatch[1]) {
    return htmlMatch[1];
  }
  
  return null;
};

// 获取文章封面：优先使用thumbnail，其次使用文内第一张图片
const getCoverImage = (item: Api.Resource.ResourceVO): string | null => {
  if (item.thumbnail) {
    return getImageUrl(item.thumbnail);
  }
  const firstImage = extractFirstImage(item.content || '');
  if (firstImage) {
    return getImageUrl(firstImage);
  }
  return null;
};

async function loadResources() {
  loading.value = true;
  try {
    const { data, error } = await fetchPublishedResources({
      resourceType: activeTab.value === 'articles' ? 'ARTICLE' : activeTab.value === 'videos' ? 'VIDEO' : '',
      category: activeTab.value === 'techniques' ? 'TECHNIQUE' : '',
      page: 1,
      size: 20
    });
    if (!error && data) {
      resources.value = data.records || [];
      // 加载点赞状态
      if (resources.value.length > 0) {
        await loadLikedStatus();
      }
    }
  } finally {
    loading.value = false;
  }
}

// 加载用户点赞状态
async function loadLikedStatus() {
  const ids = resources.value.map(r => r.id);
  const { data, error } = await fetchLikedResourceIds(ids);
  if (!error && data) {
    likedResourceIds.value = new Set(data);
  }
}

// 检查是否已点赞
function isLiked(resourceId: number): boolean {
  return likedResourceIds.value.has(resourceId);
}

async function handleViewResource(resource: Api.Resource.ResourceVO) {
  loading.value = true;
  try {
    const { data, error } = await fetchResourceDetail(resource.id);
    if (!error && data) {
      currentResource.value = data;
      detailDialogVisible.value = true;
      
      // 使用Vditor渲染Markdown内容
      nextTick(() => {
        if (contentRef.value && data.content) {
          Vditor.preview(contentRef.value, data.content, {
            mode: 'light',
            theme: { current: 'light' },
            hljs: { style: 'github' }
          });
        }
      });
    }
  } finally {
    loading.value = false;
  }
}

async function handleLike(resource: Api.Resource.ResourceVO) {
  const resourceId = resource.id;
  
  if (isLiked(resourceId)) {
    // 已点赞，执行取消点赞
    const { data, error } = await unlikeResource(resourceId);
    if (!error && data?.unliked) {
      likedResourceIds.value.delete(resourceId);
      resource.likeCount = Math.max(0, (resource.likeCount || 1) - 1);
      if (currentResource.value && currentResource.value.id === resourceId) {
        currentResource.value.likeCount = resource.likeCount;
      }
      ElMessage.success('已取消点赞');
    }
  } else {
    // 未点赞，执行点赞
    const { data, error } = await likeResource(resourceId);
    if (!error) {
      if (data?.liked) {
        likedResourceIds.value.add(resourceId);
        resource.likeCount = (resource.likeCount || 0) + 1;
        if (currentResource.value && currentResource.value.id === resourceId) {
          currentResource.value.likeCount = resource.likeCount;
        }
        ElMessage.success('点赞成功');
      } else {
        ElMessage.warning(data?.message || '您已经点过赞了');
      }
    }
  }
}

function handleContact(contact: Api.HelpContact.HelpContactVO) {
  ElMessage.info(`联系电话：${contact.phone}`);
}

function handleTabChange() {
  if (activeTab.value === 'contacts') {
    loadContacts();
  } else {
    loadResources();
  }
}

async function loadContacts() {
  loading.value = true;
  try {
    const { data, error } = await fetchEnabledHelpContacts();
    if (!error && data) {
      contacts.value = data;
    }
  } finally {
    loading.value = false;
  }
}

function getCategoryLabel(category: string) {
  const map: Record<string, string> = {
    KNOWLEDGE: '心理知识',
    TECHNIQUE: '调节技巧',
    CASE_STUDY: '案例分析',
    HELP_GUIDE: '求助指南'
  };
  return map[category] || category;
}

onMounted(() => {
  loadResources();
});
</script>

<template>
  <div class="flex-col-stretch gap-16px" v-loading="loading">
    <ElCard>
      <template #header>
        <div class="flex items-center gap-8px">
          <i class="i-carbon-health-cross text-24px text-primary" />
          <span class="text-18px font-bold">心理健康专区</span>
        </div>
      </template>
      
      <ElTabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- 科普文章 -->
        <ElTabPane label="科普文章" name="articles">
          <div v-if="resources.length > 0" class="resources-grid">
            <ElCard 
              v-for="item in resources" 
              :key="item.id" 
              class="resource-card"
              shadow="hover"
            >
              <div class="resource-cover">
                <img v-if="getCoverImage(item)" :src="getCoverImage(item)!" alt="" class="cover-img" />
                <div v-else class="cover-title-placeholder">
                  <span class="placeholder-title">{{ item.title }}</span>
                </div>
                <ElTag v-if="item.isFeatured" type="warning" size="small" class="featured-tag">推荐</ElTag>
              </div>
              <div class="resource-content">
                <h3 class="resource-title">{{ item.title }}</h3>
                <div class="resource-tags" v-if="item.tags">
                  <ElTag v-for="tag in item.tags.split(',').slice(0, 3)" :key="tag" size="small" type="info">{{ tag.trim() }}</ElTag>
                </div>
                <div class="resource-meta">
                  <span class="meta-item">
                    <i class="i-carbon-user" />
                    <span class="meta-label">作者:</span>
                    <span class="meta-value">{{ item.createdByName }}</span>
                  </span>
                  <span class="meta-item">
                    <i class="i-carbon-view" />
                    <span class="meta-label">浏览:</span>
                    <span class="meta-value">{{ item.viewCount || 0 }}</span>
                  </span>
                  <span class="meta-item">
                    <i class="i-carbon-thumbs-up" />
                    <span class="meta-label">点赞:</span>
                    <span class="meta-value">{{ item.likeCount || 0 }}</span>
                  </span>
                </div>
                <div class="resource-actions">
                  <ElButton type="primary" size="small" @click="handleViewResource(item)">阅读全文</ElButton>
                  <ElButton 
                    size="small" 
                    :type="isLiked(item.id) ? 'danger' : 'default'"
                    @click="handleLike(item)"
                  >
                    <i :class="isLiked(item.id) ? 'i-carbon-thumbs-up-filled' : 'i-carbon-thumbs-up'" class="mr-4px" />
                    {{ isLiked(item.id) ? '已点赞' : '点赞' }}
                  </ElButton>
                </div>
              </div>
            </ElCard>
          </div>
          <div v-else class="py-40px"><ElEmpty description="暂无科普文章" /></div>
        </ElTabPane>
        
        <!-- 调节技巧 -->
        <ElTabPane label="调节技巧" name="techniques">
          <div v-if="resources.length > 0" class="techniques-list">
            <ElCard 
              v-for="item in resources" 
              :key="item.id" 
              class="technique-card"
              shadow="hover"
            >
              <div class="technique-icon">
                <i class="i-carbon-idea text-32px text-primary" />
              </div>
              <div class="technique-content">
                <h3 class="technique-title">{{ item.title }}</h3>
                <p class="technique-desc">{{ item.content?.replace(/[#*`]/g, '').substring(0, 150) }}...</p>
                <div class="technique-footer">
                  <span class="text-gray-400 text-12px">{{ item.createdByName }} · 浏览 {{ item.viewCount || 0 }} · 点赞 {{ item.likeCount || 0 }}</span>
                  <ElButton type="primary" link @click="handleViewResource(item)">查看详情 →</ElButton>
                </div>
              </div>
            </ElCard>
          </div>
          <div v-else class="py-40px"><ElEmpty description="暂无调节技巧" /></div>
        </ElTabPane>
        
        <!-- 求助渠道 -->
        <ElTabPane label="求助渠道" name="contacts">
          <ElAlert type="info" :closable="false" class="mb-16px">
            <template #title>如果您正在经历心理困扰，请不要独自承受，以下是可以帮助您的专业渠道</template>
          </ElAlert>
          <div v-if="contacts.length > 0" class="contacts-grid">
            <ElCard v-for="contact in contacts" :key="contact.name" class="contact-card" shadow="hover">
              <div class="contact-header">
                <div class="contact-icon">
                  <i class="i-carbon-phone text-24px text-white" />
                </div>
                <h3 class="contact-name">{{ contact.name }}</h3>
              </div>
              <div class="contact-info">
                <div class="info-row"><i class="i-carbon-phone text-primary" /><span>{{ contact.phone }}</span></div>
                <div class="info-row" v-if="contact.address"><i class="i-carbon-location text-primary" /><span>{{ contact.address }}</span></div>
                <div class="info-row" v-if="contact.hours"><i class="i-carbon-time text-primary" /><span>{{ contact.hours }}</span></div>
                <div v-if="contact.online" class="info-row">
                  <i class="i-carbon-chat text-success" /><span class="text-success">支持在线咨询</span>
                </div>
              </div>
              <ElButton type="primary" class="w-full" @click="handleContact(contact)">立即联系</ElButton>
            </ElCard>
          </div>
          <div v-else class="py-40px"><ElEmpty description="暂无求助渠道信息" /></div>
        </ElTabPane>
      </ElTabs>
    </ElCard>

    <!-- 文章详情弹窗 -->
    <ElDialog 
      v-model="detailDialogVisible" 
      :title="currentResource?.title" 
      width="800px" 
      top="5vh"
      destroy-on-close
    >
      <div v-if="currentResource" class="article-detail">
        <div class="detail-meta">
          <ElTag size="small">{{ getCategoryLabel(currentResource.category) }}</ElTag>
          <span class="meta-info">
            <span class="meta-info-item">
              <i class="i-carbon-user" />
              <span>作者: {{ currentResource.createdByName }}</span>
            </span>
            <span class="meta-info-item">
              <i class="i-carbon-view" />
              <span>浏览: {{ currentResource.viewCount || 0 }}</span>
            </span>
            <span class="meta-info-item">
              <i class="i-carbon-thumbs-up" />
              <span>点赞: {{ currentResource.likeCount || 0 }}</span>
            </span>
          </span>
        </div>
        <div ref="contentRef" class="detail-content"></div>
      </div>
      <template #footer>
        <ElButton @click="detailDialogVisible = false">关闭</ElButton>
        <ElButton 
          :type="currentResource && isLiked(currentResource.id) ? 'danger' : 'primary'" 
          @click="handleLike(currentResource!)"
        >
          <i :class="currentResource && isLiked(currentResource.id) ? 'i-carbon-thumbs-up-filled' : 'i-carbon-thumbs-up'" class="mr-4px" />
          {{ currentResource && isLiked(currentResource.id) ? '已点赞' : '点赞' }} ({{ currentResource?.likeCount || 0 }})
        </ElButton>
      </template>
    </ElDialog>
  </div>
</template>

<style scoped>
.resources-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.resource-card {
  transition: all 0.3s;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.resource-card :deep(.el-card__body) {
  display: flex;
  flex-direction: column;
  flex: 1;
  padding: 16px;
}

.resource-card:hover {
  transform: translateY(-4px);
}

.resource-cover {
  position: relative;
  height: 160px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
  overflow: hidden;
}

.cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-title-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 16px;
  background: linear-gradient(135deg, var(--el-color-primary-light-8) 0%, var(--el-color-primary-light-5) 100%);
}

.placeholder-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--el-color-primary-dark-2);
  text-align: center;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 4;
  -webkit-box-orient: vertical;
  overflow: hidden;
  word-break: break-word;
}

.featured-tag {
  position: absolute;
  top: 8px;
  right: 8px;
}

.resource-content {
  padding: 0 4px;
  display: flex;
  flex-direction: column;
  flex: 1;
}

.resource-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.resource-tags {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
  margin-bottom: 8px;
}

.resource-meta {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
  font-size: 12px;
  color: #999;
  margin-top: auto; /* 将作者信息及下方内容统一推至底部对齐 */
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.meta-label {
  color: #666;
  margin-left: 2px;
}

.meta-value {
  color: #333;
  font-weight: 500;
}

.resource-actions {
  display: flex;
  gap: 8px;
}

.techniques-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.technique-card {
  display: flex;
  gap: 16px;
  padding: 16px;
}

.technique-icon {
  flex-shrink: 0;
  width: 56px;
  height: 56px;
  background: var(--el-color-primary-light-9);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.technique-content {
  flex: 1;
}

.technique-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
}

.technique-desc {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin-bottom: 8px;
}

.technique-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.contacts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.contact-card {
  text-align: center;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.contact-card :deep(.el-card__body) {
  display: flex;
  flex-direction: column;
  height: 100%;
  flex: 1;
}

.contact-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.contact-icon {
  width: 48px;
  height: 48px;
  background: var(--el-color-primary);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.contact-name {
  font-size: 18px;
  font-weight: 600;
}

.contact-info {
  text-align: left;
  margin-bottom: 16px;
  flex: 1; /* 撑开中间空间，使底部按钮对齐 */
}

.info-row {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 0;
  font-size: 14px;
  color: #666;
}

.article-detail {
  max-height: 70vh;
  overflow-y: auto;
}

.detail-meta {
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--el-border-color-lighter);
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.meta-info {
  display: flex;
  align-items: center;
  gap: 16px;
  color: #666;
  font-size: 14px;
}

.meta-info-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.detail-content {
  padding: 8px 0;
}

.detail-content :deep(img) {
  max-width: 100%;
  border-radius: 4px;
}

.detail-content :deep(h1),
.detail-content :deep(h2),
.detail-content :deep(h3) {
  margin-top: 16px;
  margin-bottom: 8px;
}

.detail-content :deep(p) {
  margin-bottom: 12px;
  line-height: 1.8;
}

.detail-content :deep(blockquote) {
  border-left: 4px solid var(--el-color-primary);
  padding-left: 16px;
  margin: 12px 0;
  color: #666;
}
</style>
