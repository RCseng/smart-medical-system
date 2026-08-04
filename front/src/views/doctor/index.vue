<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>医师管理</span>
          <el-button type="primary" @click="handleAdd">新增医师</el-button>
        </div>
      </template>
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="accountId" label="账号ID" width="80" />
        <el-table-column prop="hospital" label="所属医院" />
        <el-table-column prop="levelId" label="职称级别" width="100" />
        <el-table-column prop="age" label="年龄" width="80" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        style="margin-top:20px;justify-content:flex-end"
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="fetchData"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑医师' : '新增医师'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="所属医院"><el-input v-model="form.hospital" /></el-form-item>
        <el-form-item label="职称级别"><el-input v-model="form.levelId" /></el-form-item>
        <el-form-item label="年龄"><el-input-number v-model="form.age" :min="20" :max="100" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request.get('/doctor/page', { params: { current: currentPage.value, size: pageSize.value } })
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

const handleAdd = () => { isEdit.value = false; form.value = {}; dialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; form.value = { ...row }; dialogVisible.value = true }

const handleSave = async () => {
  if (isEdit.value) {
    await request.put('/doctor', form.value)
  } else {
    await request.post('/doctor', form.value)
  }
  ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
  dialogVisible.value = false
  fetchData()
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确认删除该医师？', '提示', { type: 'warning' })
  await request.delete(`/doctor/${id}`)
  ElMessage.success('删除成功')
  fetchData()
}

onMounted(fetchData)
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
