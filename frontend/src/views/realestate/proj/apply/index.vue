<template>
  <div>
    <div style="margin-bottom: 16px">
      <el-select v-model="query.projType" placeholder="方案类型" clearable style="width: 200px; margin-right: 8px">
        <el-option label="居住项目建设方案申报" value="DECLARE" />
        <el-option label="居住项目建设方案备案" value="RECORD" />
        <el-option label="居住项目建设方案公示" value="PUBLICITY" />
      </el-select>
      <el-input v-model="query.projName" placeholder="项目名称" style="width: 200px; margin-right: 8px" />
      <el-button @click="loadData" type="primary">查询</el-button>
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </div>
    <el-table :data="tableData" border>
      <el-table-column prop="applyNo" label="申请编号" width="180" />
      <el-table-column prop="projTypeName" label="方案类型" />
      <el-table-column prop="projName" label="项目名称" />
      <el-table-column prop="companyName" label="公司名称" />
      <el-table-column prop="statusName" label="状态" width="100">
        <template #default="{ row }">
          <el-tag>{{ row.statusName }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleDetail(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { projApplyApi } from '@/api/proj/apply'

const router = useRouter()
const query = ref({ projType: '', projName: '' })
const tableData = ref([])

const loadData = async () => {
  const res = await projApplyApi.list(query.value)
  tableData.value = res.data
}

const handleAdd = () => {}
const handleDetail = (row) => {}

onMounted(loadData)
</script>