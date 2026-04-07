<template>
  <el-container style="height: 100vh">
    <el-aside width="200px" style="background: #545c64">
      <div style="padding: 12px; text-align: center; color: #fff; font-size: 14px; border-bottom: 1px solid #666;">
        房地产开发管理平台
      </div>
      <el-menu
        :default-active="activeMenu"
        background-color="#545c64"
        text-color="#fff"
        active-text-color="#ffd04b"
        :unique-opened="true"
      >
        <el-menu-item index="home" @click="openTab('home', '首页', Home)">首页</el-menu-item>

        <el-sub-menu index="cert">
          <template #title>资质管理</template>
          <el-menu-item index="cert-apply" @click="openTab('cert-apply', '资质申请', CertApply)">资质申请</el-menu-item>
          <el-menu-item index="cert-record" @click="openTab('cert-record', '资质记录查询', CertRecord)">资质记录查询</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="proj">
          <template #title>建设方案管理</template>
          <el-menu-item index="proj-apply" @click="openTab('proj-apply', '居住项目建设方案申报', ProjApply)">居住项目建设方案申报</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="publicity">
          <template #title>公示管理</template>
          <el-menu-item index="proj-publicity" @click="openTab('proj-publicity', '建设方案公示', ProjPublicity)">建设方案公示</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header style="display: flex; align-items: center; justify-content: space-between">
        <span style="color: white;">房地产开发管理平台</span>
        <div style="display: flex; align-items: center; gap: 15px">
          <span style="color: #fff">{{ username }}</span>
          <el-button @click="handleLogout" type="danger" size="small">退出</el-button>
        </div>
      </el-header>
      <el-main style="padding: 0; overflow: hidden;">
        <el-tabs v-model="activeTabName" type="card" @tab-remove="removeTab" @tab-click="switchTab">
          <el-tab-pane
            v-for="tab in tabs"
            :key="tab.name"
            :label="tab.title"
            :name="tab.name"
            :closable="tab.closable"
          />
        </el-tabs>
        <div class="tab-content">
          <component :is="currentTab.component" v-if="currentTab" />
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, provide } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/api/request'

import Home from './Home.vue'
import CertApply from '@/views/realestate/cert/apply/index.vue'
import CertApplyDetail from '@/views/realestate/cert/apply/detail.vue'
import CertRecord from '@/views/realestate/cert/record.vue'
import ProjApply from '@/views/realestate/proj/apply/index.vue'
import ProjApplyDetail from '@/views/realestate/proj/apply/detail.vue'
import ProjPublicity from '@/views/realestate/proj/publicity/index.vue'

const router = useRouter()
const username = ref('')
const activeTabName = ref('home')
const activeMenu = ref('home')

const componentMap = {
  Home,
  CertApply,
  CertApplyDetail,
  CertRecord,
  ProjApply,
  ProjApplyDetail,
  ProjPublicity
}

const tabs = ref([
  { name: 'home', title: '首页', component: Home, closable: false }
])

const currentTab = computed(() => {
  return tabs.value.find(t => t.name === activeTabName.value)
})

const openTab = (name, title, component) => {
  activeMenu.value = name
  const existing = tabs.value.find(t => t.name === name)
  if (existing) {
    activeTabName.value = name
  } else {
    tabs.value.push({ name, title, component, closable: true })
    activeTabName.value = name
  }
}

provide('openTab', openTab)

const removeTab = (name) => {
  const tab = tabs.value.find(t => t.name === name)
  if (!tab || !tab.closable) return

  const index = tabs.value.findIndex(t => t.name === name)
  tabs.value.splice(index, 1)

  if (activeTabName.value === name) {
    const newTab = tabs.value[index] || tabs.value[index - 1] || tabs.value[0]
    activeTabName.value = newTab.name
    activeMenu.value = newTab.name
  }
}

const switchTab = (tab) => {
  activeTabName.value = tab.props.name
  activeMenu.value = tab.props.name
}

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

const handleLogout = () => {
  localStorage.removeItem('token')
  router.push('/login')
}
</script>

<style>
.el-header { background: #67C23A; color: white; }
.el-tabs { margin: 0; background: #f5f5f5; }
.el-tabs__header { margin: 0 !important; }
.el-tabs__content { display: none; }
.tab-content { padding: 16px; height: calc(100vh - 84px); overflow: auto; background: #fff; }
</style>
