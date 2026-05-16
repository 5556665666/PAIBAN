<template>
  <el-card>
    <template #header>
      <div style="display: flex; justify-content: space-between; align-items: center">
        <span>统计报表</span>
        <div style="display: flex; gap: 12px; align-items: center">
          <el-select v-model="orgId" placeholder="选择组织" clearable style="width: 160px">
            <el-option v-for="item in orgList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
          <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始" end-placeholder="结束" value-format="YYYY-MM-DD" />
          <el-button type="primary" @click="fetchReports">查询</el-button>
          <el-button @click="handleExport">导出</el-button>
        </div>
      </div>
    </template>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="出勤统计" name="attendance">
        <div v-if="attendance" style="margin-bottom: 20px">
          <el-row :gutter="20">
            <el-col :span="6">
              <el-statistic title="出勤率" :value="Number((attendance.attendanceRate * 100).toFixed(1))" suffix="%" />
            </el-col>
            <el-col :span="6">
              <el-statistic title="总人数" :value="attendance.totalEmployees" />
            </el-col>
            <el-col :span="6">
              <el-statistic title="出勤天数" :value="attendance.presentDays" />
            </el-col>
            <el-col :span="6">
              <el-statistic title="迟到次数" :value="attendance.lateCount" />
            </el-col>
          </el-row>
        </div>
        <el-table :data="attendance?.employeeDetails || []" border stripe v-loading="loading">
          <el-table-column prop="employeeName" label="姓名" width="100" />
          <el-table-column prop="employeeNo" label="工号" width="100" />
          <el-table-column prop="positionName" label="岗位" width="120" />
          <el-table-column label="出勤率" width="100">
            <template #default="{ row }">{{ (row.attendanceRate * 100).toFixed(1) }}%</template>
          </el-table-column>
          <el-table-column prop="workDays" label="出勤天数" width="100" />
          <el-table-column prop="absentDays" label="缺勤天数" width="100" />
          <el-table-column prop="lateCount" label="迟到次数" width="100" />
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="人力利用率" name="utilization">
        <div v-if="utilization" style="margin-bottom: 20px">
          <el-row :gutter="20">
            <el-col :span="6">
              <el-statistic title="整体利用率" :value="Number((utilization.overallUtilization * 100).toFixed(1))" suffix="%" />
            </el-col>
            <el-col :span="6">
              <el-statistic title="平均工时" :value="utilization.averageWorkingHours" suffix="h" />
            </el-col>
            <el-col :span="6">
              <el-statistic title="排班工时" :value="utilization.totalScheduledHours" />
            </el-col>
            <el-col :span="6">
              <el-statistic title="实际工时" :value="utilization.totalActualHours" />
            </el-col>
          </el-row>
        </div>
        <el-table :data="utilization?.positionDetails || []" border stripe v-loading="loading">
          <el-table-column prop="positionName" label="岗位" width="140" />
          <el-table-column label="利用率" width="100">
            <template #default="{ row }">{{ (row.utilization * 100).toFixed(1) }}%</template>
          </el-table-column>
          <el-table-column prop="scheduledHours" label="排班工时" width="100" />
          <el-table-column prop="actualHours" label="实际工时" width="100" />
          <el-table-column prop="employeeCount" label="人数" width="80" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { reportApi, organizationApi } from '@/api'
import type { AttendanceReportResponse, UtilizationReportResponse, OrganizationUnitResponse } from '@/api/types'

const loading = ref(false)
const activeTab = ref('attendance')
const attendance = ref<AttendanceReportResponse | null>(null)
const utilization = ref<UtilizationReportResponse | null>(null)
const orgList = ref<OrganizationUnitResponse[]>([])
const orgId = ref<number | undefined>(undefined)
const dateRange = ref<any>([])

async function fetchOrgList() {
  try {
    const res = await organizationApi.getAll()
    orgList.value = res.data
  } catch {}
}

async function fetchReports() {
  loading.value = true
  const params: any = {}
  if (orgId.value) params.orgId = orgId.value
  if (dateRange.value?.length === 2) {
    params.startDate = dateRange.value[0]
    params.endDate = dateRange.value[1]
  }
  try {
    const [attRes, utilRes] = await Promise.allSettled([
      reportApi.getAttendance(params),
      reportApi.getUtilization(params)
    ])
    if (attRes.status === 'fulfilled') attendance.value = attRes.value.data
    if (utilRes.status === 'fulfilled') utilization.value = utilRes.value.data
  } finally {
    loading.value = false
  }
}

async function handleExport() {
  const params: any = { format: 'EXCEL' }
  if (orgId.value) params.orgId = orgId.value
  if (dateRange.value?.length === 2) {
    params.startDate = dateRange.value[0]
    params.endDate = dateRange.value[1]
  }
  try {
    const res = await reportApi.createExport(params)
    ElMessage.success('导出任务已创建，请稍后下载')
    pollExport(res.data.exportJobId)
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '导出失败')
  }
}

function pollExport(jobId: string) {
  const timer = setInterval(async () => {
    try {
      const res = await reportApi.getExportStatus(jobId)
      if (res.data.status === 'COMPLETED') {
        clearInterval(timer)
        if (res.data.downloadUrl) {
          window.open(res.data.downloadUrl)
        }
      }
    } catch {
      clearInterval(timer)
    }
  }, 2000)
}

onMounted(() => {
  fetchOrgList()
  fetchReports()
})
</script>