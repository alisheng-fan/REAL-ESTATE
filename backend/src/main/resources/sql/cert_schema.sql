-- Schema: cert
CREATE SCHEMA IF NOT EXISTS cert;

-- 资质申请表
CREATE TABLE cert.cert_apply (
    id BIGINT PRIMARY KEY DEFAULT nextval('cert.cert_apply_id_seq'),
    apply_no VARCHAR(50) NOT NULL UNIQUE COMMENT '申请编号',
    cert_type VARCHAR(50) NOT NULL COMMENT '资质类型',
    company_name VARCHAR(200) NOT NULL COMMENT '公司名称',
    social_credit_code VARCHAR(50) COMMENT '统一社会信用代码',
    legal_person VARCHAR(50) COMMENT '法定代表人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_email VARCHAR(100) COMMENT '联系邮箱',
    status VARCHAR(20) DEFAULT 'APPLYING' COMMENT 'APPLYING/SUPPLYING/COMPLETED/REJECTED',
    apply_user_id BIGINT NOT NULL,
    apply_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 资质申请明细表
CREATE TABLE cert.cert_apply_detail (
    id BIGINT PRIMARY KEY DEFAULT nextval('cert.cert_apply_detail_id_seq'),
    apply_id BIGINT NOT NULL,
    item_key VARCHAR(100) NOT NULL COMMENT '字段标识',
    item_value TEXT COMMENT '字段值',
    item_type VARCHAR(20) DEFAULT 'TEXT' COMMENT 'TEXT/TEXTAREA/FILE/NUMBER',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 资质附件表
CREATE TABLE cert.cert_attachment (
    id BIGINT PRIMARY KEY DEFAULT nextval('cert.cert_attachment_id_seq'),
    apply_id BIGINT NOT NULL,
    file_name VARCHAR(200) NOT NULL COMMENT '文件名',
    file_path VARCHAR(500) NOT NULL COMMENT '文件路径',
    file_size BIGINT COMMENT '文件大小',
    file_type VARCHAR(50) COMMENT '文件类型',
    upload_user_id BIGINT,
    upload_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 资质操作记录表
CREATE TABLE cert.cert_record (
    id BIGINT PRIMARY KEY DEFAULT nextval('cert.cert_record_id_seq'),
    apply_id BIGINT NOT NULL,
    action VARCHAR(20) NOT NULL COMMENT 'APPLY/SUPPLY/QUERY',
    operator_id BIGINT NOT NULL,
    operate_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    remark TEXT COMMENT '备注'
);

-- 序列
CREATE SEQUENCE cert.cert_apply_id_seq;
CREATE SEQUENCE cert.cert_apply_detail_id_seq;
CREATE SEQUENCE cert.cert_attachment_id_seq;
CREATE SEQUENCE cert.cert_record_id_seq;