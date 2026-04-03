<template>
  <div>
    <div style="margin-bottom: 16px">
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </div>
    <el-table :data="tableData" row-key="id" default-expand-all border>
      <el-table-column prop="name" label="菜单名称" />
      <el-table-column prop="type" label="类型" width="80">
        <template #default="{ row }">
          <el-tag v-if="row.type === 1">目录</el-tag>
          <el-tag v-else-if="row.type === 2" type="success">菜单</el-tag>
          <el-tag v-else type="warning">按钮</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="path" label="路由" />
      <el-table-column prop="component" label="组件" />
      <el-table-column prop="perms" label="权限标识" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { menuApi } from '@/api/system/menu'
import { ElMessage, ElMessageBox } from 'element-plus'

const tableData = ref([])

const loadData = async () => {
  const res = await menuApi.list()
  tableData.value = res.data
}

const handleAdd = () => {}
const handleEdit = (row) => {}
const handleDelete = async (row) => {
  await ElMessageBox.confirm('确认删除?')
  await menuApi.delete(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>