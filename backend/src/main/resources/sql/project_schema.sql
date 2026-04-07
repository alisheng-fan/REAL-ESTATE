-- Schema: project
CREATE SCHEMA IF NOT EXISTS project;

-- 建设方案申请表
CREATE TABLE project.proj_apply (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    apply_no VARCHAR(50) NOT NULL UNIQUE,
    proj_type VARCHAR(30) NOT NULL,
    proj_name VARCHAR(200) NOT NULL,
    proj_address VARCHAR(500),
    company_name VARCHAR(200) NOT NULL,
    social_credit_code VARCHAR(50),
    legal_person VARCHAR(50),
    contact_phone VARCHAR(20),
    status VARCHAR(20) DEFAULT 'APPLYING',
    apply_user_id BIGINT NOT NULL,
    apply_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 建设方案操作记录表
CREATE TABLE project.proj_record (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    apply_id BIGINT NOT NULL,
    action VARCHAR(20) NOT NULL,
    operator_id BIGINT NOT NULL,
    operate_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    remark TEXT
);

-- 建设方案附件表
CREATE TABLE project.proj_attachment (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    apply_id BIGINT NOT NULL,
    file_name VARCHAR(200) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT,
    file_type VARCHAR(50),
    upload_user_id BIGINT,
    upload_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 公示记录表
CREATE TABLE project.proj_publicity (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    apply_id BIGINT NOT NULL UNIQUE,
    publicity_content TEXT,
    publicity_start DATE,
    publicity_end DATE,
    publicity_status VARCHAR(20) DEFAULT 'PENDING',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
