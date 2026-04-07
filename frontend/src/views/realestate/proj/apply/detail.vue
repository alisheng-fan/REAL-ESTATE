<template>
  <el-container style="height: 100vh">
    <el-aside width="200px" style="background: #545c64">
      <div style="padding: 12px; text-align: center; color: #fff; font-size: 14px; border-bottom: 1px solid #666;">
        建设方案申报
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
        <el-menu-item index="project-info">项目信息</el-menu-item>
        <el-menu-item index="project-base">项目基本信息</el-menu-item>
        <el-menu-item index="building-info">楼栋信息</el-menu-item>
        <el-menu-item index="house-info">房屋信息</el-menu-item>
        <el-menu-item index="public-info">公建信息</el-menu-item>
        <el-menu-item index="attachment">附件上传</el-menu-item>
        <el-menu-item index="preview">预览</el-menu-item>
        <el-menu-item index="submit">提交</el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header style="display: flex; align-items: center; justify-content: space-between; background: #67C23A; color: white;">
        <span>居住项目建设方案申报</span>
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
import ProjectInfo from './tabs/ProjectInfo.vue'
import ProjectBase from './tabs/ProjectBase.vue'
import BuildingInfo from './tabs/BuildingInfo.vue'
import HouseInfo from './tabs/HouseInfo.vue'
import PublicInfo from './tabs/PublicInfo.vue'
import Attachment from './tabs/Attachment.vue'
import Preview from './tabs/Preview.vue'
import Submit from './tabs/Submit.vue'
import ProjApply from './index.vue'

const openTab = inject('openTab', null)
const instance = getCurrentInstance()
const activeMenu = ref('business')
const activeTabName = ref('business')

const componentMap = {
  'business': BusinessInfo,
  'project-info': ProjectInfo,
  'project-base': ProjectBase,
  'building-info': BuildingInfo,
  'house-info': HouseInfo,
  'public-info': PublicInfo,
  'attachment': Attachment,
  'preview': Preview,
  'submit': Submit
}

const titleMap = {
  'business': '业务信息',
  'project-info': '项目信息',
  'project-base': '项目基本信息',
  'building-info': '楼栋信息',
  'house-info': '房屋信息',
  'public-info': '公建信息',
  'attachment': '附件上传',
  'preview': '预览',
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
    openTab('proj-apply', '居住项目建设方案申报', ProjApply)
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
