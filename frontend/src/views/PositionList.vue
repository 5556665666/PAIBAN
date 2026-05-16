<template>
  <el-card>
    <template #header>
      <div style="display: flex; justify-content: space-between; align-items: center">
        <span>岗位管理</span>
        <el-button type="primary" @click="openDialog()">新增岗位</el-button>
      </div>
    </template>
    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="code" label="编码" width="120" />
      <el-table-column prop="departmentName" label="所属部门" width="140" />
      <el-table-column prop="level" label="级别" width="80" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'">{{ row.status === 'ACTIVE' ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="warning" @click="openStaffingDialog(row)">编制</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">停用</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑岗位' : '新增岗位'" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="编码" prop="code">
          <el-input v-model="form.code" />
        </el-form-item>
        <el-form-item label="部门">
          <el-select v-model="form.departmentId" clearable style="width: 100%">
            <el-option v-for="item in deptList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="级别">
          <el-input-number v-model="form.level" :min="1" :max="10" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="staffingVisible" title="岗位编制配置" width="600px" destroy-on-close>
      <el-table :data="staffingList" border>
        <el-table-column prop="shiftId" label="班次ID" width="80" />
        <el-table-column label="最少人数" width="120">
          <template #default="{ row }"><el-input-number v-model="row.minCount" :min="0" size="small" /></template>
        </el-table-column>
        <el-table-column label="目标人数" width="120">
          <template #default="{ row }"><el-input-number v-model="row.targetCount" :min="0" size="small" /></template>
        </el-table-column>
        <el-table-column label="最多人数" width="120">
          <template #default="{ row }"><el-input-number v-model="row.maxCount" :min="0" size="small" /></template>
        </el-table-column>
        <el-table-column label="操作" width="80">
          <template #default="{ $index }"><el-button size="small" type="danger" @click="staffingList.splice($index, 1)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <div style="margin-top: 12px">
        <el-button size="small" @click="staffingList.push({ shiftId: 0, minCount: 1, targetCount: 2, maxCount: 3 })">添加编制</el-button>
      </div>
      <template #footer>
        <el-button @click="staffingVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSaveStaffing">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance } from 'element-plus'
import { positionApi, departmentApi } from '@/api'
import type { PositionResponse, PositionCreateRequest, DepartmentResponse, StaffingDetail } from '@/api/types'

const loading = ref(false)
const list = ref<PositionResponse[]>([])
const deptList = ref<DepartmentResponse[]>([])
const dialogVisible = ref(false)
const staffingVisible = ref(false)
const submitting = ref(false)
const editingId = ref<number | null>(null)
const staffingPositionId = ref<number>(0)
const staffingList = ref<StaffingDetail[]>([])
const formRef = ref<FormInstance>()

const form = reactive<PositionCreateRequest>({
  name: '',
  code: '',
  departmentId: undefined,
  level: undefined
})

const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入编码', trigger: 'blur' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await positionApi.getAll()
    list.value = res.data
  } finally {
    loading.value = false
  }
}

async function fetchDeptList() {
  try {
    const res = await departmentApi.getAll()
    deptList.value = res.data
  } catch {}
}

function openDialog(row?: PositionResponse) {
  editingId.value = row?.id ?? null
  if (row) {
    Object.assign(form, { name: row.name, code: row.code, departmentId: row.departmentId, level: row.level })
  } else {
    Object.assign(form, { name: '', code: '', departmentId: undefined, level: undefined })
  }
  dialogVisible.value = true
}

async function openStaffingDialog(row: PositionResponse) {
  staffingPositionId.value = row.id
  try {
    const res = await positionApi.getStaffing(row.id)
    staffingList.value = res.data.map(s => ({ shiftId: s.shiftId, minCount: s.minCount, targetCount: s.targetCount, maxCount: s.maxCount }))
  } catch {
    staffingList.value = []
  }
  staffingVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (editingId.value) {
      await positionApi.update(editingId.value, form)
    } else {
      await positionApi.create(form)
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

async function handleSaveStaffing() {
  submitting.value = true
  try {
    await positionApi.setStaffing(staffingPositionId.value, {
      positionId: staffingPositionId.value,
      staffingDetails: staffingList.value
    })
    ElMessage.success('编制保存成功')
    staffingVisible.value = false
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '保存失败')
  } finally {
    submitting.value = false
  }
}

async function handleDelete(id: number) {
  await ElMessageBox.confirm('确定停用该岗位？', '提示', { type: 'warning' })
  try {
    await positionApi.delete(id)
    ElMessage.success('停用成功')
    fetchList()
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '操作失败')
  }
}

onMounted(() => {
  fetchList()
  fetchDeptList()
})
</script>