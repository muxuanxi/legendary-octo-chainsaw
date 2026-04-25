-- ============================================
-- 实验室预约系统数据库完整初始化脚本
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
-- 第一部分：创建表结构
-- ============================================

-- 1. 角色表 (lab_role)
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

-- 2. 用户表 (lab_user)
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

-- 3. 实验室表 (laboratory)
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

-- 4. 设备表 (equipment)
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

-- 5. 预约记录表 (reservation)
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

-- 6. 设备借用表 (equipment_borrow)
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

-- 7. 设备维修记录表 (equipment_repair)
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

-- 8. 系统日志表 (system_log)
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

-- 9. 消息通知表 (notification)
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

-- ============================================
-- 第二部分：检查并添加缺失的字段（兼容旧表结构）
-- ============================================

-- 检查并添加 laboratory.location 字段（如果不存在）
SET @col_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = 'lab_reservation' 
    AND TABLE_NAME = 'laboratory' 
    AND COLUMN_NAME = 'location');

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE laboratory ADD COLUMN location VARCHAR(255) COMMENT ''位置'' AFTER capacity',
    'SELECT ''Column location already exists, skipping...'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加 equipment.equipment_model 字段（如果不存在）
SET @col_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = 'lab_reservation' 
    AND TABLE_NAME = 'equipment' 
    AND COLUMN_NAME = 'equipment_model');

SET @sql = IF(@col_exists = 0,
    'ALTER TABLE equipment ADD COLUMN equipment_model VARCHAR(100) COMMENT ''设备型号'' AFTER equipment_name',
    'SELECT ''Column equipment_model already exists, skipping...'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ============================================
-- 第三部分：初始化数据
-- ============================================

-- 插入角色数据
INSERT INTO lab_role (role_name, role_code, description, permissions, status) VALUES
('管理员', 'ADMIN', '系统管理员，拥有所有权限', 
 '["user:create", "user:update", "user:delete", "user:view", "lab:create", "lab:update", "lab:delete", "lab:view", "reservation:approve", "reservation:view", "equipment:manage", "log:view"]', 
 1),
('教师', 'TEACHER', '教师角色，可以审批预约和管理实验室', 
 '["lab:view", "reservation:approve", "reservation:view", "equipment:view", "equipment:borrow"]', 
 1),
('学生', 'STUDENT', '学生角色，可以预约实验室和借用设备', 
 '["lab:view", "reservation:create", "reservation:view", "equipment:view", "equipment:borrow"]', 
 1)
ON DUPLICATE KEY UPDATE 
    role_name = VALUES(role_name),
    description = VALUES(description),
    permissions = VALUES(permissions),
    status = VALUES(status);

-- 插入默认管理员用户（密码：admin123）
-- BCrypt加密后的密码：$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ5C
INSERT INTO lab_user (username, password, real_name, user_number, email, phone, role_id, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ5C', '系统管理员', 'ADMIN001', 'admin@lab.edu', '13800138000', 1, 1)
ON DUPLICATE KEY UPDATE 
    password = VALUES(password),
    real_name = VALUES(real_name),
    email = VALUES(email),
    phone = VALUES(phone),
    status = VALUES(status);

-- 插入实验室数据
INSERT INTO laboratory (lab_name, lab_number, capacity, location, open_time, close_time, status, description) VALUES
('计算机实验室A', 'LAB001', 50, '教学楼A座301', '08:00:00', '22:00:00', 1, '配备50台高性能计算机，支持软件开发、数据分析等课程'),
('物理实验室B', 'LAB002', 30, '实验楼B座201', '08:00:00', '18:00:00', 1, '物理实验专用实验室，配备各类物理实验设备'),
('化学实验室C', 'LAB003', 40, '实验楼C座301', '08:00:00', '18:00:00', 1, '化学实验专用实验室，配备通风设备和实验台'),
('电子工程实验室D', 'LAB004', 35, '工程楼D座401', '08:00:00', '20:00:00', 1, '电子工程实验专用，配备示波器、信号发生器等设备')
ON DUPLICATE KEY UPDATE 
    lab_name = VALUES(lab_name),
    capacity = VALUES(capacity),
    location = VALUES(location),
    open_time = VALUES(open_time),
    close_time = VALUES(close_time),
    status = VALUES(status),
    description = VALUES(description);

-- 插入设备数据
INSERT INTO equipment (lab_id, equipment_name, equipment_model, equipment_number, quantity, available_quantity, status, purchase_date, warranty_period, description) VALUES
(1, '台式计算机', 'Dell OptiPlex 7090', 'EQ001', 50, 48, 1, '2023-01-15', 36, 'Intel i7处理器，16GB内存，512GB SSD'),
(1, '显示器', 'Dell P2720DC', 'EQ002', 50, 50, 1, '2023-01-15', 36, '27英寸2K显示器'),
(2, '示波器', 'Tektronix TBS1000', 'EQ003', 10, 8, 1, '2022-06-20', 24, '双通道数字示波器，100MHz带宽'),
(2, '信号发生器', 'Rigol DG1022Z', 'EQ004', 10, 9, 1, '2022-06-20', 24, '双通道函数/任意波形发生器'),
(3, '电子天平', 'Sartorius BSA224S', 'EQ005', 5, 4, 1, '2022-09-10', 12, '精密电子天平，精度0.1mg'),
(4, '万用表', 'Fluke 87V', 'EQ006', 20, 18, 1, '2023-03-05', 24, '数字万用表，真有效值测量')
ON DUPLICATE KEY UPDATE 
    equipment_name = VALUES(equipment_name),
    equipment_model = VALUES(equipment_model),
    quantity = VALUES(quantity),
    available_quantity = VALUES(available_quantity),
    status = VALUES(status),
    purchase_date = VALUES(purchase_date),
    warranty_period = VALUES(warranty_period),
    description = VALUES(description);

-- ============================================
-- 第四部分：验证初始化结果
-- ============================================

SELECT '========================================' AS '';
SELECT 'Database initialization completed!' AS '';
SELECT '========================================' AS '';

SELECT COUNT(*) AS role_count FROM lab_role;
SELECT COUNT(*) AS user_count FROM lab_user;
SELECT COUNT(*) AS lab_count FROM laboratory;
SELECT COUNT(*) AS equipment_count FROM equipment;

SELECT 'Initialization summary:' AS '';
SELECT 
    (SELECT COUNT(*) FROM lab_role) AS roles,
    (SELECT COUNT(*) FROM lab_user) AS users,
    (SELECT COUNT(*) FROM laboratory) AS laboratories,
    (SELECT COUNT(*) FROM equipment) AS equipment;

