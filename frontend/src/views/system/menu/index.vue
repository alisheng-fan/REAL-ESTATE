<template>
  <div style="height: 100%; display: flex; flex-direction: column; box-sizing: border-box;">
    <!-- Toolbar -->
    <div style="margin-bottom: 16px; display: flex; justify-content: space-between;">
      <div style="display: flex; gap: 10px; align-items: center;">
        <span style="font-size: 18px; font-weight: bold;">菜单管理</span>
      </div>
      <el-button type="primary" @click="handleAdd(null)">新增</el-button>
    </div>

    <!-- Tree Table -->
    <el-table :data="menuTree" row-key="id" border default-expand-all :tree-props="{ children: 'children', hasChildren: 'hasChildren' }" style="width: 100%; flex: 1;">
      <el-table-column prop="id" label="菜单ID" width="90" />
      <el-table-column prop="parentName" label="上级菜单" width="120">
        <template #default="{ row }">
          {{ row.parentId === 0 || !row.parentId ? '顶级菜单' : getParentName(row.parentId) }}
        </template>
      </el-table-column>
      <el-table-column prop="name" label="菜单名称" width="130" />
      <el-table-column prop="type" label="菜单类型" width="100">
        <template #default="{ row }">
          <el-tag v-if="row.type === 1" type="warning">目录</el-tag>
          <el-tag v-else-if="row.type === 2" type="success">菜单</el-tag>
          <el-tag v-else type="info">按钮</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="icon" label="图标" width="80">
        <template #default="{ row }">
          <span v-if="row.icon">{{ row.icon }}</span>
          <span v-else style="color: #999">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="path" label="路由路径" min-width="120" />
      <el-table-column prop="component" label="组件路径" min-width="150" />
      <el-table-column prop="perms" label="权限标识" min-width="120" />
      <el-table-column prop="sort" label="排序" width="70" />
      <el-table-column prop="status" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
            {{ row.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="160" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleAdd(row)">新增</el-button>
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- Add/Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="上级菜单" prop="parentId">
          <el-select v-model="form.parentId" placeholder="请选择上级菜单" clearable style="width: 100%">
            <el-option label="顶级菜单" :value="0" />
            <el-option v-for="menu in flatMenuList" :key="menu.id" :label="menu.displayName" :value="menu.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="菜单类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio :value="1">目录</el-radio>
            <el-radio :value="2">菜单</el-radio>
            <el-radio :value="3">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="菜单名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="请输入图标" />
        </el-form-item>
        <el-form-item label="路由路径">
          <el-input v-model="form.path" placeholder="请输入路由路径" />
        </el-form-item>
        <el-form-item label="组件路径">
          <el-input v-model="form.component" placeholder="请输入组件路径" />
        </el-form-item>
        <el-form-item label="权限标识">
          <el-input v-model="form.perms" placeholder="请输入权限标识" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { menuApi } from '@/api/system/menu'
import { ElMessage, ElMessageBox } from 'element-plus'

const menuTree = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增菜单')
const submitLoading = ref(false)
const formRef = ref(null)
const editingId = ref(null)

const form = ref({
  parentId: 0,
  type: 1,
  name: '',
  icon: '',
  path: '',
  component: '',
  perms: '',
  sort: 0,
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择菜单类型', trigger: 'change' }]
}

// Flatten menu tree for dropdown
const flatMenuList = computed(() => {
  const result = []
  const flatten = (menus, prefix = '') => {
    for (const menu of menus) {
      result.push({ ...menu, displayName: prefix + menu.name })
      if (menu.children && menu.children.length) {
        flatten(menu.children, prefix + menu.name + ' / ')
      }
    }
  }
  flatten(menuTree.value)
  return result
})

const getParentName = (parentId) => {
  const menu = flatMenuList.value.find(m => m.id === parentId)
  return menu ? menu.displayName : '顶级菜单'
}

const loadMenus = async () => {
  try {
    const res = await menuApi.list()
    menuTree.value = res.data || []
  } catch (e) {
    ElMessage.error(e.message || '加载菜单失败')
  }
}

const handleAdd = (parent) => {
  editingId.value = null
  form.value = {
    parentId: parent ? parent.id : 0,
    type: 1,
    name: '',
    icon: '',
    path: '',
    component: '',
    perms: '',
    sort: 0,
    status: 1
  }
  dialogTitle.value = '新增菜单'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  editingId.value = row.id
  form.value = {
    parentId: row.parentId || 0,
    type: row.type,
    name: row.name,
    icon: row.icon || '',
    path: row.path || '',
    component: row.component || '',
    perms: row.perms || '',
    sort: row.sort || 0,
    status: row.status
  }
  dialogTitle.value = '编辑菜单'
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  try {
    const valid = await formRef.value.validate().catch(() => false)
    if (!valid) return
    submitLoading.value = true
    const data = { ...form.value }
    if (editingId.value) {
      await menuApi.update(editingId.value, data)
      ElMessage.success('更新成功')
    } else {
      await menuApi.add(data)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadMenus()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确认删除该菜单及其子菜单?')
  try {
    await menuApi.delete(row.id)
    ElMessage.success('删除成功')
    loadMenus()
  } catch (e) {
    ElMessage.error(e.message || '删除失败')
  }
}

onMounted(loadMenus)
</script>

<style scoped>
.el-table {
  font-size: 13px;
  overflow: auto;
}
</style>
