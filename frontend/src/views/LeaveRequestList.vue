<template>
  <el-card>
    <template #header>
      <div style="display: flex; justify-content: space-between; align-items: center">
        <span>请假申请</span>
        <div>
          <el-select v-model="filterStatus" placeholder="筛选状态" clearable style="width: 120px; margin-right: 12px" @change="fetchList">
            <el-option label="待审批" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已驳回" value="REJECTED" />
          </el-select>
          <el-button type="primary" @click="openDialog()">提交申请</el-button>
        </div>
      </div>
    </template>
    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="requestNo" label="申请单号" width="140" />
      <el-table-column prop="employeeName" label="申请人" width="100" />
      <el-table-column prop="type" label="类型" width="100">
        <template #default="{ row }">
          <el-tag :type="row.type === 'LEAVE' ? 'warning' : row.type === 'SWAP' ? 'success' : 'info'">{{ typeMap[row.type] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="时间" width="200">
        <template #default="{ row }">
          {{ row.startDate }} ~ {{ row.endDate }}
          <span v-if="row.startTime"> {{ row.startTime?.substring(0, 5) }}-{{ row.endTime?.substring(0, 5) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="reason" label="原因" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'PENDING' ? 'warning' : row.status === 'APPROVED' ? 'success' : 'danger'">{{ statusMap[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="approvedByName" label="审批人" width="100" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === 'PENDING' && authStore.isAdmin">
            <el-button size="small" type="success" @click="handleApprove(row.id)">通过</el-button>
            <el-button size="small" type="danger" @click="handleReject(row.id)">驳回</el-button>
          </template>
          <span v-else style="color: #909399; font-size: 12px">{{ row.approveComment || '-' }}</span>
        </template>
      </el-table-column>
    </el-table>
    <div style="margin-top: 16px; display: flex; justify-content: flex-end">
      <el-pagination
        :current-page="page + 1"
        @update:current-page="(val: number) => { page = val - 1; fetchList() }"
        :page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
      />
    </div>

    <el-dialog v-model="dialogVisible" title="提交申请" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="类型" prop="type">
          <el-select v-model="form.type" style="width: 100%">
            <el-option label="请假" value="LEAVE" />
            <el-option label="调班" value="SWAP" />
            <el-option label="换班" value="CHANGE_SHIFT" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="原因">
          <el-input v-model="form.reason" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance } from 'element-plus'
import { leaveRequestApi } from '@/api'
import { useAuthStore } from '@/stores/auth'
import type { LeaveRequestResponse, LeaveRequestCreateRequest } from '@/api/types'

const typeMap: Record<string, string> = { LEAVE: '请假', SWAP: '调班', CHANGE_SHIFT: '换班' }
const statusMap: Record<string, string> = { PENDING: '待审批', APPROVED: '已通过', REJECTED: '已驳回' }
const authStore = useAuthStore()
const loading = ref(false)
const list = ref<LeaveRequestResponse[]>([])
const page = ref(0)
const pageSize = ref(20)
const total = ref(0)
const filterStatus = ref('')
const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref<FormInstance>()

const form = reactive<LeaveRequestCreateRequest>({
  type: 'LEAVE',
  startDate: '',
  endDate: '',
  reason: ''
})

const rules = {
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }]
}

async function fetchList() {
  loading.value = true
  try {
    const params: any = { page: page.value, pageSize: pageSize.value }
    if (filterStatus.value) params.status = filterStatus.value
    const res = await leaveRequestApi.getAll(params)
    list.value = res.data.content
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function openDialog() {
  Object.assign(form, { type: 'LEAVE', startDate: '', endDate: '', reason: '' })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await leaveRequestApi.create(form)
    ElMessage.success('申请已提交')
    dialogVisible.value = false
    fetchList()
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '提交失败')
  } finally {
    submitting.value = false
  }
}

async function handleApprove(id: number) {
  const { value } = await ElMessageBox.prompt('审批意见（可选）', '审批通过', { confirmButtonText: '通过', cancelButtonText: '取消', inputPlaceholder: '请输入审批意见' }).catch(() => ({ value: '' }))
  try {
    await leaveRequestApi.approve(id, { comment: value })
    ElMessage.success('已通过')
    fetchList()
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '操作失败')
  }
}

async function handleReject(id: number) {
  const { value } = await ElMessageBox.prompt('请输入驳回原因', '驳回申请', { confirmButtonText: '驳回', cancelButtonText: '取消', inputPlaceholder: '驳回原因' }).catch(() => ({ value: '' }))
  if (!value) { ElMessage.warning('请输入驳回原因'); return }
  try {
    await leaveRequestApi.reject(id, { comment: value })
    ElMessage.success('已驳回')
    fetchList()
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '操作失败')
  }
}

onMounted(fetchList)
</script>
