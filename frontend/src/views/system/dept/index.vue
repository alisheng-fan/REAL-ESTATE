<template>
  <div>
    <div style="margin-bottom: 16px">
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </div>
    <el-table :data="tableData" row-key="id" default-expand-all border>
      <el-table-column prop="name" label="部门名称" />
      <el-table-column prop="leader" label="负责人" />
      <el-table-column prop="phone" label="联系电话" />
      <el-table-column prop="email" label="邮箱" />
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
import { deptApi } from '@/api/system/dept'
import { ElMessage, ElMessageBox } from 'element-plus'

const tableData = ref([])

const loadData = async () => {
  const res = await deptApi.list()
  tableData.value = res.data
}

const handleAdd = () => {}
const handleEdit = (row) => {}
const handleDelete = async (row) => {
  await ElMessageBox.confirm('确认删除?')
  await deptApi.delete(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>