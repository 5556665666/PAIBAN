<template>
  <el-card>
    <template #header>
      <div style="display: flex; justify-content: space-between; align-items: center">
        <span>班次管理</span>
        <el-button type="primary" @click="openDialog()">新增班次</el-button>
      </div>
    </template>
    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="名称" width="120" />
      <el-table-column prop="code" label="编码" width="120" />
      <el-table-column label="时间" width="180">
        <template #default="{ row }">
          {{ row.startTime?.substring(0, 5) }} - {{ row.endTime?.substring(0, 5) }}
          <el-tag v-if="row.isCrossDay" size="small" type="warning" style="margin-left: 4px">跨天</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="isNightShift" label="夜班" width="80">
        <template #default="{ row }">
          <el-tag :type="row.isNightShift ? 'danger' : 'info'" size="small">{{ row.isNightShift ? '是' : '否' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="color" label="颜色" width="80">
        <template #default="{ row }">
          <div v-if="row.color" :style="{ width: '24px', height: '24px', borderRadius: '4px', background: row.color }"></div>
        </template>
      </el-table-column>
      <el-table-column prop="breakDuration" label="休息(分)" width="90" />
      <el-table-column prop="description" label="描述" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑班次' : '新增班次'" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="编码" prop="code">
          <el-input v-model="form.code" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-time-select v-model="form.startTime" start="00:00" step="00:30" end="23:30" placeholder="选择时间" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-time-select v-model="form.endTime" start="00:00" step="00:30" end="23:30" placeholder="选择时间" />
        </el-form-item>
        <el-form-item label="跨天">
          <el-switch v-model="form.isCrossDay" />
        </el-form-item>
        <el-form-item label="夜班">
          <el-switch v-model="form.isNightShift" />
        </el-form-item>
        <el-form-item label="颜色">
          <el-color-picker v-model="form.color" />
        </el-form-item>
        <el-form-item label="休息时长">
          <el-input-number v-model="form.breakDuration" :min="0" :step="15" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance } from 'element-plus'
import { shiftTemplateApi } from '@/api'
import type { ShiftTemplateResponse, ShiftTemplateCreateRequest } from '@/api/types'

const loading = ref(false)
const list = ref<ShiftTemplateResponse[]>([])
const dialogVisible = ref(false)
const submitting = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const form = reactive<ShiftTemplateCreateRequest>({
  name: '', code: '', startTime: '', endTime: '',
  isCrossDay: false, isNightShift: false, color: '#409EFF', description: '', breakDuration: 0
})

const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入编码', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await shiftTemplateApi.getAll()
    list.value = res.data
  } finally {
    loading.value = false
  }
}

function openDialog(row?: ShiftTemplateResponse) {
  editingId.value = row?.id ?? null
  if (row) {
    Object.assign(form, {
      name: row.name, code: row.code, startTime: row.startTime?.substring(0, 5),
      endTime: row.endTime?.substring(0, 5), isCrossDay: row.isCrossDay, isNightShift: row.isNightShift,
      color: row.color || '#409EFF', description: row.description || '', breakDuration: row.breakDuration || 0
    })
  } else {
    Object.assign(form, { name: '', code: '', startTime: '', endTime: '', isCrossDay: false, isNightShift: false, color: '#409EFF', description: '', breakDuration: 0 })
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (editingId.value) {
      await shiftTemplateApi.update(editingId.value, form)
    } else {
      await shiftTemplateApi.create(form)
    }
    ElMessage.success(editingId.value ? '更新成功' : '创建成功')
    dialogVisible.value = false
    fetchList()
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

async function handleDelete(id: number) {
  await ElMessageBox.confirm('确定删除该班次？', '提示', { type: 'warning' })
  try {
    await shiftTemplateApi.delete(id)
    ElMessage.success('删除成功')
    fetchList()
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '操作失败')
  }
}

onMounted(fetchList)
</script>