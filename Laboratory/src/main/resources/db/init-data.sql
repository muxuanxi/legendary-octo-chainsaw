-- ============================================
-- 初始化数据
-- ============================================

USE lab_reservation;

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
 1);

-- 插入默认管理员用户（密码：admin123，需要在实际使用时进行加密）
-- 注意：这里使用BCrypt加密后的密码，实际密码是 admin123
INSERT INTO lab_user (username, password, real_name, user_number, email, phone, role_id, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ5C', '系统管理员', 'ADMIN001', 'admin@lab.edu', '13800138000', 1, 1);

-- 插入示例实验室数据
-- 插入实验室数据（如果location字段不存在，请先执行ALTER TABLE添加）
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

-- 插入示例设备数据
-- 插入设备数据（如果equipment_model字段不存在，请先执行ALTER TABLE添加）
INSERT INTO equipment (lab_id, equipment_name, equipment_number, quantity, available_quantity, status, purchase_date, warranty_period, description) VALUES
(1, '台式计算机', 'Dell OptiPlex 7090', 'EQ001', 50, 48, 1, '2023-01-15', 36, 'Intel i7处理器，16GB内存，512GB SSD'),
(1, '显示器', 'Dell P2720DC', 'EQ002', 50, 50, 1, '2023-01-15', 36, '27英寸2K显示器'),
(2, '示波器', 'Tektronix TBS1000', 'EQ003', 10, 8, 1, '2022-06-20', 24, '双通道数字示波器，100MHz带宽'),
(2, '信号发生器', 'Rigol DG1022Z', 'EQ004', 10, 9, 1, '2022-06-20', 24, '双通道函数/任意波形发生器'),
(3, '电子天平', 'Sartorius BSA224S', 'EQ005', 5, 4, 1, '2022-09-10', 12, '精密电子天平，精度0.1mg'),
(4, '万用表', 'Fluke 87V', 'EQ006', 20, 18, 1, '2023-03-05', 24, '数字万用表，真有效值测量');

