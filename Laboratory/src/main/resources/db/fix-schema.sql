-- ============================================
-- 修复数据库表结构
-- 添加缺失的字段
-- ============================================

USE lab_reservation;

-- 修复 laboratory 表：添加 location 字段（如果不存在）
ALTER TABLE laboratory 
ADD COLUMN IF NOT EXISTS location VARCHAR(255) COMMENT '位置' AFTER capacity;

-- 修复 equipment 表：添加 equipment_model 字段（如果不存在）
ALTER TABLE equipment 
ADD COLUMN IF NOT EXISTS equipment_model VARCHAR(100) COMMENT '设备型号' AFTER equipment_name;

-- 验证表结构
DESCRIBE laboratory;
DESCRIBE equipment;


