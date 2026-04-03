<template>
  <div>
    <div style="margin-bottom: 16px">
      <el-select v-model="query.certType" placeholder="资质类型" clearable style="width: 200px; margin-right: 8px">
        <el-option label="一级资质核定初审" value="ONE_LEVEL_AUDIT" />
        <el-option label="一级资质核定初审（延续）" value="ONE_LEVEL_RENEW" />
        <el-option label="二级资质核定初审" value="SECOND_LEVEL_AUDIT" />
        <el-option label="二级资质变更" value="SECOND_LEVEL_CHANGE" />
        <el-option label="告知承诺核定" value="COMMITMENT_AUDIT" />
      </el-select>
      <el-input v-model="query.companyName" placeholder="公司名称" style="width: 200px; margin-right: 8px" />
      <el-button @click="loadData" type="primary">查询</el-button>
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </div>
    <el-table :data="tableData" border>
      <el-table-column prop="applyNo" label="申请编号" width="180" />
      <el-table-column prop="certTypeName" label="资质类型" />
      <el-table-column prop="companyName" label="公司名称" />
      <el-table-column prop="legalPerson" label="法定代表人" />
      <el-table-column prop="statusName" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ row.statusName }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="applyTime" label="申请时间" width="160" />
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleDetail(row)">详情</el-button>
          <el-button link type="warning" v-if="row.status === 'SUPPLYING'" @click="handleSupply(row)">补正</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { certApplyApi } from '@/api/cert/apply'

const router = useRouter()
const query = ref({ certType: '', companyName: '' })
const tableData = ref([])

const loadData = async () => {
  const res = await certApplyApi.list(query.value)
  tableData.value = res.data
}

const getStatusType = (status) => {
  const map = { APPLYING: 'primary', SUPPLYING: 'warning', COMPLETED: 'success', REJECTED: 'danger' }
  return map[status] || ''
}

const handleAdd = () => router.push('/realestate/cert/apply?action=add')
const handleDetail = (row) => router.push(`/realestate/cert/apply?action=detail&id=${row.id}`)
const handleSupply = (row) => router.push(`/realestate/cert/apply?action=supply&id=${row.id}`)

onMounted(loadData)
</script>