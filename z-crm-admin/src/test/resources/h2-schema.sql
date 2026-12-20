CREATE TABLE IF NOT EXISTS z_crm_customer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    industry VARCHAR(64),
    level VARCHAR(16) DEFAULT 'B',
    status VARCHAR(16) NOT NULL DEFAULT 'POTENTIAL',
    owner VARCHAR(64),
    phone VARCHAR(32),
    email VARCHAR(128),
    address VARCHAR(255),
    remark TEXT,
    create_time DATETIME,
    update_time DATETIME
);

CREATE TABLE IF NOT EXISTS z_crm_contact (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    name VARCHAR(64) NOT NULL,
    title VARCHAR(64),
    phone VARCHAR(32),
    email VARCHAR(128),
    is_primary TINYINT NOT NULL DEFAULT 0,
    remark TEXT,
    create_time DATETIME,
    update_time DATETIME
);

CREATE TABLE IF NOT EXISTS z_crm_opportunity (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    customer_id BIGINT NOT NULL,
    amount DECIMAL(18, 2),
    stage VARCHAR(16) NOT NULL DEFAULT 'LEAD',
    probability INT,
    expected_close_date DATE,
    owner VARCHAR(64),
    remark TEXT,
    create_time DATETIME,
    update_time DATETIME
);

CREATE TABLE IF NOT EXISTS z_crm_follow_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    target_type VARCHAR(16) NOT NULL DEFAULT 'CUSTOMER',
    target_id BIGINT NOT NULL,
    channel VARCHAR(16) NOT NULL DEFAULT 'NOTE',
    content TEXT NOT NULL,
    owner VARCHAR(64),
    follow_time DATETIME,
    next_follow_time DATETIME,
    create_time DATETIME,
    update_time DATETIME
);

CREATE TABLE IF NOT EXISTS z_crm_lead (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    company VARCHAR(128),
    phone VARCHAR(32),
    email VARCHAR(128),
    source VARCHAR(32),
    status VARCHAR(16) NOT NULL DEFAULT 'NEW',
    owner VARCHAR(64),
    converted_customer_id BIGINT,
    remark TEXT,
    create_time DATETIME,
    update_time DATETIME
);

CREATE TABLE IF NOT EXISTS z_crm_contract (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    contract_no VARCHAR(64) NOT NULL,
    title VARCHAR(128) NOT NULL,
    customer_id BIGINT NOT NULL,
    opportunity_id BIGINT,
    amount DECIMAL(18, 2),
    sign_date DATE,
    start_date DATE,
    end_date DATE,
    status VARCHAR(16) NOT NULL DEFAULT 'DRAFT',
    owner VARCHAR(64),
    remark TEXT,
    create_time DATETIME,
    update_time DATETIME
);

CREATE TABLE IF NOT EXISTS z_crm_payment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_no VARCHAR(64) NOT NULL,
    contract_id BIGINT NOT NULL,
    customer_id BIGINT,
    amount DECIMAL(18, 2) NOT NULL,
    payment_date DATE,
    method VARCHAR(16),
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    invoice_no VARCHAR(64),
    owner VARCHAR(64),
    remark TEXT,
    create_time DATETIME,
    update_time DATETIME
);

CREATE TABLE IF NOT EXISTS z_crm_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(128) NOT NULL,
    task_type VARCHAR(16),
    related_type VARCHAR(16),
    related_id BIGINT,
    due_time DATETIME,
    owner VARCHAR(64),
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    completed_time DATETIME,
    remark TEXT,
    create_time DATETIME,
    update_time DATETIME
);

CREATE TABLE IF NOT EXISTS z_crm_ticket (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_no VARCHAR(64) NOT NULL,
    customer_id BIGINT NOT NULL,
    title VARCHAR(128) NOT NULL,
    content TEXT,
    priority VARCHAR(16) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(16) NOT NULL DEFAULT 'OPEN',
    assignee VARCHAR(64),
    resolution TEXT,
    closed_time DATETIME,
    create_time DATETIME,
    update_time DATETIME
);

-- 与 deploy init/schema.sql 对齐的唯一键（并发/唯一性测试依赖）
ALTER TABLE z_crm_contract ADD CONSTRAINT IF NOT EXISTS uk_contract_no UNIQUE (contract_no);
ALTER TABLE z_crm_payment ADD CONSTRAINT IF NOT EXISTS uk_payment_no UNIQUE (payment_no);
ALTER TABLE z_crm_ticket ADD CONSTRAINT IF NOT EXISTS uk_ticket_no UNIQUE (ticket_no);
