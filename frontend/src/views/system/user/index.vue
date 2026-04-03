<template>
  <div>
    <div style="margin-bottom: 16px">
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </div>
    <el-table :data="tableData" border>
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="nickname" label="昵称" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="status" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="240">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="warning" @click="handleResetPwd(row)">重置密码</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { userApi } from '@/api/system/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const tableData = ref([])

const loadData = async () => {
  const res = await userApi.list()
  tableData.value = res.data
}

const handleAdd = () => {}
const handleEdit = (row) => {}
const handleResetPwd = async (row) => {
  await ElMessageBox.confirm('确认重置密码为 123456?')
  await userApi.resetPwd(row.id)
  ElMessage.success('重置成功')
}
const handleDelete = async (row) => {
  await ElMessageBox.confirm('确认删除?')
  await userApi.delete(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>