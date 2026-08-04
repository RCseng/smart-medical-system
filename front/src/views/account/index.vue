<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <div class="header-right">
            <el-input v-model="keyword" placeholder="搜索用户名/姓名/电话" clearable style="width:240px" @keyup.enter="handleSearch" @clear="handleSearch">
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button type="primary" @click="handleAdd">新增用户</el-button>
          </div>
        </div>
      </template>
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="uname" label="用户名" width="130" />
        <el-table-column prop="realname" label="真实姓名" width="120" />
        <el-table-column prop="phonenumber" label="联系电话" width="140" />
        <el-table-column prop="utype" label="用户类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.utype === '1' ? 'danger' : row.utype === '2' ? 'warning' : 'info'" size="small">
              {{ utypeMap[row.utype] || row.utype }}
            </el-tag>
          </template>
        </el-table-column>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑用户' : '新增用户'" width="500px">
      <el-form :model="form" label-width="80px" :rules="rules" ref="formRef">
        <el-form-item label="用户名" prop="uname">
          <el-input v-model="form.uname" placeholder="请输入用户名" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realname">
          <el-input v-model="form.realname" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phonenumber" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="用户类型" prop="utype">
          <el-select v-model="form.utype" placeholder="请选择用户类型" style="width:100%">
            <el-option label="管理员" value="1" />
            <el-option label="医师" value="2" />
            <el-option label="患者" value="3" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="!isEdit" label="密码" prop="pwd">
          <el-input v-model="form.pwd" type="password" placeholder="请输入密码，默认为123456" show-password />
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

const utypeMap = { '1': '管理员', '2': '医师', '3': '患者' }

const rules = {
  uname: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  realname: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  utype: [{ required: true, message: '请选择用户类型', trigger: 'change' }]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request.get('/account/page', {
      params: { current: currentPage.value, size: pageSize.value, keyword: keyword.value || undefined }
    })
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

const handleSearch = () => { currentPage.value = 1; fetchData() }

const handleAdd = () => {
  isEdit.value = false
  form.value = { utype: '3', pwd: '123456' }
  dialogVisible.value = true
}
const handleEdit = (row) => { isEdit.value = true; form.value = { ...row }; dialogVisible.value = true }

const handleSave = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  if (isEdit.value) {
    await request.put('/account', form.value)
  } else {
    await request.post('/account', form.value)
  }
  ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
  dialogVisible.value = false
  fetchData()
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确认删除该用户？', '提示', { type: 'warning' })
  await request.delete(`/account/${id}`)
  ElMessage.success('删除成功')
  fetchData()
}

const handleResetPwd = async (row) => {
  await ElMessageBox.confirm(`确认将「${row.realname || row.uname}」的密码重置为 123456？`, '重置密码', { type: 'warning' })
  await request.put(`/account/resetPwd/${row.id}`)
  ElMessage.success('密码已重置为 123456')
}

onMounted(fetchData)
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-right { display: flex; gap: 10px; align-items: center; }
</style>
