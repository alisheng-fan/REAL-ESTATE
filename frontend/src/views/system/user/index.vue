<template>
  <div style="display: flex; gap: 16px; height: 100%; box-sizing: border-box;">
    <!-- Left: Organization Tree -->
    <div style="width: 320px; min-width: 280px; border: 1px solid #e4e7ed; border-radius: 4px; padding: 12px; overflow: auto; flex-shrink: 0;">
      <div style="margin-bottom: 12px; display: flex; justify-content: space-between; align-items: center;">
        <span style="font-size: 16px; font-weight: bold;">组织列表</span>
        <span style="font-size: 12px; color: #909399;">选择组织查看用户</span>
      </div>

      <!-- Tree with root wrapper -->
      <el-tree
        v-if="orgTree.length"
        :data="orgTreeWrapper"
        :props="{ label: 'name', children: 'children' }"
        node-key="id"
        highlight-current
        :expand-on-click-node="false"
        :default-expand-all="false"
        @node-click="handleNodeClick"
      >
        <template #default="{ node, data }">
          <span style="display: flex; justify-content: space-between; align-items: center; width: 100%; padding-right: 8px;">
            <span>{{ data.name }}</span>
          </span>
        </template>
      </el-tree>

      <div v-else style="color: #909399; text-align: center; padding: 20px;">
        <p>暂无组织数据</p>
      </div>
    </div>

    <!-- Right: User Table -->
    <div style="flex: 1; border: 1px solid #e4e7ed; border-radius: 4px; padding: 20px; overflow: hidden; display: flex; flex-direction: column; min-width: 0;">
      <div style="margin-bottom: 16px; display: flex; justify-content: space-between; align-items: center;">
        <span style="font-size: 16px; font-weight: bold;">{{ tableTitle }}</span>
        <div style="display: flex; gap: 10px;">
          <el-button type="primary" @click="handleAdd">新增用户</el-button>
          <el-button type="warning" @click="handleBatchAssignRoles" :disabled="selectedUsers.length === 0">批量分配角色</el-button>
        </div>
      </div>

      <el-table
        ref="tableRef"
        :data="paginatedData"
        border
        style="width: 100%; flex: 1; overflow: auto;"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="deptName" label="所属组织" width="150" />
        <el-table-column prop="email" label="邮箱" min-width="150" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="warning" @click="handleAssignRoles(row)">分配角色</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top: 16px; display: flex; justify-content: flex-end;">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="tableData.length"
          layout="total, sizes, prev, pager, next, jumper"
          background
        />
      </div>
    </div>

    <!-- Add/Edit User Dialog -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="所属组织" prop="deptId">
          <el-select v-model="form.deptId" placeholder="请选择所属组织" style="width: 100%">
            <el-option label="顶级组织" :value="0" />
            <el-option v-for="org in flatOrgList" :key="org.id" :label="org.displayName" :value="org.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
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

    <!-- Assign Roles Dialog -->
    <el-dialog v-model="roleDialogVisible" :title="roleDialogTitle" width="500px" destroy-on-close>
      <el-form label-width="80px">
        <el-form-item label="用户">
          <span>{{ selectedUserForRole ? selectedUserForRole.username : selectedUsers.map(u => u.username).join(', ') }}</span>
        </el-form-item>
        <el-form-item label="角色">
          <el-checkbox-group v-model="selectedRoleIds">
            <el-checkbox v-for="role in allRoles" :key="role.id" :value="role.id" :label="role.id">
              {{ role.name }}
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitRoles" :loading="roleSubmitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { userApi } from '@/api/system/user'
import { roleApi } from '@/api/system/role'
import { deptApi } from '@/api/system/dept'
import { ElMessage, ElMessageBox } from 'element-plus'

const tableRef = ref(null)
const orgTree = ref([])
const tableData = ref([])
const formRef = ref(null)
const submitLoading = ref(false)
const selectedNode = ref({ isRoot: true })
const dialogVisible = ref(false)
const dialogTitle = ref('新增用户')
const editingId = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)

// Role assignment
const roleDialogVisible = ref(false)
const roleDialogTitle = ref('分配角色')
const roleSubmitLoading = ref(false)
const selectedUserForRole = ref(null)
const selectedUsers = ref([])
const selectedRoleIds = ref([])
const allRoles = ref([])

const form = ref({
  deptId: 0,
  username: '',
  nickname: '',
  email: '',
  phone: '',
  status: 1
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }]
}

const ORG_TYPES = ['本组织', '房地产业务第三方公司', '房地产业务管理机构']

// Get unique orgTypes from data
const ORG_TYPES_COMPUTED = computed(() => {
  const types = new Set()
  const collectTypes = (nodes) => {
    for (const node of nodes) {
      if (node.orgType) {
        types.add(node.orgType)
      }
      if (node.children && node.children.length) {
        collectTypes(node.children)
      }
    }
  }
  collectTypes(orgTree.value)
  return Array.from(types)
})

// Flatten tree for parent dropdown
const flatOrgList = computed(() => {
  const result = []
  const flatten = (nodes, prefix = '') => {
    for (const node of nodes) {
      if (!node.isTypeNode && !node.isRoot) {
        result.push({ id: node.id, displayName: prefix + node.name })
      }
      if (node.children && node.children.length) {
        flatten(node.children, prefix + node.name + ' / ')
      }
    }
  }
  flatten(orgTreeWrapper.value)
  return result
})

// Build tree grouped by orgType with root wrapper
const orgTreeWrapper = computed(() => {
  const root = {
    id: 'root-org-structure',
    name: '组织结构',
    isRoot: true,
    children: []
  }

  for (const type of ORG_TYPES_COMPUTED.value) {
    const typeNode = {
      id: `type-${type}`,
      name: type,
      isTypeNode: true,
      children: []
    }

    const filterByType = (nodes) => {
      const result = []
      for (const node of nodes) {
        let filteredChildren = []
        if (node.children && node.children.length) {
          filteredChildren = filterByType(node.children)
        }
        if (node.orgType === type) {
          result.push({ ...node, isTypeNode: false, children: filteredChildren })
        }
      }
      return result
    }

    typeNode.children = filterByType(orgTree.value)
    root.children.push(typeNode)
  }

  return [root]
})

// Paginated data
const paginatedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return tableData.value.slice(start, end)
})

const tableTitle = computed(() => {
  if (!selectedNode.value || selectedNode.value.isRoot || selectedNode.value.isTypeNode) {
    return '所有用户'
  }
  return `${selectedNode.value.name} 的用户`
})

// Load org tree
const loadOrgs = async () => {
  try {
    const res = await deptApi.list()
    orgTree.value = res.data || []
  } catch (e) {
    ElMessage.error(e.message || '加载组织列表失败')
  }
}

// Load users
const loadUsers = async () => {
  try {
    const params = {}
    if (selectedNode.value && !selectedNode.value.isRoot && !selectedNode.value.isTypeNode) {
      params.deptId = selectedNode.value.id
    }
    const res = await userApi.list(params)
    tableData.value = res.data || []
  } catch (e) {
    ElMessage.error(e.message || '加载用户列表失败')
  }
}

// Load roles
const loadRoles = async () => {
  try {
    const res = await roleApi.list()
    allRoles.value = res.data || []
  } catch (e) {
    ElMessage.error('加载角色列表失败')
  }
}

const handleNodeClick = (data) => {
  selectedNode.value = data
  currentPage.value = 1
  loadUsers()
}

const handleSelectionChange = (selection) => {
  selectedUsers.value = selection
}

const handleAdd = () => {
  editingId.value = null
  dialogTitle.value = '新增用户'
  form.value = {
    deptId: selectedNode.value && !selectedNode.value.isRoot && !selectedNode.value.isTypeNode ? selectedNode.value.id : 0,
    username: '',
    nickname: '',
    email: '',
    phone: '',
    status: 1
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  editingId.value = row.id
  dialogTitle.value = '编辑用户'
  form.value = {
    deptId: row.deptId || 0,
    username: row.username,
    nickname: row.nickname || '',
    email: row.email || '',
    phone: row.phone || '',
    status: row.status
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  try {
    const valid = await formRef.value.validate().catch(() => false)
    if (!valid) return
    submitLoading.value = true
    if (editingId.value) {
      await userApi.update(editingId.value, form.value)
      ElMessage.success('更新成功')
    } else {
      await userApi.add(form.value)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadUsers()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确认删除该用户?')
  try {
    await userApi.delete(row.id)
    ElMessage.success('删除成功')
    loadUsers()
  } catch (e) {
    ElMessage.error(e.message || '删除失败')
  }
}

// Assign roles to single user
const handleAssignRoles = async (row) => {
  selectedUserForRole.value = row
  selectedUsers.value = []
  roleDialogTitle.value = `分配角色 - ${row.username}`
  try {
    const res = await userApi.getById(row.id)
    selectedRoleIds.value = res.data.roleIds || []
  } catch (e) {
    selectedRoleIds.value = []
  }
  roleDialogVisible.value = true
}

// Batch assign roles
const handleBatchAssignRoles = () => {
  selectedUserForRole.value = null
  roleDialogTitle.value = '批量分配角色'
  selectedRoleIds.value = []
  roleDialogVisible.value = true
}

const handleSubmitRoles = async () => {
  try {
    roleSubmitLoading.value = true
    if (selectedUserForRole.value) {
      // Single user
      await userApi.assignRoles(selectedUserForRole.value.id, selectedRoleIds.value)
      ElMessage.success('分配成功')
    } else {
      // Batch assign to multiple users
      for (const user of selectedUsers.value) {
        await userApi.assignRoles(user.id, selectedRoleIds.value)
      }
      ElMessage.success('批量分配成功')
    }
    roleDialogVisible.value = false
  } catch (e) {
    ElMessage.error(e.message || '分配失败')
  } finally {
    roleSubmitLoading.value = false
  }
}

onMounted(() => {
  loadOrgs()
  loadUsers()
  loadRoles()
})
</script>

<style scoped>
:deep(.el-tree-node__content) {
  height: 36px;
}
</style>
