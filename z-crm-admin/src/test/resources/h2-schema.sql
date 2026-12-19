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
