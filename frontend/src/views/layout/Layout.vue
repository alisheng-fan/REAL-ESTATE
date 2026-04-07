<template>
  <el-container style="height: 100vh">
    <el-aside width="200px" style="background: #545c64">
      <el-menu
        :default-active="activeMenu"
        background-color="#545c64"
        text-color="#fff"
        active-text-color="#ffd04b"
      >
        <el-menu-item index="/home" @click="openTab('home', '首页', Home)">首页</el-menu-item>
        <el-menu-item index="menu" @click="openTab('menu', '菜单管理', Menu)">菜单管理</el-menu-item>
        <el-menu-item index="dept" @click="openTab('dept', '组织管理', Dept)">组织管理</el-menu-item>
        <el-menu-item index="user" @click="openTab('user', '用户管理', User)">用户管理</el-menu-item>
        <el-menu-item index="role" @click="openTab('role', '角色管理', Role)">角色管理</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="display: flex; align-items: center; justify-content: space-between">
        <span>权限管理系统</span>
        <div style="display: flex; align-items: center; gap: 15px">
          <span style="color: #fff">{{ username }}</span>
          <el-button @click="handleLogout" type="danger" size="small">退出</el-button>
        </div>
      </el-header>
      <el-main style="padding: 0">
        <el-tabs v-model="activeTabName" type="card" @tab-remove="removeTab" @tab-click="switchTab">
          <el-tab-pane
            v-for="tab in tabs"
            :key="tab.name"
            :label="tab.title"
            :name="tab.name"
            :closable="tab.closable"
          >
          </el-tab-pane>
        </el-tabs>
        <div class="tab-content">
          <component :is="currentTab.component" v-if="currentTab" />
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, shallowRef } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/api/request'
import Menu from '@/views/system/menu/index.vue'
import Dept from '@/views/system/dept/index.vue'
import User from '@/views/system/user/index.vue'
import Role from '@/views/system/role/index.vue'

const router = useRouter()
const username = ref('')
const activeTabName = ref('home')
const activeMenu = ref('/home')

const Home = { render: () => null }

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
.el-header { background: #409eff; color: white; }
.el-tabs { margin: 0 0 0 0; background: #f5f5f5; }
.el-tabs__header { margin: 0 !important; }
.tab-content { padding: 16px; height: calc(100vh - 120px); overflow: hidden; box-sizing: border-box; }
</style>
