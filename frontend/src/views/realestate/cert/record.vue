<template>
  <div style="height: 100%; display: flex; flex-direction: column; box-sizing: border-box;">
    <!-- Toolbar -->
    <div style="margin-bottom: 16px; display: flex; justify-content: space-between; align-items: center;">
      <div style="display: flex; gap: 10px; align-items: center;">
        <el-input v-model="query.applyNo" placeholder="申请编号" clearable style="width: 200px" />
        <el-button type="primary" @click="loadData">筛选</el-button>
      </div>
    </div>

    <!-- Table -->
    <el-table :data="paginatedData" border style="width: 100%; flex: 1; overflow: auto;" v-loading="loading">
      <el-table-column prop="applyId" label="申请ID" width="100" />
      <el-table-column prop="applyNo" label="申请编号" width="180" />
      <el-table-column prop="actionName" label="操作类型" width="120" />
      <el-table-column prop="operatorId" label="操作人ID" width="100" />
      <el-table-column prop="operateTime" label="操作时间" width="180" />
      <el-table-column prop="remark" label="备注" min-width="200" />
    </el-table>

    <!-- Pagination -->
    <div style="margin-top: 16px; display: flex; justify-content: flex-end;">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="records.length"
        layout="total, sizes, prev, pager, next, jumper"
        background
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { certApplyApi } from '@/api/cert/apply'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const query = ref({ applyNo: '' })
const records = ref([])
const currentPage = ref(1)
const pageSize = ref(10)

const paginatedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return records.value.slice(start, end)
})

const loadData = async () => {
  loading.value = true
  try {
    if (query.value.applyNo) {
      const res = await certApplyApi.getRecordsByApplyNo(query.value.applyNo)
      records.value = res.data || []
    } else {
      const res = await certApplyApi.getAllRecords()
      records.value = res.data || []
    }
  } catch (e) {
    ElMessage.error(e.message || '加载数据失败')
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>
