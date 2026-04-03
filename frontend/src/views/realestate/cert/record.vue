<template>
  <div>
    <h3>资质申请记录查询</h3>
    <div style="margin-bottom: 16px">
      <el-input v-model="applyNo" placeholder="申请编号" style="width: 200px; margin-right: 8px" />
      <el-button @click="loadRecords" type="primary">查询</el-button>
    </div>
    <el-table :data="records" border>
      <el-table-column prop="applyId" label="申请ID" />
      <el-table-column prop="actionName" label="操作类型" />
      <el-table-column prop="operatorId" label="操作人ID" />
      <el-table-column prop="operateTime" label="操作时间" />
      <el-table-column prop="remark" label="备注" />
    </el-table>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const applyNo = ref('')
const records = ref([])

const loadRecords = async () => {}
</script>