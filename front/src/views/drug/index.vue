<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>药品信息管理</span>
          <div class="header-right">
            <el-input v-model="keyword" placeholder="搜索药品名称/功效" clearable style="width:220px" @keyup.enter="handleSearch" @clear="handleSearch">
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button type="primary" @click="handleAdd">新增药品</el-button>
          </div>
        </div>
      </template>
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="drugId" label="ID" width="70" />
        <el-table-column prop="drugName" label="药品名称" width="150" />
        <el-table-column label="图片" width="100">
          <template #default="{ row }">
            <el-image v-if="row.drugImg" :src="row.drugImg" :preview-src-list="[row.drugImg]" fit="cover" style="width:50px;height:50px;border-radius:6px" />
            <span v-else class="no-img">无</span>
          </template>
        </el-table-column>
        <el-table-column prop="drugEffect" label="功效" show-overflow-tooltip />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.drugId)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑药品' : '新增药品'" width="600px">
      <el-form :model="form" label-width="80px" :rules="rules" ref="formRef">
        <el-form-item label="药品名称" prop="drugName">
          <el-input v-model="form.drugName" placeholder="请输入药品名称" />
        </el-form-item>
        <el-form-item label="功效主治" prop="drugEffect">
          <el-input v-model="form.drugEffect" type="textarea" :rows="3" placeholder="请输入功效主治" />
        </el-form-item>
        <el-form-item label="成分规格"><el-input v-model="form.drugInfo" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="药品图片">
          <el-upload
            :show-file-list="false"
            :http-request="handleUpload"
            accept="image/*"
          >
            <img v-if="form.drugImg" :src="form.drugImg" class="upload-img" />
            <el-button v-else type="primary" plain>上传图片</el-button>
          </el-upload>
          <p class="upload-tip">支持 jpg/png 等图片格式，点击图片可重新上传</p>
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
const formRef = ref()
const keyword = ref('')

const rules = {
  drugName: [{ required: true, message: '请输入药品名称', trigger: 'blur' }],
  drugEffect: [{ required: true, message: '请输入功效主治', trigger: 'blur' }]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request.get('/drug/page', {
      params: { current: currentPage.value, size: pageSize.value, keyword: keyword.value || undefined }
    })
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

const handleSearch = () => { currentPage.value = 1; fetchData() }

const handleAdd = () => { isEdit.value = false; form.value = {}; dialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; form.value = { ...row }; dialogVisible.value = true }

const handleSave = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  if (isEdit.value) await request.put('/drug', form.value)
  else await request.post('/drug', form.value)
  ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
  dialogVisible.value = false
  fetchData()
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' })
  await request.delete(`/drug/${id}`)
  ElMessage.success('删除成功')
  fetchData()
}

// 自定义上传：调用后端 /file/upload
const handleUpload = async ({ file }) => {
  const fd = new FormData()
  fd.append('file', file)
  const res = await request.post('/file/upload', fd, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
  form.value.drugImg = res.data
  ElMessage.success('图片上传成功')
}

onMounted(fetchData)
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-right { display: flex; gap: 10px; align-items: center; }
.no-img { color: #c0c4cc; font-size: 12px; }
.upload-img {
  width: 120px; height: 120px;
  object-fit: cover;
  border-radius: 8px;
  border: 1px dashed #dcdfe6;
  cursor: pointer;
}
.upload-tip { font-size: 12px; color: #909399; margin-top: 6px; }
</style>
