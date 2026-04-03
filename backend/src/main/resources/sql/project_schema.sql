-- Schema: project
CREATE SCHEMA IF NOT EXISTS project;

-- 建设方案申请表
CREATE TABLE project.proj_apply (
    id BIGINT PRIMARY KEY DEFAULT nextval('project.proj_apply_id_seq'),
    apply_no VARCHAR(50) NOT NULL UNIQUE COMMENT '申请编号',
    proj_type VARCHAR(30) NOT NULL COMMENT 'DECLARE/RECORD/PUBLICITY',
    proj_name VARCHAR(200) NOT NULL COMMENT '项目名称',
    proj_address VARCHAR(500) COMMENT '项目地址',
    company_name VARCHAR(200) NOT NULL COMMENT '公司名称',
    social_credit_code VARCHAR(50) COMMENT '统一社会信用代码',
    legal_person VARCHAR(50) COMMENT '法定代表人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    status VARCHAR(20) DEFAULT 'APPLYING' COMMENT 'APPLYING/SUBMITTED/COMPLETED',
    apply_user_id BIGINT NOT NULL,
    apply_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 建设方案操作记录表
CREATE TABLE project.proj_record (
    id BIGINT PRIMARY KEY DEFAULT nextval('project.proj_record_id_seq'),
    apply_id BIGINT NOT NULL,
    action VARCHAR(20) NOT NULL COMMENT 'DECLARE/RECORD/PUBLICITY/MAINTAIN',
    operator_id BIGINT NOT NULL,
    operate_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    remark TEXT
);

-- 建设方案附件表
CREATE TABLE project.proj_attachment (
    id BIGINT PRIMARY KEY DEFAULT nextval('project.proj_attachment_id_seq'),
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
    id BIGINT PRIMARY KEY DEFAULT nextval('project.proj_publicity_id_seq'),
    apply_id BIGINT NOT NULL UNIQUE,
    publicity_content TEXT COMMENT '公示内容',
    publicity_start DATE COMMENT '公示开始日期',
    publicity_end DATE COMMENT '公示结束日期',
    publicity_status VARCHAR(20) DEFAULT 'PENDING' COMMENT 'PENDING/ONGOING/ENDED',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 序列
CREATE SEQUENCE project.proj_apply_id_seq;
CREATE SEQUENCE project.proj_record_id_seq;
CREATE SEQUENCE project.proj_attachment_id_seq;
CREATE SEQUENCE project.proj_publicity_id_seq;