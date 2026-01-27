<script setup lang="ts">
import { ref } from 'vue';
import { ElMessage } from 'element-plus';

defineOptions({ name: 'HealthZone' });

const activeTab = ref('articles');

const articles = ref([
  {
    id: 1,
    title: '如何应对考试焦虑',
    category: '情绪管理',
    author: '张老师',
    views: 856,
    likes: 123,
    cover: '',
    summary: '考试焦虑是大学生常见的心理问题，本文介绍有效的应对方法...',
    publishTime: '2024-01-20'
  },
  {
    id: 2,
    title: '大学生人际交往技巧',
    category: '人际关系',
    author: '李老师',
    views: 623,
    likes: 98,
    cover: '',
    summary: '良好的人际关系是心理健康的重要保障，掌握这些技巧...',
    publishTime: '2024-01-18'
  }
]);

const activities = ref([
  {
    id: 1,
    title: '心理健康讲座：压力管理',
    time: '2024-01-28 19:00',
    location: '学术报告厅',
    speaker: '王教授',
    status: 'upcoming',
    participants: 156
  },
  {
    id: 2,
    title: '团体心理辅导活动',
    time: '2024-01-30 14:00',
    location: '心理咨询中心',
    speaker: '李老师',
    status: 'upcoming',
    participants: 24
  }
]);

const contacts = ref([
  {
    name: '学校心理咨询中心',
    phone: '0571-88888888',
    address: '行政楼3楼',
    hours: '周一至周五 9:00-17:00',
    online: true
  },
  {
    name: '24小时心理援助热线',
    phone: '400-123-4567',
    address: '全天候服务',
    hours: '7×24小时',
    online: false
  }
]);

function handleReadArticle(article: any) {
  ElMessage.info(`阅读文章：${article.title}`);
}

function handleJoinActivity(activity: any) {
  ElMessage.success(`报名成功：${activity.title}`);
}

function handleContact(contact: any) {
  ElMessage.info(`联系：${contact.name}`);
}
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">心理健康专区</h2>
      <p class="page-desc">心理健康科普、活动通知和求助渠道</p>
    </div>
    
    <ElCard class="mt-4">
      <ElTabs v-model="activeTab">
        <!-- 科普文章 -->
        <ElTabPane label="科普文章" name="articles">
          <div class="articles-grid">
            <ElCard 
              v-for="article in articles" 
              :key="article.id" 
              class="article-card"
              shadow="hover"
            >
              <div class="article-cover">
                <div class="cover-placeholder">
                  <i class="i-carbon-document text-6xl text-gray-300" />
                </div>
              </div>
              <div class="article-content">
                <div class="article-header">
                  <h3 class="article-title">{{ article.title }}</h3>
                  <ElTag size="small">{{ article.category }}</ElTag>
                </div>
                <div class="article-summary">{{ article.summary }}</div>
                <div class="article-meta">
                  <span class="meta-item">
                    <i class="i-carbon-user" />
                    {{ article.author }}
                  </span>
                  <span class="meta-item">
                    <i class="i-carbon-view" />
                    {{ article.views }}
                  </span>
                  <span class="meta-item">
                    <i class="i-carbon-thumbs-up" />
                    {{ article.likes }}
                  </span>
                  <span class="meta-item">
                    <i class="i-carbon-time" />
                    {{ article.publishTime }}
                  </span>
                </div>
                <ElButton type="primary" @click="handleReadArticle(article)">
                  阅读全文
                </ElButton>
              </div>
            </ElCard>
          </div>
        </ElTabPane>
        
        <!-- 活动通知 -->
        <ElTabPane label="活动通知" name="activities">
          <div class="activities-list">
            <ElCard 
              v-for="activity in activities" 
              :key="activity.id" 
              class="activity-card"
              shadow="hover"
            >
              <div class="activity-header">
                <h3 class="activity-title">{{ activity.title }}</h3>
                <ElTag type="success">即将开始</ElTag>
              </div>
              <div class="activity-info">
                <div class="info-item">
                  <i class="i-carbon-time" />
                  <span>{{ activity.time }}</span>
                </div>
                <div class="info-item">
                  <i class="i-carbon-location" />
                  <span>{{ activity.location }}</span>
                </div>
                <div class="info-item">
                  <i class="i-carbon-user-speaker" />
                  <span>主讲：{{ activity.speaker }}</span>
                </div>
                <div class="info-item">
                  <i class="i-carbon-user-multiple" />
                  <span>{{ activity.participants }}人已报名</span>
                </div>
              </div>
              <ElButton type="primary" @click="handleJoinActivity(activity)">
                立即报名
              </ElButton>
            </ElCard>
          </div>
        </ElTabPane>
        
        <!-- 求助渠道 -->
        <ElTabPane label="求助渠道" name="contacts">
          <div class="contacts-grid">
            <ElCard 
              v-for="contact in contacts" 
              :key="contact.name" 
              class="contact-card"
            >
              <div class="contact-header">
                <i class="i-carbon-phone text-4xl text-blue-500" />
                <h3 class="contact-name">{{ contact.name }}</h3>
              </div>
              <div class="contact-info">
                <div class="info-row">
                  <i class="i-carbon-phone" />
                  <span>{{ contact.phone }}</span>
                </div>
                <div class="info-row">
                  <i class="i-carbon-location" />
                  <span>{{ contact.address }}</span>
                </div>
                <div class="info-row">
                  <i class="i-carbon-time" />
                  <span>{{ contact.hours }}</span>
                </div>
                <div v-if="contact.online" class="info-row">
                  <i class="i-carbon-chat" />
                  <span class="text-green-500">支持在线咨询</span>
                </div>
              </div>
              <ElButton type="primary" @click="handleContact(contact)">
                立即联系
              </ElButton>
            </ElCard>
          </div>
        </ElTabPane>
      </ElTabs>
    </ElCard>
  </div>
</template>

<style scoped>
.page-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 8px;
}

.page-desc {
  color: #666;
  font-size: 14px;
}

.articles-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.article-card {
  transition: all 0.3s;
}

.article-card:hover {
  transform: translateY(-4px);
}

.article-cover {
  margin-bottom: 16px;
}

.cover-placeholder {
  height: 200px;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.article-content {
  padding: 0 4px;
}

.article-header {
  display: flex;
  justify-content: space-between;
  align-items: start;
  margin-bottom: 12px;
}

.article-title {
  font-size: 16px;
  font-weight: 600;
  flex: 1;
  margin-right: 8px;
}

.article-summary {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin-bottom: 12px;
}

.article-meta {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
  font-size: 13px;
  color: #999;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.activities-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.activity-card {
  transition: all 0.3s;
}

.activity-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.activity-title {
  font-size: 18px;
  font-weight: 600;
}

.activity-info {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-bottom: 16px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #666;
}

.contacts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.contact-card {
  text-align: center;
}

.contact-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.contact-name {
  font-size: 18px;
  font-weight: 600;
}

.contact-info {
  text-align: left;
  margin-bottom: 20px;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  font-size: 14px;
  color: #666;
}
</style>
