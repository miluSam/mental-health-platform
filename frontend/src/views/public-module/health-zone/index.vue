<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { fetchPublishedResources, fetchResourceDetail, likeResource, fetchEnabledHelpContacts } from '@/service/api';

defineOptions({ name: 'HealthZone' });

const loading = ref(false);
const activeTab = ref('articles');
const resources = ref<Api.Resource.ResourceVO[]>([]);
const currentResource = ref<Api.Resource.ResourceVO | null>(null);
const detailDialogVisible = ref(false);

const contacts = ref<Api.HelpContact.HelpContactVO[]>([]);

const resourceTypeMap: Record<string, string> = {
  articles: 'ARTICLE',
  videos: 'VIDEO',
  techniques: 'TECHNIQUE'
};

async function loadResources() {
  loading.value = true;
  try {
    const resourceType = resourceTypeMap[activeTab.value] || '';
    const { data, error } = await fetchPublishedResources({
      resourceType: activeTab.value === 'articles' ? 'ARTICLE' : activeTab.value === 'videos' ? 'VIDEO' : '',
      category: activeTab.value === 'techniques' ? 'TECHNIQUE' : '',
      page: 1,
      size: 20
    });
    if (!error && data) {
      resources.value = data.records || [];
    }
  } finally {
    loading.value = false;
  }
}

async function handleViewResource(resource: Api.Resource.ResourceVO) {
  loading.value = true;
  try {
    const { data, error } = await fetchResourceDetail(resource.id);
    if (!error && data) {
      currentResource.value = data;
      detailDialogVisible.value = true;
    }
  } finally {
    loading.value = false;
  }
}

async function handleLike(resource: Api.Resource.ResourceVO) {
  const { error } = await likeResource(resource.id);
  if (!error) {
    resource.likeCount = (resource.likeCount || 0) + 1;
    ElMessage.success('点赞成功');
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

function getResourceIcon(type: string) {
  switch (type) {
    case 'ARTICLE': return 'i-carbon-document';
    case 'VIDEO': return 'i-carbon-video';
    case 'AUDIO': return 'i-carbon-music';
    case 'DOCUMENT': return 'i-carbon-document-pdf';
    default: return 'i-carbon-link';
  }
}

onMounted(() => {
  loadResources();
});
</script>

<template>
  <div class="page-container" v-loading="loading">
    <div class="page-header">
      <h2 class="page-title">心理健康专区</h2>
      <p class="page-desc">心理健康科普、调节技巧和求助渠道</p>
    </div>
    
    <ElCard class="mt-4">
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
                <img v-if="item.thumbnail" :src="item.thumbnail" alt="" class="cover-img" />
                <div v-else class="cover-placeholder">
                  <i :class="getResourceIcon(item.resourceType)" class="text-6xl text-gray-300" />
                </div>
              </div>
              <div class="resource-content">
                <div class="resource-header">
                  <h3 class="resource-title">{{ item.title }}</h3>
                  <ElTag v-if="item.isFeatured" type="warning" size="small">推荐</ElTag>
                </div>
                <div class="resource-tags" v-if="item.tags">
                  <ElTag v-for="tag in item.tags.split(',')" :key="tag" size="small" type="info">{{ tag }}</ElTag>
                </div>
                <div class="resource-meta">
                  <span class="meta-item"><i class="i-carbon-user" />{{ item.createdByName }}</span>
                  <span class="meta-item"><i class="i-carbon-view" />{{ item.viewCount || 0 }}</span>
                  <span class="meta-item"><i class="i-carbon-thumbs-up" />{{ item.likeCount || 0 }}</span>
                </div>
                <div class="resource-actions">
                  <ElButton type="primary" @click="handleViewResource(item)">阅读全文</ElButton>
                  <ElButton @click="handleLike(item)"><i class="i-carbon-thumbs-up mr-1" />点赞</ElButton>
                </div>
              </div>
            </ElCard>
          </div>
          <div v-else class="py-8"><ElEmpty description="暂无科普文章" /></div>
        </ElTabPane>
        
        <!-- 视频资源 -->
        <ElTabPane label="视频资源" name="videos">
          <div v-if="resources.length > 0" class="resources-grid">
            <ElCard 
              v-for="item in resources" 
              :key="item.id" 
              class="resource-card"
              shadow="hover"
            >
              <div class="resource-cover video-cover">
                <i class="i-carbon-play-filled text-6xl text-white" />
              </div>
              <div class="resource-content">
                <h3 class="resource-title">{{ item.title }}</h3>
                <div class="resource-meta">
                  <span class="meta-item"><i class="i-carbon-view" />{{ item.viewCount || 0 }}</span>
                  <span class="meta-item"><i class="i-carbon-thumbs-up" />{{ item.likeCount || 0 }}</span>
                </div>
                <ElButton type="primary" @click="handleViewResource(item)">观看视频</ElButton>
              </div>
            </ElCard>
          </div>
          <div v-else class="py-8"><ElEmpty description="暂无视频资源" /></div>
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
                <i class="i-carbon-idea text-4xl text-blue-500" />
              </div>
              <div class="technique-content">
                <h3 class="technique-title">{{ item.title }}</h3>
                <p class="technique-desc">{{ item.content?.substring(0, 150) }}...</p>
                <ElButton type="primary" link @click="handleViewResource(item)">查看详情 →</ElButton>
              </div>
            </ElCard>
          </div>
          <div v-else class="py-8"><ElEmpty description="暂无调节技巧" /></div>
        </ElTabPane>
        
        <!-- 求助渠道 -->
        <ElTabPane label="求助渠道" name="contacts">
          <div class="contacts-grid">
            <ElCard v-for="contact in contacts" :key="contact.name" class="contact-card">
              <div class="contact-header">
                <i class="i-carbon-phone text-4xl text-blue-500" />
                <h3 class="contact-name">{{ contact.name }}</h3>
              </div>
              <div class="contact-info">
                <div class="info-row"><i class="i-carbon-phone" /><span>{{ contact.phone }}</span></div>
                <div class="info-row"><i class="i-carbon-location" /><span>{{ contact.address }}</span></div>
                <div class="info-row"><i class="i-carbon-time" /><span>{{ contact.hours }}</span></div>
                <div v-if="contact.online" class="info-row">
                  <i class="i-carbon-chat" /><span class="text-green-500">支持在线咨询</span>
                </div>
              </div>
              <ElButton type="primary" @click="handleContact(contact)">立即联系</ElButton>
            </ElCard>
          </div>
        </ElTabPane>
      </ElTabs>
    </ElCard>

    <!-- 资源详情弹窗 -->
    <ElDialog v-model="detailDialogVisible" :title="currentResource?.title" width="800px" top="5vh">
      <div v-if="currentResource" class="resource-detail">
        <div class="detail-meta">
          <ElTag>{{ currentResource.categoryText }}</ElTag>
          <span class="text-gray-500 ml-2">{{ currentResource.createdByName }}</span>
          <span class="text-gray-400 ml-4">浏览 {{ currentResource.viewCount }} · 点赞 {{ currentResource.likeCount }}</span>
        </div>
        <div class="detail-content" v-html="currentResource.content"></div>
        <div v-if="currentResource.fileUrl" class="detail-file">
          <ElButton type="primary" @click="window.open(currentResource.fileUrl)">
            <i class="i-carbon-download mr-1" />下载附件
          </ElButton>
        </div>
      </div>
      <template #footer>
        <ElButton @click="detailDialogVisible = false">关闭</ElButton>
        <ElButton type="primary" @click="handleLike(currentResource!)">
          <i class="i-carbon-thumbs-up mr-1" />点赞
        </ElButton>
      </template>
    </ElDialog>
  </div>
</template>

<style scoped>
.page-container { padding: 20px; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 24px; font-weight: 600; margin-bottom: 8px; }
.page-desc { color: #666; font-size: 14px; }
.resources-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); gap: 20px; }
.resource-card { transition: all 0.3s; }
.resource-card:hover { transform: translateY(-4px); }
.resource-cover { height: 180px; background: #f5f7fa; border-radius: 8px; display: flex; align-items: center; justify-content: center; margin-bottom: 16px; overflow: hidden; }
.cover-img { width: 100%; height: 100%; object-fit: cover; }
.cover-placeholder { display: flex; align-items: center; justify-content: center; height: 100%; }
.video-cover { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.resource-content { padding: 0 4px; }
.resource-header { display: flex; justify-content: space-between; align-items: start; margin-bottom: 8px; }
.resource-title { font-size: 16px; font-weight: 600; flex: 1; margin-right: 8px; }
.resource-tags { display: flex; gap: 4px; flex-wrap: wrap; margin-bottom: 8px; }
.resource-meta { display: flex; gap: 16px; margin-bottom: 12px; font-size: 13px; color: #999; }
.meta-item { display: flex; align-items: center; gap: 4px; }
.resource-actions { display: flex; gap: 8px; }
.techniques-list { display: flex; flex-direction: column; gap: 16px; }
.technique-card { display: flex; gap: 20px; padding: 20px; }
.technique-icon { flex-shrink: 0; width: 60px; height: 60px; background: #f0f9ff; border-radius: 12px; display: flex; align-items: center; justify-content: center; }
.technique-content { flex: 1; }
.technique-title { font-size: 18px; font-weight: 600; margin-bottom: 8px; }
.technique-desc { font-size: 14px; color: #666; line-height: 1.6; margin-bottom: 12px; }
.contacts-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 20px; }
.contact-card { text-align: center; }
.contact-header { display: flex; flex-direction: column; align-items: center; gap: 12px; margin-bottom: 20px; }
.contact-name { font-size: 18px; font-weight: 600; }
.contact-info { text-align: left; margin-bottom: 20px; }
.info-row { display: flex; align-items: center; gap: 8px; padding: 8px 0; font-size: 14px; color: #666; }
.resource-detail { max-height: 70vh; overflow-y: auto; }
.detail-meta { margin-bottom: 20px; padding-bottom: 16px; border-bottom: 1px solid #eee; }
.detail-content { font-size: 15px; line-height: 1.8; color: #333; }
.detail-file { margin-top: 20px; padding-top: 16px; border-top: 1px solid #eee; }
</style>
