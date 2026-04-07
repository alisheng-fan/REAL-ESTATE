<template>
  <div style="height: 100%; display: flex; flex-direction: column; box-sizing: border-box;">
    <!-- Toolbar -->
    <div style="margin-bottom: 16px; display: flex; justify-content: space-between; align-items: center;">
      <div style="display: flex; gap: 10px; align-items: center;">
        <el-select v-model="query.projType" placeholder="方案类型" clearable style="width: 200px">
          <el-option label="居住项目建设方案申报" value="DECLARE" />
          <el-option label="居住项目建设方案备案" value="RECORD" />
          <el-option label="居住项目建设方案公示" value="PUBLICITY" />
        </el-select>
        <el-input v-model="query.projName" placeholder="项目名称" clearable style="width: 200px" />
        <el-button type="primary" @click="loadData">筛选</el-button>
      </div>
      <el-button type="primary" @click="handleAdd">新建</el-button>
    </div>

    <!-- Table -->
    <el-table :data="paginatedData" border style="width: 100%; flex: 1; overflow: auto;" v-loading="loading">
      <el-table-column prop="applyNo" label="申请编号" width="180" />
      <el-table-column prop="projTypeName" label="方案类型" width="180" />
      <el-table-column prop="projName" label="项目名称" min-width="150" />
      <el-table-column prop="companyName" label="公司名称" min-width="150" />
      <el-table-column prop="projAddress" label="项目地址" min-width="200" />
      <el-table-column prop="statusName" label="状态" width="100">
        <template #default="{ row }">
          <el-tag>{{ row.statusName }}</el-tag>
        </template>
      </el-table-column>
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

    <!-- Add/Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="140px">
        <el-form-item label="方案类型" prop="projType">
          <el-select v-model="form.projType" placeholder="请选择方案类型" style="width: 100%">
            <el-option label="居住项目建设方案申报" value="DECLARE" />
            <el-option label="居住项目建设方案备案" value="RECORD" />
            <el-option label="居住项目建设方案公示" value="PUBLICITY" />
          </el-select>
        </el-form-item>
        <el-form-item label="项目名称" prop="projName">
          <el-input v-model="form.projName" placeholder="请输入项目名称" />
        </el-form-item>
        <el-form-item label="项目地址" prop="projAddress">
          <el-input v-model="form.projAddress" placeholder="请输入项目地址" />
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
import { useRouter } from 'vue-router'
import { projApplyApi } from '@/api/proj/apply'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

const loading = ref(false)
const query = ref({ projType: '', projName: '' })
const tableData = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)
const dialogTitle = ref('新建建设方案申请')
const submitLoading = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  projType: '',
  projName: '',
  projAddress: '',
  companyName: '',
  socialCreditCode: '',
  legalPerson: '',
  contactPhone: ''
})

const rules = {
  projType: [{ required: true, message: '请选择方案类型', trigger: 'change' }],
  projName: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  companyName: [{ required: true, message: '请输入公司名称', trigger: 'blur' }]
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
    if (query.value.projType) params.projType = query.value.projType
    if (query.value.projName) params.projName = query.value.projName
    const res = await projApplyApi.list(params)
    tableData.value = res.data || []
  } catch (e) {
    ElMessage.error(e.message || '加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  const token = localStorage.getItem('token')
  const newWindow = window.open('', '_blank')
  newWindow.localStorage.setItem('token', token || '')
  newWindow.location.href = 'http://localhost:3000/proj-apply-detail'
}

const handleEdit = (row) => {
  Object.assign(form, {
    id: row.id,
    projType: row.projType,
    projName: row.projName,
    projAddress: row.projAddress || '',
    companyName: row.companyName,
    socialCreditCode: row.socialCreditCode || '',
    legalPerson: row.legalPerson || '',
    contactPhone: row.contactPhone || ''
  })
  dialogTitle.value = '编辑建设方案申请'
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    const valid = await formRef.value.validate().catch(() => false)
    if (!valid) return

    submitLoading.value = true
    if (form.id) {
      await projApplyApi.update(form.id, form)
      ElMessage.success('更新成功')
    } else {
      await projApplyApi.submit(form)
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
    await projApplyApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    ElMessage.error(e.message || '删除失败')
  }
}

onMounted(loadData)
</script>
