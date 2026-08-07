<template>
  <div class="page-container">
    <!-- 权限菜单列表 -->
    <el-card style="margin-bottom:20px">
      <template #header>
        <div class="card-header">
          <span>权限菜单管理</span>
          <div class="header-right">
            <el-input v-model="keyword" placeholder="搜索菜单名称/路径" clearable style="width:220px" @keyup.enter="fetchMenus" @clear="fetchMenus">
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
            <el-button type="primary" @click="fetchMenus">查询</el-button>
            <el-button type="primary" @click="handleAddMenu">新增菜单</el-button>
          </div>
        </div>
      </template>
      <el-table :data="menuData" border stripe v-loading="menuLoading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="菜单标识" width="130" />
        <el-table-column prop="title" label="菜单名称" width="150" />
        <el-table-column prop="path" label="路由路径" width="160" />
        <el-table-column prop="level" label="层级" width="70" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleEditMenu(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDeleteMenu(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        style="margin-top:20px;justify-content:flex-end"
        v-model:current-page="menuPage" :page-size="menuSize" :total="menuTotal"
        layout="total, prev, pager, next" @current-change="fetchMenus"
      />
    </el-card>

    <!-- 角色权限分配 -->
    <el-card>
      <template #header>
        <div class="card-header">
          <span>角色权限分配</span>
          <el-button type="primary" :loading="saving" @click="saveRolePerms">保存权限</el-button>
        </div>
      </template>
      <el-form label-width="80px">
        <el-form-item label="选择角色">
          <el-select v-model="selectedRole" placeholder="请选择角色" @change="loadRolePerms" style="width:200px">
            <el-option label="管理员 (1)" value="1" />
            <el-option label="医  师 (2)" value="2" />
            <el-option label="患  者 (3)" value="3" />
          </el-select>
        </el-form-item>
      </el-form>
      <el-checkbox-group v-model="checkedPermIds" v-if="selectedRole" style="display:grid;grid-template-columns:repeat(3,1fr);gap:12px 8px">
        <el-checkbox v-for="p in allMenus" :key="p.id" :value="p.id" :label="p.id" border style="margin-right:0">
          <span style="font-weight:600">{{ p.title }}</span>
          <span style="color:#94a3b8;margin-left:6px;font-size:12px">{{ p.path }}</span>
        </el-checkbox>
      </el-checkbox-group>
      <el-empty v-else description="请先选择一个角色" :image-size="60" />
    </el-card>

    <!-- 菜单弹窗 -->
    <el-dialog v-model="menuDialog" :title="isMenuEdit ? '编辑菜单' : '新增菜单'" width="450px">
      <el-form :model="menuForm" label-width="80px" :rules="menuRules" ref="menuFormRef">
        <el-form-item label="菜单标识" prop="name">
          <el-input v-model="menuForm.name" placeholder="如：doctor" />
        </el-form-item>
        <el-form-item label="菜单名称" prop="title">
          <el-input v-model="menuForm.title" placeholder="如：医师管理" />
        </el-form-item>
        <el-form-item label="路由路径" prop="path">
          <el-input v-model="menuForm.path" placeholder="如：/doctor" />
        </el-form-item>
        <el-form-item label="父菜单ID">
          <el-input-number v-model="menuForm.pid" :min="0" style="width:100%" />
        </el-form-item>
        <el-form-item label="层级">
          <el-input-number v-model="menuForm.level" :min="1" style="width:100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="menuDialog = false">取消</el-button>
        <el-button type="primary" @click="saveMenu">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

// ===== 菜单管理 =====
const menuLoading = ref(false)
const menuData = ref([])
const menuPage = ref(1)
const menuSize = ref(20)
const menuTotal = ref(0)
const keyword = ref('')
const menuDialog = ref(false)
const isMenuEdit = ref(false)
const menuForm = ref({})
const menuFormRef = ref()

const menuRules = {
  name: [{ required: true, message: '请输入菜单标识', trigger: 'blur' }],
  title: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  path: [{ required: true, message: '请输入路由路径', trigger: 'blur' }]
}

const fetchMenus = async () => {
  menuLoading.value = true
  try {
    const res = await request.get('/premission/page', {
      params: { current: menuPage.value, size: menuSize.value, keyword: keyword.value || undefined }
    })
    menuData.value = res.data.records
    menuTotal.value = res.data.total
  } finally { menuLoading.value = false }
}

const handleAddMenu = () => { isMenuEdit.value = false; menuForm.value = { pid: 0, level: 1 }; menuDialog.value = true }
const handleEditMenu = (row) => { isMenuEdit.value = true; menuForm.value = { ...row }; menuDialog.value = true }

const saveMenu = async () => {
  const valid = await menuFormRef.value?.validate().catch(() => false)
  if (!valid) return
  if (isMenuEdit.value) await request.put('/premission', menuForm.value)
  else await request.post('/premission', menuForm.value)
  ElMessage.success(isMenuEdit.value ? '修改成功' : '新增成功')
  menuDialog.value = false
  fetchMenus()
  fetchAllMenus()
}

const handleDeleteMenu = async (id) => {
  await ElMessageBox.confirm('确认删除该菜单？', '提示', { type: 'warning' })
  await request.delete(`/premission/${id}`)
  ElMessage.success('删除成功')
  fetchMenus()
  fetchAllMenus()
}

// ===== 角色权限分配 =====
const selectedRole = ref('')
const allMenus = ref([])
const checkedPermIds = ref([])
const saving = ref(false)

const fetchAllMenus = async () => {
  try {
    const res = await request.get('/premission/all')
    allMenus.value = res.data || []
  } catch (e) {}
}

const loadRolePerms = async () => {
  if (!selectedRole.value) return
  try {
    const res = await request.get(`/rolePermission/role/${selectedRole.value}`)
    checkedPermIds.value = res.data || []
  } catch (e) { checkedPermIds.value = [] }
}

const saveRolePerms = async () => {
  if (!selectedRole.value) { ElMessage.warning('请先选择角色'); return }
  saving.value = true
  try {
    await request.post('/rolePermission/save', {
      roleName: selectedRole.value,
      perIds: checkedPermIds.value
    })
    ElMessage.success('权限保存成功')
  } catch (e) {} finally { saving.value = false }
}

onMounted(() => { fetchMenus(); fetchAllMenus() })
</script>

<style scoped>
.page-container { padding: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-right { display: flex; gap: 10px; align-items: center; }
</style>
