<template>
  <el-card>
    <template #header>
      <div style="display: flex; justify-content: space-between; align-items: center">
        <span>部门管理</span>
        <el-button type="primary" @click="openDialog()">新增部门</el-button>
      </div>
    </template>
    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="code" label="编码" width="120" />
      <el-table-column prop="orgName" label="所属组织" width="140" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'">{{ row.status === 'ACTIVE' ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">停用</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑部门' : '新增部门'" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="编码" prop="code">
          <el-input v-model="form.code" />
        </el-form-item>
        <el-form-item label="所属组织" prop="orgId">
          <el-select v-model="form.orgId" style="width: 100%">
            <el-option v-for="item in orgList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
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
import { departmentApi, organizationApi } from '@/api'
import type { DepartmentResponse, DepartmentCreateRequest, OrganizationUnitResponse } from '@/api/types'

const loading = ref(false)
const list = ref<DepartmentResponse[]>([])
const orgList = ref<OrganizationUnitResponse[]>([])
const dialogVisible = ref(false)
const submitting = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const form = reactive<DepartmentCreateRequest>({
  name: '',
  code: '',
  orgId: 0
})

const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入编码', trigger: 'blur' }],
  orgId: [{ required: true, message: '请选择组织', trigger: 'change' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await departmentApi.getAll()
    list.value = res.data
  } finally {
    loading.value = false
  }
}

async function fetchOrgList() {
  try {
    const res = await organizationApi.getAll()
    orgList.value = res.data
  } catch {}
}

function openDialog(row?: DepartmentResponse) {
  editingId.value = row?.id ?? null
  if (row) {
    Object.assign(form, { name: row.name, code: row.code, orgId: row.orgId })
  } else {
    Object.assign(form, { name: '', code: '', orgId: orgList.value[0]?.id ?? 0 })
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (editingId.value) {
      await departmentApi.update(editingId.value, form)
    } else {
      await departmentApi.create(form)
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
  await ElMessageBox.confirm('确定停用该部门？', '提示', { type: 'warning' })
  try {
    await departmentApi.delete(id)
    ElMessage.success('停用成功')
    fetchList()
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '操作失败')
  }
}

onMounted(() => {
  fetchList()
  fetchOrgList()
})
</script>