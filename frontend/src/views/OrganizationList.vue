<template>
  <el-card>
    <template #header>
      <div style="display: flex; justify-content: space-between; align-items: center">
        <span>组织管理</span>
        <el-button type="primary" @click="openDialog()">新增组织</el-button>
      </div>
    </template>
    <el-table :data="list" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="code" label="编码" width="120" />
      <el-table-column prop="type" label="类型" width="140">
        <template #default="{ row }">
          <el-tag :type="row.type === 'ENTERPRISE' ? 'danger' : row.type === 'STORE' ? 'warning' : 'info'">{{ typeMap[row.type] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'">{{ row.status === 'ACTIVE' ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑组织' : '新增组织'" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="编码" prop="code">
          <el-input v-model="form.code" :disabled="!!editingId" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="form.type" style="width: 100%" :disabled="!!editingId">
            <el-option label="企业" value="ENTERPRISE" />
            <el-option label="门店" value="STORE" />
            <el-option label="部门" value="DEPARTMENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="上级" prop="parentId">
          <el-select v-model="form.parentId" clearable placeholder="无" style="width: 100%">
            <el-option v-for="item in list.filter(i => i.id !== editingId)" :key="item.id" :label="item.name" :value="item.id" />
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
import { organizationApi } from '@/api'
import type { OrganizationUnitResponse, OrganizationUnitCreateRequest, OrganizationUnitUpdateRequest } from '@/api/types'

const typeMap: Record<string, string> = { ENTERPRISE: '企业', STORE: '门店', DEPARTMENT: '部门' }
const loading = ref(false)
const list = ref<OrganizationUnitResponse[]>([])
const dialogVisible = ref(false)
const submitting = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const form = reactive<OrganizationUnitCreateRequest & { parentId?: number }>({
  name: '',
  code: '',
  type: 'STORE',
  parentId: undefined
})

const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入编码', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await organizationApi.getAll()
    list.value = res.data
  } finally {
    loading.value = false
  }
}

function openDialog(row?: OrganizationUnitResponse) {
  editingId.value = row?.id ?? null
  if (row) {
    Object.assign(form, { name: row.name, code: row.code, type: row.type, parentId: row.parentId })
  } else {
    Object.assign(form, { name: '', code: '', type: 'STORE', parentId: undefined })
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (editingId.value) {
      const data: OrganizationUnitUpdateRequest = { name: form.name, parentId: form.parentId }
      await organizationApi.update(editingId.value, data)
    } else {
      await organizationApi.create(form)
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
  await ElMessageBox.confirm('确定删除该组织？', '提示', { type: 'warning' })
  try {
    await organizationApi.delete(id)
    ElMessage.success('删除成功')
    fetchList()
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || '删除失败')
  }
}

onMounted(fetchList)
</script>