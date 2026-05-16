<template>
  <el-card>
    <template #header>
      <div style="display: flex; justify-content: space-between; align-items: center">
        <span>员工管理</span>
        <div>
          <el-button @click="importVisible = true">批量导入</el-button>
          <el-button type="primary" @click="openDialog()">新增员工</el-button>
        </div>
      </div>
    </template>
    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="姓名" width="100" />
      <el-table-column prop="employeeNo" label="工号" width="100" />
      <el-table-column prop="mainPositionName" label="主岗位" width="120" />
      <el-table-column prop="phone" label="电话" width="130" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column prop="shiftTags" label="班次标签" width="120">
        <template #default="{ row }">
          <el-tag v-for="tag in row.shiftTags" :key="tag" size="small" style="margin-right: 4px">{{ tag }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'">{{ row.status === 'ACTIVE' ? '在职' : '离职' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">停用</el-button>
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑员工' : '新增员工'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="工号" prop="employeeNo">
          <el-input v-model="form.employeeNo" :disabled="!!editingId" />
        </el-form-item>
        <el-form-item label="主岗位">
          <el-select v-model="form.mainPositionId" clearable style="width: 100%">
            <el-option v-for="item in posList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="兼岗">
          <el-select v-model="form.positionIds" multiple style="width: 100%">
            <el-option v-for="item in posList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="班次标签">
          <el-select v-model="form.shiftTags" multiple allow-create style="width: 100%" placeholder="输入后回车">
            <el-option v-for="tag in ['A', 'B', 'C', 'D']" :key="tag" :label="tag" :value="tag" />
          </el-select>
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="importVisible" title="批量导入员工" width="500px" destroy-on-close>
      <el-form label-width="80px">
        <el-form-item label="CSV内容">
          <el-input v-model="importContent" type="textarea" :rows="8" placeholder="name,employeeNo,phone,email\n张三,EMP003,13800138000,zs@test.com" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="importVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleImport">导入</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance } from 'element-plus'
import { employeeApi, positionApi } from '@/api'
import type { EmployeeResponse, EmployeeCreateRequest, EmployeeUpdateRequest, PositionResponse } from '@/api/types'

const loading = ref(false)
const list = ref<EmployeeResponse[]>([])
const posList = ref<PositionResponse[]>([])
const page = ref(0)
const pageSize = ref(20)
const total = ref(0)
const dialogVisible = ref(false)
const importVisible = ref(false)
const submitting = ref(false)
const editingId = ref<number | null>(null)
const importContent = ref('')
const formRef = ref<FormInstance>()

const form = reactive<EmployeeCreateRequest>({
  name: '',
  employeeNo: '',
  mainPositionId: undefined,
  positionIds: [],
  shiftTags: [],
  phone: '',
  email: ''
})

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  employeeNo: [{ required: true, message: '请输入工号', trigger: 'blur' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await employeeApi.getAll(page.value, pageSize.value)
    list.value = res.data.content
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

async function fetchPosList() {
  try {
    const res = await positionApi.getAll()
    posList.value = res.data
  } catch {}
}

function openDialog(row?: EmployeeResponse) {
  editingId.value = row?.id ?? null
  if (row) {
    Object.assign(form, {
      name: row.name, employeeNo: row.employeeNo, mainPositionId: row.mainPositionId,
      positionIds: row.positionIds, shiftTags: row.shiftTags, phone: row.phone, email: row.email
    })
  } else {
    Object.assign(form, { name: '', employeeNo: '', mainPositionId: undefined, positionIds: [], shiftTags: [], phone: '', email: '' })
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (editingId.value) {
      const data: EmployeeUpdateRequest = { ...form }
      await employeeApi.update(editingId.value, data)
    } else {
      await employeeApi.create(form)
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

async function handleImport() {
  if (!importContent.value.trim()) { ElMessage.warning('请输入CSV内容'); return }
  submitting.value = true
  try {
    const res = await employeeApi.importEmployees({ fileContent: importContent.value, fileType: 'CSV' })
    ElMessage.success(`导入完成：成功 ${res.data.successCount} 条，失败 ${res.data.failureCount} 条`)
    importVisible.value = false
    fetchList()
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '导入失败')
  } finally {
    submitting.value = false
  }
}

async function handleDelete(id: number) {
  await ElMessageBox.confirm('确定停用该员工？', '提示', { type: 'warning' })
  try {
    await employeeApi.delete(id)
    ElMessage.success('停用成功')
    fetchList()
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '操作失败')
  }
}

onMounted(() => {
  fetchList()
  fetchPosList()
})
</script>