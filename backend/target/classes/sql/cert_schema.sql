-- Schema: cert
CREATE SCHEMA IF NOT EXISTS cert;

-- 资质申请表
CREATE TABLE cert.cert_apply (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    apply_no VARCHAR(50) NOT NULL UNIQUE,
    cert_type VARCHAR(50) NOT NULL,
    company_name VARCHAR(200) NOT NULL,
    social_credit_code VARCHAR(50),
    legal_person VARCHAR(50),
    contact_phone VARCHAR(20),
    contact_email VARCHAR(100),
    status VARCHAR(20) DEFAULT 'APPLYING',
    apply_user_id BIGINT NOT NULL,
    apply_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INTEGER DEFAULT 0
);

-- 资质申请明细表
CREATE TABLE cert.cert_apply_detail (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    apply_id BIGINT NOT NULL,
    item_key VARCHAR(100) NOT NULL,
    item_value TEXT,
    item_type VARCHAR(20) DEFAULT 'TEXT',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 资质附件表
CREATE TABLE cert.cert_attachment (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    apply_id BIGINT NOT NULL,
    file_name VARCHAR(200) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT,
    file_type VARCHAR(50),
    upload_user_id BIGINT,
    upload_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 资质操作记录表
CREATE TABLE cert.cert_record (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    apply_id BIGINT NOT NULL,
    action VARCHAR(20) NOT NULL,
    operator_id BIGINT NOT NULL,
    operate_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    remark TEXT
);
