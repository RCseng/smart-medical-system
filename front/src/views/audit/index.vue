<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>审计日志</span>
          <div class="header-right">
            <el-select v-model="filterModule" placeholder="操作模块" clearable style="width:160px" @change="handleSearch">
              <el-option v-for="m in moduleList" :key="m" :label="m" :value="m" />
            </el-select>
            <el-select v-model="filterAction" placeholder="操作类型" clearable style="width:120px" @change="handleSearch">
              <el-option label="登录" value="登录" />
              <el-option label="退出" value="退出" />
              <el-option label="查询" value="查询" />
              <el-option label="新增" value="新增" />
              <el-option label="修改" value="修改" />
              <el-option label="删除" value="删除" />
            </el-select>
            <el-input v-model="keyword" placeholder="搜索用户名/描述" clearable style="width:220px" @keyup.enter="handleSearch" @clear="handleSearch">
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
            <el-button type="primary" @click="handleSearch">查询</el-button>
          </div>
        </div>
      </template>
      <el-table :data="tableData" border stripe v-loading="loading" max-height="calc(100vh - 260px)">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="realname" label="操作人" width="120">
          <template #default="{ row }">
            <span v-if="row.realname">{{ row.realname }}</span>
            <el-tag v-else type="info" size="small">匿名</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="用户名" width="130" />
        <el-table-column prop="module" label="操作模块" width="140" />
        <el-table-column prop="action" label="操作类型" width="100">
          <template #default="{ row }">
            <el-tag :type="actionType(row.action)" size="small">{{ row.action }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="操作描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP地址" width="150" />
        <el-table-column prop="createTime" label="操作时间" width="180" sortable />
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const keyword = ref('')
const filterModule = ref('')
const filterAction = ref('')
const moduleList = ref([])

const actionType = (action) => {
  if (!action) return 'info'
  if (action.includes('登录')) return 'success'
  if (action.includes('退出')) return 'info'
  if (action.includes('新增')) return ''
  if (action.includes('修改')) return 'warning'
  if (action.includes('删除')) return 'danger'
  if (action.includes('失败')) return 'danger'
  return 'info'
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request.get('/audit/page', {
      params: {
        current: currentPage.value,
        size: pageSize.value,
        keyword: keyword.value || undefined,
        module: filterModule.value || undefined,
        action: filterAction.value || undefined
      }
    })
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

const fetchModules = async () => {
  try {
    const res = await request.get('/audit/modules')
    moduleList.value = res.data || []
  } catch (e) {}
}

const handleSearch = () => { currentPage.value = 1; fetchData() }

onMounted(() => { fetchData(); fetchModules() })
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-right { display: flex; gap: 10px; align-items: center; }
</style>
