<template>
  <el-card>
    <template #header>
      <div style="display: flex; justify-content: space-between; align-items: center">
        <span>排班版本</span>
        <div style="display: flex; gap: 12px; align-items: center">
          <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始" end-placeholder="结束" value-format="YYYY-MM-DD" @change="fetchList" />
        </div>
      </div>
    </template>
    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="versionNumber" label="版本号" width="80" />
      <el-table-column prop="orgName" label="组织" width="120" />
      <el-table-column label="周期" width="200">
        <template #default="{ row }">{{ row.startDate }} ~ {{ row.endDate }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'PUBLISHED' ? 'success' : row.status === 'DRAFT' ? 'warning' : 'info'">{{ statusMap[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdByName" label="创建人" width="100" />
      <el-table-column prop="createdAt" label="创建时间" width="180" />
      <el-table-column label="操作" width="320" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 'DRAFT'" size="small" type="success" @click="handlePublish(row.id)">发布</el-button>
          <el-button v-if="row.status === 'PUBLISHED'" size="small" type="warning" @click="handleRevoke(row.id)">撤回</el-button>
          <el-button size="small" @click="openCopyDialog(row)">复制</el-button>
          <el-button v-if="row.status === 'DRAFT'" size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="copyVisible" title="复制排班到其他周期" width="450px" destroy-on-close>
      <el-form :model="copyForm" label-width="100px">
        <el-form-item label="目标开始日期">
          <el-date-picker v-model="copyForm.targetStartDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="目标结束日期">
          <el-date-picker v-model="copyForm.targetEndDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="跳过节假日">
          <el-switch v-model="copyForm.skipHolidays" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="copyVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleCopy">确定</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { scheduleVersionApi } from '@/api'
import type { ScheduleVersionResponse, ScheduleCopyRequest } from '@/api/types'

const statusMap: Record<string, string> = { DRAFT: '草稿', PUBLISHED: '已发布', REVOKED: '已撤回' }
const loading = ref(false)
const list = ref<ScheduleVersionResponse[]>([])
const dateRange = ref<string[]>([])
const copyVisible = ref(false)
const submitting = ref(false)
const copySourceId = ref(0)
const copyForm = reactive<ScheduleCopyRequest>({
  targetStartDate: '',
  targetEndDate: '',
  skipHolidays: false
})

async function fetchList() {
  loading.value = true
  try {
    const params: any = {}
    if (dateRange.value?.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await scheduleVersionApi.getAll(params)
    list.value = res.data
  } finally {
    loading.value = false
  }
}

async function handlePublish(id: number) {
  await ElMessageBox.confirm('确定发布该排班？发布后员工将可见', '提示', { type: 'warning' })
  try {
    await scheduleVersionApi.publish(id)
    ElMessage.success('发布成功')
    fetchList()
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '发布失败')
  }
}

async function handleRevoke(id: number) {
  await ElMessageBox.confirm('确定撤回该排班？', '提示', { type: 'warning' })
  try {
    await scheduleVersionApi.revoke(id)
    ElMessage.success('撤回成功')
    fetchList()
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '撤回失败')
  }
}

function openCopyDialog(row: ScheduleVersionResponse) {
  copySourceId.value = row.id
  Object.assign(copyForm, { targetStartDate: '', targetEndDate: '', skipHolidays: false })
  copyVisible.value = true
}

async function handleCopy() {
  if (!copyForm.targetStartDate || !copyForm.targetEndDate) { ElMessage.warning('请选择目标日期'); return }
  submitting.value = true
  try {
    await scheduleVersionApi.copy(copySourceId.value, copyForm)
    ElMessage.success('复制成功')
    copyVisible.value = false
    fetchList()
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '复制失败')
  } finally {
    submitting.value = false
  }
}

async function handleDelete(id: number) {
  await ElMessageBox.confirm('确定删除该排班版本？', '提示', { type: 'warning' })
  try {
    await scheduleVersionApi.delete(id)
    ElMessage.success('删除成功')
    fetchList()
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '删除失败')
  }
}

onMounted(fetchList)
</script>