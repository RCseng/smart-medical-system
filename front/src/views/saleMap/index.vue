<template>
  <div class="map-page">
    <!-- 左上工具栏 -->
    <div class="map-toolbar">
      <div class="toolbar-left">
        <span class="toolbar-title">📍 销售地点分布</span>
        <el-tag size="small" type="info">{{ markers.length }} 个药店</el-tag>
      </div>
      <div class="toolbar-right">
        <el-input v-model="searchKeyword" placeholder="搜索地址定位" clearable size="default"
          style="width:260px" @keyup.enter="searchPlace">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button type="primary" @click="addByClick">在地图上选点新增</el-button>
        <el-button @click="resetView">复位视图</el-button>
      </div>
    </div>

    <!-- 地图容器 -->
    <div ref="mapRef" class="map-container"></div>

    <!-- AMap SDK 加载中 -->
    <div v-if="!mapReady" class="map-loading">
      <el-icon class="loading-icon" :size="36"><Loading /></el-icon>
      <p>地图加载中...</p>
    </div>

    <!-- 左下点击提示 -->
    <div v-if="pickingMode" class="pick-hint">
      <el-alert title="请在地图上点击目标位置" type="warning" :closable="false" center show-icon />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑销售地点' : '新增销售地点'" width="480px" destroy-on-close>
      <el-form :model="form" label-width="80px" :rules="rules" ref="formRef">
        <el-form-item label="药店名称" prop="saleName">
          <el-input v-model="form.saleName" placeholder="请输入药店名称" />
        </el-form-item>
        <el-form-item label="联系电话" prop="salePhone">
          <el-input v-model="form.salePhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="详细地址" prop="address">
          <el-input v-model="form.address" placeholder="点击地图自动填充或手动输入">
            <template #append>
              <el-button @click="reGeocode" :loading="geoLoading">定位</el-button>
            </template>
          </el-input>
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="经度" prop="longitude">
              <el-input-number v-model="form.longitude" :precision="6" :step="0.001" controls-position="right" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="纬度" prop="latitude">
              <el-input-number v-model="form.latitude" :precision="6" :step="0.001" controls-position="right" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
      </template>
    </el-dialog>

    <!-- 标记点击详情卡片 -->
    <div v-if="activeSale" class="info-card">
      <h4>{{ activeSale.saleName }}</h4>
      <p><el-icon><Phone /></el-icon> {{ activeSale.salePhone || '暂无' }}</p>
      <p><el-icon><Location /></el-icon> {{ activeSale.address || '暂无地址' }}</p>
      <p class="coords">经纬度: {{ activeSale.longitude?.toFixed(4) }}, {{ activeSale.latitude?.toFixed(4) }}</p>
      <div class="info-actions">
        <el-button size="small" type="primary" @click="editActive">编辑</el-button>
        <el-button size="small" type="danger" @click="deleteActive">删除</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, computed } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

// ---- 地图相关 ----
const mapRef = ref(null)
let map = null
let geocoder = null
const mapReady = ref(false)
const markers = ref([])
const activeSale = ref(null)
const pickingMode = ref(false)
const searchKeyword = ref('')

// ---- 弹窗相关 ----
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const saving = ref(false)
const geoLoading = ref(false)
const form = ref({})

const rules = {
  saleName: [{ required: true, message: '请输入药店名称', trigger: 'blur' }],
  salePhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  longitude: [{ required: true, message: '请选择地图位置', trigger: 'blur' }],
  latitude: [{ required: true, message: '请选择地图位置', trigger: 'blur' }]
}

// ---- 初始化地图 ----
const initMap = () => {
  if (!window.AMap) {
    ElMessage.error('高德地图加载失败，请检查网络和 API Key')
    return
  }
  map = new window.AMap.Map(mapRef.value, {
    center: [120.3826, 36.0671],  // 青岛市
    zoom: 11,
    resizeEnable: true,
    mapStyle: 'amap://styles/light'
  })
  geocoder = new window.AMap.Geocoder()
  mapReady.value = true

  // 点击地图：选择模式时拾取坐标
  map.on('click', (e) => {
    if (pickingMode.value) {
      pickingMode.value = false
      form.value.longitude = e.lnglat.getLng()
      form.value.latitude = e.lnglat.getLat()
      // 逆地理编码
      reverseGeocode(e.lnglat.getLng(), e.lnglat.getLat()).then(addr => {
        if (addr) form.value.address = addr
      })
      isEdit.value = false
      dialogVisible.value = true
    }
  })

  loadMarkers()
}

// ---- 加载所有销售点标记 ----
const loadMarkers = async () => {
  try {
    const res = await request.get('/sale/list')
    const list = res.data || []
    // 清除旧标记
    map.clearMap()
    markers.value = []

    list.forEach(item => {
      if (item.longitude == null || item.latitude == null) return
      const marker = new window.AMap.Marker({
        position: [item.longitude, item.latitude],
        title: item.saleName,
        label: {
          content: `<span style="background:#6366f1;color:#fff;padding:2px 6px;border-radius:4px;font-size:12px;white-space:nowrap">${item.saleName}</span>`,
          direction: 'top'
        },
        offset: new window.AMap.Pixel(0, -30)
      })
      marker.saleData = item
      marker.on('click', () => {
        activeSale.value = item
      })
      map.add(marker)
      markers.value.push(marker)
    })

    if (markers.value.length > 0) {
      map.setFitView(null, false, [80, 80, 300, 200])
    }
  } catch (e) {
    // ignore
  }
}

// ---- 搜索地址 ----
const searchPlace = () => {
  if (!searchKeyword.value.trim()) return
  window.AMap.plugin('AMap.PlaceSearch', () => {
    const placeSearch = new window.AMap.PlaceSearch({
      city: '青岛',
      pageSize: 1
    })
    placeSearch.search(searchKeyword.value, (status, result) => {
      if (status === 'complete' && result.poiList?.pois?.length > 0) {
        const poi = result.poiList.pois[0]
        map.setCenter([poi.location.getLng(), poi.location.getLat()])
        map.setZoom(15)
      } else {
        ElMessage.warning('未找到该地址')
      }
    })
  })
}

// ---- 逆地理编码 ----
const reverseGeocode = (lng, lat) => {
  return new Promise((resolve) => {
    geocoder.getAddress([lng, lat], (status, result) => {
      if (status === 'complete' && result.regeocode) {
        resolve(result.regeocode.formattedAddress || '')
      } else {
        resolve('')
      }
    })
  })
}

const reGeocode = async () => {
  if (form.value.longitude == null || form.value.latitude == null) {
    ElMessage.warning('请先设置经纬度')
    return
  }
  geoLoading.value = true
  const addr = await reverseGeocode(form.value.longitude, form.value.latitude)
  geoLoading.value = false
  if (addr) {
    form.value.address = addr
    ElMessage.success('地址已获取')
  } else {
    ElMessage.warning('获取地址失败')
  }
}

// ---- 新增/编辑 ----
const addByClick = () => {
  pickingMode.value = true
  form.value = {}
  ElMessage.info('请在地图上点击目标位置')
}

const editActive = () => {
  isEdit.value = true
  form.value = { ...activeSale.value }
  dialogVisible.value = true
}

const handleSave = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (isEdit.value) {
      await request.put('/sale', form.value)
      ElMessage.success('修改成功')
    } else {
      await request.post('/sale', form.value)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    activeSale.value = null
    await loadMarkers()
  } finally {
    saving.value = false
  }
}

const deleteActive = async () => {
  await ElMessageBox.confirm(`确认删除「${activeSale.value.saleName}」？`, '提示', { type: 'warning' })
  await request.delete(`/sale/${activeSale.value.saleId}`)
  ElMessage.success('删除成功')
  activeSale.value = null
  await loadMarkers()
}

// ---- 复位 ----
const resetView = () => {
  map.setCenter([120.3826, 36.0671])
  map.setZoom(11)
  activeSale.value = null
}

// ---- 生命周期 ----
onMounted(() => {
  // 等待 AMap SDK 加载
  if (window.AMap) {
    initMap()
  } else {
    const timer = setInterval(() => {
      if (window.AMap) {
        clearInterval(timer)
        initMap()
      }
    }, 200)
  }
})

onBeforeUnmount(() => {
  if (map) map.destroy()
})
</script>

<style scoped>
.map-page {
  flex: 1;
  min-height: 0;
  position: relative;
}

/* 工具栏 */
.map-toolbar {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  background: rgba(255,255,255,.95);
  backdrop-filter: blur(8px);
  border: 1px solid rgba(0,0,0,.06);
  border-radius: 12px;
  padding: 10px 16px;
  margin: 12px 16px;
  box-shadow: 0 2px 12px rgba(0,0,0,.06);
}
.toolbar-left { display: flex; align-items: center; gap: 10px; }
.toolbar-title { font-size: 16px; font-weight: 600; color: #1e293b; }
.toolbar-right { display: flex; gap: 8px; align-items: center; flex-wrap: wrap; }

/* 地图容器 */
.map-container {
  width: 100%;
  height: 100%;
}

/* 加载中遮罩 */
.map-loading {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f1f5f9;
  z-index: 50;
  color: #64748b;
  font-size: 14px;
  gap: 8px;
}
.loading-icon { animation: spin 1s linear infinite; }
@keyframes spin { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }

/* 选点提示 */
.pick-hint {
  position: absolute;
  bottom: 30px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 100;
}

/* 详情卡片 */
.info-card {
  position: absolute;
  bottom: 24px;
  right: 20px;
  z-index: 100;
  background: rgba(255,255,255,.96);
  backdrop-filter: blur(8px);
  border-radius: 12px;
  padding: 16px 20px;
  box-shadow: 0 4px 20px rgba(0,0,0,.1);
  min-width: 240px;
  border: 1px solid rgba(0,0,0,.06);
}
.info-card h4 {
  margin: 0 0 10px;
  font-size: 16px;
  color: #1e293b;
  border-bottom: 1px solid #f1f5f9;
  padding-bottom: 8px;
}
.info-card p {
  margin: 6px 0;
  font-size: 13px;
  color: #64748b;
  display: flex;
  align-items: center;
  gap: 4px;
}
.info-card .coords { font-size: 12px; color: #94a3b8; }
.info-actions {
  margin-top: 10px;
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}
</style>
