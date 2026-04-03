<template>
  <div>
    <h3>建设方案公示</h3>
    <el-table :data="tableData" border>
      <el-table-column prop="projName" label="项目名称" />
      <el-table-column prop="companyName" label="公司名称" />
      <el-table-column prop="publicityStart" label="公示开始" />
      <el-table-column prop="publicityEnd" label="公示结束" />
      <el-table-column prop="publicityStatusName" label="状态">
        <template #default="{ row }">
          <el-tag>{{ row.publicityStatusName }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleDetail(row)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { projPublicityApi } from '@/api/proj/apply'

const tableData = ref([])

const loadData = async () => {
  const res = await projPublicityApi.list()
  tableData.value = res.data
}

const handleDetail = (row) => {}

onMounted(loadData)
</script>