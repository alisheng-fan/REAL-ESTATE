<template>
  <div style="height: 100%; display: flex; flex-direction: column; box-sizing: border-box;">
    <!-- Toolbar -->
    <div style="margin-bottom: 16px; display: flex; justify-content: space-between; align-items: center;">
      <div style="display: flex; gap: 10px; align-items: center;">
        <el-select v-model="query.certType" placeholder="资质类型" clearable style="width: 200px">
          <el-option label="一级资质核定初审" value="ONE_LEVEL_AUDIT" />
          <el-option label="一级资质核定初审（延续）" value="ONE_LEVEL_RENEW" />
          <el-option label="二级资质核定初审" value="SECOND_LEVEL_AUDIT" />
          <el-option label="二级资质变更" value="SECOND_LEVEL_CHANGE" />
          <el-option label="告知承诺核定" value="COMMENT_AUDIT" />
        </el-select>
        <el-input v-model="query.companyName" placeholder="公司名称" clearable style="width: 200px" />
        <el-button type="primary" @click="loadData">筛选</el-button>
      </div>
      <el-button type="primary" @click="handleAdd">新建</el-button>
    </div>

    <!-- Table -->
    <el-table :data="paginatedData" border style="width: 100%; flex: 1; overflow: auto;" v-loading="loading">
      <el-table-column prop="applyNo" label="申请编号" width="180" />
      <el-table-column prop="certTypeName" label="资质类型" min-width="150" />
      <el-table-column prop="companyName" label="公司名称" min-width="150" />
      <el-table-column prop="legalPerson" label="法定代表人" width="120" />
      <el-table-column prop="statusName" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ row.statusName }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="applyTime" label="申请时间" width="160" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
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

    <!-- Dialog -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="140px">
        <el-form-item label="资质类型" prop="certType">
          <el-select v-model="form.certType" placeholder="请选择资质类型" style="width: 100%">
            <el-option label="一级资质核定初审" value="ONE_LEVEL_AUDIT" />
            <el-option label="一级资质核定初审（延续）" value="ONE_LEVEL_RENEW" />
            <el-option label="二级资质核定初审" value="SECOND_LEVEL_AUDIT" />
            <el-option label="二级资质变更" value="SECOND_LEVEL_CHANGE" />
            <el-option label="告知承诺核定" value="COMMENT_AUDIT" />
          </el-select>
        </el-form-item>
        <el-form-item label="公司名称" prop="companyName">
          <el-input v-model="form.companyName" placeholder="请输入公司名称" />
        </el-form-item>
        <el-form-item label="统一社会信用代码" prop="socialCreditCode">
          <el-input v-model="form.socialCreditCode" placeholder="请输入统一社会信用代码" />
        </el-form-item>
        <el-form-item label="法定代表人" prop="legalPerson">
          <el-input v-model="form.legalPerson" placeholder="请输入法定代表人" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="联系邮箱" prop="contactEmail">
          <el-input v-model="form.contactEmail" placeholder="请输入联系邮箱" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { certApplyApi } from '@/api/cert/apply'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const query = ref({ certType: '', companyName: '' })
const tableData = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)
const dialogTitle = ref('新建资质申请')
const submitLoading = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  certType: '',
  companyName: '',
  socialCreditCode: '',
  legalPerson: '',
  contactPhone: '',
  contactEmail: ''
})

const rules = {
  certType: [{ required: true, message: '请选择资质类型', trigger: 'change' }],
  companyName: [{ required: true, message: '请输入公司名称', trigger: 'blur' }]
}

const certTypeMap = {
  'ONE_LEVEL_AUDIT': '一级资质核定初审',
  'ONE_LEVEL_RENEW': '一级资质核定初审（延续）',
  'SECOND_LEVEL_AUDIT': '二级资质核定初审',
  'SECOND_LEVEL_CHANGE': '二级资质变更',
  'COMMENT_AUDIT': '告知承诺核定'
}

const statusMap = {
  'APPLYING': { name: '申请中', type: 'primary' },
  'SUPPLYING': { name: '待补正', type: 'warning' },
  'COMPLETED': { name: '已完成', type: 'success' },
  'REJECTED': { name: '已驳回', type: 'danger' }
}

const paginatedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return tableData.value.slice(start, end)
})

const loadData = async () => {
  loading.value = true
  try {
    const params = {}
    if (query.value.certType) params.certType = query.value.certType
    if (query.value.companyName) params.companyName = query.value.companyName
    const res = await certApplyApi.list(params)
    tableData.value = (res.data || []).map(item => ({
      ...item,
      certTypeName: certTypeMap[item.certType] || item.certType,
      statusName: statusMap[item.status]?.name || item.status
    }))
  } catch (e) {
    ElMessage.error(e.message || '加载数据失败')
  } finally {
    loading.value = false
  }
}

const getStatusType = (status) => {
  return statusMap[status]?.type || ''
}

const handleAdd = () => {
  const token = localStorage.getItem('token')
  const newWindow = window.open('', '_blank')
  newWindow.localStorage.setItem('token', token || '')
  newWindow.location.href = 'http://localhost:3000/cert-apply-detail'
}

const handleEdit = (row) => {
  certApplyApi.getById(row.id).then(res => {
    if (res.code === 200) {
      Object.assign(form, res.data)
      dialogTitle.value = '编辑资质申请'
      dialogVisible.value = true
    }
  })
}

const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    const valid = await formRef.value.validate().catch(() => false)
    if (!valid) return

    submitLoading.value = true
    if (form.id) {
      await certApplyApi.update(form.id, form)
      ElMessage.success('更新成功')
    } else {
      await certApplyApi.submit(form)
      ElMessage.success('提交成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确认删除该申请?')
  try {
    await certApplyApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    ElMessage.error(e.message || '删除失败')
  }
}

onMounted(loadData)
</script>
