<template>
  <el-container style="height: 100vh">
    <el-aside width="200px" style="background: #545c64">
      <div style="padding: 12px; text-align: center; color: #fff; font-size: 14px; border-bottom: 1px solid #666;">
        资质申请
      </div>
      <el-menu
        :default-active="activeMenu"
        background-color="#545c64"
        text-color="#fff"
        active-text-color="#ffd04b"
        :unique-opened="false"
        @select="handleMenuSelect"
      >
        <el-menu-item index="business">业务信息</el-menu-item>
        <el-menu-item index="project-base">项目基本信息</el-menu-item>
        <el-menu-item index="project-plan">建设方案信息</el-menu-item>
        <el-menu-item index="building">楼栋信息</el-menu-item>
        <el-menu-item index="supporting">配套信息</el-menu-item>
        <el-menu-item index="phase">分期信息</el-menu-item>
        <el-menu-item index="upload">上传证件</el-menu-item>
        <el-menu-item index="generate">生成建设方案文件</el-menu-item>
        <el-menu-item index="submit">提交</el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header style="display: flex; align-items: center; justify-content: space-between; background: #67C23A; color: white;">
        <span>资质申请详情</span>
        <el-button @click="handleBack" size="small">返回</el-button>
      </el-header>
      <el-main style="padding: 0; overflow: hidden;">
        <el-tabs v-model="activeTabName" type="card" @tab-remove="removeTab">
          <el-tab-pane label="业务信息" name="business" :closable="false" />
          <el-tab-pane
            v-for="tab in dynamicTabs"
            :key="tab.name"
            :label="tab.title"
            :name="tab.name"
            :closable="true"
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
import { ref, computed, inject, getCurrentInstance } from 'vue'

import BusinessInfo from './tabs/BusinessInfo.vue'
import ProjectBase from './tabs/ProjectBase.vue'
import ProjectPlan from './tabs/ProjectPlan.vue'
import Building from './tabs/Building.vue'
import Supporting from './tabs/Supporting.vue'
import Phase from './tabs/Phase.vue'
import Upload from './tabs/Upload.vue'
import Generate from './tabs/Generate.vue'
import Submit from './tabs/Submit.vue'
import CertApply from './index.vue'

const openTab = inject('openTab', null)
const instance = getCurrentInstance()
const activeMenu = ref('business')
const activeTabName = ref('business')

const componentMap = {
  'business': BusinessInfo,
  'project-base': ProjectBase,
  'project-plan': ProjectPlan,
  'building': Building,
  'supporting': Supporting,
  'phase': Phase,
  'upload': Upload,
  'generate': Generate,
  'submit': Submit
}

const titleMap = {
  'business': '业务信息',
  'project-base': '项目基本信息',
  'project-plan': '建设方案信息',
  'building': '楼栋信息',
  'supporting': '配套信息',
  'phase': '分期信息',
  'upload': '上传证件',
  'generate': '生成建设方案文件',
  'submit': '提交'
}

const dynamicTabs = ref([])

const currentTab = computed(() => {
  return {
    component: componentMap[activeTabName.value] || BusinessInfo
  }
})

const handleMenuSelect = (index) => {
  activeMenu.value = index
  if (index === 'business') {
    activeTabName.value = 'business'
  } else {
    const existing = dynamicTabs.value.find(t => t.name === index)
    if (existing) {
      activeTabName.value = index
    } else {
      dynamicTabs.value.push({ name: index, title: titleMap[index] })
      activeTabName.value = index
    }
  }
}

const removeTab = (name) => {
  const index = dynamicTabs.value.findIndex(t => t.name === name)
  if (index > -1) {
    dynamicTabs.value.splice(index, 1)
    activeTabName.value = 'business'
    activeMenu.value = 'business'
  }
}

const handleBack = () => {
  if (openTab) {
    openTab('cert-apply', '资质申请', CertApply)
  } else {
    window.close()
  }
}
</script>

<style>
.el-tabs { margin: 0; background: #f5f5f5; }
.el-tabs__header { margin: 0 !important; }
.el-tabs__content { display: none; }
.tab-content { padding: 16px; height: calc(100vh - 84px); overflow: auto; background: #fff; }
</style>