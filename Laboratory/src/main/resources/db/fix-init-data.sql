-- ============================================
-- 修复初始化数据SQL
-- 移除不存在的字段
-- ============================================

USE lab_reservation;

-- 插入实验室数据（不包含location字段，如果表中有该字段则使用ALTER TABLE添加）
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

-- 插入设备数据（不包含equipment_model字段，如果表中有该字段则使用ALTER TABLE添加）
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

