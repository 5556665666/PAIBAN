<template>
  <div>
    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 12px">
          <span style="font-size: 18px; font-weight: bold">手动排班</span>
          <div style="display: flex; gap: 12px; align-items: center; flex-wrap: wrap">
            <el-select v-model="selectedVersionId" placeholder="选择排班版本" style="width: 220px" @change="onVersionChange">
              <el-option v-for="v in versions" :key="v.id" :label="`${v.orgName || '组织'} ${v.startDate} ~ ${v.endDate} v${v.versionNumber}`" :value="v.id">
                <span>{{ v.orgName || '组织' }}</span>
                <span style="color: #909399; font-size: 12px; margin-left: 8px">{{ v.startDate }} ~ {{ v.endDate }}</span>
                <el-tag size="small" :type="v.status === 'DRAFT' ? 'warning' : v.status === 'PUBLISHED' ? 'success' : 'info'" style="margin-left: 8px">{{ v.status === 'DRAFT' ? '草稿' : v.status === 'PUBLISHED' ? '已发布' : '已撤回' }}</el-tag>
              </el-option>
            </el-select>
            <el-button v-if="!selectedVersionId" type="primary" @click="createNewVersion">新建排班版本</el-button>
            <el-button :icon="ArrowLeft" @click="changeWeek(-1)" :disabled="!selectedVersionId" />
            <span style="font-size: 14px; min-width: 200px; text-align: center">{{ weekLabel }}</span>
            <el-button :icon="ArrowRight" @click="changeWeek(1)" :disabled="!selectedVersionId" />
            <el-button @click="goThisWeek" :disabled="!selectedVersionId">本周</el-button>
            <el-button type="success" @click="handleSave" :loading="saving" :disabled="!selectedVersionId || !hasChanges">保存修改</el-button>
          </div>
        </div>
      </template>

      <div v-if="!selectedVersionId" style="text-align: center; padding: 60px 0; color: #909399">
        <el-icon :size="48"><Calendar /></el-icon>
        <div style="margin-top: 16px; font-size: 16px">请先选择或创建一个排班版本</div>
        <el-button type="primary" style="margin-top: 16px" @click="createNewVersion">新建排班版本</el-button>
      </div>

      <div v-else v-loading="loading" class="schedule-table-wrapper">
        <table class="schedule-table">
          <thead>
            <tr>
              <th class="emp-col" style="position: sticky; left: 0; z-index: 2; background: #f5f7fa">员工</th>
              <th v-for="day in weekDays" :key="day.date" class="day-col" :class="{ 'is-today': day.isToday, 'is-weekend': day.isWeekend }">
                <div class="day-name">{{ day.dayName }}</div>
                <div class="day-date">{{ day.dayNum }}</div>
              </th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="emp in employees" :key="emp.id">
              <td class="emp-col" style="position: sticky; left: 0; z-index: 1; background: #fff">
                <div style="font-weight: bold; font-size: 13px">{{ emp.name }}</div>
                <div style="color: #909399; font-size: 11px">{{ emp.employeeNo }}</div>
                <div style="color: #409eff; font-size: 11px">{{ emp.mainPositionName || '' }}</div>
              </td>
              <td v-for="day in weekDays" :key="day.date" class="cell" :class="{ 'is-weekend': day.isWeekend }" @click="openShiftPicker(emp, day)">
                <template v-if="getAssignment(emp.id, day.date)">
                  <div class="shift-badge" :style="{ backgroundColor: getAssignment(emp.id, day.date)!.color || '#409eff' }">
                    <div class="shift-badge-name">{{ getAssignment(emp.id, day.date)!.shiftName }}</div>
                    <div class="shift-badge-time">{{ getAssignment(emp.id, day.date)!.startTime?.substring(0, 5) }}-{{ getAssignment(emp.id, day.date)!.endTime?.substring(0, 5) }}</div>
                  </div>
                </template>
                <div v-else class="shift-badge shift-empty">
                  <el-icon :size="14" color="#c0c4cc"><Plus /></el-icon>
                </div>
              </td>
            </tr>
            <tr v-if="employees.length === 0">
              <td :colspan="8" style="text-align: center; padding: 40px; color: #909399">暂无员工数据</td>
            </tr>
          </tbody>
        </table>
      </div>
    </el-card>

    <el-dialog v-model="shiftPickerVisible" :title="`分配班次 - ${pickerEmp?.name} (${pickerDay?.dayName} ${pickerDay?.dayNum})`" width="400px">
      <div style="display: flex; flex-direction: column; gap: 8px">
        <div
          v-for="shift in shiftTemplates"
          :key="shift.id"
          class="shift-option"
          :class="{ 'is-selected': pickerShiftId === shift.id }"
          :style="{ borderLeftColor: shift.color || '#409eff' }"
          @click="pickerShiftId = shift.id"
        >
          <div style="display: flex; justify-content: space-between; align-items: center">
            <span style="font-weight: bold">{{ shift.name }}</span>
            <el-tag v-if="shift.isNightShift" size="small" type="danger">夜班</el-tag>
          </div>
          <div style="color: #909399; font-size: 12px; margin-top: 2px">{{ shift.startTime?.substring(0, 5) }} - {{ shift.endTime?.substring(0, 5) }}{{ shift.isCrossDay ? ' (跨天)' : '' }}</div>
        </div>
        <div
          class="shift-option shift-rest-option"
          :class="{ 'is-selected': pickerShiftId === null }"
          style="border-left-color: #909399"
          @click="pickerShiftId = null"
        >
          <span style="color: #909399; font-weight: bold">🛌 休息（清除排班）</span>
        </div>
      </div>
      <template #footer>
        <el-button @click="shiftPickerVisible = false">取消</el-button>
        <el-button type="primary" @click="applyShift">确认</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="newVersionVisible" title="新建排班版本" width="450px">
      <el-form :model="newVersionForm" label-width="100px">
        <el-form-item label="组织">
          <el-select v-model="newVersionForm.orgId" style="width: 100%">
            <el-option v-for="org in orgList" :key="org.id" :label="org.name" :value="org.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker v-model="newVersionForm.startDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker v-model="newVersionForm.endDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="newVersionVisible = false">取消</el-button>
        <el-button type="primary" @click="submitNewVersion" :loading="creatingVersion">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, reactive } from 'vue'
import { ArrowLeft, ArrowRight, Plus, Calendar } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import isoWeek from 'dayjs/plugin/isoWeek'
import { assignmentApi, scheduleVersionApi, employeeApi, shiftTemplateApi, organizationApi } from '@/api'
import type { ShiftAssignmentResponse, ScheduleVersionResponse, EmployeeResponse, ShiftTemplateResponse, OrganizationUnitResponse } from '@/api/types'

dayjs.extend(isoWeek)

const loading = ref(false)
const saving = ref(false)
const creatingVersion = ref(false)
const selectedVersionId = ref<number | null>(null)
const versions = ref<ScheduleVersionResponse[]>([])
const employees = ref<EmployeeResponse[]>([])
const shiftTemplates = ref<ShiftTemplateResponse[]>([])
const orgList = ref<OrganizationUnitResponse[]>([])
const assignments = ref<ShiftAssignmentResponse[]>([])
const weekStart = ref(dayjs().isoWeekday(1))
const hasChanges = ref(false)

const dayNames = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']

const weekLabel = computed(() => {
  const s = weekStart.value
  const e = s.add(6, 'day')
  return `${s.format('YYYY-MM-DD')} ~ ${e.format('YYYY-MM-DD')}`
})

const weekDays = computed(() => {
  const today = dayjs().format('YYYY-MM-DD')
  return Array.from({ length: 7 }, (_, i) => {
    const d = weekStart.value.add(i, 'day')
    return {
      date: d.format('YYYY-MM-DD'),
      dayName: dayNames[i],
      dayNum: d.format('MM/DD'),
      isToday: d.format('YYYY-MM-DD') === today,
      isWeekend: i >= 5
    }
  })
})

function getAssignment(empId: number, date: string): ShiftAssignmentResponse | undefined {
  return assignments.value.find(a => a.employeeId === empId && a.workDate === date && a.status !== 'CANCELLED')
}

function changeWeek(delta: number) {
  weekStart.value = weekStart.value.add(delta * 7, 'day')
  if (selectedVersionId.value) fetchAssignments()
}

function goThisWeek() {
  weekStart.value = dayjs().isoWeekday(1)
  if (selectedVersionId.value) fetchAssignments()
}

async function onVersionChange() {
  hasChanges.value = false
  await fetchAssignments()
}

async function fetchVersions() {
  try {
    const res = await scheduleVersionApi.getAll()
    versions.value = res.data
  } catch {}
}

async function fetchEmployees() {
  try {
    const res = await employeeApi.getByStatus('ACTIVE')
    employees.value = res.data
  } catch {}
}

async function fetchShiftTemplates() {
  try {
    const res = await shiftTemplateApi.getAll()
    shiftTemplates.value = res.data
  } catch {}
}

async function fetchOrgList() {
  try {
    const res = await organizationApi.getAll()
    orgList.value = res.data
  } catch {}
}

async function fetchAssignments() {
  if (!selectedVersionId.value) return
  loading.value = true
  try {
    const startDate = weekStart.value.format('YYYY-MM-DD')
    const endDate = weekStart.value.add(6, 'day').format('YYYY-MM-DD')
    const res = await assignmentApi.getByVersionAndRange(selectedVersionId.value, startDate, endDate)
    assignments.value = res.data
  } catch {
    assignments.value = []
  } finally {
    loading.value = false
  }
}

const shiftPickerVisible = ref(false)
const pickerEmp = ref<EmployeeResponse | null>(null)
const pickerDay = ref<typeof weekDays.value[0] | null>(null)
const pickerShiftId = ref<number | null>(null)

function openShiftPicker(emp: EmployeeResponse, day: typeof weekDays.value[0]) {
  pickerEmp.value = emp
  pickerDay.value = day
  const existing = getAssignment(emp.id, day.date)
  pickerShiftId.value = existing ? existing.shiftId : null
  shiftPickerVisible.value = true
}

async function applyShift() {
  if (!pickerEmp.value || !pickerDay.value || !selectedVersionId.value) return
  const emp = pickerEmp.value
  const day = pickerDay.value
  const existing = getAssignment(emp.id, day.date)

  if (pickerShiftId.value === null) {
    if (existing) {
      try {
        await assignmentApi.delete(existing.id)
        assignments.value = assignments.value.filter(a => a.id !== existing.id)
        hasChanges.value = true
        ElMessage.success(`已将 ${emp.name} ${day.dayName} 设为休息`)
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || '设置休息失败，可能排班版本已发布')
      }
    } else {
      ElMessage.info('该员工当天已是休息状态')
    }
  } else {
    try {
      const res = await assignmentApi.create({
        versionId: selectedVersionId.value,
        employeeId: emp.id,
        positionId: emp.mainPositionId || 1,
        shiftId: pickerShiftId.value!,
        workDate: day.date
      })
      if (existing) {
        assignments.value = assignments.value.filter(a => a.id !== existing.id)
      }
      assignments.value.push(res.data)
      hasChanges.value = true
      const shiftName = shiftTemplates.value.find(s => s.id === pickerShiftId.value)?.name || ''
      ElMessage.success(`已将 ${emp.name} ${day.dayName} 设为${shiftName}`)
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || '分配班次失败')
    }
  }
  shiftPickerVisible.value = false
}

async function handleSave() {
  hasChanges.value = false
  ElMessage.success('排班已保存')
}

const newVersionVisible = ref(false)
const newVersionForm = reactive({
  orgId: null as number | null,
  startDate: dayjs().isoWeekday(1).format('YYYY-MM-DD'),
  endDate: dayjs().isoWeekday(7).format('YYYY-MM-DD')
})

function createNewVersion() {
  newVersionForm.orgId = orgList.value.length > 0 ? orgList.value[0].id : null
  newVersionForm.startDate = weekStart.value.format('YYYY-MM-DD')
  newVersionForm.endDate = weekStart.value.add(6, 'day').format('YYYY-MM-DD')
  newVersionVisible.value = true
}

async function submitNewVersion() {
  if (!newVersionForm.orgId || !newVersionForm.startDate || !newVersionForm.endDate) {
    ElMessage.warning('请填写完整信息')
    return
  }
  creatingVersion.value = true
  try {
    const res = await scheduleVersionApi.getAll()
    const existing = res.data.filter(v =>
      v.orgId === newVersionForm.orgId &&
      v.startDate === newVersionForm.startDate &&
      v.endDate === newVersionForm.endDate
    )
    const maxVer = existing.length > 0 ? Math.max(...existing.map(v => v.versionNumber)) : 0

    const createRes = await fetch('/api/v1/schedules/generate', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      },
      body: JSON.stringify({
        orgId: newVersionForm.orgId,
        startDate: newVersionForm.startDate,
        endDate: newVersionForm.endDate,
        prioritizeHardConstraints: true
      })
    })

    if (!createRes.ok) {
      const err = await createRes.json()
      throw new Error(err.message || '创建失败')
    }

    const jobRes = await createRes.json()
    const jobId = jobRes.data?.id

    if (jobId) {
      await pollJobCompletion(jobId)
    }

    await fetchVersions()
    newVersionVisible.value = false
    ElMessage.success('排班版本创建成功')
  } catch (e: any) {
    ElMessage.error(e.message || '创建失败')
  } finally {
    creatingVersion.value = false
  }
}

async function pollJobCompletion(jobId: string) {
  for (let i = 0; i < 30; i++) {
    await new Promise(r => setTimeout(r, 1000))
    try {
      const res = await scheduleVersionApi.getAll()
      const newVersions = res.data.filter(v => v.jobId === jobId)
      if (newVersions.length > 0) {
        selectedVersionId.value = newVersions[0].id
        await fetchAssignments()
        return
      }
    } catch {}
  }
}

onMounted(async () => {
  await Promise.all([fetchVersions(), fetchEmployees(), fetchShiftTemplates(), fetchOrgList()])
  if (versions.value.length > 0) {
    const draftVersion = versions.value.find(v => v.status === 'DRAFT')
    selectedVersionId.value = draftVersion ? draftVersion.id : versions.value[0].id
    await fetchAssignments()
  }
})
</script>

<style scoped>
.schedule-table-wrapper {
  overflow-x: auto;
}
.schedule-table {
  width: 100%;
  border-collapse: collapse;
  min-width: 900px;
}
.schedule-table th,
.schedule-table td {
  border: 1px solid #ebeef5;
  padding: 0;
  text-align: center;
}
.emp-col {
  min-width: 120px;
  max-width: 140px;
  padding: 8px 10px !important;
  text-align: left !important;
}
.day-col {
  min-width: 110px;
  padding: 8px 4px !important;
  background: #f5f7fa;
}
.day-col.is-today {
  background: #ecf5ff;
}
.day-col.is-weekend {
  background: #fafafa;
}
.day-name {
  font-size: 12px;
  color: #909399;
}
.day-date {
  font-size: 14px;
  font-weight: bold;
  margin-top: 2px;
}
.cell {
  padding: 4px !important;
  cursor: pointer;
  vertical-align: top;
  min-height: 50px;
}
.cell:hover {
  background: #f0f9ff;
}
.cell.is-weekend {
  background: #fafafa;
}
.shift-badge {
  border-radius: 4px;
  padding: 4px 6px;
  text-align: center;
  min-height: 40px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}
.shift-badge-name {
  font-size: 12px;
  font-weight: bold;
  color: #fff;
}
.shift-badge-time {
  font-size: 10px;
  color: rgba(255,255,255,0.8);
}
.shift-empty {
  background: transparent;
  border: 1px dashed #dcdfe6;
  min-height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.shift-option {
  padding: 10px 12px;
  border: 1px solid #ebeef5;
  border-left: 4px solid #409eff;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}
.shift-option:hover {
  background: #f0f9ff;
}
.shift-option.is-selected {
  background: #ecf5ff;
  border-color: #409eff;
  box-shadow: 0 0 0 1px #409eff;
}
</style>
