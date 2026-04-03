# 房地产管理系统设计文档

**版本**：v1.0
**日期**：2026-04-02
**状态**：已确认

---

## 一、整体架构

### 1.1 技术栈

| 层级 | 技术选型 |
|---|---|
| 前端 | Vue 3 + Element Plus + Vite |
| 后端 | Java / Spring Boot 3.x + MyBatis-Plus |
| 数据库 | PostgreSQL（按 Schema 分模块） |
| 缓存 | Redis（Token 存储） |
| 部署 | 集群 + Nginx 负载均衡 |

### 1.2 系统架构图

```
┌─────────────────────────────────────────────────────┐
│                    Vue 3 前端                        │
│  (Element Plus, 路由分模块: /system/*, /realestate/*)│
└─────────────────┬───────────────────────────────────┘
                  │ HTTP/REST
┌─────────────────▼───────────────────────────────────┐
│              Spring Boot 单项目                      │
│  ┌──────────┐ ┌─────────────┐ ┌──────────────────┐  │
│  │  system  │ │realestate-api│ │  realestate-web │  │
│  │ (权限)   │ │ (资质申报)  │ │  (建设方案)     │  │
│  └──────────┘ └─────────────┘ └──────────────────┘  │
│              │                                    │
│         ┌────▼────┐                               │
│         │PostgreSQL│  (按模块分 Schema)            │
│         └────────┘                               │
└─────────────────────────────────────────────────────┘
```

### 1.3 数据库 Schema 划分

| Schema | 所属模块 | 说明 |
|---|---|---|
| `system` | 权限管理 | 菜单、部门、用户、角色 |
| `cert` | 房地产-资质申报 | 资质申请、附件、记录 |
| `project` | 房地产-建设方案 | 方案申请、公示、附件 |

---

## 二、权限管理系统数据模型（Schema: system）

### 2.1 表结构

```
sys_menu        — 菜单表
sys_dept        — 组织/部门表（树形自关联）
sys_user        — 用户表
sys_role        — 角色表
sys_user_role   — 用户-角色关联表
sys_role_menu   — 角色-菜单关联表
```

### 2.2 字段说明

| 表 | 核心字段 |
|---|---|
| `sys_menu` | `id`, `parent_id`, `name`, `path`, `component`, `type`(目录/菜单/按钮), `perms`(权限标识), `icon`, `sort`, `status` |
| `sys_dept` | `id`, `parent_id`, `name`, `leader`, `phone`, `email`, `sort`, `status` |
| `sys_user` | `id`, `dept_id`, `username`, `password`, `nickname`, `email`, `phone`, `avatar`, `status`, `login_ip`, `login_date` |
| `sys_role` | `id`, `name`, `code`, `sort`, `remark`, `status`, `create_time`, `update_time` |
| `sys_user_role` | `user_id`, `role_id` |
| `sys_role_menu` | `role_id`, `menu_id` |

---

## 三、房地产管理系统数据模型

### 3.1 企业资质申报（Schema: cert）

```
cert_apply        — 资质申请表
cert_apply_detail — 资质申请明细
cert_attachment   — 资质附件表
cert_record       — 资质操作记录表
```

| 表 | 核心字段 |
|---|---|
| `cert_apply` | `id`, `apply_no`, `cert_type`, `company_name`, `social_credit_code`, `legal_person`, `contact_phone`, `status`, `apply_user_id`, `apply_time`, `update_time` |
| `cert_apply_detail` | `id`, `apply_id`, `item_key`, `item_value`, `item_type` |
| `cert_attachment` | `id`, `apply_id`, `file_name`, `file_path`, `file_size`, `file_type`, `upload_user_id`, `upload_time` |
| `cert_record` | `id`, `apply_id`, `action`(APPLY/SUPPLY/QUERY), `operator_id`, `operate_time`, `remark` |

**资质类型（cert_type）枚举值：**

| 值 | 说明 |
|---|---|
| `ONE_LEVEL_AUDIT` | 一级资质核定初审 |
| `ONE_LEVEL_RENEW` | 一级资质核定初审（延续） |
| `SECOND_LEVEL_AUDIT` | 二级资质核定初审 |
| `SECOND_LEVEL_CHANGE` | 二级资质变更 |
| `COMMITMENT_AUDIT` | 告知承诺核定 |

**申请状态（status）枚举值：**

| 值 | 说明 |
|---|---|
| `APPLYING` | 申请中 |
| `SUPPLYING` | 补正中 |
| `COMPLETED` | 已完成 |
| `REJECTED` | 已驳回 |

### 3.2 建设方案管理（Schema: project）

```
proj_apply        — 建设方案申请表
proj_record       — 建设方案操作记录
proj_attachment   — 建设方案附件
proj_publicity    — 公示记录表
```

| 表 | 核心字段 |
|---|---|
| `proj_apply` | `id`, `apply_no`, `proj_type`(DECLARE/RECORD/PUBLICITY), `proj_name`, `proj_address`, `company_name`, `social_credit_code`, `legal_person`, `contact_phone`, `status`, `apply_user_id`, `apply_time`, `update_time` |
| `proj_record` | `id`, `apply_id`, `action`(DECLARE/RECORD/PUBLICITY/MAINTAIN), `operator_id`, `operate_time`, `remark` |
| `proj_attachment` | `id`, `apply_id`, `file_name`, `file_path`, `file_size`, `file_type`, `upload_user_id`, `upload_time` |
| `proj_publicity` | `id`, `apply_id`, `publicity_content`, `publicity_start`, `publicity_end`, `publicity_status`, `create_time` |

**方案类型（proj_type）枚举值：**

| 值 | 说明 |
|---|---|
| `DECLARE` | 居住项目建设方案申报 |
| `RECORD` | 居住项目建设方案备案 |
| `PUBLICITY` | 居住项目建设方案公示 |

**操作类型（action）枚举值：**

| 值 | 说明 |
|---|---|
| `DECLARE` | 申报 |
| `RECORD` | 备案 |
| `PUBLICITY` | 公示 |
| `MAINTAIN` | 维护 |

---

## 四、API 设计

### 4.1 权限系统 API（Context Path: /api/system）

```
认证相关：
POST   /api/system/login                 — 用户登录
POST   /api/system/logout                — 退出登录
GET    /api/system/user/info             — 获取当前用户信息

菜单管理：
GET    /api/system/menu/list             — 获取菜单树
GET    /api/system/menu/:id              — 获取菜单详情
POST   /api/system/menu                  — 新增菜单
PUT    /api/system/menu/:id              — 修改菜单
DELETE /api/system/menu/:id              — 删除菜单

部门管理：
GET    /api/system/dept/list             — 获取部门树
GET    /api/system/dept/:id              — 获取部门详情
POST   /api/system/dept                  — 新增部门
PUT    /api/system/dept/:id              — 修改部门
DELETE /api/system/dept/:id              — 删除部门

用户管理：
GET    /api/system/user/list            — 获取用户列表
GET    /api/system/user/:id             — 获取用户详情
POST   /api/system/user                  — 新增用户
PUT    /api/system/user/:id             — 修改用户
DELETE /api/system/user/:id             — 删除用户
PUT    /api/system/user/:id/reset-pwd   — 重置密码
PUT    /api/system/user/:id/roles       — 分配角色

角色管理：
GET    /api/system/role/list            — 获取角色列表
GET    /api/system/role/:id             — 获取角色详情
POST   /api/system/role                  — 新增角色
PUT    /api/system/role/:id             — 修改角色
DELETE /api/system/role/:id             — 删除角色
PUT    /api/system/role/:id/menus       — 分配菜单权限
```

### 4.2 资质申报 API（Context Path: /api/cert）

```
GET    /api/cert/apply/list              — 获取资质申请列表
GET    /api/cert/apply/:id              — 获取申请详情
POST   /api/cert/apply                   — 提交申请
PUT    /api/cert/apply/:id              — 修改申请（补正）
PUT    /api/cert/apply/:id/submit       — 提交补正
GET    /api/cert/apply/:id/records      — 获取操作记录
POST   /api/cert/attachment/upload      — 上传附件
DELETE /api/cert/attachment/:id         — 删除附件
```

> 查询列表支持按 `cert_type` 过滤

### 4.3 建设方案 API（Context Path: /api/proj）

```
GET    /api/proj/apply/list              — 获取建设方案列表
GET    /api/proj/apply/:id              — 获取方案详情
POST   /api/proj/apply                   — 新增方案
PUT    /api/proj/apply/:id              — 修改方案
PUT    /api/proj/apply/:id/submit       — 提交（申报/备案/公示）
GET    /api/proj/apply/:id/records      — 获取操作记录
POST   /api/proj/attachment/upload      — 上传附件
GET    /api/proj/publicity/list         — 获取公示列表（对外）
GET    /api/proj/publicity/:id          — 获取公示详情
PUT    /api/proj/publicity/:id/maintain — 公示维护
```

---

## 五、安全设计

### 5.1 认证授权

- JWT Token 认证机制
- Access Token 有效期 2 小时，Refresh Token 有效期 7 天
- 密码 BCrypt 加密存储
- 接口权限通过 Spring Security 拦截器 + 菜单权限标识（`perms`）校验
- 数据范围限制：部门级数据隔离

### 5.2 集群部署

- Redis 集中存储 Token，支持多节点 Session 共享
- Nginx/LB 处理 SSL termination 和负载均衡
- 数据库连接池（HikariCP）优化高并发连接

---

## 六、前端目录结构

```
src/
├── views/
│   ├── system/                 # 权限管理
│   │   ├── menu/
│   │   │   ├── index.vue       # 菜单列表
│   │   │   └── form.vue        # 菜单表单
│   │   ├── dept/
│   │   │   ├── index.vue       # 部门管理
│   │   │   └── form.vue
│   │   ├── user/
│   │   │   ├── index.vue       # 用户管理
│   │   │   └── form.vue
│   │   └── role/
│   │       ├── index.vue       # 角色管理
│   │       └── form.vue
│   └── realestate/             # 房地产管理
│       ├── cert/               # 资质申报
│       │   ├── apply/
│       │   │   ├── index.vue   # 申请列表
│       │   │   ├── form.vue    # 申请表单
│       │   │   └── detail.vue  # 申请详情
│       │   └── record.vue      # 记录查询
│       └── project/            # 建设方案
│           ├── apply/
│           │   ├── index.vue   # 方案列表
│           │   ├── form.vue
│           │   └── detail.vue
│           └── publicity/
│               ├── index.vue   # 公示列表
│               └── detail.vue
├── router/
│   ├── index.js
│   └── modules/
│       ├── system.js
│       └── realestate.js
└── api/
    ├── system/
    │   ├── menu.js
    │   ├── dept.js
    │   ├── user.js
    │   └── role.js
    ├── cert/
    │   └── apply.js
    └── proj/
        └── apply.js
```

---

## 七、后端目录结构

```
src/main/java/com/realestate/
├── system/                  # 权限模块
│   ├── controller/
│   │   ├── MenuController.java
│   │   ├── DeptController.java
│   │   ├── UserController.java
│   │   └── RoleController.java
│   ├── service/
│   │   ├── MenuService.java
│   │   ├── DeptService.java
│   │   ├── UserService.java
│   │   └── RoleService.java
│   ├── mapper/
│   │   ├── MenuMapper.java
│   │   ├── DeptMapper.java
│   │   ├── UserMapper.java
│   │   └── RoleMapper.java
│   └── domain/
│       ├── entity/
│       ├── vo/
│       └── dto/
├── cert/                    # 资质申报模块
│   ├── controller/
│   ├── service/
│   ├── mapper/
│   └── domain/
└── project/                 # 建设方案模块
    ├── controller/
    ├── service/
    ├── mapper/
    └── domain/
```

---

## 八、模块说明

| 模块 | 职责 |
|---|---|
| `system` | 统一权限管理，菜单/部门/用户/角色，支持被其他模块引用 |
| `cert` | 资质申报全流程管理（申请→补正→查询） |
| `project` | 建设方案管理（申报/备案/公示） |

各模块通过 Maven/Gradle 在同一项目中构建，前端通过路由前缀区分。
