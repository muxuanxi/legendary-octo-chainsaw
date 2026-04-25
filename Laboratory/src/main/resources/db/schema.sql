-- ============================================
-- 实验室预约系统数据库表结构
-- 数据库名: lab_reservation
-- 字符集: utf8mb4
-- 排序规则: utf8mb4_unicode_ci
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS lab_reservation 
  DEFAULT CHARACTER SET utf8mb4 
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE lab_reservation;

-- ============================================
-- 1. 角色表 (lab_role)
-- ============================================
CREATE TABLE IF NOT EXISTS lab_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称：学生、教师、管理员',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(255) COMMENT '描述',
    permissions JSON COMMENT '权限列表，JSON格式',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    deleted TINYINT DEFAULT 0 COMMENT '软删除：0-未删除，1-已删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_role_code (role_code),
    INDEX idx_status (status),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- ============================================
-- 2. 用户表 (lab_user)
-- ============================================
CREATE TABLE IF NOT EXISTS lab_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名，唯一',
    password VARCHAR(255) NOT NULL COMMENT '加密密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    user_number VARCHAR(50) UNIQUE COMMENT '学号/工号',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '电话',
    role_id BIGINT NOT NULL COMMENT '角色ID，外键',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    deleted TINYINT DEFAULT 0 COMMENT '软删除：0-未删除，1-已删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_user_number (user_number),
    INDEX idx_email (email),
    INDEX idx_phone (phone),
    INDEX idx_role_id (role_id),
    INDEX idx_status (status),
    INDEX idx_deleted (deleted),
    INDEX idx_create_time (create_time),
    FOREIGN KEY (role_id) REFERENCES lab_role(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ============================================
-- 3. 实验室表 (laboratory)
-- ============================================
CREATE TABLE IF NOT EXISTS laboratory (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    lab_name VARCHAR(100) NOT NULL COMMENT '实验室名称',
    lab_number VARCHAR(50) NOT NULL UNIQUE COMMENT '实验室编号',
    capacity INT DEFAULT 0 COMMENT '容量',
    location VARCHAR(255) COMMENT '位置',
    open_time TIME COMMENT '开放时间',
    close_time TIME COMMENT '关闭时间',
    equipment_info JSON COMMENT '设备信息，JSON格式',
    status TINYINT DEFAULT 1 COMMENT '状态：0-关闭，1-开放',
    admin_id BIGINT COMMENT '管理员ID',
    description TEXT COMMENT '描述',
    deleted TINYINT DEFAULT 0 COMMENT '软删除：0-未删除，1-已删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_lab_number (lab_number),
    INDEX idx_lab_name (lab_name),
    INDEX idx_status (status),
    INDEX idx_admin_id (admin_id),
    INDEX idx_deleted (deleted),
    FOREIGN KEY (admin_id) REFERENCES lab_user(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='实验室表';

-- ============================================
-- 4. 设备表 (equipment)
-- ============================================
CREATE TABLE IF NOT EXISTS equipment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    lab_id BIGINT NOT NULL COMMENT '实验室ID',
    equipment_name VARCHAR(100) NOT NULL COMMENT '设备名称',
    equipment_model VARCHAR(100) COMMENT '设备型号',
    equipment_number VARCHAR(50) NOT NULL UNIQUE COMMENT '设备编号',
    quantity INT DEFAULT 0 COMMENT '数量',
    available_quantity INT DEFAULT 0 COMMENT '可用数量',
    status TINYINT DEFAULT 1 COMMENT '状态：0-故障，1-正常，2-维修中',
    purchase_date DATE COMMENT '购买日期',
    warranty_period INT COMMENT '保修期限（月）',
    description TEXT COMMENT '描述',
    deleted TINYINT DEFAULT 0 COMMENT '软删除：0-未删除，1-已删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_lab_id (lab_id),
    INDEX idx_equipment_number (equipment_number),
    INDEX idx_equipment_name (equipment_name),
    INDEX idx_status (status),
    INDEX idx_deleted (deleted),
    FOREIGN KEY (lab_id) REFERENCES laboratory(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备表';

-- ============================================
-- 5. 预约记录表 (reservation)
-- ============================================
CREATE TABLE IF NOT EXISTS reservation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    lab_id BIGINT NOT NULL COMMENT '实验室ID',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    purpose VARCHAR(500) COMMENT '预约用途',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已拒绝，3-已取消',
    approver_id BIGINT COMMENT '审批人ID',
    approve_time DATETIME COMMENT '审批时间',
    approve_remark VARCHAR(500) COMMENT '审批备注',
    deleted TINYINT DEFAULT 0 COMMENT '软删除：0-未删除，1-已删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_lab_id (lab_id),
    INDEX idx_start_time (start_time),
    INDEX idx_end_time (end_time),
    INDEX idx_status (status),
    INDEX idx_approver_id (approver_id),
    INDEX idx_create_time (create_time),
    INDEX idx_deleted (deleted),
    INDEX idx_time_range (start_time, end_time),
    FOREIGN KEY (user_id) REFERENCES lab_user(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    FOREIGN KEY (lab_id) REFERENCES laboratory(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    FOREIGN KEY (approver_id) REFERENCES lab_user(id) ON DELETE SET NULL ON UPDATE CASCADE,
    CHECK (end_time > start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约记录表';

-- ============================================
-- 6. 设备借用表 (equipment_borrow)
-- ============================================
CREATE TABLE IF NOT EXISTS equipment_borrow (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    equipment_id BIGINT NOT NULL COMMENT '设备ID',
    user_id BIGINT NOT NULL COMMENT '借用用户ID',
    borrow_time DATETIME NOT NULL COMMENT '借用时间',
    expected_return_time DATETIME NOT NULL COMMENT '预计归还时间',
    actual_return_time DATETIME COMMENT '实际归还时间',
    status TINYINT DEFAULT 0 COMMENT '状态：0-借用中，1-已归还，2-逾期',
    borrow_purpose VARCHAR(500) COMMENT '借用用途',
    remark VARCHAR(500) COMMENT '备注',
    deleted TINYINT DEFAULT 0 COMMENT '软删除：0-未删除，1-已删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_equipment_id (equipment_id),
    INDEX idx_user_id (user_id),
    INDEX idx_borrow_time (borrow_time),
    INDEX idx_expected_return_time (expected_return_time),
    INDEX idx_status (status),
    INDEX idx_deleted (deleted),
    FOREIGN KEY (equipment_id) REFERENCES equipment(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    FOREIGN KEY (user_id) REFERENCES lab_user(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CHECK (expected_return_time > borrow_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备借用表';

-- ============================================
-- 7. 设备维修记录表 (equipment_repair)
-- ============================================
CREATE TABLE IF NOT EXISTS equipment_repair (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    equipment_id BIGINT NOT NULL COMMENT '设备ID',
    repair_person VARCHAR(50) COMMENT '维修人',
    repair_time DATETIME NOT NULL COMMENT '维修时间',
    repair_cost DECIMAL(10, 2) DEFAULT 0.00 COMMENT '维修费用',
    repair_description TEXT COMMENT '维修描述',
    status TINYINT DEFAULT 0 COMMENT '维修状态：0-维修中，1-已完成，2-已取消',
    complete_time DATETIME COMMENT '完成时间',
    deleted TINYINT DEFAULT 0 COMMENT '软删除：0-未删除，1-已删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_equipment_id (equipment_id),
    INDEX idx_repair_time (repair_time),
    INDEX idx_status (status),
    INDEX idx_deleted (deleted),
    FOREIGN KEY (equipment_id) REFERENCES equipment(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备维修记录表';

-- ============================================
-- 8. 系统日志表 (system_log)
-- ============================================
CREATE TABLE IF NOT EXISTS system_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT COMMENT '操作用户ID',
    operation VARCHAR(100) NOT NULL COMMENT '操作类型',
    operation_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    request_url VARCHAR(500) COMMENT '请求URL',
    request_method VARCHAR(10) COMMENT '请求方法',
    request_params JSON COMMENT '请求参数',
    response_result TEXT COMMENT '响应结果',
    execution_time INT COMMENT '执行时间（毫秒）',
    browser_info VARCHAR(500) COMMENT '浏览器信息',
    INDEX idx_user_id (user_id),
    INDEX idx_operation (operation),
    INDEX idx_operation_time (operation_time),
    INDEX idx_ip_address (ip_address),
    INDEX idx_request_method (request_method),
    FOREIGN KEY (user_id) REFERENCES lab_user(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统日志表';

-- ============================================
-- 9. 消息通知表 (notification)
-- ============================================
CREATE TABLE IF NOT EXISTS notification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '接收用户ID',
    title VARCHAR(200) NOT NULL COMMENT '消息标题',
    content TEXT COMMENT '消息内容',
    type TINYINT DEFAULT 0 COMMENT '消息类型：0-系统消息，1-预约提醒，2-审批通知，3-归还提醒',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
    send_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    related_id BIGINT COMMENT '关联ID，如预约ID',
    deleted TINYINT DEFAULT 0 COMMENT '软删除：0-未删除，1-已删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_is_read (is_read),
    INDEX idx_send_time (send_time),
    INDEX idx_related_id (related_id),
    INDEX idx_deleted (deleted),
    INDEX idx_user_read (user_id, is_read),
    FOREIGN KEY (user_id) REFERENCES lab_user(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息通知表';

