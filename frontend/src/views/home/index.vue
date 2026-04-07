<template>
  <div class="home-container">
    <div class="header">
      <h1>房地产管理系统</h1>
      <div class="user-info">
        <span>{{ username }}</span>
        <el-button type="danger" size="small" @click="handleLogout">退出</el-button>
      </div>
    </div>
    <div class="content">
      <el-row :gutter="40" justify="center">
        <el-col :span="8">
          <el-card class="module-card" @click="goToSystem">
            <div class="card-content">
              <el-icon size="80" color="#409EFF"><Setting /></el-icon>
              <h2>权限管理系统</h2>
              <p>用户、角色、菜单、部门管理</p>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="module-card" @click="goToRealEstate">
            <div class="card-content">
              <el-icon size="80" color="#67C23A"><OfficeBuilding /></el-icon>
              <h2>房地产开发管理平台</h2>
              <p>资质申请、建设方案、公示管理</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/api/request'
import { Setting, OfficeBuilding } from '@element-plus/icons-vue'

const router = useRouter()
const username = ref('')

onMounted(async () => {
  try {
    const res = await request.get('/system/user/info')
    if (res.code === 200) {
      username.value = res.data.nickname || res.data.username
    }
  } catch (e) {
    console.error('Failed to get user info', e)
  }
})

const goToSystem = () => {
  window.open('/system/menu', '_blank')
}

const goToRealEstate = () => {
  window.open('/realestate/cert/apply', '_blank')
}

const handleLogout = () => {
  localStorage.removeItem('token')
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.home-container {
  height: 100%;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  display: flex;
  flex-direction: column;
}
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 40px;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}
.header h1 {
  margin: 0;
  color: #333;
  font-size: 24px;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}
.content {
  flex: 1;
  padding: 60px 40px;
}
.module-card {
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 12px;
}
.module-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 10px 30px rgba(0,0,0,0.15);
}
.card-content {
  text-align: center;
  padding: 40px 20px;
}
.card-content :deep(.el-icon) {
  font-size: 80px;
  width: 80px;
  height: 80px;
}
.card-content h2 {
  margin: 20px 0 10px;
  color: #333;
}
.card-content p {
  color: #666;
  font-size: 14px;
}
</style>
