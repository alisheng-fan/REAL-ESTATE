# 资质申请详情页设计

## 1. 需求概述

- **功能目标**：资质申请页面点击新建按钮后，打开新页面
- **页面布局**：左侧树菜单 + 右侧标签页

## 2. 页面布局

```
+------------------+----------------------------------------+
|                  |  el-tabs (业务信息 tab 默认显示)         |
|    左侧树菜单     |----------------------------------------|
|    (200px)       |                                        |
|                  |           右侧内容区域                   |
|                  |                                        |
+------------------+----------------------------------------+
```

- 左侧树菜单：固定宽度 200px
- 右侧：el-tabs 标签页 + 内容区域
- 整体高度：100vh

## 3. 左侧树菜单

菜单项列表：
- 业务信息
- 项目基本信息
- 建设方案信息
- 楼栋信息
- 配套信息
- 分期信息
- 上传证件
- 生成建设方案文件
- 提交

### 3.1 交互行为
- 点击菜单项：选中并高亮
- `:unique-opened="false"` - 展开一个菜单时其他菜单不收回

## 4. 右侧标签页

### 4.1 默认Tab
- `业务信息` - 默认显示，不可删除

### 4.2 动态Tab
- 点击左侧树菜单节点 → 动态添加对应tab
- 如果tab已存在 → 直接切换到该tab
- 动态tab可以关闭（删除）

### 4.3 Tab列表
| Tab名称 | 唯一标识 | 可删除 |
|--------|----------|--------|
| 业务信息 | business | 否 |
| 项目基本信息 | project-base | 是 |
| 建设方案信息 | project-plan | 是 |
| 楼栋信息 | building | 是 |
| 配套信息 | supporting | 是 |
| 分期信息 | phase | 是 |
| 上传证件 | upload | 是 |
| 生成建设方案文件 | generate | 是 |
| 提交 | submit | 是 |

### 4.4 Tab交互行为
- 点击左侧节点 → 如果tab不存在则新增并切换，如果存在则直接切换
- 点击tab上的x → 关闭该tab，切换到业务信息tab
- 业务信息tab始终存在，不可关闭

## 5. 组件结构

```
detail.vue
├── el-container (height: 100vh)
│   ├── el-aside (width: 200px)
│   │   └── el-menu
│   │       └── el-menu-item × 9
│   └── el-container
│       ├── el-header (顶部标题栏)
│       └── el-main
│           ├── el-tabs
│           │   └── el-tab-pane × N
│           └── tab-content (选中tab的内容)
```

## 6. 文件结构

**新建文件：**
- `frontend/src/views/realestate/cert/apply/detail.vue`

**修改文件：**
- `frontend/src/views/realestate/cert/apply/index.vue` - 新建按钮添加路由跳转

## 7. 实现要点

### 7.1 左侧菜单
```vue
<el-menu :default-active="activeMenu" :unique-opened="false" @select="handleMenuSelect">
  <el-menu-item index="business">业务信息</el-menu-item>
  <el-menu-item index="project-base">项目基本信息</el-menu-item>
  <!-- 其他菜单项... -->
</el-menu>
```

### 7.2 右侧Tabs
```vue
<el-tabs v-model="activeTabName" @tab-remove="removeTab">
  <el-tab-pane label="业务信息" name="business" :closable="false" />
  <el-tab-pane
    v-for="tab in dynamicTabs"
    :key="tab.name"
    :label="tab.title"
    :name="tab.name"
    :closable="true"
  />
</el-tabs>
```

### 7.3 Tab内容渲染
- 使用动态组件 `:is="currentTab.component"`
- 每个tab对应一个子组件（先创建空白组件）

### 7.4 路由配置
- 在 router 中添加 `/realestate/cert/apply/detail` 路由
- 新建按钮点击时 `router.push('/realestate/cert/apply/detail')`
