<template>
  <div style="display: flex; gap: 16px; height: 100%; box-sizing: border-box;">
    <!-- Left: Organization Tree -->
    <div style="width: 320px; min-width: 280px; border: 1px solid #e4e7ed; border-radius: 4px; padding: 12px; overflow: auto; flex-shrink: 0;">
      <div style="margin-bottom: 12px; display: flex; justify-content: space-between; align-items: center;">
        <span style="font-size: 16px; font-weight: bold;">组织列表</span>
        <el-button type="primary" size="small" @click="handleAddRoot">新增</el-button>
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
            <span v-if="data.isRoot" style="display: flex; gap: 4px;">
              <el-button link type="primary" size="small" @click.stop="handleAddByType">新增</el-button>
            </span>
            <span v-else-if="!data.isTypeNode" style="display: flex; gap: 4px;">
              <el-button link type="primary" size="small" @click.stop="handleAddChild(data)">新增</el-button>
              <el-button link type="danger" size="small" @click.stop="handleDelete(data)">删除</el-button>
            </span>
          </span>
        </template>
      </el-tree>

      <!-- Fallback if no data -->
      <div v-else style="color: #909399; text-align: center; padding: 20px;">
        <p>暂无组织数据</p>
      </div>
    </div>

    <!-- Right: Table with Pagination -->
    <div style="flex: 1; border: 1px solid #e4e7ed; border-radius: 4px; padding: 20px; overflow: hidden; display: flex; flex-direction: column; min-width: 0;">
      <div v-if="displayList.length || selectedNode" style="flex: 1; display: flex; flex-direction: column; overflow: hidden;">
        <div style="margin-bottom: 16px; display: flex; justify-content: space-between; align-items: center;">
          <span style="font-size: 16px; font-weight: bold;">{{ tableTitle }}</span>
          <el-button type="primary" size="small" @click="handleAddChild(selectedNode)">新增子组织</el-button>
        </div>
        <el-table :data="paginatedData" border style="width: 100%; flex: 1; overflow: auto;">
          <el-table-column prop="name" label="组织名称" width="150" />
          <el-table-column prop="district" label="所属区县" width="120" />
          <el-table-column prop="leader" label="联系人" width="100" />
          <el-table-column prop="phone" label="联系电话" width="130" />
          <el-table-column prop="address" label="办公地点" min-width="150" />
          <el-table-column prop="orgType" label="组织类型" width="180" />
          <el-table-column prop="status" label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                {{ row.status === 1 ? '有效' : '无效' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div style="margin-top: 16px; display: flex; justify-content: flex-end;">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="displayList.length"
            layout="total, sizes, prev, pager, next, jumper"
            background
          />
        </div>
      </div>

      <!-- Empty state -->
      <div v-else style="color: #909399; text-align: center; margin-top: 100px;">
        <p>{{ selectedNode ? '该组织下暂无子组织' : '请从左侧选择一个组织' }}</p>
      </div>
    </div>

    <!-- Add/Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="上级组织" prop="parentId">
          <el-select v-model="form.parentId" placeholder="请选择上级组织" clearable style="width: 100%">
            <el-option label="顶级组织" :value="0" />
            <el-option v-for="org in flatOrgList" :key="org.id" :label="org.displayName" :value="org.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属区县" prop="district">
          <el-input v-model="form.district" placeholder="请输入所属区县" />
        </el-form-item>
        <el-form-item label="组织名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入组织名称" />
        </el-form-item>
        <el-form-item label="联系人" prop="leader">
          <el-input v-model="form.leader" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="办公地点" prop="address">
          <el-input v-model="form.address" placeholder="请输入办公地点" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="科室代码" prop="departmentCode">
          <el-input v-model="form.departmentCode" placeholder="请输入科室代码" />
        </el-form-item>
        <el-form-item label="组织类型" prop="orgType">
          <el-select v-model="form.orgType" placeholder="请选择组织类型" style="width: 100%">
            <el-option v-for="type in ORG_TYPES" :key="type" :label="type" :value="type" />
          </el-select>
        </el-form-item>
        <el-form-item label="是否有效" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">有效</el-radio>
            <el-radio :value="0">无效</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remarks">
          <el-input v-model="form.remarks" type="textarea" :rows="3" placeholder="请输入备注" />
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
import { ref, computed, onMounted, nextTick } from 'vue'
import { deptApi } from '@/api/system/dept'
import { ElMessage, ElMessageBox } from 'element-plus'

const treeRef = ref(null)
const orgTree = ref([])
const formRef = ref(null)
const submitLoading = ref(false)
const selectedNode = ref({ isRoot: true })
const dialogVisible = ref(false)
const dialogTitle = ref('新增组织')
const editingId = ref(null)
const defaultOrgType = ref('')
const currentPage = ref(1)
const pageSize = ref(10)

const form = ref({
  parentId: 0,
  district: '',
  name: '',
  leader: '',
  address: '',
  phone: '',
  departmentCode: '',
  orgType: '',
  status: 1,
  remarks: ''
})

const rules = {
  name: [{ required: true, message: '请输入组织名称', trigger: 'blur' }]
}

// Get unique orgTypes from data
const ORG_TYPES = computed(() => {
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

// Build tree grouped by orgType with root wrapper - preserve original tree structure
const orgTreeWrapper = computed(() => {
  const root = {
    id: 'root-org-structure',
    name: '组织结构',
    isRoot: true,
    children: []
  }

  for (const type of ORG_TYPES.value) {
    const typeNode = {
      id: `type-${type}`,
      name: type,
      isTypeNode: true,
      children: []
    }

    // Filter tree by orgType, preserving structure
    const filterByType = (nodes) => {
      const result = []
      for (const node of nodes) {
        // First, filter children recursively
        let filteredChildren = []
        if (node.children && node.children.length) {
          filteredChildren = filterByType(node.children)
        }
        // If this node matches the type, include it with its filtered children
        if (node.orgType === type) {
          result.push({ ...node, isTypeNode: false, children: filteredChildren })
        } else if (filteredChildren.length > 0) {
          // Node doesn't match but has matching descendants - shouldn't happen in our data model
          // This handles cases where a parent might not match but children do
        }
      }
      return result
    }

    typeNode.children = filterByType(orgTree.value)
    root.children.push(typeNode)
  }

  return [root]
})

// Get flat list of all orgs
const allOrgs = computed(() => {
  const result = []
  const flatten = (nodes) => {
    for (const node of nodes) {
      if (!node.isTypeNode && !node.isRoot) {
        result.push(node)
      }
      if (node.children && node.children.length) {
        flatten(node.children)
      }
    }
  }
  flatten(orgTreeWrapper.value)
  return result
})

// Find node by id in tree
const findNodeById = (nodes, id) => {
  for (const node of nodes) {
    if (node.id === id) return node
    if (node.children && node.children.length) {
      const found = findNodeById(node.children, id)
      if (found) return found
    }
  }
  return null
}

// Get children list for display
const displayList = computed(() => {
  // Default to showing all orgs
  if (!selectedNode.value || selectedNode.value.isRoot) {
    return allOrgs.value
  }

  // If selected type node, show all orgs of that type
  if (selectedNode.value.isTypeNode) {
    return selectedNode.value.children || []
  }

  // If selected node has children, show children
  if (selectedNode.value.children && selectedNode.value.children.length) {
    return selectedNode.value.children
  }

  // For leaf nodes, show as single item list
  return [selectedNode.value]
})

// Paginated data
const paginatedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return displayList.value.slice(start, end)
})

const tableTitle = computed(() => {
  if (!selectedNode.value || selectedNode.value.isRoot) {
    return '所有组织机构'
  }
  if (selectedNode.value.isTypeNode) {
    return `${selectedNode.value.name} - 组织列表`
  }
  if (selectedNode.value.children && selectedNode.value.children.length) {
    return `${selectedNode.value.name} - 子组织列表`
  }
  return selectedNode.value.name
})

const loadOrgs = async () => {
  try {
    const res = await deptApi.list()
    orgTree.value = res.data || []
  } catch (e) {
    ElMessage.error(e.message || '加载组织列表失败')
  }
}

const handleNodeClick = (data) => {
  selectedNode.value = data
  currentPage.value = 1
}

const handleAddRoot = () => {
  editingId.value = null
  dialogTitle.value = '新增组织'
  defaultOrgType.value = ''
  form.value = {
    parentId: 0,
    district: '',
    name: '',
    leader: '',
    address: '',
    phone: '',
    departmentCode: '',
    orgType: '',
    status: 1,
    remarks: ''
  }
  dialogVisible.value = true
}

const handleAddByType = () => {
  ElMessage.info('请先选择一个组织类型节点')
}

const handleAddChild = (parent) => {
  if (!parent || parent.isRoot || parent.isTypeNode) {
    ElMessage.warning('请先选择一个具体的组织节点')
    return
  }
  editingId.value = null
  dialogTitle.value = '新增子组织'
  form.value = {
    parentId: parent.id,
    district: '',
    name: '',
    leader: '',
    address: '',
    phone: '',
    departmentCode: '',
    orgType: parent.orgType || '',
    status: 1,
    remarks: ''
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  editingId.value = row.id
  dialogTitle.value = '编辑组织'
  form.value = {
    parentId: row.parentId || 0,
    district: row.district || '',
    name: row.name,
    leader: row.leader || '',
    address: row.address || '',
    phone: row.phone || '',
    departmentCode: row.departmentCode || '',
    orgType: row.orgType || '',
    status: row.status,
    remarks: row.remarks || ''
  }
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
      await deptApi.update(editingId.value, data)
      ElMessage.success('更新成功')
    } else {
      await deptApi.add(data)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    await loadOrgs()

    await nextTick()
    if (editingId.value) {
      const updated = findNodeById(orgTreeWrapper.value, editingId.value)
      if (updated) selectedNode.value = updated
    }
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确认删除该组织及其子组织?')
  try {
    await deptApi.delete(row.id)
    ElMessage.success('删除成功')
    if (selectedNode.value && selectedNode.value.id === row.id) {
      selectedNode.value = { isRoot: true }
    }
    loadOrgs()
  } catch (e) {
    ElMessage.error(e.message || '删除失败')
  }
}

onMounted(loadOrgs)
</script>

<style scoped>
:deep(.el-tree-node__content) {
  height: 36px;
}
</style>
