<script setup lang="ts">
import { ref, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';

defineOptions({ name: 'AdminScales' });

const activeTab = ref('all');
const searchText = ref('');
const dialogVisible = ref(false);
const dialogType = ref<'add' | 'edit'>('add');

const scaleForm = ref({
  id: null,
  name: '',
  code: '',
  category: '',
  description: '',
  dimensions: [] as any[],
  scoringRules: '',
  riskThresholds: {
    low: 60,
    medium: 80,
    high: 100
  },
  isPublic: true,
  status: 'active'
});

const scales = ref([
  {
    id: 1,
    name: 'SCL-90症状自评量表',
    code: 'SCL-90',
    category: '综合评估',
    dimensions: ['躯体化', '强迫症状', '人际关系', '抑郁', '焦虑'],
    questionCount: 90,
    isPublic: true,
    status: 'active',
    usageCount: 456,
    createTime: '2024-01-01',
    isCustom: false
  },
  {
    id: 2,
    name: 'SDS抑郁自评量表',
    code: 'SDS',
    category: '抑郁评估',
    dimensions: ['情感症状', '生理症状', '心理症状'],
    questionCount: 20,
    isPublic: true,
    status: 'active',
    usageCount: 234,
    createTime: '2024-01-01',
    isCustom: false
  },
  {
    id: 3,
    name: '自定义压力量表',
    code: 'CUSTOM-001',
    category: '压力评估',
    dimensions: ['学业压力', '人际压力', '家庭压力'],
    questionCount: 30,
    isPublic: false,
    status: 'pending',
    usageCount: 0,
    createTime: '2024-01-20',
    isCustom: true
  }
]);

const categories = ['综合评估', '抑郁评估', '焦虑评估', '压力评估', '人际关系', '其他'];

const statusMap: Record<string, { label: string; type: any }> = {
  active: { label: '启用', type: 'success' },
  inactive: { label: '禁用', type: 'info' },
  pending: { label: '待审核', type: 'warning' }
};

const filteredScales = computed(() => {
  let result = scales.value;
  
  if (activeTab.value !== 'all') {
    if (activeTab.value === 'custom') {
      result = result.filter(item => item.isCustom);
    } else {
      result = result.filter(item => item.status === activeTab.value);
    }
  }
  
  if (searchText.value) {
    result = result.filter(item => 
      item.name.includes(searchText.value) || 
      item.code.includes(searchText.value)
    );
  }
  
  return result;
});

function handleAdd() {
  dialogType.value = 'add';
  scaleForm.value = {
    id: null,
    name: '',
    code: '',
    category: '',
    description: '',
    dimensions: [],
    scoringRules: '',
    riskThresholds: { low: 60, medium: 80, high: 100 },
    isPublic: true,
    status: 'active'
  };
  dialogVisible.value = true;
}

function handleEdit(row: any) {
  dialogType.value = 'edit';
  scaleForm.value = { ...row };
  dialogVisible.value = true;
}

function handleSubmit() {
  ElMessage.success(dialogType.value === 'add' ? '添加成功' : '修改成功');
  dialogVisible.value = false;
}

function handleToggleStatus(row: any) {
  row.status = row.status === 'active' ? 'inactive' : 'active';
  ElMessage.success(`已${row.status === 'active' ? '启用' : '禁用'}量表`);
}

function handleTogglePublic(row: any) {
  row.isPublic = !row.isPublic;
  ElMessage.success(`已${row.isPublic ? '开放' : '关闭'}学生访问`);
}

function handleApprove(row: any) {
  ElMessageBox.confirm('确定要审核通过这个自定义量表吗？', '审核', {
    confirmButtonText: '通过',
    cancelButtonText: '取消',
    type: 'success'
  }).then(() => {
    row.status = 'active';
    ElMessage.success('审核通过');
  }).catch(() => {});
}

function handleReject(row: any) {
  ElMessageBox.prompt('请输入拒绝原因', '审核', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /.+/,
    inputErrorMessage: '请输入拒绝原因'
  }).then(() => {
    ElMessage.success('已拒绝');
  }).catch(() => {});
}

function handleDelete(row: any) {
  ElMessageBox.confirm('确定要删除这个量表吗？删除后无法恢复！', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = scales.value.findIndex(item => item.id === row.id);
    if (index > -1) {
      scales.value.splice(index, 1);
      ElMessage.success('删除成功');
    }
  }).catch(() => {});
}
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">量表管理</h2>
      <p class="page-desc">管理心理健康测评量表，设置计分规则和风险阈值</p>
    </div>
    
    <ElCard class="mt-4">
      <template #header>
        <div class="flex justify-between items-center">
          <ElTabs v-model="activeTab" class="flex-1">
            <ElTabPane label="全部量表" name="all" />
            <ElTabPane label="已启用" name="active" />
            <ElTabPane label="已禁用" name="inactive" />
            <ElTabPane label="待审核" name="pending" />
            <ElTabPane label="自定义量表" name="custom" />
          </ElTabs>
          <div class="flex gap-2">
            <ElInput 
              v-model="searchText" 
              placeholder="搜索量表" 
              style="width: 200px"
              clearable
            >
              <template #prefix>
                <i class="i-carbon-search" />
              </template>
            </ElInput>
            <ElButton type="primary" @click="handleAdd">
              <i class="i-carbon-add mr-1" />
              添加量表
            </ElButton>
          </div>
        </div>
      </template>
      
      <ElTable :data="filteredScales" stripe>
        <ElTableColumn prop="name" label="量表名称" min-width="200" />
        <ElTableColumn prop="code" label="量表编码" width="120" />
        <ElTableColumn prop="category" label="类别" width="120" />
        <ElTableColumn label="维度" min-width="200">
          <template #default="{ row }">
            <ElTag v-for="(dim, idx) in row.dimensions" :key="idx" size="small" class="mr-1">
              {{ dim }}
            </ElTag>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="questionCount" label="题目数" width="80" />
        <ElTableColumn label="状态" width="100">
          <template #default="{ row }">
            <ElTag :type="statusMap[row.status].type">
              {{ statusMap[row.status].label }}
            </ElTag>
          </template>
        </ElTableColumn>
        <ElTableColumn label="学生可见" width="100">
          <template #default="{ row }">
            <ElSwitch 
              v-model="row.isPublic" 
              @change="handleTogglePublic(row)"
            />
          </template>
        </ElTableColumn>
        <ElTableColumn prop="usageCount" label="使用次数" width="100" />
        <ElTableColumn label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <ElSpace>
              <ElButton v-if="row.status === 'pending'" type="success" link @click="handleApprove(row)">
                审核通过
              </ElButton>
              <ElButton v-if="row.status === 'pending'" type="warning" link @click="handleReject(row)">
                拒绝
              </ElButton>
              <ElButton type="primary" link @click="handleEdit(row)">
                编辑
              </ElButton>
              <ElButton 
                :type="row.status === 'active' ? 'warning' : 'success'" 
                link
                @click="handleToggleStatus(row)"
              >
                {{ row.status === 'active' ? '禁用' : '启用' }}
              </ElButton>
              <ElButton type="danger" link @click="handleDelete(row)">
                删除
              </ElButton>
            </ElSpace>
          </template>
        </ElTableColumn>
      </ElTable>
    </ElCard>
    
    <!-- 添加/编辑对话框 -->
    <ElDialog 
      v-model="dialogVisible" 
      :title="dialogType === 'add' ? '添加量表' : '编辑量表'" 
      width="700px"
    >
      <ElForm :model="scaleForm" label-width="120px">
        <ElFormItem label="量表名称" required>
          <ElInput v-model="scaleForm.name" placeholder="请输入量表名称" />
        </ElFormItem>
        <ElFormItem label="量表编码" required>
          <ElInput v-model="scaleForm.code" placeholder="请输入量表编码" />
        </ElFormItem>
        <ElFormItem label="量表类别" required>
          <ElSelect v-model="scaleForm.category" placeholder="请选择类别" class="w-full">
            <ElOption v-for="cat in categories" :key="cat" :label="cat" :value="cat" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="量表描述">
          <ElInput 
            v-model="scaleForm.description" 
            type="textarea" 
            :rows="3"
            placeholder="请输入量表描述"
          />
        </ElFormItem>
        <ElFormItem label="风险阈值">
          <div class="flex gap-4 items-center w-full">
            <div class="flex-1">
              <span class="text-sm text-gray-500">低风险 ≤</span>
              <ElInputNumber v-model="scaleForm.riskThresholds.low" :min="0" :max="100" class="w-full" />
            </div>
            <div class="flex-1">
              <span class="text-sm text-gray-500">中风险 ≤</span>
              <ElInputNumber v-model="scaleForm.riskThresholds.medium" :min="0" :max="100" class="w-full" />
            </div>
            <div class="flex-1">
              <span class="text-sm text-gray-500">高风险 ></span>
              <ElInputNumber v-model="scaleForm.riskThresholds.high" :min="0" :max="100" class="w-full" />
            </div>
          </div>
        </ElFormItem>
        <ElFormItem label="学生可见">
          <ElSwitch v-model="scaleForm.isPublic" />
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="dialogVisible = false">取消</ElButton>
        <ElButton type="primary" @click="handleSubmit">确定</ElButton>
      </template>
    </ElDialog>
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
</style>
