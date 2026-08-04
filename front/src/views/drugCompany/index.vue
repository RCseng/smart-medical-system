<template>
  <div class="page-container">
    <!-- 公司管理 -->
    <el-card style="margin-bottom:20px">
      <template #header>
        <div class="card-header">
          <span>医药公司管理</span>
          <div class="header-right">
            <el-input v-model="companyKeyword" placeholder="搜索公司名称" clearable style="width:220px" @keyup.enter="handleCompanySearch" @clear="handleCompanySearch">
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
            <el-button type="primary" @click="handleCompanySearch">查询</el-button>
            <el-button type="primary" @click="handleAddCompany">新增公司</el-button>
          </div>
        </div>
      </template>
      <el-table :data="companyData" border stripe v-loading="companyLoading">
        <el-table-column prop="companyId" label="ID" width="80" />
        <el-table-column prop="companyName" label="公司名称" />
        <el-table-column prop="companyPhone" label="联系电话" width="150" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleEditCompany(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDeleteCompany(row.companyId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        style="margin-top:20px;justify-content:flex-end"
        v-model:current-page="companyPage"
        :page-size="companySize"
        :total="companyTotal"
        layout="total, prev, pager, next"
        @current-change="fetchCompanies"
      />
    </el-card>

    <!-- 政策管理 -->
    <el-card>
      <template #header>
        <div class="card-header">
          <span>政策管理</span>
          <el-button type="primary" @click="handleAddPolicy">新增政策</el-button>
        </div>
      </template>
      <el-table :data="policyData" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="companyId" label="公司ID" width="80" />
        <el-table-column prop="title" label="政策标题" />
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleEditPolicy(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDeletePolicy(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        style="margin-top:20px;justify-content:flex-end"
        v-model:current-page="policyPage"
        :page-size="policySize"
        :total="policyTotal"
        layout="total, prev, pager, next"
        @current-change="fetchPolicies"
      />
    </el-card>

    <!-- 公司弹窗 -->
    <el-dialog v-model="companyDialog" :title="isCompanyEdit ? '编辑公司' : '新增公司'" width="500px">
      <el-form :model="companyForm" label-width="80px" :rules="companyRules" ref="companyFormRef">
        <el-form-item label="公司名称" prop="companyName">
          <el-input v-model="companyForm.companyName" placeholder="请输入公司名称" />
        </el-form-item>
        <el-form-item label="联系电话" prop="companyPhone">
          <el-input v-model="companyForm.companyPhone" placeholder="请输入联系电话" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="companyDialog = false">取消</el-button>
        <el-button type="primary" @click="saveCompany">保存</el-button>
      </template>
    </el-dialog>

    <!-- 政策弹窗 -->
    <el-dialog v-model="policyDialog" :title="isPolicyEdit ? '编辑政策' : '新增政策'" width="500px">
      <el-form :model="policyForm" label-width="80px" :rules="policyRules" ref="policyFormRef">
        <el-form-item label="所属公司" prop="companyId">
          <el-select v-model="policyForm.companyId" placeholder="请选择公司" style="width:100%" filterable>
            <el-option v-for="item in companyOptions" :key="item.companyId" :label="item.companyName" :value="item.companyId" />
          </el-select>
        </el-form-item>
        <el-form-item label="政策标题" prop="title">
          <el-input v-model="policyForm.title" placeholder="请输入政策标题" />
        </el-form-item>
        <el-form-item label="详细内容" prop="message">
          <el-input v-model="policyForm.message" type="textarea" :rows="4" placeholder="请输入详细内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="policyDialog = false">取消</el-button>
        <el-button type="primary" @click="savePolicy">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

// 公司相关
const companyLoading = ref(false)
const companyData = ref([])
const companyPage = ref(1)
const companySize = ref(10)
const companyTotal = ref(0)
const companyDialog = ref(false)
const isCompanyEdit = ref(false)
const companyForm = ref({})
const companyKeyword = ref('')
const companyFormRef = ref()
const companyOptions = ref([])

const companyRules = {
  companyName: [{ required: true, message: '请输入公司名称', trigger: 'blur' }],
  companyPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

const fetchCompanies = async () => {
  companyLoading.value = true
  try {
    const params = { current: companyPage.value, size: companySize.value }
    if (companyKeyword.value) params.keyword = companyKeyword.value
    const res = await request.get('/drugCompany/page', { params })
    companyData.value = res.data.records
    companyTotal.value = res.data.total
  } finally { companyLoading.value = false }
}

const handleCompanySearch = () => { companyPage.value = 1; fetchCompanies() }

const fetchCompanyOptions = async () => {
  try {
    const res = await request.get('/drugCompany/list')
    companyOptions.value = res.data || []
  } catch (e) { /* ignore */ }
}

const handleAddCompany = () => { isCompanyEdit.value = false; companyForm.value = {}; companyDialog.value = true }
const handleEditCompany = (row) => { isCompanyEdit.value = true; companyForm.value = { ...row }; companyDialog.value = true }
const saveCompany = async () => {
  const valid = await companyFormRef.value?.validate().catch(() => false)
  if (!valid) return
  if (isCompanyEdit.value) await request.put('/drugCompany', companyForm.value)
  else await request.post('/drugCompany', companyForm.value)
  ElMessage.success(isCompanyEdit.value ? '修改成功' : '新增成功')
  companyDialog.value = false
  fetchCompanies()
  fetchCompanyOptions()
}
const handleDeleteCompany = async (id) => {
  await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' })
  await request.delete(`/drugCompany/${id}`)
  ElMessage.success('删除成功')
  fetchCompanies()
}

// 政策相关
const policyData = ref([])
const policyPage = ref(1)
const policySize = ref(10)
const policyTotal = ref(0)
const policyDialog = ref(false)
const isPolicyEdit = ref(false)
const policyForm = ref({})
const policyFormRef = ref()

const policyRules = {
  companyId: [{ required: true, message: '请选择公司', trigger: 'change' }],
  title: [{ required: true, message: '请输入政策标题', trigger: 'blur' }],
  message: [{ required: true, message: '请输入详细内容', trigger: 'blur' }]
}

const fetchPolicies = async () => {
  const res = await request.get('/drugCompany/policy/page', { params: { current: policyPage.value, size: policySize.value } })
  policyData.value = res.data.records
  policyTotal.value = res.data.total
}

const handleAddPolicy = () => { isPolicyEdit.value = false; policyForm.value = {}; policyDialog.value = true }
const handleEditPolicy = (row) => { isPolicyEdit.value = true; policyForm.value = { ...row }; policyDialog.value = true }
const savePolicy = async () => {
  const valid = await policyFormRef.value?.validate().catch(() => false)
  if (!valid) return
  if (isPolicyEdit.value) await request.put('/drugCompany/policy', policyForm.value)
  else await request.post('/drugCompany/policy', policyForm.value)
  ElMessage.success(isPolicyEdit.value ? '修改成功' : '新增成功')
  policyDialog.value = false
  fetchPolicies()
}
const handleDeletePolicy = async (id) => {
  await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' })
  await request.delete(`/drugCompany/policy/${id}`)
  ElMessage.success('删除成功')
  fetchPolicies()
}

onMounted(() => { fetchCompanies(); fetchPolicies(); fetchCompanyOptions() })
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-right { display: flex; gap: 10px; align-items: center; }
</style>
