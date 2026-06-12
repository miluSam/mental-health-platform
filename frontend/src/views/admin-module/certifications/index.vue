<script setup lang="tsx">
import { ref, onMounted } from 'vue';
import { ElButton, ElMessage, ElTag, ElMessageBox } from 'element-plus';
import { fetchCertificationList, reviewCertification } from '@/service/api/certification';

defineOptions({ name: 'AdminCertifications' });

const loading = ref(false);
const tableData = ref<Api.Certification.CertificationVO[]>([]);
const total = ref(0);

const searchParams = ref({
  page: 1,
  size: 10,
  status: '',
  certificationType: '',
  keyword: ''
});

// 详情弹窗
const detailVisible = ref(false);
const currentDetail = ref<Api.Certification.CertificationVO | null>(null);

// 审核弹窗
const reviewVisible = ref(false);
const reviewForm = ref({
  certificationId: 0,
  approved: true,
  reviewComment: ''
});

// 图片预览
const previewVisible = ref(false);
const previewImage = ref('');

async function loadData() {
  loading.value = true;
  try {
    const { data, error } = await fetchCertificationList(searchParams.value);
    if (!error && data) {
      tableData.value = data.records || [];
      total.value = data.total || 0;
    }
  } catch (error) {
    console.error('加载数据失败:', error);
  } finally {
    loading.value = false;
  }
}

function handleSearch() {
  searchParams.value.page = 1;
  loadData();
}

function handleReset() {
  searchParams.value = {
    page: 1,
    size: 10,
    status: '',
    certificationType: '',
    keyword: ''
  };
  loadData();
}

function handlePageChange(page: number) {
  searchParams.value.page = page;
  loadData();
}

function handleSizeChange(size: number) {
  searchParams.value.size = size;
  searchParams.value.page = 1;
  loadData();
}

function viewDetail(row: Api.Certification.CertificationVO) {
  currentDetail.value = row;
  detailVisible.value = true;
}

function openReviewDialog(row: Api.Certification.CertificationVO, approved: boolean) {
  reviewForm.value = {
    certificationId: row.id,
    approved,
    reviewComment: ''
  };
  reviewVisible.value = true;
}

async function handleReview() {
  if (!reviewForm.value.approved && !reviewForm.value.reviewComment) {
    ElMessage.error('拒绝时请填写拒绝原因');
    return;
  }
  
  try {
    const { error } = await reviewCertification(reviewForm.value);
    if (!error) {
      ElMessage.success(reviewForm.value.approved ? '已通过审核' : '已拒绝申请');
      reviewVisible.value = false;
      detailVisible.value = false;  // 同时关闭详情弹窗
      loadData();
    }
  } catch (error) {
    console.error('审核失败:', error);
  }
}

function previewImg(url: string) {
  previewImage.value = getImageUrl(url);
  previewVisible.value = true;
}

function getImageUrl(url: string) {
  if (!url) return '';
  if (url.startsWith('http')) return url;
  const baseUrl = import.meta.env.DEV ? 'http://localhost:8080/api' : '';
  return baseUrl + url;
}

function getStatusType(status: string) {
  const typeMap: Record<string, 'info' | 'warning' | 'success' | 'danger'> = {
    PENDING: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger'
  };
  return typeMap[status] || 'info';
}

onMounted(() => {
  loadData();
});
</script>

<template>
  <div class="min-h-500px flex-col-stretch gap-16px overflow-hidden lt-sm:overflow-auto">
    <!-- 搜索区域 -->
    <ElCard>
      <ElForm inline>
        <ElFormItem label="认证类型">
          <ElSelect v-model="searchParams.certificationType" placeholder="全部" clearable style="width: 150px">
            <ElOption label="心理咨询师认证" value="COUNSELOR" />
            <ElOption label="教师资质认证" value="QUALIFICATION" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="审核状态">
          <ElSelect v-model="searchParams.status" placeholder="全部" clearable style="width: 120px">
            <ElOption label="待审核" value="PENDING" />
            <ElOption label="已通过" value="APPROVED" />
            <ElOption label="已拒绝" value="REJECTED" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="关键词">
          <ElInput v-model="searchParams.keyword" placeholder="教师姓名/工号" clearable style="width: 180px" />
        </ElFormItem>
        <ElFormItem>
          <ElButton type="primary" @click="handleSearch">搜索</ElButton>
          <ElButton @click="handleReset">重置</ElButton>
        </ElFormItem>
      </ElForm>
    </ElCard>

    <!-- 表格区域 -->
    <ElCard class="flex-1">
      <template #header>
        <div class="flex items-center justify-between">
          <span>认证审核</span>
          <ElButton @click="loadData">
            <template #icon><icon-mdi-refresh /></template>
            刷新
          </ElButton>
        </div>
      </template>

      <ElTable v-loading="loading" :data="tableData" stripe border>
        <ElTableColumn prop="teacherName" label="教师姓名" width="100" />
        <ElTableColumn prop="teacherNo" label="工号" width="100" />
        <ElTableColumn prop="department" label="部门" width="120" />
        <ElTableColumn prop="certificationTypeText" label="认证类型" width="130" />
        <ElTableColumn prop="certificateName" label="证书名称" min-width="150" />
        <ElTableColumn prop="certificateNo" label="证书编号" width="130" />
        <ElTableColumn prop="issuingAuthority" label="发证机构" width="130" />
        <ElTableColumn prop="statusText" label="状态" width="100" align="center">
          <template #default="{ row }">
            <ElTag :type="getStatusType(row.status)" size="small">
              {{ row.statusText }}
            </ElTag>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="createdTime" label="申请时间" width="160">
          <template #default="{ row }">
            {{ row.createdTime?.substring(0, 16) }}
          </template>
        </ElTableColumn>
        <ElTableColumn label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <ElButton type="primary" link size="small" @click="viewDetail(row)">查看</ElButton>
            <template v-if="row.status === 'PENDING'">
              <ElButton type="success" link size="small" @click="openReviewDialog(row, true)">通过</ElButton>
              <ElButton type="danger" link size="small" @click="openReviewDialog(row, false)">拒绝</ElButton>
            </template>
          </template>
        </ElTableColumn>
      </ElTable>

      <div class="mt-16px flex justify-end">
        <ElPagination
          v-model:current-page="searchParams.page"
          v-model:page-size="searchParams.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
        />
      </div>
    </ElCard>

    <!-- 详情弹窗 -->
    <ElDialog v-model="detailVisible" title="认证申请详情" width="800px">
      <template v-if="currentDetail">
        <ElDescriptions :column="2" border>
          <ElDescriptionsItem label="教师姓名">{{ currentDetail.teacherName }}</ElDescriptionsItem>
          <ElDescriptionsItem label="工号">{{ currentDetail.teacherNo }}</ElDescriptionsItem>
          <ElDescriptionsItem label="部门">{{ currentDetail.department }}</ElDescriptionsItem>
          <ElDescriptionsItem label="认证类型">{{ currentDetail.certificationTypeText }}</ElDescriptionsItem>
          <ElDescriptionsItem label="证书名称">{{ currentDetail.certificateName }}</ElDescriptionsItem>
          <ElDescriptionsItem label="证书编号">{{ currentDetail.certificateNo || '-' }}</ElDescriptionsItem>
          <ElDescriptionsItem label="发证机构">{{ currentDetail.issuingAuthority || '-' }}</ElDescriptionsItem>
          <ElDescriptionsItem label="发证日期">{{ currentDetail.issueDate || '-' }}</ElDescriptionsItem>
          <ElDescriptionsItem label="有效期至">{{ currentDetail.expiryDate || '-' }}</ElDescriptionsItem>
          <ElDescriptionsItem label="申请状态">
            <ElTag :type="getStatusType(currentDetail.status)">{{ currentDetail.statusText }}</ElTag>
          </ElDescriptionsItem>
          <ElDescriptionsItem label="申请时间" :span="2">{{ currentDetail.createdTime }}</ElDescriptionsItem>
          <ElDescriptionsItem v-if="currentDetail.applicationReason" label="申请说明" :span="2">
            {{ currentDetail.applicationReason }}
          </ElDescriptionsItem>
          <ElDescriptionsItem v-if="currentDetail.status !== 'PENDING'" label="审核人">
            {{ currentDetail.reviewerName || '-' }}
          </ElDescriptionsItem>
          <ElDescriptionsItem v-if="currentDetail.status !== 'PENDING'" label="审核时间">
            {{ currentDetail.reviewTime || '-' }}
          </ElDescriptionsItem>
          <ElDescriptionsItem v-if="currentDetail.reviewComment" label="审核意见" :span="2">
            {{ currentDetail.reviewComment }}
          </ElDescriptionsItem>
        </ElDescriptions>

        <div class="mt-20px">
          <div class="mb-10px font-bold">证件照片</div>
          <div class="flex gap-16px flex-wrap">
            <div v-if="currentDetail.certificateImage" class="image-item">
              <div class="image-label">证书照片</div>
              <ElImage
                :src="getImageUrl(currentDetail.certificateImage)"
                :preview-src-list="[getImageUrl(currentDetail.certificateImage)]"
                fit="cover"
                class="cert-image"
              />
            </div>
            <div v-if="currentDetail.idCardFront" class="image-item">
              <div class="image-label">身份证正面</div>
              <ElImage
                :src="getImageUrl(currentDetail.idCardFront)"
                :preview-src-list="[getImageUrl(currentDetail.idCardFront)]"
                fit="cover"
                class="id-image"
              />
            </div>
            <div v-if="currentDetail.idCardBack" class="image-item">
              <div class="image-label">身份证背面</div>
              <ElImage
                :src="getImageUrl(currentDetail.idCardBack)"
                :preview-src-list="[getImageUrl(currentDetail.idCardBack)]"
                fit="cover"
                class="id-image"
              />
            </div>
          </div>
        </div>
      </template>

      <template #footer>
        <ElButton @click="detailVisible = false">关闭</ElButton>
        <template v-if="currentDetail?.status === 'PENDING'">
          <ElButton type="success" @click="openReviewDialog(currentDetail!, true)">通过</ElButton>
          <ElButton type="danger" @click="openReviewDialog(currentDetail!, false)">拒绝</ElButton>
        </template>
      </template>
    </ElDialog>

    <!-- 审核弹窗 -->
    <ElDialog v-model="reviewVisible" :title="reviewForm.approved ? '通过认证' : '拒绝认证'" width="500px">
      <ElForm label-width="100px">
        <ElFormItem label="审核结果">
          <ElTag :type="reviewForm.approved ? 'success' : 'danger'">
            {{ reviewForm.approved ? '通过' : '拒绝' }}
          </ElTag>
        </ElFormItem>
        <ElFormItem label="审核意见" :required="!reviewForm.approved">
          <ElInput
            v-model="reviewForm.reviewComment"
            type="textarea"
            :rows="4"
            :placeholder="reviewForm.approved ? '选填' : '请填写拒绝原因'"
          />
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="reviewVisible = false">取消</ElButton>
        <ElButton :type="reviewForm.approved ? 'success' : 'danger'" @click="handleReview">
          确认{{ reviewForm.approved ? '通过' : '拒绝' }}
        </ElButton>
      </template>
    </ElDialog>
  </div>
</template>

<style scoped>
.image-item {
  text-align: center;
}

.image-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}

.cert-image {
  width: 200px;
  height: 150px;
  border-radius: 6px;
}

.id-image {
  width: 150px;
  height: 100px;
  border-radius: 6px;
}
</style>
