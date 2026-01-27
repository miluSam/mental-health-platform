<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { fetchAllHelpContacts, createHelpContact, updateHelpContact, deleteHelpContact, toggleHelpContactEnabled } from '@/service/api';

defineOptions({ name: 'TeacherHelpContacts' });

const loading = ref(false);
const contacts = ref<Api.HelpContact.HelpContactVO[]>([]);

const dialogVisible = ref(false);
const dialogTitle = ref('新增求助渠道');
const editingId = ref<number | null>(null);
const formData = ref<Api.HelpContact.HelpContactRequest>({
  name: '',
  phone: '',
  address: '',
  hours: '',
  online: false,
  description: '',
  sortOrder: 0,
  isEnabled: true
});

async function loadContacts() {
  loading.value = true;
  try {
    const { data, error } = await fetchAllHelpContacts();
    if (!error && data) {
      contacts.value = data;
    }
  } finally {
    loading.value = false;
  }
}

function handleAdd() {
  editingId.value = null;
  dialogTitle.value = '新增求助渠道';
  formData.value = {
    name: '',
    phone: '',
    address: '',
    hours: '',
    online: false,
    description: '',
    sortOrder: 0,
    isEnabled: true
  };
  dialogVisible.value = true;
}

function handleEdit(row: Api.HelpContact.HelpContactVO) {
  editingId.value = row.id;
  dialogTitle.value = '编辑求助渠道';
  formData.value = {
    name: row.name,
    phone: row.phone,
    address: row.address,
    hours: row.hours,
    online: row.online,
    description: row.description,
    sortOrder: row.sortOrder,
    isEnabled: row.isEnabled
  };
  dialogVisible.value = true;
}

async function handleSubmit() {
  if (!formData.value.name) {
    ElMessage.warning('请输入渠道名称');
    return;
  }
  
  loading.value = true;
  try {
    if (editingId.value) {
      const { error } = await updateHelpContact(editingId.value, formData.value);
      if (!error) {
        ElMessage.success('更新成功');
        dialogVisible.value = false;
        loadContacts();
      }
    } else {
      const { error } = await createHelpContact(formData.value);
      if (!error) {
        ElMessage.success('创建成功');
        dialogVisible.value = false;
        loadContacts();
      }
    }
  } finally {
    loading.value = false;
  }
}

async function handleDelete(row: Api.HelpContact.HelpContactVO) {
  try {
    await ElMessageBox.confirm(`确定删除求助渠道"${row.name}"吗？`, '确认删除', {
      type: 'warning'
    });
    const { error } = await deleteHelpContact(row.id);
    if (!error) {
      ElMessage.success('删除成功');
      loadContacts();
    }
  } catch {}
}

async function handleToggle(row: Api.HelpContact.HelpContactVO, newStatus: boolean) {
  const { error } = await toggleHelpContactEnabled(row.id, newStatus);
  if (error) {
    // 如果失败，恢复原状态
    row.isEnabled = !newStatus;
    ElMessage.error('操作失败');
  } else {
    ElMessage.success(newStatus ? '已启用' : '已禁用');
  }
}

onMounted(() => {
  loadContacts();
});
</script>

<template>
  <div class="page-container" v-loading="loading">
    <div class="page-header">
      <h2 class="page-title">求助渠道管理</h2>
      <p class="page-desc">管理心理健康专区的求助渠道信息</p>
    </div>
    
    <ElCard class="mt-4">
      <template #header>
        <div class="flex justify-between items-center">
          <span>求助渠道列表</span>
          <ElButton type="primary" @click="handleAdd">
            <i class="i-carbon-add mr-1" />新增渠道
          </ElButton>
        </div>
      </template>
      
      <ElTable :data="contacts" stripe>
        <ElTableColumn prop="name" label="渠道名称" min-width="150" />
        <ElTableColumn prop="phone" label="联系电话" min-width="130" />
        <ElTableColumn prop="address" label="地址" min-width="150" />
        <ElTableColumn prop="hours" label="服务时间" min-width="150" />
        <ElTableColumn prop="online" label="在线咨询" width="100" align="center">
          <template #default="{ row }">
            <ElTag :type="row.online ? 'success' : 'info'" size="small">
              {{ row.online ? '支持' : '不支持' }}
            </ElTag>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="sortOrder" label="排序" width="80" align="center" />
        <ElTableColumn prop="isEnabled" label="状态" width="100" align="center">
          <template #default="{ row }">
            <ElSwitch v-model="row.isEnabled" @change="(val: boolean) => handleToggle(row, val)" />
          </template>
        </ElTableColumn>
        <ElTableColumn label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <ElButton type="primary" link @click="handleEdit(row)">编辑</ElButton>
            <ElButton type="danger" link @click="handleDelete(row)">删除</ElButton>
          </template>
        </ElTableColumn>
      </ElTable>
    </ElCard>

    <!-- 编辑弹窗 -->
    <ElDialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <ElForm :model="formData" label-width="100px">
        <ElFormItem label="渠道名称" required>
          <ElInput v-model="formData.name" placeholder="如：学校心理咨询中心" />
        </ElFormItem>
        <ElFormItem label="联系电话">
          <ElInput v-model="formData.phone" placeholder="如：0571-88888888" />
        </ElFormItem>
        <ElFormItem label="地址">
          <ElInput v-model="formData.address" placeholder="如：行政楼3楼" />
        </ElFormItem>
        <ElFormItem label="服务时间">
          <ElInput v-model="formData.hours" placeholder="如：周一至周五 9:00-17:00" />
        </ElFormItem>
        <ElFormItem label="在线咨询">
          <ElSwitch v-model="formData.online" />
        </ElFormItem>
        <ElFormItem label="描述">
          <ElInput v-model="formData.description" type="textarea" :rows="3" placeholder="渠道描述信息" />
        </ElFormItem>
        <ElFormItem label="排序">
          <ElInputNumber v-model="formData.sortOrder" :min="0" />
        </ElFormItem>
        <ElFormItem label="启用状态">
          <ElSwitch v-model="formData.isEnabled" />
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="dialogVisible = false">取消</ElButton>
        <ElButton type="primary" @click="handleSubmit" :loading="loading">确定</ElButton>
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
