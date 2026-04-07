-- Schema: system
CREATE SCHEMA IF NOT EXISTS system;

-- 菜单表
CREATE TABLE system.sys_menu (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    parent_id BIGINT DEFAULT 0,
    name VARCHAR(50) NOT NULL,
    path VARCHAR(200),
    component VARCHAR(255),
    type INTEGER DEFAULT 1,
    perms VARCHAR(100),
    icon VARCHAR(100),
    sort INTEGER DEFAULT 0,
    status INTEGER DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 部门表
CREATE TABLE system.sys_dept (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    parent_id BIGINT DEFAULT 0,
    name VARCHAR(50) NOT NULL,
    leader VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    sort INTEGER DEFAULT 0,
    status INTEGER DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 用户表
CREATE TABLE system.sys_user (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    dept_id BIGINT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nickname VARCHAR(50),
    email VARCHAR(100),
    phone VARCHAR(20),
    avatar VARCHAR(255),
    status INTEGER DEFAULT 1,
    login_ip VARCHAR(50),
    login_date TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 角色表
CREATE TABLE system.sys_role (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    name VARCHAR(50) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    sort INTEGER DEFAULT 0,
    remark VARCHAR(255),
    status INTEGER DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 用户角色关联表
CREATE TABLE system.sys_user_role (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL
);

-- 角色菜单关联表
CREATE TABLE system.sys_role_menu (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    role_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL
);

-- 初始化超级管理员用户 (密码: admin123，用BCrypt加密)
INSERT INTO system.sys_user (username, password, nickname, status) VALUES
('admin', '$2a$10$gFLvnXoHY2nZM1talMzIEOscQf59voMTK6zEYMs4bP.VgVcBQeED2', '系统管理员', 1);

-- 初始化基础角色
INSERT INTO system.sys_role (name, code, remark, status) VALUES
('超级管理员', 'superadmin', '拥有所有权限', 1);

-- 初始化菜单
INSERT INTO system.sys_menu (parent_id, name, path, component, type, perms, sort, status) VALUES
(0, '系统管理', '/system', 'Layout', 1, '', 1, 1),
(1, '菜单管理', '/system/menu', 'system/menu/index', 2, 'system:menu:list', 1, 1),
(1, '部门管理', '/system/dept', 'system/dept/index', 2, 'system:dept:list', 2, 1),
(1, '用户管理', '/system/user', 'system/user/index', 2, 'system:user:list', 3, 1),
(1, '角色管理', '/system/role', 'system/role/index', 2, 'system:role:list', 4, 1);
