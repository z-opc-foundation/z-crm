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

CREATE TABLE IF NOT EXISTS z_crm_lead (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(128) NOT NULL COMMENT '线索名称',
    company VARCHAR(128) DEFAULT NULL COMMENT '公司名称',
    phone VARCHAR(32) DEFAULT NULL COMMENT '电话',
    email VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
    source VARCHAR(32) DEFAULT NULL COMMENT '来源 WEBSITE|REFERRAL|EXHIBITION|AD|OTHER',
    status VARCHAR(16) NOT NULL DEFAULT 'NEW' COMMENT '状态 NEW|CONTACTED|QUALIFIED|CONVERTED|INVALID',
    owner VARCHAR(64) DEFAULT NULL COMMENT '负责人',
    converted_customer_id BIGINT DEFAULT NULL COMMENT '已转化客户ID',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    KEY idx_lead_status (status),
    KEY idx_lead_source (source)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CRM 线索';

CREATE TABLE IF NOT EXISTS z_crm_contract (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    contract_no VARCHAR(64) NOT NULL COMMENT '合同编号',
    title VARCHAR(128) NOT NULL COMMENT '合同标题',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    opportunity_id BIGINT DEFAULT NULL COMMENT '关联商机ID',
    amount DECIMAL(18, 2) DEFAULT NULL COMMENT '合同金额',
    sign_date DATE DEFAULT NULL COMMENT '签订日期',
    start_date DATE DEFAULT NULL COMMENT '开始日期',
    end_date DATE DEFAULT NULL COMMENT '结束日期',
    status VARCHAR(16) NOT NULL DEFAULT 'DRAFT' COMMENT '状态 DRAFT|ACTIVE|COMPLETED|TERMINATED',
    owner VARCHAR(64) DEFAULT NULL COMMENT '负责人',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    UNIQUE KEY uk_contract_no (contract_no),
    KEY idx_contract_customer (customer_id),
    KEY idx_contract_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CRM 合同';

CREATE TABLE IF NOT EXISTS z_crm_payment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    payment_no VARCHAR(64) NOT NULL COMMENT '回款单号',
    contract_id BIGINT NOT NULL COMMENT '合同ID',
    customer_id BIGINT DEFAULT NULL COMMENT '客户ID',
    amount DECIMAL(18, 2) NOT NULL COMMENT '回款金额',
    payment_date DATE DEFAULT NULL COMMENT '回款日期',
    method VARCHAR(16) DEFAULT NULL COMMENT '回款方式 BANK|CASH|ALIPAY|WECHAT|OTHER',
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态 PENDING|RECEIVED',
    invoice_no VARCHAR(64) DEFAULT NULL COMMENT '发票号',
    owner VARCHAR(64) DEFAULT NULL COMMENT '经办人',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    UNIQUE KEY uk_payment_no (payment_no),
    KEY idx_payment_contract (contract_id),
    KEY idx_payment_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CRM 回款记录';

CREATE TABLE IF NOT EXISTS z_crm_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    title VARCHAR(128) NOT NULL COMMENT '任务标题',
    task_type VARCHAR(16) DEFAULT NULL COMMENT '任务类型 CALL|MEETING|VISIT|EMAIL|OTHER',
    related_type VARCHAR(16) DEFAULT NULL COMMENT '关联对象类型 CUSTOMER|OPPORTUNITY|LEAD|CONTRACT',
    related_id BIGINT DEFAULT NULL COMMENT '关联对象ID',
    due_time DATETIME DEFAULT NULL COMMENT '截止时间',
    owner VARCHAR(64) DEFAULT NULL COMMENT '负责人',
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态 PENDING|DONE|CANCELLED',
    completed_time DATETIME DEFAULT NULL COMMENT '完成时间',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    KEY idx_task_status (status),
    KEY idx_task_due (due_time),
    KEY idx_task_related (related_type, related_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CRM 任务待办';

CREATE TABLE IF NOT EXISTS z_crm_ticket (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    ticket_no VARCHAR(64) NOT NULL COMMENT '工单号',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    title VARCHAR(128) NOT NULL COMMENT '标题',
    content TEXT COMMENT '问题描述',
    priority VARCHAR(16) NOT NULL DEFAULT 'MEDIUM' COMMENT '优先级 LOW|MEDIUM|HIGH|URGENT',
    status VARCHAR(16) NOT NULL DEFAULT 'OPEN' COMMENT '状态 OPEN|PROCESSING|RESOLVED|CLOSED',
    assignee VARCHAR(64) DEFAULT NULL COMMENT '处理人',
    resolution TEXT COMMENT '处理结果',
    closed_time DATETIME DEFAULT NULL COMMENT '关闭时间',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    UNIQUE KEY uk_ticket_no (ticket_no),
    KEY idx_ticket_customer (customer_id),
    KEY idx_ticket_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CRM 售后工单';
