<template>
  <div class="page-container">
    <!-- 公司管理 -->
    <el-card style="margin-bottom:20px">
      <template #header>
        <div class="card-header">
          <span>医药公司管理</span>
          <el-button type="primary" @click="handleAddCompany">新增公司</el-button>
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
      <el-form :model="companyForm" label-width="80px">
        <el-form-item label="公司名称"><el-input v-model="companyForm.companyName" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="companyForm.companyPhone" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="companyDialog = false">取消</el-button>
        <el-button type="primary" @click="saveCompany">保存</el-button>
      </template>
    </el-dialog>

    <!-- 政策弹窗 -->
    <el-dialog v-model="policyDialog" :title="isPolicyEdit ? '编辑政策' : '新增政策'" width="500px">
      <el-form :model="policyForm" label-width="80px">
        <el-form-item label="公司ID"><el-input v-model="policyForm.companyId" /></el-form-item>
        <el-form-item label="政策标题"><el-input v-model="policyForm.title" /></el-form-item>
        <el-form-item label="详细内容"><el-input v-model="policyForm.message" type="textarea" :rows="4" /></el-form-item>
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

const fetchCompanies = async () => {
  companyLoading.value = true
  try {
    const res = await request.get('/drugCompany/page', { params: { current: companyPage.value, size: companySize.value } })
    companyData.value = res.data.records
    companyTotal.value = res.data.total
  } finally { companyLoading.value = false }
}

const handleAddCompany = () => { isCompanyEdit.value = false; companyForm.value = {}; companyDialog.value = true }
const handleEditCompany = (row) => { isCompanyEdit.value = true; companyForm.value = { ...row }; companyDialog.value = true }
const saveCompany = async () => {
  if (isCompanyEdit.value) await request.put('/drugCompany', companyForm.value)
  else await request.post('/drugCompany', companyForm.value)
  ElMessage.success(isCompanyEdit.value ? '修改成功' : '新增成功')
  companyDialog.value = false
  fetchCompanies()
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

const fetchPolicies = async () => {
  const res = await request.get('/drugCompany/policy/page', { params: { current: policyPage.value, size: policySize.value } })
  policyData.value = res.data.records
  policyTotal.value = res.data.total
}

const handleAddPolicy = () => { isPolicyEdit.value = false; policyForm.value = {}; policyDialog.value = true }
const handleEditPolicy = (row) => { isPolicyEdit.value = true; policyForm.value = { ...row }; policyDialog.value = true }
const savePolicy = async () => {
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

onMounted(() => { fetchCompanies(); fetchPolicies() })
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
