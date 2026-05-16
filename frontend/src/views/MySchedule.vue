<template>
  <div>
    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>我的排班</span>
          <div style="display: flex; gap: 12px; align-items: center">
            <el-button :icon="ArrowLeft" @click="changeWeek(-1)" />
            <span style="font-size: 15px; min-width: 220px; text-align: center">{{ weekLabel }}</span>
            <el-button :icon="ArrowRight" @click="changeWeek(1)" />
            <el-button @click="goThisWeek">本周</el-button>
          </div>
        </div>
      </template>
      <div v-loading="loading" class="schedule-grid">
        <div v-for="day in weekDays" :key="day.date" class="day-column" :class="{ 'is-today': day.isToday, 'is-weekend': day.isWeekend }">
          <div class="day-header">
            <div class="day-name">{{ day.dayName }}</div>
            <div class="day-date">{{ day.dayNum }}</div>
          </div>
          <div v-if="day.assignment" class="shift-card" :style="{ borderLeftColor: day.assignment.color || '#409eff' }">
            <div class="shift-name">{{ day.assignment.shiftName }}</div>
            <div class="shift-time">{{ day.assignment.startTime?.substring(0, 5) }} - {{ day.assignment.endTime?.substring(0, 5) }}</div>
            <el-tag v-if="day.assignment.isNightShift" size="small" type="danger" style="margin-top: 4px">夜班</el-tag>
            <el-tag v-if="day.assignment.isCrossDay" size="small" type="warning" style="margin-top: 4px">跨天</el-tag>
          </div>
          <div v-else class="shift-card shift-off">
            <div class="shift-name">休息</div>
          </div>
        </div>
      </div>
    </el-card>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header><span>班次图例</span></template>
          <div style="display: flex; flex-wrap: wrap; gap: 12px">
            <div v-for="shift in shiftLegend" :key="shift.id" style="display: flex; align-items: center; gap: 6px">
              <span :style="{ width: '12px', height: '12px', borderRadius: '2px', backgroundColor: shift.color || '#409eff', display: 'inline-block' }" />
              <span style="font-size: 13px">{{ shift.name }} ({{ shift.startTime?.substring(0, 5) }}-{{ shift.endTime?.substring(0, 5) }})</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header><span>本周统计</span></template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="工作天数">{{ workDays }}</el-descriptions-item>
            <el-descriptions-item label="休息天数">{{ 7 - workDays }}</el-descriptions-item>
            <el-descriptions-item label="夜班天数">{{ nightDays }}</el-descriptions-item>
            <el-descriptions-item label="跨天班次">{{ crossDays }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ArrowLeft, ArrowRight } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import isoWeek from 'dayjs/plugin/isoWeek'
import { assignmentApi, shiftTemplateApi } from '@/api'
import type { ShiftAssignmentResponse, ShiftTemplateResponse } from '@/api/types'

dayjs.extend(isoWeek)

const loading = ref(false)
const assignments = ref<ShiftAssignmentResponse[]>([])
const shiftLegend = ref<ShiftTemplateResponse[]>([])
const weekStart = ref(dayjs().isoWeekday(1))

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
    const dateStr = d.format('YYYY-MM-DD')
    const dayAssignments = assignments.value.filter(a => a.workDate === dateStr)
    const assignment = dayAssignments.length > 1
      ? dayAssignments.reduce((prev, curr) => (curr.versionId > prev.versionId ? curr : prev))
      : dayAssignments[0] || null
    return {
      date: dateStr,
      dayName: dayNames[i],
      dayNum: d.format('MM/DD'),
      isToday: dateStr === today,
      isWeekend: i >= 5,
      assignment: assignment || null
    }
  })
})

const workDays = computed(() => weekDays.value.filter(d => d.assignment).length)
const nightDays = computed(() => weekDays.value.filter(d => d.assignment?.isNightShift).length)
const crossDays = computed(() => weekDays.value.filter(d => d.assignment?.isCrossDay).length)

function changeWeek(delta: number) {
  weekStart.value = weekStart.value.add(delta * 7, 'day')
  fetchAssignments()
}

function goThisWeek() {
  weekStart.value = dayjs().isoWeekday(1)
  fetchAssignments()
}

async function fetchAssignments() {
  loading.value = true
  try {
    const params = {
      startDate: weekStart.value.format('YYYY-MM-DD'),
      endDate: weekStart.value.add(6, 'day').format('YYYY-MM-DD')
    }
    const res = await assignmentApi.getMy(params)
    assignments.value = res.data
  } catch (e: any) {
    assignments.value = []
    console.error('获取排班数据失败:', e)
    ElMessage.error(e.response?.data?.message || '获取排班数据失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

async function fetchShiftLegend() {
  try {
    const res = await shiftTemplateApi.getAll()
    shiftLegend.value = res.data
  } catch {}
}

onMounted(() => {
  fetchAssignments()
  fetchShiftLegend()
})
</script>

<style scoped>
.schedule-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 12px;
  min-height: 200px;
}
.day-column {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
  transition: box-shadow 0.2s;
}
.day-column:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}
.day-column.is-today {
  border-color: #409eff;
  box-shadow: 0 0 0 1px #409eff;
}
.day-column.is-weekend {
  background-color: #fafafa;
}
.day-header {
  padding: 10px 8px;
  text-align: center;
  background-color: #f5f7fa;
  border-bottom: 1px solid #ebeef5;
}
.is-today .day-header {
  background-color: #409eff;
  color: #fff;
}
.day-name {
  font-size: 13px;
  color: #909399;
}
.is-today .day-name {
  color: #fff;
}
.day-date {
  font-size: 16px;
  font-weight: bold;
  margin-top: 2px;
}
.shift-card {
  padding: 12px 10px;
  border-left: 4px solid #409eff;
  margin: 8px;
  border-radius: 4px;
  background-color: #f0f9ff;
}
.shift-card.shift-off {
  border-left-color: #e6e8eb;
  background-color: #fafafa;
}
.shift-name {
  font-size: 15px;
  font-weight: bold;
  color: #303133;
}
.shift-off .shift-name {
  color: #c0c4cc;
}
.shift-time {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
</style>
