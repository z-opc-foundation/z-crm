-- =============================================================================
-- z-crm MySQL 初始化 DDL（幂等：CREATE TABLE IF NOT EXISTS）
-- 库：z_crm（可用 ZCRM_DB_NAME 覆盖）
-- =============================================================================

CREATE TABLE IF NOT EXISTS z_crm_customer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(128) NOT NULL COMMENT '客户名称',
    industry VARCHAR(64) DEFAULT NULL COMMENT '所属行业',
    level VARCHAR(16) DEFAULT 'B' COMMENT '客户等级 A/B/C',
    status VARCHAR(16) NOT NULL DEFAULT 'POTENTIAL' COMMENT '状态 POTENTIAL|ACTIVE|INACTIVE|LOST',
    owner VARCHAR(64) DEFAULT NULL COMMENT '负责人',
    phone VARCHAR(32) DEFAULT NULL COMMENT '电话',
    email VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
    address VARCHAR(255) DEFAULT NULL COMMENT '地址',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    KEY idx_customer_status (status),
    KEY idx_customer_level (level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CRM 客户';

CREATE TABLE IF NOT EXISTS z_crm_contact (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    customer_id BIGINT NOT NULL COMMENT '所属客户ID',
    name VARCHAR(64) NOT NULL COMMENT '姓名',
    title VARCHAR(64) DEFAULT NULL COMMENT '职位',
    phone VARCHAR(32) DEFAULT NULL COMMENT '电话',
    email VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
    is_primary TINYINT NOT NULL DEFAULT 0 COMMENT '是否主要联系人 1是 0否',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    KEY idx_contact_customer (customer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CRM 联系人';

CREATE TABLE IF NOT EXISTS z_crm_opportunity (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(128) NOT NULL COMMENT '商机名称',
    customer_id BIGINT NOT NULL COMMENT '所属客户ID',
    amount DECIMAL(18, 2) DEFAULT NULL COMMENT '预计金额',
    stage VARCHAR(16) NOT NULL DEFAULT 'LEAD' COMMENT '阶段 LEAD|QUALIFIED|PROPOSAL|NEGOTIATION|WON|LOST',
    probability INT DEFAULT NULL COMMENT '赢单/输单概率 0-100',
    expected_close_date DATE DEFAULT NULL COMMENT '预计成交日期',
    owner VARCHAR(64) DEFAULT NULL COMMENT '负责人',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    KEY idx_opportunity_customer (customer_id),
    KEY idx_opportunity_stage (stage)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CRM 商机';

CREATE TABLE IF NOT EXISTS z_crm_follow_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    target_type VARCHAR(16) NOT NULL DEFAULT 'CUSTOMER' COMMENT '对象类型 CUSTOMER|OPPORTUNITY',
    target_id BIGINT NOT NULL COMMENT '对象ID',
    channel VARCHAR(16) NOT NULL DEFAULT 'NOTE' COMMENT '跟进方式 CALL|MEETING|EMAIL|NOTE|VISIT',
    content TEXT NOT NULL COMMENT '跟进内容',
    owner VARCHAR(64) DEFAULT NULL COMMENT '跟进人',
    follow_time DATETIME DEFAULT NULL COMMENT '跟进时间',
    next_follow_time DATETIME DEFAULT NULL COMMENT '下次跟进时间',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    KEY idx_follow_target (target_type, target_id),
    KEY idx_follow_time (follow_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CRM 跟进记录';
