<template>
  <div class="home-page">
    <!-- 统计卡片 KPI -->
    <div class="kpi-row">
      <div class="kpi-card" v-for="item in statCards" :key="item.label">
        <div class="kpi-icon" :style="{ background: item.bg }">
          <el-icon :size="24"><component :is="item.icon" /></el-icon>
        </div>
        <div class="kpi-body">
          <span class="kpi-value">{{ item.value }}</span>
          <span class="kpi-label">{{ item.label }}</span>
        </div>
        <div class="kpi-trend" :class="item.trend > 0 ? 'up' : 'down'">
          <el-icon :size="14"><CaretTop v-if="item.trend > 0" /><CaretBottom v-else /></el-icon>
          <span>{{ Math.abs(item.trend) }}%</span>
        </div>
      </div>
    </div>

    <!-- 图表区 -->
    <div class="chart-row">
      <div class="chart-card">
        <div class="chart-card-header">
          <span>医师职称分布</span>
          <span class="chart-subtitle">各级别医师人数统计</span>
        </div>
        <div ref="barChartRef" class="chart-body"></div>
      </div>
      <div class="chart-card">
        <div class="chart-card-header">
          <span>医院科室分布</span>
          <span class="chart-subtitle">各医院科室人数占比</span>
        </div>
        <div ref="pieChartRef" class="chart-body"></div>
      </div>
    </div>

    <!-- 政策时间线 -->
    <div class="chart-row">
      <div class="chart-card">
        <div class="chart-card-header">
          <span>最新医保政策</span>
          <el-tag size="small" type="info">实时</el-tag>
        </div>
        <div class="timeline-list">
          <div class="timeline-item" v-for="item in medicalPolicies" :key="item.id">
            <div class="timeline-dot"></div>
            <div class="timeline-content">
              <p class="timeline-title">{{ item.title }}</p>
              <p class="timeline-time">{{ item.createTime }}</p>
            </div>
          </div>
          <el-empty v-if="!medicalPolicies.length" description="暂无数据" :image-size="60" />
        </div>
      </div>
      <div class="chart-card">
        <div class="chart-card-header">
          <span>最新医药公司政策</span>
          <el-tag size="small" type="warning">实时</el-tag>
        </div>
        <div class="timeline-list">
          <div class="timeline-item" v-for="item in companyPolicies" :key="item.id">
            <div class="timeline-dot accent"></div>
            <div class="timeline-content">
              <p class="timeline-title">{{ item.title }}</p>
              <p class="timeline-time">{{ $filters?.formatDate ? $filters.formatDate(item.createTime) : item.createTime }}</p>
            </div>
          </div>
          <el-empty v-if="!companyPolicies.length" description="暂无数据" :image-size="60" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import request from '@/utils/request'
import * as echarts from 'echarts'

const barChartRef = ref()
const pieChartRef = ref()
const medicalPolicies = ref([])
const companyPolicies = ref([])

const statCards = ref([
  { label: '医师人数', value: 0, icon: 'UserFilled', bg: 'linear-gradient(135deg, #6366f1, #4f46e5)', trend: 12, color: '#6366f1' },
  { label: '销售药品', value: 0, icon: 'FirstAidKit', bg: 'linear-gradient(135deg, #10b981, #059669)', trend: 8, color: '#10b981' },
  { label: '合作企业', value: 0, icon: 'OfficeBuilding', bg: 'linear-gradient(135deg, #f59e0b, #d97706)', trend: -3, color: '#f59e0b' },
  { label: '销售地点', value: 0, icon: 'Shop', bg: 'linear-gradient(135deg, #ef4444, #dc2626)', trend: 15, color: '#ef4444' }
])

onMounted(async () => {
  try { const res = await request.get('/home/stats'); const d = res.data || {}
    statCards.value[0].value = d.doctorCount || 0
    statCards.value[1].value = d.drugCount || 0
    statCards.value[2].value = d.companyCount || 0
    statCards.value[3].value = d.saleCount || 0
  } catch (e) {}
  try { const res = await request.get('/home/medicalPolicies'); medicalPolicies.value = res.data || [] } catch (e) {}
  try { const res = await request.get('/home/companyPolicies'); companyPolicies.value = res.data || [] } catch (e) {}

  await nextTick()
  initBarChart()
  initPieChart()
})

const initBarChart = async () => {
  try {
    const res = await request.get('/home/doctorLevelStats')
    const data = res.data || []
    if (barChartRef.value) {
      const chart = echarts.init(barChartRef.value)
      chart.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, backgroundColor: '#fff', borderColor: '#e2e8f0', textStyle: { color: '#1e293b' } },
        grid: { left: 20, right: 20, top: 30, bottom: 20 },
        xAxis: { type: 'category', data: data.map(i => i.name), axisLine: { lineStyle: { color: '#e2e8f0' } }, axisLabel: { color: '#64748b', fontSize: 12 }, axisTick: { show: false } },
        yAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { color: '#f1f5f9' } }, axisLabel: { color: '#64748b' } },
        series: [{
          name: '人数', type: 'bar', barWidth: 32,
          itemStyle: { borderRadius: [6, 6, 0, 0], color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#818cf8' }, { offset: 1, color: '#6366f1' }]) },
          data: data.map(i => i.value)
        }]
      })
      window.addEventListener('resize', () => chart.resize())
    }
  } catch (e) {}
}

const initPieChart = async () => {
  try {
    const res = await request.get('/home/hospitalStats')
    const data = res.data || []
    if (pieChartRef.value) {
      const chart = echarts.init(pieChartRef.value)
      chart.setOption({
        tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)', backgroundColor: '#fff', borderColor: '#e2e8f0', textStyle: { color: '#1e293b' } },
        series: [{
          type: 'pie', radius: ['55%', '82%'], center: ['50%', '52%'],
          itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 3 },
          label: { show: false },
          emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' }, scaleSize: 10 },
          data: data.map(i => ({ name: i.name, value: i.value }))
        }],
        color: ['#6366f1', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6', '#06b6d4', '#ec4899', '#14b8a6']
      })
      window.addEventListener('resize', () => chart.resize())
    }
  } catch (e) {}
}
</script>

<style scoped>
.home-page { animation: fadeIn 0.4s ease; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(12px); } to { opacity: 1; transform: translateY(0); } }

/* ===== KPI 卡片 ===== */
.kpi-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}
.kpi-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 3px rgba(0,0,0,.04), 0 1px 2px rgba(0,0,0,.03);
  transition: all 0.3s ease;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}
.kpi-card::after {
  content: '';
  position: absolute;
  top: -30px; right: -30px;
  width: 80px; height: 80px;
  border-radius: 50%;
  background: rgba(255,255,255,.1);
  pointer-events: none;
}
.kpi-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(0,0,0,.1);
}
.kpi-icon {
  width: 52px; height: 52px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}
.kpi-body { flex: 1; display: flex; flex-direction: column; }
.kpi-value {
  font-size: 28px;
  font-weight: 800;
  color: #1e293b;
  line-height: 1.2;
}
.kpi-label {
  font-size: 13px;
  color: #94a3b8;
  font-weight: 500;
  margin-top: 2px;
}
.kpi-trend {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 13px;
  font-weight: 600;
  padding: 4px 8px;
  border-radius: 8px;
}
.kpi-trend.up { color: #10b981; background: rgba(16,185,129,.08); }
.kpi-trend.down { color: #ef4444; background: rgba(239,68,68,.08); }

/* ===== 图表卡片 ===== */
.chart-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 24px;
}
.chart-card {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 1px 3px rgba(0,0,0,.04), 0 1px 2px rgba(0,0,0,.03);
  padding: 20px 24px;
  transition: box-shadow 0.3s;
}
.chart-card:hover { box-shadow: 0 4px 16px rgba(0,0,0,.08); }
.chart-card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  font-weight: 700;
  font-size: 15px;
  color: #1e293b;
}
.chart-subtitle { font-weight: 400; font-size: 12px; color: #94a3b8; margin-left: auto; }
.chart-body { height: 320px; }

/* ===== 时间线 ===== */
.timeline-list { padding: 4px 0; max-height: 320px; overflow-y: auto; }
.timeline-item { display: flex; gap: 14px; padding: 12px 0; position: relative; }
.timeline-item:not(:last-child) { border-bottom: 1px solid #f1f5f9; }
.timeline-dot {
  width: 10px; height: 10px;
  border-radius: 50%;
  background: #6366f1;
  margin-top: 5px;
  flex-shrink: 0;
  box-shadow: 0 0 0 4px rgba(99,102,241,.12);
}
.timeline-dot.accent { background: #f59e0b; box-shadow: 0 0 0 4px rgba(245,158,11,.12); }
.timeline-content { flex: 1; min-width: 0; }
.timeline-title {
  font-size: 14px;
  font-weight: 500;
  color: #334155;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.timeline-time {
  font-size: 12px;
  color: #94a3b8;
  margin-top: 4px;
}

@media (max-width: 1400px) {
  .kpi-row { grid-template-columns: repeat(2, 1fr); }
}
@media (max-width: 900px) {
  .chart-row { grid-template-columns: 1fr; }
  .kpi-row { grid-template-columns: 1fr; }
}
</style>
