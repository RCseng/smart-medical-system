<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>医师管理</span>
          <div class="header-right">
            <el-input v-model="keyword" placeholder="搜索姓名/用户名/医院/职称" clearable style="width:260px" @keyup.enter="handleSearch" @clear="handleSearch">
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button type="primary" @click="handleAdd">新增医师</el-button>
          </div>
        </div>
      </template>
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="realname" label="姓名" width="120" />
        <el-table-column prop="uname" label="用户名" width="120" />
        <el-table-column prop="levelName" label="职称" width="110" />
        <el-table-column prop="hospital" label="所属医院" show-overflow-tooltip />
        <el-table-column prop="age" label="年龄" width="80" />
        <el-table-column prop="createtime" label="创建时间" width="170" />
        <el-table-column label="操作" width="230">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="warning" @click="handleResetPwd(row)">重置密码</el-button>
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
      <el-form :model="form" label-width="80px" :rules="rules" ref="formRef">
        <el-form-item label="所属医院" prop="hospital">
          <el-input v-model="form.hospital" placeholder="请输入所属医院" />
        </el-form-item>
        <el-form-item label="职称">
          <el-select v-model="form.levelId" placeholder="请选择职称" style="width:100%">
            <el-option v-for="item in levelOptions" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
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
const keyword = ref('')
const levelOptions = ref([])
const formRef = ref()

const rules = {
  hospital: [{ required: true, message: '请输入所属医院', trigger: 'blur' }],
  levelId: [{ required: true, message: '请选择职称', trigger: 'change' }]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request.get('/doctor/page', {
      params: { current: currentPage.value, size: pageSize.value, keyword: keyword.value || undefined }
    })
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

const fetchLevels = async () => {
  try {
    const res = await request.get('/doctor/levels')
    levelOptions.value = res.data || []
  } catch (e) { /* ignore */ }
}

const handleSearch = () => { currentPage.value = 1; fetchData() }

const handleAdd = () => { isEdit.value = false; form.value = { age: 30 }; dialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; form.value = { ...row }; dialogVisible.value = true }

const handleSave = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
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

const handleResetPwd = async (row) => {
  if (!row.accountId) {
    ElMessage.warning('该医师未关联账号，无法重置密码')
    return
  }
  await ElMessageBox.confirm(`确认将「${row.realname || row.uname}」的密码重置为 123456？`, '重置密码', { type: 'warning' })
  await request.put(`/account/resetPwd/${row.accountId}`)
  ElMessage.success('密码已重置为 123456')
}

onMounted(() => { fetchData(); fetchLevels() })
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-right { display: flex; gap: 10px; align-items: center; }
</style>
