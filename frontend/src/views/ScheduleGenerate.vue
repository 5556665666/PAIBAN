<template>
  <el-card>
    <template #header><span>AI 智能排班</span></template>
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 600px">
      <el-form-item label="组织" prop="orgId">
        <el-select v-model="form.orgId" style="width: 100%">
          <el-option v-for="item in orgList" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="开始日期" prop="startDate">
        <el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
      </el-form-item>
      <el-form-item label="结束日期" prop="endDate">
        <el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
      </el-form-item>
      <el-form-item label="优先硬约束">
        <el-switch v-model="form.prioritizeHardConstraints" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="generating" @click="handleGenerate" :disabled="!!jobData">
          {{ generating ? '生成中...' : '开始生成' }}
        </el-button>
        <el-button v-if="jobData" type="danger" @click="handleCancel">取消任务</el-button>
      </el-form-item>
    </el-form>

    <el-card v-if="jobData" style="margin-top: 20px">
      <template #header><span>生成进度</span></template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="任务ID">{{ jobData.id }}</el-descriptions-item>
        <el-descriptions-item label="组织">{{ jobData.orgName }}</el-descriptions-item>
        <el-descriptions-item label="周期">{{ jobData.startDate }} ~ {{ jobData.endDate }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusType">{{ statusMap[jobData.status] }}</el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <div style="margin-top: 16px">
        <el-progress :percentage="jobData.progress || 0" :status="jobData.status === 'SUCCESS' ? 'success' : jobData.status === 'FAILED' ? 'exception' : undefined" />
      </div>
      <div v-if="jobData.errorMessage" style="margin-top: 12px; color: #f56c6c">错误：{{ jobData.errorMessage }}</div>
      <div v-if="jobData.status === 'SUCCESS'" style="margin-top: 16px">
        <el-button type="success" @click="$router.push('/schedule-versions')">查看排班版本</el-button>
      </div>
    </el-card>
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onUnmounted, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance } from 'element-plus'
import { scheduleApi, organizationApi } from '@/api'
import type { ScheduleGenerationRequest, ScheduleGenerationJobResponse, OrganizationUnitResponse } from '@/api/types'

const statusMap: Record<string, string> = { PENDING: '等待中', RUNNING: '运行中', SUCCESS: '成功', FAILED: '失败', TIMEOUT: '超时' }
const formRef = ref<FormInstance>()
const generating = ref(false)
const jobData = ref<ScheduleGenerationJobResponse | null>(null)
const orgList = ref<OrganizationUnitResponse[]>([])
let pollTimer: ReturnType<typeof setInterval> | null = null

const statusType = computed<'primary' | 'success' | 'info' | 'warning' | 'danger'>(() => {
  if (!jobData.value) return 'info'
  const map: Record<string, 'primary' | 'success' | 'info' | 'warning' | 'danger'> = { PENDING: 'warning', RUNNING: 'primary', SUCCESS: 'success', FAILED: 'danger', TIMEOUT: 'danger' }
  return map[jobData.value.status] || 'info'
})

const form = reactive<ScheduleGenerationRequest>({
  orgId: 0,
  startDate: '',
  endDate: '',
  prioritizeHardConstraints: true
})

const rules = {
  orgId: [{ required: true, message: '请选择组织', trigger: 'change' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }]
}

async function fetchOrgList() {
  try {
    const res = await organizationApi.getAll()
    orgList.value = res.data
    if (orgList.value.length > 0 && !form.orgId) form.orgId = orgList.value[0].id
  } catch {}
}

async function handleGenerate() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  generating.value = true
  try {
    const res = await scheduleApi.generate(form)
    jobData.value = res.data
    startPolling(res.data.id)
    ElMessage.success('排班任务已提交')
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '提交失败')
  } finally {
    generating.value = false
  }
}

function startPolling(jobId: string) {
  stopPolling()
  pollTimer = setInterval(async () => {
    try {
      const res = await scheduleApi.getJobStatus(jobId)
      jobData.value = res.data
      if (['SUCCESS', 'FAILED', 'TIMEOUT'].includes(res.data.status)) {
        stopPolling()
      }
    } catch {
      stopPolling()
    }
  }, 2000)
}

function stopPolling() {
  if (pollTimer) { clearInterval(pollTimer); pollTimer = null }
}

async function handleCancel() {
  if (!jobData.value) return
  try {
    await scheduleApi.cancelJob(jobData.value.id)
    ElMessage.success('任务已取消')
    stopPolling()
    jobData.value = null
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '取消失败')
  }
}

onMounted(fetchOrgList)
onUnmounted(stopPolling)
</script>