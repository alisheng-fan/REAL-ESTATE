# 资质申请详情页 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现资质申请新建页面：左侧树菜单 + 右侧标签页布局

**Architecture:** 新建 detail.vue 详情页，复用 Layout.vue 的左侧菜单样式。右侧使用 el-tabs，默认显示"业务信息"tab，点击左侧菜单动态添加切换tab。

**Tech Stack:** Vue 3 Composition API, Element Plus, Vue Router

---

## File Structure

**需要创建的文件：**
- `frontend/src/views/realestate/cert/apply/detail.vue` - 主详情页面
- `frontend/src/views/realestate/cert/apply/tabs/BusinessInfo.vue` - 业务信息tab
- `frontend/src/views/realestate/cert/apply/tabs/ProjectBase.vue` - 项目基本信息tab
- `frontend/src/views/realestate/cert/apply/tabs/ProjectPlan.vue` - 建设方案信息tab
- `frontend/src/views/realestate/cert/apply/tabs/Building.vue` - 楼栋信息tab
- `frontend/src/views/realestate/cert/apply/tabs/Supporting.vue` - 配套信息tab
- `frontend/src/views/realestate/cert/apply/tabs/Phase.vue` - 分期信息tab
- `frontend/src/views/realestate/cert/apply/tabs/Upload.vue` - 上传证件tab
- `frontend/src/views/realestate/cert/apply/tabs/Generate.vue` - 生成建设方案文件tab
- `frontend/src/views/realestate/cert/apply/tabs/Submit.vue` - 提交tab

**需要修改的文件：**
- `frontend/src/router/modules/realestate.js` - 添加详情页路由
- `frontend/src/views/realestate/cert/apply/index.vue` - 新建按钮跳转

---

### Task 1: 添加详情页路由

**Files:**
- Modify: `frontend/src/router/modules/realestate.js:1-33`

- [ ] **Step 1: 添加详情页路由**

在 `children` 数组中添加：

```javascript
{
  path: 'cert/apply/detail',
  name: 'CertApplyDetail',
  component: () => import('@/views/realestate/cert/apply/detail.vue'),
  meta: { title: '资质申请详情' }
}
```

完整文件：

```javascript
export default [
  {
    path: '/realestate',
    component: () => import('@/views/realestate/layout/Layout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: 'cert/apply',
        name: 'CertApply',
        component: () => import('@/views/realestate/cert/apply/index.vue'),
        meta: { title: '资质申请' }
      },
      {
        path: 'cert/apply/detail',
        name: 'CertApplyDetail',
        component: () => import('@/views/realestate/cert/apply/detail.vue'),
        meta: { title: '资质申请详情' }
      },
      {
        path: 'cert/record',
        name: 'CertRecord',
        component: () => import('@/views/realestate/cert/record.vue'),
        meta: { title: '资质记录查询' }
      },
      {
        path: 'proj/apply',
        name: 'ProjApply',
        component: () => import('@/views/realestate/proj/apply/index.vue'),
        meta: { title: '建设方案申请' }
      },
      {
        path: 'proj/publicity',
        name: 'ProjPublicity',
        component: () => import('@/views/realestate/proj/publicity/index.vue'),
        meta: { title: '建设方案公示' }
      }
    ]
  }
]
```

---

### Task 2: 修改新建按钮跳转

**Files:**
- Modify: `frontend/src/views/realestate/cert/apply/index.vue:16`

- [ ] **Step 1: 修改新建按钮跳转**

找到新建按钮（约第16行）：

```vue
<el-button type="primary" @click="handleAdd">新建</el-button>
```

在 `<script setup>` 中修改 `handleAdd` 函数：

```javascript
const handleAdd = () => {
  router.push('/realestate/cert/apply/detail')
}
```

需要添加 `import { useRouter } from 'vue-router'` 并创建 router 实例：

```javascript
const router = useRouter()
```

---

### Task 3: 创建空白Tab组件 - BusinessInfo

**Files:**
- Create: `frontend/src/views/realestate/cert/apply/tabs/BusinessInfo.vue`

- [ ] **Step 1: 创建 BusinessInfo.vue**

```vue
<template>
  <div class="tab-content">
    <h3>业务信息</h3>
    <!-- 后续填充内容 -->
  </div>
</template>

<script setup>
</script>

<style scoped>
.tab-content {
  padding: 20px;
}
</style>
```

---

### Task 4: 创建其他空白Tab组件

**Files:**
- Create: `frontend/src/views/realestate/cert/apply/tabs/ProjectBase.vue`
- Create: `frontend/src/views/realestate/cert/apply/tabs/ProjectPlan.vue`
- Create: `frontend/src/views/realestate/cert/apply/tabs/Building.vue`
- Create: `frontend/src/views/realestate/cert/apply/tabs/Supporting.vue`
- Create: `frontend/src/views/realestate/cert/apply/tabs/Phase.vue`
- Create: `frontend/src/views/realestate/cert/apply/tabs/Upload.vue`
- Create: `frontend/src/views/realestate/cert/apply/tabs/Generate.vue`
- Create: `frontend/src/views/realestate/cert/apply/tabs/Submit.vue`

- [ ] **Step 1: 创建 ProjectBase.vue**

```vue
<template>
  <div class="tab-content">
    <h3>项目基本信息</h3>
  </div>
</template>

<script setup>
</script>

<style scoped>
.tab-content {
  padding: 20px;
}
</style>
```

- [ ] **Step 2: 创建 ProjectPlan.vue**

```vue
<template>
  <div class="tab-content">
    <h3>建设方案信息</h3>
  </div>
</template>

<script setup>
</script>

<style scoped>
.tab-content {
  padding: 20px;
}
</style>
```

- [ ] **Step 3: 创建 Building.vue**

```vue
<template>
  <div class="tab-content">
    <h3>楼栋信息</h3>
  </div>
</template>

<script setup>
</script>

<style scoped>
.tab-content {
  padding: 20px;
}
</style>
```

- [ ] **Step 4: 创建 Supporting.vue**

```vue
<template>
  <div class="tab-content">
    <h3>配套信息</h3>
  </div>
</template>

<script setup>
</script>

<style scoped>
.tab-content {
  padding: 20px;
}
</style>
```

- [ ] **Step 5: 创建 Phase.vue**

```vue
<template>
  <div class="tab-content">
    <h3>分期信息</h3>
  </div>
</template>

<script setup>
</script>

<style scoped>
.tab-content {
  padding: 20px;
}
</style>
```

- [ ] **Step 6: 创建 Upload.vue**

```vue
<template>
  <div class="tab-content">
    <h3>上传证件</h3>
  </div>
</template>

<script setup>
</script>

<style scoped>
.tab-content {
  padding: 20px;
}
</style>
```

- [ ] **Step 7: 创建 Generate.vue**

```vue
<template>
  <div class="tab-content">
    <h3>生成建设方案文件</h3>
  </div>
</template>

<script setup>
</script>

<style scoped>
.tab-content {
  padding: 20px;
}
</style>
```

- [ ] **Step 8: 创建 Submit.vue**

```vue
<template>
  <div class="tab-content">
    <h3>提交</h3>
  </div>
</template>

<script setup>
</script>

<style scoped>
.tab-content {
  padding: 20px;
}
</style>
```

---

### Task 5: 创建详情页主组件 detail.vue

**Files:**
- Create: `frontend/src/views/realestate/cert/apply/detail.vue`

- [ ] **Step 1: 创建 detail.vue 基础结构**

```vue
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
          <component :is="currentTab.component" />
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'

import BusinessInfo from './tabs/BusinessInfo.vue'
import ProjectBase from './tabs/ProjectBase.vue'
import ProjectPlan from './tabs/ProjectPlan.vue'
import Building from './tabs/Building.vue'
import Supporting from './tabs/Supporting.vue'
import Phase from './tabs/Phase.vue'
import Upload from './tabs/Upload.vue'
import Generate from './tabs/Generate.vue'
import Submit from './tabs/Submit.vue'

const router = useRouter()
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
  router.push('/realestate/cert/apply')
}
</script>

<style>
.el-tabs { margin: 0; background: #f5f5f5; }
.el-tabs__header { margin: 0 !important; }
.el-tabs__content { display: none; }
.tab-content { padding: 16px; height: calc(100vh - 84px); overflow: auto; background: #fff; }
</style>
```

---

## Self-Review

1. **Spec coverage:** 左侧树菜单9项、右侧tabs动态添加、业务信息不可删除、其他可删除、`:unique-opened="false"` - 全部覆盖
2. **Placeholder scan:** 无 TBD/TODO
3. **Type consistency:** 组件名称与menu index一一对应

