<template>
  <div class="home-container">
    <h1>房地产开发管理平台</h1>
    <p>欢迎使用房地产开发管理平台</p>
    <div class="quick-nav">
      <el-card class="module-card" @click="goTo('cert-apply', '资质申请', CertApply)">
        <div class="card-content">
          <el-icon size="48" color="#409EFF"><Document /></el-icon>
          <h3>资质申请</h3>
        </div>
      </el-card>
      <el-card class="module-card" @click="goTo('proj-apply', '建设方案申报', ProjApply)">
        <div class="card-content">
          <el-icon size="48" color="#67C23A"><FolderOpened /></el-icon>
          <h3>建设方案申报</h3>
        </div>
      </el-card>
      <el-card class="module-card" @click="goTo('proj-publicity', '建设方案公示', ProjPublicity)">
        <div class="card-content">
          <el-icon size="48" color="#E6A23C"><Warning /></el-icon>
          <h3>建设方案公示</h3>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { Document, FolderOpened, Warning } from '@element-plus/icons-vue'
import CertApply from '@/views/realestate/cert/apply/index.vue'
import ProjApply from '@/views/realestate/proj/apply/index.vue'
import ProjPublicity from '@/views/realestate/proj/publicity/index.vue'

const emit = defineEmits(['openTab'])

const goTo = (name, title, component) => {
  emit('openTab', { name, title, component })
}
</script>

<style scoped>
.home-container {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 40px;
}
.home-container h1 {
  color: #333;
  font-size: 28px;
  margin-bottom: 10px;
}
.home-container p {
  color: #666;
  font-size: 16px;
  margin-bottom: 40px;
}
.quick-nav {
  display: flex;
  gap: 20px;
}
.module-card {
  width: 160px;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.3s;
}
.module-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 20px rgba(0,0,0,0.15);
}
.card-content {
  text-align: center;
  padding: 20px;
}
.card-content h3 {
  margin: 15px 0 0;
  color: #333;
}
</style>
