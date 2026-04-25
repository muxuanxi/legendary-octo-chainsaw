-- ============================================
-- 完整的数据库修复脚本
-- 包括：添加缺失字段 + 初始化数据
-- ============================================

USE lab_reservation;

-- ============================================
-- 第一部分：添加缺失的字段
-- ============================================

-- 检查并添加 laboratory.location 字段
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

-- 检查并添加 equipment.equipment_model 字段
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

SELECT 'Table structure fixed!' AS message;

-- ============================================
-- 第二部分：插入角色数据
-- ============================================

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

-- ============================================
-- 第三部分：插入默认管理员用户
-- ============================================

INSERT INTO lab_user (username, password, real_name, user_number, email, phone, role_id, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ5C', '系统管理员', 'ADMIN001', 'admin@lab.edu', '13800138000', 1, 1)
ON DUPLICATE KEY UPDATE 
    password = VALUES(password),
    real_name = VALUES(real_name),
    email = VALUES(email),
    phone = VALUES(phone),
    status = VALUES(status);

-- ============================================
-- 第四部分：插入实验室数据
-- ============================================

INSERT INTO laboratory (lab_name, lab_number, capacity, open_time, close_time, status, description) VALUES
('计算机实验室A', 'LAB001', 50, '08:00:00', '22:00:00', 1, '配备50台高性能计算机，支持软件开发、数据分析等课程'),
('物理实验室B', 'LAB002', 30, '08:00:00', '18:00:00', 1, '物理实验专用实验室，配备各类物理实验设备'),
('化学实验室C', 'LAB003', 40, '08:00:00', '18:00:00', 1, '化学实验专用实验室，配备通风设备和实验台'),
('电子工程实验室D', 'LAB004', 35, '08:00:00', '20:00:00', 1, '电子工程实验专用，配备示波器、信号发生器等设备')
ON DUPLICATE KEY UPDATE 
    lab_name = VALUES(lab_name),
    capacity = VALUES(capacity),
    open_time = VALUES(open_time),
    close_time = VALUES(close_time),
    status = VALUES(status),
    description = VALUES(description);

-- ============================================
-- 第五部分：插入设备数据
-- ============================================

INSERT INTO equipment (lab_id, equipment_name, equipment_number, quantity, available_quantity, status, purchase_date, warranty_period, description) VALUES
(1, '台式计算机', 'EQ001', 50, 48, 1, '2023-01-15', 36, 'Intel i7处理器，16GB内存，512GB SSD'),
(1, '显示器', 'EQ002', 50, 50, 1, '2023-01-15', 36, '27英寸2K显示器'),
(2, '示波器', 'EQ003', 10, 8, 1, '2022-06-20', 24, '双通道数字示波器，100MHz带宽'),
(2, '信号发生器', 'EQ004', 10, 9, 1, '2022-06-20', 24, '双通道函数/任意波形发生器'),
(3, '电子天平', 'EQ005', 5, 4, 1, '2022-09-10', 12, '精密电子天平，精度0.1mg'),
(4, '万用表', 'EQ006', 20, 18, 1, '2023-03-05', 24, '数字万用表，真有效值测量')
ON DUPLICATE KEY UPDATE 
    equipment_name = VALUES(equipment_name),
    quantity = VALUES(quantity),
    available_quantity = VALUES(available_quantity),
    status = VALUES(status),
    purchase_date = VALUES(purchase_date),
    warranty_period = VALUES(warranty_period),
    description = VALUES(description);

-- ============================================
-- 完成提示
-- ============================================

SELECT 'Database initialization completed successfully!' AS message;
SELECT COUNT(*) AS role_count FROM lab_role;
SELECT COUNT(*) AS user_count FROM lab_user;
SELECT COUNT(*) AS lab_count FROM laboratory;
SELECT COUNT(*) AS equipment_count FROM equipment;

