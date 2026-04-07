<template>
  <div style="height: 100%; display: flex; flex-direction: column; box-sizing: border-box;">
    <!-- Toolbar -->
    <div style="margin-bottom: 16px; display: flex; justify-content: space-between; align-items: center;">
      <div style="display: flex; gap: 10px; align-items: center;">
        <el-input v-model="query.projName" placeholder="项目名称" clearable style="width: 200px" />
        <el-button type="primary" @click="loadData">筛选</el-button>
      </div>
    </div>

    <!-- Table -->
    <el-table :data="paginatedData" border style="width: 100%; flex: 1; overflow: auto;" v-loading="loading">
      <el-table-column prop="projName" label="项目名称" min-width="150" />
      <el-table-column prop="companyName" label="公司名称" min-width="150" />
      <el-table-column prop="publicityStart" label="公示开始" width="120" />
      <el-table-column prop="publicityEnd" label="公示结束" width="120" />
      <el-table-column prop="publicityStatusName" label="状态" width="100">
        <template #default="{ row }">
          <el-tag>{{ row.publicityStatusName }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleDetail(row)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- Pagination -->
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
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { projPublicityApi } from '@/api/proj/apply'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const query = ref({ projName: '' })
const tableData = ref([])
const currentPage = ref(1)
const pageSize = ref(10)

const paginatedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return tableData.value.slice(start, end)
})

const loadData = async () => {
  loading.value = true
  try {
    const params = {}
    if (query.value.projName) params.projName = query.value.projName
    const res = await projPublicityApi.list(params)
    tableData.value = res.data || []
  } catch (e) {
    ElMessage.error(e.message || '加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleDetail = (row) => {
  // TODO: implement detail view
}

onMounted(loadData)
</script>
