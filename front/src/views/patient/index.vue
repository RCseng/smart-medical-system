<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>患者管理</span>
          <div class="header-right">
            <el-input v-model="keyword" placeholder="搜索患者姓名" clearable style="width:220px" @keyup.enter="handleSearch" @clear="handleSearch">
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button type="primary" @click="handleAdd">新增患者</el-button>
          </div>
        </div>
      </template>
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="pname" label="姓名" width="120" />
        <el-table-column prop="age" label="年龄" width="80" />
        <el-table-column label="性别" width="80">
          <template #default="{ row }">
            <el-tag :type="row.sex === 1 ? 'primary' : 'danger'" size="small" effect="plain">
              {{ row.sex === 1 ? '男' : row.sex === 2 ? '女' : '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="就诊状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.state === 1 ? 'warning' : 'success'" size="small">
              {{ row.state === 1 ? '在院治疗' : '已出院' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="enterTime" label="入院时间" width="170" />
        <el-table-column prop="outTime" label="出院时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑患者' : '新增患者'" width="500px">
      <el-form :model="form" label-width="80px" :rules="rules" ref="formRef">
        <el-form-item label="患者姓名" prop="pname">
          <el-input v-model="form.pname" placeholder="请输入患者姓名" />
        </el-form-item>
        <el-form-item label="年龄" prop="age">
          <el-input-number v-model="form.age" :min="0" :max="150" style="width:100%" />
        </el-form-item>
        <el-form-item label="性别" prop="sex">
          <el-select v-model="form.sex" placeholder="请选择性别" style="width:100%">
            <el-option label="男" :value="1" />
            <el-option label="女" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="就诊状态" prop="state">
          <el-select v-model="form.state" placeholder="请选择就诊状态" style="width:100%">
            <el-option label="在院治疗" :value="1" />
            <el-option label="已出院" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="入院时间" prop="enterTime">
          <el-date-picker v-model="form.enterTime" type="datetime" placeholder="选择入院时间" style="width:100%" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="出院时间">
          <el-date-picker v-model="form.outTime" type="datetime" placeholder="选择出院时间（选填）" style="width:100%" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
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
const formRef = ref()

const rules = {
  pname: [{ required: true, message: '请输入患者姓名', trigger: 'blur' }],
  age: [{ required: true, message: '请输入年龄', trigger: 'blur' }],
  sex: [{ required: true, message: '请选择性别', trigger: 'change' }],
  state: [{ required: true, message: '请选择就诊状态', trigger: 'change' }],
  enterTime: [{ required: true, message: '请选择入院时间', trigger: 'change' }]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request.get('/patient/page', {
      params: { current: currentPage.value, size: pageSize.value, keyword: keyword.value || undefined }
    })
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

const handleSearch = () => { currentPage.value = 1; fetchData() }

const handleAdd = () => {
  isEdit.value = false
  form.value = { sex: 1, state: 1 }
  dialogVisible.value = true
}
const handleEdit = (row) => { isEdit.value = true; form.value = { ...row }; dialogVisible.value = true }

const handleSave = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  if (isEdit.value) await request.put('/patient', form.value)
  else await request.post('/patient', form.value)
  ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
  dialogVisible.value = false
  fetchData()
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确认删除该患者？', '提示', { type: 'warning' })
  await request.delete(`/patient/${id}`)
  ElMessage.success('删除成功')
  fetchData()
}

onMounted(fetchData)
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-right { display: flex; gap: 10px; align-items: center; }
</style>
