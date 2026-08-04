<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>销售地点管理</span>
          <div class="header-right">
            <el-input v-model="keyword" placeholder="搜索药店名称/电话" clearable style="width:240px" @keyup.enter="handleSearch" @clear="handleSearch">
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button type="primary" @click="handleAdd">新增销售地点</el-button>
          </div>
        </div>
      </template>
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="saleId" label="ID" width="80" />
        <el-table-column prop="saleName" label="药店名称" />
        <el-table-column prop="salePhone" label="联系电话" width="150" />
        <el-table-column prop="createtime" label="创建时间" width="160" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.saleId)">删除</el-button>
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

    <!-- 月度新增趋势 -->
    <el-card style="margin-top:20px">
      <template #header>销售地点月度新增趋势</template>
      <div ref="trendChartRef" style="height:280px"></div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑销售地点' : '新增销售地点'" width="500px">
      <el-form :model="form" label-width="80px" :rules="rules" ref="formRef">
        <el-form-item label="药店名称" prop="saleName">
          <el-input v-model="form.saleName" placeholder="请输入药店名称" />
        </el-form-item>
        <el-form-item label="联系电话" prop="salePhone">
          <el-input v-model="form.salePhone" placeholder="请输入联系电话" />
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
import * as echarts from 'echarts'

const loading = ref(false)
const tableData = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({})
const keyword = ref('')
const trendChartRef = ref()
const formRef = ref()

const rules = {
  saleName: [{ required: true, message: '请输入药店名称', trigger: 'blur' }],
  salePhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request.get('/sale/page', {
      params: { current: currentPage.value, size: pageSize.value, keyword: keyword.value || undefined }
    })
    tableData.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

const handleSearch = () => { currentPage.value = 1; fetchData() }

const fetchTrend = async () => {
  try {
    const res = await request.get('/sale/trend')
    const data = res.data || []
    if (trendChartRef.value) {
      const chart = echarts.init(trendChartRef.value)
      chart.setOption({
        tooltip: {
          trigger: 'axis',
          backgroundColor: '#fff',
          borderColor: '#e2e8f0',
          textStyle: { color: '#1e293b', fontSize: 13 },
          boxShadow: '0 4px 16px rgba(0,0,0,.1)'
        },
        grid: { left: 20, right: 30, top: 30, bottom: 20 },
        xAxis: {
          type: 'category',
          data: data.map(i => i.month),
          axisLine: { lineStyle: { color: '#e2e8f0' } },
          axisLabel: { color: '#64748b', fontSize: 12 },
          axisTick: { show: false }
        },
        yAxis: {
          type: 'value',
          minInterval: 1,
          splitLine: { lineStyle: { color: '#f1f5f9', type: 'dashed' } },
          axisLabel: { color: '#64748b', fontSize: 12 }
        },
        series: [{
          name: '新增数量',
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 8,
          lineStyle: { width: 3, color: '#6366f1' },
          itemStyle: { color: '#6366f1', borderColor: '#fff', borderWidth: 2 },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(99,102,241,.25)' },
              { offset: 1, color: 'rgba(99,102,241,.02)' }
            ])
          },
          data: data.map(i => i.value)
        }]
      })
      window.addEventListener('resize', () => chart.resize())
    }
  } catch (e) { /* ignore */ }
}

const handleAdd = () => { isEdit.value = false; form.value = {}; dialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; form.value = { ...row }; dialogVisible.value = true }

const handleSave = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  if (isEdit.value) await request.put('/sale', form.value)
  else await request.post('/sale', form.value)
  ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
  dialogVisible.value = false
  fetchData()
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' })
  await request.delete(`/sale/${id}`)
  ElMessage.success('删除成功')
  fetchData()
}

onMounted(() => { fetchData(); fetchTrend() })
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-right { display: flex; gap: 10px; align-items: center; }
</style>
