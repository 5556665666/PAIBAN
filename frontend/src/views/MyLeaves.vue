<template>
  <div>
    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>提交请假申请</span>
        </div>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 600px">
        <el-form-item label="申请类型" prop="type">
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
        <el-form-item label="请假原因">
          <el-input v-model="form.reason" type="textarea" :rows="3" placeholder="请输入请假原因" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">提交申请</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>我的请假记录</span>
          <el-select v-model="filterStatus" placeholder="筛选状态" clearable style="width: 120px" @change="fetchList">
            <el-option label="待审批" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已驳回" value="REJECTED" />
          </el-select>
        </div>
      </template>
      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="requestNo" label="申请单号" width="140" />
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
        <el-table-column prop="approveComment" label="审批意见" width="160">
          <template #default="{ row }">
            <span style="color: #909399; font-size: 13px">{{ row.approveComment || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="提交时间" width="170" />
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
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance } from 'element-plus'
import { leaveRequestApi } from '@/api'
import type { LeaveRequestResponse, LeaveRequestCreateRequest } from '@/api/types'

const typeMap: Record<string, string> = { LEAVE: '请假', SWAP: '调班', CHANGE_SHIFT: '换班' }
const statusMap: Record<string, string> = { PENDING: '待审批', APPROVED: '已通过', REJECTED: '已驳回' }
const loading = ref(false)
const submitting = ref(false)
const list = ref<LeaveRequestResponse[]>([])
const page = ref(0)
const pageSize = ref(20)
const total = ref(0)
const filterStatus = ref('')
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

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await leaveRequestApi.create(form)
    ElMessage.success('申请已提交')
    Object.assign(form, { type: 'LEAVE', startDate: '', endDate: '', reason: '' })
    fetchList()
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '提交失败')
  } finally {
    submitting.value = false
  }
}

onMounted(fetchList)
</script>
