-- Schema: system
CREATE SCHEMA IF NOT EXISTS system;

-- 菜单表
CREATE TABLE system.sys_menu (
    id BIGINT PRIMARY KEY DEFAULT nextval('system.sys_menu_id_seq'),
    parent_id BIGINT DEFAULT 0,
    name VARCHAR(50) NOT NULL,
    path VARCHAR(200),
    component VARCHAR(255),
    type INTEGER DEFAULT 1 COMMENT '1=目录, 2=菜单, 3=按钮',
    perms VARCHAR(100),
    icon VARCHAR(100),
    sort INTEGER DEFAULT 0,
    status INTEGER DEFAULT 1 COMMENT '0=禁用, 1=正常',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 部门表
CREATE TABLE system.sys_dept (
    id BIGINT PRIMARY KEY DEFAULT nextval('system.sys_dept_id_seq'),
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
    id BIGINT PRIMARY KEY DEFAULT nextval('system.sys_user_id_seq'),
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
    id BIGINT PRIMARY KEY DEFAULT nextval('system.sys_role_id_seq'),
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
    id BIGINT PRIMARY KEY DEFAULT nextval('system.sys_user_role_id_seq'),
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL
);

-- 角色菜单关联表
CREATE TABLE system.sys_role_menu (
    id BIGINT PRIMARY KEY DEFAULT nextval('system.sys_role_menu_id_seq'),
    role_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL
);

-- 序列
CREATE SEQUENCE system.sys_menu_id_seq;
CREATE SEQUENCE system.sys_dept_id_seq;
CREATE SEQUENCE system.sys_user_id_seq;
CREATE SEQUENCE system.sys_role_id_seq;
CREATE SEQUENCE system.sys_user_role_id_seq;
CREATE SEQUENCE system.sys_role_menu_id_seq;

-- 初始化序列值以匹配INSERT中的显式ID
SELECT setval('system.sys_user_id_seq', 1);
SELECT setval('system.sys_role_id_seq', 1);
SELECT setval('system.sys_menu_id_seq', 5);
SELECT setval('system.sys_dept_id_seq', 1);

-- 初始化超级管理员用户 (密码: admin123，用BCrypt加密)
INSERT INTO system.sys_user (id, username, password, nickname, status) VALUES
(1, 'admin', '$2a$10$XM.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', 1);

-- 初始化基础角色
INSERT INTO system.sys_role (id, name, code, remark, status) VALUES
(1, '超级管理员', 'superadmin', '拥有所有权限', 1);

-- 初始化菜单
INSERT INTO system.sys_menu (id, parent_id, name, path, component, type, perms, sort, status) VALUES
(1, 0, '系统管理', '/system', 'Layout', 1, '', 1, 1),
(2, 1, '菜单管理', '/system/menu', 'system/menu/index', 2, 'system:menu:list', 1, 1),
(3, 1, '部门管理', '/system/dept', 'system/dept/index', 2, 'system:dept:list', 2, 1),
(4, 1, '用户管理', '/system/user', 'system/user/index', 2, 'system:user:list', 3, 1),
(5, 1, '角色管理', '/system/role', 'system/role/index', 2, 'system:role:list', 4, 1);