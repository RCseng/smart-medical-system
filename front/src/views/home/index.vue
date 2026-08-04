<template>
  <div class="home-page">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6" v-for="item in statCards" :key="item.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" :style="{ background: item.color }">
              <el-icon :size="28"><component :is="item.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ item.value }}</p>
              <p class="stat-label">{{ item.label }}</p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表面板 -->
    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="12">
        <el-card>
          <template #header>医师职称分布</template>
          <div ref="barChartRef" style="height:300px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>医院科室分布</template>
          <div ref="pieChartRef" style="height:300px"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 最新政策 -->
    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="12">
        <el-card>
          <template #header>最新医保政策</template>
          <el-timeline>
            <el-timeline-item
              v-for="item in medicalPolicies"
              :key="item.id"
              :timestamp="item.createTime"
            >
              {{ item.title }}
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>最新医药公司政策</template>
          <el-timeline>
            <el-timeline-item
              v-for="item in companyPolicies"
              :key="item.id"
              :timestamp="item.createTime"
            >
              {{ item.title }}
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import * as echarts from 'echarts'

const barChartRef = ref()
const pieChartRef = ref()
const medicalPolicies = ref([])
const companyPolicies = ref([])

const statCards = ref([
  { label: '医师人数', value: 0, icon: 'UserFilled', color: '#409eff' },
  { label: '销售药品', value: 0, icon: 'FirstAidKit', color: '#67c23a' },
  { label: '合作企业', value: 0, icon: 'OfficeBuilding', color: '#e6a23c' },
  { label: '销售地点', value: 0, icon: 'Shop', color: '#f56c6c' }
])

onMounted(async () => {
  // 统计数据
  try {
    const res = await request.get('/home/stats')
    statCards.value[0].value = res.data.doctorCount || 0
    statCards.value[1].value = res.data.drugCount || 0
    statCards.value[2].value = res.data.companyCount || 0
    statCards.value[3].value = res.data.saleCount || 0
  } catch (e) { /* ignore */ }

  // 医保政策
  try {
    const res = await request.get('/home/medicalPolicies')
    medicalPolicies.value = res.data || []
  } catch (e) { /* ignore */ }

  // 公司政策
  try {
    const res = await request.get('/home/companyPolicies')
    companyPolicies.value = res.data || []
  } catch (e) { /* ignore */ }

  // 柱状图
  if (barChartRef.value) {
    const chart = echarts.init(barChartRef.value)
    chart.setOption({
      tooltip: {},
      xAxis: { data: ['主任医师', '副主任医师', '主治医师', '住院医师', '实习医师'] },
      yAxis: {},
      series: [{ name: '人数', type: 'bar', data: [12, 25, 30, 18, 5] }]
    })
  }

  // 饼状图
  if (pieChartRef.value) {
    const chart = echarts.init(pieChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        data: [
          { value: 20, name: '内科' },
          { value: 15, name: '外科' },
          { value: 10, name: '儿科' },
          { value: 12, name: '妇产科' },
          { value: 8, name: '骨科' }
        ]
      }]
    })
  }
})
</script>

<style scoped>
.home-page { padding: 0; }
.stat-card { cursor: pointer; }
.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}
.stat-icon {
  width: 56px; height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}
.stat-value { font-size: 28px; font-weight: bold; color: #303133; }
.stat-label { font-size: 14px; color: #909399; margin-top: 4px; }
</style>
