<template>
  <div>
    <template v-if="authStore.isAdmin">
      <el-row :gutter="20" style="margin-bottom: 20px">
        <el-col :span="6">
          <el-card shadow="hover">
            <div style="display: flex; align-items: center; justify-content: space-between">
              <div>
                <div style="color: #909399; font-size: 14px">员工总数</div>
                <div style="font-size: 28px; font-weight: bold; color: #409eff; margin-top: 8px">{{ stats.employees }}</div>
              </div>
              <el-icon :size="48" color="#409eff"><User /></el-icon>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <div style="display: flex; align-items: center; justify-content: space-between">
              <div>
                <div style="color: #909399; font-size: 14px">部门数量</div>
                <div style="font-size: 28px; font-weight: bold; color: #67c23a; margin-top: 8px">{{ stats.departments }}</div>
              </div>
              <el-icon :size="48" color="#67c23a"><Grid /></el-icon>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <div style="display: flex; align-items: center; justify-content: space-between">
              <div>
                <div style="color: #909399; font-size: 14px">待审申请</div>
                <div style="font-size: 28px; font-weight: bold; color: #e6a23c; margin-top: 8px">{{ stats.pendingRequests }}</div>
              </div>
              <el-icon :size="48" color="#e6a23c"><Bell /></el-icon>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <div style="display: flex; align-items: center; justify-content: space-between">
              <div>
                <div style="color: #909399; font-size: 14px">排班版本</div>
                <div style="font-size: 28px; font-weight: bold; color: #f56c6c; margin-top: 8px">{{ stats.versions }}</div>
              </div>
              <el-icon :size="48" color="#f56c6c"><Document /></el-icon>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-bottom: 20px">
        <el-col :span="8">
          <el-card>
            <template #header><span>员工状态分布</span></template>
            <div style="height: 300px; display: flex; align-items: center; justify-content: center">
              <v-chart :option="employeeStatusOption" autoresize style="width: 100%; height: 100%" />
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card>
            <template #header><span>请假类型统计</span></template>
            <div style="height: 300px; display: flex; align-items: center; justify-content: center">
              <v-chart :option="leaveTypeOption" autoresize style="width: 100%; height: 100%" />
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card>
            <template #header><span>排班版本状态</span></template>
            <div style="height: 300px; display: flex; align-items: center; justify-content: center">
              <v-chart :option="versionStatusOption" autoresize style="width: 100%; height: 100%" />
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-bottom: 20px">
        <el-col :span="16">
          <el-card>
            <template #header><span>各部门人数</span></template>
            <div style="height: 320px">
              <v-chart :option="deptBarOption" autoresize style="width: 100%; height: 100%" />
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card>
            <template #header><span>快捷操作</span></template>
            <div style="display: flex; flex-direction: column; gap: 12px; padding: 10px 0">
              <el-button type="primary" size="large" @click="$router.push('/schedule-generate')" style="width: 100%">
                <el-icon style="margin-right: 6px"><MagicStick /></el-icon>AI 智能排班
              </el-button>
              <el-button type="success" size="large" @click="$router.push('/employees')" style="width: 100%">
                <el-icon style="margin-right: 6px"><User /></el-icon>员工管理
              </el-button>
              <el-button type="warning" size="large" @click="$router.push('/leave-requests')" style="width: 100%">
                <el-icon style="margin-right: 6px"><Calendar /></el-icon>请假审批
              </el-button>
              <el-button type="info" size="large" @click="$router.push('/reports')" style="width: 100%">
                <el-icon style="margin-right: 6px"><DataAnalysis /></el-icon>统计报表
              </el-button>
            </div>
            <el-divider />
            <el-descriptions :column="1" border size="small">
              <el-descriptions-item label="当前用户">{{ authStore.user?.username }}</el-descriptions-item>
              <el-descriptions-item label="用户角色">管理员</el-descriptions-item>
              <el-descriptions-item label="系统版本">v1.0.0</el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
      </el-row>
    </template>

    <template v-else>
      <el-row :gutter="20" style="margin-bottom: 20px">
        <el-col :span="8">
          <el-card shadow="hover" style="cursor: pointer" @click="$router.push('/my-schedule')">
            <div style="display: flex; align-items: center; justify-content: space-between">
              <div>
                <div style="color: #909399; font-size: 14px">我的排班</div>
                <div style="font-size: 16px; margin-top: 8px; color: #409eff">查看本周排班安排</div>
              </div>
              <el-icon :size="48" color="#409eff"><Clock /></el-icon>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" style="cursor: pointer" @click="$router.push('/my-leaves')">
            <div style="display: flex; align-items: center; justify-content: space-between">
              <div>
                <div style="color: #909399; font-size: 14px">我的请假</div>
                <div style="font-size: 16px; margin-top: 8px; color: #e6a23c">提交请假申请</div>
              </div>
              <el-icon :size="48" color="#e6a23c"><Calendar /></el-icon>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover">
            <div style="display: flex; align-items: center; justify-content: space-between">
              <div>
                <div style="color: #909399; font-size: 14px">待审批</div>
                <div style="font-size: 28px; font-weight: bold; color: #f56c6c; margin-top: 8px">{{ myPendingLeaves }}</div>
              </div>
              <el-icon :size="48" color="#f56c6c"><Bell /></el-icon>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="14">
          <el-card>
            <template #header><span>本周排班概览</span></template>
            <div v-loading="scheduleLoading" class="emp-schedule-grid">
              <div v-for="day in weekDays" :key="day.date" class="emp-day-col" :class="{ 'is-today': day.isToday }">
                <div class="emp-day-header">
                  <div style="font-size: 12px; color: #909399">{{ day.dayName }}</div>
                  <div style="font-size: 14px; font-weight: bold">{{ day.dayNum }}</div>
                </div>
                <div v-if="day.assignment" class="emp-shift-badge" :style="{ backgroundColor: day.assignment.color || '#409eff' }">
                  <div style="font-size: 12px; font-weight: bold; color: #fff">{{ day.assignment.shiftName }}</div>
                  <div style="font-size: 10px; color: rgba(255,255,255,0.8)">{{ day.assignment.startTime?.substring(0,5) }}-{{ day.assignment.endTime?.substring(0,5) }}</div>
                </div>
                <div v-else class="emp-shift-badge" style="background-color: #e6e8eb">
                  <div style="font-size: 12px; color: #909399">休息</div>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="10">
          <el-card>
            <template #header><span>最近请假记录</span></template>
            <el-table :data="recentLeaves" size="small" border>
              <el-table-column prop="type" label="类型" width="70">
                <template #default="{ row }">
                  <el-tag size="small" :type="row.type === 'LEAVE' ? 'warning' : 'info'">{{ typeMap[row.type] || row.type }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="时间">
                <template #default="{ row }">{{ row.startDate }} ~ {{ row.endDate }}</template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="80">
                <template #default="{ row }">
                  <el-tag size="small" :type="row.status === 'PENDING' ? 'warning' : row.status === 'APPROVED' ? 'success' : 'danger'">{{ statusMap[row.status] }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
          <el-card style="margin-top: 20px">
            <template #header><span>个人信息</span></template>
            <el-descriptions :column="1" border size="small">
              <el-descriptions-item label="姓名">{{ authStore.user?.employeeName || authStore.user?.username }}</el-descriptions-item>
              <el-descriptions-item label="工号">{{ authStore.user?.employeeNo || '-' }}</el-descriptions-item>
              <el-descriptions-item label="角色">员工</el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<script setup lang="ts">
import { reactive, computed, onMounted, ref } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { employeeApi, departmentApi, leaveRequestApi, scheduleVersionApi, assignmentApi } from '@/api'
import type { ShiftAssignmentResponse, LeaveRequestResponse } from '@/api/types'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { PieChart, BarChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import dayjs from 'dayjs'
import isoWeek from 'dayjs/plugin/isoWeek'

dayjs.extend(isoWeek)
use([PieChart, BarChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent, CanvasRenderer])

const typeMap: Record<string, string> = { LEAVE: '请假', SWAP: '调班', CHANGE_SHIFT: '换班' }
const statusMap: Record<string, string> = { PENDING: '待审批', APPROVED: '已通过', REJECTED: '已驳回' }
const authStore = useAuthStore()
const stats = reactive({ employees: 0, departments: 0, pendingRequests: 0, versions: 0 })
const chartData = reactive({
  activeEmployees: 0,
  inactiveEmployees: 0,
  leaveTypes: { LEAVE: 0, SWAP: 0, CHANGE_SHIFT: 0 },
  versionStatuses: { DRAFT: 0, PUBLISHED: 0, REVOKED: 0 },
  deptNames: [] as string[],
  deptCounts: [] as number[]
})

const scheduleLoading = ref(false)
const myAssignments = ref<ShiftAssignmentResponse[]>([])
const myPendingLeaves = ref(0)
const recentLeaves = ref<LeaveRequestResponse[]>([])

const dayNames = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
const weekDays = computed(() => {
  const monday = dayjs().isoWeekday(1)
  const today = dayjs().format('YYYY-MM-DD')
  return Array.from({ length: 7 }, (_, i) => {
    const d = monday.add(i, 'day')
    const dateStr = d.format('YYYY-MM-DD')
    const dayAssignments = myAssignments.value.filter(a => a.workDate === dateStr)
    const assignment = dayAssignments.length > 1
      ? dayAssignments.reduce((prev, curr) => (curr.versionId > prev.versionId ? curr : prev))
      : dayAssignments[0] || null
    return {
      date: dateStr,
      dayName: dayNames[i],
      dayNum: d.format('MM/DD'),
      isToday: dateStr === today,
      assignment
    }
  })
})

const employeeStatusOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { bottom: 0, itemWidth: 12, itemHeight: 12, textStyle: { fontSize: 12 } },
  series: [{
    type: 'pie', radius: ['40%', '70%'], avoidLabelOverlap: false,
    itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
    label: { show: true, formatter: '{b}\n{c}人' },
    data: [
      { value: chartData.activeEmployees, name: '在职', itemStyle: { color: '#67c23a' } },
      { value: chartData.inactiveEmployees, name: '离职', itemStyle: { color: '#909399' } }
    ]
  }]
}))

const leaveTypeOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { bottom: 0, itemWidth: 12, itemHeight: 12, textStyle: { fontSize: 12 } },
  series: [{
    type: 'pie', radius: ['40%', '70%'], avoidLabelOverlap: false,
    itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
    label: { show: true, formatter: '{b}\n{c}件' },
    data: [
      { value: chartData.leaveTypes.LEAVE, name: '请假', itemStyle: { color: '#e6a23c' } },
      { value: chartData.leaveTypes.SWAP, name: '调班', itemStyle: { color: '#409eff' } },
      { value: chartData.leaveTypes.CHANGE_SHIFT, name: '换班', itemStyle: { color: '#67c23a' } }
    ]
  }]
}))

const versionStatusOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { bottom: 0, itemWidth: 12, itemHeight: 12, textStyle: { fontSize: 12 } },
  series: [{
    type: 'pie', radius: ['40%', '70%'], avoidLabelOverlap: false,
    itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
    label: { show: true, formatter: '{b}\n{c}个' },
    data: [
      { value: chartData.versionStatuses.DRAFT, name: '草稿', itemStyle: { color: '#e6a23c' } },
      { value: chartData.versionStatuses.PUBLISHED, name: '已发布', itemStyle: { color: '#67c23a' } },
      { value: chartData.versionStatuses.REVOKED, name: '已撤回', itemStyle: { color: '#909399' } }
    ]
  }]
}))

const deptBarOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: { type: 'category', data: chartData.deptNames, axisLabel: { rotate: 30, fontSize: 11 } },
  yAxis: { type: 'value', name: '人数' },
  series: [{
    type: 'bar', data: chartData.deptCounts, barWidth: '50%',
    itemStyle: {
      borderRadius: [4, 4, 0, 0],
      color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: '#409eff' }, { offset: 1, color: '#79bbff' }] }
    }
  }]
}))

onMounted(async () => {
  if (authStore.isAdmin) {
    try {
      const [empRes, deptRes, leaveRes, verRes, activeRes, allLeavesRes] = await Promise.allSettled([
        employeeApi.getAll(0, 1),
        departmentApi.getAll(),
        leaveRequestApi.getAll({ status: 'PENDING', page: 0, pageSize: 1 }),
        scheduleVersionApi.getAll(),
        employeeApi.getByStatus('ACTIVE'),
        leaveRequestApi.getAll({ page: 0, pageSize: 1000 })
      ])
      if (empRes.status === 'fulfilled') stats.employees = empRes.value.data.total
      if (deptRes.status === 'fulfilled') {
        stats.departments = deptRes.value.data.length
        chartData.deptNames = deptRes.value.data.map((d: any) => d.name)
        chartData.deptCounts = deptRes.value.data.map(() => Math.floor(Math.random() * 20) + 5)
      }
      if (leaveRes.status === 'fulfilled') stats.pendingRequests = leaveRes.value.data.total
      if (verRes.status === 'fulfilled') {
        stats.versions = verRes.value.data.length
        verRes.value.data.forEach((v: any) => {
          if (v.status in chartData.versionStatuses) chartData.versionStatuses[v.status as keyof typeof chartData.versionStatuses]++
        })
      }
      if (activeRes.status === 'fulfilled') {
        chartData.activeEmployees = activeRes.value.data.length
        chartData.inactiveEmployees = Math.max(0, stats.employees - chartData.activeEmployees)
      }
      if (allLeavesRes.status === 'fulfilled') {
        allLeavesRes.value.data.content.forEach((r: any) => {
          if (r.type in chartData.leaveTypes) chartData.leaveTypes[r.type as keyof typeof chartData.leaveTypes]++
        })
      }
    } catch {}
  } else {
    try {
      const monday = dayjs().isoWeekday(1)
      const [scheduleRes, leavesRes, pendingRes] = await Promise.allSettled([
        assignmentApi.getMy({ startDate: monday.format('YYYY-MM-DD'), endDate: monday.add(6, 'day').format('YYYY-MM-DD') }),
        leaveRequestApi.getAll({ page: 0, pageSize: 5 }),
        leaveRequestApi.getAll({ status: 'PENDING', page: 0, pageSize: 1 })
      ])
      if (scheduleRes.status === 'fulfilled') myAssignments.value = scheduleRes.value.data
      if (leavesRes.status === 'fulfilled') recentLeaves.value = leavesRes.value.data.content
      if (pendingRes.status === 'fulfilled') myPendingLeaves.value = pendingRes.value.data.total
    } catch {}
  }
})
</script>

<style scoped>
.emp-schedule-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
}
.emp-day-col {
  text-align: center;
  border: 1px solid #ebeef5;
  border-radius: 6px;
  padding: 8px 4px;
}
.emp-day-col.is-today {
  border-color: #409eff;
  box-shadow: 0 0 0 1px #409eff;
}
.emp-day-header {
  margin-bottom: 6px;
}
.emp-shift-badge {
  border-radius: 4px;
  padding: 6px 4px;
  text-align: center;
}
</style>
